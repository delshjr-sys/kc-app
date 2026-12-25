package com.kampungchat.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    static final int GREEN = Color.parseColor("#0B3D2E");
    static final int DARK = Color.parseColor("#072A20");
    static final int GOLD = Color.parseColor("#F2A81D");
    static final int CARD = Color.parseColor("#114C3A");

    FrameLayout content;
    Button[] nav = new Button[4];
    View homeView, chatView, radioView, registerView;
    WebView chatWeb, registerWeb;
    TextView radioStatus;
    Button radioBtn;
    boolean radioPlaying = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(GREEN);

        TextView top = new TextView(this);
        top.setText("KAMPUNGCHAT");
        top.setTextColor(Color.WHITE);
        top.setTextSize(22);
        top.setTypeface(null, Typeface.BOLD);
        top.setGravity(Gravity.CENTER);
        top.setPadding(0, 36, 0, 28);
        top.setBackgroundColor(DARK);
        root.addView(top);

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bar = new LinearLayout(this);
        bar.setBackgroundColor(DARK);
        String[] labels = {"HOME", "CHAT", "RADIO", "REGISTER"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            nav[i] = new Button(this);
            nav[i].setText(labels[i]);
            nav[i].setTextSize(13);
            nav[i].setBackgroundColor(Color.TRANSPARENT);
            nav[i].setOnClickListener(v -> show(idx));
            bar.addView(nav[i], new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(bar);
        setContentView(root);
        show(0);
    }

    void show(int idx) {
        for (int i = 0; i < 4; i++) nav[i].setTextColor(i == idx ? GOLD : Color.WHITE);
        content.removeAllViews();
        if (idx == 0) { if (homeView == null) homeView = makeHome(); content.addView(homeView); }
        if (idx == 1) { if (chatView == null) chatView = makeChat(); content.addView(chatView); }
        if (idx == 2) { if (radioView == null) radioView = makeRadio(); content.addView(radioView); }
        if (idx == 3) { if (registerView == null) registerView = makeRegister(); content.addView(registerView); }
    }

    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setPadding(36, 18, 36, 18);
        return t;
    }

    View makeHome() {
        ScrollView sv = new ScrollView(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(28, 28, 28, 28);

        Button chat = new Button(this);
        chat.setText("💬  Chatroom");
        chat.setTextSize(18); chat.setTextColor(Color.BLACK);
        chat.setBackgroundColor(GOLD);
        chat.setOnClickListener(v -> show(1));
        l.addView(chat);

        l.addView(text("Welcome to KampungChat", 22, Color.WHITE, true));
        TextView w = text("Sembang santai komuniti Malaysia. Masuk Chatroom 1 atau 2, dengar KCFM, dan register nick kau supaya tak kena ambil orang.", 16, Color.WHITE, false);
        w.setBackgroundColor(CARD); l.addView(w);

        l.addView(text("Community Rules", 20, GOLD, true));
        TextView r = text("1. Hormat semua orang, jangan spam / flood.\n2. Jangan kongsi info peribadi orang lain.\n3. Nick berdaftar tanggungjawab pemilik dia.\n4. Ikut arahan op / staff dalam channel.\n5. Enjoy, ni kampung kita.", 16, Color.WHITE, false);
        r.setBackgroundColor(CARD); l.addView(r);

        sv.addView(l);
        return sv;
    }

    WebView makeWeb(String url) {
        WebView w = new WebView(this);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        w.setWebViewClient(new WebViewClient());
        w.setWebChromeClient(new WebChromeClient());
        w.loadUrl(url);
        return w;
    }

    View makeChat() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        LinearLayout tabs = new LinearLayout(this);
        Button b1 = new Button(this); b1.setText("Chatroom 1");
        Button b2 = new Button(this); b2.setText("Chatroom 2");
        b1.setBackgroundColor(GOLD); b2.setBackgroundColor(CARD);
        b2.setTextColor(Color.WHITE);
        tabs.addView(b1, new LinearLayout.LayoutParams(0, -2, 1));
        tabs.addView(b2, new LinearLayout.LayoutParams(0, -2, 1));
        l.addView(tabs);
        chatWeb = makeWeb("https://kampungchat.org/chatroom-1/");
        l.addView(chatWeb, new LinearLayout.LayoutParams(-1, 0, 1));
        b1.setOnClickListener(v -> { b1.setBackgroundColor(GOLD); b1.setTextColor(Color.BLACK); b2.setBackgroundColor(CARD); b2.setTextColor(Color.WHITE); chatWeb.loadUrl("https://kampungchat.org/chatroom-1/"); });
        b2.setOnClickListener(v -> { b2.setBackgroundColor(GOLD); b2.setTextColor(Color.BLACK); b1.setBackgroundColor(CARD); b1.setTextColor(Color.WHITE); chatWeb.loadUrl("https://kampungchat.org/chatroom-2/"); });
        return l;
    }

    View makeRadio() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setPadding(40, 40, 40, 40);
        TextView t = text("📻  KCFM", 34, Color.WHITE, true);
        t.setGravity(Gravity.CENTER); l.addView(t);
        radioStatus = text(radioPlaying ? "Sedang main..." : "Tekan play untuk dengar", 16, GOLD, false);
        radioStatus.setGravity(Gravity.CENTER); l.addView(radioStatus);
        radioBtn = new Button(this);
        radioBtn.setText(radioPlaying ? "⏹  STOP" : "▶  PLAY");
        radioBtn.setTextSize(20); radioBtn.setBackgroundColor(GOLD); radioBtn.setTextColor(Color.BLACK);
        radioBtn.setOnClickListener(v -> {
            Intent i = new Intent(this, RadioService.class);
            if (radioPlaying) { stopService(i); radioPlaying = false; }
            else {
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
                radioPlaying = true;
            }
            radioBtn.setText(radioPlaying ? "⏹  STOP" : "▶  PLAY");
            radioStatus.setText(radioPlaying ? "Sedang main... tukar tab pun jalan" : "Berhenti");
        });
        l.addView(radioBtn);
        return l;
    }

    View makeRegister() {
        registerWeb = makeWeb("https://login.kampungchat.org/register");
        return registerWeb;
    }

    @Override public void onBackPressed() {
        if (registerWeb != null && registerWeb.getParent() != null && registerWeb.canGoBack()) { registerWeb.goBack(); return; }
        if (chatWeb != null && chatWeb.getParent() != null && chatWeb.canGoBack()) { chatWeb.goBack(); return; }
        super.onBackPressed();
    }
}
