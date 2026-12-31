package com.kapil.stealthbox;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class VaultActivity extends AppCompatActivity {

    private TextView tvStatus;
    private ActivityResultLauncher<Intent> apkPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vault);

        tvStatus = findViewById(R.id.tvStatus);
        Button btnSelectApk = findViewById(R.id.btnSelectApk);
        Button btnLaunchTarget = findViewById(R.id.btnLaunchTarget);

        apkPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            handleSelectedApk(uri);
                        }
                    }
                }
        );

        btnSelectApk.setOnClickListener(v -> openApkPicker());

        btnLaunchTarget.setOnClickListener(v -> {
            boolean launched = VirtualEngineHelper.launchApp(this, VirtualEngineHelper.TARGET_INSTAGRAM);
            if (!launched) {
                Toast.makeText(this, "Attach BlackBox/VirtualApp core in VirtualEngineHelper.java to launch", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openApkPicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/vnd.android.package-archive");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        apkPickerLauncher.launch(Intent.createChooser(intent, "Select Instagram APK"));
    }

    private void handleSelectedApk(Uri uri) {
        try {
            File internalDir = new File(getFilesDir(), "virtual_apks");
            if (!internalDir.exists()) {
                internalDir.mkdirs();
            }
            File destFile = new File(internalDir, "staged_target.apk");

            try (InputStream in = getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(destFile)) {
                if (in == null) {
                    tvStatus.setText("Failed to open selected file.");
                    return;
                }
                byte[] buffer = new byte[8192];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }

            boolean ok = VirtualEngineHelper.installApk(this, destFile);
            if (ok) {
                tvStatus.setText("APK staged internally: " + destFile.getName() + " (" + (destFile.length() / 1024) + " KB)");
                Toast.makeText(this, "APK staged in private container storage", Toast.LENGTH_SHORT).show();
            } else {
                tvStatus.setText("Failed to stage APK into container.");
            }
        } catch (Exception e) {
            tvStatus.setText("Error: " + e.getMessage());
        }
    }
}
