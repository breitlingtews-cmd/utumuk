-- 溶液配制记录为跨项目共享数据；历史 project_id 仅保留来源审计。

ALTER TABLE geo_solution_preparation
    ALTER COLUMN project_id DROP NOT NULL;

CREATE INDEX IF NOT EXISTS idx_solution_preparation_global_date
    ON geo_solution_preparation(preparation_date, create_time)
    WHERE del_flag = '0';

COMMENT ON TABLE geo_solution_preparation IS '全局共享的溶液配制记录';
