package com.vlee.build;

import com.vlee.constant.UpdatePackConstants;
import org.springframework.stereotype.Component;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

@Component
public class ReadmeGenerator {

    public void generate(File targetFile, String packageName, String description,
                         Set<String> projectIds, int totalFiles, boolean isRetry) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(targetFile), "UTF-8"))) {
            pw.println("更新包: " + packageName);
            pw.println("打包时间: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern(UpdatePackConstants.DATE_FORMAT)));
            if (isRetry) pw.println("(重新打包)");
            pw.println();
            pw.println("更新说明:");
            pw.println(description);
            pw.println();
            if (!isRetry && projectIds != null) {
                pw.println("包含工程:");
                for (String pid : projectIds) {
                    pw.println("  - " + pid);
                }
                pw.println();
            }
            pw.println("共计 " + totalFiles + " 个变更文件");
        }
    }
}
