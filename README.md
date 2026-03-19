# AI 简历投递 Agent（GPT 版）

使用 ChatGPT 分析 JD 匹配度、生成定制求职信，并用 Playwright 自动填写投递表单。
兼容 OpenAI 官方接口和 xinghuapi 等中转服务。

## 快速开始

### 1. 编译打包

```cmd
mvn package -q
```

### 2. 安装浏览器

```cmd
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```

### 3. 设置 API Key

**使用中转服务（xinghuapi）：**
```cmd
set OPENAI_API_KEY=sk-你的中转key
```

**使用 OpenAI 官方：**
```cmd
set OPENAI_API_KEY=sk-你的openai-key
```

### 4. 运行

**使用中转服务（默认）：**
```cmd
java -jar target\resume-agent-1.0.0.jar -r resume.pdf -j jd.txt -u "https://投递链接"
```

**使用 OpenAI 官方接口：**
```cmd
java -jar target\resume-agent-1.0.0.jar -r resume.pdf -j jd.txt -u "https://投递链接" --base-url "https://api.openai.com/v1"
```

## 参数说明

| 参数 | 简写 | 说明 | 默认值 |
|------|------|------|--------|
| `--resume` | `-r` | PDF 简历路径 | 必填 |
| `--jd` | `-j` | JD 文本文件路径 | 必填 |
| `--url` | `-u` | 投递网址 | 必填 |
| `--base-url` | `-b` | API 地址 | https://xinghuapi.com/v1 |
| `--skip-browser` | | 只分析不打开浏览器 | false |

## 项目结构

```
src/main/java/com/resumeagent/
├── Main.java            主入口
├── Config.java          配置 record
├── ArgParser.java       命令行参数解析
├── GptClient.java       GPT API 调用（核心）
├── AnalysisResult.java  分析结果模型
├── ResumeReader.java    PDF 文本提取
├── Reporter.java        终端报告 + 确认交互
├── BrowserAgent.java    Playwright 浏览器自动化
├── RecordSaver.java     保存投递记录
└── FileUtils.java       文件工具
```
