package com.kuaiji.app.ui.recording;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.kuaiji.app.R;
import com.kuaiji.app.data.local.entity.AudioRecord;
import com.kuaiji.app.repository.AudioRepository;
import com.kuaiji.app.service.RecordingService;
import com.kuaiji.app.ui.detail.AudioDetailActivity;
import com.kuaiji.app.util.Constants;

/**
 * 录音界面
 */
public class RecordingActivity extends AppCompatActivity implements RecordingService.RecordingListener {

    private static final int PERMISSION_REQUEST_CODE = 100;

    private MaterialToolbar toolbar;
    private TextView tvStatus;
    private WaveformView waveformView;
    private TextView tvDuration;
    private ProgressBar progressBar;
    private View btnStart;
    private View layoutControls;
    private View btnPause;
    private View btnStop;
    private ImageView ivPause;
    private TextView tvPause;
    private View loadingView;

    private RecordingService recordingService;
    private boolean serviceBound = false;

    private AudioRepository audioRepository;
    private long currentRecordId = -1;
    private String currentFilePath;

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            RecordingService.RecordingBinder binder = (RecordingService.RecordingBinder) service;
            recordingService = binder.getService();
            recordingService.setRecordingListener(RecordingActivity.this);
            serviceBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            serviceBound = false;
            recordingService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recording);

        initViews();
        initData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvStatus = findViewById(R.id.tv_status);
        waveformView = findViewById(R.id.waveform_view);
        tvDuration = findViewById(R.id.tv_duration);
        progressBar = findViewById(R.id.progress_bar);
        btnStart = findViewById(R.id.btn_start);
        layoutControls = findViewById(R.id.layout_controls);
        btnPause = findViewById(R.id.btn_pause);
        btnStop = findViewById(R.id.btn_stop);
        ivPause = findViewById(R.id.iv_pause);
        tvPause = findViewById(R.id.tv_pause);
        loadingView = findViewById(R.id.loading_view);

        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        btnStart.setOnClickListener(v -> checkPermissionAndStart());
        btnPause.setOnClickListener(v -> togglePause());
        btnStop.setOnClickListener(v -> stopRecording());

        // 初始状态
        showIdleState();
    }

    private void initData() {
        audioRepository = new AudioRepository(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        // 绑定服务
        Intent intent = new Intent(this, RecordingService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 解绑服务（但不停止服务）
        if (serviceBound) {
            if (recordingService != null) {
                recordingService.setRecordingListener(null);
            }
            unbindService(serviceConnection);
            serviceBound = false;
        }
    }

    // ========== 权限处理 ==========

    private void checkPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ 需要通知权限
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.POST_NOTIFICATIONS
                }, PERMISSION_REQUEST_CODE);
                return;
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{
                        Manifest.permission.RECORD_AUDIO
                }, PERMISSION_REQUEST_CODE);
                return;
            }
        }

        startRecording();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean recordGranted = false;
            for (int i = 0; i < permissions.length; i++) {
                if (Manifest.permission.RECORD_AUDIO.equals(permissions[i])) {
                    recordGranted = grantResults[i] == PackageManager.PERMISSION_GRANTED;
                }
            }

            if (recordGranted) {
                startRecording();
            } else {
                showPermissionDeniedDialog();
            }
        }
    }

    private void showPermissionDeniedDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.permission_denied)
                .setMessage(R.string.go_to_permission_settings)
                .setPositiveButton(R.string.confirm, (dialog, which) -> finish())
                .setNegativeButton(R.string.cancel, (dialog, which) -> finish())
                .show();
    }

    // ========== 录音控制 ==========

    private void startRecording() {
        if (!serviceBound || recordingService == null) {
            Toast.makeText(this, "服务未就绪", Toast.LENGTH_SHORT).show();
            return;
        }

        // 生成文件路径
        currentFilePath = audioRepository.generateFilePath();

        // 创建数据库记录
        AudioRecord record = new AudioRecord();
        record.setTitle(audioRepository.generateFileName().replace(".mp3", ""));
        record.setFilePath(currentFilePath);
        record.setStatus(Constants.STATUS_RECORDING);

        audioRepository.createRecord(record, new AudioRepository.DataCallback<Long>() {
            @Override
            public void onSuccess(Long id) {
                currentRecordId = id;
                // 启动前台服务
                Intent intent = new Intent(RecordingActivity.this, RecordingService.class);
                ContextCompat.startForegroundService(RecordingActivity.this, intent);
                // 开始录音
                recordingService.startRecording(currentFilePath);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RecordingActivity.this, "创建记录失败", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void togglePause() {
        if (!serviceBound || recordingService == null) {
            return;
        }

        if (recordingService.isPaused()) {
            recordingService.resumeRecording();
        } else {
            recordingService.pauseRecording();
        }
    }

    private void stopRecording() {
        if (!serviceBound || recordingService == null) {
            return;
        }

        recordingService.stopRecording();
    }

    // ========== UI 状态切换 ==========

    private void showIdleState() {
        btnStart.setVisibility(View.VISIBLE);
        layoutControls.setVisibility(View.GONE);
        tvStatus.setText(R.string.recording_ready);
        waveformView.clear();
        tvDuration.setText("00:00");
        progressBar.setProgress(0);
    }

    private void showRecordingState() {
        btnStart.setVisibility(View.GONE);
        layoutControls.setVisibility(View.VISIBLE);
        tvStatus.setText(R.string.recording_in_progress);
        ivPause.setImageResource(R.drawable.ic_pause);
        tvPause.setText(R.string.pause);
        waveformView.setAnimating(true);
    }

    private void showPausedState() {
        tvStatus.setText(R.string.recording_paused);
        ivPause.setImageResource(R.drawable.ic_play);
        tvPause.setText(R.string.resume);
        waveformView.setAnimating(false);
    }

    private void showEncodingState() {
        loadingView.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        loadingView.setVisibility(View.GONE);
    }

    private void showSummarizeDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.generate_summary_question)
                .setMessage(R.string.generate_summary_message)
                .setPositiveButton(R.string.summarize, (dialog, which) -> {
                    // 跳转到详情页并自动开始总结
                    Intent intent = new Intent(this, AudioDetailActivity.class);
                    intent.putExtra(Constants.EXTRA_AUDIO_ID, currentRecordId);
                    intent.putExtra("start_summarize", true);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.later, (dialog, which) -> {
                    Toast.makeText(this, R.string.recording_complete, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setCancelable(false)
                .show();
    }

    // ========== RecordingListener 回调 ==========

    @Override
    public void onStateChanged(RecordingService.RecordingState state) {
        runOnUiThread(() -> {
            switch (state) {
                case RECORDING:
                    showRecordingState();
                    break;
                case PAUSED:
                    showPausedState();
                    break;
                case ENCODING:
                    showEncodingState();
                    break;
                case COMPLETED:
                    hideLoading();
                    showSummarizeDialog();
                    break;
                case ERROR:
                    hideLoading();
                    showIdleState();
                    break;
                case IDLE:
                    showIdleState();
                    break;
            }
        });
    }

    @Override
    public void onDurationUpdate(long durationMs) {
        runOnUiThread(() -> {
            tvDuration.setText(formatDuration(durationMs));
            // 更新进度条 (最大10分钟 = 600秒)
            int progressSeconds = (int) (durationMs / 1000);
            progressBar.setProgress(progressSeconds);
        });
    }

    @Override
    public void onAmplitudeUpdate(int amplitude) {
        runOnUiThread(() -> waveformView.addAmplitude(amplitude));
    }

    @Override
    public void onMaxDurationReached() {
        runOnUiThread(() -> Toast.makeText(this, R.string.max_duration_reached, Toast.LENGTH_LONG).show());
    }

    @Override
    public void onApproachingLimit(int secondsRemaining) {
        runOnUiThread(() -> Toast.makeText(this, R.string.approaching_limit, Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onRecordingComplete(String filePath, long duration, long fileSize) {
        // 更新数据库记录
        if (currentRecordId > 0) {
            audioRepository.updateRecordingComplete(currentRecordId, duration, fileSize, new AudioRepository.DataCallback<Void>() {
                @Override
                public void onSuccess(Void data) {
                    // 更新成功
                }

                @Override
                public void onError(String error) {
                    // 更新失败
                }
            });
        }
    }

    @Override
    public void onError(String message) {
        runOnUiThread(() -> {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            // 删除失败的记录
            if (currentRecordId > 0) {
                audioRepository.deleteRecord(currentRecordId, new AudioRepository.DataCallback<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                    }

                    @Override
                    public void onError(String error) {
                    }
                });
            }
        });
    }

    // ========== 工具方法 ==========

    private String formatDuration(long durationMs) {
        long seconds = durationMs / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    public void onBackPressed() {
        if (serviceBound && recordingService != null && recordingService.isRecording()) {
            // 正在录音中，提示用户
            new AlertDialog.Builder(this)
                    .setTitle("停止录音?")
                    .setMessage("正在录音中，返回将停止并保存录音。")
                    .setPositiveButton("停止并保存", (dialog, which) -> {
                        recordingService.stopRecording();
                    })
                    .setNegativeButton("取消录音", (dialog, which) -> {
                        recordingService.cancelRecording();
                        finish();
                    })
                    .setNeutralButton("继续录音", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }
}
