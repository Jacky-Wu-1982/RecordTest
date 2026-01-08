package com.kuaiji.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.kuaiji.app.R;
import com.kuaiji.app.ui.create.CreateFragment;
import com.kuaiji.app.ui.profile.ProfileFragment;
import com.kuaiji.app.ui.records.RecordsFragment;
import com.kuaiji.app.ui.settings.SettingsActivity;

/**
 * 主界面
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private Fragment currentFragment;

    private RecordsFragment recordsFragment;
    private CreateFragment createFragment;
    private ProfileFragment profileFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initFragments();
        setupBottomNavigation();

        // 默认显示记录列表
        if (savedInstanceState == null) {
            showFragment(recordsFragment);
            bottomNav.setSelectedItemId(R.id.nav_records);
        }
    }

    private void initViews() {
        bottomNav = findViewById(R.id.bottom_navigation);

        ImageButton btnSettings = findViewById(R.id.btn_settings);
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    private void initFragments() {
        recordsFragment = new RecordsFragment();
        createFragment = new CreateFragment();
        profileFragment = new ProfileFragment();
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_records) {
                showFragment(recordsFragment);
                return true;
            } else if (itemId == R.id.nav_create) {
                showFragment(createFragment);
                return true;
            } else if (itemId == R.id.nav_profile) {
                showFragment(profileFragment);
                return true;
            }

            return false;
        });
    }

    private void showFragment(Fragment fragment) {
        if (fragment == currentFragment) {
            return;
        }

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        // 隐藏当前 Fragment
        if (currentFragment != null) {
            transaction.hide(currentFragment);
        }

        // 显示或添加新 Fragment
        if (fragment.isAdded()) {
            transaction.show(fragment);
        } else {
            transaction.add(R.id.fragment_container, fragment);
        }

        transaction.commit();
        currentFragment = fragment;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 刷新记录列表
        if (recordsFragment != null && recordsFragment.isAdded()) {
            recordsFragment.refreshData();
        }
        // 刷新个人页统计
        if (profileFragment != null && profileFragment.isAdded()) {
            profileFragment.refreshData();
        }
    }

    /**
     * 切换到记录列表并刷新
     */
    public void switchToRecords() {
        bottomNav.setSelectedItemId(R.id.nav_records);
    }
}
