package com.acooldog.toolbox;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.StringRes;
import com.google.android.material.card.MaterialCardView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;

import com.google.android.material.appbar.MaterialToolbar;

public class OperationTipsActivity extends BaseActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_operation_tips);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar_operation_tips);
        toolbar.setNavigationOnClickListener(v -> finish());

        LinearLayout sections = findViewById(R.id.guide_sections);
        addSection(sections, R.string.guide_setup_title, R.string.guide_setup_body);
        addSection(sections, R.string.guide_route_title, R.string.guide_route_body);
        addSection(sections, R.string.guide_play_title, R.string.guide_play_body);
        addSection(sections, R.string.guide_variation_title, R.string.guide_variation_body);
        addSection(sections, R.string.guide_advanced_title, R.string.guide_advanced_body);
        addSection(sections, R.string.guide_finish_title, R.string.guide_finish_body);
        addSection(sections, R.string.guide_nfc_title, R.string.guide_nfc_body);
        addSection(sections, R.string.guide_license_title, R.string.guide_license_body);
    }

    private void addSection(LinearLayout parent, @StringRes int title, @StringRes int body) {
        MaterialCardView card = (MaterialCardView) getLayoutInflater()
                .inflate(R.layout.item_guide_section, parent, false);
        TextView heading = card.findViewById(R.id.guide_heading);
        TextView content = card.findViewById(R.id.guide_body);
        heading.setText(title);
        content.setText(body);
        if (title == R.string.guide_nfc_title) {
            card.setCardBackgroundColor(getColor(R.color.guide_warning_background));
            heading.setTextColor(getColor(R.color.guide_warning_title));
        }
        parent.addView(card);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
