package com.zapks.zalper;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.zapks.zalper.net.Http;
import com.zapks.zalper.net.Updater;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class UpdateActivity extends AppCompatActivity {
    private TextView status, details, btn;
    private ProgressBar progress;
    private Updater.Info info;
    private File apk;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_update);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        status = findViewById(R.id.status);
        details = findViewById(R.id.details);
        btn = findViewById(R.id.btnUpdate);
        progress = findViewById(R.id.progress);
        btn.setVisibility(View.GONE);
        progress.setVisibility(View.GONE);
        details.setText("Current version: " + BuildConfigVersion.NAME);
        btn.setOnClickListener(v -> {
            if (apk != null && apk.exists()) install(); else download();
        });
        Updater.check(new Updater.Callback() {
            @Override public void onResult(Updater.Info i) {
                info = i;
                if (i.versionCode > BuildConfigVersion.CODE) {
                    status.setText("Version " + i.versionName + " is available");
                    details.setText(i.notes);
                    btn.setText("Update now");
                    btn.setVisibility(View.VISIBLE);
                } else {
                    status.setText("You are up to date");
                }
            }
            @Override public void onError() { status.setText("Could not check for updates"); }
        });
    }

    private void download() {
        btn.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
        progress.setIndeterminate(false);
        progress.setMax(100);
        status.setText("Downloading update…");
        new Thread(() -> {
            try {
                File dir = new File(getCacheDir(), "updates");
                dir.mkdirs();
                File out = new File(dir, "zalper-update.apk");
                HttpURLConnection c = (HttpURLConnection) new URL(info.apkUrl).openConnection();
                c.setInstanceFollowRedirects(true);
                c.setConnectTimeout(15000);
                c.setReadTimeout(30000);
                int len = c.getContentLength();
                try (InputStream in = c.getInputStream(); FileOutputStream o = new FileOutputStream(out)) {
                    byte[] buf = new byte[32768];
                    long done = 0; int n;
                    while ((n = in.read(buf)) > 0) {
                        o.write(buf, 0, n);
                        done += n;
                        if (len > 0) { final int p = (int) (done * 100 / len); Http.post(() -> progress.setProgress(p)); }
                    }
                }
                apk = out;
                Http.post(() -> {
                    progress.setVisibility(View.GONE);
                    status.setText("Ready to install");
                    btn.setText("Install");
                    btn.setVisibility(View.VISIBLE);
                    install();
                });
            } catch (Exception e) {
                Http.post(() -> {
                    progress.setVisibility(View.GONE);
                    status.setText("Download failed. Check your connection.");
                    btn.setText("Try again");
                    btn.setVisibility(View.VISIBLE);
                });
            }
        }).start();
    }

    private void install() {
        if (!getPackageManager().canRequestPackageInstalls()) {
            Util.toast(this, "Allow Zalper to install updates, then tap Install");
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        Uri u = FileProvider.getUriForFile(this, "com.zapks.zalper.fileprovider", apk);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(u, "application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(i);
    }
}
