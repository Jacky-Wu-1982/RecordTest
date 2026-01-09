package com.kuaiji.app.data.remote.dto;

/**
 * 语音转文字 API 响应
 */
public class TranscriptionResponse {

    private String text;
    private Error error;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean hasError() {
        return error != null;
    }

    public String getErrorMessage() {
        if (error != null) {
            return error.message;
        }
        return null;
    }

    public static class Error {
        String message;
        String type;
        String code;
    }
}
