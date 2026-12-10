package com.banglabridge.translator;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;

public class MainActivity extends Activity {
    private static final int PICK_IMAGE = 301;
    private android.content.SharedPreferences prefs;
    private EditText input, apiKey, model;
    private TextView output, status, imageLabel;
    private Bitmap selectedBitmap;
    private int directionIndex = 0;
    private static final String[] DIRECTIONS = {"বাংলা → আরবি", "আরবি → বাংলা", "English → বাংলা", "বাংলা → English"};
    private LinearLayout root;
    private String currentMode = "translate";
    private final StringBuilder chatHistory = new StringBuilder();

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
    private String pendingIncoming;

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF4F7F6);
        root.setPadding(dp(16), dp(12), dp(16), dp(16));

        TextView title = new TextView(this);
        title.setTypeface(appFont(), android.graphics.Typeface.BOLD);
        title.setText("বাংলা ব্রিজ");
        title.setTextSize(25);
        title.setTextColor(0xFF0B3D35);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setTypeface(appFont());
        subtitle.setText("দ্রুত বাংলা • আরবি • English অনুবাদ");
        subtitle.setTextSize(13);
        subtitle.setTextColor(0xFF52645F);
        root.addView(subtitle, margin(0, 0, 0, 12));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        Button translateTab = button("অনুবাদ");
        Button chatTab = button("AI Chat");
        Button settingsTab = button("Settings");
        nav.addView(translateTab, weightParams());
        nav.addView(chatTab, weightParams());
        nav.addView(settingsTab, weightParams());
        root.addView(nav, margin(0, 0, 0, 10));

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        translateTab.setOnClickListener(v -> { currentMode = "translate"; buildUi(); });
        chatTab.setOnClickListener(v -> { currentMode = "chat"; buildUi(); });
        settingsTab.setOnClickListener(v -> { currentMode = "settings"; buildUi(); });

        if ("settings".equals(currentMode)) {
            addSettings(body);
        } else if ("chat".equals(currentMode)) {
            addChat(body);
        } else {
            addTranslator(body);
        }

        TextView footer = new TextView(this);
        footer.setTypeface(appFont());
        footer.setText("Gemini AI • আপনার API Key আপনার ফোনে থাকে");
        footer.setTextColor(0xFF71817C);
        footer.setTextSize(11);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer, margin(0, 10, 0, 0));
        setContentView(root);

        if (pendingIncoming != null && input != null) {
            input.setText(pendingIncoming);
            pendingIncoming = null;
        }
    }

    private void addTranslator(LinearLayout body) {
        TextView label = section("কোন ভাষায় অনুবাদ করবেন?");
        body.addView(label);
        LinearLayout directions = new LinearLayout(this);
        Button direction = button(directionLabel());
        Button english = button("পরের ভাষা নির্বাচন");
        directions.addView(direction, weightParams());
        directions.addView(english, weightParams());
        body.addView(directions, margin(0, 0, 0, 10));
        direction.setOnClickListener(v -> {
            directionIndex = (directionIndex + 1) % DIRECTIONS.length;
            direction.setText(directionLabel());
        });
        english.setOnClickListener(v -> {
            directionIndex = (directionIndex + 1) % DIRECTIONS.length;
            direction.setText(directionLabel());
        });

        input = edit("এখানে মেসেজ লিখুন বা পেস্ট করুন", 4);
        body.addView(input, margin(0, 0, 0, 8));
        Button swap = button("পরবর্তী অনুবাদ দিক ↻");
        body.addView(swap, margin(0, 0, 0, 8));
        swap.setOnClickListener(v -> {
            directionIndex = (directionIndex + 1) % DIRECTIONS.length;
            direction.setText(directionLabel());
        });

        Button translate = button("অনুবাদ করুন");
        body.addView(translate, margin(0, 0, 0, 8));
        translate.setOnClickListener(v -> translateText());

        output = resultBox();
        body.addView(output, margin(0, 0, 0, 8));
        LinearLayout actions = new LinearLayout(this);
        Button copy = button("কপি");
        Button paste = button("ইনপুটে পেস্ট");
        actions.addView(copy, weightParams());
        actions.addView(paste, weightParams());
        body.addView(actions);
        copy.setOnClickListener(v -> copyText(output.getText().toString()));
        paste.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            if (cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence text = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
                input.setText(text);
            }
        });

        Button overlay = button("Floating Popup চালু করুন");
        body.addView(overlay, margin(0, 10, 0, 0));
        overlay.setOnClickListener(v -> startOverlay());
        status = smallStatus();
        body.addView(status, margin(0, 6, 0, 0));
    }

    private void addChat(LinearLayout body) {
        body.addView(section("Gemini AI Chat"));
        TextView note = smallStatus();
        note.setText("সাধারণ কথোপকথন করুন অথবা ছবি দিয়ে প্রশ্ন করুন।");
        body.addView(note);
        input = edit("আপনার মেসেজ লিখুন...", 4);
        body.addView(input, margin(0, 8, 0, 8));
        Button choose = button("ছবি নির্বাচন করুন");
        body.addView(choose, margin(0, 0, 0, 6));
        imageLabel = smallStatus();
        body.addView(imageLabel);
        choose.setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
            pick.setType("image/*");
            startActivityForResult(Intent.createChooser(pick, "ছবি নির্বাচন করুন"), PICK_IMAGE);
        });
        Button send = button("Gemini-কে পাঠান");
        body.addView(send, margin(0, 8, 0, 8));
        output = resultBox();
        body.addView(output);
        send.setOnClickListener(v -> sendChat());
        Button copy = button("উত্তর কপি করুন");
        body.addView(copy, margin(0, 8, 0, 0));
        copy.setOnClickListener(v -> copyText(output.getText().toString()));
    }

    private void addSettings(LinearLayout body) {
        body.addView(section("Gemini API সেটিংস"));
        TextView guide = smallStatus();
        guide.setText("Google AI Studio থেকে API Key তৈরি করে এখানে বসান। Key কাউকে দেবেন না।");
        body.addView(guide, margin(0, 0, 0, 8));

        apiKey = edit("Gemini API Key", 1);
        apiKey.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        apiKey.setText(prefs.getString("api_key", ""));
        body.addView(apiKey, margin(0, 0, 0, 8));

        model = edit("Gemini Model ID", 1);
        model.setText(prefs.getString("model", "gemini-3.8-flash"));
        body.addView(model, margin(0, 0, 0, 8));

        Button save = button("API Key Save করুন");
        body.addView(save, margin(0, 0, 0, 8));
        save.setOnClickListener(v -> {
            prefs.edit().putString("api_key", apiKey.getText().toString().trim())
                    .putString("model", model.getText().toString().trim()).apply();
            toast("সেভ হয়েছে");
        });
        Button test = button("API Key Test করুন");
        body.addView(test, margin(0, 0, 0, 8));
        test.setOnClickListener(v -> {
            prefs.edit().putString("api_key", apiKey.getText().toString().trim())
                    .putString("model", model.getText().toString().trim()).apply();
            TextView target = resultBox();
            body.addView(target, margin(0, 8, 0, 0));
            callGemini("শুধু লিখুন: API ঠিকভাবে কাজ করছে।", null, target);
        });

        body.addView(section("Floating Popup"));
        Button permission = button("Overlay Permission দিন");
        body.addView(permission, margin(0, 0, 0, 8));
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else toast("Overlay অনুমতি আগে থেকেই চালু আছে");
        });
        Button start = button("Floating আইকন চালু করুন");
        body.addView(start, margin(0, 0, 0, 8));
        start.setOnClickListener(v -> startOverlay());
        Button stop = button("Floating আইকন বন্ধ করুন");
        body.addView(stop);
        stop.setOnClickListener(v -> stopService(new Intent(this, FloatingService.class)));

        TextView privacy = smallStatus();
        privacy.setText("নোট: এই সংস্করণে API Key ফোনের Private Preferences-এ রাখা হয়; এটি পূর্ণ নিরাপদ Vault নয়। অ্যাপ আনইনস্টল করলে সেটিংস মুছে যাবে।");
        body.addView(privacy, margin(0, 12, 0, 0));
    }


    private void sendChat() {
        String userPrompt = input.getText().toString().trim();
        if (userPrompt.isEmpty() && selectedBitmap == null) {
            toast("মেসেজ লিখুন অথবা ছবি নির্বাচন করুন"); return;
        }
        if (userPrompt.isEmpty()) userPrompt = "এই ছবিটি বিশ্লেষণ করে বাংলায় বুঝিয়ে বলুন।";
        final String sentText = userPrompt;
        String fullPrompt = "তুমি আমার বাংলা ভাষার AI সহকারী। সব উত্তর সহজ বাংলায় দেবে। "
                + "আগের কথোপকথন ও নতুন বার্তার ভিত্তিতে উত্তর দাও।\n\n"
                + chatHistory + "\nব্যবহারকারী: " + sentText + "\nসহকারী:";
        String key = prefs.getString("api_key", "");
        String selectedModel = prefs.getString("model", "gemini-3.8-flash");
        Bitmap imageForRequest = selectedBitmap;
        output.setText("উত্তর তৈরি হচ্ছে...");
        GeminiClient.generate(key, selectedModel, fullPrompt, imageForRequest,
                new GeminiClient.Callback() {
                    @Override public void onSuccess(String answer) {
                        chatHistory.append("ব্যবহারকারী: ").append(sentText).append("\n")
                                .append("সহকারী: ").append(answer).append("\n\n");
                        output.setText(chatHistory.toString());
                        input.setText("");
                        selectedBitmap = null;
                        if (imageLabel != null) imageLabel.setText("ছবি নির্বাচন করা হয়নি");
                    }
                    @Override public void onError(String message) {
                        output.setText("সমস্যা হয়েছে:\n" + message);
                    }
                });
    }

    private void translateText() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) { toast("আগে মেসেজ লিখুন"); return; }
        String instruction = "তুমি একজন দক্ষ অনুবাদক। নিচের লেখাটি স্বাভাবিক, কথোপকথনের উপযোগী ভাষায় অনুবাদ করো। "
                + "অর্থ, নাম, সংখ্যা ও ইমোজি অপরিবর্তিত রাখো। শুধু অনুবাদ দাও, বাড়তি ব্যাখ্যা নয়। "
                + "লেখার ভাষা শনাক্ত করো। লক্ষ্য ভাষা: " + targetLanguage(text) + ".\n\nলেখা:\n" + text;
        callGemini(instruction, null, output);
    }

    private String directionLabel() { return DIRECTIONS[directionIndex]; }

    private String targetLanguage(String text) {
        switch (directionIndex) {
            case 0: return "আরবি (আধুনিক প্রমিত আরবি)";
            case 1: return "বাংলা";
            case 2: return "বাংলা";
            default: return "ইংরেজি";
        }
    }

    private void callGemini(String prompt, Bitmap image, TextView target) {
        String key = prefs.getString("api_key", "");
        String selectedModel = prefs.getString("model", "gemini-3.8-flash");
        target.setText("অনুবাদ হচ্ছে... একটু অপেক্ষা করুন");
        GeminiClient.generate(key, selectedModel, prompt, image, new GeminiClient.Callback() {
            @Override public void onSuccess(String text) { target.setText(text); }
            @Override public void onError(String message) { target.setText("সমস্যা হয়েছে:\n" + message); }
        });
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

    private void copyText(String text) {
        if (text == null || text.trim().isEmpty()) { toast("কপি করার মতো লেখা নেই"); return; }
        ClipboardManager cm = (ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("BanglaBridge", text));
        toast("কপি হয়েছে");
    }

    private android.graphics.Typeface appFont() {
        try { return android.graphics.Typeface.createFromAsset(getAssets(), "fonts/Lohit-Bengali.ttf"); }
        catch (Exception e) { return android.graphics.Typeface.DEFAULT; }
    }
    private TextView section(String text) {
        TextView t = new TextView(this);
        t.setTypeface(appFont(), android.graphics.Typeface.BOLD);
        t.setText(text); t.setTextSize(17); t.setTextColor(0xFF0B3D35);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        return t;
    }
    private TextView resultBox() {
        TextView t = new TextView(this);
        t.setTypeface(appFont());
        t.setText("এখানে অনুবাদ দেখা যাবে");
        t.setTextSize(17); t.setTextColor(0xFF18332D);
        t.setTextIsSelectable(true);
        t.setPadding(dp(14), dp(14), dp(14), dp(14));
        t.setBackgroundColor(0xFFFFFFFF);
        return t;
    }
    private TextView smallStatus() {
        TextView t = new TextView(this);
        t.setTypeface(appFont());
        t.setTextSize(12); t.setTextColor(0xFF52645F);
        return t;
    }
    private EditText edit(String hint, int lines) {
        EditText e = new EditText(this);
        e.setTypeface(appFont());
        e.setHint(hint); e.setTextSize(16); e.setTextColor(0xFF18332D);
        e.setGravity(Gravity.TOP | Gravity.START);
        e.setMinLines(lines); e.setPadding(dp(12), dp(10), dp(12), dp(10));
        e.setBackgroundColor(0xFFFFFFFF);
        return e;
    }
    private Button button(String text) {
        Button b = new Button(this);
        b.setTypeface(appFont());
        b.setText(text); b.setAllCaps(false); b.setTextSize(13);
        b.setTextColor(0xFFFFFFFF); b.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF176B5B));
        return b;
    }
    private LinearLayout.LayoutParams weightParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1);
        p.setMargins(dp(3), 0, dp(3), 0); return p;
    }
    private LinearLayout.LayoutParams margin(int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(dp(l), dp(t), dp(r), dp(b)); return p;
    }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
            }
