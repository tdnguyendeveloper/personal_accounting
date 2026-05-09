package com.tdn.personalaccounting;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

/**
 * Editorial-style User Guide Activity.
 * Explains financial concepts and app navigation.
 */
public class UserGuideActivity extends BaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_guide);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        setupSections();
    }

    private void setupSections() {
        setupSection(findViewById(R.id.section_double_entry), R.string.guide_topic_double_entry, R.string.guide_desc_double_entry, R.drawable.ic_compare_arrows);
        setupSection(findViewById(R.id.section_overview), R.string.guide_topic_overview, R.string.guide_desc_overview, R.drawable.ic_dashboard_black_24dp);
        setupSection(findViewById(R.id.section_analysis), R.string.guide_topic_analysis, R.string.guide_desc_analysis, R.drawable.ic_assessment_black_24dp);
        setupSection(findViewById(R.id.section_transactions), R.string.guide_topic_transactions, R.string.guide_desc_transactions, R.drawable.ic_add);
        setupSection(findViewById(R.id.section_ledgers), R.string.guide_topic_ledgers, R.string.guide_desc_ledgers, R.drawable.ic_ledger_balance);
        setupSection(findViewById(R.id.section_categories), R.string.guide_topic_categories, R.string.guide_desc_categories, R.drawable.ic_assessment_black_24dp);
        setupSection(findViewById(R.id.section_profiles), R.string.guide_topic_profiles, R.string.guide_desc_profiles, R.drawable.ic_account_circle);
        setupSection(findViewById(R.id.section_backup), R.string.guide_topic_backup, R.string.guide_desc_backup, R.drawable.ic_cloud_upload);
    }

    private void setupSection(View view, int titleRes, int descRes, int iconRes) {
        if (view == null) return;
        TextView title = view.findViewById(R.id.guide_topic_title);
        TextView desc = view.findViewById(R.id.guide_topic_desc);
        android.widget.ImageView illustration = view.findViewById(R.id.guide_illustration);
        View illustrationContainer = view.findViewById(R.id.guide_illustration_container);
        View header = view.findViewById(R.id.guide_header);
        View contentContainer = view.findViewById(R.id.guide_content_container);
        android.widget.ImageView expandIcon = view.findViewById(R.id.guide_expand_icon);

        title.setText(titleRes);
        desc.setText(android.text.Html.fromHtml(getString(descRes), android.text.Html.FROM_HTML_MODE_COMPACT));
        
        if (illustration != null && illustrationContainer != null) {
            illustration.setImageResource(iconRes);
            illustrationContainer.setVisibility(View.VISIBLE);
        }

        header.setOnClickListener(v -> {
            boolean isVisible = contentContainer.getVisibility() == View.VISIBLE;
            contentContainer.setVisibility(isVisible ? View.GONE : View.VISIBLE);
            if (expandIcon != null) {
                expandIcon.animate().rotation(isVisible ? 0 : 180).setDuration(200).start();
            }
        });
    }
}
