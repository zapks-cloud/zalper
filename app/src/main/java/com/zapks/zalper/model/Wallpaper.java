package com.zapks.zalper.model;

import java.io.Serializable;
import org.json.JSONObject;

public class Wallpaper implements Serializable {
    public String id;
    public String previewUrl;
    public String largeUrl;
    public String fullUrl;
    public int width;
    public int height;
    public String tags;
    public String author;
    public String pageUrl;
    public String source;
    public String localPath;

    public Wallpaper() {}

    public static Wallpaper fromJson(JSONObject o) {
        Wallpaper w = new Wallpaper();
        w.id = o.optString("id");
        w.previewUrl = o.optString("previewUrl");
        w.largeUrl = o.optString("largeUrl");
        w.fullUrl = o.optString("fullUrl");
        w.width = o.optInt("width");
        w.height = o.optInt("height");
        w.tags = o.optString("tags");
        w.author = o.optString("author");
        w.pageUrl = o.optString("pageUrl");
        w.source = o.optString("source");
        w.localPath = o.optString("localPath", null);
        return w;
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("id", id); o.put("previewUrl", previewUrl); o.put("largeUrl", largeUrl);
            o.put("fullUrl", fullUrl); o.put("width", width); o.put("height", height);
            o.put("tags", tags); o.put("author", author); o.put("pageUrl", pageUrl);
            o.put("source", source); o.put("localPath", localPath);
        } catch (Exception ignored) {}
        return o;
    }
}
