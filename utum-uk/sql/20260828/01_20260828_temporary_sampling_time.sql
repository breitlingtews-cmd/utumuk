-- 临时取样转正式补充实际取样日期，并用于后续委托取样日期。
ALTER TABLE zk_temporary_sampling
    ADD COLUMN IF NOT EXISTS sampling_time timestamp(6);

COMMENT ON COLUMN zk_temporary_sampling.sampling_time IS '实际取样日期';

ALTER TABLE zk_sampling
    ADD COLUMN IF NOT EXISTS sampling_time timestamp(6);

COMMENT ON COLUMN zk_sampling.sampling_time IS '实际取样日期';

-- 兼容历史正式取样：未填写实际取样日期时，以创建时间作为兜底。
UPDATE zk_sampling
SET sampling_time = create_time
WHERE sampling_time IS NULL;
