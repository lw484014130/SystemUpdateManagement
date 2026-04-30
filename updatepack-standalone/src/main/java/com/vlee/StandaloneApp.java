package com.vlee;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;

import java.awt.Desktop;
import java.net.URI;

@SpringBootApplication
@EnableAsync
public class StandaloneApp {
    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(StandaloneApp.class, args);
        Environment env = ctx.getEnvironment();
        String port = env.getProperty("server.port", "8555");
        String url = "http://localhost:" + port + "/updatepack/index.html";
        System.out.println("\n========================================");
        System.out.println("  UpdatePack 已启动！");
        System.out.println("  访问地址: " + url);
        System.out.println("========================================\n");
        try {
            Thread.sleep(1500);
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("mac")) {
                Runtime.getRuntime().exec(new String[]{"open", url});
            } else if (os.contains("win")) {
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", url});
            } else {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(URI.create(url));
                }
            }
        } catch (Exception ignored) {}
    }
}
