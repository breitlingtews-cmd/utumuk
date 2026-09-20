-- ----------------------------
-- 用户表新增第三方系统用户和部门字段
-- 创建时间: 2026-06-23
-- ----------------------------

ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS real_user_id varchar(64) DEFAULT NULL;
COMMENT ON COLUMN sys_user.real_user_id IS '真实系统用户ID';

ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS real_dept_id varchar(64) DEFAULT NULL;
COMMENT ON COLUMN sys_user.real_dept_id IS '真实系统用户部门ID';
