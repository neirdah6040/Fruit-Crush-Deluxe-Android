package com.neirdah6040.fruitcrushdeluxe;
import android.app.Activity;import android.os.Bundle;import android.content.res.Configuration;import android.media.MediaPlayer;import android.webkit.WebView;import android.webkit.WebViewClient;import android.webkit.WebChromeClient;import android.webkit.JavascriptInterface;
public class MainActivity extends Activity {
 private WebView web;private MediaPlayer music;private boolean game=false,enabled=true;
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setMediaPlaybackRequiresUserGesture(false);web.setWebViewClient(new WebViewClient());web.setWebChromeClient(new WebChromeClient());web.addJavascriptInterface(new Object(){@JavascriptInterface public void play(boolean g){runOnUiThread(()->{game=g;enabled=true;playMusic();});}@JavascriptInterface public void setGameVolume(boolean g){runOnUiThread(()->{game=g;volume();});}@JavascriptInterface public void stop(){runOnUiThread(()->{enabled=false;if(music!=null&&music.isPlaying())music.pause();});}},"AndroidMusic");web.addJavascriptInterface(new Object(){@JavascriptInterface public void exitGame(){runOnUiThread(()->finish());}},"AndroidGame");setContentView(web);playMusic();web.loadUrl("file:///android_asset/index.html");}
 private void playMusic(){if(!enabled)return;if(music==null){try{android.content.res.AssetFileDescriptor fd=getAssets().openFd("background_music.mp3");music=new MediaPlayer();music.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());fd.close();music.setLooping(true);music.prepare();}catch(Exception e){android.util.Log.e("FruitCrush","Music initialization failed",e);music=null;return;}}volume();if(!music.isPlaying())music.start();}
 private void volume(){if(music!=null){float v=game?.025f:.75f;music.setVolume(v,v);}}
 @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);if(enabled)playMusic();}
 @Override protected void onResume(){super.onResume();if(web!=null){web.postDelayed(()->{if(enabled)playMusic();},250);}}
 @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus&&enabled)playMusic();}
 @Override protected void onDestroy(){if(web!=null)web.destroy();if(music!=null)music.release();super.onDestroy();}
}
