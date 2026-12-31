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
        Button btnInstallApk = findViewById(R.id.btnInstallApk);
        Button btnLaunchTarget = findViewById(R.id.btnLaunchTarget);
        Button btnUninstallTarget = findViewById(R.id.btnUninstallTarget);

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

        btnInstallApk.setOnClickListener(v -> {
            File stagedFile = VirtualEngineHelper.getStagedApkFile(this);
            if (!stagedFile.exists() || stagedFile.length() == 0) {
                Toast.makeText(this, "Please select and stage an APK first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!VirtualEngineHelper.canInstallPackages(this)) {
                Toast.makeText(this, "Allow 'Install unknown apps' for System Sync, then tap Install again", Toast.LENGTH_LONG).show();
                VirtualEngineHelper.requestInstallPermission(this);
                return;
            }
            VirtualEngineHelper.installStagedApk(this, stagedFile);
        });

        btnLaunchTarget.setOnClickListener(v -> {
            if (VirtualEngineHelper.launchApp(this, VirtualEngineHelper.TARGET_INSTAGRAM)) {
                Toast.makeText(this, "Launching Instagram...", Toast.LENGTH_SHORT).show();
                return;
            }
            File stagedFile = VirtualEngineHelper.getStagedApkFile(this);
            if (stagedFile.exists() && stagedFile.length() > 0) {
                Toast.makeText(this, "Instagram is not installed yet. Opening installer...", Toast.LENGTH_SHORT).show();
                if (!VirtualEngineHelper.canInstallPackages(this)) {
                    VirtualEngineHelper.requestInstallPermission(this);
                } else {
                    VirtualEngineHelper.installStagedApk(this, stagedFile);
                }
            } else {
                Toast.makeText(this, "Select & stage the Instagram APK first", Toast.LENGTH_LONG).show();
            }
        });

        btnUninstallTarget.setOnClickListener(v -> {
            if (VirtualEngineHelper.isPackageInstalled(this, VirtualEngineHelper.TARGET_INSTAGRAM)) {
                VirtualEngineHelper.uninstallApp(this, VirtualEngineHelper.TARGET_INSTAGRAM);
            } else {
                Toast.makeText(this, "Instagram is already hidden (not installed)", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatusText();
    }

    private void updateStatusText() {
        File stagedFile = VirtualEngineHelper.getStagedApkFile(this);
        boolean hasStaged = stagedFile.exists() && stagedFile.length() > 0;
        boolean installed = VirtualEngineHelper.isPackageInstalled(this, VirtualEngineHelper.TARGET_INSTAGRAM);

        StringBuilder sb = new StringBuilder();
        if (hasStaged) {
            sb.append("Staged APK ready (").append(stagedFile.length() / 1024).append(" KB)");
        } else {
            sb.append("No staged APK yet");
        }
        sb.append("\nTarget (Instagram): ").append(installed ? "Installed" : "Hidden / Not installed");
        tvStatus.setText(sb.toString());
    }

    private void openApkPicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/vnd.android.package-archive");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        apkPickerLauncher.launch(Intent.createChooser(intent, "Select Instagram APK"));
    }

    private void handleSelectedApk(Uri uri) {
        try {
            File destFile = VirtualEngineHelper.getStagedApkFile(this);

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

            Toast.makeText(this, "APK staged in private storage", Toast.LENGTH_SHORT).show();
            updateStatusText();
        } catch (Exception e) {
            tvStatus.setText("Error: " + e.getMessage());
        }
    }
}
