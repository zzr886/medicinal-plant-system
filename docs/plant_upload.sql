-- =============================================
-- 新增表：植物上传记录表
-- =============================================

CREATE TABLE IF NOT EXISTS plant_upload (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '植物名称',
    latin_name VARCHAR(200) COMMENT '学名',
    alias VARCHAR(200) COMMENT '别名',
    category_id BIGINT COMMENT '分类ID',
    image VARCHAR(500) COMMENT '植物图片URL',
    morphology TEXT COMMENT '形态特征',
    medicinal_parts TEXT COMMENT '药用部位',
    efficacy TEXT COMMENT '功效',
    usage_method TEXT COMMENT '使用方法',
    attention TEXT COMMENT '注意事项',
    submitter_id BIGINT NOT NULL COMMENT '提交人ID',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending待审核/approved已通过/rejected已拒绝',
    reject_reason VARCHAR(500) COMMENT '拒绝原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除/1已删除',
    INDEX idx_submitter (submitter_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='植物上传记录表';
