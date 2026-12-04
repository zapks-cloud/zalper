package com.zapks.zalper.net;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Updater {
    public static final String VERSION_URL =
            "https://raw.githubusercontent.com/zapks-cloud/zalper/main/update/version.json";

    public static class Info {
        public int versionCode;
        public String versionName;
        public String apkUrl;
        public String notes;
    }

    public interface Callback {
        void onResult(Info info);
        void onError();
    }

    public static void check(Callback cb) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(VERSION_URL + "?t=" + System.currentTimeMillis())
                        .openConnection();
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(12000);
                BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
                r.close();
                JSONObject o = new JSONObject(sb.toString());
                Info i = new Info();
                i.versionCode = o.optInt("versionCode");
                i.versionName = o.optString("versionName");
                i.apkUrl = o.optString("apkUrl");
                i.notes = o.optString("notes");
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> cb.onResult(i));
            } catch (Exception e) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(cb::onError);
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }
}
