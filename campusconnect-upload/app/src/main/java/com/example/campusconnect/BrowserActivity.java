package com.example.campusconnect;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;

import com.example.campusconnect.databinding.ActivityBrowserBinding;

/** Mini browser built on WebView. */
public class BrowserActivity extends ToolActivity {

    // Replace HOME_URL with your own website when you have one.
    private static final String HOME_URL = "https://github.com/abdulshakoor6437";
    private static final String PORTAL_URL = "file:///android_asset/portal.html";

    private ActivityBrowserBinding binding;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityBrowserBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setUpScreen(binding.getRoot(), binding.toolbarTool);

        WebView web = binding.webView;
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);

        OnBackPressedCallback webBack = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                web.goBack();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, webBack);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String scheme = request.getUrl().getScheme();
                if ("https".equals(scheme) || "http".equals(scheme) || "file".equals(scheme)) {
                    return false;
                }
                openExternally(request.getUrl());
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                binding.etUrl.setText(url);
            }

            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                webBack.setEnabled(view.canGoBack());
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {
                binding.progressBar.setProgress(progress);
                binding.progressBar.setVisibility(progress < 100 ? View.VISIBLE : View.INVISIBLE);
            }
        });

        binding.etUrl.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                load(binding.etUrl.getText().toString().trim());
                return true;
            }
            return false;
        });
        binding.btnBack.setOnClickListener(v -> {
            if (web.canGoBack()) {
                web.goBack();
            }
        });
        binding.btnForward.setOnClickListener(v -> {
            if (web.canGoForward()) {
                web.goForward();
            }
        });
        binding.btnReload.setOnClickListener(v -> web.reload());
        binding.btnHome.setOnClickListener(v -> web.loadUrl(HOME_URL));
        binding.btnPortal.setOnClickListener(v -> web.loadUrl(PORTAL_URL));

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(PORTAL_URL);
        }
    }

    private void load(String input) {
        if (input.isEmpty()) {
            return;
        }
        String url;
        if (input.startsWith("https://")) {
            url = input;
        } else if (input.startsWith("http://")) {
            url = "https://" + input.substring("http://".length());
        } else if (input.contains(".") && !input.contains(" ")) {
            url = "https://" + input;
        } else {
            url = "https://www.google.com/search?q=" + Uri.encode(input);
        }
        binding.webView.loadUrl(url);
    }

    private void openExternally(Uri uri) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.err_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        binding.webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        binding.webView.destroy();
        super.onDestroy();
    }
}
