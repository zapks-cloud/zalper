package com.zapks.zalper;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.zapks.zalper.model.Wallpaper;
import com.zapks.zalper.net.Sources;
import com.zapks.zalper.net.WallSource;
import java.util.List;

public class GridActivity extends AppCompatActivity {
    private final WallAdapter adapter = new WallAdapter();
    private WallSource.Query q = new WallSource.Query();
    private boolean busy, done;
    private ProgressBar loading;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_grid);
        ((TextView) findViewById(R.id.title)).setText(getIntent().getStringExtra("title"));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        loading = findViewById(R.id.loading);
        q.q = getIntent().getStringExtra("query");
        q.color = getIntent().getStringExtra("color");
        q.popular = getIntent().getBooleanExtra("popular", false);
        RecyclerView grid = findViewById(R.id.grid);
        GridLayoutManager lm = new GridLayoutManager(this, 2);
        grid.setLayoutManager(lm);
        grid.setAdapter(adapter);
        grid.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override public void onScrolled(RecyclerView r, int dx, int dy) {
                if (dy > 0 && lm.findLastVisibleItemPosition() >= adapter.size() - 4) load(false);
            }
        });
        EditText box = findViewById(R.id.searchBox);
        if (getIntent().getBooleanExtra("search", false)) {
            box.setVisibility(View.VISIBLE);
            box.requestFocus();
            box.setOnEditorActionListener((v, a, e) -> {
                if (a == EditorInfo.IME_ACTION_SEARCH) {
                    q.q = box.getText().toString().trim();
                    load(true);
                    return true;
                }
                return false;
            });
        }
        if (!getIntent().getBooleanExtra("search", false)) load(true);
        else loading.setVisibility(View.GONE);
    }

    private void load(boolean reset) {
        if (busy || (done && !reset)) return;
        if (reset) { q.page = 1; done = false; adapter.setItems(new java.util.ArrayList<>()); }
        busy = true;
        loading.setVisibility(View.VISIBLE);
        Sources.search(q, new WallSource.Callback() {
            @Override public void onResult(List<Wallpaper> items) {
                busy = false; loading.setVisibility(View.GONE);
                if (items.isEmpty()) { done = true; return; }
                adapter.addItems(items);
                q.page++;
            }
            @Override public void onError(String m) {
                busy = false; loading.setVisibility(View.GONE);
                Util.toast(GridActivity.this, m);
            }
        });
    }
}
