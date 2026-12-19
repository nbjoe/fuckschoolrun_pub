package com.acooldog.toolbox;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.acooldog.toolbox.diagnostics.LocationDiagnostics;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class DiagnosticsActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        if (state == null) getSupportFragmentManager().beginTransaction()
                .replace(R.id.settings, new Panel()).commit();
    }

    @Override public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    public static final class Panel extends PreferenceFragmentCompat {
        private final LocationDiagnostics data = LocationDiagnostics.INSTANCE;
        private final Handler ui = new Handler(Looper.getMainLooper());
        private final ActivityResultLauncher<String> export = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/plain"), this::writeReport);
        private final Runnable refresh = new Runnable() {
            @Override public void run() {
                render();
                ui.postDelayed(this, 1000);
            }
        };

        @Override public void onCreatePreferences(Bundle state, String key) {
            addPreferencesFromResource(R.xml.preferences_diagnostics);
            SwitchPreferenceCompat toggle = findPreference("collect");
            toggle.setChecked(data.enabled());
            toggle.setOnPreferenceChangeListener((p, value) -> {
                if ((boolean) value) data.enable(requireContext());
                else data.disable(requireContext());
                render();
                return true;
            });
            findPreference("history").setOnPreferenceClickListener(p -> {
                new AlertDialog.Builder(requireContext()).setTitle("最近 100 条事件")
                        .setMessage(data.history()).setPositiveButton("关闭", null).show();
                return true;
            });
            findPreference("save").setOnPreferenceClickListener(p -> {
                try {
                    export.launch("diagnostics-" + LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".txt");
                } catch (android.content.ActivityNotFoundException unavailable) {
                    Toast.makeText(requireContext(), "系统未提供文件选择器", Toast.LENGTH_SHORT).show();
                }
                return true;
            });
            findPreference("clear").setOnPreferenceClickListener(p -> {
                new AlertDialog.Builder(requireContext()).setMessage("清空统计和事件并重新计时？")
                        .setNegativeButton("取消", null).setPositiveButton("重新计时", (d, i) -> {
                            data.reset();
                            render();
                        }).show();
                return true;
            });
        }

        private void render() {
            boolean active = data.enabled();
            SwitchPreferenceCompat toggle = findPreference("collect");
            toggle.setChecked(active);
            for (String key : new String[]{"stats", "gnss", "save", "clear", "history"}) {
                findPreference(key).setVisible(active);
            }
            findPreference("status").setSummary(data.status(requireContext()));
            if (active) {
                findPreference("stats").setSummary(data.stats());
                findPreference("gnss").setSummary(data.gnss());
            }
        }

        @Override public void onResume() {
            super.onResume();
            refresh.run();
        }

        @Override public void onPause() {
            ui.removeCallbacks(refresh);
            super.onPause();
        }

        private void writeReport(Uri uri) {
            if (uri == null || !data.enabled()) return;
            android.content.Context app = requireContext().getApplicationContext();
            byte[] report = data.report(app).getBytes(StandardCharsets.UTF_8);
            new Thread(() -> {
                try (OutputStream stream = app.getContentResolver().openOutputStream(uri, "wt")) {
                    if (stream == null) throw new IOException();
                    stream.write(report);
                } catch (IOException | RuntimeException failure) {
                    ui.post(() -> Toast.makeText(app, "导出失败，请选择设备内部存储", Toast.LENGTH_LONG).show());
                    return;
                }
                ui.post(() -> Toast.makeText(app, "诊断日志已保存", Toast.LENGTH_SHORT).show());
            }, "diagnostic-export").start();
        }
    }
}
