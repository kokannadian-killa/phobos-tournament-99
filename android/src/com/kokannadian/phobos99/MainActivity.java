package com.kokannadian.phobos99;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Offline WebView wrapper for PHOBOS TOURNAMENT '99.
 * The game files are bundled in assets/www and served from the virtual https origin
 * https://appassets.androidplatform.net/ so WebGL and localStorage behave like a normal web page.
 */
public class MainActivity extends Activity {
    static final String TAG = "Phobos99";
    static final String HOST = "appassets.androidplatform.net";
    static final String START_URL = "https://" + HOST + "/index.html";

    private WebView web;

    private static final String ESC =
        "window.dispatchEvent(new KeyboardEvent('keydown',{code:'Escape',key:'Escape',bubbles:true}));" +
        "window.dispatchEvent(new KeyboardEvent('keyup',{code:'Escape',key:'Escape',bubbles:true}));";

    // Runs when the Android Back button is pressed.
    private static final String BACK_JS =
        "(function(){" +
        "var vis=function(id){var e=document.getElementById(id);return !!e&&!e.classList.contains('hidden');};" +
        "if(vis('pauseModal')){var r=document.getElementById('btnResume');if(r){r.click();}return 'resumed';}" +
        "if(vis('endModal')){var m=document.getElementById('btnEndMenu');if(m){m.click();}return 'menu';}" +
        "if(vis('titleModal')){return 'exit';}" +
        ESC +
        "return 'paused';})()";

    // Runs when the app goes to the background: pause an active match.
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
            @Override public boolean onLongClick(View v) { return true; }
        });

        setContentView(web);
        hideSystemUi();

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(START_URL);
        }
    }

    @SuppressWarnings("deprecation")
    private void hideSystemUi() {
        View d = getWindow().getDecorView();
        d.setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    protected void onPause() {
        web.evaluateJavascript(AUTOPAUSE_JS, null);
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        hideSystemUi();
    }

    @Override
    protected void onDestroy() {
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.getRepeatCount() == 0) handleBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void handleBack() {
        web.evaluateJavascript(BACK_JS, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (value != null && value.contains("exit")) {
                    finish();
                }
            }
        });
    }

    /** Serves bundled game files from assets/www under a fixed https origin; blocks everything else. */
    private class LocalAssetClient extends WebViewClient {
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

        private boolean isText(String mime) {
            return mime.startsWith("text/") || mime.contains("javascript") || mime.contains("json") || mime.contains("svg");
        }

        private String mimeFor(String p) {
            String l = p.toLowerCase();
            if (l.endsWith(".html")) return "text/html";
            if (l.endsWith(".js")) return "application/javascript";
            if (l.endsWith(".css")) return "text/css";
            if (l.endsWith(".json")) return "application/json";
            if (l.endsWith(".png")) return "image/png";
            if (l.endsWith(".jpg") || l.endsWith(".jpeg")) return "image/jpeg";
            if (l.endsWith(".svg")) return "image/svg+xml";
            if (l.endsWith(".webp")) return "image/webp";
            if (l.endsWith(".ogg")) return "audio/ogg";
            if (l.endsWith(".mp3")) return "audio/mpeg";
            if (l.endsWith(".wav")) return "audio/wav";
            if (l.endsWith(".woff2")) return "font/woff2";
            return "application/octet-stream";
        }
    }
}
