package com.kuaiji.app.parser;

import com.kuaiji.app.util.Constants;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * TXT 文本文件解析器
 */
public class TxtParser implements FileParser {

    @Override
    public String parseFile(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file)) {
            return parseStream(fis);
        }
    }

    @Override
    public String parseStream(InputStream inputStream) throws Exception {
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }

        String result = content.toString().trim();
        if (result.isEmpty()) {
            throw new Exception("文件内容为空");
        }

        return result;
    }

    @Override
    public String getSupportedType() {
        return Constants.FILE_TYPE_TXT;
    }
}
