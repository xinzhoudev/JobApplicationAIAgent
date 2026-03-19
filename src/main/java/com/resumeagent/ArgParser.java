package com.resumeagent;

public class ArgParser {

    // 默认用中转服务地址，也可以换成 https://api.openai.com/v1
    private static final String DEFAULT_BASE_URL = "https://xinghuapi.com/v1";

    public static Config parse(String[] args) {
        String resume = null, jd = null, url = null;
        String baseUrl = DEFAULT_BASE_URL;
        boolean skipBrowser = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--resume",  "-r" -> resume  = args[++i];
                case "--jd",      "-j" -> jd      = args[++i];
                case "--url",     "-u" -> url     = args[++i];
                case "--base-url", "-b" -> baseUrl = args[++i];
                case "--skip-browser"  -> skipBrowser = true;
                default -> {
                    System.err.println("未知参数: " + args[i]);
                    return null;
                }
            }
        }

        if (resume == null || jd == null || url == null) {
            System.err.println("缺少必要参数: --resume, --jd, --url");
            return null;
        }

        return new Config(resume, jd, url, baseUrl, skipBrowser);
    }

    public static void printUsage() {
        System.out.println("""
            用法:
              java -jar resume-agent.jar --resume <pdf路径> --jd <jd文本路径> --url <投递链接>

            参数:
              --resume,   -r   PDF 简历路径
              --jd,       -j   JD 文本文件路径
              --url,      -u   投递网址
              --base-url, -b   API 地址（默认 https://xinghuapi.com/v1）
              --skip-browser   跳过浏览器，只分析

            示例:
              java -jar resume-agent.jar -r resume.pdf -j jd.txt -u "https://www.zhipin.com/job/xxx"
            """);
    }
}
