package com.banglabridge.translator;

import android.graphics.Bitmap;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class GeminiClient {
    private GeminiClient() {}

    public interface Callback {
        void onSuccess(String text);
        void onError(String message);
    }

    public static void generate(String apiKey, String model, String prompt,
                                Bitmap image, Callback callback) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                if (apiKey == null || apiKey.trim().isEmpty()) {
                    throw new Exception("আগে Settings থেকে Gemini API Key বসান।");
                }
                String safeModel = (model == null || model.trim().isEmpty())
                        ? "gemini-3.8-flash" : model.trim();
                String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                        + safeModel + ":generateContent";

                JSONObject body = new JSONObject();
                JSONArray contents = new JSONArray();
                JSONObject content = new JSONObject();
                content.put("role", "user");
                JSONArray parts = new JSONArray();

                JSONObject textPart = new JSONObject();
                textPart.put("text", prompt);
                parts.put(textPart);

                if (image != null) {
                    Bitmap resized = image;
                    int maxSide = Math.max(image.getWidth(), image.getHeight());
                    if (maxSide > 1600) {
                        float ratio = 1600f / maxSide;
                        resized = Bitmap.createScaledBitmap(image,
                                Math.max(1, Math.round(image.getWidth() * ratio)),
                                Math.max(1, Math.round(image.getHeight() * ratio)), true);
                    }
                    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    resized.compress(Bitmap.CompressFormat.JPEG, 82, bytes);
                    JSONObject inline = new JSONObject();
                    inline.put("mimeType", "image/jpeg");
                    inline.put("data", Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP));
                    JSONObject imagePart = new JSONObject();
                    imagePart.put("inlineData", inline);
                    parts.put(imagePart);
                }

                content.put("parts", parts);
                contents.put(content);
                body.put("contents", contents);
                JSONObject generationConfig = new JSONObject();
                generationConfig.put("temperature", 0.2);
                generationConfig.put("maxOutputTokens", 2048);
                body.put("generationConfig", generationConfig);

                connection = (HttpURLConnection) new URL(endpoint).openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(60000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setRequestProperty("x-goog-api-key", apiKey.trim());

                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }

                int status = connection.getResponseCode();
                InputStream stream = (status >= 200 && status < 300)
                        ? connection.getInputStream() : connection.getErrorStream();
                String response = readAll(stream);

                if (status < 200 || status >= 300) {
                    String detail = "HTTP " + status;
                    try {
                        JSONObject error = new JSONObject(response).optJSONObject("error");
                        if (error != null) detail += ": " + error.optString("message", "API সমস্যা");
                    } catch (Exception ignored) {}
                    throw new Exception(detail);
                }

                JSONObject json = new JSONObject(response);
                JSONArray candidates = json.optJSONArray("candidates");
                if (candidates == null || candidates.length() == 0) {
                    throw new Exception("Gemini কোনো উত্তর দেয়নি। অন্য Model নির্বাচন করে দেখুন।");
                }
                JSONObject candidate = candidates.getJSONObject(0);
                JSONObject outContent = candidate.optJSONObject("content");
                JSONArray outParts = outContent == null ? null : outContent.optJSONArray("parts");
                StringBuilder answer = new StringBuilder();
                if (outParts != null) {
                    for (int i = 0; i < outParts.length(); i++) {
                        String piece = outParts.getJSONObject(i).optString("text", "");
                        if (!piece.isEmpty()) answer.append(piece);
                    }
                }
                if (answer.length() == 0) throw new Exception("উত্তর পাওয়া যায়নি।");
                String result = answer.toString().trim();
                android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
                main.post(() -> callback.onSuccess(result));
            } catch (Exception e) {
                String message = e.getMessage() == null ? "অজানা সমস্যা" : e.getMessage();
                android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
                main.post(() -> callback.onError(message));
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }

    private static String readAll(InputStream input) throws Exception {
        if (input == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) result.append(line);
        }
        return result.toString();
    }
                      }
