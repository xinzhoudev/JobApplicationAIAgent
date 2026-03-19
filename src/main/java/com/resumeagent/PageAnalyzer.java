package com.resumeagent;
 
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
 
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.TimeUnit;
 
/**
 * 用 AI 分析招聘页面表单结构，返回填写指令列表。
 *
 * 策略：
 *   1. 默认提取精简 HTML（快、省 token）
 *   2. 检测到验证码 / 表单内容太少 → 补截图（Vision）
 */
public class PageAnalyzer {
 
    private static final String MODEL_TEXT   = "gpt-4o";
    private static final String MODEL_VISION = "gpt-4o";
    private static final MediaType JSON_TYPE = MediaType.get("application/json; charset=utf-8");
 
    private final String apiKey;
    private final String baseUrl;
    private final OkHttpClient http;
    private final Gson gson;
 
    // 候选人信息（用于告诉 AI 填什么值）
    private final CandidateInfo candidate;
 
    public PageAnalyzer(String apiKey, String baseUrl, CandidateInfo candidate) {
        this.apiKey    = apiKey;
        this.baseUrl   = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        this.candidate = candidate;
        this.http      = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60,  TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }
 
    // =========================================================================
    // 主入口：分析当前页面，返回操作指令列表
    // =========================================================================
 
    /**
     * @param driver     已打开投递页面的 WebDriver
     * @param resumePath 本地 PDF 简历路径（用于 upload 指令）
     * @return 操作指令列表
     */
    public List<FormAction> analyze(WebDriver driver, String resumePath) throws Exception {
 
        // 等待页面基本加载完成
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);
 
        String pageSource = driver.getPageSource();
 
        // 判断是否需要截图
        boolean needScreenshot = needsVision(pageSource);
 
        String aiResponse;
        if (needScreenshot) {
            System.out.println("[PageAnalyzer] 检测到动态内容/验证码，使用截图模式...");
            String base64 = takeScreenshot(driver);
            aiResponse = callVision(base64, resumePath);
        } else {
            System.out.println("[PageAnalyzer] 使用 HTML 源码模式...");
            String formHtml = extractFormHtml(driver);
            aiResponse = callHtml(formHtml, resumePath);
        }
 
