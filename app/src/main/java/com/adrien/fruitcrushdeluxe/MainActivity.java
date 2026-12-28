package com.adrien.fruitcrushdeluxe;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
public class MainActivity extends Activity {
 private WebView game;
 @Override public void onCreate(Bundle state){super.onCreate(state);game=new WebView(this);game.setWebViewClient(new WebViewClient());game.setWebChromeClient(new WebChromeClient());WebSettings settings=game.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(true);settings.setMediaPlaybackRequiresUserGesture(false);settings.setDefaultTextEncodingName("UTF-8");setContentView(game);game.loadUrl("file:///android_asset/index.html");}
 @Override public void onBackPressed(){if(game.canGoBack())game.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){game.destroy();super.onDestroy();}
}
