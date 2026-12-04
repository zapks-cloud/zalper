package com.zapks.zalper;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class HowToActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_howto);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
