package com.resumeagent;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;

public class HtmlToPdf {

    public static void convertSinglePage(String htmlPath, String pdfPath) throws Exception {
        for (int scale = 90; scale >= 60; scale -= 1) {
            String scaledHtml = adjustFontScale(htmlPath, scale);
            String tempHtml = "temp_resume.html";
            Files.writeString(Paths.get(tempHtml), scaledHtml, StandardCharsets.UTF_8);

            convert(tempHtml, pdfPath);

            try (PDDocument doc = Loader.loadPDF(new File(pdfPath))) {
                if (doc.getNumberOfPages() == 1) {
                    System.out.println("Single Page Successful: " + scale + "%");
                    Files.delete(Paths.get(tempHtml));
                    return;
                }
                System.out.println("It is still " + doc.getNumberOfPages() + " pages, continue shrinking, the scale is " + scale);
            }
            Files.delete(Paths.get(tempHtml));
        }
        System.out.println("Already minimized, stop.");
    }

    public static void convert(String htmlPath, String pdfPath) throws Exception {
        String chromePath = findChromePath();
        ProcessBuilder pb = new ProcessBuilder(
            chromePath,
            "--headless=new",
            "--no-sandbox",
            "--disable-gpu",
            "--no-pdf-header-footer",
            "--print-to-pdf=" + Paths.get(pdfPath).toAbsolutePath(),
            Paths.get(htmlPath).toAbsolutePath().toString()
        );
        pb.redirectErrorStream(true);
        Process process = pb.start();
        process.waitFor();
    }

    private static String adjustFontScale(String htmlPath, int scale) throws IOException {
        String html = Files.readString(Paths.get(htmlPath));
        double ratio = scale / 100.0;
        String overrideStyle = String.format("""
                <style>
                  body         { font-size: %.1fpt !important; padding: %dpx 48px !important; }
                  ul li        { font-size: %.1fpt !important; line-height: %.2f !important; margin-bottom: 0px !important; }
                  .plain-bullets li { font-size: %.1fpt !important; line-height: %.2f !important; }
                  .section     { margin-top: %dpx !important; }
                  .entry       { margin-bottom: %dpx !important; }
                  .section-title { margin-bottom: 3px !important; padding-bottom: 1px !important; }
                </style>
                """,
                11.0 * ratio, (int)(36 * ratio),
                11.0 * ratio, 1.45 * ratio,
                11.0 * ratio, 1.45 * ratio,
                (int)(10 * ratio), (int)(4 * ratio)
        );
        return html.replace("</head>", overrideStyle + "</head>");
    }

    private static String findChromePath() {
        String[] candidates = {
            "C:/Program Files/Google/Chrome/Application/chrome.exe",
            "C:/Program Files (x86)/Google/Chrome/Application/chrome.exe",
            System.getenv("LOCALAPPDATA") + "/Google/Chrome/Application/chrome.exe"
        };
        for (String path : candidates) {
            if (path != null && new java.io.File(path).exists()) {
                return path;
            }
        }
        throw new RuntimeException("Chrome not found");
    }
}


