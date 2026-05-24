package com.example.tarotwhisper;

import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.cert.X509Certificate;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class GeminiHelper {
    // НОВЫЕ ДАННЫЕ (Client ID остался, Client Secret новый)
    private static final String CLIENT_ID = "019cade7-f4c8-7e6a-ab02-d2fd0ce6faff";
    private static final String CLIENT_SECRET = "14fa5665-5b27-451c-9dc8-3a542efb0889";  // ← НОВЫЙ!

    // Base64 для заголовка Authorization (можно не использовать, код сам кодирует)
    // private static final String BASE64_AUTH = "MDE5Y2FkZTctZjRjOC03ZTZhLWFiMDItZDJmZDBjZTZmYWZmOmY3Y2E1YWQ3LTBhYjUtNDVkOS1iMmJjLTUzZjUyN2IxYjlhYw==";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface PredictionCallback {
        void onSuccess(String prediction);
        void onError(String error);
    }

    public void generatePrediction(String question, String cardInfo, String cardMeaning, PredictionCallback callback) {
        executor.execute(() -> {
            try {
                disableSSL();

                String token = getToken();
                if (token == null) {
                    mainHandler.post(() -> callback.onError("❌ Ошибка авторизации GigaChat. Проверь VPN и интернет."));
                    return;
                }

                String answer = sendChatRequest(token, question, cardInfo);
                if (answer == null) {
                    mainHandler.post(() -> callback.onError("❌ GigaChat не отвечает. Проверь VPN и интернет."));
                    return;
                }

                mainHandler.post(() -> callback.onSuccess(answer));

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("❌ Ошибка: " + e.getMessage()));
            }
        });
    }

    private void disableSSL() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) { }
                        public void checkServerTrusted(X509Certificate[] certs, String authType) { }
                    }
            };
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        } catch (Exception e) {
            Log.e("GigaChat", "SSL error", e);
        }
    }

    private String getToken() {
        try {
            // Используем CLIENT_ID и CLIENT_SECRET (новый!)
            String credentials = CLIENT_ID + ":" + CLIENT_SECRET;
            String basicAuth = Base64.encodeToString(credentials.getBytes(), Base64.NO_WRAP);
            Log.d("GigaChat", "Basic Auth: " + basicAuth);

            URL url = new URL("https://ngw.devices.sberbank.ru:9443/api/v2/oauth");
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Basic " + basicAuth);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setRequestProperty("RqUID", UUID.randomUUID().toString());
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(30000);

            String body = "scope=GIGACHAT_API_PERS";
            OutputStream os = conn.getOutputStream();
            os.write(body.getBytes());
            os.flush();
            os.close();

            int responseCode = conn.getResponseCode();
            Log.d("GigaChat", "Token response code: " + responseCode);

            if (responseCode != 200) {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder error = new StringBuilder();
                String line;
                while ((line = errorReader.readLine()) != null) error.append(line);
                errorReader.close();
                Log.e("GigaChat", "Token error: " + error);
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) response.append(line);
            reader.close();

            JSONObject json = new JSONObject(response.toString());
            return json.getString("access_token");

        } catch (Exception e) {
            Log.e("GigaChat", "Token error", e);
            return null;
        }
    }

    private String sendChatRequest(String token, String question, String cardInfo) {
        try {
            String prompt = "Ты мудрый таролог. Отвечай на русском языке простыми абзацами. НЕ ИСПОЛЬЗУЙ markdown, НЕ ИСПОЛЬЗУЙ звёздочки *, НЕ ИСПОЛЬЗУЙ решётки #, НЕ ИСПОЛЬЗУЙ жирный текст, НЕ ИСПОЛЬЗУЙ заголовки. Используй только обычный текст и эмодзи.\n\n" +
                    "Вопрос пользователя: \"" + question + "\"\n\n" +
                    "Выпавшие карты:\n" + cardInfo + "\n\n" +
                    "Напиши предсказание (5-7 предложений). Свяжи ответ с картами. Будь честной. Закончи красивой фразой с эмодзи.";

            URL url = new URL("https://gigachat.devices.sberbank.ru/api/v1/chat/completions");
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(60000);
            conn.setReadTimeout(60000);

            JSONObject body = new JSONObject();
            body.put("model", "GigaChat");
            JSONArray messages = new JSONArray();
            JSONObject userMessage = new JSONObject();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.put(userMessage);
            body.put("messages", messages);
            body.put("temperature", 0.9);
            body.put("max_tokens", 800);

            OutputStream os = conn.getOutputStream();
            os.write(body.toString().getBytes());
            os.flush();
            os.close();

            int responseCode = conn.getResponseCode();
            Log.d("GigaChat", "Chat response code: " + responseCode);

            if (responseCode != 200) {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder error = new StringBuilder();
                String line;
                while ((line = errorReader.readLine()) != null) error.append(line);
                errorReader.close();
                Log.e("GigaChat", "Chat error: " + error);
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) response.append(line);
            reader.close();

            JSONObject json = new JSONObject(response.toString());
            return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");

        } catch (Exception e) {
            Log.e("GigaChat", "Chat error", e);
            return null;
        }
    }
}