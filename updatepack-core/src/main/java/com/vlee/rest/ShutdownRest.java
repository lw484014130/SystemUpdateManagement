package com.vlee.rest;

import com.vlee.common.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/shutdown")
public class ShutdownRest {

    @Autowired
    private ApplicationContext applicationContext;

    @PostMapping
    public R shutdown() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            System.exit(0);
        });
        executor.shutdown();
        return R.ok("服务正在关闭...", null);
    }
}
