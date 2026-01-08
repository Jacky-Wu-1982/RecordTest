package com.kuaiji.app.ui.detail;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.kuaiji.app.R;
import com.kuaiji.app.data.local.entity.SummaryRecord;
import com.kuaiji.app.repository.SummaryRepository;
import com.kuaiji.app.util.Constants;

/**
 * 详情页
 */
public class DetailActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private TextView tvSummary;
    private TextView tvOriginal;
    private LinearLayout loadingSummary;
    private TextView tvLoadingText;
    private ImageButton btnDelete;

    private SummaryRepository repository;
    private long recordId;
    private SummaryRecord currentRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        recordId = getIntent().getLongExtra(Constants.EXTRA_RECORD_ID, -1);
        if (recordId == -1) {
            finish();
            return;
        }

        initViews();
        initData();
        loadData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvSummary = findViewById(R.id.tv_summary);
        tvOriginal = findViewById(R.id.tv_original);
        loadingSummary = findViewById(R.id.loading_summary);
        tvLoadingText = findViewById(R.id.tv_loading_text);
        btnDelete = findViewById(R.id.btn_delete);

        // 返回按钮
        toolbar.setNavigationOnClickListener(v -> finish());

        // 删除按钮
        btnDelete.setOnClickListener(v -> showDeleteConfirmDialog());
    }

    private void initData() {
        repository = new SummaryRepository(this);
    }

    private void loadData() {
        repository.getRecordById(recordId, new SummaryRepository.DataCallback<SummaryRecord>() {
            @Override
            public void onSuccess(SummaryRecord record) {
                if (record != null) {
                    currentRecord = record;
                    displayRecord(record);
                } else {
                    finish();
                }
            }

            @Override
            public void onError(String error) {
                finish();
            }
        });
    }

    private void displayRecord(SummaryRecord record) {
        // 设置标题
        toolbar.setTitle(record.getTitle());

        // 显示原文
        String originalText = record.getOriginalText();
        if (originalText != null && !originalText.isEmpty()) {
            tvOriginal.setText(originalText);
        } else {
            tvOriginal.setText("暂无原文");
        }

        // 显示总结或加载状态
        if (record.isCompleted()) {
            showSummary(record.getSummary());
        } else if (record.isFailed()) {
            showSummaryError(record.getErrorMessage());
        } else {
            showSummaryLoading(record.getStatus());
        }
    }

    private void showSummary(String summary) {
        loadingSummary.setVisibility(View.GONE);
        tvSummary.setVisibility(View.VISIBLE);

        if (summary != null && !summary.isEmpty()) {
            tvSummary.setText(summary);
        } else {
            tvSummary.setText("暂无总结");
        }
    }

    private void showSummaryLoading(String status) {
        tvSummary.setVisibility(View.GONE);
        loadingSummary.setVisibility(View.VISIBLE);

        switch (status) {
            case Constants.STATUS_PARSING:
                tvLoadingText.setText(R.string.status_parsing);
                break;
            case Constants.STATUS_SUMMARIZING:
                tvLoadingText.setText(R.string.status_summarizing);
                break;
            default:
                tvLoadingText.setText("处理中...");
        }
    }

    private void showSummaryError(String error) {
        loadingSummary.setVisibility(View.GONE);
        tvSummary.setVisibility(View.VISIBLE);
        tvSummary.setText("处理失败: " + (error != null ? error : "未知错误"));
        tvSummary.setTextColor(getResources().getColor(R.color.status_error));
    }

    private void showDeleteConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> deleteRecord())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteRecord() {
        repository.deleteRecord(recordId, new SummaryRepository.DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                finish();
            }

            @Override
            public void onError(String error) {
                // 即使删除失败也返回
                finish();
            }
        });
    }
}
