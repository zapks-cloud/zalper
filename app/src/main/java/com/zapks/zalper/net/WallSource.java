package com.zapks.zalper.net;

import com.zapks.zalper.model.Wallpaper;
import java.util.List;

/** A pluggable wallpaper source. Add a new class and register it in Sources. */
public interface WallSource {
    String name();
    /** Blocking call, run off the main thread. Throws on failure. */
    List<Wallpaper> search(Query q) throws Exception;

    class Query {
        public String q;
        public String category;
        public String color;
        public boolean popular;
        public int page = 1;
        public int perPage = 24;
    }

    interface Callback {
        void onResult(List<Wallpaper> items);
        void onError(String message);
    }
}
