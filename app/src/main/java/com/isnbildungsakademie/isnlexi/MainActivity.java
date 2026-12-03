package com.isnbildungsakademie.isnlexi;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "isn_lexi_preferences";
    private static final String URL_KEY = "base_url";
    private static final String PLACEHOLDER = "YOUR-DOMAIN.example";
    private WebView webView;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String savedUrl = getSharedPreferences(PREFS, MODE_PRIVATE).getString(URL_KEY, "");
        String configuredUrl = BuildConfig.BASE_URL;
        if (!savedUrl.isEmpty()) {
            openWebView(savedUrl);
        } else if (configuredUrl != null && !configuredUrl.contains(PLACEHOLDER)) {
            openWebView(configuredUrl);
        } else {
            showSetupScreen("");
        }
    }

    private void showSetupScreen(String current) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(28), dp(36), dp(28), dp(28));
        root.setBackgroundColor(Color.rgb(244, 247, 251));

        TextView title = new TextView(this);
        title.setText("ISN Lexi");
        title.setTextColor(Color.rgb(11, 37, 69));
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title, fullWidthWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("Uygulamayı cPanel adresinize bağlayın");
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = fullWidthWrap();
        subParams.setMargins(0, dp(8), 0, dp(28));
        root.addView(subtitle, subParams);

        EditText urlInput = new EditText(this);
        urlInput.setHint("https://alanadiniz.com/isn-lexi/");
        urlInput.setText(current);
        urlInput.setSingleLine(true);
        urlInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        root.addView(urlInput, fullWidthWrap());

        Button save = new Button(this);
        save.setText("Uygulamayı aç");
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, -2);
        buttonParams.setMargins(0, dp(16), 0, 0);
        root.addView(save, buttonParams);

        TextView note = new TextView(this);
        note.setText("cPanel kurulumundan sonra tarayıcı adresini eksiksiz girin. Örnek: https://site.com/isn-lexi/");
        note.setTextColor(Color.GRAY);
        note.setTextSize(13);
        LinearLayout.LayoutParams noteParams = fullWidthWrap();
        noteParams.setMargins(0, dp(18), 0, 0);
        root.addView(note, noteParams);

        save.setOnClickListener(v -> {
            String url = normalizeUrl(urlInput.getText().toString());
            if (url == null) {
                Toast.makeText(this, "Geçerli bir http:// veya https:// cPanel adresi girin.", Toast.LENGTH_LONG).show();
                return;
            }
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(URL_KEY, url).apply();
            openWebView(url);
        });
        setContentView(root);
    }

    private void openWebView(String url) {
        String normalized = normalizeUrl(url);
        if (normalized == null) {
            showSetupScreen("");
            return;
        }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        root.addView(progressBar, new LinearLayout.LayoutParams(-1, dp(3)));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setBuiltInZoomControls(false);
        webView.getSettings().setDisplayZoomControls(false);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                return !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()));
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
                progressBar.setProgress(newProgress);
            }
        });
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        webView.loadUrl(normalized);
    }

    private String normalizeUrl(String raw) {
        if (raw == null) return null;
        String url = raw.trim();
        if (url.isEmpty()) return null;
        if (!url.startsWith("http://") && !url.startsWith("https://")) url = "https://" + url;
        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!(scheme.equals("http") || scheme.equals("https")) || uri.getHost() == null) return null;
        return url.endsWith("/") ? url : url + "/";
    }

    private LinearLayout.LayoutParams fullWidthWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
