-- Batch number migration: old prefix -> new prefix only
-- Keep numeric suffix unchanged; do not resequence.
-- Target:
--   test_batch_number, test_number: [S|R|W]YY-NNN
--   sample_number, batch_sample_number: [S|R|W]YY-NNNNN

BEGIN;

-- 1) Backup source tables (one-time snapshot)
CREATE TABLE IF NOT EXISTS backup_uk_entrust_batch_20260410 AS
SELECT * FROM uk_entrust_batch;

CREATE TABLE IF NOT EXISTS backup_zk_entrust_samping_20260410 AS
SELECT * FROM zk_entrust_samping;

-- 2) test_batch_number
--    old: YYYY-[S|R|W]-NNN  -> new: [S|R|W]YY-NNN
UPDATE uk_entrust_batch
SET test_batch_number = regexp_replace(
    test_batch_number,
    '^([0-9]{2})([0-9]{2})-([SWR])-([0-9]{3})$',
    '\3\2-\4'
)
WHERE test_batch_number ~ '^[0-9]{4}-[SWR]-[0-9]{3}$';

-- 3) test_number
--    old: YYYY-[S|R|W]-NNN  -> new: [S|R|W]YY-NNN
UPDATE uk_entrust_batch
SET test_number = regexp_replace(
    test_number,
    '^([0-9]{2})([0-9]{2})-([SWR])-([0-9]{3})$',
    '\3\2-\4'
)
WHERE test_number ~ '^[0-9]{4}-[SWR]-[0-9]{3}$';

-- 4) sample_number
--    old: [S|R|W]-YYMMDD-NNNNN  -> new: [S|R|W]YY-NNNNN
UPDATE uk_entrust_batch
SET sample_number = regexp_replace(
    sample_number,
    '^([SWR])-([0-9]{2})[0-9]{4}-([0-9]{5})$',
    '\1\2-\3'
)
WHERE sample_number ~ '^[SWR]-[0-9]{6}-[0-9]{5}$';

-- 5) batch_sample_number
--    old: [S|R|W]-YYMMDD-NNNNN  -> new: [S|R|W]YY-NNNNN
UPDATE zk_entrust_samping
SET batch_sample_number = regexp_replace(
    batch_sample_number,
    '^([SWR])-([0-9]{2})[0-9]{4}-([0-9]{5})$',
    '\1\2-\3'
)
WHERE batch_sample_number ~ '^[SWR]-[0-9]{6}-[0-9]{5}$';

COMMIT;
