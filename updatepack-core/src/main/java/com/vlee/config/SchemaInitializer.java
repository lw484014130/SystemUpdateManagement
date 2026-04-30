package com.vlee.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class SchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(SchemaInitializer.class);

    private static final String TABLE_PACKAGE = "update_package";
    private static final String TABLE_PROJECT = "updatepack_project";
    private static final String TABLE_CONFIG = "updatepack_config";

    private final DataSource dataSource;

    public SchemaInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @PostConstruct
    public void init() {
        try (Connection conn = dataSource.getConnection()) {
            initConfigTable(conn);
            initProjectTable(conn);
            initPackageTable(conn);
        } catch (Exception e) {
            log.error("Schema 初始化失败", e);
        }
    }

    private void initConfigTable(Connection conn) throws SQLException {
        if (!tableExists(conn, TABLE_CONFIG)) {
            execute(conn, "CREATE TABLE " + TABLE_CONFIG + " ("
                    + "config_key VARCHAR(100) NOT NULL,"
                    + "config_value VARCHAR(500),"
                    + "PRIMARY KEY (config_key))");
            log.info("自动创建配置表: {}", TABLE_CONFIG);
        }
    }

    private void initProjectTable(Connection conn) throws SQLException {
        if (!tableExists(conn, TABLE_PROJECT)) {
            execute(conn, "CREATE TABLE " + TABLE_PROJECT + " ("
                    + "project_id VARCHAR(50) NOT NULL,"
                    + "project_name VARCHAR(200) NOT NULL,"
                    + "project_root VARCHAR(500),"
                    + "output_dir VARCHAR(500),"
                    + "repo_type VARCHAR(20) DEFAULT 'git',"
                    + "is_default INT DEFAULT 0,"
                    + "sort_order INT DEFAULT 0,"
                    + "create_time DATETIME,"
                    + "PRIMARY KEY (project_id))");
            log.info("自动创建项目表: {}", TABLE_PROJECT);
            migrateFromGlobalConfig(conn);
        } else {
            addColumnIfNotExists(conn, TABLE_PROJECT, "repo_type", "VARCHAR(20) DEFAULT 'git'");
        }
    }

    private void initPackageTable(Connection conn) throws SQLException {
        if (!tableExists(conn, TABLE_PACKAGE)) {
            execute(conn, "CREATE TABLE " + TABLE_PACKAGE + " ("
                    + "rowguid VARCHAR(50) NOT NULL,"
                    + "package_name VARCHAR(200),"
                    + "description TEXT,"
                    + "projects TEXT,"
                    + "selected_files TEXT,"
                    + "project_root VARCHAR(500),"
                    + "zip_file_name VARCHAR(500),"
                    + "file_size BIGINT,"
                    + "status VARCHAR(20),"
                    + "pack_output TEXT,"
                    + "create_time DATETIME,"
                    + "operateuserguid VARCHAR(50),"
                    + "operateusername VARCHAR(50),"
                    + "operatedate DATETIME,"
                    + "seq_id INT IDENTITY(1,1),"
                    + "PRIMARY KEY (rowguid))");
            log.info("自动创建表: {}", TABLE_PACKAGE);
        } else {
            addColumnIfNotExists(conn, TABLE_PACKAGE, "selected_files", "TEXT");
            addColumnIfNotExists(conn, TABLE_PACKAGE, "project_id", "VARCHAR(50)");
            renameColumnIfExists(conn, TABLE_PACKAGE, "row_id", "seq_id");
            addColumnIfNotExists(conn, TABLE_PACKAGE, "seq_id", "INT IDENTITY(1,1)");
        }
    }

    private void migrateFromGlobalConfig(Connection conn) {
        try {
            String projectRoot = null;
            String outputDir = null;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                         "SELECT config_key, config_value FROM updatepack_config WHERE config_key IN ('project_root', 'output_dir')")) {
                while (rs.next()) {
                    String key = rs.getString("config_key");
                    String val = rs.getString("config_value");
                    if ("project_root".equals(key)) projectRoot = val;
                    if ("output_dir".equals(key)) outputDir = val;
                }
            }

            if (projectRoot != null && !projectRoot.trim().isEmpty()) {
                String id = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO " + TABLE_PROJECT + " (project_id, project_name, project_root, output_dir, is_default, sort_order, create_time) VALUES (?,?,?,?,'1','0',?)")) {
                    ps.setString(1, id);
                    ps.setString(2, "默认项目");
                    ps.setString(3, projectRoot);
                    ps.setString(4, (outputDir != null && !outputDir.trim().isEmpty()) ? outputDir : null);
                    ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
                    ps.execute();
                }
                log.info("已从全局配置迁移默认项目: root={}", projectRoot);

                try (PreparedStatement updatePkgs = conn.prepareStatement(
                        "UPDATE update_package SET project_id = ? WHERE project_id IS NULL")) {
                    updatePkgs.setString(1, id);
                    updatePkgs.execute();
                }
            }
        } catch (Exception e) {
            log.warn("迁移全局配置失败: {}", e.getMessage());
        }
    }

    private boolean tableExists(Connection conn, String tableName) throws SQLException {
        try (ResultSet rs = conn.getMetaData().getTables(null, null, tableName, new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    private void addColumnIfNotExists(Connection conn, String tableName, String columnName, String columnType) {
        try (ResultSet rs = conn.getMetaData().getColumns(null, null, tableName, columnName)) {
            if (!rs.next()) {
                execute(conn, "ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnType);
                log.info("已添加 {} 列到 {}", columnName, tableName);
            }
        } catch (Exception e) {
            log.warn("添加列 {} 到 {} 失败: {}", columnName, tableName, e.getMessage());
        }
    }

    private void renameColumnIfExists(Connection conn, String tableName, String oldName, String newName) {
        try (ResultSet rs = conn.getMetaData().getColumns(null, null, tableName, oldName)) {
            if (rs.next()) {
                execute(conn, "ALTER TABLE " + tableName + " RENAME COLUMN " + oldName + " TO " + newName);
                log.info("已重命名 {}.{} 为 {}", tableName, oldName, newName);
            }
        } catch (Exception e) {
            log.warn("重命名 {}.{} 失败: {}", tableName, oldName, e.getMessage());
        }
    }

    private void execute(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }
}
