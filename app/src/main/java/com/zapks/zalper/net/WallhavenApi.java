package com.zapks.zalper.net;

import com.zapks.zalper.model.Wallpaper;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** Wallhaven official public API v1. SFW only (purity=100), no API key, 45 requests/min limit. */
public class WallhavenApi implements WallSource {
    private static final String BASE = "https://wallhaven.cc/api/v1/search";

    private static boolean hasTerm(Query q) { return (q.q != null && !q.q.isEmpty()) || q.category != null; }

    @Override public String name() { return "Wallhaven"; }

    @Override
    public List<Wallpaper> search(Query query) throws Exception {
        StringBuilder u = new StringBuilder(BASE)
                .append("?purity=100&categories=").append(Categories.wallhavenCats(query.category))
                .append("&atleast=1080x1920&ratios=portrait")
                .append("&sorting=").append(hasTerm(query) ? (query.popular ? "favorites" : "relevance") : "toplist")
                .append("&page=").append(query.page);
        StringBuilder term = new StringBuilder();
        if (query.q != null && !query.q.isEmpty()) term.append(query.q);
        String cat = Categories.wallhavenTerm(query.category);
        if (cat != null) term.append(term.length() > 0 ? " " : "").append(cat);
        term.append(" -woman -women -girl -girls -model -people -person -female -anime -sexy -bikini -lingerie -cosplay -face -lady -man -men -boy -hair -eyes -lips -skin -body -legs -portrait -fashion -headphones -profile -silhouette -hands -nsfw -supreme -text -logo -typography -brand -quote -quotes -nike -adidas -gucci -glitch");
        if (term.length() > 0) u.append("&q=").append(URLEncoder.encode(term.toString(), "UTF-8"));
        if (query.color != null) {
            String hex = Categories.colorHex(query.color);
            if (hex != null) u.append("&colors=").append(hex);
        }
        JSONObject root = new JSONObject(Http.get(u.toString()));
        JSONArray data = root.optJSONArray("data");
        List<Wallpaper> out = new ArrayList<>();
        if (data != null) {
            for (int i = 0; i < data.length(); i++) {
                JSONObject h = data.getJSONObject(i);
                if (!"sfw".equals(h.optString("purity"))) continue;
                JSONObject th = h.optJSONObject("thumbs");
                Wallpaper w = new Wallpaper();
                w.id = "wh_" + h.optString("id");
                w.previewUrl = th != null ? th.optString("large") : "";
                w.largeUrl = th != null ? th.optString("original", w.previewUrl) : w.previewUrl;
                w.fullUrl = h.optString("path");
                w.width = h.optInt("dimension_x");
                w.height = h.optInt("dimension_y");
                w.tags = h.optString("category");
                w.author = "";
                w.pageUrl = h.optString("url");
                w.source = "Wallhaven";
                if (!w.previewUrl.isEmpty()) out.add(w);
            }
        }
        return out;
    }
}
