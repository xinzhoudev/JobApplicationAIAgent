package com.resumeagent;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/**
 * 从 PDF 文件中提取文本
 */
public class ResumeReader {

    public static String extractText(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("文件不存在: " + filePath);
        }

        // 支持 txt 和 pdf 两种格式
        if (filePath.toLowerCase().endsWith(".txt")) {
            System.out.println("Reading resume now: " + file.getName());
            String text = Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);
            System.out.printf("Read successfully, %d chars %n", text.length());
            return text;

        } else if (filePath.toLowerCase().endsWith(".pdf")) {
            System.out.println("Reading resume now: " + file.getName());
            try (PDDocument doc = Loader.loadPDF(file)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(doc);
                System.out.printf("Read successfully, %d chars %n", text.length());
                return text;
            }

        } else {
            throw new IllegalArgumentException("only support .txt or .pdf format");
        }
    }
}
