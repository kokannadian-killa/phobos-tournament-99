'use strict';

/**
 * Phobos Tournament '99 - Matchmaking & Real-Time Game Server (v2.4.2)
 * Copyright (c) 2026 Kaine Mathew Couture. All Rights Reserved.
 */

const http = require('http');
const crypto = require('crypto');
const { WebSocketServer, WebSocket } = require('ws');

const VERSION = '2.4.2';
const PORT = parseInt(process.env.PORT || '8787', 10);
const HOST = process.env.HOST || '0.0.0.0';
const MAX_CLIENTS = parseInt(process.env.MAX_CLIENTS || '200', 10);
const MAX_PER_IP = parseInt(process.env.MAX_PER_IP || '16', 10);
const MAX_ROOMS = parseInt(process.env.MAX_ROOMS || '100', 10);
const MAX_PAYLOAD_BYTES = 8192;
const HEARTBEAT_MS = 15000;
const IDLE_ROOM_TTL_MS = 15 * 60 * 1000;
const RATE_LIMIT_REFILL_PER_SEC = 65;
const RATE_LIMIT_BURST = 95;
// The client respawns a pickup 15 s after it is taken (pk.timer = 15). Keep the duplicate-claim
// lock just under that so a legitimate re-pickup right after respawn is never dropped.
const PICKUP_LOCK_MS = 14500;
// Every pickup type and index the client places (web/index.html buildMap): 11 pickups, indexes 0-10.
const VALID_PICKUP_TYPES = new Set(['amp', 'shield', 'mega', 'bfg', 'rockets', 'medkit', 'armor', 'cells', 'shells']);
const MAX_PICKUP_IDX = 10;
// Highest legitimate online hit, derived from the client weapon code:
//   direct/alt/headshot: Impact Hammer alt 95 x 1.45 headshot = 138
//   splash = max(8, round(maxDmg * 0.45 * falloff)); splash is tagged with the attacker's CURRENT weapon,
//   so any weapon id can carry any explosion:
//     Redeemer (BFG) 370 -> 167, shock combo 300 -> 135, barrel 135 -> 61, rocket / flak bomb 125 -> 56
//   The client does not apply the Damage Amp or Instagib multipliers to online PvP hits, but allow a
//   x2 amp margin on top of the largest value anyway: 167 * 2 = 334. Anything above is rejected.
const MAX_LEGIT_HIT = 167;
const HIT_DAMAGE_CAP = MAX_LEGIT_HIT * 2;

const VALID_MODES = new Set(['online_dm', 'online_coop']);
const VALID_VARIANTS = new Set(['standard', 'bloodmoon', 'hypernight']);
const VALID_SKINS = new Set(['classic', 'solaris', 'spectre', 'inferno', 'valkyrie']);
const VALID_PERKS = {
  balanced: { hp: 100, armor: 50, spd: 1.0 },
  tank:     { hp: 125, armor: 80, spd: 0.92 },
  runner:   { hp: 85,  armor: 35, spd: 1.18 },
  gunner:   { hp: 100, armor: 50, spd: 1.0 }
};
const CODE_ALPHABET = 'ABCDEFGHJKMNPQRSTUVWXYZ23456789';
const SPAWN_POINTS = [
  { x: -16, y: 3.2, z:  16, yaw: -Math.PI * 0.25 },
  { x:  16, y: 3.2, z: -16, yaw:  Math.PI * 0.75 },
  { x: -16, y: 3.2, z: -16, yaw: -Math.PI * 0.75 },
  { x:  16, y: 3.2, z:  16, yaw:  Math.PI * 0.25 }
];

const startedAt = Date.now();
const clients = new Map();
const ipCounts = new Map();
const rooms = new Map();
const quickQueue = [];

function clamp(n, min, max, fallback) {
  const v = Number(n);
  if (!Number.isFinite(v)) return fallback !== undefined ? fallback : min;
  return Math.max(min, Math.min(max, v));
}

function sanitizeCallsign(raw) {
  if (typeof raw !== 'string') return 'MARINE';
  const cleaned = raw.replace(/[^A-Za-z0-9 _\-\.]/g, '').trim().slice(0, 16);
  return cleaned.length > 0 ? cleaned.toUpperCase() : 'MARINE';
}

