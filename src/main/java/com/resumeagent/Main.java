package com.resumeagent;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true,
                java.nio.charset.StandardCharsets.UTF_8));
        System.setErr(new java.io.PrintStream(System.err, true,
                java.nio.charset.StandardCharsets.UTF_8));

        String apiKey = "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX";
        String baseUrl = "https://xinghuapi.com/v1";

        Scanner scanner = new Scanner(System.in, java.nio.charset.StandardCharsets.UTF_8);

        try {
            System.out.println("=".repeat(60));
            System.out.println("AI Resume Agent (GPT)");
            System.out.println("=".repeat(60));
            // Step 1: Read pdf resume.
            // String resumeText = ResumeReader.extractText(config.resumePath());
            String resumeText = ResumeReader.extractText("F:\\UCIrvine-MSWE\\Courses\\AIAgent\\JobSearch\\chatGPT\\resource\\XinZhou_Resume.txt");
            System.out.println(resumeText + " " + resumeText.length());
            // Step 2: Load JD
            // String jdText = FileUtils.readText("F:\\UCIrvine-MSWE\\Courses\\AIAgent\\JobSearch\\chatGPT\\resource\\JD.txt");
            // String jdSource = "F:\\UCIrvine-MSWE\\Courses\\AIAgent\\JobSearch\\chatGPT\\resource\\JD.txt";
            String jdSource = 
            // "F:\\UCIrvine-MSWE\\Courses\\AIAgent\\JobSearch\\chatGPT\\resource\\JobDescription\\XinZhou_BioRad_SoftwareOperationIntern.txt";
            "https://idexx.wd1.myworkdayjobs.com/en-US/idexx/job/Westbrook-ME/Enterprise-Cloud-Spend-Optimization-Intern--FinOps_J-052164-1";
            String jdText = loadJd(jdSource);
            System.out.println(jdText);
            // System.out.printf("Has load JD: %s（%d 字符）%n", config.jdPath(), jdText.length());
            System.out.printf("Read JD: (%d chars) %n", jdText.length());
            InputStream is = AnalysisResult.class.getResourceAsStream("/resume_template.html");
            System.out.println("OKK");
            if (is != null){
                new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }else {
                Files.readString(Paths.get("resume_template.html"), StandardCharsets.UTF_8);
            }
            System.out.println("OKK");

            // Step 3: 调用 GPT 分析
            GptClient gpt = new GptClient(apiKey, "https://xinghuapi.com/v1");
            gpt.analyzeAndGenerate(resumeText, jdText, jdSource);

            // Step 4: Apply Automatically.
            CandidateInfo candidate = new CandidateInfo(
                "Xin Zhou",
                "xin.zhou.dev@gmail.com",
                "(949)738-7740",
                "Irvine, California",
                "https://www.linkedin.com/in/xin-zhou-dev",
                "cover_letter.txt"
            );

            // PageAnalyzer analyzer = new PageAnalyzer(apiKey, baseUrl, candidate);
            // BrowserAgent  agent   = new BrowserAgent(analyzer, "tailored_resume.pdf");
            // agent.apply("https://bsa.applytojob.com/apply/dvXDzc11tD/Customer-Solutions-Intern-ERP-Software");

        } catch (Exception e) {
            System.err.println("错误: " + e.getMessage());
            if (System.getenv("DEBUG") != null) {
                e.printStackTrace();
            }
            System.exit(1);
        } finally {
            scanner.close();
        }
    }


    private static String loadJd(String source) throws Exception {
        if (source.startsWith("http://") || source.startsWith("https://")) {
            return JdFetcher.fetch(source);
        } else {
            System.out.printf("read file from native data JD: %s%n", source);
            return FileUtils.readText(source);
        }
    }
}
