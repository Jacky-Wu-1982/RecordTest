package com.kuaiji.app.ui.settings;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.kuaiji.app.R;
import com.kuaiji.app.util.PreferenceManager;

/**
 * 设置页
 */
public class SettingsActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private TextInputEditText etApiKey;
    private MaterialButton btnSaveApiKey;

    private PreferenceManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initViews();
        initData();
        loadData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etApiKey = findViewById(R.id.et_api_key);
        btnSaveApiKey = findViewById(R.id.btn_save_api_key);

        // 返回按钮
        toolbar.setNavigationOnClickListener(v -> finish());

        // 保存按钮
        btnSaveApiKey.setOnClickListener(v -> saveApiKey());
    }

    private void initData() {
        prefManager = new PreferenceManager(this);
    }

    private void loadData() {
        String apiKey = prefManager.getApiKey();
        if (apiKey != null && !apiKey.isEmpty()) {
            etApiKey.setText(apiKey);
        }
    }

    private void saveApiKey() {
        String apiKey = etApiKey.getText() != null ? etApiKey.getText().toString().trim() : "";

        if (apiKey.isEmpty()) {
            Toast.makeText(this, R.string.api_key_hint, Toast.LENGTH_SHORT).show();
            return;
        }

        prefManager.saveApiKey(apiKey);
        Toast.makeText(this, R.string.api_key_saved, Toast.LENGTH_SHORT).show();
    }
}
