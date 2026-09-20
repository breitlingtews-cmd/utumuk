-- =====================================================
-- 项目表新增第一负责人和第二负责人字段
-- 表名: uk_project (ALTER TABLE)
-- 整合来源: 20260113(uk_project_add_leaders)
-- 整合时间: 2026-02-12
-- =====================================================

-- 添加第一负责人字段
ALTER TABLE uk_project ADD COLUMN IF NOT EXISTS first_leader int8 DEFAULT NULL;
COMMENT ON COLUMN uk_project.first_leader IS '第一负责人ID';

-- 添加第二负责人字段
ALTER TABLE uk_project ADD COLUMN IF NOT EXISTS second_leader int8 DEFAULT NULL;
COMMENT ON COLUMN uk_project.second_leader IS '第二负责人ID';
