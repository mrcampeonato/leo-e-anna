package io.github.mrcampeonato.leoeanna;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Léo e Anna: abre o app do GitHub Pages em tela cheia, com botão Fechar de verdade. */
public class MainActivity extends Activity {
    static final String SITE = "https://mrcampeonato.github.io/leo-e-anna/";
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // cargas salvas no aparelho
        s.setDatabaseEnabled(true);
        s.setSupportMultipleWindows(true);
        s.setUserAgentString(s.getUserAgentString() + " LeoAnnaApp/1");

        web.addJavascriptInterface(new Ponte(), "AndroidApp");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (u.toString().startsWith(SITE)) return false;   // fica no app
                abrirFora(u);                                      // outros sites: navegador
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView v, boolean dialog, boolean gesture, Message m) {
                String link = v.getHitTestResult().getExtra();
                if (link != null) abrirFora(Uri.parse(link));
                return false;
            }
        });

        if (state != null) web.restoreState(state);
        else web.loadUrl(SITE);
        telaCheia();
    }

    private void abrirFora(Uri u) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
    }

    @SuppressWarnings("deprecation")
    private void telaCheia() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) telaCheia();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    /** Chamado pelo botão Fechar do app: window.AndroidApp.close() */
    class Ponte {
        @JavascriptInterface
        public void close() {
            runOnUiThread(() -> finishAndRemoveTask());
        }

        /** Chave usada pelo app para salvar as cargas no GitHub. */
        @JavascriptInterface
        public String token() {
            return BuildConfig.CARGAS_TOKEN;
        }
    }
}
