-- 标准溶液标定记录改为全局共享，新增记录每条只包含一种溶液。

ALTER TABLE geo_solution_calibration_sheet
    ALTER COLUMN project_id DROP NOT NULL;

ALTER TABLE geo_solution_calibration_sheet
    ALTER COLUMN item_count SET DEFAULT 1;

CREATE INDEX IF NOT EXISTS idx_solution_calibration_global_date
    ON geo_solution_calibration_sheet(status, calibration_date DESC, create_time DESC)
    WHERE del_flag = '0';

CREATE INDEX IF NOT EXISTS idx_solution_calibration_item_code_sheet
    ON geo_solution_calibration_item(solution_code, sheet_id);

COMMENT ON TABLE geo_solution_calibration_sheet IS '全局共享的标准溶液标定记录表';
