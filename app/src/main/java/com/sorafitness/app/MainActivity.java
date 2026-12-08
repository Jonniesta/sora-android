package com.sorafitness.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.ValueCallback;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
  private static final int PICK_BACKUP = 110;
  private static final int SAVE_BACKUP = 111;
  private WebView web;
  private ValueCallback<Uri[]> fileCallback;
  private byte[] pendingBackup;

  public class NativeBridge {
    @JavascriptInterface public void saveBackup(String json) {
      if (json == null) return;
      pendingBackup = json.getBytes(StandardCharsets.UTF_8);
      runOnUiThread(() -> {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "sora-backup.json");
        startActivityForResult(intent, SAVE_BACKUP);
      });
    }
  }

  @Override public void onCreate(Bundle saved) {
    super.onCreate(saved);
    getWindow().setStatusBarColor(0xff10283b);
    getWindow().setNavigationBarColor(0xff10283b);
    web = new WebView(this);
    setContentView(web);
    WebSettings settings = web.getSettings();
    settings.setJavaScriptEnabled(true);
    settings.setDomStorageEnabled(true);
    settings.setAllowFileAccess(false);
    settings.setAllowContentAccess(true);
    settings.setMediaPlaybackRequiresUserGesture(true);
    web.addJavascriptInterface(new NativeBridge(), "SoraAndroid");

    final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
      .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
    web.setWebViewClient(new WebViewClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        return loader.shouldInterceptRequest(request.getUrl());
      }
      @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        Uri u = request.getUrl();
        if ("appassets.androidplatform.net".equals(u.getHost())) return false;
        if ("http".equals(u.getScheme()) || "https".equals(u.getScheme())) {
          // Permit inline video / API requests; ordinary link navigation opens the browser.
          startActivity(new Intent(Intent.ACTION_VIEW, u)); return true;
        }
        return false;
      }
    });
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
        if (fileCallback != null) fileCallback.onReceiveValue(null);
        fileCallback = callback;
        try { startActivityForResult(params.createIntent(), PICK_BACKUP); return true; }
        catch (Exception ex) { fileCallback = null; return false; }
      }
    });
    web.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");
  }

  @Override protected void onActivityResult(int request, int result, Intent data) {
    super.onActivityResult(request, result, data);
    if (request == PICK_BACKUP) {
      if (fileCallback != null) {
        fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
        fileCallback = null;
      }
    } else if (request == SAVE_BACKUP && result == RESULT_OK && data != null && pendingBackup != null) {
      try (OutputStream stream = getContentResolver().openOutputStream(data.getData())) {
        if (stream == null) throw new Exception("No output stream");
        stream.write(pendingBackup);
        Toast.makeText(this,"Sora backup saved",Toast.LENGTH_SHORT).show();
      } catch (Exception error) {
        Toast.makeText(this,"Backup could not be saved",Toast.LENGTH_LONG).show();
      } finally { pendingBackup = null; }
    }
  }
  @Override public void onBackPressed() {
    if (web.canGoBack()) web.goBack(); else super.onBackPressed();
  }
}
