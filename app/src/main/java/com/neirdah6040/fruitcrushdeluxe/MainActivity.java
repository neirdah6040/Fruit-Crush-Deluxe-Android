package com.neirdah6040.fruitcrushdeluxe;

import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.content.res.AssetFileDescriptor;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.graphics.Color;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;
    private TextView diagnostic;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static MediaPlayer player;
    private static boolean musicEnabled = true;
    private static boolean inGame = false;
    private static final Object AUDIO_LOCK = new Object();
    private int rotations = 0;
    private int bridgePlays = 0;
    private String lastEvent = "Ouverture";
    private long lastEventTime = System.currentTimeMillis();
    private boolean expanded = true;

    private void event(String text) {
        lastEvent = text;
        lastEventTime = System.currentTimeMillis();
        Log.i("FruitCrushAudioDiag", text);
        refreshDiagnostic();
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.setKeepScreenOn(true);
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface public void play(boolean game) {
                runOnUiThread(() -> {
                    bridgePlays++;
                    inGame = game;
                    musicEnabled = true;
                    ensurePlaying();
                    event("JS play(" + game + ")");
                });
            }
            @JavascriptInterface public void setGameVolume(boolean game) {
                runOnUiThread(() -> { inGame = game; applyVolume(); event("JS volume(" + game + ")"); });
            }
            @JavascriptInterface public void stop() {
                runOnUiThread(() -> { musicEnabled = false; pauseMusic(); event("JS stop()"); });
            }
        }, "AndroidMusic");
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface public void exitGame() { runOnUiThread(() -> finish()); }
        }, "AndroidGame");

        FrameLayout frame = new FrameLayout(this);
        frame.addView(web, new FrameLayout.LayoutParams(-1, -1));
        diagnostic = new TextView(this);
        diagnostic.setTextColor(Color.WHITE);
        diagnostic.setBackgroundColor(0xDF142338);
        diagnostic.setTextSize(12);
        int padding = (int)(8 * getResources().getDisplayMetrics().density);
        diagnostic.setPadding(padding, padding, padding, padding);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
        frame.addView(diagnostic, lp);
        diagnostic.setOnClickListener(v -> { expanded = !expanded; refreshDiagnostic(); });
        setContentView(frame);
        ensurePlaying();
        web.loadUrl("file:///android_asset/index.html");
        handler.post(new Runnable() {
            @Override public void run() {
                if (diagnostic == null) return;
                refreshDiagnostic();
                handler.postDelayed(this, 500);
            }
        });
    }

    private void refreshDiagnostic() {
        if (diagnostic == null) return;
        boolean playing = false;
        int position = -1;
        synchronized (AUDIO_LOCK) {
            try { if (player != null) { playing = player.isPlaying(); position = player.getCurrentPosition()/1000; } }
            catch (Exception ignored) { }
        }
        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
        int volume = am == null ? -1 : am.getStreamVolume(AudioManager.STREAM_MUSIC);
        String label = "AUDIO DIAG | " + (playing ? "LECTURE" : "ARRET") + " | " + position + "s";
        if (expanded) label += "\nMusique activee: " + musicEnabled
            + " | scene: " + (inGame ? "jeu" : "menu")
            + "\nVolume telephone: " + volume
            + " | rotations: " + rotations
            + " | appels JS play: " + bridgePlays
            + "\nDernier evenement: " + lastEvent
            + " (il y a " + ((System.currentTimeMillis()-lastEventTime)/1000) + "s)"
            + "\nTouchez ce panneau pour reduire";
        diagnostic.setText(label);
    }

    private void ensurePlaying() {
        synchronized (AUDIO_LOCK) {
            if (!musicEnabled) return;
            try {
                if (player == null) {
                    AssetFileDescriptor fd = getAssets().openFd("background_music.mp3");
                    MediaPlayer mp = new MediaPlayer();
                    try {
                        mp.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
                        mp.setLooping(true);
                        mp.prepare();
                        player = mp;
                    } finally { fd.close(); }
                }
                applyVolume();
                if (!player.isPlaying()) player.start();
            } catch (Exception e) { Log.e("FruitCrushAudioDiag", "Unable to play", e); }
        }
    }
    private void applyVolume() {
        synchronized (AUDIO_LOCK) {
            try { if (player != null) { float v = inGame ? 0.025f : 0.75f; player.setVolume(v,v); } }
            catch (Exception e) { Log.e("FruitCrushAudioDiag", "Volume error", e); }
        }
    }
    private void pauseMusic() {
        synchronized (AUDIO_LOCK) {
            try { if (player != null && player.isPlaying()) player.pause(); }
            catch (Exception e) { Log.e("FruitCrushAudioDiag", "Pause error", e); }
        }
    }
    @Override public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        rotations++;
        applyVolume();
        event("Rotation detectee");
    }
    @Override protected void onResume() {
        super.onResume();
        ensurePlaying();
        event("onResume");
    }
    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        diagnostic = null;
        if (web != null) { web.destroy(); web = null; }
        if (isFinishing()) synchronized (AUDIO_LOCK) {
            if (player != null) { player.release(); player = null; }
        }
        super.onDestroy();
    }
}
