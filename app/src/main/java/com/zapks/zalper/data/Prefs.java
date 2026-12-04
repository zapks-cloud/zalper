package com.zapks.zalper.data;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String NAME = "zalper_prefs";
    private static SharedPreferences get(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }
    public static boolean onboardingDone(Context c) { return get(c).getBoolean("onboarding_done", false); }
    public static void setOnboardingDone(Context c) { get(c).edit().putBoolean("onboarding_done", true).apply(); }
    public static boolean nightMode(Context c) { return get(c).getBoolean("night_mode", true); }
    public static void setNightMode(Context c, boolean on) { get(c).edit().putBoolean("night_mode", on).apply(); }
}
