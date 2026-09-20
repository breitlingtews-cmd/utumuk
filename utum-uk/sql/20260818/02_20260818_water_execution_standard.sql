-- 水腐蚀、土易溶盐原始记录增加执行标准配置，历史数据由应用层按各业务默认标准处理。

ALTER TABLE geo_report_header_config
    ADD COLUMN IF NOT EXISTS execution_standard varchar(50)
    DEFAULT 'NB_T_35052_2015';

COMMENT ON COLUMN geo_report_header_config.execution_standard
    IS '水腐蚀/土易溶盐原始记录执行标准';
