# Phobos Tournament '99 — Matchmaking & Online Server (v2.4.2)

Lightweight, self-hostable Node.js + WebSocket matchmaking and real-time game server for **Phobos Tournament '99**.

Copyright (c) 2026 Kaine Mathew Couture. All Rights Reserved.

## What It Provides
- **Quick Match Queue**: Pairs players automatically by mode (`1v1 Deathmatch` or `2P Co-Op`).
- **Private & Public Rooms**: Short 4-character room codes (e.g. `A7K4`) and a live public Room Browser.
- **Lobby & Ready System**: Syncs Fighter Profiles (callsign, armor skin, accent color, perk), host map/mode settings, Ready-up, and instant Rematch.
- **Real-Time Match Sync**:
  - **1v1 Deathmatch**: Server-authoritative HP, shield absorption, damage, kills, respawns, and frag-limit win detection.
  - **2P Co-Op**: Host-relayed monster wave & exit portal sync.
- **Diagnostics & Safety**: `GET /health`, `GET /api/rooms`, ping/pong RTT, WebSocket heartbeat timeouts, payload caps, input sanitization, and per-client rate limiting.

## Quick Start (Local / Self-Hosted)

Requires **Node.js 18+**.

```bash
cd server
npm install
npm start
```

By default it listens on `0.0.0.0:8787`:
- Health check: `http://localhost:8787/health`
- Public room list: `http://localhost:8787/api/rooms`
- WebSocket URL for players: `ws://localhost:8787` (or `wss://your-domain` when behind HTTPS/TLS)

### Environment Variables
| Variable | Default | Description |
| --- | --- | --- |
| `PORT` | `8787` | HTTP + WebSocket listen port |
| `HOST` | `0.0.0.0` | Bind interface |
| `MAX_CLIENTS` | `200` | Max concurrent WebSocket players |
| `MAX_PER_IP` | `16` | Max concurrent connections per IP |
| `MAX_ROOMS` | `100` | Max simultaneous rooms |

## Docker

```bash
cd server
docker build -t phobos99-matchmaker .
docker run -d --name phobos99-server -p 8787:8787 --restart unless-stopped phobos99-matchmaker
```

## Deploying to a Hosted Platform (HTTPS / `wss://`)

Android WebView and HTTPS web pages require **`wss://`** (TLS) for internet servers. Any standard Node.js or Docker host that terminates TLS automatically works out of the box:

- **Render** (Web Service): Point at repo root, set Root Directory to `server`, Build Command `npm install`, Start Command `npm start`. Render provides `wss://<your-service>.onrender.com` automatically.
- **Railway**: Deploy from GitHub repo, set Root Directory to `server`. Railway detects the `Dockerfile` or `package.json` and exposes `wss://<your-app>.up.railway.app`.
- **Fly.io**: Run `fly launch` inside `server/` (uses the included `Dockerfile`, port `8787`) for `wss://<your-app>.fly.dev`.
- **Own VPS (Caddy / Nginx)**: Run `npm start` behind Caddy or Nginx with a Let's Encrypt certificate forwarding WebSocket upgrades (`Upgrade` / `Connection`) to `127.0.0.1:8787`.

### Hosted server (live)

The official server runs on Render's free plan:

- HTTPS: `https://phobos99-matchmaker.onrender.com` (health check `/health`)
- WebSocket: `wss://phobos99-matchmaker.onrender.com`
- Settings: Root Directory `server`, Build `npm install`, Start `npm start`, health check `/health`, region Oregon, environment variable `MAX_PER_IP=200`.

Since v2.4.2 the game uses this address by default and connects when the online screen opens. A free Render server sleeps after 15 idle minutes and takes about a minute to wake; the game then shows "Waking the server, this can take about a minute. Retrying automatically..." and retries for up to 90 seconds.

`MAX_PER_IP` is raised to 200 (the same as `MAX_CLIENTS`) because connections arrive through Render's proxy and can share one counted IP. The global limit of 200 connections and the per-connection message rate limits still apply.

Players who host their own server can type its address in the SERVER field on the online screen (saved for future launches), for example `wss://<your-host>`.