        return parseActions(aiResponse);
    }
 
    // =========================================================================
    // 判断是否需要切换到截图模式
    // =========================================================================
    private boolean needsVision(String pageSource) {
        String lower = pageSource.toLowerCase();
        // 验证码、反爬、或者表单内容太少（可能还没渲染完）
        return lower.contains("captcha")
            || lower.contains("recaptcha")
            || lower.contains("robot")
            || lower.contains("hcaptcha")
            || extractFormFields(pageSource).length() < 100;
    }
 
    // =========================================================================
    // 提取表单相关 HTML（只保留 input/select/textarea/button，减少 token）
    // =========================================================================
    private String extractFormHtml(WebDriver driver) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        String script = """
                const tags = ['form', 'input', 'textarea', 'select', 'button', 'label',
                               '[role="textbox"]', '[role="combobox"]', '[role="button"]'];
                const seen = new Set();
                const results = [];
                for (const tag of tags) {
                    for (const el of document.querySelectorAll(tag)) {
                        if (!seen.has(el)) {
                            seen.add(el);
                            results.push(el.outerHTML);
                        }
                    }
                }
                return results.join('\\n');
                """;
        Object result = js.executeScript(script);
        return result != null ? result.toString() : "";
    }
 
    private String extractFormFields(String html) {
        // 简单判断：看 input/textarea 出现次数
        int count = 0;
        int idx = 0;
        while ((idx = html.indexOf("<input", idx)) != -1) { count++; idx++; }
        return count > 2 ? html.substring(0, Math.min(html.length(), 500)) : "";
    }
 
    // =========================================================================
    // 截图
    // =========================================================================
    private String takeScreenshot(WebDriver driver) throws IOException {
        File shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        byte[] bytes = Files.readAllBytes(shot.toPath());
        return Base64.getEncoder().encodeToString(bytes);
    }
 
    // =========================================================================
    // 调用 AI（HTML 模式）
    // =========================================================================
    private String callHtml(String formHtml, String resumePath) throws IOException {
        // 截断过长的 HTML，避免超出 token 限制
        if (formHtml.length() > 6000) {
            formHtml = formHtml.substring(0, 6000) + "\n...(truncated)";
        }
 
        String prompt = buildPrompt(resumePath) + "\n\n=== Page Form HTML ===\n" + formHtml;
        return callApi(MODEL_TEXT, prompt, null);
    }
 
    // =========================================================================
    // 调用 AI（Vision 截图模式）
    // =========================================================================
    private String callVision(String base64Image, String resumePath) throws IOException {
        String prompt = buildPrompt(resumePath);
 
        // 构造包含图片的消息
        JsonObject body = new JsonObject();
        body.addProperty("model", MODEL_VISION);
        body.addProperty("max_tokens", 1000);
 
        JsonArray messages = new JsonArray();
 
        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content",
                "You are a job application assistant. Analyze the page screenshot and return " +
                "only a valid JSON array of form actions. No explanation, no markdown.");
        messages.add(systemMsg);
 
        // user 消息：文字 + 图片
        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
 
        JsonArray contentArr = new JsonArray();
 
        JsonObject textPart = new JsonObject();
        textPart.addProperty("type", "text");
        textPart.addProperty("text", prompt);
        contentArr.add(textPart);
 
        JsonObject imagePart = new JsonObject();
        imagePart.addProperty("type", "image_url");
        JsonObject imageUrl = new JsonObject();
        imageUrl.addProperty("url", "data:image/png;base64," + base64Image);
        imagePart.add("image_url", imageUrl);
        contentArr.add(imagePart);
 
        userMsg.add("content", contentArr);
        messages.add(userMsg);
 
        body.add("messages", messages);
        return sendRequest(body);
    }
 
    // =========================================================================
    // Prompt 构造
    // =========================================================================
    private String buildPrompt(String resumePath) {
        return String.format("""
                Analyze this job application page and return a JSON array of actions to fill and submit the form.
 
                === Candidate Info ===
                Name:        %s
                Email:       %s
                Phone:       %s
                Location:    %s
                LinkedIn:    %s
                Resume PDF:  %s
                Cover Letter: %s
 
                === Instructions ===
                - Identify all visible form fields (text inputs, dropdowns, file uploads, checkboxes).
                - Map candidate info to the correct fields.
                - For resume upload fields, use action "upload" with the resume path as value.
                - For dropdowns, use action "select" with the visible option text as value.
                - Add a final "click" action for the submit button.
                - If you see a CAPTCHA or login wall, return a single action: {"action":"human","selector":"","value":"需要人工处理"}.
                - Skip fields you cannot confidently fill.
 
                Return ONLY a JSON array, no markdown, no explanation:
                [
                  {"action": "fill",   "selector": "#firstName", "value": "Xin"},
                  {"action": "fill",   "selector": "#email",     "value": "xin.zhou.dev@gmail.com"},
                  {"action": "select", "selector": "#country",   "value": "United States"},
                  {"action": "upload", "selector": "input[type='file']", "value": "%s"},
                  {"action": "click",  "selector": "#submitBtn", "value": ""}
                ]
                """,
                candidate.name,
                candidate.email,
                candidate.phone,
                candidate.location,
                candidate.linkedIn,
                resumePath,
                candidate.coverLetter,
                resumePath
        );
    }
 
    // =========================================================================
    // 解析 AI 返回的 JSON 指令列表
    // =========================================================================
    private List<FormAction> parseActions(String aiResponse) {
        // 清理可能的 markdown 代码块
        String cleaned = aiResponse
                .replaceAll("```json", "")
                .replaceAll("```", "")
                .trim();
 
        JsonArray arr = JsonParser.parseString(cleaned).getAsJsonArray();
        List<FormAction> actions = new ArrayList<>();
        for (int i = 0; i < arr.size(); i++) {
            JsonObject obj = arr.get(i).getAsJsonObject();
            actions.add(new FormAction(
                    obj.get("action").getAsString(),
                    obj.get("selector").getAsString(),
                    obj.get("value").getAsString()
            ));
        }
        System.out.printf("[PageAnalyzer] AI 返回 %d 个操作指令%n", actions.size());
        return actions;
    }
 
    // =========================================================================
    // 通用 API 调用
    // =========================================================================
    private String callApi(String model, String userPrompt, String systemPrompt) throws IOException {
        if (systemPrompt == null) {
            systemPrompt = "You are a job application assistant. Return only valid JSON. No markdown, no explanation.";
        }
 
        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        body.addProperty("max_tokens", 1000);
 
        JsonArray messages = new JsonArray();
 
        JsonObject sys = new JsonObject();
        sys.addProperty("role", "system");
        sys.addProperty("content", systemPrompt);
        messages.add(sys);
 
        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty("content", userPrompt);
        messages.add(user);
 
        body.add("messages", messages);
        return sendRequest(body);
    }
 
    private String sendRequest(JsonObject body) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(gson.toJson(body), JSON_TYPE))
                .build();
 
        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String err = response.body() != null
                        ? new String(response.body().bytes()) : "(empty)";
                throw new IOException("API 请求失败 " + response.code() + ": " + err);
            }
            String raw = new String(response.body().bytes());
            return JsonParser.parseString(raw)
                    .getAsJsonObject()
                    .getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();
        }
    }
}



