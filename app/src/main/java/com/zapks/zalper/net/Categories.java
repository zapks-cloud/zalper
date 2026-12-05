package com.zapks.zalper.net;

public class Categories {
    public static final String[] NAMES = {"Nature", "Abstract", "Space", "Ocean", "Forest", "Waterfalls"};
    public static final String[] COLOR_NAMES = {"Yellow", "Green", "Blue", "Pink", "Orange", "Red"};
    public static final String[] COLOR_KEYS = {"yellow", "green", "blue", "pink", "orange", "red"};
    public static final int[] COLOR_RES = {
            com.zapks.zalper.R.color.chip_yellow, com.zapks.zalper.R.color.chip_green,
            com.zapks.zalper.R.color.chip_blue, com.zapks.zalper.R.color.chip_pink,
            com.zapks.zalper.R.color.chip_orange, com.zapks.zalper.R.color.heart};

    public static String wallhavenCats(String c) { return "100"; }
    public static String wallhavenTerm(String c) {
        if (c == null) return null;
        switch (c) {
            case "Space": return "galaxy";
            case "Forest": return "forest trees";
            case "Waterfalls": return "waterfall";
            default: return c.toLowerCase();
        }
    }
    public static String colorHex(String key) {
        switch (key) {
            case "yellow": return "ffcc33";
            case "green": return "669900";
            case "blue": return "0066cc";
            case "pink": return "ea4c88";
            case "orange": return "ff6600";
            case "red": return "cc0000";
        }
        return null;
    }
}
