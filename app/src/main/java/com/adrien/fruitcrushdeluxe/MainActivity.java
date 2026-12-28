package com.adrien.fruitcrushdeluxe;
import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.media.MediaPlayer;
import android.content.res.AssetFileDescriptor;
public class MainActivity extends Activity {
 private WebView game;
 private MediaPlayer music;
 private boolean gameVolume=true;
 private void setVolume(){if(music!=null){float v=gameVolume?0.025f:0.75f;music.setVolume(v,v);}}
 private void ensureMusic(){if(music!=null)return;try{AssetFileDescriptor fd=getAssets().openFd("music.mp3");music=new MediaPlayer();music.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());fd.close();music.setLooping(true);music.prepare();setVolume();}catch(Exception e){android.util.Log.e("FruitCrush","Music initialization",e);}}
 public class MusicBridge {
  @JavascriptInterface public void play(boolean inGame){runOnUiThread(()->{gameVolume=inGame;ensureMusic();setVolume();if(music!=null&&!music.isPlaying())music.start();});}
  @JavascriptInterface public void setGameVolume(boolean inGame){runOnUiThread(()->{gameVolume=inGame;setVolume();});}
  @JavascriptInterface public void stop(){runOnUiThread(()->{if(music!=null&&music.isPlaying())music.pause();});}
 }

 @Override public void onCreate(Bundle state){super.onCreate(state);game=new WebView(this);game.setWebViewClient(new WebViewClient(){@Override public void onPageFinished(WebView view,String url){super.onPageFinished(view,url);view.evaluateJavascript("if(window.resumeGameAudio)window.resumeGameAudio()",null);}});game.addJavascriptInterface(new MusicBridge(),"AndroidMusic");game.setWebChromeClient(new WebChromeClient());WebSettings settings=game.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(true);settings.setMediaPlaybackRequiresUserGesture(false);settings.setDefaultTextEncodingName("UTF-8");getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);setContentView(game);if(state==null || game.restoreState(state)==null){game.loadUrl("file:///android_asset/index.html");}}
 @Override protected void onSaveInstanceState(Bundle out){game.saveState(out);super.onSaveInstanceState(out);}
 @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);game.onResume();game.postDelayed(()->game.evaluateJavascript("window.restoreAudioAfterRotation&&window.restoreAudioAfterRotation()",null),300);}
 @Override public void onBackPressed(){if(game.canGoBack())game.goBack();else super.onBackPressed();}
 @Override protected void onResume(){super.onResume();if(game!=null){game.onResume();game.postDelayed(()->game.evaluateJavascript("window.restoreAudioAfterRotation&&window.restoreAudioAfterRotation()",null),200);}
 }
 @Override protected void onDestroy(){if(music!=null){music.release();music=null;}game.destroy();super.onDestroy();}
}
