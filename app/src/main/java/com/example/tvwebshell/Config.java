package com.example.tvwebshell;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Читает assets/config.json. Все сайты и настройки задаются только там. */
public final class Config {
    private static JSONObject root;

    private Config() {}

    public static synchronized JSONObject root(Context c) {
        if (root == null) {
            try (InputStream in = c.getAssets().open("config.json")) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                root = new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));
            } catch (Exception e) {
                Log.e("TVWebShell", "Config: ошибка чтения config.json: " + e, e);
                root = new JSONObject();
            }
        }
        return root;
    }

    public static String startUrl(Context c) {
        return root(c).optString("start_url", "https://example.com/");
    }

    public static String player(Context c) {
        return root(c).optString("player", "builtin");
    }

    public static JSONArray sources(Context c) {
        return root(c).optJSONArray("sources");
    }

    public static String hostOf(String url) {
        try {
            return new URI(url).getHost();
        } catch (Exception e) {
            return null;
        }
    }

    /** Переход разрешён, если домен совпадает с доменом стартовой страницы, источников или allowed_domains. */
    public static boolean isAllowed(Context c, String host) {
        if (host == null) return false;
        List<String> domains = new ArrayList<>();
        domains.add(hostOf(startUrl(c)));
        JSONArray allowed = root(c).optJSONArray("allowed_domains");
        if (allowed != null) {
            for (int i = 0; i < allowed.length(); i++) domains.add(allowed.optString(i));
        }
        JSONArray src = sources(c);
        if (src != null) {
            for (int i = 0; i < src.length(); i++) {
                JSONObject s = src.optJSONObject(i);
                if (s != null) domains.add(hostOf(s.optString("start_url")));
            }
        }
        String h = host.toLowerCase();
        for (String d : domains) {
            if (d == null || d.isEmpty()) continue;
            String dl = d.toLowerCase();
            if (h.equals(dl) || h.endsWith("." + dl)) return true;
        }
        return false;
    }
}
