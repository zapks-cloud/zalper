package com.zapks.zalper;

import android.app.WallpaperManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import com.bumptech.glide.Glide;
import com.zapks.zalper.model.Wallpaper;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class Util {
    public static int dp(Context c, float v) { return (int) (v * c.getResources().getDisplayMetrics().density); }

    public static void toast(Context c, String m) { Toast.makeText(c, m, Toast.LENGTH_SHORT).show(); }

    interface Done { void run(boolean ok, String msg); }

    private static File fetch(Context c, Wallpaper w) throws Exception {
        return Glide.with(c.getApplicationContext()).asFile().load(w.fullUrl).submit().get();
    }

    /** flag: WallpaperManager.FLAG_SYSTEM, FLAG_LOCK or both. */
    public static void setWallpaper(Context c, Wallpaper w, int flags) {
        final Context app = c.getApplicationContext();
        new Thread(() -> {
            try {
                File f = fetch(app, w);
                try (InputStream in = new FileInputStream(f)) {
                    WallpaperManager.getInstance(app).setStream(in, null, true, flags);
                }
                Http_post(() -> toast(app, "Wallpaper set"));
            } catch (Exception e) {
                Http_post(() -> toast(app, "Could not set wallpaper"));
            }
        }).start();
    }

    public static void download(Context c, Wallpaper w) {
        final Context app = c.getApplicationContext();
        new Thread(() -> {
            try {
                File f = fetch(app, w);
                String name = "Zalper_" + w.id + ".jpg";
                OutputStream out;
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                    v.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                    v.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Zalper");
                    Uri u = app.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                    out = app.getContentResolver().openOutputStream(u);
                } else {
                    File dir = new File(app.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Zalper");
                    dir.mkdirs();
                    out = new FileOutputStream(new File(dir, name));
                }
                try (InputStream in = new FileInputStream(f); OutputStream o = out) {
                    byte[] b = new byte[16384];
                    int n;
                    while ((n = in.read(b)) > 0) o.write(b, 0, n);
                }
                Http_post(() -> toast(app, "Saved to Pictures/Zalper"));
            } catch (Exception e) {
                Http_post(() -> toast(app, "Download failed"));
            }
        }).start();
    }

    public static void share(Context c, Wallpaper w) {
        final Context app = c.getApplicationContext();
        new Thread(() -> {
            try {
                File f = fetch(app, w);
                File dir = new File(app.getCacheDir(), "shared");
                dir.mkdirs();
                File out = new File(dir, "wallpaper.jpg");
                try (InputStream in = new FileInputStream(f); OutputStream o = new FileOutputStream(out)) {
                    byte[] b = new byte[16384];
                    int n;
                    while ((n = in.read(b)) > 0) o.write(b, 0, n);
                }
                Uri uri = FileProvider.getUriForFile(app, "com.zapks.zalper.fileprovider", out);
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("image/jpeg");
                i.putExtra(Intent.EXTRA_STREAM, uri);
                i.putExtra(Intent.EXTRA_TEXT, "Found on Zalper");
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                Intent ch = Intent.createChooser(i, "Share wallpaper");
                ch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                app.startActivity(ch);
            } catch (Exception e) {
                Http_post(() -> toast(app, "Could not share"));
            }
        }).start();
    }

    static void Http_post(Runnable r) { com.zapks.zalper.net.Http.post(r); }
}
