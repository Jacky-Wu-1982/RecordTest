package com.kuaiji.app.audio;

import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.IOException;

/**
 * 音频播放器封装
 */
public class AudioPlayer {

    private static final String TAG = "AudioPlayer";

    private MediaPlayer mediaPlayer;
    private Handler handler;
    private PlaybackListener listener;
    private String currentFilePath;
    private boolean isPrepared = false;

    public interface PlaybackListener {
        void onPrepared(int duration);
        void onProgress(int position, int duration);
        void onCompletion();
        void onError(String error);
    }

    public AudioPlayer() {
        handler = new Handler(Looper.getMainLooper());
    }

    /**
     * 设置播放监听器
     */
    public void setListener(PlaybackListener listener) {
        this.listener = listener;
    }

    /**
     * 准备播放
     */
    public void prepare(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            if (listener != null) {
                listener.onError("文件路径为空");
            }
            return;
        }

        // 如果已经准备了同一个文件，直接返回
        if (isPrepared && filePath.equals(currentFilePath)) {
            if (listener != null) {
                listener.onPrepared(mediaPlayer.getDuration());
            }
            return;
        }

        release();

        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(filePath);
            currentFilePath = filePath;

            mediaPlayer.setOnPreparedListener(mp -> {
                isPrepared = true;
                if (listener != null) {
                    listener.onPrepared(mp.getDuration());
                }
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                stopProgressUpdate();
                if (listener != null) {
                    listener.onCompletion();
                }
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Log.e(TAG, "MediaPlayer error: " + what + ", " + extra);
                if (listener != null) {
                    listener.onError("播放错误");
                }
                return true;
            });

            mediaPlayer.prepareAsync();

        } catch (IOException e) {
            Log.e(TAG, "Failed to prepare", e);
            if (listener != null) {
                listener.onError("无法播放文件");
            }
        }
    }

    /**
     * 开始/继续播放
     */
    public void play() {
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.start();
            startProgressUpdate();
        }
    }

    /**
     * 暂停播放
     */
    public void pause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            stopProgressUpdate();
        }
    }

    /**
     * 停止播放
     */
    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            isPrepared = false;
            stopProgressUpdate();
        }
    }

    /**
     * 跳转到指定位置
     */
    public void seekTo(int position) {
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.seekTo(position);
        }
    }

    /**
     * 是否正在播放
     */
    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    /**
     * 获取当前播放位置
     */
    public int getCurrentPosition() {
        if (mediaPlayer != null && isPrepared) {
            return mediaPlayer.getCurrentPosition();
        }
        return 0;
    }

    /**
     * 获取总时长
     */
    public int getDuration() {
        if (mediaPlayer != null && isPrepared) {
            return mediaPlayer.getDuration();
        }
        return 0;
    }

    /**
     * 释放资源
     */
    public void release() {
        stopProgressUpdate();
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                Log.e(TAG, "Error releasing", e);
            }
            mediaPlayer = null;
        }
        isPrepared = false;
        currentFilePath = null;
    }

    /**
     * 获取当前文件路径
     */
    public String getCurrentFilePath() {
        return currentFilePath;
    }

    // ========== 进度更新 ==========

    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && isPrepared && mediaPlayer.isPlaying()) {
                if (listener != null) {
                    listener.onProgress(mediaPlayer.getCurrentPosition(), mediaPlayer.getDuration());
                }
                handler.postDelayed(this, 100);
            }
        }
    };

    private void startProgressUpdate() {
        handler.post(progressRunnable);
    }

    private void stopProgressUpdate() {
        handler.removeCallbacks(progressRunnable);
    }
}
