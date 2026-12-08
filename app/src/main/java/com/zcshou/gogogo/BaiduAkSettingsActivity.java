package com.acooldog.toolbox;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.acooldog.toolbox.config.BaiduMapSettings;
import com.acooldog.toolbox.utils.GoUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

public class BaiduAkSettingsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_baidu_ak_settings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_baidu_ak);
        toolbar.setNavigationOnClickListener(v -> finish());

        String signingSha1 = BaiduMapSettings.getSigningSha1(this);
        TextView sha1View = findViewById(R.id.baidu_ak_sha1);
        View copySha1 = findViewById(R.id.baidu_ak_copy_sha1);
        copySha1.setEnabled(!signingSha1.isEmpty());
        sha1View.setText(signingSha1.isEmpty() ? getString(R.string.baidu_ak_sha1_unavailable) : signingSha1);
        copySha1.setOnClickListener(v -> copy(getString(R.string.baidu_ak_sha1_label), signingSha1));

        String packageName = getPackageName();
        TextView packageView = findViewById(R.id.baidu_ak_package);
        packageView.setText(packageName);
        findViewById(R.id.baidu_ak_copy_package).setOnClickListener(
                v -> copy(getString(R.string.baidu_ak_package_label), packageName));

        TextInputEditText apiKeyInput = findViewById(R.id.baidu_ak_input);
        View saveButton = findViewById(R.id.baidu_ak_save);
        try {
            apiKeyInput.setText(BaiduMapSettings.readCustomApiKey(this));
        } catch (IOException exception) {
            apiKeyInput.setEnabled(false);
            saveButton.setEnabled(false);
            GoUtils.DisplayToast(this, getString(R.string.baidu_ak_read_failed));
        }
        saveButton.setOnClickListener(v -> save(apiKeyInput));
    }

    private void save(TextInputEditText input) {
        CharSequence inputText = input.getText();
        String apiKey = inputText == null ? "" : inputText.toString().trim();
        try {
            BaiduMapSettings.writeCustomApiKey(this, apiKey);
            GoUtils.DisplayToast(this, getString(R.string.baidu_ak_saved));
        } catch (IOException exception) {
            GoUtils.DisplayToast(this, getString(R.string.baidu_ak_write_failed));
        }
    }

    private void copy(String label, String value) {
        ClipboardManager clipboard = getSystemService(ClipboardManager.class);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(label, value));
            GoUtils.DisplayToast(this, getString(R.string.baidu_ak_copied));
        }
    }
}
