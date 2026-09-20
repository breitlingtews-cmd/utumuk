-- ----------------------------
-- 项目表新增检查人字段
-- 创建时间: 2026-04-14
-- ----------------------------

-- 添加检查人字段
ALTER TABLE uk_project ADD COLUMN IF NOT EXISTS checker int8 DEFAULT NULL;
COMMENT ON COLUMN uk_project.checker IS '检查人ID';

-- 历史数据回填：检查人为空时默认回填为项目负责人
UPDATE uk_project
SET checker = professional_leader
WHERE checker IS NULL
  AND professional_leader IS NOT NULL;
