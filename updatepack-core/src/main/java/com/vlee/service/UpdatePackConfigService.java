package com.vlee.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vlee.entity.UpdatePackConfigItem;
import com.vlee.mapper.UpdatePackConfigMapper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class UpdatePackConfigService extends ServiceImpl<UpdatePackConfigMapper, UpdatePackConfigItem> {

    private static final String KEY_MAVEN_PATH = "maven_path";

    public Map<String, String> getAll() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put(KEY_MAVEN_PATH, getMavenPath());
        return map;
    }

    public void saveAll(Map<String, String> config) {
        if (config == null) return;
        if (config.containsKey(KEY_MAVEN_PATH)) {
            setValue(KEY_MAVEN_PATH, config.get(KEY_MAVEN_PATH));
        }
    }

    public String getMavenPath() {
        return getValue(KEY_MAVEN_PATH, detectMavenPath());
    }

    private String getValue(String key, String defaultValue) {
        UpdatePackConfigItem item = getOne(new QueryWrapper<UpdatePackConfigItem>()
                .eq("config_key", key));
        if (item != null && item.getConfigValue() != null && !item.getConfigValue().trim().isEmpty()) {
            return item.getConfigValue().trim();
        }
        return defaultValue;
    }

    private void setValue(String key, String value) {
        UpdatePackConfigItem item = getOne(new QueryWrapper<UpdatePackConfigItem>()
                .eq("config_key", key));
        if (item != null) {
            item.setConfigValue(value);
            updateById(item);
        } else {
            item = new UpdatePackConfigItem();
            item.setConfigKey(key);
            item.setConfigValue(value);
            save(item);
        }
    }

    private String detectMavenPath() {
        if (new File("/usr/local/bin/mvn").exists()) {
            return "mvn";
        } else if (new File("/usr/local/apache-maven-3.9.9/bin/mvn").exists()) {
            return "/usr/local/apache-maven-3.9.9/bin/mvn";
        } else if (new File("/usr/local/apache-maven-3.6.3/bin/mvn").exists()) {
            return "/usr/local/apache-maven-3.6.3/bin/mvn";
        }
        return "mvn";
    }
}
