package com.kuaiji.app.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 偏好存储管理器
 */
public class PreferenceManager {

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * 保存 API Key
     */
    public void saveApiKey(String apiKey) {
        prefs.edit().putString(Constants.PREF_API_KEY, apiKey).apply();
    }

    /**
     * 获取 API Key
     */
    public String getApiKey() {
        return prefs.getString(Constants.PREF_API_KEY, "");
    }

    /**
     * 检查是否已配置 API Key
     */
    public boolean hasApiKey() {
        String apiKey = getApiKey();
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    /**
     * 清除 API Key
     */
    public void clearApiKey() {
        prefs.edit().remove(Constants.PREF_API_KEY).apply();
    }
}
