-- ----------------------------
-- 部门表新增第三方系统部门字段
-- 创建时间: 2026-06-23
-- 说明: real_dept_id 存储第三方系统部门ID。
--      第三方 ID 来源:
--        D:/我的项目/广东院/广东院用户部门对接/部门.xlsx
--      当前系统与第三方系统部门通过 sys_dept.dept_name 匹配。
-- ----------------------------

ALTER TABLE sys_dept ADD COLUMN IF NOT EXISTS real_dept_id varchar(64) DEFAULT NULL;
COMMENT ON COLUMN sys_dept.real_dept_id IS '真实系统部门ID';

WITH tmp_sys_dept_real_mapping (dept_name, real_dept_id) AS (
    VALUES
('广东省建筑设计研究院集团股份有限公司', 'a1b10168-61a9-44b5-92ca-c5659456deb5'),
('粤建勘测院', 'b0b60120-57c8-497e-bd46-d452fa23fe33'),
('粤建勘测院综合办公室', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('粤建勘测院总师室', 'b0fc0100-2467-4152-96e2-4051e6a3152a'),
('粤建勘测院物探所', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('粤建勘测院岩土设计所', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('粤建勘测院检测鉴定所', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('粤建勘测院岩土勘察所', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('粤建勘测院工程测量所', 'b0fc0108-bd41-412e-9a85-0bca4d35a085')
)
UPDATE sys_dept d
SET real_dept_id = m.real_dept_id
FROM tmp_sys_dept_real_mapping m
WHERE d.dept_name = m.dept_name
  AND d.del_flag = '0'
  AND d.real_dept_id IS DISTINCT FROM m.real_dept_id;

-- 执行后校验: 当前系统已填写第三方部门ID的部门数
SELECT count(1) AS filled_real_dept_count
FROM sys_dept d
WHERE d.del_flag = '0'
  AND d.real_dept_id IS NOT NULL;

-- 执行后校验: 当前系统仍未填写第三方部门ID的部门
SELECT d.dept_id, d.dept_name, d.real_dept_id
FROM sys_dept d
WHERE d.del_flag = '0'
  AND d.real_dept_id IS NULL
ORDER BY d.dept_id;
