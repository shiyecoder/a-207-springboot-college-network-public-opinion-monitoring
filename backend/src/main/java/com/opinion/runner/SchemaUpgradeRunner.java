package com.opinion.runner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 启动时执行轻量级表结构升级，保证新增字段可用
 */
@Component
@Order(0)
public class SchemaUpgradeRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SchemaUpgradeRunner.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        ensurePlatformTypeColumn();
    }

    private void ensurePlatformTypeColumn() {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                            "WHERE TABLE_SCHEMA = DATABASE() " +
                            "AND TABLE_NAME = 'sentiment_task' " +
                            "AND COLUMN_NAME = 'platform_type'",
                    Integer.class
            );
            if (count != null && count > 0) {
                return;
            }
            jdbcTemplate.execute("ALTER TABLE sentiment_task " +
                    "ADD COLUMN platform_type VARCHAR(50) DEFAULT NULL COMMENT '分析平台类型（空表示全部平台）' " +
                    "AFTER university_id");
            log.info("已自动升级: sentiment_task.platform_type");
        } catch (Exception e) {
            log.warn("检查/升级 sentiment_task.platform_type 失败: {}", e.getMessage());
        }
    }
}
