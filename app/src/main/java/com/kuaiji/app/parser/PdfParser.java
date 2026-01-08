package com.kuaiji.app.parser;

import com.kuaiji.app.util.Constants;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 * PDF 文档解析器
 */
public class PdfParser implements FileParser {

    @Override
    public String parseFile(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file)) {
            return parseStream(fis);
        }
    }

    @Override
    public String parseStream(InputStream inputStream) throws Exception {
        StringBuilder content = new StringBuilder();

        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);

            String text = stripper.getText(document);
            if (text != null) {
                content.append(text);
            }
        }

        String result = content.toString().trim();
        if (result.isEmpty()) {
            throw new Exception("PDF 内容为空或无法解析");
        }

        return result;
    }

    @Override
    public String getSupportedType() {
        return Constants.FILE_TYPE_PDF;
    }
}
