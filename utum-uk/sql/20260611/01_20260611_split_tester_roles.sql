-- ----------------------------
-- 成果审批流程表：试验角色拆分（土工/岩石/水工）
-- 创建时间: 2026-06-11
-- 说明: 将单一「试验」确认槽拆分为三个试验子角色的确认槽。
--      映射关系：
--        soil_tester  土工试验 -> 业务类型 1（岩土试验）
--        rock_tester  岩石试验 -> 业务类型 2（岩石单轴）、3（岩石点荷载）
--        water_tester 水工试验 -> 业务类型 4（水腐蚀性）、5（土可溶盐）
--      原 tester_id / tester_time 列保留（仅用于历史记录展示），新流程不再写入。
--      角色（soil_tester / rock_tester / water_tester）由管理员在后台手动创建，本脚本不处理。
-- ----------------------------

-- 土工试验确认人
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS soil_tester_id int8 DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.soil_tester_id IS '土工试验确认人ID（业务类型1：岩土试验）';
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS soil_tester_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.soil_tester_time IS '土工试验确认时间';

-- 岩石试验确认人
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS rock_tester_id int8 DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.rock_tester_id IS '岩石试验确认人ID（业务类型2:岩石单轴, 3:岩石点荷载）';
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS rock_tester_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.rock_tester_time IS '岩石试验确认时间';

-- 水工试验确认人
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS water_tester_id int8 DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.water_tester_id IS '水工试验确认人ID（业务类型4:水腐蚀性, 5:土可溶盐）';
ALTER TABLE geo_result_approval ADD COLUMN IF NOT EXISTS water_tester_time timestamp DEFAULT NULL;
COMMENT ON COLUMN geo_result_approval.water_tester_time IS '水工试验确认时间';
