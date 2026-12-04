package com.zapks.zalper.net;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayDeque;

public class Http {
    private static final long TTL_MS = 24L * 60 * 60 * 1000;
    /** Stay well under Pixabay's 100 requests per 60 seconds and Wallhaven's 45 per minute. */
    private static final int MAX_PER_MINUTE = 30;
    private static File cacheDir;
    private static final ArrayDeque<Long> recent = new ArrayDeque<>();

    public static void init(Context c) {
        cacheDir = new File(c.getCacheDir(), "api");
        cacheDir.mkdirs();
    }

    private static String key(String url) throws Exception {
        byte[] d = MessageDigest.getInstance("SHA-256").digest(url.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : d) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static String read(File f) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new java.io.InputStreamReader(new FileInputStream(f), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    private static synchronized void checkRate() throws Exception {
        long now = System.currentTimeMillis();
        while (!recent.isEmpty() && now - recent.peekFirst() > 60000) recent.pollFirst();
        if (recent.size() >= MAX_PER_MINUTE) throw new Exception("Too many requests, try again in a minute");
        recent.addLast(now);
    }

    /** GET with a 24 hour on-disk cache (required by the Pixabay API terms). */
    public static String get(String url) throws Exception {
        File cf = null;
        if (cacheDir != null) {
            cf = new File(cacheDir, key(url));
            if (cf.exists() && System.currentTimeMillis() - cf.lastModified() < TTL_MS) return read(cf);
        }
        checkRate();
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        try {
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", "Zalper/1.0.1 (Android wallpaper app)");
            if (conn.getResponseCode() == 429) throw new Exception("Too many requests, try again in a minute");
            BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            r.close();
            String body = sb.toString();
            if (cf != null) {
                try (FileOutputStream o = new FileOutputStream(cf)) { o.write(body.getBytes("UTF-8")); }
            }
            return body;
        } catch (Exception e) {
            if (cf != null && cf.exists()) return read(cf); // stale cache beats an error
            throw e;
        } finally {
            conn.disconnect();
        }
    }

    public static void post(Runnable r) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(r);
    }
}
