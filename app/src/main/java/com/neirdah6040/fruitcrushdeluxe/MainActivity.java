package com.neirdah6040.fruitcrushdeluxe;

import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.media.MediaPlayer;
import android.content.res.AssetFileDescriptor;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.os.Handler;
import android.os.Looper;

public class MainActivity extends Activity {

    private WebView web;

    private static MediaPlayer player;
    private static boolean musicEnabled = true;
    private static boolean inGame = false;

    private static final Object AUDIO_LOCK = new Object();

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private long lastRotation = 0;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        web = new WebView(this);

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings()
                .setMediaPlaybackRequiresUserGesture(false);

        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());

        web.setKeepScreenOn(true);

        web.addJavascriptInterface(new Object() {

            @JavascriptInterface
            public void play(boolean game) {
                runOnUiThread(() -> {
                    inGame = game;
                    musicEnabled = true;
                    ensurePlaying();
                });
            }

            @JavascriptInterface
            public void setGameVolume(boolean game) {
                runOnUiThread(() -> {
                    inGame = game;
                    applyVolume();
                });
            }

            @JavascriptInterface
            public void stop() {
                runOnUiThread(() -> {

                    long elapsed =
                            System.currentTimeMillis()
                            - lastRotation;

                    // Ignorer les pauses provoquees
                    // juste apres une rotation.
                    if (elapsed < 2500) {
                        ensurePlaying();
                        return;
                    }

                    musicEnabled = false;
                    pauseMusic();
                });
            }

        }, "AndroidMusic");

        web.addJavascriptInterface(new Object() {

            @JavascriptInterface
            public void exitGame() {
                runOnUiThread(() -> finish());
            }

        }, "AndroidGame");

        setContentView(web);

        ensurePlaying();

        web.loadUrl(
            "file:///android_asset/index.html"
        );
    }

    private void ensurePlaying() {

        synchronized (AUDIO_LOCK) {

            if (!musicEnabled) return;

            try {

                if (player == null) {

                    AssetFileDescriptor fd =
                        getAssets().openFd(
                            "background_music.mp3"
                        );

                    MediaPlayer mp = new MediaPlayer();

                    try {

                        mp.setDataSource(
                            fd.getFileDescriptor(),
                            fd.getStartOffset(),
                            fd.getLength()
                        );

                        mp.setLooping(true);
                        mp.prepare();

                        player = mp;

                    } finally {
                        fd.close();
                    }
                }

                applyVolume();

                if (!player.isPlaying()) {
                    player.start();
                }

            } catch (Exception e) {

                Log.e(
                    "FruitCrushAudio",
                    "Unable to play music",
                    e
                );
            }
        }
    }

    private void applyVolume() {

        synchronized (AUDIO_LOCK) {

            if (player != null) {

                float volume =
                    inGame ? 0.025f : 0.75f;

                player.setVolume(volume, volume);
            }
        }
    }

    private void pauseMusic() {

        synchronized (AUDIO_LOCK) {

            try {

                if (player != null
                        && player.isPlaying()) {

                    player.pause();
                }

            } catch (IllegalStateException e) {

                Log.w(
                    "FruitCrushAudio",
                    "Pause failed",
                    e
                );
            }
        }
    }

    @Override
    public void onConfigurationChanged(
            Configuration configuration) {

        super.onConfigurationChanged(configuration);

        lastRotation = System.currentTimeMillis();

        // Conserver le lecteur existant.
        applyVolume();

        // Verifier immediatement la lecture.
        ensurePlaying();

        // Nouvelle verification apres la rotation.
        handler.postDelayed(() -> {
            ensurePlaying();
        }, 300);

        handler.postDelayed(() -> {
            ensurePlaying();
        }, 1000);

        handler.postDelayed(() -> {
            ensurePlaying();
        }, 2200);
    }

    @Override
    protected void onResume() {

        super.onResume();

        ensurePlaying();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        if (web != null) {
            web.destroy();
            web = null;
        }

        if (isFinishing()) {

            synchronized (AUDIO_LOCK) {

                if (player != null) {

                    player.release();
                    player = null;
                }
            }
        }

        super.onDestroy();
    }
}
