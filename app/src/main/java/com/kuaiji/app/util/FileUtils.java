package com.kuaiji.app.util;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 文件工具类
 */
public class FileUtils {

    /**
     * 从 Uri 获取文件名
     */
    public static String getFileName(Context context, Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index >= 0) {
                        result = cursor.getString(index);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            if (result != null) {
                int cut = result.lastIndexOf('/');
                if (cut != -1) {
                    result = result.substring(cut + 1);
                }
            }
        }
        return result != null ? result : "未知文件";
    }

    /**
     * 获取文件扩展名
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot >= 0) {
            return fileName.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }

    /**
     * 根据扩展名获取文件类型
     */
    public static String getFileType(String fileName) {
        String ext = getFileExtension(fileName);
        switch (ext) {
            case "txt":
                return Constants.FILE_TYPE_TXT;
            case "doc":
            case "docx":
                return Constants.FILE_TYPE_WORD;
            case "pdf":
                return Constants.FILE_TYPE_PDF;
            default:
                return null;
        }
    }

    /**
     * 从 Uri 复制文件到缓存目录
     */
    public static File copyToCache(Context context, Uri uri, String fileName) throws Exception {
        File cacheDir = new File(context.getCacheDir(), "documents");
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }

        File destFile = new File(cacheDir, fileName);

        try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
             OutputStream outputStream = new FileOutputStream(destFile)) {

            if (inputStream == null) {
                throw new Exception("无法打开文件");
            }

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }

        return destFile;
    }

    /**
     * 获取 MIME 类型过滤器
     */
    public static String[] getSupportedMimeTypes() {
        return new String[]{
                "text/plain",                                                    // TXT
                "application/msword",                                            // DOC
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", // DOCX
                "application/pdf"                                                // PDF
        };
    }

    /**
     * 检查文件类型是否支持
     */
    public static boolean isSupportedFile(String fileName) {
        String type = getFileType(fileName);
        return type != null;
    }
}
