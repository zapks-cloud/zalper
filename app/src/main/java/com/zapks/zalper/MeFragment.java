package com.zapks.zalper;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.zapks.zalper.data.Prefs;
import java.io.File;

public class MeFragment extends Fragment {
    private TextView cacheSize;

    private void row(View root, int id, int icon, String label, View.OnClickListener l) {
        View r = root.findViewById(id);
        ((ImageView) r.findViewById(R.id.icon)).setImageResource(icon);
        ((TextView) r.findViewById(R.id.label)).setText(label);
        r.setOnClickListener(l);
    }

    private long size(File f) {
        if (f == null || !f.exists()) return 0;
        if (f.isFile()) return f.length();
        long s = 0;
        File[] k = f.listFiles();
        if (k != null) for (File x : k) s += size(x);
        return s;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_me, c, false);
        v.findViewById(R.id.btnFav).setOnClickListener(x -> {
            if (getActivity() != null) {
                ((com.google.android.material.bottomnavigation.BottomNavigationView)
                        getActivity().findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_favorites);
            }
        });
        v.findViewById(R.id.btnSaved).setOnClickListener(x ->
                Util.toast(requireContext(), "Saved in Pictures/Zalper"));
        row(v, R.id.rowHowTo, R.drawable.ic_help, "How to set a wallpaper",
                x -> startActivity(new Intent(getContext(), HowToActivity.class)));
        row(v, R.id.rowFriend, R.drawable.ic_share, "Share with a friend", x -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, "Try Zalper, free 4K wallpapers: https://github.com/zapks-cloud/zalper/releases/latest");
            startActivity(Intent.createChooser(i, "Share Zalper"));
        });
        row(v, R.id.rowFeedback, R.drawable.ic_mail, "Feedback", x ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/zapks-cloud/zalper/issues"))));
        row(v, R.id.rowHelp, R.drawable.ic_help, "Help", x ->
                startActivity(new Intent(getContext(), HowToActivity.class)));
        row(v, R.id.rowAbout, R.drawable.ic_info, "About", x ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Zalper " + BuildConfigVersion.NAME)
                        .setMessage("Images from Wallhaven (wallhaven.cc). Images belong to their authors.\n\nUI design: \"4K Wallpapers App UI\" by Dipen Dobariya, licensed CC BY 4.0 (creativecommons.org/licenses/by/4.0).")
                        .setPositiveButton("OK", null).show());
        Switch sw = v.findViewById(R.id.switchNight);
        sw.setChecked(Prefs.nightMode(requireContext()));
        sw.setOnCheckedChangeListener((cb, on) -> {
            Prefs.setNightMode(requireContext(), on);
            AppCompatDelegate.setDefaultNightMode(on ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });
        cacheSize = v.findViewById(R.id.cacheSize);
        cacheSize.setText(String.format("%.1f MB", size(requireContext().getCacheDir()) / 1048576f));
        v.findViewById(R.id.rowCache).setOnClickListener(x -> {
            new Thread(() -> Glide.get(requireContext().getApplicationContext()).clearDiskCache()).start();
            Glide.get(requireContext()).clearMemory();
            cacheSize.setText("0.0 MB");
            Util.toast(requireContext(), "Cache cleared");
        });
        ((TextView) v.findViewById(R.id.version)).setText("v" + BuildConfigVersion.NAME);
        v.findViewById(R.id.rowUpdate).setOnClickListener(x ->
                startActivity(new Intent(getContext(), UpdateActivity.class)));
        return v;
    }
}
