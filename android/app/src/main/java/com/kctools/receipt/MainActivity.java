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
import android.net.Uri;
import android.view.ViewGroup;

public class MainActivity extends Activity {
    private WebView webView;

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
                view.evaluateJavascript(
                    "(function(){try{var logo=document.querySelector('.company-logo');if(logo){logo.src='file:///android_asset/logo.png';logo.style.display='block';}if(!navigator.share){Object.defineProperty(navigator,'share',{value:function(d){KCNative.share((d&&d.text)||document.body.innerText);return Promise.resolve();}});}window.print=function(){KCNative.printReceipt();};}catch(e){}})();",
                    null
                );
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
