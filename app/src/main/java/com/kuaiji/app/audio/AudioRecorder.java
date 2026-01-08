package com.kuaiji.app.audio;

import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.util.Log;

import com.kuaiji.app.util.Constants;

import java.io.ByteArrayOutputStream;

/**
 * 录音核心类
 * 使用 AudioRecord 进行 PCM 录音
 */
public class AudioRecorder {

    private static final String TAG = "AudioRecorder";

    private AudioRecord audioRecord;
    private boolean isRecording = false;
    private boolean isPaused = false;
    private Thread recordingThread;
    private ByteArrayOutputStream pcmOutputStream;
    private int bufferSize;

    private AudioDataCallback callback;

    /**
     * 音频数据回调接口
     */
    public interface AudioDataCallback {
        void onAudioData(short[] data, int readSize, int amplitude);
    }

    public AudioRecorder() {
        // 计算最小缓冲区大小
        bufferSize = AudioRecord.getMinBufferSize(
                Constants.AUDIO_SAMPLE_RATE,
                Constants.AUDIO_CHANNEL_CONFIG,
                Constants.AUDIO_ENCODING
        );
        // 确保缓冲区足够大
        bufferSize = Math.max(bufferSize, 4096);
    }

    /**
     * 开始录音
     */
    public void start(AudioDataCallback callback) {
        if (isRecording) {
            Log.w(TAG, "Already recording");
            return;
        }

        this.callback = callback;
        pcmOutputStream = new ByteArrayOutputStream();

        try {
            audioRecord = new AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    Constants.AUDIO_SAMPLE_RATE,
                    Constants.AUDIO_CHANNEL_CONFIG,
                    Constants.AUDIO_ENCODING,
                    bufferSize
            );

            if (audioRecord.getState() != AudioRecord.STATE_INITIALIZED) {
                Log.e(TAG, "AudioRecord initialization failed");
                return;
            }

            isRecording = true;
            isPaused = false;

            recordingThread = new Thread(this::recordingLoop, "RecordingThread");
            recordingThread.start();

            Log.d(TAG, "Recording started");
        } catch (SecurityException e) {
            Log.e(TAG, "No permission to record audio", e);
        } catch (Exception e) {
            Log.e(TAG, "Failed to start recording", e);
        }
    }

    /**
     * 录音循环
     */
    private void recordingLoop() {
        short[] buffer = new short[bufferSize / 2];
        audioRecord.startRecording();

        while (isRecording) {
            if (!isPaused) {
                int readSize = audioRecord.read(buffer, 0, buffer.length);
                if (readSize > 0) {
                    // 将 short 数据转换为 byte 并保存
                    for (int i = 0; i < readSize; i++) {
                        pcmOutputStream.write(buffer[i] & 0xFF);
                        pcmOutputStream.write((buffer[i] >> 8) & 0xFF);
                    }

                    // 计算振幅
                    int amplitude = calculateAmplitude(buffer, readSize);

                    // 回调
                    if (callback != null) {
                        callback.onAudioData(buffer, readSize, amplitude);
                    }
                }
            } else {
                // 暂停状态，短暂休眠避免 CPU 占用
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * 计算振幅
     */
    private int calculateAmplitude(short[] buffer, int readSize) {
        long sum = 0;
        for (int i = 0; i < readSize; i++) {
            sum += Math.abs(buffer[i]);
        }
        return (int) (sum / readSize);
    }

    /**
     * 暂停录音
     */
    public void pause() {
        isPaused = true;
        Log.d(TAG, "Recording paused");
    }

    /**
     * 恢复录音
     */
    public void resume() {
        isPaused = false;
        Log.d(TAG, "Recording resumed");
    }

    /**
     * 停止录音
     */
    public void stop() {
        isRecording = false;

        if (recordingThread != null) {
            try {
                recordingThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            recordingThread = null;
        }

        if (audioRecord != null) {
            try {
                if (audioRecord.getState() == AudioRecord.STATE_INITIALIZED) {
                    audioRecord.stop();
                }
                audioRecord.release();
            } catch (Exception e) {
                Log.e(TAG, "Error stopping AudioRecord", e);
            }
            audioRecord = null;
        }

        Log.d(TAG, "Recording stopped");
    }

    /**
     * 获取 PCM 数据
     */
    public byte[] getPcmData() {
        if (pcmOutputStream != null) {
            return pcmOutputStream.toByteArray();
        }
        return new byte[0];
    }

    /**
     * 是否正在录音
     */
    public boolean isRecording() {
        return isRecording;
    }

    /**
     * 是否已暂停
     */
    public boolean isPaused() {
        return isPaused;
    }

    /**
     * 释放资源
     */
    public void release() {
        stop();
        if (pcmOutputStream != null) {
            try {
                pcmOutputStream.close();
            } catch (Exception e) {
                Log.e(TAG, "Error closing output stream", e);
            }
            pcmOutputStream = null;
        }
    }
}
