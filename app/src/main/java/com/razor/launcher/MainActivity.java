package com.razor.launcher;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.MotionEvent;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.WindowInsets;
import android.widget.*;

public class MainActivity extends Activity {
    final int RED = Color.rgb(255, 45, 110), DARKRED = Color.rgb(130, 60, 255);
    final int BG = Color.rgb(11, 11, 15), CARD = Color.argb(38, 255, 255, 255);
    final int LINE = Color.argb(60, 255, 255, 255), GREY = Color.rgb(195, 195, 215);
    SharedPreferences prefs;
    LinearLayout page, nav;
    ScrollView scroll;
    ObjectAnimator floating;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        LinearLayout root = column();
        aurora(root);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets i = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return insets;
        });
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = column();
        page.setPadding(dp(18), dp(12), dp(18), dp(18));
        scroll.addView(page);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        nav = new LinearLayout(this);
        nav.setPadding(dp(6), dp(6), dp(6), dp(6));
        nav.setBackground(round(CARD, 30));
        for (String name : new String[]{"Home", "Play", "Settings"}) {
            TextView t = label(name, 15, GREY);
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(v -> show(name));
            bouncy(t);
            nav.addView(t, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(14), dp(6), dp(14), dp(10));
        root.addView(nav, lp);
        setContentView(root);
        show("Home");
    }

    void show(String name) {
        for (int i = 0; i < nav.getChildCount(); i++) {
            TextView t = (TextView) nav.getChildAt(i);
            boolean on = t.getText().toString().equals(name);
            t.setBackground(on ? gradient(24) : null);
            t.setTextColor(on ? Color.WHITE : GREY);
        }
        if (floating != null) floating.cancel();
        page.removeAllViews();
        scroll.scrollTo(0, 0);
        if (name.equals("Home")) home();
        else if (name.equals("Play")) play();
        else settings();
        for (int i = 0; i < page.getChildCount(); i++) {
            View v = page.getChildAt(i);
            v.setAlpha(0);
            v.setTranslationY(dp(40));
            v.animate().alpha(1).translationY(0).setStartDelay(i * 45L)
                    .setDuration(450).setInterpolator(new DecelerateInterpolator(2)).start();
        }
    }

    void home() {
        page.setGravity(Gravity.CENTER);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        logo.setBackground(round(CARD, 36));
        logo.setClipToOutline(true);
        page.addView(logo, new LinearLayout.LayoutParams(dp(150), dp(150)));
        floating = ObjectAnimator.ofFloat(logo, "rotationY", -18f, 18f);
        floating.setDuration(2200);
        floating.setRepeatCount(ValueAnimator.INFINITE);
        floating.setRepeatMode(ValueAnimator.REVERSE);
        floating.start();
        bouncy(logo);
        TextView title = label("RAZOR", 38, Color.WHITE);
        title.setLetterSpacing(0.3f);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(20), 0, 0);
        page.addView(title);
        TextView sub = label("LAUNCHER", 14, RED);
        sub.setLetterSpacing(0.6f);
        sub.setGravity(Gravity.CENTER);
        page.addView(sub);
    }

    void play() {
        page.setGravity(Gravity.CENTER);
        TextView t = label("No game connected yet", 20, Color.WHITE);
        t.setGravity(Gravity.CENTER);
        page.addView(t);
    }

    void settings() {
        page.setGravity(Gravity.NO_GRAVITY);
        page.addView(label("Settings", 30, Color.WHITE));
        LinearLayout c = card("DISPLAY");
        for (String s : new String[]{"New Interface", "System Keyboard", "Display FPS", "Full Screen Mode"}) toggle(c, s);
        c = card("CHAT AND FILES");
        for (String s : new String[]{"Voice Chat", "Chat Timestamp", "Modify Game Files"}) toggle(c, s);
        c = card("MODS");
        for (String s : new String[]{"CLEO Scripts", "AML Scripts", "MonetLoader Scripts", "ModLoader"}) toggle(c, s);
        c = card("PERFORMANCE");
        choice(c, "Game Files Type", "LITE", "FULL", "LITE");
        choice(c, "FPS Limit", "60", "60", "90", "120", "144", "165", "185");
        c = card("CHAT POSITION");
        LinearLayout row = new LinearLayout(this);
        number(row, "Chat Position X", "100");
        number(row, "Chat Position Y", "10");
        c.addView(row);
    }

    LinearLayout card(String title) {
        TextView t = label(title, 12, RED);
        t.setLetterSpacing(0.15f);
        t.setPadding(dp(6), dp(22), 0, dp(8));
        page.addView(t);
        LinearLayout c = column();
        c.setPadding(dp(16), dp(6), dp(16), dp(6));
        c.setBackground(round(CARD, 22));
        page.addView(c);
        return c;
    }

    void toggle(LinearLayout parent, String name) {
        Switch s = new Switch(this);
        s.setText(name);
        s.setTextSize(16);
        s.setTextColor(Color.WHITE);
        s.setPadding(0, dp(12), 0, dp(12));
        GradientDrawable track = round(LINE, 20);
        track.setColor(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}}, new int[]{RED, LINE}));
        track.setSize(dp(52), dp(30));
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(Color.WHITE);
        thumb.setSize(dp(30), dp(30));
        thumb.setStroke(dp(4), Color.TRANSPARENT);
        s.setTrackDrawable(track);
        s.setThumbDrawable(thumb);
        s.setSwitchMinWidth(dp(52));
        s.setChecked(prefs.getBoolean(name, false));
        s.setOnCheckedChangeListener((v, on) -> prefs.edit().putBoolean(name, on).apply());
        parent.addView(s);
    }

    void choice(LinearLayout parent, String name, String first, String... options) {
        TextView title = label(name, 16, Color.WHITE);
        title.setPadding(0, dp(12), 0, dp(8));
        parent.addView(title);
        LinearLayout row = new LinearLayout(this);
        row.setPadding(dp(4), dp(4), dp(4), dp(4));
        row.setBackground(round(BG, 18));
        String saved = prefs.getString(name, first);
        for (String option : options) {
            TextView t = label(option, 14, option.equals(saved) ? Color.WHITE : GREY);
            t.setGravity(Gravity.CENTER);
            t.setBackground(option.equals(saved) ? gradient(14) : null);
            t.setOnClickListener(v -> {
                prefs.edit().putString(name, option).apply();
                for (int i = 0; i < row.getChildCount(); i++) {
                    TextView other = (TextView) row.getChildAt(i);
                    other.setBackground(other == v ? gradient(14) : null);
                    other.setTextColor(other == v ? Color.WHITE : GREY);
                }
            });
            bouncy(t);
            row.addView(t, new LinearLayout.LayoutParams(0, dp(40), 1));
        }
        parent.addView(row);
        TextView gap = label("", 4, BG);
        parent.addView(gap);
    }

    void number(LinearLayout row, String name, String first) {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setText(prefs.getString(name, first));
        e.setTextColor(Color.WHITE);
        e.setGravity(Gravity.CENTER);
        e.setBackground(round(BG, 14));
        e.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                prefs.edit().putString(name, s.toString()).apply();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1);
        lp.setMargins(dp(5), dp(10), dp(5), dp(10));
        row.addView(e, lp);
    }

    void aurora(View view) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{BG, BG, BG});
        view.setBackground(g);
        ArgbEvaluator mix = new ArgbEvaluator();
        ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        a.setDuration(5000);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.addUpdateListener(v -> {
            float f = v.getAnimatedFraction();
            g.setColors(new int[]{
                    (int) mix.evaluate(f, 0xFF35104F, 0xFF06345C),
                    BG,
                    (int) mix.evaluate(f, 0xFF04404A, 0xFF5A0A35)});
        });
        a.start();
    }

    void bouncy(View view) {
        view.setOnTouchListener((v, e) -> {
            int action = e.getAction();
            if (action == MotionEvent.ACTION_DOWN)
                v.animate().scaleX(0.9f).scaleY(0.9f).setStartDelay(0).setDuration(100).start();
            else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)
                v.animate().scaleX(1).scaleY(1).setStartDelay(0).setDuration(300)
                        .setInterpolator(new OvershootInterpolator(3)).start();
            return false;
        });
        view.setClickable(true);
    }

    int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    GradientDrawable gradient(int radius) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{RED, DARKRED});
        g.setCornerRadius(dp(radius));
        return g;
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
}
