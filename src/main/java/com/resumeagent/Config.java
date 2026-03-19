package com.resumeagent;

public record Config(
    String resumePath,
    String jdPath,
    String jobUrl,
    String baseUrl,
    boolean skipBrowser
) {}
