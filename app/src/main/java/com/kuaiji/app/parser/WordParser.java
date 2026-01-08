package com.kuaiji.app.parser;

import com.kuaiji.app.util.Constants;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

/**
 * Word 文档解析器 (支持 .docx 格式)
 */
public class WordParser implements FileParser {

    @Override
    public String parseFile(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file)) {
            return parseStream(fis);
        }
    }

    @Override
    public String parseStream(InputStream inputStream) throws Exception {
        StringBuilder content = new StringBuilder();

        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            List<XWPFParagraph> paragraphs = document.getParagraphs();

            for (XWPFParagraph paragraph : paragraphs) {
                String text = paragraph.getText();
                if (text != null && !text.trim().isEmpty()) {
                    content.append(text.trim()).append("\n\n");
                }
            }
        }

        String result = content.toString().trim();
        if (result.isEmpty()) {
            throw new Exception("文档内容为空");
        }

        return result;
    }

    @Override
    public String getSupportedType() {
        return Constants.FILE_TYPE_WORD;
    }
}
