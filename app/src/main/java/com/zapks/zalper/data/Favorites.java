package com.zapks.zalper.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.zapks.zalper.model.Wallpaper;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;

public class Favorites {
    private static final String NAME = "zalper_favs";
    private static final String KEY = "items";

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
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

    public static synchronized void toggle(Context c, Wallpaper w) {
        List<Wallpaper> list = all(c);
        boolean removed = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id != null && list.get(i).id.equals(w.id)) { list.remove(i); removed = true; break; }
        }
        if (!removed) list.add(0, w);
        JSONArray a = new JSONArray();
        for (Wallpaper x : list) a.put(x.toJson());
        sp(c).edit().putString(KEY, a.toString()).apply();
    }
}
