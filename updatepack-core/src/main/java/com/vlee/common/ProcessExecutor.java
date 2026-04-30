package com.vlee.common;

import com.vlee.constant.UpdatePackConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.*;

@Component
public class ProcessExecutor {

    private static final Logger log = LoggerFactory.getLogger(ProcessExecutor.class);

    public ExecResult execute(File workDir, String... command) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command)
                    .directory(workDir)
                    .redirectErrorStream(true);
            Process p = pb.start();
            String output = readOutput(p);
            int exitCode = p.waitFor();
            return new ExecResult(exitCode, output);
        } catch (Exception e) {
            log.warn("进程执行失败: {}", String.join(" ", command), e);
            return new ExecResult(-1, e.getMessage());
        }
    }

    private String readOutput(Process p) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[UpdatePackConstants.BUFFER_SIZE];
        int len;
        while ((len = p.getInputStream().read(buf)) != -1) {
            baos.write(buf, 0, len);
        }
        return baos.toString("UTF-8");
    }
}
