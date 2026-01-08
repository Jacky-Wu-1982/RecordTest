package com.kuaiji.app.parser;

import android.content.Context;
import android.net.Uri;

import com.kuaiji.app.util.Constants;
import com.kuaiji.app.util.FileUtils;

import java.io.File;
import java.io.InputStream;

/**
 * 文件解析器工厂
 */
public class FileParserFactory {

    /**
     * 根据文件类型获取解析器
     */
    public static FileParser getParser(String fileType) {
        if (fileType == null) {
            return null;
        }

        switch (fileType) {
            case Constants.FILE_TYPE_TXT:
                return new TxtParser();
            case Constants.FILE_TYPE_WORD:
                return new WordParser();
            case Constants.FILE_TYPE_PDF:
                return new PdfParser();
            default:
                return null;
        }
    }

    /**
     * 根据文件名获取解析器
     */
    public static FileParser getParserByFileName(String fileName) {
        String fileType = FileUtils.getFileType(fileName);
        return getParser(fileType);
    }

    /**
     * 从 Uri 解析文件内容
     */
    public static String parseFromUri(Context context, Uri uri, String fileName) throws Exception {
        String fileType = FileUtils.getFileType(fileName);
        FileParser parser = getParser(fileType);

        if (parser == null) {
            throw new Exception("不支持的文件格式");
        }

        try (InputStream inputStream = context.getContentResolver().openInputStream(uri)) {
            if (inputStream == null) {
                throw new Exception("无法打开文件");
            }
            return parser.parseStream(inputStream);
        }
    }

    /**
     * 从文件解析内容
     */
    public static String parseFromFile(File file) throws Exception {
        String fileType = FileUtils.getFileType(file.getName());
        FileParser parser = getParser(fileType);

        if (parser == null) {
            throw new Exception("不支持的文件格式");
        }

        return parser.parseFile(file);
    }
}
