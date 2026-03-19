package com.resumeagent;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 根据 JD 自动生成定制化 Cover Letter。
 *
 * 两种使用方式：
 *   1. generate()           — 独立使用，自己调用 AI 生成字段
 *   2. generateFromFields() — 配合 GptClient 使用，直接传入已有字段，零额外 API 调用
 *
 * 占位符说明：
 *   {{DATE}}                 — 今天日期，自动生成，不经过 AI
 *   {{COMPANY_NAME}}         — 公司全称（含部门），如 "Google, YouTube Team"
 *   {{COMPANY_ADDRESS}}      — 公司地址
 *   {{RECRUITER_NAME}}       — 招聘官称呼，如 "Hiring Manager" 或具体姓名
 *   {{SHORT_COMPANY_NAME}}   — 公司简称，如 "Google"
 *   {{OPENING_PARAGRAPH}}    — 开头段：说明应聘职位
 *   {{BACKGROUND_PARAGRAPH}} — 第二段：介绍自身背景
 *   {{BULLET_POINTS}}        — 3-4 条技能亮点，每条以 "• " 开头
 *   {{CLOSING_PARAGRAPH}}    — 结尾段：期待面试
 */
public class CoverLetterGenerator {

    private static final String MODEL   = "gpt-4o";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final String apiKey;
    private final String baseUrl;
    private final OkHttpClient http;
    private final Gson gson;

    public CoverLetterGenerator(String apiKey, String baseUrl) {
        this.apiKey  = apiKey;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        this.http    = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60,  TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    // =========================================================================
    // 方式二：配合 GptClient 使用，直接传入已有字段，零额外 API 调用
    // =========================================================================

    public void generateFromFields(JsonObject fields, String outputPath) throws Exception {
        System.out.println("\nGenerating Cover Letter from existing fields...");

        // 生成 txt
        String txtTemplate = loadTemplate("coverLetter_template.txt");
        String txtResult   = fillTemplate(txtTemplate, fields);
        Files.writeString(Paths.get(outputPath), txtResult, StandardCharsets.UTF_8);
        System.out.println("Cover Letter txt generated: " + outputPath);

        // 生成 HTML
        String htmlTemplate = loadTemplate("coverLetter_template.html");
        String htmlResult   = fillTemplate(htmlTemplate, fields);
        String htmlPath     = outputPath.replace(".txt", ".html");
        Files.writeString(Paths.get(htmlPath), htmlResult, StandardCharsets.UTF_8);
        System.out.println("Cover Letter html generated: " + htmlPath);

        // 转 PDF
        String pdfPath = outputPath.replace(".txt", ".pdf");
        convertToPdf(htmlPath, pdfPath);
        System.out.println("Cover Letter pdf generated: " + pdfPath);
    }

    // =========================================================================
    // 调用 AI，返回所有占位符对应的值（仅 generate() 使用）
    // =========================================================================
    private JsonObject callAI(String jdText, String resumeText) throws IOException {

        String jdTrunc     = jdText.length()    > 2000 ? jdText.substring(0, 2000)    : jdText;
        String resumeTrunc = resumeText.length() > 2000 ? resumeText.substring(0, 2000) : resumeText;

        String prompt = String.format("""
                You are a professional cover letter writer.
                Based on the Job Description and Resume below, generate content to fill a cover letter template.

                === Resume ===
                %s

                === Job Description ===
                %s

                Return ONLY a JSON object with these exact keys. No markdown, no explanation:
                {
                  "COMPANY_NAME":          "Full company name and department, e.g. Google, YouTube Team",
                  "COMPANY_ADDRESS":       "Company address, if unknown use the city from JD or leave as N/A",
                  "RECRUITER_NAME":        "Use recruiter name from JD if available, otherwise Hiring Manager",
                  "SHORT_COMPANY_NAME":    "Short company name only, e.g. Google",
                  "OPENING_PARAGRAPH":     "One sentence: state the position being applied for and where you found it.",
                  "BACKGROUND_PARAGRAPH":  "2-3 sentences: introduce candidate background relevant to this JD. Mention Master's degree at UCI.",
                  "BULLET_POINTS":         "3-4 bullet points starting with • , each highlighting a skill or experience that directly matches the JD requirements.",
                  "CLOSING_PARAGRAPH":     "One sentence: express enthusiasm and look forward to discussing the role."
                }
                """, resumeTrunc, jdTrunc);

        JsonObject body = new JsonObject();
        body.addProperty("model", MODEL);
        body.addProperty("max_tokens", 1000);

        JsonArray messages = new JsonArray();

        JsonObject sys = new JsonObject();
        sys.addProperty("role", "system");
        sys.addProperty("content",
                "You are a professional cover letter writer. " +
                "Return only valid JSON. No markdown, no code blocks, no explanation.");
        messages.add(sys);

        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty("content", prompt);
        messages.add(user);

        body.add("messages", messages);

        Request request = new Request.Builder()
                .url(baseUrl + "chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(gson.toJson(body), JSON))
                .build();

        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String err = response.body() != null
                        ? new String(response.body().bytes(), StandardCharsets.UTF_8) : "(empty)";
                throw new IOException("API request failed " + response.code() + ": " + err);
            }
            String raw = new String(response.body().bytes(), StandardCharsets.UTF_8);
            String content = JsonParser.parseString(raw)
                    .getAsJsonObject()
                    .getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

            // 清理可能的 markdown 代码块
            content = content.replaceAll("```json", "").replaceAll("```", "").trim();
            return JsonParser.parseString(content).getAsJsonObject();
        }
    }

