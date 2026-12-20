package com.mahmoud.iphoneglass;

// Mahmoud Build v3 - Fixed ComponentName

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main extends Activity {
    private FrameLayout root;
    private boolean locked = true;
    private String passcode = "";
    private TextView lockTime, lockDate, lockPasscode;
    private TextView statusTime;
    private Handler timeHandler = new Handler();
    private Runnable timeRunnable;
    private View controlCenter;
    private boolean ccOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);

        root = new FrameLayout(this);
        root.setBackgroundColor(0xFF050505);
        setContentView(root);

        startTimeLoop();
        showLockScreen();
    }

    private void startTimeLoop() {
        timeRunnable = new Runnable() {
            @Override
            public void run() {
                updateTime();
                timeHandler.postDelayed(this, 1000);
            }
        };
        timeHandler.post(timeRunnable);
    }

    private void updateTime() {
        String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        String date = new SimpleDateFormat("dd MMMM yyyy", new Locale("ar", "EG")).format(new Date());
        if (lockTime != null) lockTime.setText(time);
        if (lockDate != null) lockDate.setText(date);
        if (statusTime != null) statusTime.setText(time);
    }

    private void showLockScreen() {
        root.removeAllViews();
        locked = true;
        passcode = "";

        RelativeLayout lock = new RelativeLayout(this);
        lock.setBackgroundColor(0xFF050505);

        lockTime = new TextView(this);
        lockTime.setText("12:00 م");
        lockTime.setTextSize(100f);
        lockTime.setTextColor(0xFFFFFFFF);
        lockTime.setTypeface(null, Typeface.BOLD);
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        lp.addRule(RelativeLayout.CENTER_IN_PARENT);
        lock.addView(lockTime, lp);

        lockDate = new TextView(this);
        lockDate.setTextSize(24f);
        lockDate.setTextColor(0xFFAAAAAA);
        RelativeLayout.LayoutParams lp2 = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        lp2.addRule(RelativeLayout.CENTER_HORIZONTAL);
        lp2.addRule(RelativeLayout.BELOW, lockTime.getId());
        lp2.topMargin = 16;
        lock.addView(lockDate, lp2);

        lockPasscode = new TextView(this);
        lockPasscode.setText("");
        lockPasscode.setTextSize(32f);
        lockPasscode.setTextColor(0xFFFFFFFF);
        RelativeLayout.LayoutParams lp3 = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        lp3.addRule(RelativeLayout.CENTER_HORIZONTAL);
        lp3.addRule(RelativeLayout.BELOW, lockDate.getId());
        lp3.topMargin = 32;
        lock.addView(lockPasscode, lp3);

        int[][] keys = {
                {1, 2, 3},
                {4, 5, 6},
                {7, 8, 9},
                {-1, 0, -2}
        };

        int keySize = 80;
        int gap = 20;
        int width = getResources().getDisplayMetrics().widthPixels;
        int startX = (width - (keySize * 3 + gap * 2)) / 2;
        int startY = 720;

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 3; col++) {
                final int val = keys[row][col];
                Button btn = new Button(this);
                if (val == -1) btn.setText("مسح");
                else if (val == -2) btn.setText("دخول");
                else btn.setText(String.valueOf(val));
                btn.setTag(val);
                btn.setTextSize(24f);
                btn.setTextColor(0xFFFFFFFF);
                final int finalVal = val;
                btn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onLockKey(finalVal);
                    }
                });

                RelativeLayout.LayoutParams klp = new RelativeLayout.LayoutParams(keySize, keySize);
                klp.leftMargin = startX + col * (keySize + gap);
                klp.topMargin = startY + row * (keySize + gap);
                lock.addView(btn, klp);
            }
        }

        root.addView(lock);
        updateTime();
    }

    private void onLockKey(int val) {
        if (val == -1) {
            passcode = "";
            lockPasscode.setText("");
            return;
        }
        if (passcode.length() < 6) {
            passcode += val;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < passcode.length(); i++) sb.append('\u2022');
            lockPasscode.setText(sb.toString());
        }
        if (passcode.length() == 6) {
            if (passcode.equals("123456")) {
                locked = false;
                showHomeScreen();
            } else {
                passcode = "";
                lockPasscode.setText("");
            }
        }
    }

    private void showHomeScreen() {
        root.removeAllViews();
        locked = false;

        RelativeLayout home = new RelativeLayout(this);
        home.setBackgroundColor(0xFF050505);

        RelativeLayout statusBar = new RelativeLayout(this);
        statusBar.setBackgroundColor(0x33FFFFFF);
        RelativeLayout.LayoutParams sbp = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT, 56);
        sbp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        home.addView(statusBar, sbp);

        TextView carrier = new TextView(this);
        carrier.setText("iPhone Glass");
        carrier.setTextSize(16f);
        carrier.setTextColor(0xFFFFFFFF);
        carrier.setTypeface(null, Typeface.BOLD);
        RelativeLayout.LayoutParams clp = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        clp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        clp.leftMargin = 20;
        clp.topMargin = 16;
        statusBar.addView(carrier, clp);

        statusTime = new TextView(this);
        statusTime.setTextSize(16f);
        statusTime.setTextColor(0xFFFFFFFF);
        RelativeLayout.LayoutParams stlp = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        stlp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        stlp.rightMargin = 20;
        stlp.topMargin = 16;
        statusBar.addView(statusTime, stlp);

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setVerticalSpacing(24);
        grid.setHorizontalSpacing(24);
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setPadding(24, 120, 24, 24);
        grid.setBackgroundColor(0x00000000);
        grid.setSelector(android.R.color.transparent);

        List<Map<String, Object>> apps = getInstalledApps();
        AppAdapter adapter = new AppAdapter(this, apps);
        grid.setAdapter(adapter);
        grid.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                Map<String, Object> app = apps.get(position);
                ComponentName cn = (ComponentName) app.get("component");
                openApp(cn);
            }
        });
        home.addView(grid);

        RelativeLayout dock = new RelativeLayout(this);
        dock.setBackgroundColor(0x1AFFFFFF);
        RelativeLayout.LayoutParams dlp = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT, 110);
        dlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        dlp.bottomMargin = 34;
        dlp.leftMargin = 24;
        dlp.rightMargin = 24;
        home.addView(dock, dlp);

        String[] dockLabels = {"هاتف", "رسائل", "الكاميرا", "الإعدادات"};
        int[] dockColors = {Color.BLUE, Color.GREEN, Color.RED, Color.YELLOW};
        int dockIconSize = 56;
        int width = getResources().getDisplayMetrics().widthPixels;
        int dockWidth = (width - 48 - 72) / 4;
        for (int i = 0; i < 4; i++) {
            RelativeLayout container = new RelativeLayout(this);
            RelativeLayout.LayoutParams cdp = new RelativeLayout.LayoutParams(dockWidth, RelativeLayout.LayoutParams.MATCH_PARENT);
            cdp.leftMargin = 24 + i * (dockWidth + 24);
            container.setLayoutParams(cdp);

            Bitmap iconBmp = drawLetterIcon(dockLabels[i].substring(0, 1), dockColors[i], dockIconSize);
            ImageView iv = new ImageView(this);
            iv.setImageBitmap(iconBmp);
            RelativeLayout.LayoutParams ivp = new RelativeLayout.LayoutParams(dockIconSize, dockIconSize);
            ivp.addRule(RelativeLayout.CENTER_IN_PARENT);
            container.addView(iv, ivp);

            TextView tv = new TextView(this);
            tv.setText(dockLabels[i]);
            tv.setTextSize(12f);
            tv.setTextColor(0xFFFFFFFF);
            tv.setGravity(Gravity.CENTER);
            RelativeLayout.LayoutParams tvp = new RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT);
            tvp.addRule(RelativeLayout.BELOW, iv.getId());
            tvp.addRule(RelativeLayout.CENTER_HORIZONTAL);
            container.addView(tv, tvp);

            final String label = dockLabels[i];
            container.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    for (Map<String, Object> a : apps) {
                        if (a.get("label").equals(label)) {
                            openApp((ComponentName) a.get("component"));
                            break;
                        }
                    }
                }
            });

            dock.addView(container);
        }

        ImageView handle = new ImageView(this);
        Bitmap handleBmp = Bitmap.createBitmap(60, 8, Config.ARGB_8888);
        Canvas hc = new Canvas(handleBmp);
        Paint hp = new Paint();
        hp.setColor(0xFF888888);
        hc.drawRoundRect(0, 0, 60, 8, 4, 4, hp);
        handle.setImageBitmap(handleBmp);
        RelativeLayout.LayoutParams hlp = new RelativeLayout.LayoutParams(60, 8);
        hlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        hlp.topMargin = 72;
        hlp.addRule(RelativeLayout.CENTER_HORIZONTAL);
        home.addView(handle, hlp);

        handle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleControlCenter();
            }
        });

        controlCenter = createControlCenter();
        controlCenter.setVisibility(View.GONE);
        home.addView(controlCenter);

        root.addView(home);
        updateTime();
    }

    private View createControlCenter() {
        RelativeLayout cc = new RelativeLayout(this);
        cc.setBackgroundColor(0xFF0A0A0A);
        cc.setLayoutParams(new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT));
        cc.setAlpha(0f);

        String[] labels = {"واي فاي", "بلوتوث", "قفل الدوران", "الإضاءة", "الصوت", "عدم الإزعاج", "المصباح", "تسجيل"};
        int[] colors = {0xFF0a84ff, 0xFF0a84ff, 0xFF808080, 0xFFFFFF00, 0xFFFF0000, 0xFF8e8e93, 0xFFFF9500, 0xFFbf5af2};

        int cols = 4;
        int size = 80;
        int gap = 24;
        int startX = 24;
        int startY = 100;

        for (int i = 0; i < labels.length; i++) {
            int row = i / cols;
            int col = i % cols;

            RelativeLayout container = new RelativeLayout(this);
            RelativeLayout.LayoutParams clp = new RelativeLayout.LayoutParams(size, size + 40);
            clp.leftMargin = startX + col * (size + gap);
            clp.topMargin = startY + row * (size + 60);
            container.setLayoutParams(clp);

            Bitmap bmp = drawLetterIcon(labels[i].substring(0, 1), colors[i], size);
            ImageView iv = new ImageView(this);
            iv.setImageBitmap(bmp);
            RelativeLayout.LayoutParams ivp = new RelativeLayout.LayoutParams(size, size);
            ivp.addRule(RelativeLayout.CENTER_IN_PARENT);
            container.addView(iv, ivp);

            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextSize(14f);
            tv.setTextColor(0xFFFFFFFF);
            tv.setGravity(Gravity.CENTER);
            RelativeLayout.LayoutParams tvp = new RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT);
            tvp.addRule(RelativeLayout.BELOW, iv.getId());
            tvp.addRule(RelativeLayout.CENTER_HORIZONTAL);
            container.addView(tv, tvp);

            cc.addView(container);
        }

        Button closeCC = new Button(this);
        closeCC.setText("إغلاق");
        closeCC.setTextSize(16f);
        closeCC.setTextColor(0xFFFFFFFF);
        closeCC.setBackgroundColor(0x33FFFFFF);
        RelativeLayout.LayoutParams cblp = new RelativeLayout.LayoutParams(120, 48);
        cblp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        cblp.addRule(RelativeLayout.CENTER_HORIZONTAL);
        cblp.bottomMargin = 60;
        closeCC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleControlCenter();
            }
        });
        cc.addView(closeCC, cblp);

        return cc;
    }

    private void toggleControlCenter() {
        if (controlCenter == null) return;
        ccOpen = !ccOpen;
        if (ccOpen) {
            controlCenter.setVisibility(View.VISIBLE);
            controlCenter.animate().alpha(1f).setDuration(250).start();
        } else {
            controlCenter.animate().alpha(0f).setDuration(250).withEndAction(new Runnable() {
                @Override
                public void run() {
                    controlCenter.setVisibility(View.GONE);
                }
            }).start();
        }
    }

    private void openApp(ComponentName cn) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setComponent(cn);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    private List<Map<String, Object>> getInstalledApps() {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
        List<Map<String, Object>> apps = new ArrayList<>();
        for (ResolveInfo ri : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("label", ri.loadLabel(pm).toString());
            map.put("icon", ri.loadIcon(pm));
            if (ri.activityInfo != null) {
                map.put("component", new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name));
            } else {
                map.put("component", null);
            }
            apps.add(map);
        }
        return apps;
    }

    private Bitmap drawLetterIcon(String letter, int color, int size) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.FILL);
        c.drawRoundRect(4, 4, size - 4, size - 4, 20, 20, p);
        p.setColor(Color.WHITE);
        p.setTextSize(size * 0.5f);
        p.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = p.getFontMetrics();
        c.drawText(letter, size / 2f, size / 2f - (fm.ascent + fm.descent) / 2, p);
        return bmp;
    }

    private class AppAdapter extends BaseAdapter {
        private Context context;
        private List<Map<String, Object>> apps;

        AppAdapter(Context context, List<Map<String, Object>> apps) {
            this.context = context;
            this.apps = apps;
        }

        @Override
        public int getCount() {
            return apps.size();
        }

        @Override
        public Object getItem(int position) {
            return apps.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            RelativeLayout container = new RelativeLayout(context);
            int size = 96;
            RelativeLayout.LayoutParams clp = new RelativeLayout.LayoutParams(size, size + 52);
            container.setLayoutParams(clp);

            Drawable d = (Drawable) apps.get(position).get("icon");
            Bitmap bmp = drawableToBitmap(d, size - 20, size - 20);

            ImageView iv = new ImageView(context);
            iv.setImageBitmap(bmp);
            RelativeLayout.LayoutParams ivp = new RelativeLayout.LayoutParams(size - 20, size - 20);
            ivp.addRule(RelativeLayout.CENTER_IN_PARENT);
            container.addView(iv, ivp);

            TextView tv = new TextView(context);
            tv.setText((String) apps.get(position).get("label"));
            tv.setTextSize(12f);
            tv.setTextColor(0xFFFFFFFF);
            tv.setGravity(Gravity.CENTER);
            tv.setMaxLines(2);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            RelativeLayout.LayoutParams tvp = new RelativeLayout.LayoutParams(
                    size + 20, 44);
            tvp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            container.addView(tv, tvp);

            return container;
        }

        private Bitmap drawableToBitmap(Drawable drawable, int width, int height) {
            if (drawable instanceof BitmapDrawable) {
                BitmapDrawable bd = (BitmapDrawable) drawable;
                Bitmap b = bd.getBitmap();
                return Bitmap.createScaledBitmap(b, width, height, true);
            }
            Bitmap bmp = Bitmap.createBitmap(width, height, Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            drawable.setBounds(0, 0, width, height);
            drawable.draw(canvas);
            return bmp;
        }
    }

    @Override
    public void onBackPressed() {
        if (!locked) {
            return;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timeHandler.removeCallbacks(timeRunnable);
    }
}