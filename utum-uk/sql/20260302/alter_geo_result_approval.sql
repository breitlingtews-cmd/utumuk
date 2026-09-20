-- =====================================================
-- 成果审批流程表字段类型变更
-- 表名: geo_result_approval
-- 变更: business_type, generate_type, result_file_path 改为字符串类型
-- 日期: 2026-03-02
-- =====================================================

-- 1. business_type: smallint → varchar(50)，存逗号分隔的业务类型，如 "1,2,3,4,5"
ALTER TABLE geo_result_approval ALTER COLUMN business_type TYPE varchar(50) USING business_type::varchar;

-- 2. generate_type: smallint → varchar(500)，存JSON字符串，如 {"1":"auto","2":"manual"}
ALTER TABLE geo_result_approval ALTER COLUMN generate_type TYPE varchar(500) USING generate_type::varchar;

-- 3. result_file_path: varchar(500) → text，存JSON字符串，如 {"1":"","2":"/path.pdf"}
ALTER TABLE geo_result_approval ALTER COLUMN result_file_path TYPE text;

-- 更新字段注释
COMMENT ON COLUMN geo_result_approval.business_type IS '业务类型（逗号分隔，如1,2,3,4,5。1:岩土试验, 2:岩石单轴, 3:岩石点荷载, 4:水腐蚀性, 5:土可溶盐）';
COMMENT ON COLUMN geo_result_approval.generate_type IS '生成类型JSON（如{"1":"auto","2":"manual","3":"auto"}，auto=自动生成，manual=手动上传）';
COMMENT ON COLUMN geo_result_approval.result_file_path IS '成果文件路径JSON（如{"1":"","2":"/upload/report.pdf","3":""}，空字符串表示自动生成）';
