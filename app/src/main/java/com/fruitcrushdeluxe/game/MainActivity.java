package com.fruitcrushdeluxe.game;
import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
public class MainActivity extends Activity {
  private WebView web;
  @Override public void onCreate(Bundle state) { super.onCreate(state);
    web = new WebView(this); web.setWebViewClient(new WebViewClient()); web.setWebChromeClient(new WebChromeClient());
    WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true); s.setMediaPlaybackRequiresUserGesture(false);
    setContentView(web); web.loadUrl("file:///android_asset/index.html");
  }
  @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);}
  @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
  @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}
