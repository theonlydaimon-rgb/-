package com.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SchemaHotfixRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(SchemaHotfixRunner.class);

	private final JdbcTemplate jdbcTemplate;

	public SchemaHotfixRunner(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public void run(ApplicationArguments args) {
		ensureYonghuAchievementColumns();
	}

	private void ensureYonghuAchievementColumns() {
		try {
			if (!columnExists("yonghu", "currentachievementid")) {
				jdbcTemplate.execute(
					"ALTER TABLE `yonghu` " +
					"ADD COLUMN `currentachievementid` bigint(20) DEFAULT NULL COMMENT 'Current achievement id' AFTER `shhf`"
				);
				log.info("Schema hotfix applied: added yonghu.currentachievementid");
			}

			if (!columnExists("yonghu", "currentachievementname")) {
				jdbcTemplate.execute(
					"ALTER TABLE `yonghu` " +
					"ADD COLUMN `currentachievementname` varchar(200) DEFAULT NULL COMMENT 'Current achievement name' AFTER `currentachievementid`"
				);
				log.info("Schema hotfix applied: added yonghu.currentachievementname");
			}
		} catch (Exception e) {
			log.error("Schema hotfix failed for yonghu achievement columns", e);
		}
	}

	private boolean columnExists(String tableName, String columnName) {
		Integer count = jdbcTemplate.queryForObject(
			"SELECT COUNT(1) " +
				"FROM information_schema.COLUMNS " +
				"WHERE TABLE_SCHEMA = DATABASE() " +
				"AND TABLE_NAME = ? " +
				"AND COLUMN_NAME = ?",
			Integer.class,
			tableName,
			columnName
		);
		return count != null && count > 0;
	}
}

