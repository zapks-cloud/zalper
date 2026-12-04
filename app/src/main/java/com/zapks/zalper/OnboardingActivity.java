package com.zapks.zalper;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.zapks.zalper.data.Prefs;

public class OnboardingActivity extends AppCompatActivity {
    private final int[] icons = {R.drawable.ic_z_white, R.drawable.ic_heart_filled, R.drawable.ic_apply};
    private final String[] titles = {"4K wallpapers", "Save your favorites", "Set in one tap"};
    private final String[] subs = {"Fresh, high quality wallpapers for your phone, free.",
            "Tap the heart to keep the ones you love.",
            "Home screen, lock screen or both."};
    private ViewPager2 pager;
    private LinearLayout dots;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_onboarding);
        pager = findViewById(R.id.pager);
        dots = findViewById(R.id.dots);
        TextView next = findViewById(R.id.btnNext);
        pager.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull @Override public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) {
                return new RecyclerView.ViewHolder(LayoutInflater.from(p.getContext())
                        .inflate(R.layout.item_onboarding, p, false)) {};
            }
            @Override public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int i) {
                ((ImageView) h.itemView.findViewById(R.id.image)).setImageResource(icons[i]);
                ((TextView) h.itemView.findViewById(R.id.title)).setText(titles[i]);
                ((TextView) h.itemView.findViewById(R.id.subtitle)).setText(subs[i]);
            }
            @Override public int getItemCount() { return 3; }
        });
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int p) {
                drawDots(p);
                next.setText(p == 2 ? "Get started" : "Next");
            }
        });
        drawDots(0);
        next.setOnClickListener(v -> {
            if (pager.getCurrentItem() < 2) pager.setCurrentItem(pager.getCurrentItem() + 1);
            else finishOnboarding();
        });
        findViewById(R.id.btnSkip).setOnClickListener(v -> finishOnboarding());
    }

    private void drawDots(int sel) {
        int[] ids = {R.id.dot0, R.id.dot1, R.id.dot2};
        for (int i = 0; i < 3; i++) {
            View d = findViewById(ids[i]);
            d.setBackgroundResource(i == sel ? R.drawable.dot_on : R.drawable.dot_off);
            ViewGroup.LayoutParams lp = d.getLayoutParams();
            lp.width = Util.dp(this, i == sel ? 22 : 8);
            d.setLayoutParams(lp);
        }
    }

    private void finishOnboarding() {
        Prefs.setOnboardingDone(this);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
