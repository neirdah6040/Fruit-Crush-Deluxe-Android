package com.neirdah6040.fruitcrushdeluxe;
import android.app.Activity;import android.os.Bundle;import android.content.res.Configuration;import android.media.MediaPlayer;import android.webkit.WebView;import android.webkit.WebViewClient;import android.webkit.WebChromeClient;import android.webkit.JavascriptInterface;
public class MainActivity extends Activity {
 private WebView web;private MediaPlayer music;private boolean game=false,enabled=true;
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setMediaPlaybackRequiresUserGesture(false);web.setWebViewClient(new WebViewClient());web.setWebChromeClient(new WebChromeClient());web.addJavascriptInterface(new Object(){@JavascriptInterface public void play(boolean g){runOnUiThread(()->{game=g;enabled=true;playMusic();});}@JavascriptInterface public void setGameVolume(boolean g){runOnUiThread(()->{game=g;volume();});}@JavascriptInterface public void stop(){runOnUiThread(()->{enabled=false;if(music!=null&&music.isPlaying())music.pause();});}},"AndroidMusic");web.addJavascriptInterface(new Object(){@JavascriptInterface public void exitGame(){runOnUiThread(()->finish());}},"AndroidGame");setContentView(web);web.loadUrl("file:///android_asset/index.html");}
 private void playMusic(){if(!enabled)return;if(music==null){music=MediaPlayer.create(this,R.raw.background_music);if(music==null)return;music.setLooping(true);}volume();if(!music.isPlaying())music.start();}
 private void volume(){if(music!=null){float v=game?.025f:.75f;music.setVolume(v,v);}}
 @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);}
 @Override protected void onDestroy(){if(web!=null)web.destroy();if(music!=null)music.release();super.onDestroy();}
}
