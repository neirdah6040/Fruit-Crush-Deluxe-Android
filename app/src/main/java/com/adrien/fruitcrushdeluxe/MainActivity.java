package com.adrien.fruitcrushdeluxe;
import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
public class MainActivity extends Activity {
 private WebView game;
 @Override public void onCreate(Bundle state){super.onCreate(state);game=new WebView(this);game.setWebViewClient(new WebViewClient());game.setWebChromeClient(new WebChromeClient());WebSettings settings=game.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(true);settings.setMediaPlaybackRequiresUserGesture(false);settings.setDefaultTextEncodingName("UTF-8");setContentView(game);if(state==null || game.restoreState(state)==null){game.loadUrl("file:///android_asset/index.html");}}
 @Override protected void onSaveInstanceState(Bundle out){game.saveState(out);super.onSaveInstanceState(out);}
 @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);}
 @Override public void onBackPressed(){if(game.canGoBack())game.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){game.destroy();super.onDestroy();}
}
