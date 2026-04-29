-- 地址管理模块建表 SQL

CREATE TABLE IF NOT EXISTS `addresses` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `name` VARCHAR(100) NOT NULL COMMENT '收货人',
  `phone` VARCHAR(50) NOT NULL COMMENT '电话',
  `country` VARCHAR(50) NOT NULL COMMENT '国家',
  `city` VARCHAR(100) NOT NULL COMMENT '城市',
  `district` VARCHAR(100) COMMENT '区县',
  `detail` TEXT NOT NULL COMMENT '详细地址',
  `is_default` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否默认',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_user_default` (`user_id`, `is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';
