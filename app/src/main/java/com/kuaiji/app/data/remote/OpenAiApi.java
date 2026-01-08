package com.kuaiji.app.data.remote;

import com.kuaiji.app.data.remote.dto.ChatRequest;
import com.kuaiji.app.data.remote.dto.ChatResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * OpenAI API 接口
 */
public interface OpenAiApi {

    /**
     * 发送聊天请求
     */
    @POST("v1/chat/completions")
    Call<ChatResponse> createChatCompletion(
            @Header("Authorization") String authorization,
            @Body ChatRequest request
    );
}
