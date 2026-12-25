package com.razor.launcher;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;

public class MainActivity extends Activity {
    final int RED = Color.rgb(200, 0, 25), BG = Color.rgb(18, 18, 18);
    SharedPreferences prefs;
    LinearLayout page;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        LinearLayout root = column();
        root.setBackgroundColor(BG);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets i = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return insets;
        });

        ScrollView scroll = new ScrollView(this);
        page = column();
        page.setPadding(48, 32, 48, 32);
        scroll.addView(page);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        for (String name : new String[]{"Home", "Play", "Settings"}) {
            Button b = button(name);
            b.setOnClickListener(v -> show(name));
            nav.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(nav);
        setContentView(root);
        show("Settings");
    }

    void show(String name) {
        page.removeAllViews();
        if (name.equals("Home")) {
            page.addView(text("My Launcher"));
        } else if (name.equals("Play")) {
            page.addView(text("Game client not connected yet."));
        } else {
            for (String s : new String[]{"New Interface", "System Keyboard", "Display FPS",
                    "Full Screen Mode", "Voice Chat", "Chat Timestamp", "Modify Game Files",
                    "CLEO Scripts", "AML Scripts", "MonetLoader Scripts", "ModLoader"}) {
                toggle(s);
            }
            choice("Game Files Type", "LITE", "FULL", "LITE");
            choice("FPS Limit", "60", "60", "90", "120", "144", "165", "185");
            number("Chat Position X", "100");
            number("Chat Position Y", "10");
        }
    }

    void toggle(String name) {
        Switch s = new Switch(this);
        s.setText(name);
        s.setTextSize(17);
        s.setPadding(0, 28, 0, 28);
        s.setChecked(prefs.getBoolean(name, false));
        int[][] states = {{android.R.attr.state_checked}, {}};
        s.setThumbTintList(new ColorStateList(states, new int[]{Color.WHITE, Color.LTGRAY}));
        s.setTrackTintList(new ColorStateList(states, new int[]{RED, Color.GRAY}));
        s.setOnCheckedChangeListener((v, on) -> prefs.edit().putBoolean(name, on).apply());
        page.addView(s);
    }

    void choice(String name, String first, String... options) {
        page.addView(text(name));
        LinearLayout row = new LinearLayout(this);
        String saved = prefs.getString(name, first);
        for (String option : options) {
            Button b = button(option);
            b.setBackgroundColor(option.equals(saved) ? RED : Color.DKGRAY);
            b.setOnClickListener(v -> {
                prefs.edit().putString(name, option).apply();
                for (int i = 0; i < row.getChildCount(); i++)
                    row.getChildAt(i).setBackgroundColor(Color.DKGRAY);
                v.setBackgroundColor(RED);
            });
            row.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        page.addView(row);
    }

    void number(String name, String first) {
        page.addView(text(name));
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setText(prefs.getString(name, first));
        e.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                prefs.edit().putString(name, s.toString()).apply();
            }
        });
        page.addView(e);
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    TextView text(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(17);
        t.setTextColor(Color.WHITE);
        t.setPadding(0, 32, 0, 16);
        t.setGravity(Gravity.START);
        return t;
    }

    Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(0, 0, 0, 0);
        return b;
    }
}
