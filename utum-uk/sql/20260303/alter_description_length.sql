-- 修改 zk_stratum_description 表的 description 字段长度为 2048
ALTER TABLE zk_stratum_description ALTER COLUMN description TYPE VARCHAR(2048);

-- 修改 zk_stratum_description_adjustment 表的 description 字段长度为 2048
ALTER TABLE zk_stratum_description_adjustment ALTER COLUMN description TYPE VARCHAR(2048);

-- 修改 uk_standard_stratum 表的 layer_description 字段长度为 2048
ALTER TABLE uk_standard_stratum ALTER COLUMN layer_description TYPE VARCHAR(2048);
