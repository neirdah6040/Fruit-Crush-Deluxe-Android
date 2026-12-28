package com.adrien.fruitcrushdeluxe;
import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
public class MainActivity extends Activity {
 private WebView game;
 @Override public void onCreate(Bundle state){super.onCreate(state);game=new WebView(this);game.setWebViewClient(new WebViewClient());game.setWebChromeClient(new WebChromeClient());WebSettings settings=game.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(true);settings.setMediaPlaybackRequiresUserGesture(false);settings.setDefaultTextEncodingName("UTF-8");getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);setContentView(game);if(state==null || game.restoreState(state)==null){game.loadUrl("file:///android_asset/index.html");}}
 @Override protected void onSaveInstanceState(Bundle out){game.saveState(out);super.onSaveInstanceState(out);}
 @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);game.onResume();game.postDelayed(()->game.evaluateJavascript("window.restoreAudioAfterRotation&&window.restoreAudioAfterRotation()",null),300);}
 @Override public void onBackPressed(){if(game.canGoBack())game.goBack();else super.onBackPressed();}
 @Override protected void onResume(){super.onResume();if(game!=null){game.onResume();game.postDelayed(()->game.evaluateJavascript("window.restoreAudioAfterRotation&&window.restoreAudioAfterRotation()",null),200);}
 }
 @Override protected void onDestroy(){game.destroy();super.onDestroy();}
}
