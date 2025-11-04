-- 增量迁移：为已有 users 表补充 email 列（MySQL）
-- 背景：若数据库中 users 表早已存在且未包含 email，
--      V1 的 CREATE TABLE IF NOT EXISTS 不会修改已有表，
--      加上 baseline-on-migrate 后也不会执行 V1，需增量 ALTER。

-- 1) 兼容旧版本 MySQL：仅当不存在时添加列（不使用 IF NOT EXISTS）
SET @col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'users'
    AND COLUMN_NAME = 'email'
);
SET @ddl := IF(@col_exists = 0,
  'ALTER TABLE users ADD COLUMN email VARCHAR(255) NULL',
  'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2) 为历史行填充占位值（如需可按实际规则生成）
UPDATE users SET email = CONCAT(name, '@example.local') WHERE email IS NULL;

-- 3) 改为非空约束
ALTER TABLE users MODIFY COLUMN email VARCHAR(255) NOT NULL;

-- 4) 可选：添加唯一约束（如业务需要唯一邮箱）
-- ALTER TABLE users ADD UNIQUE KEY uk_users_email (email);