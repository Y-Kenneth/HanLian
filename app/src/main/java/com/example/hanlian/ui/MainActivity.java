package com.example.hanlian.ui;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.hanlian.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {
    private static final int[] TITLES = {R.string.tab_words, R.string.tab_practice};
    private static final int[] ICONS = {R.drawable.ic_words, R.drawable.ic_practice};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        SystemBars.fit(findViewById(R.id.main));

        ViewPager2 viewPager = findViewById(R.id.view_pager);
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        viewPager.setAdapter(new MainPagerAdapter(this));
        // A swipe changes the workbook, not the page
        viewPager.setUserInputEnabled(false);
        // Both pages are ready before they are opened
        viewPager.setOffscreenPageLimit(1);
        new TabLayoutMediator(tabLayout, viewPager, true, false,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override
                    public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                        tab.setText(TITLES[position]);
                        tab.setIcon(ICONS[position]);
                    }
                }).attach();
    }
}