    private void convertToPdf(String htmlPath, String pdfPath) throws Exception {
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
        pb.start().waitFor();
    }

    private String findChromePath() {
        String[] candidates = {
            "C:/Program Files/Google/Chrome/Application/chrome.exe",
            "C:/Program Files (x86)/Google/Chrome/Application/chrome.exe",
            System.getenv("LOCALAPPDATA") + "/Google/Chrome/Application/chrome.exe"
        };
        for (String path : candidates) {
            if (path != null && new java.io.File(path).exists()) return path;
        }
        throw new RuntimeException("未找到 Chrome");
    }

    // 重载 loadTemplate，支持指定文件名
    private String loadTemplate(String fileName) throws IOException {
        InputStream is = getClass().getResourceAsStream("/" + fileName);
        if (is != null) return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        return Files.readString(Paths.get("resource/" + fileName), StandardCharsets.UTF_8);
    }

    // =========================================================================
    // 替换占位符
    // =========================================================================
    private String fillTemplate(String template, JsonObject fields) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy"));

        // BULLET_POINTS 单独处理：数组 → 每行一条
        String bulletPoints = "";
        if (fields.get("BULLET_POINTS").isJsonArray()) {
            StringBuilder sb = new StringBuilder();
            for (var el : fields.getAsJsonArray("BULLET_POINTS")) {
                sb.append("<p>").append(el.getAsString()).append("</p>");
            }
            bulletPoints = sb.toString();
        } else {
            // 字符串格式：按换行符分割再包 <p>
            String[] lines = fields.get("BULLET_POINTS").getAsString().split("\n");
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                if (!line.isBlank()) {
                    sb.append("<p>").append(line.trim()).append("</p>");
                }
            }
            bulletPoints = sb.toString();
        }

        return template
                .replace("{{DATE}}",                 date)
                .replace("{{COMPANY_NAME}}",          getField(fields, "COMPANY_NAME"))
                .replace("{{COMPANY_ADDRESS}}",       getField(fields, "COMPANY_ADDRESS"))
                .replace("{{RECRUITER_NAME}}",        getField(fields, "RECRUITER_NAME"))
                .replace("{{SHORT_COMPANY_NAME}}",    getField(fields, "SHORT_COMPANY_NAME"))
                .replace("{{OPENING_PARAGRAPH}}",     getField(fields, "OPENING_PARAGRAPH"))
                .replace("{{BACKGROUND_PARAGRAPH}}",  getField(fields, "BACKGROUND_PARAGRAPH"))
                .replace("{{BULLET_POINTS}}",         bulletPoints)   // 用单独处理的结果
                .replace("{{CLOSING_PARAGRAPH}}",     getField(fields, "CLOSING_PARAGRAPH"));
    }

    private String getField(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull()
                ? obj.get(key).getAsString() : "";
    }
}