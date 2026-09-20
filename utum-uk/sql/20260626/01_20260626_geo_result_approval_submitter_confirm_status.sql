-- 成果审批状态语义调整：0 作为“待提交人确认”节点，不新增数据库字段。
COMMENT ON COLUMN geo_result_approval.audit_status IS
'审核状态（0:待提交人确认, 1:同级审批中, 2:负责人/审定中, 3:系统自动批准中, 4:已通过, 5:驳回）';
