-- 成果文件修订历史表
CREATE TABLE IF NOT EXISTS geo_result_file_revision (
  id            VARCHAR(36) PRIMARY KEY,
  approval_id   VARCHAR(36) NOT NULL,
  business_type VARCHAR(10) NOT NULL,
  zk_code       VARCHAR(50) DEFAULT NULL,
  samp_code     VARCHAR(50) DEFAULT NULL,
  version       INT NOT NULL DEFAULT 1,
  file_path     VARCHAR(500) NOT NULL,
  file_name     VARCHAR(200) DEFAULT NULL,
  uploader_id   BIGINT DEFAULT NULL,
  uploader_name VARCHAR(50) DEFAULT NULL,
  remark        VARCHAR(500) DEFAULT NULL,
  create_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  del_flag      CHAR(1) DEFAULT '0'
);

CREATE INDEX idx_revision_approval_bt ON geo_result_file_revision (approval_id, business_type);

COMMENT ON TABLE geo_result_file_revision IS '成果文件修订历史';
COMMENT ON COLUMN geo_result_file_revision.id IS '主键UUID';
COMMENT ON COLUMN geo_result_file_revision.approval_id IS '关联的审批记录ID (geo_result_approval.id)';
COMMENT ON COLUMN geo_result_file_revision.business_type IS '业务类型 (1-5)';
COMMENT ON COLUMN geo_result_file_revision.zk_code IS '钻孔编号 (多文件类型4,5时使用)';
COMMENT ON COLUMN geo_result_file_revision.samp_code IS '取样编号 (多文件类型4,5时使用)';
COMMENT ON COLUMN geo_result_file_revision.version IS '版本号 (从1开始递增)';
COMMENT ON COLUMN geo_result_file_revision.file_path IS '修订文件路径';
COMMENT ON COLUMN geo_result_file_revision.file_name IS '上传的文件原始名称';
COMMENT ON COLUMN geo_result_file_revision.uploader_id IS '上传人ID';
COMMENT ON COLUMN geo_result_file_revision.uploader_name IS '上传人名称';
COMMENT ON COLUMN geo_result_file_revision.remark IS '修订说明';
COMMENT ON COLUMN geo_result_file_revision.create_time IS '创建时间';
COMMENT ON COLUMN geo_result_file_revision.del_flag IS '删除标志 (0正常 1删除)';
