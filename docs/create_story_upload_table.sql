-- 创建文化故事上传表 story_upload
-- 用于存储用户提交的文化故事，等待管理员审核

CREATE TABLE IF NOT EXISTS `story_upload` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(200) NOT NULL COMMENT '故事标题',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
    `summary` TEXT COMMENT '故事简介',
    `content` TEXT NOT NULL COMMENT '故事内容',
    `plant_id` BIGINT DEFAULT NULL COMMENT '关联的植物ID（可选）',
    `plant_name` VARCHAR(100) DEFAULT NULL COMMENT '植物名称（如果没有选择具体植物）',
    `source` VARCHAR(200) DEFAULT NULL COMMENT '来源',
    `submitter_id` BIGINT NOT NULL COMMENT '提交者ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending待审核/approved已通过/rejected已拒绝',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除/1已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_submitter_id` (`submitter_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_plant_id` (`plant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文化故事上传表';
