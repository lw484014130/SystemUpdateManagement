package com.vlee.rest;

import com.vlee.common.R;
import com.vlee.dto.request.SaveConfigRequest;
import com.vlee.service.UpdatePackConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/config")
public class UpdatePackConfigRest {

    private static final Logger log = LoggerFactory.getLogger(UpdatePackConfigRest.class);

    @Autowired
    private UpdatePackConfigService configService;

    @GetMapping
    public R getConfig() {
        try {
            Map<String, String> config = configService.getAll();
            return R.ok(config);
        } catch (Exception e) {
            log.error("获取配置失败", e);
            return R.fail("获取配置失败:" + e.getMessage());
        }
    }

    @PutMapping
    public R saveConfig(@RequestBody SaveConfigRequest req) {
        try {
            Map<String, String> config = new HashMap<>();
            if (req.getMavenPath() != null && !req.getMavenPath().trim().isEmpty()) {
                // 校验 Maven 路径：只允许绝对路径或 "mvn"
                String mavenPath = req.getMavenPath().trim();
                if (!"mvn".equals(mavenPath) && !mavenPath.startsWith("/")) {
                    return R.fail("Maven 路径必须是绝对路径或 mvn");
                }
                config.put("maven_path", mavenPath);
            }
            configService.saveAll(config);
            return R.ok("保存成功", null);
        } catch (Exception e) {
            log.error("保存配置失败", e);
            return R.fail("保存失败:" + e.getMessage());
        }
    }
}
