package com.tomsadira.deepdown;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;

/** Shows the Deep Down page that ships inside the app. Links and phone numbers open in the phone's own apps. */
public class MainActivity extends Activity {
    private static final String HOME = "file:///android_asset/index.html";
    private WebView web;
    private View top, bottom;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        top = new View(this); bottom = new View(this); web = new WebView(this);
        root.addView(top, new LinearLayout.LayoutParams(-1, 0));
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(bottom, new LinearLayout.LayoutParams(-1, 0));
        setContentView(root);
        if (Build.VERSION.SDK_INT >= 30) {
            Window w = getWindow();
            w.setDecorFitsSystemWindows(false);
            w.setStatusBarColor(Color.TRANSPARENT);
            w.setNavigationBarColor(Color.TRANSPARENT);
            w.setNavigationBarContrastEnforced(false);
            root.setOnApplyWindowInsetsListener((v, in) -> {
                Insets i = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                root.setPadding(i.left, 0, i.right, 0);
                height(top, i.top); height(bottom, i.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        bars(Color.WHITE, Color.WHITE);

        web.getSettings().setJavaScriptEnabled(true);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Bridge(), "DeepDown");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (u.toString().startsWith(HOME)) return false;
                open(new Intent("tel".equals(u.getScheme()) ? Intent.ACTION_DIAL : Intent.ACTION_VIEW, u));
                return true;
            }
        });
        if (state == null || web.restoreState(state) == null) web.loadUrl(HOME);
    }

    private static void height(View v, int h) {
        if (v.getLayoutParams().height == h) return;
        v.getLayoutParams().height = h; v.requestLayout();
    }

    private void open(Intent i) {
        try { startActivity(i); } catch (ActivityNotFoundException ignored) { }
    }

    private void bars(int a, int b) {
        top.setBackgroundColor(a); bottom.setBackgroundColor(b);
        boolean la = Color.luminance(a) > .4, lb = Color.luminance(b) > .4;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            int s = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS, n = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if (c != null) c.setSystemBarsAppearance((la ? s : 0) | (lb ? n : 0), s | n);
        } else {
            getWindow().setStatusBarColor(a); getWindow().setNavigationBarColor(b);
            getWindow().getDecorView().setSystemUiVisibility((la ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0) | (lb ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0));
        }
    }

    private class Bridge {
        @JavascriptInterface public void share(String text) {
            runOnUiThread(() -> open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null)));
        }
        @JavascriptInterface public void bars(String a, String b) {
            runOnUiThread(() -> MainActivity.this.bars(Color.parseColor(a), Color.parseColor(b)));
        }
    }

    @Override protected void onSaveInstanceState(Bundle s) { super.onSaveInstanceState(s); web.saveState(s); }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }

    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }
}
