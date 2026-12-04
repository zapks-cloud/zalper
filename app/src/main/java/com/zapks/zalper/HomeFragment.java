package com.zapks.zalper;

import android.content.Intent;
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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.zapks.zalper.model.Wallpaper;
import com.zapks.zalper.net.Sources;
import com.zapks.zalper.net.WallSource;
import java.util.List;

public class HomeFragment extends Fragment {
    private final WallAdapter adapter = new WallAdapter();
    private SwipeRefreshLayout refresh;
    private int page = 1;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_home, c, false);
        refresh = v.findViewById(R.id.refresh);
        RecyclerView colors = v.findViewById(R.id.colorRow);
        colors.setLayoutManager(new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false));
        colors.setAdapter(new ChipAdapter());
        RecyclerView cats = v.findViewById(R.id.categoryRow);
        cats.setLayoutManager(new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false));
        cats.setAdapter(new CategoryAdapter(false));
        RecyclerView grid = v.findViewById(R.id.wallGrid);
        grid.setLayoutManager(new GridLayoutManager(getContext(), 2));
        grid.setNestedScrollingEnabled(false);
        grid.setAdapter(adapter);
        v.findViewById(R.id.btnSearch).setOnClickListener(x -> {
            Intent i = new Intent(getContext(), GridActivity.class);
            i.putExtra("title", "Search");
            i.putExtra("search", true);
            startActivity(i);
        });
        refresh.setOnRefreshListener(this::load);
        load();
        return v;
    }

    private void load() {
        refresh.setRefreshing(true);
        WallSource.Query q = new WallSource.Query();
        q.popular = true;
        q.page = page;
        Sources.search(q, new WallSource.Callback() {
            @Override public void onResult(List<Wallpaper> items) {
                if (!isAdded()) return;
                refresh.setRefreshing(false);
                adapter.setItems(items);
                page = page >= 5 ? 1 : page + 1;
            }
            @Override public void onError(String m) {
                if (!isAdded()) return;
                refresh.setRefreshing(false);
                Util.toast(requireContext(), m);
            }
        });
    }
}
