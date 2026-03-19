package com.resumeagent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/**
 * 通用文件工具
 */
public class FileUtils {

    public static String readText(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("文件不存在: " + filePath);
        }
        return Files.readString(path, StandardCharsets.UTF_8);
    }
}
