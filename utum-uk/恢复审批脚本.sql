UPDATE "public"."geo_result_approval"
SET
    audit_status = 3,
    tester_id = 160,
    tester_time = '2026-02-12 09:53:07',
    checker_id = 175,
    checker_time = '2026-02-12 09:53:27',
    auditor_id = 501,
    auditor_time = '2026-02-12 09:52:48',
    authorize_id = 184,
    authorize_time = '2026-02-12 09:54:34',
    reviewer_id = 173,
    reviewer_time = '2026-02-12 09:54:07',
    approver_id = NULL,
    approver_time = NULL,
    update_time = NOW()
WHERE del_flag = '0'
  AND audit_status <= 4;