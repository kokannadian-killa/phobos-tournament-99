package com.kokannadian.phobos99;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * WebView wrapper for PHOBOS TOURNAMENT '99 (v2.4.0 - Offline + Hosted Online Multiplayer, EH-i STUDIOS branding).
 * Serves assets/www from https://appassets.androidplatform.net/ with optional WebSocket online multiplayer (prefers wss://),
 * exposes both window.PhobosNative (TTS announcer + typed haptics) and window.AndroidBridge (vibrate),
 * and supports API 30+ WindowInsetsController, API 33+ Predictive Back, and double-back-to-exit.
 */
public class MainActivity extends Activity {
    static final String TAG = "Phobos99";
    static final String HOST = "appassets.androidplatform.net";
    static final String START_URL = "https://" + HOST + "/index.html";

    private WebView web;
    private TextToSpeech tts;
    private volatile boolean ttsReady = false;
    private Vibrator vibrator;
    private OnBackInvokedCallback backCallback;
    private long lastBackPressMs = 0L;

    private static final String ESC =
        "window.dispatchEvent(new KeyboardEvent('keydown',{code:'Escape',key:'Escape',bubbles:true}));" +
        "window.dispatchEvent(new KeyboardEvent('keyup',{code:'Escape',key:'Escape',bubbles:true}));";

    private static final String BACK_JS =
        "(function(){" +
        "var vis=function(id){var e=document.getElementById(id);return !!e&&!e.classList.contains('hidden');};" +
        "if(vis('onlineModal')){var oc=document.getElementById('btnCloseOnline');if(oc){oc.click();}return 'online';}" +
        "if(vis('profileModal')){var c=document.getElementById('btnCancelProfile');if(c){c.click();}return 'profile';}" +
        "if(vis('pauseModal')){var r=document.getElementById('btnResume');if(r){r.click();}return 'resumed';}" +
        "if(vis('endModal')){var m=document.getElementById('btnEndMenu');if(m){m.click();}return 'menu';}" +
        "if(vis('titleModal')){return 'exit';}" +
        ESC +
        "return 'paused';})()";

