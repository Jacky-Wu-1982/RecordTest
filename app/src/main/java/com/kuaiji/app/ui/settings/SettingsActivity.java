package com.kuaiji.app.ui.settings;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.kuaiji.app.R;

/**
 * 设置页
 */
public class SettingsActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initViews();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);

        // 返回按钮
        toolbar.setNavigationOnClickListener(v -> finish());
    }
}
