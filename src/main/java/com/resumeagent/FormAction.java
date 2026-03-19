package com.resumeagent;
 
/**
 * AI 返回的单条浏览器操作指令
 *
 * action 类型：
 *   fill    — 向输入框填写文字
 *   select  — 选择下拉框选项
 *   upload  — 上传文件（简历 PDF）
 *   click   — 点击按钮
 *   human   — 需要人工介入（遇到验证码/登录墙）
 */
public class FormAction {
    public final String action;    // fill / select / upload / click / human
    public final String selector;  // CSS selector
    public final String value;     // 填写的值 / 文件路径 / 选项文字
 
    public FormAction(String action, String selector, String value) {
        this.action   = action;
        this.selector = selector;
        this.value    = value;
    }
 
    @Override
    public String toString() {
        return String.format("[%s] %s = \"%s\"", action, selector, value);
    }
}



