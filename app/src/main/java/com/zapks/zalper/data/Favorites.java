package com.zapks.zalper.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.bumptech.glide.Glide;
import com.zapks.zalper.model.Wallpaper;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;

public class Favorites {
    private static final String NAME = "zalper_favs";
    private static final String KEY = "items";

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    private static File dir(Context c) {
        File d = new File(c.getFilesDir(), "favs");
        d.mkdirs();
        return d;
    }

    private static void save(Context c, List<Wallpaper> list) {
        JSONArray a = new JSONArray();
        // stored oldest first, all() reverses
        for (int i = list.size() - 1; i >= 0; i--) a.put(list.get(i).toJson());
        sp(c).edit().putString(KEY, a.toString()).apply();
    }

    public static synchronized List<Wallpaper> all(Context c) {
        List<Wallpaper> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(sp(c).getString(KEY, "[]"));
            for (int i = a.length() - 1; i >= 0; i--) out.add(Wallpaper.fromJson(a.getJSONObject(i)));
        } catch (Exception ignored) {}
        return out;
    }

    public static synchronized boolean isFav(Context c, String id) {
        for (Wallpaper w : all(c)) if (w.id != null && w.id.equals(id)) return true;
        return false;
    }

    /** Returns true when the wallpaper was added. The image file is saved locally in the background. */
    public static boolean toggle(Context c, Wallpaper w) {
        final Context app = c.getApplicationContext();
        boolean added;
        synchronized (Favorites.class) {
            List<Wallpaper> list = all(app);
            boolean removed = false;
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).id != null && list.get(i).id.equals(w.id)) {
                    String lp = list.get(i).localPath;
                    if (lp != null) new File(lp).delete();
                    list.remove(i); removed = true; break;
                }
            }
            if (!removed) list.add(0, w);
            save(app, list);
            added = !removed;
        }
        if (added) new Thread(() -> saveLocal(app, w)).start();
        return added;
    }

    private static void saveLocal(Context app, Wallpaper w) {
        try {
            File src = Glide.with(app).asFile().load(w.largeUrl).submit().get();
            File dst = new File(dir(app), w.id + ".jpg");
            try (FileInputStream in = new FileInputStream(src); FileOutputStream o = new FileOutputStream(dst)) {
                byte[] b = new byte[16384]; int n;
                while ((n = in.read(b)) > 0) o.write(b, 0, n);
            }
            synchronized (Favorites.class) {
                List<Wallpaper> list = all(app);
                boolean found = false;
                for (Wallpaper x : list) if (x.id != null && x.id.equals(w.id)) { x.localPath = dst.getAbsolutePath(); found = true; }
                if (found) save(app, list); else dst.delete();
            }
        } catch (Exception ignored) {}
    }
}
