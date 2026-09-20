-- ----------------------------
-- 项目表新增专业负责人和现场负责人字段
-- 创建时间: 2026-06-12
-- ----------------------------

ALTER TABLE uk_project ADD COLUMN IF NOT EXISTS specialty_leader int8 DEFAULT NULL;
COMMENT ON COLUMN uk_project.specialty_leader IS '专业负责人ID';

ALTER TABLE uk_project ADD COLUMN IF NOT EXISTS site_leader int8 DEFAULT NULL;
COMMENT ON COLUMN uk_project.site_leader IS '现场负责人ID';
