package com.neirdah6040.fruitcrushdeluxe;
import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.media.MediaPlayer;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.view.View;
import android.view.WindowManager;

public class MainActivity extends Activity {
 private WebView game;
 private MediaPlayer music;
 private boolean enabled=false;
 private boolean inGame=false;
 private void fullscreen(){getWindow().getDecorView().setSystemUiVisibility(5894 | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);}
 private void applyVolume(){if(music!=null){float v=inGame?0.025f:0.75f;music.setVolume(v,v);}}
 private void ensureMusic(){runOnUiThread(()->{if(!enabled)return;if(music==null){music=MediaPlayer.create(MainActivity.this, com.neirdah6040.fruitcrushdeluxe.R.raw.background_music);if(music==null)return;music.setLooping(true);}applyVolume();if(!music.isPlaying())music.start();});}
 public class MusicBridge {
  @JavascriptInterface public void play(boolean gameScene){inGame=gameScene;enabled=true;ensureMusic();}
  @JavascriptInterface public void setGameVolume(boolean gameScene){inGame=gameScene;runOnUiThread(()->applyVolume());}
  @JavascriptInterface public void stop(){enabled=false;runOnUiThread(()->{if(music!=null&&music.isPlaying())music.pause();});}
 }
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);fullscreen();game=new WebView(this);game.setBackgroundColor(0xff240b51);WebSettings settings=game.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(true);settings.setMediaPlaybackRequiresUserGesture(false);game.addJavascriptInterface(new MusicBridge(),"AndroidMusic");setContentView(game);game.loadUrl("file:///android_asset/index.html");}
 @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);fullscreen();/* Keep the same WebView and audio instance. */}
 @Override protected void onResume(){super.onResume();fullscreen();if(enabled)ensureMusic();if(game!=null)game.onResume();}
 @Override protected void onPause(){if(game!=null)game.onPause();super.onPause();}
 @Override protected void onDestroy(){if(game!=null){game.destroy();game=null;}if(music!=null){music.release();music=null;}super.onDestroy();}
 @Override public void onBackPressed(){if(game!=null&&game.canGoBack())game.goBack();else super.onBackPressed();}
}
