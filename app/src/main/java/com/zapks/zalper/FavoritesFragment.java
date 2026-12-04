package com.zapks.zalper;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.zapks.zalper.data.Favorites;
import com.zapks.zalper.model.Wallpaper;
import java.util.List;

public class FavoritesFragment extends Fragment {
    private final WallAdapter adapter = new WallAdapter();
    private View empty;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_favorites, c, false);
        RecyclerView g = v.findViewById(R.id.favGrid);
        g.setLayoutManager(new GridLayoutManager(getContext(), 2));
        g.setAdapter(adapter);
        empty = v.findViewById(R.id.empty);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        List<Wallpaper> l = Favorites.all(requireContext());
        adapter.setItems(l);
        empty.setVisibility(l.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
