package com.kuaiji.app.data.remote;

import com.kuaiji.app.data.remote.dto.TranscriptionResponse;
import com.kuaiji.app.util.Constants;

import java.io.File;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * 语音转文字服务封装
 */
public class TranscriptionService {

    private final TranscriptionApi api;

    public TranscriptionService() {
        // 日志拦截器
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // OkHttp 客户端 - 音频上传需要更长的超时时间
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(180, TimeUnit.SECONDS)   // 转录可能需要较长时间
                .writeTimeout(120, TimeUnit.SECONDS)  // 上传大文件需要较长时间
                .addInterceptor(loggingInterceptor)
                .build();

        // Retrofit 实例
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.OPENAI_BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(TranscriptionApi.class);
    }

    /**
     * 同步方式转录音频文件（用于后台线程）
     *
     * @param filePath 音频文件路径
     * @return 转录文字
     * @throws Exception 转录失败时抛出异常
     */
    public String transcribeSync(String filePath) throws Exception {
        File audioFile = new File(filePath);
        if (!audioFile.exists()) {
            throw new Exception("音频文件不存在: " + filePath);
        }

        // 创建文件请求体
        RequestBody fileBody = RequestBody.create(
                MediaType.parse("audio/wav"),
                audioFile
        );

        // 创建 multipart 文件部分
        MultipartBody.Part filePart = MultipartBody.Part.createFormData(
                "file",
                audioFile.getName(),
                fileBody
        );

        // 创建模型参数
        RequestBody modelBody = RequestBody.create(
                MediaType.parse("text/plain"),
                Constants.TRANSCRIPTION_MODEL
        );

        // 执行同步请求
        Response<TranscriptionResponse> response = api.transcribe(
                "Bearer " + Constants.SILICONFLOW_API_KEY,
                filePart,
                modelBody
        ).execute();

        if (response.isSuccessful() && response.body() != null) {
            TranscriptionResponse body = response.body();
            if (body.hasError()) {
                throw new Exception(body.getErrorMessage());
            }
            String text = body.getText();
            if (text == null || text.isEmpty()) {
                throw new Exception("转录结果为空");
            }
            return text;
        } else {
            String errorMsg = "语音转文字 API 调用失败";
            try {
                if (response.errorBody() != null) {
                    errorMsg = response.errorBody().string();
                }
            } catch (Exception e) {
                // ignore
            }
            throw new Exception(errorMsg);
        }
    }

    /**
     * 回调接口
     */
    public interface TranscriptionCallback {
        void onSuccess(String text);
        void onError(String error);
    }
}
