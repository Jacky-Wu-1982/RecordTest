package com.kuaiji.app;

import android.app.Application;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;

/**
 * 快记应用入口
 */
public class KuaijiApplication extends Application {

    private static KuaijiApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // 初始化 PDFBox
        PDFBoxResourceLoader.init(getApplicationContext());
    }

    public static KuaijiApplication getInstance() {
        return instance;
    }
}
