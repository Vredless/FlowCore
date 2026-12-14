package ru.flowcore.telegram;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ru.flowcore.FlowCore;
import ru.flowcore.util.HmacUtil;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class TelegramBridge {

    public enum ConfirmState { OK, NOT_LINKED, ERROR }

    public static class ConfirmResult {
        public final ConfirmState state;
        public final String requestId;

        public ConfirmResult(ConfirmState state, String requestId) {
            this.state = state;
            this.requestId = requestId;
        }
    }

    private final FlowCore plugin;
    private final String baseUrl;
    private final String secret;
    private final boolean enabled;

    public TelegramBridge(FlowCore plugin) {
        this.plugin = plugin;
        this.enabled = plugin.getConfig().getBoolean("telegram.enabled", false);
        this.baseUrl = plugin.getConfig().getString("telegram.service-url", "http://127.0.0.1:8080");
        this.secret = plugin.getConfig().getString("telegram.hmac-secret", "");
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** POST /api/v1/link/generate -> код привязки или null */
    public String generateLinkCode(UUID uuid, String playerName) {
        try {
            JsonObject body = new JsonObject();
            body.addProperty("uuid", uuid.toString());
            body.addProperty("player", playerName);

            JsonObject resp = signedRequest("POST", "/api/v1/link/generate", body.toString());
            if (resp != null && resp.has("code")) {
                return resp.get("code").getAsString();
            }
            return null;
        } catch (Exception e) {
            plugin.getLogger().warning("2FA link error: " + e.getMessage());
            return null;
        }
    }

    /** POST /api/v1/confirm -> request_id / NOT_LINKED / ERROR */
    public ConfirmResult requestConfirmation(UUID uuid, String playerName) {
        try {
            JsonObject body = new JsonObject();
            body.addProperty("uuid", uuid.toString());
            body.addProperty("player", playerName);

            Response resp = signedRequestRaw("POST", "/api/v1/confirm", body.toString());
            if (resp == null) return new ConfirmResult(ConfirmState.ERROR, null);

            if (resp.code == 404) {
                return new ConfirmResult(ConfirmState.NOT_LINKED, null);
            }
            if (resp.code >= 400 || resp.json == null || !resp.json.has("request_id")) {
                return new ConfirmResult(ConfirmState.ERROR, null);
            }
            return new ConfirmResult(ConfirmState.OK, resp.json.get("request_id").getAsString());
        } catch (Exception e) {
            plugin.getLogger().warning("2FA confirm error: " + e.getMessage());
            return new ConfirmResult(ConfirmState.ERROR, null);
        }
    }

    /** GET /api/v1/result/{id} -> pending|approved|denied|timeout|null */
    public String getStatus(String requestId) {
        try {
            JsonObject resp = signedRequest("GET", "/api/v1/result/" + requestId, "");
            if (resp != null && resp.has("status")) {
                return resp.get("status").getAsString();
            }
            return null;
        } catch (Exception e) {
            plugin.getLogger().warning("2FA poll error: " + e.getMessage());
            return null;
        }
    }

    private JsonObject signedRequest(String method, String path, String body) throws Exception {
        Response r = signedRequestRaw(method, path, body);
        if (r == null || r.code >= 400) return null;
        return r.json;
    }

    private static class Response {
        final int code;
        final JsonObject json;

        Response(int code, JsonObject json) {
            this.code = code;
            this.json = json;
        }
    }

    private Response signedRequestRaw(String method, String path, String body) throws Exception {
        String ts = String.valueOf(System.currentTimeMillis() / 1000);
        String message = ts + ":" + method + ":" + path + ":" + body;
        String sig = HmacUtil.hmacSha256(message, secret);

        HttpURLConnection con = (HttpURLConnection) new URL(baseUrl + path).openConnection();
        con.setRequestMethod(method);
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);
        con.setRequestProperty("X-Timestamp", ts);
        con.setRequestProperty("X-Signature", sig);

        if ("POST".equals(method)) {
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            try (OutputStream os = con.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }

        int code = con.getResponseCode();
        InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream();
        String text = "";
        if (is != null) {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            text = sb.toString();
        }

        JsonObject json = null;
        if (!text.isEmpty()) {
            JsonElement el = new JsonParser().parse(text);
            if (el != null && el.isJsonObject()) {
                json = el.getAsJsonObject();
            }
        }
        return new Response(code, json);
    }
}
