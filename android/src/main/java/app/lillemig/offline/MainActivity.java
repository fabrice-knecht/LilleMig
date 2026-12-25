package app.lillemig.offline;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.widget.FrameLayout;
import java.io.ByteArrayInputStream;

public final class MainActivity extends Activity {
    private static final String DOCUMENT = "file:///android_asset/lillemig.html";
    private WebView page;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout frame = new FrameLayout(this);
        frame.setFitsSystemWindows(true);
        page = new WebView(this);
        frame.addView(page);
        setContentView(frame);
        WebView.setWebContentsDebuggingEnabled(false);
        WebSettings settings = page.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        settings.setBlockNetworkLoads(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager.getInstance().setAcceptCookie(false);
        page.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest request) { return true; }
            @Override public boolean shouldOverrideUrlLoading(WebView w, String url) { return true; }
            @Override public WebResourceResponse shouldInterceptRequest(WebView w, WebResourceRequest request) {
                if (DOCUMENT.equals(request.getUrl().toString()) || "data".equals(request.getUrl().getScheme())) return null;
                return new WebResourceResponse("text/plain", "UTF-8", 403, "Blocked", null, new ByteArrayInputStream(new byte[0]));
            }
        });
        // Packaged android_asset URLs work even with ordinary filesystem access disabled.
        page.loadUrl(DOCUMENT);
    }

    @Override protected void onPause() { if (page != null) page.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (page != null) page.onResume(); }
    @Override protected void onDestroy() {
        if (page != null) { ((FrameLayout) page.getParent()).removeView(page); page.destroy(); }
        super.onDestroy();
    }
}
