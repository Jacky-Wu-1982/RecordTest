package com.kuaiji.app.util;

import android.media.AudioFormat;

/**
 * 常量定义
 */
public class Constants {

    // SharedPreferences
    public static final String PREF_NAME = "kuaiji_prefs";
    public static final String PREF_API_KEY = "openai_api_key";

    // 硅基流动 API (SiliconFlow)
    public static final String OPENAI_BASE_URL = "https://api.siliconflow.cn/";
    public static final String OPENAI_MODEL = "deepseek-ai/DeepSeek-V3.2-Exp";
    public static final String SILICONFLOW_API_KEY = "sk-eohqurigzurxresmeybdsgrhgzphebnnbocgwqckhbazgbnl";
    public static final int OPENAI_MAX_TOKENS = 4096;

    // 文件类型
    public static final String FILE_TYPE_TXT = "FILE_TXT";
    public static final String FILE_TYPE_WORD = "FILE_WORD";
    public static final String FILE_TYPE_PDF = "FILE_PDF";
    public static final String FILE_TYPE_AUDIO = "FILE_AUDIO";

    // 记录状态
    public static final String STATUS_PARSING = "PARSING";
    public static final String STATUS_SUMMARIZING = "SUMMARIZING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    // 录音状态
    public static final String STATUS_RECORDING = "RECORDING";
    public static final String STATUS_ENCODING = "ENCODING";

    // 录音总结状态
    public static final String STATUS_TRANSCRIBING = "TRANSCRIBING";
    public static final String STATUS_SUMMARY_COMPLETED = "SUMMARY_COMPLETED";
    public static final String STATUS_SUMMARY_FAILED = "SUMMARY_FAILED";

    // 语音转文字模型
    public static final String TRANSCRIPTION_MODEL = "FunAudioLLM/SenseVoiceSmall";

    // Intent 额外数据
    public static final String EXTRA_RECORD_ID = "record_id";
    public static final String EXTRA_AUDIO_ID = "audio_id";

    // 文本处理
    public static final int MAX_TEXT_LENGTH = 10000; // 单次发送最大文本长度

    // 总结 Prompt
    public static final String SUMMARY_PROMPT = "请对以下文本进行总结，以要点列表的形式输出，每个要点简洁明了：\n\n";

    // 录音规格
    public static final int AUDIO_SAMPLE_RATE = 16000;      // 16kHz
    public static final int AUDIO_BIT_DEPTH = 16;           // 16bit
    public static final int AUDIO_CHANNELS = 1;             // 单声道
    public static final int AUDIO_CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO;
    public static final int AUDIO_ENCODING = AudioFormat.ENCODING_PCM_16BIT;
    public static final long MAX_RECORD_DURATION = 10 * 60 * 1000;  // 10分钟

    // 通知
    public static final String CHANNEL_RECORDING = "recording_channel";
    public static final int NOTIFICATION_RECORDING = 1001;

    private Constants() {
        // 防止实例化
    }
}
