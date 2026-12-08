package com.acooldog.toolbox;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.acooldog.toolbox.config.SimulationPrefsStore;
import com.acooldog.toolbox.utils.GoUtils;
import com.elvishew.xlog.XLog;

public class FragmentSettings extends PreferenceFragmentCompat {

    private void setupDecimalEditTextPreference(EditTextPreference preference) {
        if (preference != null) {
            preference.setSummaryProvider((Preference.SummaryProvider<EditTextPreference>) pref ->
                    getResources().getString(R.string.setting_current_value) + pref.getText());
            preference.setOnBindEditTextListener(editText -> {
                editText.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_CLASS_NUMBER);
                editText.setSelection(editText.length());
            });
            preference.setOnPreferenceChangeListener((pref, newValue) -> {
                if (newValue.toString().trim().isEmpty()) {
                    GoUtils.DisplayToast(this.getContext(), getResources().getString(R.string.app_error_input_null));
                    return false;
                }
                return true;
            });
        }
    }

    private void setupAltitudePreferences() {
        SimulationPrefsStore store = new SimulationPrefsStore(requireContext());
        SwitchPreferenceCompat enabled = findPreference("setting_route_altitude_enabled");
        EditTextPreference range = findPreference("setting_route_altitude_range");
        if (enabled == null || range == null) {
            return;
        }
        enabled.setChecked(store.isRouteNaturalAltitudeVariationEnabled());
        enabled.setOnPreferenceChangeListener((pref, value) -> {
            store.setRouteAltitudeVariationEnabled((Boolean) value);
            return true;
        });
        range.setText(store.getRouteAltitudeVariationRange());
        setupDecimalEditTextPreference(range);
        range.setSummaryProvider((Preference.SummaryProvider<EditTextPreference>) pref ->
                getString(R.string.setting_route_altitude_range_summary, pref.getText()));
        range.setOnPreferenceChangeListener((pref, value) -> {
            String input = value.toString().trim();
            try {
                double meters = Double.parseDouble(input);
                if (Double.isFinite(meters) && meters >= 0d) {
                    store.setRouteAltitudeVariationRange(input);
                    return true;
                }
            } catch (NumberFormatException ignored) {
                // Show the same error as an out-of-range input.
            }
            GoUtils.DisplayToast(requireContext(), getString(R.string.route_altitude_variation_range_invalid));
            return false;
        });
    }

    private void setupLinkPreference(String key, int urlStringResId) {
        Preference preference = findPreference(key);
        if (preference == null) {
            return;
        }
        preference.setOnPreferenceClickListener(pref -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(urlStringResId)));
            startActivity(intent);
            return true;
        });
    }

    private void setupDocumentPreference(String key, @StringRes int titleResId, @StringRes int contentResId) {
        Preference preference = findPreference(key);
        if (preference == null) {
            return;
        }
        preference.setOnPreferenceClickListener(pref -> {
            showDocumentDialog(titleResId, contentResId);
            return true;
        });
    }

    private void showDocumentDialog(@StringRes int titleResId, @StringRes int contentResId) {
        if (getContext() == null) {
            return;
        }
        ScrollView scrollView = new ScrollView(getContext());
        int padding = Math.round(getResources().getDisplayMetrics().density * 20f);
        TextView contentView = new TextView(getContext());
        contentView.setPadding(padding, padding, padding, padding);
        contentView.setLineSpacing(0f, 1.25f);
        contentView.setText(getString(contentResId));
        scrollView.addView(contentView);

        new AlertDialog.Builder(requireContext())
                .setTitle(titleResId)
                .setView(scrollView)
                .setPositiveButton(R.string.legal_document_close, null)
                .show();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.preferences_main);
        setupAltitudePreferences();

        String verName = GoUtils.getVersionName(FragmentSettings.this.getContext());
        Preference pfVersion = findPreference("setting_version");
        if (pfVersion != null) {
            pfVersion.setSummary(verName);
        }

        SwitchPreferenceCompat pLog = findPreference("setting_log_off");
        if (pLog != null) {
            pLog.setOnPreferenceChangeListener((preference, newValue) -> {
                if (((SwitchPreferenceCompat) preference).isChecked() != (Boolean) newValue) {
                    XLog.d(preference.getKey() + newValue);

                    if (Boolean.parseBoolean(newValue.toString())) {
                        XLog.d("on");
                    } else {
                        XLog.d("off");
                    }
                    return true;
                } else {
                    return false;
                }
            });
        }

        EditTextPreference pfPosHisValid = findPreference("setting_pos_history");
        setupDecimalEditTextPreference(pfPosHisValid);

        EditTextPreference pfLatOffset = findPreference("setting_lat_max_offset");
        setupDecimalEditTextPreference(pfLatOffset);

        EditTextPreference pfLonOffset = findPreference("setting_lon_max_offset");
        setupDecimalEditTextPreference(pfLonOffset);

        setupDocumentPreference("setting_user_agreement", R.string.app_agreement, R.string.app_agreement_content);
        setupDocumentPreference("setting_disclaimer", R.string.app_privacy, R.string.app_privacy_content);
        setupLinkPreference("setting_license_protocol", R.string.setting_license_protocol_link);
        setupLinkPreference("setting_reference_link", R.string.app_email);
        setupLinkPreference("setting_original_reference_link", R.string.setting_reference_repo_link_summary);
        setupLinkPreference("setting_project_link", R.string.app_project_repository_url);
    }
}
