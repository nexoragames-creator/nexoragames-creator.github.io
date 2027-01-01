package com.nexoragames.slimeskyward;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.MimeTypeMap;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {

    // ====== GAME CACHE OFFLINE & LINK SOSMED (edit di sini bila perlu) ======
    // Pertama kali dibuka (online), seluruh berkas game tersimpan di
    // penyimpanan internal aplikasi. Setelah itu game dimainkan dari
    // cache lokal tersebut: offline total, tanpa koneksi sama sekali.
    private static final String GAME_HOST = "tesaguridesu.com";
    private static final String GAME_PATH_PREFIX = "/games/slime-skyward/";
    private static final String GAME_URL =
            "https://" + GAME_HOST + GAME_PATH_PREFIX + "?lang=en";
    private static final String TIKTOK_URL =
            "https://www.tiktok.com/@nexora_games2026";
    private static final String YOUTUBE_URL =
            "https://youtube.com/@nexora_games2026?si=JD0f0GltOGOvn0UE";
    private static final String WEBSITE_URL =
            "https://tap-apks1.github.io/";
    private static final String TELEGRAM_URL =
            "https://t.me/nexora_games2026";
    // =========================================================

    private static final int ICON_TOGGLE = 0;
    private static final int ICON_TIKTOK = 1;
    private static final int ICON_YOUTUBE = 2;
    private static final int ICON_WEBSITE = 3;
    private static final int ICON_TELEGRAM = 4;

    private WebView webView;
    private FrameLayout root;
    private FrameLayout fullscreenContainer;
    private LinearLayout socialMenu;
    private TextView hintLabel;
    private View loadingOverlay;
    private View errorOverlay;
    private ProgressBar progressBar;
    private boolean menuExpanded = false;
    private boolean firstLoadDone = false;
    private long lastBackPress = 0L;
    private WebChromeClient.CustomViewCallback customViewCallback;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable autoCollapse = new Runnable() {
        @Override public void run() { setMenuExpanded(false); }
    };
    private final Runnable hideHint = new Runnable() {
        @Override public void run() {
            if (hintLabel != null) {
                hintLabel.animate().alpha(0f).setDuration(450)
                        .withEndAction(new Runnable() {
                            @Override public void run() {
                                hintLabel.setVisibility(View.GONE);
                            }
                        }).start();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams attrs = getWindow().getAttributes();
            attrs.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(attrs);
        }

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#070B16"));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#070B16"));
        root.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        fullscreenContainer = new FrameLayout(this);
        fullscreenContainer.setBackgroundColor(Color.BLACK);
        fullscreenContainer.setVisibility(View.GONE);
        root.addView(fullscreenContainer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        buildLoadingOverlay();
        buildErrorOverlay();
        buildSocialOverlay();

        setContentView(root);
        setupWebView();
        applyImmersiveMode();
        loadGame();
        handler.postDelayed(hideHint, 3800);
    }

    // ------------------------------------------------------------------ UI

    private void buildSocialOverlay() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.END);
        container.setElevation(dp(12));

        // Baris atas: label petunjuk + tombol premium (kecil, tidak menghalangi game)
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);

        hintLabel = makeChip("Sosmed");
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        hintParams.rightMargin = dp(7);
        topRow.addView(hintLabel, hintParams);

        SocialIconView toggle = new SocialIconView(this, ICON_TOGGLE);
        toggle.setContentDescription("Buka menu sosial media Nexora Games");
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                handler.removeCallbacks(hideHint);
                hintLabel.setVisibility(View.GONE);
                setMenuExpanded(!menuExpanded);
            }
        });
        topRow.addView(toggle, new LinearLayout.LayoutParams(dp(44), dp(44)));
        container.addView(topRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        // Menu yang mengembang ke bawah hanya saat diketuk
        socialMenu = new LinearLayout(this);
        socialMenu.setOrientation(LinearLayout.VERTICAL);
        socialMenu.setGravity(Gravity.END);
        socialMenu.setVisibility(View.GONE);
        socialMenu.setAlpha(0f);

        socialMenu.addView(makeSocialRow(ICON_TIKTOK, "TikTok", TIKTOK_URL,
                new String[]{"com.zhiliaoapp.musically", "com.ss.android.ugc.trill"}));
        socialMenu.addView(makeSocialRow(ICON_YOUTUBE, "YouTube", YOUTUBE_URL,
                new String[]{"com.google.android.youtube"}));
        socialMenu.addView(makeSocialRow(ICON_WEBSITE, "Website", WEBSITE_URL,
                new String[]{}));
        socialMenu.addView(makeSocialRow(ICON_TELEGRAM, "Telegram", TELEGRAM_URL,
                new String[]{"org.telegram.messenger"}));

        LinearLayout.LayoutParams menuParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        menuParams.topMargin = dp(8);
        container.addView(socialMenu, menuParams);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        params.topMargin = dp(12);
        params.rightMargin = dp(12);
        root.addView(container, params);
    }

    private LinearLayout makeSocialRow(int iconType, String label,
                                       final String url, final String[] packages) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        row.setContentDescription("Buka " + label + " Nexora Games");
        row.setPadding(dp(4), dp(4), 0, dp(4));

        TextView chip = makeChip(label);
        LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        chipParams.rightMargin = dp(7);
        row.addView(chip, chipParams);

        SocialIconView icon = new SocialIconView(this, iconType);
        row.addView(icon, new LinearLayout.LayoutParams(dp(46), dp(46)));

        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                setMenuExpanded(false);
                openExternal(url, packages);
            }
        });
        return row;
    }

    private TextView makeChip(String text) {
        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setTextColor(Color.WHITE);
        chip.setTextSize(12);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setPadding(dp(11), dp(6), dp(11), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(20));
        bg.setColor(Color.parseColor("#D90D1424"));
        bg.setStroke(dp(1), Color.parseColor("#8CF5C451"));
        chip.setBackground(bg);
        chip.setElevation(dp(6));
        return chip;
    }

    private void setMenuExpanded(boolean expand) {
        menuExpanded = expand;
        handler.removeCallbacks(autoCollapse);
        if (expand) {
            socialMenu.setVisibility(View.VISIBLE);
            socialMenu.setTranslationY(-dp(10));
            socialMenu.animate().alpha(1f).translationY(0f).setDuration(220).start();
            // Otomatis menutup agar tidak menghalangi permainan
            handler.postDelayed(autoCollapse, 5000);
        } else {
            socialMenu.animate().alpha(0f).translationY(-dp(10)).setDuration(180)
                    .withEndAction(new Runnable() {
                        @Override public void run() {
                            if (!menuExpanded) socialMenu.setVisibility(View.GONE);
                        }
                    }).start();
        }
    }

    private void buildLoadingOverlay() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dp(36), dp(36), dp(36), dp(36));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor("#0B1D33"), Color.parseColor("#070B16")});
        layout.setBackground(bg);

        TextView slime = new TextView(this);
        slime.setText("●");
        slime.setTextColor(Color.parseColor("#57E389"));
        slime.setTextSize(54);
        slime.setGravity(Gravity.CENTER);
        layout.addView(slime);

        TextView title = new TextView(this);
        title.setText("Slime Skyward");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Nexora Games  •  Memuat permainan…\nPertama kali online, berikutnya offline");
        subtitle.setTextColor(Color.parseColor("#B9C6D8"));
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = dp(8);
        subParams.bottomMargin = dp(26);
        layout.addView(subtitle, subParams);

        progressBar = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        layout.addView(progressBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(6)));

        loadingOverlay = layout;
        root.addView(loadingOverlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    private void buildErrorOverlay() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dp(36), dp(36), dp(36), dp(36));
        layout.setBackgroundColor(Color.parseColor("#0A1120"));

        TextView title = new TextView(this);
        title.setText("Game gagal dimuat");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView message = new TextView(this);
        message.setText("Pertama kali membuka perlu internet agar game\ntersimpan di HP. Setelah itu bisa offline total.\nPeriksa koneksi Kak, lalu coba lagi.");
        message.setTextColor(Color.parseColor("#B9C6D8"));
        message.setTextSize(15);
        message.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        msgParams.topMargin = dp(10);
        msgParams.bottomMargin = dp(24);
        layout.addView(message, msgParams);

        Button retry = new Button(this);
        retry.setText("Coba Lagi");
        retry.setTextColor(Color.parseColor("#10131C"));
        retry.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#F5C451"), Color.parseColor("#FFDE8A")});
        btnBg.setCornerRadius(dp(24));
        retry.setBackground(btnBg);
        retry.setPadding(dp(28), dp(10), dp(28), dp(10));
        retry.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                errorOverlay.setVisibility(View.GONE);
                loadingOverlay.setVisibility(View.VISIBLE);
                loadGame();
            }
        });
        layout.addView(retry, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        errorOverlay = layout;
        errorOverlay.setVisibility(View.GONE);
        root.addView(errorOverlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    // --------------------------------------------------------------- WebView

    private void setupWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setTextZoom(100);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        if (Build.VERSION.SDK_INT >= 26) settings.setSafeBrowsingEnabled(true);
        settings.setUserAgentString(settings.getUserAgentString()
                + " NexoraGamesAndroid/1.0");

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent event) {
                if (menuExpanded && event.getAction() == MotionEvent.ACTION_DOWN) {
                    setMenuExpanded(false);
                }
                return false; // sentuhan tetap diteruskan ke game
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view,
                                                    WebResourceRequest request) {
                return handleUrl(request.getUrl());
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(Uri.parse(url));
            }

            /**
             * Cache offline: berkas game yang sudah pernah dimuat
             * disajikan dari penyimpanan lokal. Yang belum ada diambil
             * sekali dari server aslinya lalu disimpan. Sumber daya
             * eksternal lain (iklan/analitik) diblokir.
             */
            @Override
            public WebResourceResponse shouldInterceptRequest(
                    WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && GAME_HOST.equals(uri.getHost())
                        && uri.getPath() != null
                        && uri.getPath().startsWith(GAME_PATH_PREFIX)
                        && "GET".equalsIgnoreCase(request.getMethod())) {
                    return serveCachedOrFetch(uri);
                }
                String scheme = uri == null ? null : uri.getScheme();
                if ("http".equals(scheme) || "https".equals(scheme)) {
                    return new WebResourceResponse("text/plain", "UTF-8",
                            404, "Offline", new HashMap<String, String>(),
                            new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                firstLoadDone = true;
                loadingOverlay.setVisibility(View.GONE);
                errorOverlay.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                if (request.isForMainFrame()) showError();
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler,
                                           SslError error) {
                handler.cancel();
                showError();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                if (newProgress >= 100 && firstLoadDone) {
                    loadingOverlay.setVisibility(View.GONE);
                }
            }

            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (fullscreenContainer.getChildCount() > 0) {
                    callback.onCustomViewHidden();
                    return;
                }
                customViewCallback = callback;
                fullscreenContainer.addView(view, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));
                fullscreenContainer.setVisibility(View.VISIBLE);
                applyImmersiveMode();
            }

            @Override
            public void onHideCustomView() {
                fullscreenContainer.removeAllViews();
                fullscreenContainer.setVisibility(View.GONE);
                if (customViewCallback != null) {
                    customViewCallback.onCustomViewHidden();
                    customViewCallback = null;
                }
                applyImmersiveMode();
            }
        });
    }

    /**
     * Sajikan berkas game dari cache lokal; bila belum ada, ambil sekali
     * dari server aslinya, simpan, lalu sajikan. Setelah pemuatan pertama
     * selesai, seluruh game tersedia offline di perangkat.
     */
    private WebResourceResponse serveCachedOrFetch(Uri uri) {
        String path = uri.getPath() == null ? "" : uri.getPath();
        try {
            path = URLDecoder.decode(path, StandardCharsets.UTF_8.name());
        } catch (Exception ignored) {
            // pakai path apa adanya
        }
        String relative = path.substring(GAME_PATH_PREFIX.length());
        if (relative.isEmpty() || relative.endsWith("/")) {
            relative = relative + "index.html";
        }
        if (relative.contains("..")) {
            return emptyResponse(403, "Forbidden");
        }
        File cacheFile = new File(new File(getFilesDir(), "game-cache"), relative);
        String mime = mimeTypeFor(relative);
        String encoding = (mime.startsWith("text/")
                || mime.contains("javascript") || mime.contains("json"))
                ? "UTF-8" : null;
        Map<String, String> headers = new HashMap<>();
        headers.put("Cache-Control", "no-store");
        headers.put("Access-Control-Allow-Origin", "*");
        try {
            if (cacheFile.isFile() && cacheFile.length() > 0) {
                return new WebResourceResponse(mime, encoding, 200, "OK",
                        headers, new FileInputStream(cacheFile));
            }
            byte[] data = fetchBytes(uri.toString());
            if (data == null || data.length == 0) {
                return emptyResponse(503, "Offline");
            }
            saveToCache(cacheFile, data);
            return new WebResourceResponse(mime, encoding, 200, "OK",
                    headers, new ByteArrayInputStream(data));
        } catch (IOException e) {
            return emptyResponse(503, "Offline");
        }
    }

    private WebResourceResponse emptyResponse(int status, String reason) {
        return new WebResourceResponse("text/plain", "UTF-8", status, reason,
                new HashMap<String, String>(),
                new ByteArrayInputStream(new byte[0]));
    }

    private byte[] fetchBytes(String url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(60000);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Linux; Android) NexoraGamesAndroid/1.1");
        int code = conn.getResponseCode();
        if (code < 200 || code >= 300) {
            conn.disconnect();
            return null;
        }
        try (InputStream in = conn.getInputStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        } finally {
            conn.disconnect();
        }
    }

    private void saveToCache(File cacheFile, byte[] data) {
        try {
            File parent = cacheFile.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            File tmp = new File(cacheFile.getAbsolutePath() + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(data);
            }
            if (!tmp.renameTo(cacheFile)) {
                try (FileOutputStream out = new FileOutputStream(cacheFile)) {
                    out.write(data);
                }
                tmp.delete();
            }
        } catch (IOException ignored) {
            // Cache gagal disimpan: game tetap jalan dari jaringan kali ini.
        }
    }

    private String mimeTypeFor(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".html") || lower.endsWith(".htm")) return "text/html";
        if (lower.endsWith(".js") || lower.endsWith(".mjs")) return "text/javascript";
        if (lower.endsWith(".css")) return "text/css";
        if (lower.endsWith(".json")) return "application/json";
        if (lower.endsWith(".wasm")) return "application/wasm";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".mp3")) return "audio/mpeg";
        if (lower.endsWith(".ogg")) return "audio/ogg";
        if (lower.endsWith(".wav")) return "audio/wav";
        if (lower.endsWith(".m4a")) return "audio/mp4";
        int dot = lower.lastIndexOf('.');
        if (dot >= 0) {
            String mime = MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(lower.substring(dot + 1));
            if (mime != null) return mime;
        }
        return "application/octet-stream";
    }

    /** Halaman game tetap di dalam aplikasi; tautan lain dibuka di aplikasi/browser luar. */
    private boolean handleUrl(Uri uri) {
        if (uri == null) return true;
        String scheme = uri.getScheme();
        if ("http".equals(scheme) || "https".equals(scheme)) {
            if (GAME_HOST.equals(uri.getHost()) && uri.getPath() != null
                    && uri.getPath().startsWith(GAME_PATH_PREFIX)) {
                return false;
            }
            openExternal(uri.toString(), new String[]{});
            return true;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (Exception ignored) {
            // Skema tidak dikenal: abaikan agar game tidak terganggu.
        }
        return true;
    }

    private void loadGame() {
        // Cache offline: muat pertama online, berikutnya dari cache lokal.
        errorOverlay.setVisibility(View.GONE);
        if (!firstLoadDone) loadingOverlay.setVisibility(View.VISIBLE);
        if (webView.getUrl() == null) {
            webView.loadUrl(GAME_URL);
        } else {
            webView.reload();
        }
    }

    private void showError() {
        loadingOverlay.setVisibility(View.GONE);
        errorOverlay.setVisibility(View.VISIBLE);
    }

    private void openExternal(String url, String[] preferredPackages) {
        Uri uri = Uri.parse(url);
        for (String pkg : preferredPackages) {
            Intent appIntent = new Intent(Intent.ACTION_VIEW, uri);
            appIntent.setPackage(pkg);
            if (appIntent.resolveActivity(getPackageManager()) != null) {
                try {
                    startActivity(appIntent);
                    return;
                } catch (ActivityNotFoundException ignored) {
                    // lanjut ke browser
                }
            }
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka tautan ini.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ------------------------------------------------------------- Lifecycle

    private void applyImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyImmersiveMode();
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
        applyImmersiveMode();
    }

    @Override
    protected void onPause() {
        webView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(autoCollapse);
        handler.removeCallbacks(hideHint);
        if (webView != null) {
            root.removeView(webView);
            webView.destroy();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (fullscreenContainer.getVisibility() == View.VISIBLE) {
            fullscreenContainer.removeAllViews();
            fullscreenContainer.setVisibility(View.GONE);
            if (customViewCallback != null) {
                customViewCallback.onCustomViewHidden();
                customViewCallback = null;
            }
            return;
        }
        if (menuExpanded) {
            setMenuExpanded(false);
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastBackPress < 2000) {
            super.onBackPressed();
        } else {
            lastBackPress = now;
            Toast.makeText(this, "Tekan sekali lagi untuk keluar.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------- Ikon premium (Canvas)

    /** Ikon kaca gelap berbingkai emas, digambar native agar tajam di semua layar. */
    private static class SocialIconView extends View {
        private final int type;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SocialIconView(Context context, int type) {
            super(context);
            this.type = type;
            setClickable(true);
            setFocusable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;
            float r = Math.min(w, h) / 2f - 2f;

            // Badan kaca gelap
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new RadialGradient(cx - r * 0.35f, cy - r * 0.4f, r * 1.5f,
                    Color.parseColor("#F02A3550"), Color.parseColor("#E6080D18"),
                    Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, r, paint);
            paint.setShader(null);

            // Bingkai emas premium
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, w * 0.045f));
            paint.setShader(new LinearGradient(0, 0, w, h,
                    new int[]{Color.parseColor("#FFE9A8"),
                            Color.parseColor("#F5C451"),
                            Color.parseColor("#B97E10")},
                    null, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, r - paint.getStrokeWidth() / 2f, paint);
            paint.setShader(null);

            // Kilau kaca
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(38, 255, 255, 255));
            canvas.drawOval(new RectF(cx - r * 0.62f, cy - r * 0.82f,
                    cx + r * 0.25f, cy - r * 0.28f), paint);

            switch (type) {
                case ICON_TOGGLE: drawStar(canvas, cx, cy, r * 0.46f); break;
                case ICON_TIKTOK: drawTikTok(canvas, w, h); break;
                case ICON_YOUTUBE: drawYouTube(canvas, w, h); break;
                case ICON_WEBSITE: drawWebsite(canvas, cx, cy, r); break;
                case ICON_TELEGRAM: drawTelegram(canvas, cx, cy, r); break;
            }
        }

        private void drawStar(Canvas canvas, float cx, float cy, float radius) {
            Path star = new Path();
            for (int i = 0; i < 10; i++) {
                double angle = -Math.PI / 2 + i * Math.PI / 5;
                float rad = (i % 2 == 0) ? radius : radius * 0.45f;
                float x = cx + (float) (rad * Math.cos(angle));
                float y = cy + (float) (rad * Math.sin(angle));
                if (i == 0) star.moveTo(x, y); else star.lineTo(x, y);
            }
            star.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(cx, cy - radius, cx, cy + radius,
                    Color.parseColor("#FFE9A8"), Color.parseColor("#E8A91C"),
                    Shader.TileMode.CLAMP));
            canvas.drawPath(star, paint);
            paint.setShader(null);
        }

        private void drawTikTok(Canvas canvas, float w, float h) {
            drawNote(canvas, w, h, -w * 0.035f, Color.parseColor("#25F4EE"));
            drawNote(canvas, w, h, w * 0.035f, Color.parseColor("#FE2C55"));
            drawNote(canvas, w, h, 0f, Color.WHITE);
        }

        private void drawNote(Canvas canvas, float w, float h, float dx, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            // Kepala nada
            canvas.drawCircle(w * 0.42f + dx, h * 0.68f, w * 0.135f, paint);
            // Batang nada
            canvas.drawRect(w * 0.525f + dx, h * 0.26f,
                    w * 0.60f + dx, h * 0.68f, paint);
            // Bendera nada
            Path flag = new Path();
            flag.moveTo(w * 0.60f + dx, h * 0.26f);
            flag.quadTo(w * 0.82f + dx, h * 0.30f, w * 0.80f + dx, h * 0.50f);
            flag.quadTo(w * 0.72f + dx, h * 0.40f, w * 0.60f + dx, h * 0.42f);
            flag.close();
            canvas.drawPath(flag, paint);
        }

        private void drawYouTube(Canvas canvas, float w, float h) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.parseColor("#FF0033"));
            RectF box = new RectF(w * 0.20f, h * 0.30f, w * 0.80f, h * 0.70f);
            canvas.drawRoundRect(box, w * 0.12f, w * 0.12f, paint);
            paint.setColor(Color.WHITE);
            Path play = new Path();
            play.moveTo(w * 0.44f, h * 0.40f);
            play.lineTo(w * 0.44f, h * 0.60f);
            play.lineTo(w * 0.62f, h * 0.50f);
            play.close();
            canvas.drawPath(play, paint);
        }

        private void drawWebsite(Canvas canvas, float cx, float cy, float r) {
            float gr = r * 0.52f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, r * 0.09f));
            paint.setColor(Color.parseColor("#6FE3FF"));
            canvas.drawCircle(cx, cy, gr, paint);
            canvas.drawOval(new RectF(cx - gr * 0.45f, cy - gr,
                    cx + gr * 0.45f, cy + gr), paint);
            canvas.drawLine(cx - gr, cy, cx + gr, cy, paint);
            float y1 = cy - gr * 0.55f;
            float y2 = cy + gr * 0.55f;
            float half = gr * 0.835f;
            canvas.drawLine(cx - half, y1, cx + half, y1, paint);
            canvas.drawLine(cx - half, y2, cx + half, y2, paint);
        }

        private void drawTelegram(Canvas canvas, float cx, float cy, float r) {
            float cr = r * 0.58f;
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(cx, cy - cr, cx, cy + cr,
                    Color.parseColor("#37AEE2"), Color.parseColor("#1E96C8"),
                    Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, cr, paint);
            paint.setShader(null);

            paint.setColor(Color.WHITE);
            Path plane = new Path();
            plane.moveTo(cx - cr * 0.62f, cy + cr * 0.05f);
            plane.lineTo(cx + cr * 0.66f, cy - cr * 0.52f);
            plane.lineTo(cx + cr * 0.34f, cy + cr * 0.62f);
            plane.lineTo(cx + cr * 0.02f, cy + cr * 0.28f);
            plane.lineTo(cx - cr * 0.24f, cy + cr * 0.58f);
            plane.lineTo(cx - cr * 0.18f, cy + cr * 0.18f);
            plane.close();
            canvas.drawPath(plane, paint);
        }
    }
}
