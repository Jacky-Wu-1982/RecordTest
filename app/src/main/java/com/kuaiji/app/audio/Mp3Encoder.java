package com.kuaiji.app.audio;

import android.util.Log;

import com.kuaiji.app.util.Constants;

import java.io.File;
import java.io.FileOutputStream;

/**
 * WAV 编码器
 * 将 PCM 数据保存为 WAV 格式文件
 * （由于 Android 平台 MP3 编码库兼容性问题，改用 WAV 格式）
 */
public class Mp3Encoder {

    private static final String TAG = "WavEncoder";

    /**
     * 编码回调接口
     */
    public interface EncoderCallback {
        void onSuccess(String outputPath, long fileSize);
        void onError(String error);
        void onProgress(int progress);
    }

    /**
     * 将 PCM 数据编码为 WAV 文件
     *
     * @param pcmData    PCM 数据
     * @param outputPath 输出文件路径
     * @param callback   回调
     */
    public void encode(byte[] pcmData, String outputPath, EncoderCallback callback) {
        new Thread(() -> {
            try {
                long fileSize = encodeSync(pcmData, outputPath);
                if (fileSize > 0) {
                    callback.onSuccess(outputPath, fileSize);
                } else {
                    callback.onError("编码失败");
                }
            } catch (Exception e) {
                Log.e(TAG, "WAV encoding failed", e);
                callback.onError(e.getMessage());
            }
        }, "WavEncoderThread").start();
    }

    /**
     * 同步编码 PCM 数据为 WAV 文件
     *
     * @param pcmData    PCM 数据
     * @param outputPath 输出文件路径
     * @return 文件大小，失败返回 -1
     */
    public long encodeSync(byte[] pcmData, String outputPath) {
        try {
            Log.d(TAG, "Starting WAV encoding, PCM size: " + pcmData.length);

            // 确保输出目录存在
            File outputFile = new File(outputPath);
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            // 音频参数
            int sampleRate = Constants.AUDIO_SAMPLE_RATE;
            int channels = Constants.AUDIO_CHANNELS;
            int bitsPerSample = Constants.AUDIO_BIT_DEPTH;

            FileOutputStream fos = new FileOutputStream(outputPath);

            // 写入 WAV 文件头
            writeWavHeader(fos, pcmData.length, sampleRate, channels, bitsPerSample);

            // 写入 PCM 数据
            fos.write(pcmData);
            fos.close();

            long fileSize = outputFile.length();
            Log.d(TAG, "WAV file created: " + outputPath + ", size: " + fileSize);

            return fileSize;

        } catch (Exception e) {
            Log.e(TAG, "Sync WAV encoding failed", e);
            return -1;
        }
    }

    /**
     * 写入 WAV 文件头
     * WAV 格式: RIFF header + fmt chunk + data chunk
     */
    private void writeWavHeader(FileOutputStream fos, int pcmDataLength,
                                int sampleRate, int channels, int bitsPerSample) throws Exception {
        int byteRate = sampleRate * channels * bitsPerSample / 8;
        int blockAlign = channels * bitsPerSample / 8;

        // WAV 文件头共 44 字节
        byte[] header = new byte[44];

        // RIFF chunk descriptor
        header[0] = 'R';  // ChunkID
        header[1] = 'I';
        header[2] = 'F';
        header[3] = 'F';

        // ChunkSize = 36 + SubChunk2Size (PCM data size)
        int chunkSize = 36 + pcmDataLength;
        header[4] = (byte) (chunkSize & 0xff);
        header[5] = (byte) ((chunkSize >> 8) & 0xff);
        header[6] = (byte) ((chunkSize >> 16) & 0xff);
        header[7] = (byte) ((chunkSize >> 24) & 0xff);

        header[8] = 'W';  // Format
        header[9] = 'A';
        header[10] = 'V';
        header[11] = 'E';

        // fmt sub-chunk
        header[12] = 'f';  // Subchunk1ID
        header[13] = 'm';
        header[14] = 't';
        header[15] = ' ';

        header[16] = 16;  // Subchunk1Size (16 for PCM)
        header[17] = 0;
        header[18] = 0;
        header[19] = 0;

        header[20] = 1;  // AudioFormat (1 = PCM)
        header[21] = 0;

        header[22] = (byte) channels;  // NumChannels
        header[23] = 0;

        // SampleRate
        header[24] = (byte) (sampleRate & 0xff);
        header[25] = (byte) ((sampleRate >> 8) & 0xff);
        header[26] = (byte) ((sampleRate >> 16) & 0xff);
        header[27] = (byte) ((sampleRate >> 24) & 0xff);

        // ByteRate
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[31] = (byte) ((byteRate >> 24) & 0xff);

        header[32] = (byte) blockAlign;  // BlockAlign
        header[33] = 0;

        header[34] = (byte) bitsPerSample;  // BitsPerSample
        header[35] = 0;

        // data sub-chunk
        header[36] = 'd';  // Subchunk2ID
        header[37] = 'a';
        header[38] = 't';
        header[39] = 'a';

        // Subchunk2Size (PCM data size)
        header[40] = (byte) (pcmDataLength & 0xff);
        header[41] = (byte) ((pcmDataLength >> 8) & 0xff);
        header[42] = (byte) ((pcmDataLength >> 16) & 0xff);
        header[43] = (byte) ((pcmDataLength >> 24) & 0xff);

        fos.write(header);
    }
}
