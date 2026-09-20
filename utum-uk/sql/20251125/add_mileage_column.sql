-- =====================================================
-- 钻孔测量和钻孔复测表增加里程字段
-- 创建时间: 2025-11-25
-- 说明: 为 zk_measure 和 zk_measure_retest 表添加 mileage 字段
-- =====================================================

-- 1. 为钻孔测量表增加里程字段
ALTER TABLE zk_measure ADD COLUMN IF NOT EXISTS mileage VARCHAR(64);
COMMENT ON COLUMN zk_measure.mileage IS '里程';

-- 2. 为钻孔复测表增加里程字段
ALTER TABLE zk_measure_retest ADD COLUMN IF NOT EXISTS mileage VARCHAR(64);
COMMENT ON COLUMN zk_measure_retest.mileage IS '里程';

