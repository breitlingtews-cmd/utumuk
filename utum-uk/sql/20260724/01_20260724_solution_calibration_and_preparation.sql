-- 项目标准溶液标定记录、平行样和溶液配制记录

CREATE TABLE IF NOT EXISTS geo_solution_definition (
    id                              varchar(32) PRIMARY KEY,
    project_id                      varchar(32),
    solution_code                   varchar(64) NOT NULL,
    solution_name                   varchar(100) NOT NULL,
    nominal_concentration           numeric(18,10),
    reference_solution_name         varchar(100),
    reference_source_code           varchar(64),
    reference_concentration         numeric(18,10),
    reference_volume                numeric(18,4) NOT NULL DEFAULT 10,
    formula_factor                  numeric(18,10) NOT NULL DEFAULT 1,
    allow_reference_override        char(1) NOT NULL DEFAULT '0',
    built_in                        char(1) NOT NULL DEFAULT '0',
    status                          char(1) NOT NULL DEFAULT '0',
    sort_order                      integer NOT NULL DEFAULT 0,
    create_by                       varchar(64),
    create_time                     timestamp NOT NULL DEFAULT now(),
    update_by                       varchar(64),
    update_time                     timestamp NOT NULL DEFAULT now(),
    remark                          varchar(500),
    del_flag                        char(1) NOT NULL DEFAULT '0'
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_geo_solution_definition_system_code
    ON geo_solution_definition(solution_code)
    WHERE project_id IS NULL AND del_flag = '0';

CREATE UNIQUE INDEX IF NOT EXISTS uk_geo_solution_definition_project_code
    ON geo_solution_definition(project_id, solution_code)
    WHERE project_id IS NOT NULL AND del_flag = '0';

CREATE TABLE IF NOT EXISTS geo_solution_calibration_sheet (
    id                  varchar(32) PRIMARY KEY,
    project_id          varchar(32) NOT NULL,
    record_name         varchar(200) NOT NULL,
    calibration_date    date NOT NULL,
    operator_id         bigint,
    operator_name       varchar(100),
    status              char(1) NOT NULL DEFAULT '0',
    completed_count     integer NOT NULL DEFAULT 0,
    item_count          integer NOT NULL DEFAULT 4,
    version             integer NOT NULL DEFAULT 1,
    create_by           varchar(64),
    create_time         timestamp NOT NULL DEFAULT now(),
    update_by           varchar(64),
    update_time         timestamp NOT NULL DEFAULT now(),
    remark              varchar(500),
    del_flag            char(1) NOT NULL DEFAULT '0'
);

CREATE INDEX IF NOT EXISTS idx_solution_calibration_sheet_project
    ON geo_solution_calibration_sheet(project_id, calibration_date DESC);

CREATE TABLE IF NOT EXISTS geo_solution_calibration_item (
    id                                  varchar(32) PRIMARY KEY,
    sheet_id                            varchar(32) NOT NULL,
    solution_definition_id              varchar(32),
    solution_code                       varchar(64) NOT NULL,
    solution_name                       varchar(100) NOT NULL,
    nominal_concentration               numeric(18,10),
    reference_solution_name             varchar(100),
    reference_source_code               varchar(64),
    reference_concentration             numeric(18,10),
    reference_concentration_auto        numeric(18,10),
    reference_concentration_overridden  char(1) NOT NULL DEFAULT '0',
    reference_volume                    numeric(18,4) NOT NULL DEFAULT 10,
    formula_factor                      numeric(18,10) NOT NULL DEFAULT 1,
    average_result                      numeric(18,10),
    built_in                            char(1) NOT NULL DEFAULT '0',
    status                              char(1) NOT NULL DEFAULT '0',
    sort_order                          integer NOT NULL DEFAULT 0,
    create_time                         timestamp NOT NULL DEFAULT now(),
    update_time                         timestamp NOT NULL DEFAULT now(),
    remark                              varchar(500),
    CONSTRAINT fk_solution_calibration_item_sheet
        FOREIGN KEY (sheet_id) REFERENCES geo_solution_calibration_sheet(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_solution_calibration_item_sheet_code
    ON geo_solution_calibration_item(sheet_id, solution_code);

CREATE TABLE IF NOT EXISTS geo_solution_calibration_trial (
    id                          varchar(32) PRIMARY KEY,
    item_id                     varchar(32) NOT NULL,
    trial_no                    integer NOT NULL,
    standard_volume             numeric(18,4),
    reference_volume            numeric(18,4),
    reference_concentration     numeric(18,10),
    calculated_result           numeric(18,10),
    create_time                 timestamp NOT NULL DEFAULT now(),
    update_time                 timestamp NOT NULL DEFAULT now(),
    CONSTRAINT fk_solution_calibration_trial_item
        FOREIGN KEY (item_id) REFERENCES geo_solution_calibration_item(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_solution_calibration_trial_item_no
    ON geo_solution_calibration_trial(item_id, trial_no);

CREATE TABLE IF NOT EXISTS geo_solution_preparation (
    id                          varchar(32) PRIMARY KEY,
    project_id                  varchar(32) NOT NULL,
    preparation_date            date NOT NULL,
    solution_name               varchar(100) NOT NULL,
    prepared_concentration      numeric(18,10),
    standardized                char(1) NOT NULL DEFAULT '0',
    standardized_concentration  numeric(18,10),
    operator_id                 bigint,
    operator_name               varchar(100),
    create_by                   varchar(64),
    create_time                 timestamp NOT NULL DEFAULT now(),
    update_by                   varchar(64),
    update_time                 timestamp NOT NULL DEFAULT now(),
    remark                      varchar(500),
    del_flag                    char(1) NOT NULL DEFAULT '0'
);

CREATE INDEX IF NOT EXISTS idx_solution_preparation_project_date
    ON geo_solution_preparation(project_id, preparation_date DESC);

INSERT INTO geo_solution_definition (
    id, project_id, solution_code, solution_name, nominal_concentration,
    reference_solution_name, reference_source_code, reference_concentration,
    reference_volume, formula_factor, allow_reference_override, built_in,
    status, sort_order, create_by, remark
)
SELECT '10000000000000000000000000000001', NULL, 'HCL', 'HCl', 0.05,
       'Na2CO3', NULL, 0.025, 10, 2, '0', '1', '0', 1, 'system', '系统预置'
WHERE NOT EXISTS (
    SELECT 1 FROM geo_solution_definition WHERE project_id IS NULL AND solution_code = 'HCL' AND del_flag = '0'
);

INSERT INTO geo_solution_definition (
    id, project_id, solution_code, solution_name, nominal_concentration,
    reference_solution_name, reference_source_code, reference_concentration,
    reference_volume, formula_factor, allow_reference_override, built_in,
    status, sort_order, create_by, remark
)
SELECT '10000000000000000000000000000002', NULL, 'NAOH', 'NaOH', 0.05,
       'HCl', 'HCL', NULL, 10, 1, '1', '1', '0', 2, 'system', 'C基默认引用本记录HCl平均结果'
WHERE NOT EXISTS (
    SELECT 1 FROM geo_solution_definition WHERE project_id IS NULL AND solution_code = 'NAOH' AND del_flag = '0'
);

INSERT INTO geo_solution_definition (
    id, project_id, solution_code, solution_name, nominal_concentration,
    reference_solution_name, reference_source_code, reference_concentration,
    reference_volume, formula_factor, allow_reference_override, built_in,
    status, sort_order, create_by, remark
)
SELECT '10000000000000000000000000000003', NULL, 'EDTA_2NA', 'EDTA二钠', 0.01,
       'CaCO3', NULL, 0.01, 10, 1, '0', '1', '0', 3, 'system', '系统预置'
WHERE NOT EXISTS (
    SELECT 1 FROM geo_solution_definition WHERE project_id IS NULL AND solution_code = 'EDTA_2NA' AND del_flag = '0'
);

INSERT INTO geo_solution_definition (
    id, project_id, solution_code, solution_name, nominal_concentration,
    reference_solution_name, reference_source_code, reference_concentration,
    reference_volume, formula_factor, allow_reference_override, built_in,
    status, sort_order, create_by, remark
)
SELECT '10000000000000000000000000000004', NULL, 'AGNO3', 'AgNO3', 0.02,
       'NaCl', NULL, 0.02, 10, 1, '0', '1', '0', 4, 'system', '系统预置'
WHERE NOT EXISTS (
    SELECT 1 FROM geo_solution_definition WHERE project_id IS NULL AND solution_code = 'AGNO3' AND del_flag = '0'
);

COMMENT ON TABLE geo_solution_calibration_sheet IS '项目标准溶液标定记录表';
COMMENT ON TABLE geo_solution_calibration_item IS '标定记录中的溶液项目及固定参数快照';
COMMENT ON TABLE geo_solution_calibration_trial IS '每种标准溶液的三次平行样';
COMMENT ON TABLE geo_solution_preparation IS '项目溶液配制记录';
