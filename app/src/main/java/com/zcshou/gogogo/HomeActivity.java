package com.acooldog.toolbox;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.acooldog.toolbox.home.HomeMineFragment;
import com.acooldog.toolbox.home.HomeStartFragment;
import com.acooldog.toolbox.utils.GoUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends BaseActivity implements HomeMineFragment.Actions {
    private static final String KEY_SELECTED_TAB = "selected_tab";

    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        toolbar = findViewById(R.id.toolbar_main);
        setSupportActionBar(toolbar);

        BottomNavigationView bottomNavigationView = findViewById(R.id.home_bottom_nav);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            switchTab(item.getItemId());
            return true;
        });

        int selectedTab = savedInstanceState == null
                ? R.id.nav_home_start
                : savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.nav_home_start);
        bottomNavigationView.setSelectedItemId(selectedTab);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        BottomNavigationView bottomNavigationView = findViewById(R.id.home_bottom_nav);
        outState.putInt(KEY_SELECTED_TAB, bottomNavigationView.getSelectedItemId());
    }

    private void switchTab(@IdRes int itemId) {
        if (itemId == R.id.nav_home_mine) {
            toolbar.setTitle(R.string.home_tab_mine);
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.home_fragment_container, HomeMineFragment.newInstance())
                    .commit();
            return;
        }

        toolbar.setTitle(R.string.home_tab_start);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.home_fragment_container, HomeStartFragment.newInstance())
                .commit();
    }

    private void open(Class<?> activityClass) {
        startActivity(new Intent(this, activityClass));
    }

    @Override
    public void onSettingsClicked() {
        open(SettingsActivity.class);
    }

    @Override
    public void onBaiduAkSettingsClicked() {
        open(BaiduAkSettingsActivity.class);
    }

    @Override
    public void onDeveloperOptionsClicked() {
        openDeveloperSettings();
    }

    private void openDeveloperSettings() {
        if (Settings.Global.getInt(getContentResolver(), "development_settings_enabled", 0) != 1) {
            GoUtils.DisplayToast(this, getString(R.string.app_error_dev));
            return;
        }

        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (Exception exception) {
            GoUtils.DisplayToast(this, getString(R.string.app_error_dev));
        }
    }
}
