package com.zapks.zalper;

import android.app.Application;
import com.zapks.zalper.net.Http;

public class ZalperApp extends Application {
    @Override public void onCreate() {
        super.onCreate();
        Http.init(this);
    }
}
