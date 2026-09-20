-- ----------------------------
-- 部门表新增第三方系统部门字段
-- 创建时间: 2026-06-23
-- ----------------------------

ALTER TABLE sys_dept ADD COLUMN IF NOT EXISTS real_dept_id varchar(64) DEFAULT NULL;
COMMENT ON COLUMN sys_dept.real_dept_id IS '真实系统部门ID';
