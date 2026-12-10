package com.banglabridge.translator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;

public class MainActivity extends Activity {
    private static final int PICK_IMAGE = 301;
    private static final String[] DIRECTIONS = {
            "বাংলা → আরবি", "আরবি → বাংলা", "English → বাংলা", "বাংলা → English"
    };

    private android.content.SharedPreferences prefs;
    private EditText input, apiKey, model;
    private TextView output, imageLabel;
    private Bitmap selectedBitmap;
    private int directionIndex = 0;
    private String currentMode = "translate";
    private String pendingIncoming;
    private final StringBuilder chatHistory = new StringBuilder();

    private static final int INK = 0xFF142D29;
    private static final int MUTED = 0xFF6C7D79;
    private static final int GREEN = 0xFF126B59;
    private static final int DARK_GREEN = 0xFF0A4037;
    private static final int BG = 0xFFF3F6F5;
    private static final int WHITE = 0xFFFFFFFF;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        handleIncoming(getIntent());
        buildUi();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncoming(intent);
        if (input != null) buildUi();
    }

    private void handleIncoming(Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        String incoming = null;
        if (Intent.ACTION_PROCESS_TEXT.equals(action)) {
            incoming = intent.getStringExtra(Intent.EXTRA_PROCESS_TEXT);
        } else if (Intent.ACTION_SEND.equals(action)) {
            incoming = intent.getStringExtra(Intent.EXTRA_TEXT);
        }
        if (incoming != null) pendingIncoming = incoming;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(15), dp(14), dp(15), dp(14));
        header.setBackground(gradient(new int[]{DARK_GREEN, GREEN}, dp(22)));

        TextView logo = new TextView(this);
        logo.setText("ب");
        logo.setTextColor(WHITE);
        logo.setTextSize(27);
        logo.setGravity(Gravity.CENTER);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setBackground(round(0x33FFFFFF, dp(16)));
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(52), dp(52));
        header.addView(logo, logoParams);

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(dp(12), 0, 0, 0);
        TextView title = text("বাংলা ব্রিজ", 22, WHITE, true);
        TextView subtitle = text("AI TRANSLATOR  •  বাংলা · العربية · English", 10, 0xFFD5EAE4, false);
        brandText.addView(title);
        brandText.addView(subtitle);
        header.addView(brandText, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(header, margin(0, 0, 0, 14));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(dp(4), dp(4), dp(4), dp(4));
        nav.setBackground(round(WHITE, dp(18)));
        Button translateTab = navButton("অনুবাদ", "translate".equals(currentMode));
        Button chatTab = navButton("AI Chat", "chat".equals(currentMode));
        Button settingsTab = navButton("সেটিংস", "settings".equals(currentMode));
        nav.addView(translateTab, weightParams(dp(44)));
        nav.addView(chatTab, weightParams(dp(44)));
        nav.addView(settingsTab, weightParams(dp(44)));
        root.addView(nav, margin(0, 0, 0, 14));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        translateTab.setOnClickListener(v -> { currentMode = "translate"; buildUi(); });
        chatTab.setOnClickListener(v -> { currentMode = "chat"; buildUi(); });
        settingsTab.setOnClickListener(v -> { currentMode = "settings"; buildUi(); });

        if ("settings".equals(currentMode)) addSettings(body);
        else if ("chat".equals(currentMode)) addChat(body);
        else addTranslator(body);

        TextView footer = text("POWERED BY GEMINI AI", 10, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer, margin(0, 12, 0, 2));
        setContentView(root);

        if (pendingIncoming != null && input != null) {
            input.setText(pendingIncoming);
            pendingIncoming = null;
        }
    }

    private void addTranslator(LinearLayout body) {
        LinearLayout card = card();
        card.addView(text("আপনি কোন ভাষায় অনুবাদ করবেন?", 18, INK, true));
        TextView hint = text("একবার চাপুন, চারটি ভাষার মধ্যে বেছে নিন", 12, MUTED, false);
        card.addView(hint, margin(0, 3, 0, 12));

        Button direction = button("⇄   " + directionLabel() + "   ▾", true);
        card.addView(direction, margin(0, 0, 0, 12));
        direction.setOnClickListener(v -> showDirectionPicker(direction));

        input = edit("এখানে মেসেজ লিখুন বা পেস্ট করুন", 4);
        card.addView(input, margin(0, 0, 0, 12));

        Button translate = button("অনুবাদ করুন  →", true);
        card.addView(translate);
        translate.setOnClickListener(v -> translateText());
        body.addView(card, margin(0, 0, 0, 14));

        LinearLayout resultCard = card();
        LinearLayout resultHeader = new LinearLayout(this);
        resultHeader.setGravity(Gravity.CENTER_VERTICAL);
        resultHeader.setOrientation(LinearLayout.HORIZONTAL);
        resultHeader.addView(text("অনুবাদের ফলাফল", 17, INK, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        resultHeader.addView(text("AI RESULT", 10, GREEN, true));
        resultCard.addView(resultHeader);
        output = resultBox();
        resultCard.addView(output, margin(0, 10, 0, 10));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button copy = button("কপি করুন", false);
        Button paste = button("পেস্ট করুন", false);
        actions.addView(copy, weightParams(dp(46)));
        actions.addView(paste, weightParams(dp(46)));
        resultCard.addView(actions);
        copy.setOnClickListener(v -> copyText(output.getText().toString()));
        paste.setOnClickListener(v -> pasteText());
        body.addView(resultCard, margin(0, 0, 0, 14));

        LinearLayout popupCard = card();
        popupCard.addView(text("যেকোনো অ্যাপের সঙ্গে ব্যবহার", 16, INK, true));
        popupCard.addView(text("Floating bubble চালু করে অন্য অ্যাপ থেকেও দ্রুত অনুবাদ খুলুন।", 12, MUTED, false),
                margin(0, 4, 0, 10));
        Button overlay = button("Floating Popup চালু করুন", false);
        popupCard.addView(overlay);
        overlay.setOnClickListener(v -> startOverlay());
        body.addView(popupCard);
    }

    private void showDirectionPicker(Button directionButton) {
        new AlertDialog.Builder(this)
                .setTitle("অনুবাদের ভাষা নির্বাচন করুন")
                .setSingleChoiceItems(DIRECTIONS, directionIndex, (dialog, which) -> {
                    directionIndex = which;
                    directionButton.setText("⇄   " + directionLabel() + "   ▾");
                    dialog.dismiss();
                })
                .setNegativeButton("বন্ধ করুন", null)
                .show();
    }

    private void addChat(LinearLayout body) {
        LinearLayout card = card();
        card.addView(text("Gemini AI Chat", 19, INK, true));
        card.addView(text("বাংলায় প্রশ্ন করুন, ছবি যোগ করে সেটি বুঝে নিন।", 12, MUTED, false),
                margin(0, 3, 0, 10));
        input = edit("আপনার মেসেজ লিখুন...", 4);
        card.addView(input, margin(0, 0, 0, 10));

        Button choose = button("＋  ছবি নির্বাচন করুন", false);
        card.addView(choose, margin(0, 0, 0, 6));
        imageLabel = text("কোনো ছবি নির্বাচন করা হয়নি", 12, MUTED, false);
        card.addView(imageLabel, margin(0, 0, 0, 8));
        choose.setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
            pick.setType("image/*");
            startActivityForResult(Intent.createChooser(pick, "ছবি নির্বাচন করুন"), PICK_IMAGE);
        });

        Button send = button("Gemini-কে পাঠান  →", true);
        card.addView(send);
        send.setOnClickListener(v -> sendChat());
        body.addView(card, margin(0, 0, 0, 14));

        LinearLayout resultCard = card();
        resultCard.addView(text("কথোপকথন", 17, INK, true));
        output = resultBox();
        resultCard.addView(output, margin(0, 8, 0, 8));
        Button copy = button("উত্তর কপি করুন", false);
        resultCard.addView(copy);
        copy.setOnClickListener(v -> copyText(output.getText().toString()));
        body.addView(resultCard);
    }

    private void addSettings(LinearLayout body) {
        LinearLayout card = card();
        card.addView(text("Gemini API সেটিংস", 19, INK, true));
        card.addView(text("Google AI Studio থেকে API Key তৈরি করে এখানে বসান।", 12, MUTED, false),
                margin(0, 3, 0, 12));
        apiKey = edit("Gemini API Key", 1);
        apiKey.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        apiKey.setText(prefs.getString("api_key", ""));
        card.addView(apiKey, margin(0, 0, 0, 8));

        model = edit("Gemini Model ID", 1);
        model.setText(prefs.getString("model", "gemini-3.5-flash"));
        card.addView(model, margin(0, 0, 0, 10));

        Button save = button("API Key Save করুন", true);
        card.addView(save, margin(0, 0, 0, 8));
        save.setOnClickListener(v -> saveApiSettings());
        Button test = button("API Key Test করুন", false);
        card.addView(test);
        test.setOnClickListener(v -> {
            saveApiSettings();
            TextView target = resultBox();
            card.addView(target, margin(0, 10, 0, 0));
            callGemini("শুধু লিখুন: API ঠিকভাবে কাজ করছে।", null, target);
        });
        body.addView(card, margin(0, 0, 0, 14));

        LinearLayout popup = card();
        popup.addView(text("Floating Popup", 17, INK, true));
        Button permission = button("Overlay Permission দিন", false);
        popup.addView(permission, margin(0, 8, 0, 8));
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else toast("Overlay অনুমতি আগে থেকেই চালু আছে");
        });
        Button start = button("Floating আইকন চালু করুন", true);
        popup.addView(start, margin(0, 0, 0, 8));
        start.setOnClickListener(v -> startOverlay());
        Button stop = button("Floating আইকন বন্ধ করুন", false);
        popup.addView(stop);
        stop.setOnClickListener(v -> stopService(new Intent(this, FloatingService.class)));
        popup.addView(text("API Key ফোনের Private Preferences-এ রাখা হয়; এটি পূর্ণ নিরাপদ Vault নয়।", 11, MUTED, false),
                margin(0, 10, 0, 0));
        body.addView(popup);
    }

    private void saveApiSettings() {
        prefs.edit().putString("api_key", apiKey.getText().toString().trim())
                .putString("model", model.getText().toString().trim()).apply();
        toast("সেটিংস সেভ হয়েছে");
    }

    private void sendChat() {
        String userPrompt = input.getText().toString().trim();
        if (userPrompt.isEmpty() && selectedBitmap == null) {
            toast("মেসেজ লিখুন অথবা ছবি নির্বাচন করুন"); return;
        }
        if (userPrompt.isEmpty()) userPrompt = "এই ছবিটি বিশ্লেষণ করে বাংলায় বুঝিয়ে বলুন।";
        final String sentText = userPrompt;
        String fullPrompt = "তুমি আমার বাংলা ভাষার AI সহকারী। সব উত্তর সহজ বাংলায় দেবে। "
                + "আগের কথোপকথন ও নতুন বার্তার ভিত্তিতে উত্তর দাও.\n\n"
                + chatHistory + "\nব্যবহারকারী: " + sentText + "\nসহকারী:";
        Bitmap imageForRequest = selectedBitmap;
        output.setText("উত্তর তৈরি হচ্ছে...");
        GeminiClient.generate(prefs.getString("api_key", ""),
                prefs.getString("model", "gemini-3.5-flash"), fullPrompt, imageForRequest,
                new GeminiClient.Callback() {
                    @Override public void onSuccess(String answer) {
                        chatHistory.append("ব্যবহারকারী: ").append(sentText).append("\n")
                                .append("সহকারী: ").append(answer).append("\n\n");
                        output.setText(chatHistory.toString());
                        input.setText("");
                        selectedBitmap = null;
                        if (imageLabel != null) imageLabel.setText("কোনো ছবি নির্বাচন করা হয়নি");
                    }
                    @Override public void onError(String message) {
                        output.setText("সমস্যা হয়েছে:\n" + message);
                    }
                });
    }

    private void translateText() {
        String source = input.getText().toString().trim();
        if (source.isEmpty()) { toast("আগে মেসেজ লিখুন"); return; }
        String[] sourceNames = {"বাংলা", "আরবি", "ইংরেজি", "বাংলা"};
        String[] targetNames = {"আরবি", "বাংলা", "বাংলা", "ইংরেজি"};
        String instruction = "তুমি একজন দক্ষ অনুবাদক। উৎস ভাষা: " + sourceNames[directionIndex]
                + "। লক্ষ্য ভাষা: " + targetNames[directionIndex] + "। "
                + "লেখাটি স্বাভাবিক, কথোপকথনের উপযোগী ভাষায় অনুবাদ করো। "
                + "অর্থ, নাম, সংখ্যা ও ইমোজি অপরিবর্তিত রাখো। শুধু অনুবাদ দাও, বাড়তি ব্যাখ্যা নয়।\n\nলেখা:\n"
                + source;
        callGemini(instruction, null, output);
    }

    private String directionLabel() { return DIRECTIONS[directionIndex]; }

    private void callGemini(String prompt, Bitmap image, TextView target) {
        String key = prefs.getString("api_key", "");
        String selectedModel = prefs.getString("model", "gemini-3.5-flash");
        target.setText("অনুবাদ হচ্ছে... একটু অপেক্ষা করুন");
        GeminiClient.generate(key, selectedModel, prompt, image, new GeminiClient.Callback() {
            @Override public void onSuccess(String result) { target.setText(result); }
            @Override public void onError(String message) { target.setText("সমস্যা হয়েছে:\n" + message); }
        });
    }

    private void pasteText() {
        ClipboardManager cm = (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        if (cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence value = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
            input.setText(value);
        } else toast("Clipboard খালি");
    }

    private void toggleOverlay() {
        if (Settings.canDrawOverlays(this)) {
            stopService(new Intent(this, FloatingService.class));
            startOverlay();
        } else {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }
    }

    private void startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            toast("আগে Overlay Permission দিন"); return;
        }
        startService(new Intent(this, FloatingService.class));
        toast("Floating আইকন চালু হয়েছে");
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                selectedBitmap = BitmapFactory.decodeStream(in);
                if (imageLabel != null) imageLabel.setText("ছবি যোগ হয়েছে ✓");
            } catch (Exception e) { toast("ছবি খোলা যায়নি"); }
        }
    }

    private void copyText(String value) {
        if (value == null || value.trim().isEmpty()) { toast("কপি করার মতো লেখা নেই"); return; }
        ClipboardManager cm = (ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("BanglaBridge", value));
        toast("কপি হয়েছে");
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(16));
        box.setBackground(round(WHITE, dp(20)));
        return box;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setTypeface(appFont(), bold ? Typeface.BOLD : Typeface.NORMAL);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private TextView resultBox() {
        TextView t = text("এখানে ফলাফল দেখা যাবে", 16, INK, false);
        t.setTextIsSelectable(true);
        t.setMinHeight(dp(100));
        t.setGravity(Gravity.TOP | Gravity.START);
        t.setPadding(dp(14), dp(14), dp(14), dp(14));
        t.setBackground(round(0xFFF5F8F7, dp(14)));
        return t;
    }

    private EditText edit(String hint, int lines) {
        EditText e = new EditText(this);
        e.setTypeface(appFont());
        e.setHint(hint);
        e.setTextSize(16);
        e.setTextColor(INK);
        e.setHintTextColor(0xFF8B9995);
        e.setGravity(Gravity.TOP | Gravity.START);
        e.setMinLines(lines);
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        e.setBackground(round(0xFFF8FAF9, dp(14), 0xFFDDE7E3));
        return e;
    }

    private Button button(String label, boolean primary) {
        Button b = new Button(this);
        b.setTypeface(appFont(), Typeface.BOLD);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(primary ? WHITE : GREEN);
        b.setPadding(dp(12), dp(5), dp(12), dp(5));
        b.setBackground(primary
                ? gradient(new int[]{DARK_GREEN, GREEN}, dp(14))
                : round(0xFFEAF3F0, dp(14)));
        return b;
    }

    private Button navButton(String label, boolean selected) {
        Button b = new Button(this);
        b.setTypeface(appFont(), Typeface.BOLD);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setTextColor(selected ? WHITE : MUTED);
        b.setPadding(dp(4), 0, dp(4), 0);
        b.setBackground(selected ? round(GREEN, dp(13)) : round(0x00FFFFFF, dp(13)));
        return b;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private GradientDrawable round(int color, int radius, int stroke) {
        GradientDrawable d = round(color, radius);
        d.setStroke(dp(1), stroke);
        return d;
    }

    private GradientDrawable gradient(int[] colors, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
        d.setCornerRadius(radius);
        return d;
    }

    private Typeface appFont() {
        try { return Typeface.createFromAsset(getAssets(), "fonts/Lohit-Bengali.ttf"); }
        catch (Exception e) { return Typeface.DEFAULT; }
    }

    private LinearLayout.LayoutParams weightParams(int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, height, 1);
        p.setMargins(dp(3), 0, dp(3), 0);
        return p;
    }

    private LinearLayout.LayoutParams margin(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return p;
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
