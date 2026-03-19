package com.resumeagent;
 
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
 
import io.github.bonigarcia.wdm.WebDriverManager;
 
import java.time.Duration;
import java.util.List;
import java.util.Scanner;
 
/**
 * 控制浏览器执行 AI 生成的表单填写指令，完成自动投递。
 *
 * 主流程：
 *   1. 打开投递页面
 *   2. PageAnalyzer 分析页面 → 返回指令列表
 *   3. 逐条执行指令（fill / select / upload / click）
 *   4. 遇到 human 指令 → 暂停等待人工处理
 *   5. 执行完成 → 记录结果
 */
public class BrowserAgent {
 
    private static final int MAX_ROUNDS = 5;   // 最多分析页面几轮（处理多页表单）
    private static final int WAIT_SEC   = 10;  // 元素等待超时
 
    private final PageAnalyzer analyzer;
    private final String resumePath;
    private WebDriver driver;
 
    public BrowserAgent(PageAnalyzer analyzer, String resumePath) {
        this.analyzer   = analyzer;
        this.resumePath = resumePath;
    }
 
    // =========================================================================
    // 主入口
    // =========================================================================
    public void apply(String applyUrl) throws Exception {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("开始自动投递: " + applyUrl);
        System.out.println("=".repeat(60));
 
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver(buildOptions());
 
        try {
            driver.get(applyUrl);
 
            for (int round = 1; round <= MAX_ROUNDS; round++) {
                System.out.printf("%n[Round %d] 正在分析页面...%n", round);
 
                // AI 分析当前页面
                List<FormAction> actions = analyzer.analyze(driver, resumePath);
 
                if (actions.isEmpty()) {
                    System.out.println("AI 未返回任何指令，投递流程结束。");
                    break;
                }
 
                // 执行所有指令
                boolean submitted = executeActions(actions);
 
                if (submitted) {
                    System.out.println("\n✅ 已点击提交按钮，等待页面跳转...");
                    Thread.sleep(3000);
                    // 检查是否跳转到成功页面
                    if (isSuccessPage()) {
                        System.out.println("🎉 投递成功！");
                        break;
                    }
                    // 没跳转 → 可能是多页表单，继续下一轮
                    System.out.println("页面未跳转，可能是多页表单，继续分析...");
                } else {
                    System.out.println("本轮未触发提交，结束流程。");
                    break;
                }
            }
 
        } finally {
            System.out.println("\n浏览器将在 5 秒后关闭...");
            Thread.sleep(5000);
            driver.quit();
        }
    }
 
    // =========================================================================
    // 逐条执行 AI 指令
    // =========================================================================
    private boolean executeActions(List<FormAction> actions) throws InterruptedException {
        boolean hasSubmit = false;
 
        for (FormAction action : actions) {
            System.out.println("执行: " + action);
 
            switch (action.action) {
                case "fill"   -> doFill(action);
                case "select" -> doSelect(action);
                case "upload" -> doUpload(action);
                case "click"  -> {
                    doClick(action);
                    hasSubmit = true;
                }
                case "human"  -> {
                    doHuman(action);
                }
                default -> System.out.println("未知指令类型: " + action.action);
            }
 
            Thread.sleep(300); // 每步操作间隔，避免过快
        }
 
        return hasSubmit;
    }
 
    // =========================================================================
    // 具体操作实现
    // =========================================================================
 
    private void doFill(FormAction action) {
        try {
            WebElement el = waitForElement(action.selector);
            el.clear();
            el.sendKeys(action.value);
        } catch (Exception e) {
            System.out.println("  ⚠️ fill 失败: " + action.selector + " → " + e.getMessage());
        }
    }
 
    private void doSelect(FormAction action) {
        try {
            WebElement el = waitForElement(action.selector);
            Select select = new Select(el);
            select.selectByVisibleText(action.value);
        } catch (Exception e) {
            // 有些下拉框不是 <select>，尝试直接 sendKeys
            try {
                WebElement el = waitForElement(action.selector);
                el.sendKeys(action.value);
            } catch (Exception e2) {
                System.out.println("  ⚠️ select 失败: " + action.selector + " → " + e2.getMessage());
            }
        }
    }
 
    private void doUpload(FormAction action) {
        try {
            // 文件上传不需要 click，直接 sendKeys 文件路径
            WebElement el = driver.findElement(By.cssSelector(action.selector));
            el.sendKeys(action.value);
        } catch (Exception e) {
            System.out.println("  ⚠️ upload 失败: " + action.selector + " → " + e.getMessage());
        }
    }
 
    private void doClick(FormAction action) {
        try {
            WebElement el = waitForElement(action.selector);
            // 用 JS 点击，避免被遮挡
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        } catch (Exception e) {
            System.out.println("  ⚠️ click 失败: " + action.selector + " → " + e.getMessage());
        }
    }
 
    private void doHuman(FormAction action) throws InterruptedException {
        System.out.println("\n🛑 需要人工介入: " + action.value);
        System.out.println("请在浏览器中手动处理，完成后按回车继续...");
        new Scanner(System.in).nextLine();
    }
 
    // =========================================================================
    // 工具方法
    // =========================================================================
 
    private WebElement waitForElement(String selector) {
        return new WebDriverWait(driver, Duration.ofSeconds(WAIT_SEC))
                .until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector)));
    }
 
    private boolean isSuccessPage() {
        String body = driver.getPageSource().toLowerCase();
        return body.contains("thank you")
            || body.contains("application submitted")
            || body.contains("successfully applied")
            || body.contains("application received")
            || body.contains("you've applied");
    }
 
    private ChromeOptions buildOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-blink-features=AutomationControlled",
                "--window-size=1920,1080",
                "--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                + "AppleWebKit/537.36 (KHTML, like Gecko) "
                + "Chrome/124.0.0.0 Safari/537.36"
        );
        options.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);
        // 注意：这里不加 --headless，保留浏览器窗口方便人工介入
        return options;
    }
}


