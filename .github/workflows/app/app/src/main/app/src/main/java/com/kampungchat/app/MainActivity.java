package com.kampungchat.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    static final int BLACK = Color.parseColor("#0A0A0A");
    static final int CARD = Color.parseColor("#171717");
    static final int GOLD = Color.parseColor("#F2A81D");
    static final int GREY = Color.parseColor("#BDBDBD");
    static final int LINE = Color.parseColor("#2A2A2A");

    FrameLayout content;
    Button[] nav = new Button[4];
    View[] pages = new View[4];
    WebView chatWeb, radioWeb, registerWeb;
    LinearLayout chatChooser;
    int current = 0;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    GradientDrawable cardBg() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(CARD); g.setCornerRadius(dp(18));
        g.setStroke(dp(1), LINE);
        return g;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BLACK);

        // Header with logo
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(12));
        ImageView logo = new ImageView(this);
        int logoId = getResources().getIdentifier("logo", "drawable", getPackageName());
        if (logoId != 0) logo.setImageResource(logoId);
        logo.setAdjustViewBounds(true);
        GradientDrawable chip = new GradientDrawable();
        chip.setColor(Color.WHITE); chip.setCornerRadius(dp(12));
        logo.setBackground(chip); logo.setPadding(dp(6), dp(4), dp(6), dp(4));
        header.addView(logo, new LinearLayout.LayoutParams(dp(110), dp(52)));
        LinearLayout ht = new LinearLayout(this);
        ht.setOrientation(LinearLayout.VERTICAL);
        ht.setPadding(dp(12), 0, 0, 0);
        ht.addView(text("KampungChat", 20, Color.WHITE, true));
        ht.addView(text("• Malaysian Online Community •", 13, GREY, false));
        header.addView(ht);
        root.addView(header);
        root.addView(divider());

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
        pages[0] = makeHome(); pages[1] = makeChat();
        pages[2] = makeRadio(); pages[3] = makeRegister();
        for (View p : pages) { p.setVisibility(View.GONE); content.addView(p); }

        // Footer above navigation, all tabs
        TextView footer = text("App version 3.0 by DeL\n© 2002-2026 KampungChat IRC Network. All rights reserved.", 11, GREY, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.addView(divider());
        root.addView(footer);

        LinearLayout bar = new LinearLayout(this);
        bar.setBackgroundColor(Color.BLACK);
        String[] labels = {"⌂\nHOME", "💬\nCHAT", "📻\nRADIO", "📝\nREGISTER"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            nav[i] = new Button(this);
            nav[i].setText(labels[i]); nav[i].setTextSize(11);
            nav[i].setBackgroundColor(Color.TRANSPARENT);
            nav[i].setOnClickListener(v -> show(idx));
            bar.addView(nav[i], new LinearLayout.LayoutParams(0, dp(64), 1));
        }
        root.addView(bar);
        setContentView(root);
        show(0);
    }

    View divider() { View v = new View(this); v.setBackgroundColor(LINE); v.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(1))); return v; }

    void show(int idx) {
        current = idx;
        for (int i = 0; i < 4; i++) {
            nav[i].setTextColor(i == idx ? GOLD : Color.WHITE);
            pages[i].setVisibility(i == idx ? View.VISIBLE : View.GONE);
        }
    }

    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(cardBg());
        l.setPadding(dp(20), dp(18), dp(20), dp(18));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(10), 0, dp(10));
        l.setLayoutParams(p);
        return l;
    }

    TextView label(String s) { TextView t = text(s, 12, GOLD, true); t.setLetterSpacing(0.12f); return t; }

    View makeHome() {
        ScrollView sv = new ScrollView(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20), dp(18), dp(20), dp(18));

        l.addView(label("WELCOME"));
        TextView sub = text("A warm, nostalgic Malaysian community space bringing together real-time kampung chatting and live community radio streaming in one lightweight mobile app.", 16, GREY, false);
        sub.setPadding(0, dp(10), 0, dp(8)); l.addView(sub);

        Button chat = new Button(this);
        chat.setText("💬   Chatroom");
        chat.setTextSize(17); chat.setTextColor(Color.BLACK); chat.setTypeface(null, Typeface.BOLD);
        GradientDrawable gb = new GradientDrawable(); gb.setColor(GOLD); gb.setCornerRadius(dp(14));
        chat.setBackground(gb);
        chat.setOnClickListener(v -> show(1));
        l.addView(chat, new LinearLayout.LayoutParams(-1, dp(58)));

        LinearLayout rules = card();
        rules.addView(label("COMMUNITY RULES"));
        String[] r = {
            "Respect every member - keep the kampung spirit friendly, polite, and welcoming.",
            "No spam, scams, hate speech, or unauthorized promotional links.",
            "Protect your privacy - avoid sharing personal info, phone numbers or passwords in public chat.",
            "Enjoy the radio while you chat! Use headphones for the best experience."
        };
        for (int i = 0; i < r.length; i++) {
            TextView t = text((i + 1) + "    " + r[i], 15, Color.WHITE, false);
            t.setPadding(0, dp(12), 0, 0); rules.addView(t);
        }
        l.addView(rules);

        LinearLayout info = card();
        info.addView(label("VISIT OFFICIAL WEBSITE"));
        TextView it = text("kampungchat.org", 22, Color.WHITE, true);
        it.setPadding(0, dp(8), 0, 0); info.addView(it);
        info.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.kampungchat.org"))));
        l.addView(info);

        sv.addView(l);
        return sv;
    }

    WebView makeWeb(String url) {
        WebView w = new WebView(this);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true); s.setUseWideViewPort(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        w.setWebViewClient(new WebViewClient());
        w.setWebChromeClient(new WebChromeClient());
        if (url != null) w.loadUrl(url);
        return w;
    }

    View makeChat() {
        FrameLayout f = new FrameLayout(this);
        ScrollView sv = new ScrollView(this);
        chatChooser = new LinearLayout(this);
        chatChooser.setOrientation(LinearLayout.VERTICAL);
        chatChooser.setPadding(dp(20), dp(18), dp(20), dp(18));
        chatChooser.addView(label("COMMUNITY CHAT"));
        chatChooser.addView(text("Choose a room", 34, Color.WHITE, true));
        TextView sub = text("Join a real-time conversation in either official KampungChat room.", 16, GREY, false);
        sub.setPadding(0, dp(10), 0, dp(8)); chatChooser.addView(sub);
        chatChooser.addView(roomCard("CHATROOM 1", "Enter the first official room", "https://kampungchat.org/chatroom-1/"));
        chatChooser.addView(roomCard("CHATROOM 2", "Enter the second official room", "https://kampungchat.org/chatroom-2/"));
        LinearLayout first = card();
        first.addView(text("Joining for the first time?", 17, Color.WHITE, true));
        TextView fd = text("Enter a nickname in the room to join. Keep personal details out of public chat.", 14, GREY, false);
        fd.setPadding(0, dp(8), 0, 0); first.addView(fd);
        chatChooser.addView(first);
        sv.addView(chatChooser);
        f.addView(sv);

        LinearLayout webBox = new LinearLayout(this);
        webBox.setOrientation(LinearLayout.VERTICAL);
        webBox.setVisibility(View.GONE);
        Button back = new Button(this);
        back.setText("←  Rooms"); back.setTextColor(GOLD); back.setBackgroundColor(Color.TRANSPARENT);
        back.setGravity(Gravity.LEFT);
        webBox.addView(back);
        chatWeb = makeWeb(null);
        webBox.addView(chatWeb, new LinearLayout.LayoutParams(-1, 0, 1));
        f.addView(webBox);
        back.setOnClickListener(v -> { webBox.setVisibility(View.GONE); sv.setVisibility(View.VISIBLE); });
        f.setTag(new Object[]{sv, webBox});
        return f;
    }

    View roomCard(String title, String desc, String url) {
        LinearLayout c = card();
        c.addView(label("OFFICIAL ROOM"));
        TextView t = text(title, 28, Color.WHITE, true);
        t.setPadding(0, dp(8), 0, 0); c.addView(t);
        TextView d = text(desc + "   →", 15, GREY, false);
        d.setPadding(0, dp(8), 0, 0); c.addView(d);
        c.setOnClickListener(v -> {
            Object[] tag = (Object[]) ((View) c.getParent().getParent().getParent()).getTag();
            ((View) tag[0]).setVisibility(View.GONE);
            ((View) tag[1]).setVisibility(View.VISIBLE);
            chatWeb.loadUrl(url);
        });
        return c;
    }

    View makeRadio() {
        ScrollView sv = new ScrollView(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20), dp(18), dp(20), dp(18));
        l.addView(label("LIVE RADIO"));
        l.addView(text("KCFM Official Radio", 34, Color.WHITE, true));
        TextView sub = text("Listen to the official KampungChat radio stream.", 16, GREY, false);
        sub.setPadding(0, dp(10), 0, dp(8)); l.addView(sub);
        LinearLayout c = card();
        c.addView(label("OFFICIAL SERVICE"));
        TextView t = text("stream.kcfm.org", 22, Color.WHITE, true);
        t.setPadding(0, dp(8), 0, dp(12)); c.addView(t);
        radioWeb = makeWeb("https://stream.kcfm.org");
        c.addView(radioWeb, new LinearLayout.LayoutParams(-1, dp(460)));
        l.addView(c);
        sv.addView(l);
        return sv;
    }

        View makeRegister() {
        registerWeb = makeWeb("https://login.kampungchat.org/register");
        WebSettings s = registerWeb.getSettings();
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        return registerWeb;
    }

    @Override public void onBackPressed() {
        if (current == 3 && registerWeb.canGoBack()) { registerWeb.goBack(); return; }
        if (current == 1 && chatWeb.canGoBack()) { chatWeb.goBack(); return; }
        super.onBackPressed();
    }
}
