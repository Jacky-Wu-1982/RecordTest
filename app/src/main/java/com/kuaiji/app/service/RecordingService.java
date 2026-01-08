package com.kuaiji.app.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.kuaiji.app.R;
import com.kuaiji.app.audio.AudioRecorder;
import com.kuaiji.app.audio.Mp3Encoder;
import com.kuaiji.app.util.Constants;

/**
 * 录音前台服务
 * 在后台持续录音，防止被系统杀死
 */
public class RecordingService extends Service {

    private static final String TAG = "RecordingService";

    private final IBinder binder = new RecordingBinder();

    private AudioRecorder audioRecorder;
    private Mp3Encoder mp3Encoder;
    private Handler timerHandler;

    private boolean isRecording = false;
    private long recordingStartTime;
    private long pausedDuration = 0;
    private long pauseStartTime = 0;
    private boolean hasWarnedLimit = false;

    private String outputFilePath;
    private RecordingListener listener;

    /**
     * 录音监听器
     */
    public interface RecordingListener {
        void onStateChanged(RecordingState state);
        void onDurationUpdate(long durationMs);
        void onAmplitudeUpdate(int amplitude);
        void onMaxDurationReached();
        void onApproachingLimit(int secondsRemaining);
        void onRecordingComplete(String filePath, long duration, long fileSize);
        void onError(String message);
    }

    /**
     * 录音状态枚举
     */
    public enum RecordingState {
        IDLE,
        RECORDING,
        PAUSED,
        ENCODING,
        COMPLETED,
        ERROR
    }

    /**
     * Binder 类
     */
    public class RecordingBinder extends Binder {
        public RecordingService getService() {
            return RecordingService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service created");

        audioRecorder = new AudioRecorder();
        mp3Encoder = new Mp3Encoder();
        timerHandler = new Handler(Looper.getMainLooper());

        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service started");
        startForegroundService();
        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    /**
     * 设置录音监听器
     */
    public void setRecordingListener(RecordingListener listener) {
        this.listener = listener;
    }

    /**
     * 开始录音
     */
    public void startRecording(String filePath) {
        if (isRecording) {
            Log.w(TAG, "Already recording");
            return;
        }

        this.outputFilePath = filePath;
        this.recordingStartTime = System.currentTimeMillis();
        this.pausedDuration = 0;
        this.hasWarnedLimit = false;

        isRecording = true;

        audioRecorder.start((data, readSize, amplitude) -> {
            if (listener != null) {
                listener.onAmplitudeUpdate(amplitude);
            }
        });

        startTimer();
        updateNotification("录音中...");

        if (listener != null) {
            listener.onStateChanged(RecordingState.RECORDING);
        }

        Log.d(TAG, "Recording started: " + filePath);
    }

    /**
     * 暂停录音
     */
    public void pauseRecording() {
        if (!isRecording || audioRecorder.isPaused()) {
            return;
        }

        audioRecorder.pause();
        pauseStartTime = System.currentTimeMillis();
        updateNotification("录音已暂停");

        if (listener != null) {
            listener.onStateChanged(RecordingState.PAUSED);
        }

        Log.d(TAG, "Recording paused");
    }

    /**
     * 恢复录音
     */
    public void resumeRecording() {
        if (!isRecording || !audioRecorder.isPaused()) {
            return;
        }

        // 累计暂停时间
        pausedDuration += System.currentTimeMillis() - pauseStartTime;

        audioRecorder.resume();
        updateNotification("录音中...");

        if (listener != null) {
            listener.onStateChanged(RecordingState.RECORDING);
        }

        Log.d(TAG, "Recording resumed");
    }

    /**
     * 停止录音并编码
     */
    public void stopRecording() {
        if (!isRecording) {
            return;
        }

        isRecording = false;
        stopTimer();

        // 如果处于暂停状态，累计最后一段暂停时间
        if (audioRecorder.isPaused()) {
            pausedDuration += System.currentTimeMillis() - pauseStartTime;
        }

        // 计算实际录音时长
        long duration = System.currentTimeMillis() - recordingStartTime - pausedDuration;

        audioRecorder.stop();
        updateNotification("正在保存...");

        if (listener != null) {
            listener.onStateChanged(RecordingState.ENCODING);
        }

        // 获取 PCM 数据并编码为 MP3
        byte[] pcmData = audioRecorder.getPcmData();

        if (pcmData.length == 0) {
            if (listener != null) {
                listener.onError("没有录到音频数据");
                listener.onStateChanged(RecordingState.ERROR);
            }
            stopSelf();
            return;
        }

        mp3Encoder.encode(pcmData, outputFilePath, new Mp3Encoder.EncoderCallback() {
            @Override
            public void onSuccess(String path, long fileSize) {
                Log.d(TAG, "Recording complete: " + path + ", duration: " + duration + "ms, size: " + fileSize);

                if (listener != null) {
                    listener.onRecordingComplete(path, duration, fileSize);
                    listener.onStateChanged(RecordingState.COMPLETED);
                }

                stopSelf();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Encoding error: " + error);

                if (listener != null) {
                    listener.onError("编码失败: " + error);
                    listener.onStateChanged(RecordingState.ERROR);
                }

                stopSelf();
            }

            @Override
            public void onProgress(int progress) {
                // 更新进度
            }
        });

        Log.d(TAG, "Recording stopped, encoding...");
    }

    /**
     * 取消录音
     */
    public void cancelRecording() {
        if (!isRecording) {
            return;
        }

        isRecording = false;
        stopTimer();
        audioRecorder.stop();
        audioRecorder.release();

        if (listener != null) {
            listener.onStateChanged(RecordingState.IDLE);
        }

        stopSelf();
        Log.d(TAG, "Recording cancelled");
    }

    /**
     * 获取当前录音时长
     */
    public long getCurrentDuration() {
        if (!isRecording) {
            return 0;
        }
        long currentPausedDuration = pausedDuration;
        if (audioRecorder.isPaused()) {
            currentPausedDuration += System.currentTimeMillis() - pauseStartTime;
        }
        return System.currentTimeMillis() - recordingStartTime - currentPausedDuration;
    }

    /**
     * 是否正在录音
     */
    public boolean isRecording() {
        return isRecording;
    }

    /**
     * 是否暂停中
     */
    public boolean isPaused() {
        return audioRecorder != null && audioRecorder.isPaused();
    }

    // ========== 定时器 ==========

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isRecording) {
                return;
            }

