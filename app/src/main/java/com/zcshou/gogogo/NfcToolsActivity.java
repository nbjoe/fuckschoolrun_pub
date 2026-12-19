package com.acooldog.toolbox;

import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.acooldog.toolbox.config.SavedNfcConfig;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.acooldog.toolbox.config.SimulationPrefsStore;
import com.acooldog.toolbox.nfc.data.AndroidNfcPayloadReader;
import com.acooldog.toolbox.nfc.domain.NfcPayload;
import com.acooldog.toolbox.nfc.domain.NfcPayloadParser;
import com.acooldog.toolbox.nfc.domain.ReadNfcPayloadUseCase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NfcToolsActivity extends BaseActivity {
    private NfcAdapter nfcAdapter;
    private PendingIntent foregroundDispatchIntent;
    private ReadNfcPayloadUseCase readNfcPayloadUseCase;
    private TextView hardwareStatusView;
    private TextView mockStatusView;
    private TextInputEditText urlInput;
    private TextInputEditText packageInput;
    private String currentPayloadSource = "manual";
    private SimulationPrefsStore prefsStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nfc_tools);

        readNfcPayloadUseCase = new ReadNfcPayloadUseCase(
                new AndroidNfcPayloadReader(),
                new NfcPayloadParser()
        );
        nfcAdapter = NfcAdapter.getDefaultAdapter(this);
        foregroundDispatchIntent = createForegroundDispatchIntent();
        prefsStore = new SimulationPrefsStore(getApplicationContext());

        bindViews();
        restoreNfcConfig();
        updateHardwareStatus();
        handleNfcIntent(getIntent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHardwareStatus();
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            nfcAdapter.enableForegroundDispatch(this, foregroundDispatchIntent, null, null);
        }
    }

    @Override
    protected void onPause() {
        persistNfcConfig();
        if (nfcAdapter != null) {
            nfcAdapter.disableForegroundDispatch(this);
        }
        super.onPause();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleNfcIntent(intent);
    }

    private void bindViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar_nfc);
        toolbar.setNavigationOnClickListener(v -> finish());

        hardwareStatusView = findViewById(R.id.nfc_tv_hardware_status);
        mockStatusView = findViewById(R.id.nfc_tv_mock_status);
        urlInput = findViewById(R.id.nfc_et_mock_url);
        packageInput = findViewById(R.id.nfc_et_mock_package);

        findViewById(R.id.nfc_btn_copy_url).setOnClickListener(v -> copyText(
                getString(R.string.nfc_copy_link),
                getInputText(urlInput)
        ));
        findViewById(R.id.nfc_btn_copy_package).setOnClickListener(v -> copyText(
                getString(R.string.nfc_copy_package),
                getInputText(packageInput)
        ));
        findViewById(R.id.nfc_btn_save).setOnClickListener(v -> showSaveConfigDialog());
        findViewById(R.id.nfc_btn_load_local).setOnClickListener(v -> showLocalConfigPicker());
        findViewById(R.id.nfc_btn_mock).setOnClickListener(v -> sendMockNfc());
    }

    private PendingIntent createForegroundDispatchIntent() {
        Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            flags |= PendingIntent.FLAG_MUTABLE;
        }
        return PendingIntent.getActivity(this, 0, intent, flags);
    }

    private void updateHardwareStatus() {
        if (nfcAdapter == null) {
            setStatus(hardwareStatusView, getString(R.string.nfc_status_no_hardware), true);
        } else if (!nfcAdapter.isEnabled()) {
            setStatus(hardwareStatusView, getString(R.string.nfc_status_disabled), true);
        } else {
            setStatus(hardwareStatusView, getString(R.string.nfc_status_ready), false);
        }
    }

    private void handleNfcIntent(Intent intent) {
        if (!isNfcIntent(intent)) {
            return;
        }

        NfcPayload payload = readNfcPayloadUseCase.read(intent);
        if (payload.isEmpty()) {
            setStatus(mockStatusView, getString(R.string.nfc_read_empty), true);
            return;
        }

        currentPayloadSource = TextUtils.isEmpty(payload.getSource()) ? "tag" : payload.getSource();
        if (payload.hasUrl()) {
            urlInput.setText(payload.getUrl());
        }
        if (payload.hasPackageName()) {
            packageInput.setText(payload.getPackageName());
        }
        persistNfcConfig();
        setStatus(mockStatusView, getString(R.string.nfc_read_ok), false);
    }

    private boolean isNfcIntent(Intent intent) {
        if (intent == null || intent.getAction() == null) {
            return false;
        }
        String action = intent.getAction();
        return NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_TECH_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_TAG_DISCOVERED.equals(action);
    }

    private void sendMockNfc() {
        vibrate();
        String url = getInputText(urlInput);
        String packageName = getInputText(packageInput);

        if (TextUtils.isEmpty(url)) {
            setStatus(mockStatusView, getString(R.string.nfc_mock_need_url), true);
            return;
        }
        if (TextUtils.isEmpty(packageName)) {
            setStatus(mockStatusView, getString(R.string.nfc_mock_need_package), true);
            return;
        }

        persistNfcConfig();
        Intent intent = new Intent(this, RouteRunActivity.class);
        intent.putExtra(RouteRunActivity.EXTRA_PENDING_NFC_URL, url);
        intent.putExtra(RouteRunActivity.EXTRA_PENDING_NFC_PACKAGE, packageName);
        intent.putExtra(RouteRunActivity.EXTRA_PENDING_NFC_SOURCE, currentPayloadSource);
        startActivity(intent);
        setStatus(mockStatusView, getString(R.string.nfc_mock_waiting_route_start), false);
    }

    private void showSaveConfigDialog() {
        String url = getInputText(urlInput);
        String packageName = getInputText(packageInput);
        if (TextUtils.isEmpty(url)) {
            setStatus(mockStatusView, getString(R.string.nfc_mock_need_url), true);
            return;
        }
        if (TextUtils.isEmpty(packageName)) {
            setStatus(mockStatusView, getString(R.string.nfc_mock_need_package), true);
            return;
        }

        EditText nameInput = new EditText(this);
        nameInput.setHint(R.string.nfc_save_name_hint);
        nameInput.setText(buildDefaultLocalConfigName());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.nfc_save_dialog_title)
                .setView(nameInput)
                .setPositiveButton(R.string.nfc_save_confirm, null)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                setStatus(mockStatusView, getString(R.string.nfc_save_need_name), true);
                return;
            }

            prefsStore.saveSavedNfcConfig(new SavedNfcConfig(name, url, packageName, currentPayloadSource));
            persistNfcConfig();
            dialog.dismiss();
            setStatus(mockStatusView, getString(R.string.nfc_save_success), false);
        }));
        dialog.show();
    }

    private void showLocalConfigPicker() {
        List<SavedNfcConfig> configs = prefsStore.getSavedNfcConfigs();
        if (configs.isEmpty()) {
            setStatus(mockStatusView, getString(R.string.nfc_local_empty), true);
            return;
        }

        CharSequence[] items = new CharSequence[configs.size()];
        for (int index = 0; index < configs.size(); index++) {
            SavedNfcConfig config = configs.get(index);
            items[index] = config.getName() + " · " + config.getPackageName();
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.nfc_local_pick_title)
                .setItems(items, (dialog, which) -> {
                    SavedNfcConfig selected = configs.get(which);
                    applySavedNfcConfig(selected);
                })
                .show();
    }

    private void applySavedNfcConfig(SavedNfcConfig config) {
        urlInput.setText(config.getUrl());
        packageInput.setText(config.getPackageName());
        currentPayloadSource = TextUtils.isEmpty(config.getSource()) ? "saved" : config.getSource();
        persistNfcConfig();
        setStatus(mockStatusView, getString(R.string.nfc_local_loaded), false);
    }

    private String getInputText(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private void copyText(String label, String value) {
        if (TextUtils.isEmpty(value)) {
            setStatus(mockStatusView, getString(R.string.nfc_copy_empty), true);
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(label, value));
            setStatus(mockStatusView, getString(R.string.nfc_copied), false);
        }
    }

    private void setStatus(TextView view, String text, boolean warning) {
        view.setText(text);
        view.setVisibility(View.VISIBLE);
        view.setTextColor(getColor(warning ? R.color.nfc_status_warning : R.color.nfc_status_success));
    }

    private String buildDefaultNfcName() {
        return "nfc_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
    }

    private String buildDefaultLocalConfigName() {
        String packageName = getInputText(packageInput);
        if (TextUtils.isEmpty(packageName)) {
            return buildDefaultNfcName();
        }
        int lastSeparator = packageName.lastIndexOf('.');
        if (lastSeparator >= 0 && lastSeparator < packageName.length() - 1) {
            return packageName.substring(lastSeparator + 1);
        }
        return packageName;
    }

    private void restoreNfcConfig() {
        String cachedUrl = prefsStore.getNfcUrl();
        String cachedPackage = prefsStore.getNfcPackageName();
        if (!TextUtils.isEmpty(cachedUrl)) {
            urlInput.setText(cachedUrl);
        }
        if (!TextUtils.isEmpty(cachedPackage)) {
            packageInput.setText(cachedPackage);
        }
        currentPayloadSource = prefsStore.getNfcSource();
    }

    private void persistNfcConfig() {
        prefsStore.saveNfcConfig(getInputText(urlInput), getInputText(packageInput), currentPayloadSource);
    }

    private void vibrate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager manager = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
                if (manager != null) {
                    manager.getDefaultVibrator().vibrate(VibrationEffect.createOneShot(80L, VibrationEffect.DEFAULT_AMPLITUDE));
                }
            } else {
                Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (vibrator != null && vibrator.hasVibrator()) {
                    vibrator.vibrate(80L);
                }
            }
        } catch (Exception ignored) {
        }
    }

}
