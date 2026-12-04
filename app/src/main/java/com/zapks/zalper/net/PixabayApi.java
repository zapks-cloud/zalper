package com.zapks.zalper.net;

import com.zapks.zalper.model.Wallpaper;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class PixabayApi implements WallSource {
    private static final String KEY = "58994116-dd34cd338b9e4d5a5a7aa437c";
    private static final String BASE = "https://pixabay.com/api/";

    @Override public String name() { return "Pixabay"; }

    @Override
    public List<Wallpaper> search(Query query) throws Exception {
        StringBuilder u = new StringBuilder(BASE)
                .append("?key=").append(KEY)
                .append("&image_type=photo&orientation=vertical&safesearch=true&min_height=1200")
                .append("&per_page=").append(query.perPage)
                .append("&page=").append(query.page);
        if (query.q != null && !query.q.isEmpty())
            u.append("&q=").append(URLEncoder.encode(query.q, "UTF-8"));
        if (query.category != null) u.append("&category=").append(Categories.pixabay(query.category));
        if (query.color != null) u.append("&colors=").append(query.color);
        if (query.popular) u.append("&editors_choice=true");
        JSONObject root = new JSONObject(Http.get(u.toString()));
        JSONArray hits = root.optJSONArray("hits");
        List<Wallpaper> out = new ArrayList<>();
        if (hits != null) {
            for (int i = 0; i < hits.length(); i++) {
                JSONObject h = hits.getJSONObject(i);
                Wallpaper w = new Wallpaper();
                w.id = "px_" + h.optInt("id");
                w.previewUrl = h.optString("webformatURL");
                w.largeUrl = h.optString("largeImageURL");
                w.fullUrl = h.optString("largeImageURL");
                w.width = h.optInt("imageWidth");
                w.height = h.optInt("imageHeight");
                w.tags = h.optString("tags");
                w.author = h.optString("user");
                w.pageUrl = h.optString("pageURL");
                w.source = "Pixabay";
                if (!w.previewUrl.isEmpty()) out.add(w);
            }
        }
        return out;
    }
}