            long duration = getCurrentDuration();

            // 检查 10 分钟限制
            if (duration >= Constants.MAX_RECORD_DURATION) {
                if (listener != null) {
                    listener.onMaxDurationReached();
                }
                stopRecording();
                return;
            }

            // 剩余 1 分钟时提醒
            if (!hasWarnedLimit && duration >= Constants.MAX_RECORD_DURATION - 60000) {
                hasWarnedLimit = true;
                if (listener != null) {
                    listener.onApproachingLimit(60);
                }
            }

            // 更新时长
            if (listener != null && !audioRecorder.isPaused()) {
                listener.onDurationUpdate(duration);
            }

            timerHandler.postDelayed(this, 100);
        }
    };

    private void startTimer() {
        timerHandler.post(timerRunnable);
    }

    private void stopTimer() {
        timerHandler.removeCallbacks(timerRunnable);
    }

    // ========== 通知相关 ==========

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    Constants.CHANNEL_RECORDING,
                    "录音服务",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("显示录音状态");
            channel.setSound(null, null);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void startForegroundService() {
        Notification notification = createNotification("准备录音...");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(Constants.NOTIFICATION_RECORDING, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
        } else {
            startForeground(Constants.NOTIFICATION_RECORDING, notification);
        }
    }

    private Notification createNotification(String content) {
        Intent notificationIntent = new Intent(this, getMainActivityClass());
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, Constants.CHANNEL_RECORDING)
                .setContentTitle("快记录音")
                .setContentText(content)
                .setSmallIcon(R.drawable.ic_mic)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setSilent(true)
                .build();
    }

    private void updateNotification(String content) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(Constants.NOTIFICATION_RECORDING, createNotification(content));
        }
    }

    private Class<?> getMainActivityClass() {
        try {
            return Class.forName("com.kuaiji.app.ui.main.MainActivity");
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopTimer();
        if (audioRecorder != null) {
            audioRecorder.release();
        }
        Log.d(TAG, "Service destroyed");
    }
}
