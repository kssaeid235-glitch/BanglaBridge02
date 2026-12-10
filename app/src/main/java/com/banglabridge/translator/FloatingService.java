package com.banglabridge.translator;

import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class FloatingService extends Service {
    private WindowManager windowManager;
    private TextView bubble;
    private WindowManager.LayoutParams bubbleParams;
    private LinearLayout popup;
    private WindowManager.LayoutParams popupParams;
    private int direction = 0;
    private final String[] directions = {"বাংলা → আরবি", "আরবি → বাংলা", "English → বাংলা", "বাংলা → English"};

    @Override public void onCreate() {
        super.onCreate();
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return; }
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        bubble = new TextView(this);
        bubble.setText("ব");
        bubble.setTextSize(22);
        bubble.setTextColor(0xFFFFFFFF);
        bubble.setGravity(Gravity.CENTER);
        bubble.setBackground(bubbleBackground());
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        bubbleParams = new WindowManager.LayoutParams(dp(54), dp(54), type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        bubbleParams.x = dp(10);
        bubble.setOnClickListener(v -> { if (popup == null) showPopup(); else hidePopup(); });
        bubble.setOnTouchListener(new android.view.View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;
            @Override public boolean onTouch(android.view.View v, android.view.MotionEvent e) {
                if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                    startX = bubbleParams.x; startY = bubbleParams.y;
                    downX = e.getRawX(); downY = e.getRawY();
                    return false;
                }
                if (e.getAction() == android.view.MotionEvent.ACTION_MOVE) {
                    bubbleParams.x = startX + (int)(downX - e.getRawX());
                    bubbleParams.y = startY + (int)(e.getRawY() - downY);
                    try { windowManager.updateViewLayout(bubble, bubbleParams); } catch (Exception ignored) {}
                    return true;
                }
                return false;
            }
        });
        try { windowManager.addView(bubble, bubbleParams); } catch (Exception e) { stopSelf(); }
    }

    private void showPopup() {
        if (popup != null) return;
        popup = new LinearLayout(this);
        popup.setOrientation(LinearLayout.VERTICAL);
        popup.setPadding(dp(14), dp(12), dp(14), dp(12));
        popup.setBackground(roundBackground(0xFFF4F7F6));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = new TextView(this);
        heading.setText("দ্রুত অনুবাদ"); heading.setTextSize(18);
        heading.setTextColor(0xFF0B3D35); heading.setTypeface(null, android.graphics.Typeface.BOLD);
        top.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        Button close = smallButton("✕");
        top.addView(close, new LinearLayout.LayoutParams(dp(44), dp(42)));
        popup.addView(top);

        Button directionButton = smallButton(directions[direction]);
        popup.addView(directionButton, margins(0, dp(8), 0, dp(6)));
        directionButton.setOnClickListener(v -> {
            direction = (direction + 1) % directions.length;
            directionButton.setText(directions[direction]);
        });

        EditText source = new EditText(this);
        source.setHint("মেসেজ লিখুন বা পেস্ট করুন");
        source.setTextSize(16); source.setMinLines(3); source.setGravity(Gravity.TOP | Gravity.START);
        source.setPadding(dp(10), dp(8), dp(10), dp(8));
        source.setBackground(roundBackground(0xFFFFFFFF));
        popup.addView(source, margins(0, 0, 0, dp(8)));

        Button translate = smallButton("অনুবাদ করুন");
        popup.addView(translate, margins(0, 0, 0, dp(8)));
        TextView result = new TextView(this);
        result.setText("অনুবাদ এখানে দেখা যাবে"); result.setTextSize(16);
        result.setTextColor(0xFF18332D); result.setPadding(dp(10), dp(10), dp(10), dp(10));
        result.setBackground(roundBackground(0xFFFFFFFF)); result.setMinHeight(dp(70));
        popup.addView(result, margins(0, 0, 0, dp(8)));

        Button copy = smallButton("ফলাফল কপি করুন");
        popup.addView(copy);
        copy.setOnClickListener(v -> {
            String value = result.getText().toString();
            if (value.equals("অনুবাদ এখানে দেখা যাবে") || value.startsWith("অনুবাদ হচ্ছে")) {
                Toast.makeText(this, "কপি করার মতো লেখা নেই", Toast.LENGTH_SHORT).show(); return;
            }
            ClipboardManager cm = (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("BanglaBridge", value));
            Toast.makeText(this, "কপি হয়েছে; চ্যাটে পেস্ট করুন", Toast.LENGTH_SHORT).show();
        });
        close.setOnClickListener(v -> hidePopup());
        translate.setOnClickListener(v -> {
            String text = source.getText().toString().trim();
            if (text.isEmpty()) { Toast.makeText(this, "আগে মেসেজ লিখুন", Toast.LENGTH_SHORT).show(); return; }
            String target;
            switch (direction) {
                case 0: target = "আরবি (আধুনিক প্রমিত আরবি)"; break;
                case 1: case 2: target = "বাংলা"; break;
                default: target = "ইংরেজি";
            }
            String prompt = "নিচের মেসেজটি স্বাভাবিক কথোপকথনের ভাষায় " + target
                    + " ভাষায় অনুবাদ করো। শুধু অনুবাদ দাও।\n\n" + text;
            String key = getSharedPreferences("settings", MODE_PRIVATE).getString("api_key", "");
            String model = getSharedPreferences("settings", MODE_PRIVATE)
                    .getString("model", "gemini-3.8-flash");
            result.setText("অনুবাদ হচ্ছে...");
            GeminiClient.generate(key, model, prompt, null, new GeminiClient.Callback() {
                @Override public void onSuccess(String answer) { result.setText(answer); }
                @Override public void onError(String message) { result.setText("সমস্যা: " + message); }
            });
        });

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        popupParams = new WindowManager.LayoutParams(
                (int)(getResources().getDisplayMetrics().widthPixels * 0.90),
                WindowManager.LayoutParams.WRAP_CONTENT, type,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        popupParams.gravity = Gravity.CENTER;
        popupParams.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        try { windowManager.addView(popup, popupParams); }
        catch (Exception e) { popup = null; Toast.makeText(this, "Popup চালু করা যায়নি", Toast.LENGTH_SHORT).show(); }
    }

    private void hidePopup() {
        if (popup != null) {
            try { windowManager.removeView(popup); } catch (Exception ignored) {}
            popup = null;
        }
    }

    private Button smallButton(String text) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false); b.setTextSize(13);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF176B5B));
        return b;
    }
    private LinearLayout.LayoutParams margins(int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(l, t, r, b); return p;
    }
    private android.graphics.drawable.GradientDrawable bubbleBackground() {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(0xFF176B5B); d.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        d.setStroke(dp(2), 0xFFFFFFFF); return d;
    }
    private android.graphics.drawable.GradientDrawable roundBackground(int color) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(12)); d.setStroke(dp(1), 0xFFDCE6E2); return d;
    }
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onDestroy() {
        hidePopup();
        if (windowManager != null && bubble != null) {
            try { windowManager.removeView(bubble); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
                                                                               }
