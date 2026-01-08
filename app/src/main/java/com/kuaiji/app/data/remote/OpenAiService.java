package com.kuaiji.app.data.remote;

import com.kuaiji.app.data.remote.dto.ChatRequest;
import com.kuaiji.app.data.remote.dto.ChatResponse;
import com.kuaiji.app.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * OpenAI API 服务封装
 */
public class OpenAiService {

    private final OpenAiApi api;
    private final String apiKey;

    public OpenAiService(String apiKey) {
        this.apiKey = apiKey;

        // 日志拦截器
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // OkHttp 客户端
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .build();

        // Retrofit 实例
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.OPENAI_BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(OpenAiApi.class);
    }

    /**
     * 生成文本总结
     */
    public void summarize(String text, SummaryCallback callback) {
        // 构建消息
        List<ChatRequest.Message> messages = new ArrayList<>();
        messages.add(new ChatRequest.Message("system", "你是一个专业的文档总结助手，擅长提取关键信息并以清晰的要点形式呈现。"));
        messages.add(new ChatRequest.Message("user", Constants.SUMMARY_PROMPT + text));

        // 构建请求
        ChatRequest request = new ChatRequest(
                Constants.OPENAI_MODEL,
                messages,
                Constants.OPENAI_MAX_TOKENS
        );

        // 发送请求
        api.createChatCompletion("Bearer " + apiKey, request)
                .enqueue(new Callback<ChatResponse>() {
                    @Override
                    public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            ChatResponse body = response.body();
                            if (body.hasError()) {
                                callback.onError(body.getErrorMessage());
                            } else {
                                String content = body.getContent();
                                if (content != null && !content.isEmpty()) {
                                    callback.onSuccess(content);
                                } else {
                                    callback.onError("返回内容为空");
                                }
                            }
                        } else {
                            String errorMsg = "API 调用失败";
                            try {
                                if (response.errorBody() != null) {
                                    errorMsg = response.errorBody().string();
                                }
                            } catch (Exception e) {
                                // ignore
                            }
                            callback.onError(errorMsg);
                        }
                    }

                    @Override
                    public void onFailure(Call<ChatResponse> call, Throwable t) {
                        callback.onError("网络请求失败: " + t.getMessage());
                    }
                });
    }

    /**
     * 同步方式生成总结（用于后台线程）
     */
    public String summarizeSync(String text) throws Exception {
        // 构建消息
        List<ChatRequest.Message> messages = new ArrayList<>();
        messages.add(new ChatRequest.Message("system", "你是一个专业的文档总结助手，擅长提取关键信息并以清晰的要点形式呈现。"));
        messages.add(new ChatRequest.Message("user", Constants.SUMMARY_PROMPT + text));

        // 构建请求
        ChatRequest request = new ChatRequest(
                Constants.OPENAI_MODEL,
                messages,
                Constants.OPENAI_MAX_TOKENS
        );

        // 同步执行
        Response<ChatResponse> response = api.createChatCompletion("Bearer " + apiKey, request).execute();

        if (response.isSuccessful() && response.body() != null) {
            ChatResponse body = response.body();
            if (body.hasError()) {
                throw new Exception(body.getErrorMessage());
            }
            String content = body.getContent();
            if (content != null && !content.isEmpty()) {
                return content;
            } else {
                throw new Exception("返回内容为空");
            }
        } else {
            String errorMsg = "API 调用失败";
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
    public interface SummaryCallback {
        void onSuccess(String summary);
        void onError(String error);
    }
}
