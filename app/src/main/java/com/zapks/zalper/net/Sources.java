package com.zapks.zalper.net;

import com.zapks.zalper.model.Wallpaper;
import java.util.ArrayList;
import java.util.List;

/** Queries every registered source in parallel and interleaves results. */
public class Sources {
    public static final WallSource[] ALL = { new PixabayApi(), new WallhavenApi() };

    /** Words that must never appear in a result's tags. Conservative on purpose. */
    static final String[] BLOCKED = {"woman", "women", "girl", "lady", "model", "bikini", "lingerie", "swimsuit",
            "beach girl", "sexy", "nude", "naked", "bra", "underwear", "body", "legs", "lips", "fashion",
            "portrait", "glamour", "erotic", "cleavage", "female", "boy", "man", "people", "person", "face",
            "hot", "beauty", "dress", "tattoo", "skin", "bride", "couple", "dance", "yoga", "fitness"};
    static final String[] SAFE_TOPICS = {"nature", "landscape", "mountains", "ocean", "forest", "sunset",
            "abstract", "space", "galaxy", "city skyline", "flowers", "animals", "minimal", "sky", "autumn"};

    static boolean ok(Wallpaper w) {
        String t = (" " + (w.tags == null ? "" : w.tags.toLowerCase().replace(",", " ")) + " ");
        for (String b : BLOCKED) if (t.contains(" " + b + " ") || t.contains(" " + b + "s ")) return false;
        return true;
    }

    public static void search(WallSource.Query q0, WallSource.Callback cb) {
        final WallSource.Query q = q0;
        if ((q.q == null || q.q.isEmpty()) && q.category == null && q.color == null)
            q.q = SAFE_TOPICS[(q.page - 1 + (int) (System.currentTimeMillis() / 60000 % SAFE_TOPICS.length)) % SAFE_TOPICS.length];
        new Thread(() -> {
            List<List<Wallpaper>> parts = new ArrayList<>();
            String[] err = {null};
            Thread[] ts = new Thread[ALL.length];
            for (int i = 0; i < ALL.length; i++) {
                final WallSource s = ALL[i];
                final List<Wallpaper> slot = new ArrayList<>();
                parts.add(slot);
                ts[i] = new Thread(() -> {
                    try { for (Wallpaper w : s.search(q)) if (ok(w)) slot.add(w); }
                    catch (Exception e) { err[0] = e.getMessage(); }
                });
                ts[i].start();
            }
            for (Thread t : ts) { try { t.join(); } catch (InterruptedException ignored) {} }
            List<Wallpaper> out = new ArrayList<>();
            for (int i = 0; ; i++) {
                boolean any = false;
                for (List<Wallpaper> p : parts) if (i < p.size()) { out.add(p.get(i)); any = true; }
                if (!any) break;
            }
            final String e = err[0];
            Http.post(() -> {
                if (out.isEmpty() && e != null) cb.onError(e);
                else cb.onResult(out);
            });
        }).start();
    }
}
