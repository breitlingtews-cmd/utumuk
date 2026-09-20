-- ----------------------------
-- 用户表新增第三方系统用户和部门字段
-- 创建时间: 2026-06-23
-- 说明: real_user_id / real_dept_id 存储第三方系统用户ID和用户部门ID。
--      第三方 ID 来源:
--        D:/我的项目/广东院/广东院用户部门对接/用户.xlsx
--        D:/我的项目/广东院/广东院用户部门对接/部门.xlsx
--      当前系统与第三方系统用户通过 sys_user.nick_name 匹配。
-- ----------------------------

ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS real_user_id varchar(64) DEFAULT NULL;
COMMENT ON COLUMN sys_user.real_user_id IS '真实系统用户ID';

ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS real_dept_id varchar(64) DEFAULT NULL;
COMMENT ON COLUMN sys_user.real_dept_id IS '真实系统用户部门ID';

WITH tmp_sys_user_real_mapping (nick_name, real_user_id, real_dept_id) AS (
    VALUES
('龚仕伟', 'a4580153-2db4-4885-8106-99f6d452598d', 'b0fc0100-2467-4152-96e2-4051e6a3152a'),
('郭典塔', 'a4580153-3635-4f22-9628-d752664ac000', 'b0b60120-57c8-497e-bd46-d452fa23fe33'),
('王金清', 'a4580153-3c4d-4e12-ac15-08471268018e', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('袁春辉', 'a4580153-beb4-4c80-adcb-a2846059ce6f', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('陈阳', 'a4580154-7035-4945-a152-44ef7dd2af28', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('周洪波', 'a4580159-9db1-4a37-9b38-cdcbb0770005', 'b0fc0100-2467-4152-96e2-4051e6a3152a'),
('王春婷', 'a458015a-2ea6-443c-869f-e2bc23de1c83', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('吴远亮', 'a458015a-d598-4bd0-b8db-8659e42f5059', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('关树华', 'a458015b-1a97-457c-b33f-7508f7e0bab0', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('罗东生', 'a458015b-c5e3-4d43-98c7-fdc7450da463', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('居世峰', 'a4580161-7ec2-4320-9e7e-9ddc472aaff1', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('赵骕', 'a4580163-0b30-4b07-b325-fb77c31c0e12', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('王芳', 'a4580163-1cf1-4cfb-a1e4-ab43ef1b0994', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('吕军', 'a4580163-a963-4fac-9057-07745269658c', 'b0b60120-57c8-497e-bd46-d452fa23fe33'),
('宋琴', 'a4580164-5aed-4690-8e30-d81f8e6f15f4', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('吴万灵', 'a4580165-6beb-416a-ac24-8bf03b8ea559', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('谢玫', 'a4580166-7d48-4443-ac41-bd9644fc03bd', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('江远航', 'a4580167-eccf-4908-83d3-52d61982a299', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('韦中杰', 'a458016a-8b67-4a35-9c64-d9145bfcbddf', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('陈明陆', 'a458016a-c70d-4363-a7ec-bbe2719c1aa5', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('蔡梅', 'a458016b-19a3-45a9-8e11-2e154020d882', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('张冬至', 'a458016b-9558-4919-bbc9-05571482cf32', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('刘宇光', 'a458016c-3943-4a4f-b7bb-22f0911d6dba', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('赵凯阳', 'a458016d-36ce-44ff-82e5-8ea939ff1378', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('李关勇', 'a458016f-2646-42f2-93a7-79d0e39a9589', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('熊勃', 'a458016f-4adf-4aee-8e95-a97689386e50', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('吴文飞', 'a4580171-a6f4-4995-8256-90076ed839bd', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('黄林海', 'a4580173-0769-4757-9811-45db166d8aff', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('魏仕锋', 'a4580173-5acb-4b34-9ff9-0898e9b428e4', 'b0b60120-57c8-497e-bd46-d452fa23fe33'),
('施军建', 'a4580173-a7c1-4729-a62c-15fb43d1947e', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('龚勇平', 'a4580175-2c32-4c6f-a30f-c6a209b12c35', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('蒋长明', 'a4580175-babe-453f-9636-50f9e6cb73f8', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('陈飞', 'a4eb00fa-0626-4dbd-9d67-ca725a4f099c', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('陶雅', 'a4eb00fa-076c-48d6-acfa-dd177840b3ac', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('唐富强', 'a4ee0176-08d1-4047-806b-fb0e2ecb42aa', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('张亮亮', 'a6fc00ae-f34f-4576-9118-7fba12335e64', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('王超', 'a6fc00af-4de0-40aa-a8f8-7af57eb3a4e9', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('胡忠明', 'a8260092-3ecf-4194-8ebd-eb112618a9ea', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('雷俊', 'a851009a-610c-49e3-b017-6a17a5bdb893', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('吴海祥', 'a87f0106-b433-47b9-bb9b-fd81fed59d5e', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('袁广坤', 'a9bc0120-efd5-4557-a812-8edeee71214c', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('齐培杉', 'a9fa00f0-8d86-449e-a589-f3b4c675b64c', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('吴文远', 'a9fa00f1-12e3-41a5-bb32-c48ccc5931a4', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('黄创荣', 'aa3000f1-cfb8-4377-84fe-bd71b1279dc6', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('李美玲', 'aa6b00ee-251d-4d7a-a2bd-feaf5062b776', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('罗国帅', 'ab030096-2a05-49c7-b03d-d60c6d00f53a', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('陈小花', 'ab20011c-c0f4-4a88-9d4c-912d1f5a3c3b', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('陈一旼', 'abad0117-58ee-467b-b8cc-fb111a616d2f', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('徐林', 'ad0a0118-d9fa-4f01-afd9-e74e456910eb', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('刘丽媚', 'ad9d0106-d776-4bd2-a03c-0aaeffc3a8db', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('张睿', 'ae3e0121-d6f8-4dca-a889-559e2ed766d0', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('李宣霖', 'af1800aa-bde0-4303-9023-925f0b531118', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('葛凯', 'b1a2009f-9053-42fa-97f9-3a305c54c554', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('欧华坤', 'b1a000f3-7a6b-4c07-b9d7-48e508e628ba', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('马欢', 'b1a000f1-6bf3-4dcb-8613-1a357eca1a08', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('祝志飞', 'b1a000f3-278c-42a0-b7ce-09552ae7ba1c', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('汪卿', 'b20400f7-9f49-4463-aa55-24fafd50059f', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('刘志航', 'b23e00cf-f2a1-45ba-bdc8-03dc0f8af1bc', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('赵烔', 'b2c800f2-4d52-4fda-8e46-242666a3b731', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('杨振超', 'b2c800f3-d407-480a-a06c-e323e6051728', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('胡良军', 'b2fb00ba-f07b-42ff-8127-de2be8ad6b33', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('潘瑞浩', 'b302011a-a7b2-49a2-9fbe-2dc63c7ec137', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('杨孔林', 'b3090113-121a-4b91-86c2-d251b660b6dc', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('柯扬忠', 'b3020114-f2e8-49d1-b15a-100b7881013e', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('赵高尚', 'b3300091-ca91-4bd1-b8ea-d80db8157726', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('管理员', '1', 'a1b10168-61a9-44b5-92ca-c5659456deb5'),
('吴小婉', 'b36300b6-ed3f-49cd-9cf7-f45711e669a7', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('李铭', 'b2c200be-a616-406f-aa2e-834c718d8110', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('郭梓轩', 'b2c200bf-6614-4679-b1ee-a2e78cfa7056', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('宁世海', 'b2c200c0-5356-4d37-be51-7231f7ab13d1', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('林皓', 'b34b00a6-fa20-49d4-90d8-9acc5d70d63c', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('胡仕林', 'b42500f9-32d9-46ef-823e-7d30a3bfbf61', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('蒋灵杰', 'b2c200bf-e656-47c2-804f-6f9b21471285', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('李杰', 'b2c200c1-2ab6-4279-878b-dbffc4baf5ac', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('黄韶生', 'a458015b-a3a4-464c-8cf7-13c6495222c7', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('周志东', 'a4580164-c35e-4181-9c8e-bd339927a95e', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('魏红庆', 'a458016d-2d4e-4b22-be78-147cbe1a585a', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('李迁', 'a7bd0097-2c30-4d41-af0d-44a8a1331af2', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('肖易', 'a8260092-bb1a-404b-8b89-85230a1046a1', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('谢福林', 'abb300aa-b5aa-47aa-b291-dcaa6e71e776', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('陈龙', 'ac3f00a5-042d-4900-bb55-c178e5f1eb86', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('刘秀花', 'ad6a00c3-165d-4da2-b89f-8cc7d01536ea', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('黄聪', 'aec800f9-7689-44f5-9cf3-7ff370287289', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('唐祺富', 'b1a000f1-bb64-4f9d-8b14-e8e19a829054', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('谢伟睿', 'b1a000f2-b837-4985-a2a5-ff9ec2951dcc', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('甄伟贤', 'b2c200c1-8ae9-4ace-b1cd-2dd45b425ffe', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('吴卓敏', 'a4580153-35de-4055-995f-a4475fa83e91', 'b0fc0108-bd41-412e-9a85-0bca4d35a085'),
('李丽敏', 'a4580157-62ef-47db-a886-930f0956f5cd', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('姬静', 'a4580161-baa4-4aec-b176-c7dd2885bfdc', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('冯文滨', 'a4580162-d0c9-4459-b793-ef150a6d06f9', 'b0fc00ff-7f8d-44b8-a391-74e0d631a7df'),
('范春青', 'a4580163-12c0-4fd3-becd-261040738e5c', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('朱爱国', 'a4580165-ed86-43ce-b8ab-0cd870fe42a7', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('张毅', 'a4580172-d7b4-43bb-9ce6-1d741105599b', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('周明南', 'a8090113-c4f3-4174-b2a4-d24beaf9514e', 'b0fc0101-dc78-4654-acfa-ca8f5b1323a3'),
('郭盛宾', 'aa1500b3-bdf9-46b2-8c18-4daaa02b80e7', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('余健', 'abff00ff-3857-4be5-9856-f0ae816f7c75', 'b0fc0108-5cec-443e-9c74-6cce13e18a94'),
('曹冬', 'ad260118-9a10-4dab-a650-efe0f31b9409', 'b0fc0101-3d7a-4fb3-ab3c-ebaade796a8f'),
('邓环和', 'b2c200c0-c04a-4b76-b51e-da2382a396c7', 'b0fc0100-c9b1-421f-8609-6c567cad540f'),
('石汉生', 'a458016d-339d-4b53-94c2-d2325254bf1f', 'b0b60120-57c8-497e-bd46-d452fa23fe33')
)

UPDATE sys_user u
SET real_user_id = m.real_user_id,
    real_dept_id = m.real_dept_id
FROM tmp_sys_user_real_mapping m
WHERE u.nick_name = m.nick_name
  AND u.del_flag = '0'
  AND (
      u.real_user_id IS DISTINCT FROM m.real_user_id
      OR u.real_dept_id IS DISTINCT FROM m.real_dept_id
  );

-- 执行后校验: 当前系统已填写第三方用户ID和第三方部门ID的用户数
SELECT count(1) AS filled_real_id_user_count
FROM sys_user u
WHERE u.del_flag = '0'
  AND u.real_user_id IS NOT NULL
  AND u.real_dept_id IS NOT NULL;

-- 执行后校验: 当前系统仍未填写第三方用户ID或第三方部门ID的用户
SELECT u.user_id, u.nick_name, u.real_user_id, u.real_dept_id
FROM sys_user u
WHERE u.del_flag = '0'
  AND (u.real_user_id IS NULL OR u.real_dept_id IS NULL)
ORDER BY u.user_id;
