package com.kctools.receipt;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.content.Intent;
import android.content.Context;
import android.graphics.Color;
import android.print.PrintManager;
import android.print.PrintDocumentAdapter;
import android.annotation.SuppressLint;
import android.util.Base64;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.OutputStream;
import android.widget.Toast;
import android.view.ViewGroup;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

public class MainActivity extends Activity {
    private WebView webView;
    private String logoDataUrl = "";

    private String loadBundledLogo() {
        try {
            InputStream in = getAssets().open("logo.png");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            in.close();
            return "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) { return ""; }
    }

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logoDataUrl = loadBundledLogo();
        getWindow().setStatusBarColor(Color.rgb(6,75,50));
        getWindow().setNavigationBarColor(Color.BLACK);
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setAllowFileAccess(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setSupportZoom(true);
        webView.addJavascriptInterface(new AppBridge(), "KCNative");
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                String script = "(function(){try{" +
                    "var logo=document.querySelector('.company-logo');" +
                    "var customBrand=null;try{customBrand=JSON.parse(localStorage.getItem('kcCompanyBrand')||'null');}catch(e){}" +
                    "if(logo && !(customBrand && customBrand.logo)){" +
                    (logoDataUrl.isEmpty() ? "" : "logo.src='" + logoDataUrl + "';") +
                    "logo.style.display='block';logo.style.width='120px';logo.style.height='auto';logo.style.objectFit='contain';}" +
                    "if(!navigator.share){Object.defineProperty(navigator,'share',{value:function(d){KCNative.share((d&&d.text)||document.body.innerText);return Promise.resolve();}});}" +
                    "window.print=function(){KCNative.printReceipt();};" +
                    "}catch(e){}})();";
                view.evaluateJavascript(script, null);
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        setContentView(webView, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (savedInstanceState != null) webView.restoreState(savedInstanceState);
        else webView.loadUrl("https://jamilumukhtar2019-jpg.github.io/kc-tools-receipt-maker/");
    }

    private class AppBridge {
        @JavascriptInterface public void share(String text) {
            runOnUiThread(() -> {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_TEXT, text == null ? "" : text);
                startActivity(Intent.createChooser(send, "Share KC TOOLS receipt"));
            });
        }
        @JavascriptInterface public void printReceipt() {
            runOnUiThread(() -> {
                PrintManager manager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                if (manager != null && webView != null) {
                    PrintDocumentAdapter adapter = webView.createPrintDocumentAdapter("KC-TOOLS-Receipt");
                    manager.print("KC TOOLS Receipt", adapter, null);
                }
            });
        }

        @JavascriptInterface public void saveJpeg(String dataUrl, String filename) {
            runOnUiThread(() -> {
                try {
                    int comma = dataUrl.indexOf(",");
                    if (comma < 0) throw new IllegalArgumentException("Invalid image data");
                    byte[] bytes = Base64.decode(dataUrl.substring(comma + 1), Base64.DEFAULT);
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Images.Media.DISPLAY_NAME, filename == null ? "KC-TOOLS-Receipt.jpg" : filename);
                    values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                    values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/KC TOOLS Receipts");
                    Uri imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                    if (imageUri == null) throw new IllegalStateException("Could not create image file");
                    try (OutputStream stream = getContentResolver().openOutputStream(imageUri)) {
                        if (stream == null) throw new IllegalStateException("Could not write image");
                        stream.write(bytes);
                    }
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("image/jpeg");
                    send.putExtra(Intent.EXTRA_STREAM, imageUri);
                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(send, "Share receipt JPEG"));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Could not save JPEG: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
