package com.kokannadian.phobos99;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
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
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Offline WebView wrapper for PHOBOS TOURNAMENT '99 (v2.0.0 - 2028 Ready).
 * Serves assets/www from https://appassets.androidplatform.net/ with zero network permissions,
 * plus native Android TextToSpeech announcer and VibrationEffect haptics via window.PhobosNative.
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

    private static final String ESC =
        "window.dispatchEvent(new KeyboardEvent('keydown',{code:'Escape',key:'Escape',bubbles:true}));" +
        "window.dispatchEvent(new KeyboardEvent('keyup',{code:'Escape',key:'Escape',bubbles:true}));";

    private static final String BACK_JS =
        "(function(){" +
        "var vis=function(id){var e=document.getElementById(id);return !!e&&!e.classList.contains('hidden');};" +
        "if(vis('pauseModal')){var r=document.getElementById('btnResume');if(r){r.click();}return 'resumed';}" +
        "if(vis('endModal')){var m=document.getElementById('btnEndMenu');if(m){m.click();}return 'menu';}" +
        "if(vis('titleModal')){return 'exit';}" +
        ESC +
        "return 'paused';})()";

    private static final String AUTOPAUSE_JS =
        "(function(){var vis=function(id){var e=document.getElementById(id);return !!e&&!e.classList.contains('hidden');};" +
        "if(vis('titleModal')||vis('pauseModal')||vis('endModal')){return 'noop';}" +
        ESC + "return 'paused';})()";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);

        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        initTts();

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setTextZoom(100);

        web.addJavascriptInterface(new PhobosBridge(), "PhobosNative");
        web.setWebViewClient(new LocalAssetClient());
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage cm) {
                Log.d(TAG, "console: " + cm.message() + " @" + cm.lineNumber());
                return true;
            }
        });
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
        public void speak(final String text) {
            if (!ttsReady || tts == null || text == null || text.trim().isEmpty()) return;
            try {
                tts.speak(text.trim(), TextToSpeech.QUEUE_FLUSH, null, "phobos_ann_" + System.currentTimeMillis());
            } catch (Throwable ignored) {}
        }

        @JavascriptInterface
        public void haptic(final String type) {
            if (vibrator == null || !vibrator.hasVibrator()) return;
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
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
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
                    finish();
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

    private final class LocalAssetClient extends WebViewClient {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri u = request.getUrl();
            if (!HOST.equals(u.getHost())) {
                return new WebResourceResponse("text/plain", "utf-8", 403, "Blocked",
                    new HashMap<String, String>(), new ByteArrayInputStream(new byte[0]));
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
            return !HOST.equals(request.getUrl().getHost());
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
