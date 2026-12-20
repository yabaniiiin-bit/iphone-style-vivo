package com.mahmoud.ultraglass;

import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.content.*;
import android.text.TextUtils;
import java.util.*;

public class Main extends Activity {
    private FrameLayout root;
    private boolean locked = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0a0a0a"));
        setContentView(root);

        showLockScreen();
    }

    private void showLockScreen() {
        root.removeAllViews();
        RelativeLayout lock = new RelativeLayout(this);
        lock.setBackgroundColor(Color.parseColor("#0a0a0a"));

        TextView time = new TextView(this);
        time.setText("١٢:٤١ م");
        time.setTextSize(80);
        time.setTextColor(Color.WHITE);
        time.setTypeface(null, Typeface.BOLD);
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        lp.addRule(RelativeLayout.CENTER_IN_PARENT);
        lock.addView(time, lp);

        TextView date = new TextView(this);
        date.setText("السبت، ١٥ يونيو");
        date.setTextSize(22);
        date.setTextColor(Color.GRAY);
        RelativeLayout.LayoutParams lp2 = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        lp2.addRule(RelativeLayout.CENTER_HORIZONTAL);
        lp2.addRule(RelativeLayout.BELOW, time.getId());
        lp2.topMargin = 20;
        lock.addView(date, lp2);

        Button unlock = new Button(this);
        unlock.setText("افتح القفل");
        unlock.setTextSize(18);
        unlock.setBackgroundColor(Color.parseColor("#0a84ff"));
        unlock.setTextColor(Color.WHITE);
        RelativeLayout.LayoutParams lp4 = new RelativeLayout.LayoutParams(
                240, 64);
        lp4.addRule(RelativeLayout.CENTER_IN_PARENT);
        lp4.topMargin = 170;
        unlock.setOnClickListener(v -> {
            locked = false;
            showHomeScreen();
        });
        lock.addView(unlock, lp4);

        root.addView(lock);
    }

    private void showHomeScreen() {
        root.removeAllViews();
        RelativeLayout home = new RelativeLayout(this);
        home.setBackgroundColor(Color.parseColor("#0a0a0a"));

        TextView status = new TextView(this);
        status.setText("Ultra Glass iOS      ١٢:٤١ م      ٤G      🔋 ١٠٠٪");
        status.setTextSize(16);
        status.setTextColor(Color.WHITE);
        RelativeLayout.LayoutParams st = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        st.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        st.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        st.leftMargin = 24;
        st.topMargin = 48;
        home.addView(status, st);

        String[] apps = {"هاتف", "رسائل", "وسائط", "الإعدادات", "الكاميرا", "المتصفح", "الصور", "الملفات"};
        int[] colors = {Color.BLUE, Color.GREEN, Color.RED, Color.YELLOW, Color.MAGENTA, Color.CYAN, 0xFF9B59B6, 0xFF3498DB};

        int cols = 4;
        int iconSize = 100;

        for (int i = 0; i < apps.length; i++) {
            int row = i / cols;
            int col = i % cols;

            RelativeLayout container = new RelativeLayout(this);
            RelativeLayout.LayoutParams clp = new RelativeLayout.LayoutParams(
                    iconSize + 40, iconSize + 80);
            clp.leftMargin = 24 + col * (iconSize + 50);
            clp.topMargin = 140 + row * 170;
            container.setLayoutParams(clp);

            Bitmap bmp = Bitmap.createBitmap(iconSize, iconSize, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            Paint p = new Paint();
            p.setColor(colors[i]);
            p.setAntiAlias(true);
            c.drawRoundRect(4, 4, iconSize - 4, iconSize - 4, 24, 24, p);
            p.setColor(Color.WHITE);
            p.setTextSize(36);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(apps[i].substring(0, 1), iconSize / 2f, iconSize / 2f + 12, p);

            ImageView icon = new ImageView(this);
            icon.setImageBitmap(bmp);
            RelativeLayout.LayoutParams ilp = new RelativeLayout.LayoutParams(iconSize, iconSize);
            ilp.addRule(RelativeLayout.CENTER_IN_PARENT);
            container.addView(icon, ilp);

            TextView label = new TextView(this);
            label.setText(apps[i]);
            label.setTextSize(13);
            label.setTextColor(Color.WHITE);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            label.setEllipsize(TextUtils.TruncateAt.END);
            RelativeLayout.LayoutParams llp = new RelativeLayout.LayoutParams(
                    iconSize + 40, 44);
            llp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            container.addView(label, llp);

            final String appName = apps[i];
            container.setOnClickListener(v -> openApp(appName));

            home.addView(container);
        }

        RelativeLayout dock = new RelativeLayout(this);
        dock.setBackgroundColor(Color.parseColor("#1a1a1a"));
        RelativeLayout.LayoutParams dlp = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT, 120);
        dlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        home.addView(dock, dlp);

        String[] dockApps = {"هاتف", "رسائل", "وسائط", "الإعدادات"};
        for (int i = 0; i < dockApps.length; i++) {
            ImageView dicon = new ImageView(this);
            Bitmap bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            Paint p = new Paint();
            p.setColor(Color.WHITE);
            p.setAlpha(60);
            p.setAntiAlias(true);
            c.drawRoundRect(0, 0, 64, 64, 20, 20, p);
            p.setColor(Color.WHITE);
            p.setAlpha(255);
            p.setTextSize(28);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(dockApps[i].substring(0, 1), 32, 40, p);
            dicon.setImageBitmap(bmp);

            RelativeLayout.LayoutParams dilp = new RelativeLayout.LayoutParams(64, 64);
            dilp.addRule(RelativeLayout.CENTER_HORIZONTAL);
            dilp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            dilp.bottomMargin = 24;
            dilp.leftMargin = 40 + i * 110;
            dock.addView(dicon, dilp);

            final String appName = dockApps[i];
            dicon.setOnClickListener(v -> openApp(appName));
        }

        root.addView(home);
    }

    private void openApp(String name) {
        root.removeAllViews();
        RelativeLayout app = new RelativeLayout(this);
        app.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextSize(26);
        title.setTextColor(Color.BLACK);
        title.setTypeface(null, Typeface.BOLD);
        RelativeLayout.LayoutParams tl = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        tl.addRule(RelativeLayout.CENTER_IN_PARENT);
        app.addView(title, tl);

        Button back = new Button(this);
        back.setText("العودة للشاشة الرئيسية");
        back.setTextSize(16);
        back.setBackgroundColor(Color.parseColor("#0a84ff"));
        back.setTextColor(Color.WHITE);
        RelativeLayout.LayoutParams bl = new RelativeLayout.LayoutParams(
                320, 56);
        bl.addRule(RelativeLayout.CENTER_IN_PARENT);
        bl.topMargin = 120;
        back.setOnClickListener(v -> showHomeScreen());
        app.addView(back, bl);

        root.addView(app);
    }

    @Override
    public void onBackPressed() {
        if (!locked) showHomeScreen();
    }
}