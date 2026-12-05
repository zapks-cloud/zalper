package com.zapks.zalper;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.zapks.zalper.model.Wallpaper;
import com.zapks.zalper.net.Categories;
import com.zapks.zalper.net.Http;
import com.zapks.zalper.net.WallhavenApi;
import com.zapks.zalper.net.WallSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {
    private static final Map<String, String> covers = new HashMap<>();
    private final boolean wide;
    public CategoryAdapter(boolean wide) { this.wide = wide; }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image; TextView name, count;
        VH(View v) {
            super(v);
            image = v.findViewById(R.id.image); name = v.findViewById(R.id.name); count = v.findViewById(R.id.count);
        }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_category, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Context c = h.itemView.getContext();
        String cat = Categories.NAMES[i];
        if (!wide) { ViewGroup.LayoutParams lp = h.itemView.getLayoutParams(); lp.width = Util.dp(c, 170); h.itemView.setLayoutParams(lp); }
        h.name.setText(cat);
        h.count.setText("");
        String cached = covers.get(cat);
        if (cached != null) Glide.with(c).load(cached).centerCrop().into(h.image);
        else new Thread(() -> {
            try {
                WallSource.Query q = new WallSource.Query();
                q.q = Categories.wallhavenTerm(cat); q.perPage = 3; q.popular = true;
                List<Wallpaper> r = new WallhavenApi().search(q);
                if (!r.isEmpty()) {
                    covers.put(cat, r.get(0).previewUrl);
                    Http.post(() -> { if (h.getBindingAdapterPosition() == i) notifyItemChanged(i); });
                }
            } catch (Exception ignored) {}
        }).start();
        h.itemView.setOnClickListener(v -> {
            Intent g = new Intent(c, GridActivity.class);
            g.putExtra("title", cat);
            g.putExtra("query", Categories.wallhavenTerm(cat));
            c.startActivity(g);
        });
    }

    @Override public int getItemCount() { return Categories.NAMES.length; }
}
