package com.noxworld.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;

public class MainActivity extends Activity {
    private static final String GS_JSON_URL = "https://script.google.com/macros/s/AKfycbyTAbJLXlHqGxKINnZU6mqi7qZ3MpQ6uSk4y47S2vumpoIRMnuuxuqMeK97L9qdkj66Aw/exec?format=json";
    private static final int REQ_MIC = 101;
    private WebView webView;
    private LinearLayout statusBox;
    private TextView statusText;
    private Button retryBtn;
    private PermissionRequest pendingPermission;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#090b22"));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#090b22"));
        webView.setVisibility(View.GONE);
        root.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        statusBox = new LinearLayout(this);
        statusBox.setOrientation(LinearLayout.VERTICAL);
        statusBox.setGravity(Gravity.CENTER);
        statusBox.setPadding(64, 64, 64, 64);

        TextView title = new TextView(this);
        title.setText("NOX World");
        title.setTextSize(28f);
        title.setTextColor(Color.parseColor("#ffcf4a"));
        title.setGravity(Gravity.CENTER);

        statusText = new TextView(this);
        statusText.setText("Menghubungkan ke server...");
        statusText.setTextSize(15f);
        statusText.setTextColor(Color.parseColor("#b7b9e0"));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 24, 0, 36);

        retryBtn = new Button(this);
        retryBtn.setText("Coba lagi");
        retryBtn.setVisibility(View.GONE);
        retryBtn.setOnClickListener(v -> ambilDanBuka());

        statusBox.addView(title);
        statusBox.addView(statusText);
        statusBox.addView(retryBtn);
        root.addView(statusBox, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        setContentView(root);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
                if (host.endsWith("trycloudflare.com")
                        || host.endsWith("script.google.com")
                        || host.endsWith("googleusercontent.com")
                        || host.endsWith("sites.google.com")) {
                    return false;
                }
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                return true;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                WebView temp = new WebView(MainActivity.this);
                temp.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                        view.loadUrl(req.getUrl().toString());
                        return true;
                    }
                });
                ((WebView.WebViewTransport) resultMsg.obj).setWebView(temp);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> {
                    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        request.grant(request.getResources());
                    } else {
                        pendingPermission = request;
                        requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
                    }
                });
            }
        });

        if (savedInstanceState != null) {
            statusBox.setVisibility(View.GONE);
            webView.setVisibility(View.VISIBLE);
            webView.restoreState(savedInstanceState);
        } else {
            ambilDanBuka();
        }
    }

    private String kunciPerangkat() {
        SharedPreferences sp = getSharedPreferences("nox", MODE_PRIVATE);
        String k = sp.getString("nox_perangkat", null);
        if (k == null || k.length() < 32) {
            byte[] buf = new byte[24];
            new SecureRandom().nextBytes(buf);
            StringBuilder sb = new StringBuilder();
            for (byte b : buf) sb.append(String.format("%02x", b));
            k = sb.toString();
            sp.edit().putString("nox_perangkat", k).apply();
        }
        return k;
    }

    private String fetchText(String urlStr) throws Exception {
        String current = urlStr;
        for (int i = 0; i < 6; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) throw new Exception("Redirect kosong");
                current = loc;
                continue;
            }
            if (code != 200) {
                conn.disconnect();
                throw new Exception("HTTP " + code);
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            conn.disconnect();
            return sb.toString();
        }
        throw new Exception("Terlalu banyak redirect");
    }

    private void ambilDanBuka() {
        runOnUiThread(() -> {
            statusBox.setVisibility(View.VISIBLE);
            webView.setVisibility(View.GONE);
            retryBtn.setVisibility(View.GONE);
            statusText.setText("Menghubungkan ke server...");
        });
        new Thread(() -> {
            try {
                String body = fetchText(GS_JSON_URL);
                JSONObject obj = new JSONObject(body);
                String tunnelUrl = obj.optString("url", "").trim().replaceAll("/+$", "");
                if (!tunnelUrl.startsWith("https://")) {
                    throw new Exception("Server belum aktif");
                }
                String fullUrl = tunnelUrl + "/#perangkat=" + kunciPerangkat();
                runOnUiThread(() -> {
                    statusBox.setVisibility(View.GONE);
                    webView.setVisibility(View.VISIBLE);
                    webView.loadUrl(fullUrl);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    statusText.setText("Server belum aktif atau tidak terjangkau.");
                    retryBtn.setVisibility(View.VISIBLE);
                });
            }
        }).start();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_MIC && pendingPermission != null) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pendingPermission.grant(pendingPermission.getResources());
            } else {
                pendingPermission.deny();
            }
            pendingPermission = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.getVisibility() == View.VISIBLE && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }
}
