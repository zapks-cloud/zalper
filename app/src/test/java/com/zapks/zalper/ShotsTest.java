package com.zapks.zalper;

import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.Espresso.onView;
import static org.robolectric.Shadows.shadowOf;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Looper;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.util.TreeIterables;
import com.zapks.zalper.model.Wallpaper;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(AndroidJUnit4.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, qualifiers = "w411dp-h891dp-xxhdpi")
public class ShotsTest {
    static void waitIdle(int ms) throws Exception {
        long end = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < end) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(100); }
    }
    static void shot(ActivityScenario<?> sc, String name) throws Exception {
        waitIdle(name.startsWith("3")||name.startsWith("4")||name.startsWith("7") ? 14000 : 1500);
        final Bitmap[] out = new Bitmap[1];
        sc.onActivity(a -> {
            android.view.View v = a.getWindow().getDecorView();
            v.measure(android.view.View.MeasureSpec.makeMeasureSpec(1080, android.view.View.MeasureSpec.EXACTLY),
                    android.view.View.MeasureSpec.makeMeasureSpec(2340, android.view.View.MeasureSpec.EXACTLY));
            Bitmap bm = Bitmap.createBitmap(v.getWidth() > 0 ? v.getWidth() : 1080, v.getHeight() > 0 ? v.getHeight() : 2340, Bitmap.Config.ARGB_8888);
            v.draw(new android.graphics.Canvas(bm));
            out[0] = bm;
        });
        File f = new File("/tmp/shots/" + name + ".png");
        f.getParentFile().mkdirs();
        try (FileOutputStream o = new FileOutputStream(f)) { out[0].compress(Bitmap.CompressFormat.PNG, 100, o); }
    }

    @Test public void all() throws Exception {
        android.content.Context c = androidx.test.core.app.ApplicationProvider.getApplicationContext();
        try (ActivityScenario<SplashActivity> s = ActivityScenario.launch(SplashActivity.class)) { shot(s, "1_splash"); }
        try (ActivityScenario<OnboardingActivity> s = ActivityScenario.launch(OnboardingActivity.class)) { shot(s, "2_onboarding"); s.onActivity(a -> { android.view.ViewGroup d = a.findViewById(R.id.dots); android.view.View p = (android.view.View) d.getParent();
            System.out.println("DOTS pt=" + p.getTop() + " ph=" + p.getHeight() + " dy=" + d.getTop() + " dh=" + d.getHeight() + " alpha=" + d.getAlpha() + " vis=" + d.getVisibility());
            for (int k = 0; k < d.getChildCount(); k++) { android.view.View ch = d.getChildAt(k); System.out.println("DOTC " + ch.getLeft() + "," + ch.getTop() + " " + ch.getWidth() + "x" + ch.getHeight() + " vis=" + ch.getVisibility()); } }); }
        try (ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class)) {
            shot(s, "3_home");
            s.onActivity(a -> ((com.google.android.material.bottomnavigation.BottomNavigationView) a.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_categories));
            shot(s, "4_categories");
            s.onActivity(a -> ((com.google.android.material.bottomnavigation.BottomNavigationView) a.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_favorites));
            shot(s, "5_favorites");
            s.onActivity(a -> ((com.google.android.material.bottomnavigation.BottomNavigationView) a.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_me));
            shot(s, "6_me");
        }
        Intent g = new Intent(c, GridActivity.class); g.putExtra("title", "Nature"); g.putExtra("query", "nature");
        try (ActivityScenario<GridActivity> s = ActivityScenario.launch(g)) { shot(s, "7_grid"); }
        Wallpaper w = new Wallpaper(); w.id = "wh_1"; w.source = "Wallhaven";
        w.previewUrl = "https://w.wallhaven.cc/full/wq/wallhaven-wqjxpr.jpg";
        w.largeUrl = w.previewUrl; w.fullUrl = w.previewUrl;
        Intent d = new Intent(c, DetailActivity.class); d.putExtra("wall", w);
        try (ActivityScenario<DetailActivity> s = ActivityScenario.launch(d)) { shot(s, "8_detail"); }
        try (ActivityScenario<UpdateActivity> s = ActivityScenario.launch(UpdateActivity.class)) { shot(s, "9_update"); }
        try (ActivityScenario<HowToActivity> s = ActivityScenario.launch(HowToActivity.class)) { shot(s, "10_howto"); }
    }
}
