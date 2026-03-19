package com.resumeagent;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;
 
public class JdFetcher {
 
    // The maximized loading time.
    private static final int PAGE_LOAD_TIMEOUT_SEC = 30;
    // The maximized time for loading the job description.
    private static final int ELEMENT_WAIT_SEC = 15;
    // JS waiting time for lazyness.
    private static final int RENDER_SETTLE_MS = 2_000;
 
    // remove the redundancy.
    private static final String[] NOISE_SELECTORS = {
            "header", "footer", "nav", "aside",
            "[class*='cookie']", "[class*='banner']",
            "[class*='popup']",  "[class*='modal']",
            "[id*='cookie']",    "[id*='banner']"
    };
 
    /**
     * get the Job Description
     *
     * @param url
     * @return get the JD text.
     */
    public static String fetch(String url) throws Exception {
        WebDriverManager.chromedriver().setup();
        System.out.println("Fetching the page with Selenium: " + url);
 
        ChromeOptions options = buildOptions();
        WebDriver driver = new ChromeDriver(options);
 
        try {
            driver.manage().timeouts()
                    .pageLoadTimeout(Duration.ofSeconds(PAGE_LOAD_TIMEOUT_SEC))
                    .scriptTimeout(Duration.ofSeconds(PAGE_LOAD_TIMEOUT_SEC));
 
            // open the url
            driver.get(url);
 
            // waiting for body
            new WebDriverWait(driver, Duration.ofSeconds(ELEMENT_WAIT_SEC))
                    .until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
 
            // Waiting for JS to be stable.
            Thread.sleep(RENDER_SETTLE_MS);
 
            // removeRedundancy
            removeNoiseElements(driver);
 
            // extract JD text
            String jdText = extractText(driver, url);
            jdText = cleanText(jdText);
 
            if (jdText.length() < 100) {
                throw new RuntimeException(
                    "Invalid JD text: " + url
                );
            }
 
            System.out.printf("JD success, %d chars in total %n", jdText.length());
            return jdText;
 
        } finally {
            driver.quit();
        }
    }
 
    // -----------------------------------------------------------------------
    // ChromeOptions：无头模式 + 反检测基础配置
    // -----------------------------------------------------------------------
    private static ChromeOptions buildOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--headless=new",           // 新版无头模式（Chrome 112+）
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080",
                "--disable-blink-features=AutomationControlled",  // 隐藏自动化特征
                "--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                + "AppleWebKit/537.36 (KHTML, like Gecko) "
                + "Chrome/124.0.0.0 Safari/537.36"
        );
        // 禁用 webdriver 标志，减少被反爬识别的概率
        options.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);
        return options;
    }
 
    // -----------------------------------------------------------------------
    // remove the redundant elements by JS.
    // -----------------------------------------------------------------------
    private static void removeNoiseElements(WebDriver driver) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        for (String sel : NOISE_SELECTORS) {
            try {
                js.executeScript(
                    "document.querySelectorAll(arguments[0]).forEach(el => el.remove());",
                    sel
                );
            } catch (Exception ignored) {
                // 某些选择器在当前页面不存在，忽略即可
            }
        }
    }
 
    private static String extractText(WebDriver driver, String url) {
        String[] semanticSelectors = {
                "main", "article",
                "[role='main']",
                "[class*='job-description']", "[class*='jobDescription']",
                "[class*='job_description']", "[class*='description']",
                "[class*='job-detail']",      "[class*='jobDetail']",
                "[class*='posting']",         "[class*='job-content']",
                "[id*='job-description']",    "[id*='jobDescription']",
                "[id*='description']"
        };
 
        for (String sel : semanticSelectors) {
            try {
                List<WebElement> elems = driver.findElements(By.cssSelector(sel));
                for (WebElement el : elems) {
                    String text = el.getText().trim();
                    if (text.length() > 200) {
                        System.out.println("Selector hits the text: " + sel);
                        return text;
                    }
                }
            } catch (Exception ignored) {}
        }
 
        System.out.println("Selectors are not hit, use the maximized text block instead...");
        return extractLargestBlock(driver);
    }
 
    /**
     * 遍历所有 div 和 section，返回 innerText 最长的那个元素的文本
     */
    private static String extractLargestBlock(WebDriver driver) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
 
        // 通过 JS 一次性找出文本最长的块，避免逐个 WebElement.getText() 的性能开销
        String script = """
                const tags = ['div', 'section', 'article', 'main'];
                let best = '', maxLen = 0;
                for (const tag of tags) {
                    for (const el of document.querySelectorAll(tag)) {
                        const t = (el.innerText || '').trim();
                        if (t.length > maxLen) {
                            maxLen = t.length;
                            best = t;
                        }
                    }
                }
                return best;
                """;
 
        Object result = js.executeScript(script);
        return result != null ? result.toString() : "";
    }
 
    // -----------------------------------------------------------------------
    // clean the text
    // -----------------------------------------------------------------------
    private static final Pattern MULTI_BLANK = Pattern.compile("\\n{3,}");
 
    private static String cleanText(String raw) {
        if (raw == null) return "";
        return MULTI_BLANK.matcher(
                raw.replace("\u00a0", " ")
                   .replace("\r\n", "\n")
                   .replace("\r", "\n")
        ).replaceAll("\n\n").strip();
    }
}


