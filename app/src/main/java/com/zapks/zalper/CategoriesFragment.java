package com.zapks.zalper;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class CategoriesFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_categories, c, false);
        RecyclerView colors = v.findViewById(R.id.colorRow);
        colors.setLayoutManager(new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false));
        colors.setAdapter(new ChipAdapter());
        RecyclerView g = v.findViewById(R.id.categoryGrid);
        g.setLayoutManager(new GridLayoutManager(getContext(), 2));
        g.setAdapter(new CategoryAdapter(true));
        return v;
    }
}
