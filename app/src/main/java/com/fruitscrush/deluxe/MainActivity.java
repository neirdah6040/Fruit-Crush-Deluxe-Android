package com.fruitscrush.deluxe;

import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.media.MediaPlayer;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.view.ViewGroup;
import java.io.IOException;

public class MainActivity extends Activity {
    private WebView webView;
    private MediaPlayer music;
    private boolean gameScene = false;
    private boolean musicEnabled = true;

    private void initMusic() {
        if (music != null) return;
        try {
            android.content.res.AssetFileDescriptor afd = getAssets().openFd("music.mp3");
            music = new MediaPlayer();
            music.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            music.setLooping(true);
            music.prepare();
            music.setVolume(gameScene ? 0.025f : 0.75f, gameScene ? 0.025f : 0.75f);
        } catch (Exception e) { android.util.Log.e("FruitCrush", "Music setup failed", e); }
    }

    public class AndroidMusicBridge {
        @JavascriptInterface public void play(final boolean game) {
            runOnUiThread(() -> {
                gameScene = game;
                musicEnabled = true;
                initMusic();
                if (music != null) {
                    float vol = gameScene ? 0.025f : 0.75f;
                    music.setVolume(vol, vol);
                    if (!music.isPlaying()) music.start();
                }
            });
        }
        @JavascriptInterface public void setGameVolume(final boolean game) {
            runOnUiThread(() -> {
                gameScene = game;
                if (music != null) {
                    float vol = game ? 0.025f : 0.75f;
                    music.setVolume(vol, vol);
                }
            });
        }
        @JavascriptInterface public void stop() {
            runOnUiThread(() -> {
                musicEnabled = false;
                if (music != null && music.isPlaying()) music.pause();
            });
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        initMusic();
        webView = new WebView(this);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(true);
        webView.addJavascriptInterface(new AndroidMusicBridge(), "AndroidMusic");
        webView.setLayoutParams(new ViewGroup.LayoutParams(-1,-1));
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }
    @Override public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        if (webView != null) webView.invalidate();
        // La musique native continue sans redemarrage pendant la rotation.
    }
    @Override protected void onDestroy() {
        if (music != null) { music.release(); music = null; }
        super.onDestroy();
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
