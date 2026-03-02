package com.pharmaledger.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.servlet.ServletContext;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gọi Google Gemini API qua REST (Java 8 compatible).
 * Đọc API key từ context-param "geminiApiKey" hoặc env GEMINI_API_KEY.
 */
public class GeminiService {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent";
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final Gson GSON = new Gson();

    /**
     * Lấy API key: ưu tiên context-param, sau đó env GEMINI_API_KEY.
     */
    public static String getApiKey(ServletContext ctx) {
        if (ctx != null) {
            String fromContext = ctx.getInitParameter("geminiApiKey");
            if (fromContext != null && !fromContext.trim().isEmpty())
                return fromContext.trim();
        }
        String fromEnv = System.getenv("GEMINI_API_KEY");
        return (fromEnv != null && !fromEnv.trim().isEmpty()) ? fromEnv.trim() : null;
    }

    /**
     * Gửi prompt tới Gemini, trả về nội dung text (hoặc null nếu lỗi / không có key).
     */
    public static String generateText(ServletContext ctx, String userPrompt) {
        String apiKey = getApiKey(ctx);
        if (apiKey == null)
            return null;
        try {
            URL url = new URL(BASE_URL + "?key=" + apiKey);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);

            JsonObject body = new JsonObject();
            JsonArray contents = new JsonArray();
            JsonObject content = new JsonObject();
            JsonArray parts = new JsonArray();
            JsonObject part = new JsonObject();
            part.addProperty("text", userPrompt);
            parts.add(part);
            content.add("parts", parts);
            contents.add(content);
            body.add("contents", contents);

            byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
            conn.setRequestProperty("Content-Length", String.valueOf(bytes.length));
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bytes);
            }

            int code = conn.getResponseCode();
            if (code != 200) {
                try (BufferedReader err = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = err.readLine()) != null) sb.append(line);
                    // log without exposing key
                    System.err.println("Gemini API error " + code + ": " + sb.toString());
                }
                return null;
            }

            StringBuilder response = new StringBuilder();
            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = in.readLine()) != null) response.append(line);
            }

            JsonObject root = GSON.fromJson(response.toString(), JsonObject.class);
            JsonArray candidates = root.getAsJsonArray("candidates");
            if (candidates == null || candidates.size() == 0)
                return null;
            JsonObject first = candidates.get(0).getAsJsonObject();
            JsonObject contentObj = first.getAsJsonObject("content");
            if (contentObj == null) return null;
            JsonArray responseParts = contentObj.getAsJsonArray("parts");
            if (responseParts == null || responseParts.size() == 0) return null;
            JsonElement textEl = responseParts.get(0).getAsJsonObject().get("text");
            return textEl == null ? null : textEl.getAsString().trim();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Strip markdown code block nếu Gemini trả về ```json ... ``` hoặc ``` ... ```.
     */
    public static String stripJsonBlock(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.startsWith("```")) {
            int start = s.indexOf('\n');
            if (start != -1) s = s.substring(start + 1);
            int end = s.lastIndexOf("```");
            if (end != -1) s = s.substring(0, end).trim();
        }
        return s;
    }

    /**
     * Parse chuỗi JSON là mảng các object { "date": "YYYY-MM-DD", "quantity": number }
     * Trả về list map với key "date" (String), "quantity" (Number).
     */
    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> parseForecastJson(String jsonText) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (jsonText == null || jsonText.isEmpty()) return list;
        try {
            String cleaned = stripJsonBlock(jsonText);
            JsonArray arr = GSON.fromJson(cleaned, JsonArray.class);
            if (arr == null) return list;
            for (JsonElement el : arr) {
                JsonObject o = el.getAsJsonObject();
                String date = o.has("date") ? o.get("date").getAsString() : null;
                Number qty = o.has("quantity") ? o.get("quantity").getAsNumber() : 0;
                if (date != null) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("date", date);
                    m.put("quantity", qty);
                    list.add(m);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