function sanitizeAccent(raw) {
  if (typeof raw === 'string' && /^#[0-9a-fA-F]{6}$/.test(raw)) return raw;
  return '#00e5ff';
}

function sanitizeProfile(raw) {
  const p = raw && typeof raw === 'object' ? raw : {};
  const perk = VALID_PERKS[p.perk] ? p.perk : 'balanced';
  return {
    callsign: sanitizeCallsign(p.callsign),
    skin: VALID_SKINS.has(p.skin) ? p.skin : 'classic',
    accent: sanitizeAccent(p.accent),
    perk,
    startWpn: Math.floor(clamp(p.startWpn, 0, 7, 1))
  };
}

function generateRoomCode() {
  for (let tries = 0; tries < 50; tries++) {
    let code = '';
    const bytes = crypto.randomBytes(4);
    for (let i = 0; i < 4; i++) {
      code += CODE_ALPHABET[bytes[i] % CODE_ALPHABET.length];
    }
    if (!rooms.has(code)) return code;
  }
  return null;
}

function send(client, obj) {
  if (!client || !client.ws || client.ws.readyState !== WebSocket.OPEN) return;
  try {
    client.ws.send(JSON.stringify(obj));
  } catch (_) {}
}

function sendError(client, code, message) {
  send(client, { type: 'error', code, message });
}

function getClientIp(req) {
  const fwd = req.headers['x-forwarded-for'];
  const trustedProxyList = (process.env.TRUSTED_PROXY_IPS || '').split(',').map(v => v.trim()).filter(Boolean);
  const socketIp = req.socket.remoteAddress || 'unknown';
  const trustForwardedIp = process.env.TRUST_PROXY === '1' &&
    trustedProxyList.length > 0 &&
    trustedProxyList.includes(socketIp);
  if (trustForwardedIp && typeof fwd === 'string' && fwd.length > 0) {
    return fwd.split(',')[0].trim();
  }
  return socketIp;
}

function consumeRateToken(client) {
  const now = Date.now();
  const elapsedSec = (now - client.rateLastMs) / 1000;
  client.rateLastMs = now;
  client.rateTokens = Math.min(RATE_LIMIT_BURST, client.rateTokens + elapsedSec * RATE_LIMIT_REFILL_PER_SEC);
  if (client.rateTokens < 1) {
    client.rateViolations++;
    return false;
  }
  client.rateTokens -= 1;
  return true;
}

function removeFromQueue(clientId) {
  for (let i = quickQueue.length - 1; i >= 0; i--) {
    if (quickQueue[i].clientId === clientId) quickQueue.splice(i, 1);
  }
}

function serializeRoom(room) {
  const players = [];
  for (const slot of [1, 2]) {
    const cid = room.slots[slot];
    if (!cid) continue;
    const c = clients.get(cid);
    if (!c) continue;
    const st = room.combat[slot];
    players.push({
      slot,
      clientId: cid,
      isHost: room.hostId === cid,
      ready: !!room.ready[slot],
      rematch: !!room.rematch[slot],
      profile: c.profile,
      frags: st ? st.frags : 0,
      deaths: st ? st.deaths : 0,
      hp: st ? st.hp : VALID_PERKS[c.profile.perk].hp,
      armor: st ? st.armor : VALID_PERKS[c.profile.perk].armor
    });
  }
  return {
    code: room.code,
    mode: room.mode,
    mapIdx: room.mapIdx,
    variant: room.variant,
    fragLimit: room.fragLimit,
    isPublic: room.isPublic,
    status: room.status,
    hostId: room.hostId,
    players
  };
}

function listPublicRooms() {
  const out = [];
  const now = Date.now();
  for (const room of rooms.values()) {
    if (!room.isPublic || room.status !== 'waiting') continue;
    const count = (room.slots[1] ? 1 : 0) + (room.slots[2] ? 1 : 0);
    if (count >= 2 || count === 0) continue;
    const host = clients.get(room.hostId);
    out.push({
      code: room.code,
      hostName: host ? host.profile.callsign : 'HOST',
      mode: room.mode,
      mapIdx: room.mapIdx,
      variant: room.variant,
      fragLimit: room.fragLimit,
      players: count,
      maxPlayers: 2,
      ageSec: Math.floor((now - room.createdAt) / 1000)
    });
  }
  out.sort((a, b) => a.ageSec - b.ageSec);
  return out;
}

function broadcastRoom(room, obj, excludeId) {
  for (const slot of [1, 2]) {
    const cid = room.slots[slot];
    if (!cid || cid === excludeId) continue;
    const c = clients.get(cid);
    if (c) send(c, obj);
  }
}

function getSlot(room, clientId) {
  if (room.slots[1] === clientId) return 1;
  if (room.slots[2] === clientId) return 2;
  return 0;
}

function getOpponent(room, clientId) {
  const mySlot = getSlot(room, clientId);
  if (!mySlot) return null;
  const oppSlot = mySlot === 1 ? 2 : 1;
  const oppId = room.slots[oppSlot];
  return oppId ? clients.get(oppId) || null : null;
}

function initCombatState(room) {
  room.combat = {};
  for (const slot of [1, 2]) {
    const cid = room.slots[slot];
    const c = cid ? clients.get(cid) : null;
    const perk = c ? VALID_PERKS[c.profile.perk] : VALID_PERKS.balanced;
    room.combat[slot] = {
      hp: perk.hp,
      maxHp: perk.hp,
      armor: perk.armor,
      frags: 0,
      deaths: 0,
      alive: true,
      lastHitMs: 0,
      x: SPAWN_POINTS[slot - 1].x,
      y: SPAWN_POINTS[slot - 1].y,
      z: SPAWN_POINTS[slot - 1].z
    };
  }
}

function startRoomMatch(room) {
  if (room.status === 'playing') return;
  if (!room.slots[1] || !room.slots[2]) return;
  room.status = 'playing';
  room.lastActivityAt = Date.now();
  room.rematch = { 1: false, 2: false };
  room.startedAt = Date.now();
  room.claimedPickups = new Map();
  initCombatState(room);

  broadcastRoom(room, {
    type: 'match_start',
    room: serializeRoom(room),
    spawns: { 1: SPAWN_POINTS[0], 2: SPAWN_POINTS[1] },
    serverTime: Date.now()
  });
}

function createRoomFor(hostClient, opts) {
  opts = opts || {};
  if (rooms.size >= MAX_ROOMS) {
    sendError(hostClient, 'SERVER_FULL', 'Too many active rooms. Please try again shortly.');
    return null;
  }
  const code = generateRoomCode();
  if (!code) {
    sendError(hostClient, 'CODE_GEN_FAILED', 'Could not allocate room code.');
    return null;
  }
  const room = {
    code,
    hostId: hostClient.id,
    mode: VALID_MODES.has(opts.mode) ? opts.mode : 'online_dm',
    mapIdx: Math.floor(clamp(opts.mapIdx, 0, 4, 0)),
    variant: VALID_VARIANTS.has(opts.variant) ? opts.variant : 'standard',
    fragLimit: Math.floor(clamp(opts.fragLimit, 3, 30, 10)),
    isPublic: opts.isPublic !== false,
    status: 'waiting',
    slots: { 1: hostClient.id, 2: null },
    ready: { 1: false, 2: false },
    rematch: { 1: false, 2: false },
    combat: {},
    claimedPickups: new Map(),
    createdAt: Date.now(),
    lastActivityAt: Date.now(),
    startedAt: 0
  };
  rooms.set(code, room);
  hostClient.roomCode = code;
  return room;
}

function leaveCurrentRoom(client, reason) {
  reason = reason || 'left';
  if (!client.roomCode) return;
  const code = client.roomCode;
  client.roomCode = null;
  const room = rooms.get(code);
  if (!room) return;

  const slot = getSlot(room, client.id);
  const wasPlaying = room.status === 'playing';
  if (slot) {
    room.slots[slot] = null;
    room.ready[slot] = false;
    room.rematch[slot] = false;
  }

  const remainingId = room.slots[1] || room.slots[2];
  if (!remainingId) {
    rooms.delete(code);
    return;
  }

  const remaining = clients.get(remainingId);
  if (room.hostId === client.id) {
    room.hostId = remainingId;
  }

  if (room.slots[2] === remainingId && !room.slots[1]) {
    const oldCombat = room.combat[2] || null;
    room.slots[1] = remainingId;
    room.slots[2] = null;
    room.ready[1] = room.ready[2];
    room.ready[2] = false;
    room.rematch[1] = room.rematch[2];
    room.rematch[2] = false;
    room.combat[1] = oldCombat;
    room.combat[2] = null;
    room.hostId = remainingId;
  }

  if (wasPlaying) {
    room.status = 'ended';
    if (remaining) {
      send(remaining, {
        type: 'opponent_left',
        reason,
        callsign: client.profile.callsign
      });
      send(remaining, {
        type: 'match_end',
        winnerSlot: getSlot(room, remainingId),
        reason: 'opponent_disconnected',
        scores: {
          1: room.combat[1] ? room.combat[1].frags : 0,
          2: room.combat[2] ? room.combat[2].frags : 0
        },
        room: serializeRoom(room)
      });
      // Back to the lobby: the room waits for a new opponent (or the same one) to join by code.
      room.status = 'waiting';
      room.ready = { 1: false, 2: false };
      room.rematch = { 1: false, 2: false };
      room.claimedPickups = new Map();
      send(remaining, { type: 'room_update', slot: getSlot(room, remainingId), room: serializeRoom(room) });
    } else {
      room.status = 'waiting';
    }
  } else {
    if (remaining) {
      send(remaining, {
        type: 'opponent_left',
        reason,
        callsign: client.profile.callsign
      });
      send(remaining, { type: 'room_update', slot: getSlot(room, remainingId), room: serializeRoom(room) });
    }
  }
}

function tryMatchQuickQueue() {
  for (let i = 0; i < quickQueue.length; i++) {
    const a = quickQueue[i];
    const ca = clients.get(a.clientId);
    if (!ca || ca.roomCode) { quickQueue.splice(i--, 1); continue; }
    for (let j = i + 1; j < quickQueue.length; j++) {
      const b = quickQueue[j];
      const cb = clients.get(b.clientId);
      if (!cb || cb.roomCode) { quickQueue.splice(j--, 1); continue; }
      if (a.mode === b.mode) {
        const room = createRoomFor(ca, {
          mode: a.mode,
          mapIdx: a.mapIdx,
          variant: a.variant,
          fragLimit: 10,
          isPublic: false
        });
        if (!room) {
          quickQueue.splice(j, 1);
          quickQueue.splice(i, 1);
          sendError(cb, 'SERVER_FULL', 'Could not allocate a match room. Please try again shortly.');
          return;
        }
        quickQueue.splice(j, 1);
        quickQueue.splice(i, 1);
        room.slots[2] = cb.id;
        cb.roomCode = room.code;
        room.ready[1] = false;
        room.ready[2] = false;
        const payload = serializeRoom(room);
        send(ca, { type: 'room_joined', slot: 1, room: payload, matchedVia: 'quick_match' });
        send(cb, { type: 'room_joined', slot: 2, room: payload, matchedVia: 'quick_match' });
        return tryMatchQuickQueue();
      }
    }
  }
}

function handleMessage(client, msg) {
  if (!msg || typeof msg !== 'object' || typeof msg.type !== 'string') return;
  const type = msg.type;

  if (type === 'ping') {
    send(client, { type: 'pong', t: Number(msg.t) || 0, serverTime: Date.now() });
    return;
  }

  if (type === 'hello' || type === 'set_profile') {
    client.profile = sanitizeProfile(msg.profile);
    if (type === 'hello') {
      send(client, {
        type: 'welcome',
        clientId: client.id,
        version: VERSION,
        playersOnline: clients.size,
        roomsOpen: listPublicRooms().length
      });
    } else if (client.roomCode) {
      const room = rooms.get(client.roomCode);
      if (room) broadcastRoom(room, { type: 'room_update', room: serializeRoom(room) });
    }
    return;
  }

  if (type === 'list_rooms') {
    send(client, {
      type: 'room_list',
      rooms: listPublicRooms(),
      playersOnline: clients.size,
      queueSize: quickQueue.length
    });
    return;
  }

  if (type === 'quick_match') {
    if (msg.profile) client.profile = sanitizeProfile(msg.profile);
    leaveCurrentRoom(client);
    removeFromQueue(client.id);
    const mode = VALID_MODES.has(msg.mode) ? msg.mode : 'online_dm';
    const mapIdx = Math.floor(clamp(msg.mapIdx, 0, 4, 0));
    const variant = VALID_VARIANTS.has(msg.variant) ? msg.variant : 'standard';
    quickQueue.push({ clientId: client.id, mode, mapIdx, variant, joinedAt: Date.now() });
    send(client, { type: 'queue_status', queued: true, mode, queueSize: quickQueue.length });
    tryMatchQuickQueue();
    return;
  }

  if (type === 'cancel_queue') {
    removeFromQueue(client.id);
    send(client, { type: 'queue_status', queued: false, queueSize: quickQueue.length });
    return;
  }

  if (type === 'create_room') {
    if (msg.profile) client.profile = sanitizeProfile(msg.profile);
    removeFromQueue(client.id);
    leaveCurrentRoom(client);
    const room = createRoomFor(client, msg);
    if (room) {
      send(client, { type: 'room_joined', slot: 1, room: serializeRoom(room), matchedVia: 'create' });
    }
    return;
  }

  if (type === 'join_room') {
    if (msg.profile) client.profile = sanitizeProfile(msg.profile);
    const code = typeof msg.code === 'string' ? msg.code.trim().toUpperCase() : '';
    if (!/^[A-Z0-9]{4}$/.test(code)) {
      sendError(client, 'INVALID_CODE', 'Room code must be 4 letters/numbers (example: A7K4).');
      return;
    }
    if (client.roomCode === code) {
      const currentRoom = rooms.get(code);
      if (currentRoom) {
        const slot = getSlot(currentRoom, client.id);
        if (slot) {
          send(client, { type: 'room_joined', slot, room: serializeRoom(currentRoom), matchedVia: 'join' });
          return;
        }
      }
      client.roomCode = null;
    }
    const room = rooms.get(code);
    if (!room) {
      sendError(client, 'ROOM_NOT_FOUND', 'No room found with code "' + code + '".');
      return;
    }
    if (room.status === 'playing') {
      sendError(client, 'MATCH_IN_PROGRESS', 'Room "' + code + '" is already in a match.');
      return;
    }
    if (room.slots[1] && room.slots[2]) {
      sendError(client, 'ROOM_FULL', 'Room "' + code + '" is full (2/2 players).');
      return;
    }
    removeFromQueue(client.id);
    leaveCurrentRoom(client);
    const slot = !room.slots[1] ? 1 : 2;
    room.slots[slot] = client.id;
    room.ready[slot] = false;
    room.lastActivityAt = Date.now();
    client.roomCode = code;
    const serialized = serializeRoom(room);
    send(client, { type: 'room_joined', slot, room: serialized, matchedVia: 'join' });
    broadcastRoom(room, { type: 'room_update', room: serialized }, client.id);
    return;
  }

  if (type === 'leave_room') {
    removeFromQueue(client.id);
    leaveCurrentRoom(client, 'left');
    send(client, { type: 'room_left' });
    return;
  }

  if (!client.roomCode) return;
  const room = rooms.get(client.roomCode);
  if (!room) { client.roomCode = null; return; }
  const mySlot = getSlot(room, client.id);
  if (!mySlot) return;
  room.lastActivityAt = Date.now();

  if (type === 'update_room') {
    if (room.hostId !== client.id || room.status !== 'waiting') return;
    if (VALID_MODES.has(msg.mode)) room.mode = msg.mode;
    if (msg.mapIdx !== undefined) room.mapIdx = Math.floor(clamp(msg.mapIdx, 0, 4, room.mapIdx));
    if (VALID_VARIANTS.has(msg.variant)) room.variant = msg.variant;
    if (msg.fragLimit !== undefined) room.fragLimit = Math.floor(clamp(msg.fragLimit, 3, 30, room.fragLimit));
    if (typeof msg.isPublic === 'boolean') room.isPublic = msg.isPublic;
    room.ready = { 1: false, 2: false };
    broadcastRoom(room, { type: 'room_update', room: serializeRoom(room) });
    return;
  }

  if (type === 'set_ready') {
    if (room.status !== 'waiting') return;
    room.ready[mySlot] = !!msg.ready;
    broadcastRoom(room, { type: 'room_update', room: serializeRoom(room) });
    if (room.slots[1] && room.slots[2] && room.ready[1] && room.ready[2]) {
      startRoomMatch(room);
    }
    return;
  }

  if (type === 'rematch_vote') {
    if (room.status !== 'ended' && room.status !== 'waiting') return;
    room.rematch[mySlot] = true;
    broadcastRoom(room, { type: 'rematch_status', rematch: room.rematch, room: serializeRoom(room) });
    if (room.slots[1] && room.slots[2] && room.rematch[1] && room.rematch[2]) {
      room.status = 'waiting';
      startRoomMatch(room);
    }
    return;
  }

  if (room.status !== 'playing') return;
  const opp = getOpponent(room, client.id);

  if (type === 'state') {
    const x = clamp(msg.x, -120, 120, 0);
    const y = clamp(msg.y, -10, 60, 3);
    const z = clamp(msg.z, -120, 120, 0);
    const yaw = clamp(msg.yaw, -100, 100, 0);
    const pitch = clamp(msg.pitch, -2, 2, 0);
    const st = room.combat[mySlot];
    if (st) { st.x = x; st.y = y; st.z = z; }
    if (opp) {
      send(opp, {
        type: 'opp_state',
        slot: mySlot,
        t: Date.now(),
        x, y, z, yaw, pitch,
        vx: clamp(msg.vx, -60, 60, 0),
        vy: clamp(msg.vy, -60, 60, 0),
        vz: clamp(msg.vz, -60, 60, 0),
        wpn: Math.floor(clamp(msg.wpn, 0, 7, 1)),
        muzzle: !!msg.muzzle,
        hp: st ? st.hp : 100,
        armor: st ? st.armor : 50
      });
    }
    return;
  }

  if (type === 'shot') {
    if (opp) {
      send(opp, {
        type: 'opp_shot',
        slot: mySlot,
        wpn: Math.floor(clamp(msg.wpn, 0, 7, 1)),
        alt: !!msg.alt,
        ox: clamp(msg.ox, -120, 120, 0),
        oy: clamp(msg.oy, -10, 60, 3),
        oz: clamp(msg.oz, -120, 120, 0),
        dx: clamp(msg.dx, -1, 1, 0),
        dy: clamp(msg.dy, -1, 1, 0),
        dz: clamp(msg.dz, -1, 1, -1),
        isShock: !!msg.isShock,
        hx: Number.isFinite(Number(msg.hx)) ? clamp(msg.hx, -120, 120, 0) : null,
        hy: Number.isFinite(Number(msg.hy)) ? clamp(msg.hy, -10, 60, 3) : null,
        hz: Number.isFinite(Number(msg.hz)) ? clamp(msg.hz, -120, 120, 0) : null
      });
    }
    return;
  }

  if (type === 'hit' && room.mode === 'online_dm') {
    const victimSlot = mySlot === 1 ? 2 : 1;
    const atk = room.combat[mySlot];
    const vic = room.combat[victimSlot];
    if (!atk || !vic || !atk.alive || !vic.alive) return;

    const now = Date.now();
    if (now - atk.lastHitMs < 35) return;
    atk.lastHitMs = now;

    const headshot = !!msg.headshot;
    const rawWeaponId = Number(msg.weaponId);
    const weaponId = Number.isInteger(rawWeaponId) && rawWeaponId >= 0 && rawWeaponId <= 5
      ? String(rawWeaponId)
      : 'wpn';
    const requested = Number(msg.dmg);
    if (Number.isFinite(requested) && requested > HIT_DAMAGE_CAP) return;
    const dmg = Math.round(clamp(msg.dmg, 1, HIT_DAMAGE_CAP, 20));

    const abs = Math.min(vic.armor, dmg * 0.65);
    vic.armor = Math.max(0, Math.round((vic.armor - abs) * 10) / 10);
    vic.hp = Math.max(0, Math.round((vic.hp - (dmg - abs)) * 10) / 10);

    broadcastRoom(room, {
      type: 'damage',
      attackerSlot: mySlot,
      victimSlot,
      dmg,
      headshot,
      weaponId,
      hp: Math.ceil(vic.hp),
      armor: Math.ceil(vic.armor),
      srcX: atk.x,
      srcZ: atk.z
    });

    if (vic.hp <= 0) {
      vic.alive = false;
      atk.frags += 1;
      vic.deaths += 1;

      const killerClient = clients.get(room.slots[mySlot]);
      const victimClient = clients.get(room.slots[victimSlot]);
      broadcastRoom(room, {
        type: 'kill',
        killerSlot: mySlot,
        victimSlot,
        killerName: killerClient ? killerClient.profile.callsign : 'P' + mySlot,
        victimName: victimClient ? victimClient.profile.callsign : 'P' + victimSlot,
        weaponId,
        headshot,
        scores: {
          1: room.combat[1].frags,
          2: room.combat[2].frags
        },
        fragLimit: room.fragLimit
      });

      if (atk.frags >= room.fragLimit) {
        room.status = 'ended';
        room.rematch = { 1: false, 2: false };
        broadcastRoom(room, {
          type: 'match_end',
          winnerSlot: mySlot,
          reason: 'frag_limit',
          scores: {
            1: room.combat[1].frags,
            2: room.combat[2].frags
          },
          room: serializeRoom(room)
        });
      } else {
        const sp = SPAWN_POINTS[(atk.frags + vic.deaths + victimSlot) % SPAWN_POINTS.length];
        const perk = victimClient ? VALID_PERKS[victimClient.profile.perk] : VALID_PERKS.balanced;
        vic.hp = perk.hp;
        vic.armor = perk.armor;
        vic.alive = true;
        vic.lastHitMs = 0;
        vic.x = sp.x; vic.y = sp.y; vic.z = sp.z;
        broadcastRoom(room, {
          type: 'respawn',
          slot: victimSlot,
          x: sp.x, y: sp.y, z: sp.z, yaw: sp.yaw,
          hp: vic.hp, armor: vic.armor
        });
      }
    }
    return;
  }

  if (type === 'pickup') {
    const pType = typeof msg.pickupType === 'string' ? msg.pickupType : '';
    const idx = Math.floor(clamp(msg.pickupIdx, 0, 64, -1));
    const st = room.combat[mySlot];
    const now = Date.now();
    if (!room.claimedPickups) room.claimedPickups = new Map();
    if (idx < 0 || idx > MAX_PICKUP_IDX || !VALID_PICKUP_TYPES.has(pType)) return;
    const lockUntil = room.claimedPickups.get(idx) || 0;
    if (now < lockUntil) return;
    room.claimedPickups.set(idx, now + PICKUP_LOCK_MS);
    if (st && st.alive) {
      if (pType === 'medkit') st.hp = Math.max(st.hp, Math.min(Math.max(100, st.maxHp), st.hp + 30));
      else if (pType === 'mega') st.hp = Math.min(200, st.hp + 60);
      else if (pType === 'armor') st.armor = Math.min(100, st.armor + 50);
      else if (pType === 'shield') st.armor = Math.min(200, st.armor + 100);
    }
    if (opp && idx >= 0) {
      send(opp, { type: 'pickup_taken', slot: mySlot, pickupIdx: idx, pickupType: pType });
    }
    return;
  }

  if (room.mode === 'online_coop' && opp) {
    if (type === 'coop_sync' && mySlot === 1) {
      send(opp, {
        type: 'coop_sync',
        frags: Math.floor(clamp(msg.frags, 0, 999, 0)),
        wave: Math.floor(clamp(msg.wave, 1, 99, 1)),
        portalOpen: !!msg.portalOpen,
        enemies: Array.isArray(msg.enemies) ? msg.enemies.slice(0, 16) : []
      });
    } else if (type === 'coop_hit_enemy' && mySlot === 2) {
      send(opp, {
        type: 'coop_hit_enemy',
        enemyIdx: Math.floor(clamp(msg.enemyIdx, 0, 32, -1)),
        dmg: clamp(msg.dmg, 1, 400, 20),
        hs: !!msg.hs
      });
    } else if (type === 'coop_complete' && mySlot === 1) {
      room.status = 'ended';
      room.rematch = { 1: false, 2: false };
      broadcastRoom(room, {
        type: 'match_end',
        winnerSlot: 0,
        reason: 'coop_clear',
        scores: { 1: Math.floor(clamp(msg.frags, 0, 999, 0)), 2: 0 },
        room: serializeRoom(room)
      });
    }
  }
}

function createServer() {
  const server = http.createServer((req, res) => {
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
    if (req.method === 'OPTIONS') {
      res.writeHead(204);
      res.end();
      return;
    }

    const urlPath = (req.url || '/').split('?')[0];
    if (req.method === 'GET' && urlPath === '/health') {
      const body = JSON.stringify({
        ok: true,
        service: 'phobos99-matchmaker',
        version: VERSION,
        uptimeSec: Math.floor((Date.now() - startedAt) / 1000),
        playersOnline: clients.size,
        roomsOpen: listPublicRooms().length,
        roomsTotal: rooms.size,
        queueSize: quickQueue.length
      });
      res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8', 'Cache-Control': 'no-store' });
      res.end(body);
      return;
    }

    if (req.method === 'GET' && urlPath === '/api/rooms') {
      const body = JSON.stringify({
        rooms: listPublicRooms(),
        playersOnline: clients.size,
        queueSize: quickQueue.length
      });
      res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8', 'Cache-Control': 'no-store' });
      res.end(body);
      return;
    }

    if (req.method === 'GET' && urlPath === '/') {
      const body = JSON.stringify({
        service: "Phobos Tournament '99 Matchmaking Server",
        version: VERSION,
        endpoints: ['/health', '/api/rooms'],
        websocket: 'Connect via ws:// or wss:// on this host'
      });
      res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
      res.end(body);
      return;
    }

    res.writeHead(404, { 'Content-Type': 'application/json; charset=utf-8' });
    res.end(JSON.stringify({ error: 'Not found' }));
  });

  const wss = new WebSocketServer({ server, maxPayload: MAX_PAYLOAD_BYTES });

  wss.on('connection', (ws, req) => {
    const ip = getClientIp(req);
    const curIpCount = ipCounts.get(ip) || 0;
    if (clients.size >= MAX_CLIENTS || curIpCount >= MAX_PER_IP) {
      ws.close(1013, 'Server busy or too many connections from IP');
      return;
    }
    ipCounts.set(ip, curIpCount + 1);

    const id = crypto.randomBytes(6).toString('hex');
    const client = {
      id,
      ws,
      ip,
      alive: true,
      roomCode: null,
      profile: sanitizeProfile({}),
      rateTokens: RATE_LIMIT_BURST,
      rateLastMs: Date.now(),
      rateViolations: 0
    };
    clients.set(id, client);

    ws.on('pong', () => { client.alive = true; });

    ws.on('message', (data) => {
      if (!consumeRateToken(client)) {
        if (client.rateViolations > 20) {
          ws.close(1008, 'Rate limit exceeded');
        }
        return;
      }
      let parsed;
      try {
        parsed = JSON.parse(typeof data === 'string' ? data : data.toString('utf8'));
      } catch (_) {
        sendError(client, 'BAD_JSON', 'Invalid JSON message.');
        return;
      }
      handleMessage(client, parsed);
    });

    ws.on('close', () => {
      removeFromQueue(client.id);
      leaveCurrentRoom(client, 'disconnected');
      clients.delete(client.id);
      const c = (ipCounts.get(ip) || 1) - 1;
      if (c <= 0) ipCounts.delete(ip); else ipCounts.set(ip, c);
    });

    ws.on('error', () => {
      try { ws.terminate(); } catch (_) {}
    });
  });

  const hbTimer = setInterval(() => {
    const now = Date.now();
    for (const client of clients.values()) {
      if (!client.alive) {
        try { client.ws.terminate(); } catch (_) {}
        continue;
      }
      client.alive = false;
      try { client.ws.ping(); } catch (_) {}
    }
    for (const [code, room] of rooms.entries()) {
      if (now - room.lastActivityAt > IDLE_ROOM_TTL_MS) {
        broadcastRoom(room, { type: 'error', code: 'ROOM_EXPIRED', message: 'Room expired due to inactivity.' });
        for (const slot of [1, 2]) {
          const cid = room.slots[slot];
          if (cid && clients.has(cid)) clients.get(cid).roomCode = null;
        }
        rooms.delete(code);
      }
    }
  }, HEARTBEAT_MS);
  hbTimer.unref();

  server.on('close', () => clearInterval(hbTimer));
  return { server, wss };
}

if (require.main === module) {
  const { server } = createServer();
  server.listen(PORT, HOST, () => {
    console.log('[Phobos99 Matchmaker v' + VERSION + '] listening on http://' + HOST + ':' + PORT + ' (WS + /health + /api/rooms)');
  });
}

module.exports = { createServer };
