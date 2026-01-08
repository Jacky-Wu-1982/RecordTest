package com.kuaiji.app.parser;

import java.io.File;
import java.io.InputStream;

/**
 * 文件解析器接口
 */
public interface FileParser {

    /**
     * 从文件解析文本
     */
    String parseFile(File file) throws Exception;

    /**
     * 从输入流解析文本
     */
    String parseStream(InputStream inputStream) throws Exception;

    /**
     * 获取支持的文件类型
     */
    String getSupportedType();
}