    private static final String AUTOPAUSE_JS =
        "(function(){var vis=function(id){var e=document.getElementById(id);return !!e&&!e.classList.contains('hidden');};" +
        "if(vis('titleModal')||vis('pauseModal')||vis('endModal')||vis('profileModal')||vis('onlineModal')){return 'noop';}" +
        ESC + "return 'paused';})()";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }

        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        initTts();

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        web.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setTextZoom(100);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            s.setOffscreenPreRaster(true);
        }

        PhobosBridge bridge = new PhobosBridge();
        web.addJavascriptInterface(bridge, "PhobosNative");
        web.addJavascriptInterface(bridge, "AndroidBridge");
        web.setWebViewClient(new LocalAssetClient());
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage cm) {
                Log.d(TAG, "console: " + cm.message() + " @" + cm.lineNumber());
                return true;
            }

            // v2.4.0: links with target="_blank" request a new window; route them to the external browser.
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                final WebView probe = new WebView(view.getContext());
                probe.setWebViewClient(new WebViewClient() {
                    private boolean handled = false;
                    private void route(WebView v, Uri u) {
                        if (handled) return;
                        handled = true;
                        openExternal(u);
                        v.stopLoading();
                        v.post(new Runnable() { @Override public void run() { v.destroy(); } });
                    }
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                        route(v, request.getUrl());
                        return true;
                    }
                    // Fallback: some WebView versions load the new window's first URL without calling shouldOverrideUrlLoading.
                    @Override
                    public void onPageStarted(WebView v, String url, android.graphics.Bitmap favicon) {
                        if (url != null && !"about:blank".equals(url)) route(v, Uri.parse(url));
                    }
                });
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(probe);
                resultMsg.sendToTarget();
                return true;
            }
        });
        web.getSettings().setSupportMultipleWindows(true);
        web.getSettings().setJavaScriptCanOpenWindowsAutomatically(false);
        web.setLongClickable(false);
        web.setHapticFeedbackEnabled(false);
        web.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) { return true; }
        });

        setContentView(web);
        enterImmersive();

        if (Build.VERSION.SDK_INT >= 33) {
            backCallback = new OnBackInvokedCallback() {
                @Override
                public void onBackInvoked() {
                    handleBackNavigation();
                }
            };
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, backCallback);
        }

        web.loadUrl(START_URL);
    }

    private void initTts() {
        try {
            tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
                @Override
                public void onInit(int status) {
                    if (status == TextToSpeech.SUCCESS && tts != null) {
                        int res = tts.setLanguage(Locale.US);
                        if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                            tts.setPitch(0.58f);
                            tts.setSpeechRate(0.90f);
                            ttsReady = true;
                        }
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "TTS unavailable", t);
        }
    }

    private final class PhobosBridge {
        @JavascriptInterface
        public boolean isNative() {
            return true;
        }

        @JavascriptInterface
        public boolean isAndroidApp() {
            return true;
        }

        @JavascriptInterface
        public void speak(final String text) {
            if (!ttsReady || tts == null || text == null || text.trim().isEmpty()) return;
            try {
                tts.speak(text.trim(), TextToSpeech.QUEUE_FLUSH, null, "phobos_ann_" + System.currentTimeMillis());
            } catch (Throwable ignored) {}
        }

        @JavascriptInterface
        public void vibrate(final int ms) {
            doVibrate(Math.max(10, Math.min(250, ms)), VibrationEffect.DEFAULT_AMPLITUDE);
        }

        @JavascriptInterface
        public void haptic(final String type) {
            long ms = 14;
            int amp = 120;
            if ("fire".equals(type)) { ms = 10; amp = 95; }
            else if ("hit".equals(type)) { ms = 14; amp = 135; }
            else if ("crit".equals(type)) { ms = 32; amp = 220; }
            else if ("dash".equals(type)) { ms = 22; amp = 165; }
            else if ("pain".equals(type)) { ms = 44; amp = 210; }
            else if ("explosion".equals(type)) { ms = 60; amp = 255; }
            else if ("medal".equals(type)) { ms = 38; amp = 190; }
            else if ("pickup".equals(type)) { ms = 16; amp = 120; }
            doVibrate(ms, amp);
        }

        private void doVibrate(long ms, int amp) {
            if (vibrator == null || !vibrator.hasVibrator()) return;
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, amp));
                } else {
                    vibrator.vibrate(ms);
                }
            } catch (Throwable ignored) {}
        }
    }

    private void enterImmersive() {
        View decor = getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
            );
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) enterImmersive();
    }

    @Override
    protected void onPause() {
        if (web != null) {
            web.evaluateJavascript(AUTOPAUSE_JS, null);
            web.onPause();
        }
        if (tts != null) {
            try { tts.stop(); } catch (Throwable ignored) {}
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        enterImmersive();
    }

    @Override
    protected void onDestroy() {
        if (Build.VERSION.SDK_INT >= 33 && backCallback != null) {
            try { getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback); } catch (Throwable ignored) {}
        }
        if (tts != null) {
            try { tts.stop(); tts.shutdown(); } catch (Throwable ignored) {}
            tts = null;
            ttsReady = false;
        }
        if (web != null) {
            web.loadUrl("about:blank");
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    private void handleBackNavigation() {
        if (web == null) {
            finish();
            return;
        }
        web.evaluateJavascript(BACK_JS, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if ("\"exit\"".equals(value)) {
                    long now = System.currentTimeMillis();
                    if (now - lastBackPressMs < 2000L) {
                        finish();
                    } else {
                        lastBackPressMs = now;
                        Toast.makeText(MainActivity.this, "Press Back again to exit", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        handleBackNavigation();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
            handleBackNavigation();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    /** Opens http/https links in the system browser; other schemes are ignored. */
    private void openExternal(Uri u) {
        if (u == null) return;
        String scheme = u.getScheme();
        if (scheme == null) return;
        scheme = scheme.toLowerCase(Locale.US);
        if (!scheme.equals("http") && !scheme.equals("https")) return;
        if (HOST.equals(u.getHost())) return;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, u);
            i.addCategory(Intent.CATEGORY_BROWSABLE);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            Log.w(TAG, "No app can open " + u, e);
            Toast.makeText(this, "No browser available to open " + u, Toast.LENGTH_LONG).show();
        }
    }

    private final class LocalAssetClient extends WebViewClient {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri u = request.getUrl();
            if (!HOST.equals(u.getHost())) {
                // Allow configured online multiplayer server requests (HTTPS/WSS) to pass through
                return null;
            }
            String path = u.getPath();
            if (path == null || path.equals("/") || path.isEmpty()) path = "/index.html";
            if (path.contains("..")) return notFound();
            try {
                InputStream in = getAssets().open("www" + path);
                String mime = mimeFor(path);
                Map<String, String> headers = new HashMap<>();
                headers.put("Cache-Control", "no-cache");
                return new WebResourceResponse(mime, isText(mime) ? "utf-8" : null, 200, "OK", headers, in);
            } catch (IOException e) {
                return notFound();
            }
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri u = request.getUrl();
            if (HOST.equals(u.getHost())) return false;
            // v2.4.0: branding links (LIFECRAFT.WORLD, itch.io, Ko-fi) open in the external browser
            openExternal(u);
            return true; // never navigate the game WebView away from the bundled game
        }

        private WebResourceResponse notFound() {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found",
                new HashMap<String, String>(), new ByteArrayInputStream(new byte[0]));
        }

        private String mimeFor(String p) {
            if (p.endsWith(".html")) return "text/html";
            if (p.endsWith(".js")) return "application/javascript";
            if (p.endsWith(".css")) return "text/css";
            if (p.endsWith(".json") || p.endsWith(".webmanifest")) return "application/json";
            if (p.endsWith(".png")) return "image/png";
            if (p.endsWith(".webp")) return "image/webp";
            if (p.endsWith(".svg")) return "image/svg+xml";
            return "application/octet-stream";
        }

        private boolean isText(String m) {
            return m.startsWith("text/") || m.contains("javascript") || m.contains("json") || m.contains("xml");
        }
    }
}
