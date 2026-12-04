package com.zapks.zalper;

import android.app.WallpaperManager;
import android.os.Bundle;
import android.widget.ImageView;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.zapks.zalper.data.Favorites;
import com.zapks.zalper.model.Wallpaper;

public class DetailActivity extends AppCompatActivity {
    private Wallpaper w;
    private ImageView fav;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_detail);
        w = (Wallpaper) getIntent().getSerializableExtra("wall");
        ImageView img = findViewById(R.id.image);
        if (w.localPath != null && new java.io.File(w.localPath).exists())
            Glide.with(this).load(new java.io.File(w.localPath)).centerCrop().into(img);
        else Glide.with(this).load(w.largeUrl).thumbnail(Glide.with(this).load(w.previewUrl)).centerCrop().into(img);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnShare).setOnClickListener(v -> Util.share(this, w));
        findViewById(R.id.btnDownload).setOnClickListener(v -> {
            Util.toast(this, "Downloading…");
            Util.download(this, w);
        });
        fav = findViewById(R.id.btnFav);
        updateFav();
        fav.setOnClickListener(v -> { Favorites.toggle(this, w); updateFav(); });
        findViewById(R.id.btnApply).setOnClickListener(v -> showApply());
    }

    private void updateFav() {
        fav.setImageResource(Favorites.isFav(this, w.id) ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
    }

    private void showApply() {
        BottomSheetDialog d = new BottomSheetDialog(this);
        View v = getLayoutInflater().inflate(R.layout.dialog_set_wallpaper, null);
        d.setContentView(v);
        v.findViewById(R.id.optHome).setOnClickListener(x -> { Util.setWallpaper(this, w, WallpaperManager.FLAG_SYSTEM); d.dismiss(); });
        v.findViewById(R.id.optLock).setOnClickListener(x -> { Util.setWallpaper(this, w, WallpaperManager.FLAG_LOCK); d.dismiss(); });
        v.findViewById(R.id.optBoth).setOnClickListener(x -> {
            Util.setWallpaper(this, w, WallpaperManager.FLAG_SYSTEM | WallpaperManager.FLAG_LOCK); d.dismiss(); });
        d.show();
    }
}
