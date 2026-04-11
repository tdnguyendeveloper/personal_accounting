package com.tdn.personalaccounting;

import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.adapter.pager.CategoryPagerAdapter;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.ui.AddEditCategoryDialogFragment;

public class ManageCategoriesActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_categories);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.manage_categories);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        ViewPager2 viewPager = findViewById(R.id.view_pager);

        viewPager.setAdapter(new CategoryPagerAdapter(this));

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            CategoryPagerAdapter.CategoryGroup group = CategoryPagerAdapter.CategoryGroup.values()[position];
            switch (group) {
                case INCOME:
                    tab.setText(R.string.incomes);
                    break;
                case EXPENSE:
                    tab.setText(R.string.expenses_label);
                    break;
                case TRANSFER:
                    tab.setText(R.string.type_transfer);
                    break;
            }
        }).attach();

        FloatingActionButton fab = findViewById(R.id.add_category_fab);
        fab.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            CategoryPagerAdapter.CategoryGroup currentGroup = CategoryPagerAdapter.CategoryGroup.values()[currentItem];

            Category.CategoryType defaultType;
            switch (currentGroup) {
                case INCOME:
                    defaultType = Category.CategoryType.INCOME;
                    break;
                case TRANSFER:
                    defaultType = Category.CategoryType.TRANSFER;
                    break;
                case EXPENSE:
                default:
                    defaultType = Category.CategoryType.EXPENSE;
                    break;
            }

            AddEditCategoryDialogFragment.newInstance(-1, defaultType.name())
                    .show(getSupportFragmentManager(), "add_category");
        });
    }
}
