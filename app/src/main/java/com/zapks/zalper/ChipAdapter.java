package com.zapks.zalper;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.zapks.zalper.net.Categories;

public class ChipAdapter extends RecyclerView.Adapter<ChipAdapter.VH> {
    static class VH extends RecyclerView.ViewHolder {
        View swatch; TextView name;
        VH(View v) { super(v); swatch = v.findViewById(R.id.swatch); name = v.findViewById(R.id.name); }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_color_chip, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Context c = h.itemView.getContext();
        h.name.setText(Categories.COLOR_NAMES[i]);
        h.swatch.getBackground().mutate().setTint(ContextCompat.getColor(c, Categories.COLOR_RES[i]));
        h.itemView.setOnClickListener(v -> {
            Intent g = new Intent(c, GridActivity.class);
            g.putExtra("title", Categories.COLOR_NAMES[i] + " wallpapers");
            g.putExtra("color", Categories.COLOR_KEYS[i]);
            c.startActivity(g);
        });
    }

    @Override public int getItemCount() { return Categories.COLOR_NAMES.length; }
}
