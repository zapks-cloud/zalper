package com.zapks.zalper;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.zapks.zalper.model.Wallpaper;
import java.util.ArrayList;
import java.util.List;

public class WallAdapter extends RecyclerView.Adapter<WallAdapter.VH> {
    private final List<Wallpaper> items = new ArrayList<>();

    public void setItems(List<Wallpaper> l) { items.clear(); items.addAll(l); notifyDataSetChanged(); }
    public void addItems(List<Wallpaper> l) {
        int s = items.size(); items.addAll(l); notifyItemRangeInserted(s, l.size());
    }
    public int size() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image;
        VH(View v) { super(v); image = v.findViewById(R.id.image); }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_wallpaper, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Wallpaper w = items.get(pos);
        Context c = h.itemView.getContext();
        h.image.getLayoutParams().height = Util.dp(c, 250);
        if (w.localPath != null && new java.io.File(w.localPath).exists())
            Glide.with(c).load(new java.io.File(w.localPath)).centerCrop().into(h.image);
        else Glide.with(c).load(w.previewUrl).centerCrop().into(h.image);
        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(c, DetailActivity.class);
            i.putExtra("wall", w);
            c.startActivity(i);
        });
    }

    @Override public int getItemCount() { return items.size(); }
}
