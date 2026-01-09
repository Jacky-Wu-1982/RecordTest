package com.kuaiji.app.data.remote;

import com.kuaiji.app.data.remote.dto.TranscriptionResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

/**
 * 语音转文字 API 接口
 */
public interface TranscriptionApi {

    @Multipart
    @POST("v1/audio/transcriptions")
    Call<TranscriptionResponse> transcribe(
            @Header("Authorization") String authorization,
            @Part MultipartBody.Part file,
            @Part("model") RequestBody model
    );
}
