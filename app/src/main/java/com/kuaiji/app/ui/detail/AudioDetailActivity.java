package com.kuaiji.app.ui.detail;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.kuaiji.app.R;
import com.kuaiji.app.audio.AudioPlayer;
import com.kuaiji.app.data.local.entity.AudioRecord;
import com.kuaiji.app.repository.AudioRepository;
import com.kuaiji.app.util.Constants;

/**
 * 录音详情页 - 展示转录原文和AI总结
 */
public class AudioDetailActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private TextView tvAudioTitle;
    private TextView tvDuration;
    private TextView tvSummary;
    private TextView tvTranscript;
    private LinearLayout loadingSummary;
    private TextView tvLoadingText;
    private ImageButton btnDelete;
    private ImageButton btnPlay;
    private Button btnRegenerate;

    private AudioRepository repository;
    private AudioPlayer audioPlayer;
    private long recordId;
    private AudioRecord currentRecord;
    private boolean startSummarize;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_detail);

        recordId = getIntent().getLongExtra(Constants.EXTRA_AUDIO_ID, -1);
        startSummarize = getIntent().getBooleanExtra("start_summarize", false);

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
        tvAudioTitle = findViewById(R.id.tv_audio_title);
        tvDuration = findViewById(R.id.tv_duration);
        tvSummary = findViewById(R.id.tv_summary);
        tvTranscript = findViewById(R.id.tv_transcript);
        loadingSummary = findViewById(R.id.loading_summary);
        tvLoadingText = findViewById(R.id.tv_loading_text);
        btnDelete = findViewById(R.id.btn_delete);
        btnPlay = findViewById(R.id.btn_play);
        btnRegenerate = findViewById(R.id.btn_regenerate);

        toolbar.setNavigationOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> showDeleteConfirmDialog());
        btnPlay.setOnClickListener(v -> togglePlayback());
        btnRegenerate.setOnClickListener(v -> onRegenerateClick());
    }

    private void initData() {
        repository = new AudioRepository(this);
        audioPlayer = new AudioPlayer();
    }

    private void loadData() {
        repository.getRecordById(recordId, new AudioRepository.DataCallback<AudioRecord>() {
            @Override
            public void onSuccess(AudioRecord record) {
                if (record != null) {
                    currentRecord = record;
                    displayRecord(record);
                    // 自动开始转录和总结
                    if (startSummarize && !record.hasSummary() &&
                            !record.isTranscribing() && !record.isSummarizing()) {
                        startSummarize = false;
                        startTranscriptionAndSummary();
                    }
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

    private void displayRecord(AudioRecord record) {
        toolbar.setTitle(record.getTitle());
        tvAudioTitle.setText(record.getTitle());
        tvDuration.setText(record.getFormattedDuration() + " · " + record.getFormattedFileSize());

        // 显示转录原文
        String transcript = record.getTranscript();
        if (transcript != null && !transcript.isEmpty()) {
            tvTranscript.setText(transcript);
        } else {
            tvTranscript.setText(R.string.no_transcript);
        }

        // 显示总结或加载状态
        if (record.isSummaryCompleted()) {
            showSummary(record.getSummary());
            btnRegenerate.setVisibility(View.VISIBLE);
            btnRegenerate.setText(R.string.regenerate);
        } else if (record.isSummaryFailed()) {
            showSummaryError(record.getErrorMessage());
            btnRegenerate.setVisibility(View.VISIBLE);
            btnRegenerate.setText(R.string.retry);
        } else if (record.isTranscribing()) {
            showSummaryLoading(getString(R.string.status_transcribing));
            btnRegenerate.setVisibility(View.GONE);
        } else if (record.isSummarizing()) {
            showSummaryLoading(getString(R.string.status_summarizing));
            btnRegenerate.setVisibility(View.GONE);
        } else {
            // 还没有总结
            tvSummary.setText(R.string.no_summary);
            tvSummary.setTextColor(getResources().getColor(R.color.text_hint));
            loadingSummary.setVisibility(View.GONE);
            tvSummary.setVisibility(View.VISIBLE);
            btnRegenerate.setVisibility(View.VISIBLE);
            btnRegenerate.setText(R.string.generate_summary);
        }
    }

    private void startTranscriptionAndSummary() {
        showSummaryLoading(getString(R.string.status_transcribing));
        btnRegenerate.setVisibility(View.GONE);

        repository.transcribeAndSummarize(recordId, currentRecord.getFilePath(),
                new AudioRepository.TranscribeSummaryCallback() {
                    @Override
                    public void onTranscribing() {
                        runOnUiThread(() -> showSummaryLoading(getString(R.string.status_transcribing)));
                    }

                    @Override
                    public void onTranscribed(String transcript) {
                        runOnUiThread(() -> tvTranscript.setText(transcript));
                    }

                    @Override
                    public void onSummarizing() {
                        runOnUiThread(() -> showSummaryLoading(getString(R.string.status_summarizing)));
                    }

                    @Override
                    public void onCompleted(String summary) {
                        runOnUiThread(() -> {
                            showSummary(summary);
                            btnRegenerate.setVisibility(View.VISIBLE);
                            btnRegenerate.setText(R.string.regenerate);
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            showSummaryError(error);
                            btnRegenerate.setVisibility(View.VISIBLE);
                            btnRegenerate.setText(R.string.retry);
                        });
                    }
                });
    }

    private void showSummary(String summary) {
        loadingSummary.setVisibility(View.GONE);
        tvSummary.setVisibility(View.VISIBLE);
        tvSummary.setTextColor(getResources().getColor(R.color.text_primary));
        tvSummary.setText(summary != null && !summary.isEmpty() ? summary : getString(R.string.no_summary));
    }

    private void showSummaryLoading(String message) {
        tvSummary.setVisibility(View.GONE);
        loadingSummary.setVisibility(View.VISIBLE);
        tvLoadingText.setText(message);
    }

    private void showSummaryError(String error) {
        loadingSummary.setVisibility(View.GONE);
        tvSummary.setVisibility(View.VISIBLE);
        tvSummary.setText(getString(R.string.summary_failed) + ": " + (error != null ? error : "未知错误"));
        tvSummary.setTextColor(getResources().getColor(R.color.status_error));
    }

    private void onRegenerateClick() {
        if (currentRecord == null) return;

        String transcript = currentRecord.getTranscript();
        if (transcript == null || transcript.isEmpty()) {
            // 需要先转录
            startTranscriptionAndSummary();
        } else {
            // 直接重新生成总结
            showRegenerateConfirmDialog();
        }
    }

    private void showRegenerateConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.regenerate_summary_question)
                .setMessage(R.string.regenerate_summary_message)
                .setPositiveButton(R.string.regenerate, (dialog, which) -> regenerateSummary())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void regenerateSummary() {
        showSummaryLoading(getString(R.string.status_summarizing));
        btnRegenerate.setVisibility(View.GONE);

        repository.regenerateSummary(recordId, currentRecord.getTranscript(),
                new AudioRepository.DataCallback<String>() {
                    @Override
                    public void onSuccess(String summary) {
                        runOnUiThread(() -> {
                            showSummary(summary);
                            btnRegenerate.setVisibility(View.VISIBLE);
                            btnRegenerate.setText(R.string.regenerate);
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            showSummaryError(error);
                            btnRegenerate.setVisibility(View.VISIBLE);
                            btnRegenerate.setText(R.string.retry);
                        });
                    }
                });
    }

    private void togglePlayback() {
        if (currentRecord == null) return;

        if (audioPlayer.isPlaying()) {
            audioPlayer.pause();
            btnPlay.setImageResource(R.drawable.ic_play);
        } else {
            if (audioPlayer.getCurrentFilePath() != null) {
                audioPlayer.play();
                btnPlay.setImageResource(R.drawable.ic_pause);
            } else {
                audioPlayer.setListener(new AudioPlayer.PlaybackListener() {
                    @Override
                    public void onPrepared(int duration) {
                        audioPlayer.play();
                        btnPlay.setImageResource(R.drawable.ic_pause);
                    }

                    @Override
                    public void onProgress(int position, int duration) {
                    }

                    @Override
                    public void onCompletion() {
                        btnPlay.setImageResource(R.drawable.ic_play);
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(AudioDetailActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
                audioPlayer.prepare(currentRecord.getFilePath());
            }
        }
    }

    private void showDeleteConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_recording_title)
                .setMessage(R.string.delete_recording_message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> deleteRecord())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteRecord() {
        repository.deleteRecord(recordId, new AudioRepository.DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                finish();
            }

            @Override
            public void onError(String error) {
                finish();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (audioPlayer != null) {
            audioPlayer.pause();
            btnPlay.setImageResource(R.drawable.ic_play);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioPlayer != null) {
            audioPlayer.release();
        }
    }
}
