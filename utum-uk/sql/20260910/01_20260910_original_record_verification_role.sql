-- PostgreSQL: use the verification role for pending original-record reviews.
-- Reviewer fields record the actual operator only. Existing records are not migrated.
BEGIN;

ALTER TABLE geo_original_record_approval
    ALTER COLUMN reviewer_id DROP NOT NULL,
    ALTER COLUMN reviewer_name DROP NOT NULL;

COMMENT ON COLUMN geo_original_record_approval.reviewer_id IS 'Actual reviewer; null until approval or rejection';
COMMENT ON COLUMN geo_original_record_approval.reviewer_name IS 'Actual reviewer name at the time of processing';

CREATE INDEX IF NOT EXISTS idx_original_role_pending
    ON geo_original_record_approval(project_id,submitter_id)
    WHERE status='PENDING' AND reviewer_id IS NULL AND file_status='READY';

DELETE FROM sys_config WHERE config_key='soiltest.originalRecord.reviewerId';

COMMIT;
