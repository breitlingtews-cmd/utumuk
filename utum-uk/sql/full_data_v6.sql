/*
 Navicat Premium Data Transfer

 Source Server         : 183.6.5.240广东院内部
 Source Server Type    : PostgreSQL
 Source Server Version : 90622
 Source Host           : 183.6.5.240:5432
 Source Catalog        : uk_gdadri
 Source Schema         : public

 Target Server Type    : PostgreSQL
 Target Server Version : 90622
 File Encoding         : 65001

 Date: 02/07/2024 16:07:56
*/


-- ----------------------------
-- Table structure for mod_eff_file
-- ----------------------------
DROP TABLE IF EXISTS "public"."mod_eff_file";
CREATE TABLE "public"."mod_eff_file" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "file_name" varchar(255) COLLATE "pg_catalog"."default",
  "file_url" varchar(255) COLLATE "pg_catalog"."default",
  "target_url" varchar(255) COLLATE "pg_catalog"."default",
  "md5" varchar(255) COLLATE "pg_catalog"."default",
  "status" varchar(255) COLLATE "pg_catalog"."default",
  "options" varchar(6000) COLLATE "pg_catalog"."default",
  "epsg" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(500) COLLATE "pg_catalog"."default",
  "project_id" varchar(32) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."mod_eff_file"."id" IS 'id';
COMMENT ON COLUMN "public"."mod_eff_file"."file_name" IS '上传文件名称';
COMMENT ON COLUMN "public"."mod_eff_file"."file_url" IS '上传文件地址';
COMMENT ON COLUMN "public"."mod_eff_file"."target_url" IS '转换地址';
COMMENT ON COLUMN "public"."mod_eff_file"."md5" IS '文件MD5';
COMMENT ON COLUMN "public"."mod_eff_file"."status" IS '模型转换状态';
COMMENT ON COLUMN "public"."mod_eff_file"."options" IS '模型配置';
COMMENT ON COLUMN "public"."mod_eff_file"."epsg" IS '坐标值';
COMMENT ON COLUMN "public"."mod_eff_file"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."mod_eff_file"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."mod_eff_file"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."mod_eff_file"."remark" IS '备注';
COMMENT ON COLUMN "public"."mod_eff_file"."project_id" IS '项目id';

-- ----------------------------
-- Records of mod_eff_file
-- ----------------------------
INSERT INTO "public"."mod_eff_file" VALUES ('a4c4f38f860842a2a7bc0de3cb6a7dd3', '中一路.eff', '/model/2024/06/28/中一路.eff', '/profile/model/2024/06/28/545bce674a6d4110870af0b07a48d26e/tileset.json', NULL, '未转换', NULL, '4548', '2024-06-28 18:31:58.579', NULL, NULL, NULL, '150');
INSERT INTO "public"."mod_eff_file" VALUES ('45aef053febc4552a84a89ede082e7ed', '20240620-10矿-地层年代模型.eff', '/model/2024/07/01/20240620-10矿-地层年代模型.eff', '/profile/model/2024/07/01/55213197c3de46888544989aec810225/tileset.json', NULL, '未转换', NULL, '4526', '2024-07-01 11:54:43.602', NULL, NULL, NULL, '143');

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_config";
CREATE TABLE "public"."sys_config" (
  "config_id" int8 NOT NULL DEFAULT nextval('sys_config_config_id_seq'::regclass),
  "config_name" varchar(100) COLLATE "pg_catalog"."default",
  "config_key" varchar(100) COLLATE "pg_catalog"."default",
  "config_resource" text COLLATE "pg_catalog"."default",
  "config_resource_type" int2,
  "config_value" varchar(500) COLLATE "pg_catalog"."default",
  "config_type" char(1) COLLATE "pg_catalog"."default",
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(500) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_config"."config_id" IS '参数主键';
COMMENT ON COLUMN "public"."sys_config"."config_name" IS '参数名称';
COMMENT ON COLUMN "public"."sys_config"."config_key" IS '参数键名';
COMMENT ON COLUMN "public"."sys_config"."config_resource" IS '参数资源';
COMMENT ON COLUMN "public"."sys_config"."config_resource_type" IS '参数资源类型 1 文件 2 图片';
COMMENT ON COLUMN "public"."sys_config"."config_value" IS '参数键值';
COMMENT ON COLUMN "public"."sys_config"."config_type" IS '系统内置（Y是 N否）';
COMMENT ON COLUMN "public"."sys_config"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_config"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_config"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_config"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_config"."remark" IS '备注';
COMMENT ON TABLE "public"."sys_config" IS '参数配置表';

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO "public"."sys_config" VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', '', 0, 'skin-blue', 'Y', 'admin', '2021-05-26 18:56:31', 'admin', '2021-05-27 09:07:43.532263', '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO "public"."sys_config" VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '', 0, '123456', 'Y', 'admin', '2021-05-26 18:56:31', 'admin', '2021-05-27 10:15:52.394492', '初始化密码 123456');
INSERT INTO "public"."sys_config" VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', '', 0, 'theme-dark', 'Y', 'admin', '2021-05-26 18:56:31', 'admin', NULL, '深色主题theme-dark，浅色主题theme-light');
INSERT INTO "public"."sys_config" VALUES (4, '账号自助-验证码开关', 'sys.account.captchaEnabled', '', 0, 'true', 'Y', 'admin', '2024-06-21 09:39:44.232246', 'admin', NULL, '是否开启验证码功能（true开启，false关闭）');
INSERT INTO "public"."sys_config" VALUES (5, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', '', 0, 'true', 'Y', 'admin', '2024-06-21 09:39:44.232246', 'admin', NULL, '是否开启注册用户功能（true开启，false关闭）');
INSERT INTO "public"."sys_config" VALUES (8, '公司电话', 'system.companyPhone', '', 1, '28-9725-6454', 'Y', 'admin', '2024-05-31 10:39:55.952026', NULL, NULL, NULL);
INSERT INTO "public"."sys_config" VALUES (9, '系统简介', 'system.systemBrief', '', 1, '优勘-勘察数字化平台，本产品旨在利用数字化技术，同时响应国家数字化转型政策，实现勘察行业全生命周期数字化协同管理，优化勘察行业生产方式，提高生产力，让工程勘察更高效、更规范，更真实。数据一次录入，永久保存，随时调用，提升数据价值。本产品分为外业采集APP和Web端平台。外业采集APP服务于勘察外业现场数据采集及现场管理。Web端平台服务于企业勘察项目全生命周期的数字化管理。', 'Y', 'admin', '2024-05-31 10:40:50.099416', NULL, NULL, NULL);
INSERT INTO "public"."sys_config" VALUES (11, '系统名称', 'system.name', '', 1, '优堪', 'Y', 'admin', '2024-05-31 17:02:52.823178', NULL, NULL, NULL);
INSERT INTO "public"."sys_config" VALUES (14, '静探钻孔判断', 'drillingdata.staticexploration', '', 1, '静力触探孔', 'Y', 'admin', '2024-06-02 21:31:27.720831', NULL, NULL, '是否为静探');
INSERT INTO "public"."sys_config" VALUES (10, '网站图标', 'system.favicon', '/profile/upload/2024/06/24/20210205171155671_20240624194420A001.png', 2, '见资源', 'Y', 'admin', '2024-05-31 16:37:17.255127', 'admin', '2024-06-24 19:44:24.048989', NULL);
INSERT INTO "public"."sys_config" VALUES (12, '公司logo', 'system.companyLogo', '/profile/upload/2024/06/24/20210205171155671_20240624194719A002.png', 2, '见资源', 'Y', 'admin', '2024-06-01 11:01:09.105185', 'admin', '2024-06-24 19:47:21.495174', NULL);
INSERT INTO "public"."sys_config" VALUES (13, '系统侧边栏logo', 'sys.logo', '/profile/upload/2024/06/24/20210205171155671_20240624195302A006.png', 2, '见资源', 'Y', 'admin', '2024-06-01 11:04:10.646476', 'admin', '2024-06-24 19:53:03.43041', NULL);
INSERT INTO "public"."sys_config" VALUES (7, '公司名称', 'system.companyName', '', 2, '广东省建筑设计研究院有限公司', 'Y', 'admin', '2024-05-31 10:33:12.855703', 'admin', '2024-06-24 19:54:36.270215', NULL);
INSERT INTO "public"."sys_config" VALUES (6, '主页轮播图', 'home.carousel', '/profile/upload/2024/06/24/2020110918335283_20240624195551A007.jpg,/profile/upload/2024/06/24/20200103174546391_20240624195556A008.jpg,/profile/upload/2024/06/24/20210205141649331_20240624195600A009.jpg,/profile/upload/2024/06/24/20210205142752019_20240624195605A010.jpg', 2, 'default', 'Y', 'admin', '2024-05-17 16:34:01.633552', 'admin', '2024-06-24 19:56:09.959958', NULL);
INSERT INTO "public"."sys_config" VALUES (17, '三维模块地址', 'system.geocsene.url', '', 1, '{  "externalUrl": "http://kcy.gdadri.com:8091/#/home",  "internalUrl": "http://kcy.gdadri.com:8091/#/home"   }', 'Y', 'admin', '2024-06-26 20:02:10.435163', NULL, NULL, NULL);
INSERT INTO "public"."sys_config" VALUES (15, '安卓下载路径', 'system.app.android', '/profile/upload/2024/07/01/__UNI__ACAA7E5_0701113551_20240701114448A001.apk', 1, '/profile/android/app.apk', 'Y', 'admin', '2024-06-02 21:27:02.285049', 'admin', '2024-07-01 11:45:06.788427', NULL);
INSERT INTO "public"."sys_config" VALUES (16, '苹果下载路径', 'system.app.ios', '', 1, 'https://www.pgyer.com/O8wxQgzh', 'Y', 'admin', '2024-06-02 21:27:20.237763', 'admin', '2024-07-01 11:47:41.677342', NULL);

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_dept";
CREATE TABLE "public"."sys_dept" (
  "dept_id" int8 NOT NULL DEFAULT nextval('sys_dept_dept_id_seq'::regclass),
  "parent_id" int8 DEFAULT 0,
  "ancestors" varchar(50) COLLATE "pg_catalog"."default",
  "dept_name" varchar(30) COLLATE "pg_catalog"."default",
  "order_num" int4,
  "leader" varchar(20) COLLATE "pg_catalog"."default",
  "phone" varchar(11) COLLATE "pg_catalog"."default",
  "email" varchar(50) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "del_flag" char(1) COLLATE "pg_catalog"."default" DEFAULT 0,
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."sys_dept"."dept_id" IS '部门id';
COMMENT ON COLUMN "public"."sys_dept"."parent_id" IS '父部门id';
COMMENT ON COLUMN "public"."sys_dept"."ancestors" IS '祖级列表';
COMMENT ON COLUMN "public"."sys_dept"."dept_name" IS '部门名称';
COMMENT ON COLUMN "public"."sys_dept"."order_num" IS '显示顺序';
COMMENT ON COLUMN "public"."sys_dept"."leader" IS '负责人';
COMMENT ON COLUMN "public"."sys_dept"."phone" IS '联系电话';
COMMENT ON COLUMN "public"."sys_dept"."email" IS '邮箱';
COMMENT ON COLUMN "public"."sys_dept"."status" IS '部门状态（0正常 1停用）';
COMMENT ON COLUMN "public"."sys_dept"."del_flag" IS '删除标志（0代表存在 2代表删除）';
COMMENT ON COLUMN "public"."sys_dept"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_dept"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_dept"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_dept"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_dept" IS '部门表';

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO "public"."sys_dept" VALUES (105, 101, '0,100,101', '测试部门', 3, '优土优木', '15888888888', 'utum@qq.com', '0', '2', 'admin', '2021-05-26 18:56:27', '', NULL);
INSERT INTO "public"."sys_dept" VALUES (103, 101, '0,100,101', '研发部门', 1, '优土优木', '15888888888', 'utum@qq.com', '0', '2', 'admin', '2021-05-26 18:56:27', 'admin', '2021-05-27 09:05:25.083296');
INSERT INTO "public"."sys_dept" VALUES (101, 100, '0,100', '武汉总公司', 1, '优土优木', '15888888888', 'utum@qq.com', '0', '2', 'admin', '2021-05-26 18:56:27', 'admin', '2024-06-05 13:56:55.789332');
INSERT INTO "public"."sys_dept" VALUES (100, 0, '0', '优土优木科技', 0, '优土优木', '15888888888', 'utum@qq.com', '0', '2', 'admin', '2021-05-26 18:56:27', 'admin', '2021-05-27 10:00:30.143076');
INSERT INTO "public"."sys_dept" VALUES (-1, 0, '0', '广东省建筑设计研究院有限公司', 0, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (1, -1, '0,-1', '内部架构', 1, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (2, -1, '0,-1', '第三方公司', 2, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (15, 14, '0', '开发部', 1, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (18, 1, '0,-1,1', '勘测一所', 1, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (19, 1, '0,-1,1', '勘测二所', 2, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (21, 20, '0', '勘测一所', 1, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (22, 20, '0', '勘测二所', 2, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (24, 2, '0,-1,2', '优土优木科技', 1, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (25, 24, '0,-1,2,24', '开发部', 1, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (26, 1, '0,-1,1', '总师室', 3, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (27, 1, '0,-1,1', '办公室', 4, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (29, 1, '0,-1,1', '物探所', 5, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');
INSERT INTO "public"."sys_dept" VALUES (30, 1, '0,-1,1', '检测鉴定所', 6, '', '', '', '0', '0', 'admin', '2024-03-01 00:00:00', 'admin', '2024-03-01 00:00:00');

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_dict_data";
CREATE TABLE "public"."sys_dict_data" (
  "dict_code" int8 NOT NULL DEFAULT nextval('sys_dict_data_dict_code_seq'::regclass),
  "dict_sort" int4,
  "dict_label" varchar(100) COLLATE "pg_catalog"."default",
  "dict_value" varchar(100) COLLATE "pg_catalog"."default",
  "dict_type" varchar(100) COLLATE "pg_catalog"."default",
  "css_class" varchar(100) COLLATE "pg_catalog"."default",
  "list_class" varchar(100) COLLATE "pg_catalog"."default",
  "is_default" char(1) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(20000) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_dict_data"."dict_code" IS '字典编码';
COMMENT ON COLUMN "public"."sys_dict_data"."dict_sort" IS '字典排序';
COMMENT ON COLUMN "public"."sys_dict_data"."dict_label" IS '字典标签';
COMMENT ON COLUMN "public"."sys_dict_data"."dict_value" IS '字典键值';
COMMENT ON COLUMN "public"."sys_dict_data"."dict_type" IS '字典类型';
COMMENT ON COLUMN "public"."sys_dict_data"."css_class" IS '样式属性（其他样式扩展）';
COMMENT ON COLUMN "public"."sys_dict_data"."list_class" IS '表格回显样式';
COMMENT ON COLUMN "public"."sys_dict_data"."is_default" IS '是否默认（Y是 N否）';
COMMENT ON COLUMN "public"."sys_dict_data"."status" IS '状态（0正常 1停用）';
COMMENT ON COLUMN "public"."sys_dict_data"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_dict_data"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_dict_data"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_dict_data"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_dict_data"."remark" IS '备注';
COMMENT ON TABLE "public"."sys_dict_data" IS '字典数据表';

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO "public"."sys_dict_data" VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '性别男');
INSERT INTO "public"."sys_dict_data" VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '性别女');
INSERT INTO "public"."sys_dict_data" VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '性别未知');
INSERT INTO "public"."sys_dict_data" VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '显示菜单');
INSERT INTO "public"."sys_dict_data" VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '隐藏菜单');
INSERT INTO "public"."sys_dict_data" VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '正常状态');
INSERT INTO "public"."sys_dict_data" VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '停用状态');
INSERT INTO "public"."sys_dict_data" VALUES (8, 1, '正常', '0', 'sys_job_status', '', 'primary', 'Y', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '正常状态');
INSERT INTO "public"."sys_dict_data" VALUES (9, 2, '暂停', '1', 'sys_job_status', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '停用状态');
INSERT INTO "public"."sys_dict_data" VALUES (10, 1, '默认', 'DEFAULT', 'sys_job_group', '', '', 'Y', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '默认分组');
INSERT INTO "public"."sys_dict_data" VALUES (11, 2, '系统', 'SYSTEM', 'sys_job_group', '', '', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '系统分组');
INSERT INTO "public"."sys_dict_data" VALUES (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '系统默认是');
INSERT INTO "public"."sys_dict_data" VALUES (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '系统默认否');
INSERT INTO "public"."sys_dict_data" VALUES (14, 1, '通知', '1', 'sys_notice_type', '', 'warning', 'Y', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '通知');
INSERT INTO "public"."sys_dict_data" VALUES (15, 2, '公告', '2', 'sys_notice_type', '', 'success', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '公告');
INSERT INTO "public"."sys_dict_data" VALUES (16, 1, '正常', '0', 'sys_notice_status', '', 'primary', 'Y', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '正常状态');
INSERT INTO "public"."sys_dict_data" VALUES (17, 2, '关闭', '1', 'sys_notice_status', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '关闭状态');
INSERT INTO "public"."sys_dict_data" VALUES (18, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '新增操作');
INSERT INTO "public"."sys_dict_data" VALUES (19, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '修改操作');
INSERT INTO "public"."sys_dict_data" VALUES (20, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '删除操作');
INSERT INTO "public"."sys_dict_data" VALUES (21, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '授权操作');
INSERT INTO "public"."sys_dict_data" VALUES (22, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '导出操作');
INSERT INTO "public"."sys_dict_data" VALUES (23, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '导入操作');
INSERT INTO "public"."sys_dict_data" VALUES (24, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '强退操作');
INSERT INTO "public"."sys_dict_data" VALUES (25, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '生成操作');
INSERT INTO "public"."sys_dict_data" VALUES (26, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '清空操作');
INSERT INTO "public"."sys_dict_data" VALUES (27, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '正常状态');
INSERT INTO "public"."sys_dict_data" VALUES (28, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', '0', 'admin', '2024-06-21 09:39:44.232246', '', NULL, '停用状态');
INSERT INTO "public"."sys_dict_data" VALUES (29, 0, '理正8.5', 'LZV85DataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-05-06 10:16:22.68132', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (30, 0, '理正9.0', 'LZV90DataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-05-06 10:16:45.148525', 'admin', '2024-05-06 19:02:27.969173', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (31, 0, '土样', '土层', 'zk_sampling_stratum', NULL, 'default', NULL, '0', 'admin', '2024-05-06 10:55:58.486715', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (32, 0, '岩样', '岩层', 'zk_sampling_stratum', NULL, 'default', NULL, '0', 'admin', '2024-05-06 10:56:10.655641', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (33, 0, '钻孔柱状图', 'BoreholeLogDataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-05-06 10:57:05.875977', 'admin', '2024-05-06 19:02:35.438511', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (47, 0, '回转式钻机', '回转式钻机', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:03:58.507405', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (48, 0, '冲击式钻机', '冲击式钻机', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:04:12.495496', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (49, 0, '冲击回转式钻机', '冲击回转式钻机', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:04:19.348332', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (50, 0, '震动钻机', '震动钻机', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:04:24.738653', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (51, 0, '复合钻机', '复合钻机', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:04:30.932448', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (52, 0, '麻花钻机', '麻花钻机', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:04:37.828301', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (53, 0, '静力触探车', '静力触探车', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:04:43.425603', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (54, 0, '其他', '其他', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:04:49.823965', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (55, 0, '绳索取芯钻机', '绳索取芯钻机', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:04:55.988304', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (56, 0, 'TK - 3型钻机', 'TK - 3型钻机', 'drilling_rig_type', NULL, 'default', NULL, '0', 'admin', '2024-05-08 15:05:05.08937', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (57, 0, '土层', '土层', 'layer_type', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:21:39.20527', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (58, 0, '岩层', '岩层', 'layer_type', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:21:49.089179', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (59, 0, '空洞', '空洞', 'layer_type', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:21:56.054982', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (60, 0, '覆盖物', '覆盖物', 'layer_type', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:22:02.644218', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (76, 0, '褐黄', '褐黄', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:30:29.250115', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (77, 0, '褐', '褐', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:30:36.992214', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (78, 0, '黄褐', '黄褐', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:30:42.549214', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (79, 0, '黄', '黄', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:30:48.561516', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (80, 0, '暗黄', '暗黄', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:30:53.775169', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (81, 0, '浅黄', '浅黄', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:30:58.837203', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (82, 0, '灰褐', '灰褐', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:31:06.274462', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (84, 0, '灰', '灰', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:31:25.713319', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (87, 0, '黑', '黑', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:31:43.826852', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (88, 0, '棕红', '棕红', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:31:51.175491', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (89, 0, '灰白', '灰白', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:31:55.605257', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (92, 0, '稍密', '稍密', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:32:10.217989', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (93, 0, '杂色', '杂色', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:32:41.60139', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (99, 0, '坚硬', '坚硬', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:34:17.760711', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (100, 0, '可塑', '可塑', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:34:22.878254', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (101, 0, '软塑', '软塑', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:34:28.075475', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (102, 0, '流塑', '流塑', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:34:33.522104', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (70, 0, '黄土状粉质黏土', '黄土状粉质黏土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:28:19.201868', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (71, 0, '黄土状粉土', '黄土状粉土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:28:24.111647', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (75, 0, '垃圾土', '垃圾土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:29:11.187576', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (83, 0, '棕褐', '棕褐', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:31:20.132344', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (85, 0, '深灰', '深灰', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:31:31.415077', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (86, 0, '灰黑', '灰黑', 'layer_color', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:31:38.261139', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (94, 0, '松散', '松散', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:33:51.898824', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (95, 0, '稍密', '稍密', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:33:57.752757', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (96, 0, '中密', '中密', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:34:03.663065', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (97, 0, '密实', '密实', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:34:08.332174', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (98, 0, '很密', '很密', 'layer_state', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:34:12.579615', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (103, 0, '稍湿', '稍湿', 'layer_humidity', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:35:21.533638', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (104, 0, '湿', '湿', 'layer_humidity', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:35:26.88238', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (105, 0, '很湿', '很湿', 'layer_humidity', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:35:32.055955', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (106, 0, '饱和', '饱和', 'layer_humidity', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:35:36.41493', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (107, 0, 'ml 人工填土', 'ml 人工填土', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:36:35.693682', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (108, 0, 'pd 植物层', 'pd 植物层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:36:41.354789', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (109, 0, 'al 冲击层', 'al 冲击层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:36:46.515922', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (110, 0, 'pl 洪积层', 'pl 洪积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:36:51.709522', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (111, 0, 'dl 坡积层', 'dl 坡积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:36:56.845082', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (112, 0, 'el 残积层', 'el 残积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:01.082708', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (113, 0, 'eol 风积层', 'eol 风积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:07.568638', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (114, 0, 'l 湖积层', 'l 湖积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:12.325849', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (115, 0, 'h 沼泽沉积层', 'h 沼泽沉积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:17.635913', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (116, 0, 'm 海相沉积层', 'm 海相沉积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:22.395405', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (117, 0, 'mc 海陆交互相沉积层', 'mc 海陆交互相沉积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:28.798848', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (118, 0, 'gl 冰积层', 'gl 冰积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:37.539188', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (119, 0, 'fgl 冰水沉积层', 'fgl 冰水沉积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:47.006438', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (120, 0, 'b 火山堆积层', 'b 火山堆积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:51.589972', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (121, 0, 'col 崩积层', 'col 崩积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:37:56.019084', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (122, 0, 'del 滑坡堆积层', 'del 滑坡堆积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:38:01.105539', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (123, 0, 'set 泥石流堆积层', 'set 泥石流堆积层', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:38:06.510495', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (124, 0, 'o 生物堆积', 'o 生物堆积', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:38:12.139852', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (125, 0, 'ch 化学堆积物', 'ch 化学堆积物', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:38:17.098503', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (126, 0, 'pr 成因不明沉积', 'pr 成因不明沉积', 'layer_origin', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:38:22.847029', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (127, 0, '未风化', '未风化', 'weathering_degree', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:39:57.110674', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (128, 0, '微风化', '微风化', 'weathering_degree', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:40:03.597072', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (129, 0, '中风化', '中风化', 'weathering_degree', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:40:08.490557', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (130, 0, '强风化', '强风化', 'weathering_degree', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:40:14.384685', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (131, 0, '全风化', '全风化', 'weathering_degree', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:40:19.81365', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (132, 0, '完整', '完整', 'layer_completeness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:41:38.316445', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (133, 0, '较完整', '较完整', 'layer_completeness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:41:43.282186', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (134, 0, '较破碎', '较破碎', 'layer_completeness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:41:48.464881', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (135, 0, '破碎', '破碎', 'layer_completeness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:41:52.893231', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (136, 0, '极破碎', '极破碎', 'layer_completeness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:41:58.331679', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (137, 0, '坚硬岩', '坚硬岩', 'layer_hardness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:42:38.554716', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (138, 0, '较硬岩', '较硬岩', 'layer_hardness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:42:44.498408', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (139, 0, '较软岩', '较软岩', 'layer_hardness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:42:49.445549', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (140, 0, '软岩', '软岩', 'layer_hardness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:42:54.315518', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (141, 0, '极软岩', '极软岩', 'layer_hardness', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:42:59.545749', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (61, 0, '断层泥', '断层泥', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:27:12.512708', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (62, 0, '耕植土', '耕植土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:27:27.168062', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (63, 0, '杂填土', '杂填土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:27:33.165608', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (64, 0, '素填土', '素填土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:27:39.850762', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (65, 0, '冲填土', '冲填土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:27:45.144221', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (66, 0, '红黏土', '红黏土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:27:50.853555', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (67, 0, '次生红黏土', '次生红黏土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:27:56.17308', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (68, 0, '矿渣', '矿渣', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:28:06.815628', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (69, 0, '黄土', '黄土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:28:12.485124', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (72, 0, '黄土状粉土', '黄土状粉土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:28:37.474094', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (73, 0, '泥炭土', '泥炭土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:28:44.687159', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (74, 0, '污染土', '污染土', 'layer_name_tu', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:29:02.207969', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (142, 0, '角砾岩', '角砾岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:57:32.110478', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (143, 0, '砾岩', '砾岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:57:38.771762', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (144, 0, '砂砾岩', '砂砾岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:57:43.704892', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (145, 0, '砂岩', '砂岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:57:48.375484', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (146, 0, '泥质粉砂岩', '泥质粉砂岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:57:53.877074', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (147, 0, '粉砂质泥岩', '粉砂质泥岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:57:58.852119', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (148, 0, '粉砂岩', '粉砂岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:03.368981', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (149, 0, '细砂岩', '细砂岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:07.511314', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (150, 0, '中砂岩', '中砂岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:12.309379', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (151, 0, '粗砂岩', '粗砂岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:17.091833', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (152, 0, '页岩', '页岩', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:21.248709', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (153, 0, '泥岩（黏土岩）', '泥岩（黏土岩）', 'layer_name_yan', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:26.654978', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (154, 0, '土洞', '土洞', 'layer_name_kd', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:44.239071', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (155, 0, '溶洞-空洞', '溶洞-空洞', 'layer_name_kd', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:52.859717', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (156, 0, '溶洞-半填充', '溶洞-半填充', 'layer_name_kd', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:58:57.321981', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (157, 0, '溶洞-全填充', '溶洞-全填充', 'layer_name_kd', NULL, 'default', NULL, '0', 'admin', '2024-05-09 11:59:01.863265', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (158, 0, 'Q43	显生宇新生界第四系上全新统', 'Q43	显生宇新生界第四系上全新统', 'layer_age', NULL, 'default', NULL, '0', 'admin', '2024-05-09 12:59:47.153266', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (159, 0, 'Q41	显生宇新生界第四系下全新统', 'Q41	显生宇新生界第四系下全新统', 'layer_age', NULL, 'default', NULL, '0', 'admin', '2024-05-09 12:59:52.078721', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (160, 0, 'Q42	显生宇新生界第四系中全新统', 'Q42	显生宇新生界第四系中全新统', 'layer_age', NULL, 'default', NULL, '0', 'admin', '2024-05-09 12:59:59.435657', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (161, 0, 'Q3	显生宇新生界第四系上更新统', 'Q3	显生宇新生界第四系上更新统', 'layer_age', NULL, 'default', NULL, '0', 'admin', '2024-05-09 13:00:05.655711', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (162, 0, 'Q2	显生宇新生界第四系中更新统', 'Q2	显生宇新生界第四系中更新统', 'layer_age', NULL, 'default', NULL, '0', 'admin', '2024-05-09 13:00:10.541452', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (163, 0, 'Q1	显生宇新生界第四系下更新统', 'Q1	显生宇新生界第四系下更新统', 'layer_age', NULL, 'default', NULL, '0', 'admin', '2024-05-09 13:00:17.267817', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (164, 0, 'N2	显生宇新生界新近系上新统', 'N2	显生宇新生界新近系上新统', 'layer_age', NULL, 'default', NULL, '0', 'admin', '2024-05-09 13:00:23.960603', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (165, 0, 'N1	显生宇新生界新近系中新统', 'N1	显生宇新生界新近系中新统', 'layer_age', NULL, 'default', NULL, '0', 'admin', '2024-05-09 13:00:28.990069', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (170, 0, '未开始', '0', 'borehole_status', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:33:43.659062', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (171, 0, '进行中', '1', 'borehole_status', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:33:49.486798', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (172, 0, '审核中', '2', 'borehole_status', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:34:09.806183', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (173, 0, '已完成', '3', 'borehole_status', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:34:16.907112', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (174, 0, '取土试样钻孔', '取土试样钻孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:34:52.787249', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (175, 0, '取水试样钻孔', '取水试样钻孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:34:57.489294', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (176, 0, '标准贯入试验孔', '标准贯入试验孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:35:03.974755', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (177, 0, '圆锥动力触探试验孔', '圆锥动力触探试验孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:35:10.604592', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (178, 0, '十字板剪切试验孔', '十字板剪切试验孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:35:23.422407', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (179, 0, '波速试验孔', '波速试验孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:35:30.285025', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (180, 0, '旁压试验孔', '旁压试验孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:35:41.016201', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (181, 0, '电阻率测试孔', '电阻率测试孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 10:35:50.140373', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (182, 0, '鉴别孔', '鉴别孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:01:54.796099', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (183, 0, '地温测试孔', '地温测试孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:02:12.612599', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (184, 0, '物探点', '物探点', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:02:21.658216', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (185, 0, '取土、取水试样钻孔', '取土、取水试样钻孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:02:31.326166', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (186, 0, '取土标贯钻孔', '取土标贯钻孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:02:38.417209', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (187, 0, '取土、取水标贯钻孔', '取土、取水标贯钻孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:02:46.060064', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (188, 0, '抽水试验孔', '抽水试验孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:02:52.140413', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (189, 0, '注水试验孔', '注水试验孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:02:59.078103', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (190, 0, '压水试验孔', '压水试验孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:03:05.420729', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (191, 0, '长期观测孔', '长期观测孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:03:12.407451', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (192, 0, '探井', '探井', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:03:19.499612', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (193, 0, '探槽（坑）', '探槽（坑）', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:03:34.38903', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (194, 0, '取土井孔', '取土井孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:03:40.736351', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (195, 0, '取水井孔', '取水井孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:03:48.868351', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (196, 0, '取土、取水井孔', '取土、取水井孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:03:54.880469', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (197, 0, '静力触探孔', '静力触探孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:04:01.282784', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (198, 0, '标准贯入孔', '标准贯入孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:04:07.323694', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (199, 0, '取土样钻孔', '取土样钻孔', 'borehole_type', NULL, 'default', NULL, '0', 'admin', '2024-05-11 16:04:17.148377', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (200, 0, '钻进', '钻进', 'round_trip_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:36:06.066061', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (201, 0, '取样', '取样', 'round_trip_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:36:11.824602', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (202, 0, '标贯', '标贯', 'round_trip_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:36:17.918799', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (203, 0, '动探', '动探', 'round_trip_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:36:24.555534', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (204, 0, '回转钻进（水钻）', '回转钻进（水钻）', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:37:45.336455', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (205, 0, '回转钻进（干钻）', '回转钻进（干钻）', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:37:50.063159', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (206, 0, '冲击钻进', '冲击钻进', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:37:54.443594', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (207, 0, '震动钻进', '震动钻进', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:37:59.697708', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (208, 0, '冲洗钻进', '冲洗钻进', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:38:04.411475', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (209, 0, '洛阳铲', '洛阳铲', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:38:13.724532', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (210, 0, '勺型铲', '勺型铲', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:38:18.370887', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (211, 0, '人工挖土', '人工挖土', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:38:23.471927', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (212, 0, '动探', '动探', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:38:28.749082', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (213, 0, '标贯', '标贯', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:38:34.867232', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (214, 0, '取样', '取样', 'drilling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:38:40.752895', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (215, 0, '套管', '套管', 'dado_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:41:33.032557', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (216, 0, '泥浆', '泥浆', 'dado_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:41:38.742432', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (217, 0, '冲筒', '冲筒', 'drilling_tool_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:43:22.17008', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (218, 0, '抽砂筒', '抽砂筒', 'drilling_tool_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:43:26.831682', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (219, 0, '复合片', '复合片', 'drilling_tool_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:43:32.652646', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (220, 0, '合金', '合金', 'drilling_tool_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:43:38.146241', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (221, 0, '金刚石', '金刚石', 'drilling_tool_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:43:43.21644', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (222, 0, '三牙轮', '三牙轮', 'drilling_tool_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:43:49.05489', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (223, 0, 'PDC聚晶金刚石复合片', 'PDC聚晶金刚石复合片', 'drilling_tool_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 13:43:53.803531', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (225, 0, '标贯', '标贯', 'insitu_test_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 18:16:06.265297', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (226, 0, '动探', '动探', 'insitu_test_type', NULL, 'default', NULL, '0', 'admin', '2024-05-13 18:16:13.215475', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (227, 0, '土样', '土样', 'sampling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:45:06.345511', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (228, 0, '岩样', '岩样', 'sampling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:45:13.574957', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (229, 0, '水样', '水样', 'sampling_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:45:18.957078', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (230, 0, '原状土样', '原状土样', 'soil_sample_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:58:10.869066', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (231, 0, '砂样', '砂样', 'soil_sample_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:58:15.25729', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (232, 0, '扰动样', '扰动样', 'soil_sample_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:58:20.05648', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (233, 0, '地表水', '地表水', 'water_sample_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:59:05.940851', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (234, 0, '钻孔水', '钻孔水', 'water_sample_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:59:09.795108', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (235, 0, '潜水', '潜水', 'water_sample_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:59:14.496779', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (236, 0, '承压水', '承压水', 'water_sample_type', NULL, 'default', NULL, '0', 'admin', '2024-05-14 09:59:19.182355', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (237, 0, '原状土', '原状土', 'hole_sealing_material', NULL, 'default', NULL, '0', 'admin', '2024-05-14 19:39:39.844633', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (238, 0, '黄泥球', '黄泥球', 'hole_sealing_material', NULL, 'default', NULL, '0', 'admin', '2024-05-14 19:40:10.191451', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (239, 0, '水泥浆', '水泥浆', 'hole_sealing_material', NULL, 'default', NULL, '0', 'admin', '2024-05-14 19:40:25.303025', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (240, 0, '水玻璃', '水玻璃', 'hole_sealing_material', NULL, 'default', NULL, '0', 'admin', '2024-05-14 19:40:32.882244', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (241, 0, '黏土球', '黏土球', 'hole_sealing_material', NULL, 'default', NULL, '0', 'admin', '2024-05-14 19:41:00.408263', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (242, 0, '混凝土', '混凝土', 'hole_sealing_material', NULL, 'default', NULL, '0', 'admin', '2024-05-14 19:41:08.084951', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (243, 0, '岩土工程钻探Pdf', 'DrillingExplorationCatalogPdfDataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-05-15 10:15:38.527701', 'admin', '2024-05-15 10:52:14.296853', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (244, 0, '岩土工程钻探Excel', 'DrillingExplorationCatalogExcelDataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-05-15 10:52:39.247357', 'admin', '2024-05-15 10:59:35.999378', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (245, 1, '铁路', '铁路', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:11:45.131268', 'admin', '2024-05-07 18:11:50.139547', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (246, 2, '市政', '市政', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:12:08.537073', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (247, 6, '规划', '规划', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:13:18.708618', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (248, 8, '房建', '房建', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:13:39.531996', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (249, 3, '地铁', '地铁', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:11:30.734839', 'admin', '2024-05-07 18:26:20.389029', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (250, 4, '公路', '公路', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:12:26.532377', 'admin', '2024-05-07 18:26:23.969281', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (251, 5, '水运', '水运', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:12:40.523065', 'admin', '2024-05-07 18:26:27.777159', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (252, 7, '机场', '机场', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:13:05.2728', 'admin', '2024-05-07 18:26:35.69238', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (253, 9, '桥梁', '桥梁', 'uk_project_type', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:13:28.796242', 'admin', '2024-05-07 18:26:43.11747', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (254, 0, '未开始', '未开始', 'uk_project_status', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:23:06.347893', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (255, 1, '进行中', '进行中', 'uk_project_status', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:23:13.869526', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (256, 2, '暂停中', '暂停中', 'uk_project_status', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:23:34.236162', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (257, 3, '已结束', '已结束', 'uk_project_status', NULL, 'default', NULL, '0', 'admin', '2024-05-07 18:23:44.792812', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (258, 0, '勘探设备', '1', 'uk_device_type', NULL, 'default', NULL, '0', 'admin', '2024-05-09 14:11:15.578103', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (259, 1, '土木实验设备', '2', 'uk_device_type', NULL, 'default', NULL, '0', 'admin', '2024-05-09 14:11:27.320015', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (260, 0, '在线', '在线', 'uk_device_status', NULL, 'default', NULL, '0', 'admin', '2024-05-09 15:20:09.412787', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (261, 1, '离线', '离线', 'uk_device_status', NULL, 'default', NULL, '0', 'admin', '2024-05-09 15:20:17.987956', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (262, 0, '130mm', '130mm', 'drilling_tool_diameter', NULL, 'default', NULL, '0', 'admin', '2024-05-20 14:24:40.749475', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (263, 0, '110mm', '110mm', 'drilling_tool_diameter', NULL, 'default', NULL, '0', 'admin', '2024-05-20 14:24:46.909905', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (264, 0, '91mm', '91mm', 'drilling_tool_diameter', NULL, 'default', NULL, '0', 'admin', '2024-05-20 14:24:54.923642', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (265, 0, '标贯', '标贯', 'insitu_test_type_app', NULL, 'default', NULL, '0', 'admin', '2024-05-21 10:09:11.232334', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (266, 0, '动探-轻型', '动探-轻型', 'insitu_test_type_app', NULL, 'default', NULL, '0', 'admin', '2024-05-21 10:09:28.639107', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (267, 0, '动探-重型', '动探-重型', 'insitu_test_type_app', NULL, 'default', NULL, '0', 'admin', '2024-05-21 10:09:38.834137', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (268, 0, '动探-超重型', '动探-超重型', 'insitu_test_type_app', NULL, 'default', NULL, '0', 'admin', '2024-05-21 10:09:46.623049', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (269, 0, '厚壁取土器', '厚壁取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:02:20.572119', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (270, 0, '厚壁敞口取土器', '厚壁敞口取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:02:27.479238', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (271, 0, '敞口薄壁取土器', '敞口薄壁取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:02:37.371207', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (272, 0, '自由活塞薄壁取土器', '自由活塞薄壁取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:02:42.359919', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (273, 0, '固定活塞薄壁取土器', '固定活塞薄壁取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:02:47.405492', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (274, 0, '水压固定活塞取土器', '水压固定活塞取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:02:51.836829', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (275, 0, '束节式取土器', '束节式取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:02:56.641331', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (276, 0, '黄土取土器', '黄土取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:03:06.857594', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (277, 0, '三重管单动回转取土器', '三重管单动回转取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:03:13.541072', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (278, 0, '三重管双动回转取土器', '三重管双动回转取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:03:22.441308', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (279, 0, '内置环刀取土器', '内置环刀取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:03:30.210818', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (280, 0, '岩芯钻头', '岩芯钻头', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:03:35.49739', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (281, 0, '回转取土器', '回转取土器', 'sampling_tool', NULL, 'default', NULL, '0', 'admin', '2024-05-21 12:03:41.167349', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (282, 0, '默认模板', '{   "templateCode": "1",   "templateName": "默认模板",   "templateType": "系统模板",   "type": "钻孔柱状图" }', 'borehole_log_template', NULL, 'default', NULL, '0', 'admin', '2024-05-31 15:57:09.930577', 'admin', '2024-05-31 16:01:30.788365', NULL);
INSERT INTO "public"."sys_dict_data" VALUES (283, 0, '岩土', '岩土', 'authorityfile_type', NULL, 'default', NULL, '0', 'admin', '2024-06-01 15:48:57.108125', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (287, 0, '一般孔', '一般孔', 'bore_property', NULL, 'default', NULL, '0', 'admin', '2024-06-11 11:30:36.74668', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (288, 0, '控制孔', '控制孔', 'bore_property', NULL, 'default', NULL, '0', 'admin', '2024-06-11 11:30:43.169699', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (289, 0, '房建模板', '    { "templateCode": "2", "templateName": "房建模板", "templateType": "自定义模板", "type": "房建柱状图" }', 'borehole_log_template', NULL, 'default', NULL, '0', 'admin', '2024-06-11 20:40:11.745035', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (290, 0, '市政道路模板', '    { "templateCode": "3", "templateName": "市政道路模板", "templateType": "自定义模板", "type": "市政道路柱状图" }', 'borehole_log_template', NULL, 'default', NULL, '0', 'admin', '2024-06-12 09:59:27.233297', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (291, 0, '地铁模板', '{ "templateCode": "4", "templateName": "地铁模板", "templateType": "自定义模板", "type": "地铁柱状图" }', 'borehole_log_template', NULL, 'default', NULL, '0', 'admin', '2024-06-12 09:59:59.448465', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (292, 0, '房建柱状图', 'BoreholeLogHouseDataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-06-12 10:02:14.550715', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (293, 0, '市政道路柱状图', 'BoreholeLogRoadDataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-06-12 10:02:30.168768', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (294, 0, '地铁柱状图', 'BoreholeLogSubwayDataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-06-12 10:02:38.483599', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (295, 0, '岩芯照片', 'CorePhotoPdfDataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-06-17 14:09:34.619237', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (296, 0, '岩芯拼接照片', 'CorePhotoJointPdfDataExportServiceImpl', 'data_export_type', NULL, 'default', NULL, '0', 'admin', '2024-06-17 16:55:01.062907', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" VALUES (299, 0, '土样', '土样', 'test_entrust_type', '', 'default', NULL, '0', 'admin', '2024-06-14 11:23:23.130469', 'admin', '2024-06-18 15:53:35.470861', '{
  "setting": {
    "data": [
      [
         "野外编号\nNo.", "取样深度(m)","试样名称(按野外定名)","试样颜色","样品状态",
				 "土  工  试  验  项  目",null,null,null,null,null,null,null,null,null,null,null,null,null,null,
				 "备注",null
      ],
      [
        null,null,null,null,null,"常规","颗粒分析","固结系数","高压固结","固结快剪","无侧限","收缩试验","热物理","有机质","渗透试验","三轴试验","天然坡度","自由膨胀","收缩试验","备注",null,null
      ]
    ],
    "mergeCells": [

			{"row": 0, "col": 0, "rowspan": 2, "colspan": 1},
      {"row": 0, "col": 1, "rowspan": 2, "colspan": 1},
      {"row": 0, "col": 2, "rowspan":2, "colspan":1},
      {"row": 0, "col": 3, "rowspan":2, "colspan":1},
      {"row": 0, "col": 4, "rowspan":2, "colspan":1},

      {"row": 0, "col": 5, "rowspan":1, "colspan":15},
			{"row": 0, "col": 20, "rowspan":1, "colspan":2},
			{"row": 1, "col": 20, "rowspan":1, "colspan":2}
    ],
    "fixedColumnsLeft": 5,
    "fixedRowsTop": 2,
    "height": "76vh",
    "manualColumnMove": true,
    "licenseKey": "non-commercial-and-evaluation",
    "hiddenColumns": {
      "columns": [20,21]
    }
  },
  "row": 2,
"colNum":22,
  "col": 5
}');
INSERT INTO "public"."sys_dict_data" VALUES (300, 0, '岩样', '岩样', 'test_entrust_type', '', 'default', NULL, '0', 'admin', '2024-06-14 11:23:23.130469', 'admin', '2024-06-18 15:53:35.470861', '{
  "setting": {
    "data": [
      [
         "野外编号\nNo.", "取样深度(m)","样品名称\n(按野外定名)","试样\n颜色","单轴抗压强度(MPa)",null,null,
				"软化\n系数\nk","密度","热物理","点荷载","波速","特殊\n要求","备注",null
      ],
      [
        null,null,null,null,"天然","风干","饱和",null,null,null,null,null,null,null,null
      ]
    ],
    "mergeCells": [

			{"row": 0, "col": 0, "rowspan": 2, "colspan": 1},
      {"row": 0, "col": 1, "rowspan": 2, "colspan": 1},
      {"row": 0, "col": 2, "rowspan":2, "colspan":1},
      {"row": 0, "col": 3, "rowspan":2, "colspan":1},

      {"row": 0, "col": 4, "rowspan":1, "colspan":3},
			{"row": 0, "col": 13, "rowspan":2, "colspan":2},

			 {"row": 0, "col": 7, "rowspan":2, "colspan":1},
			  {"row": 0, "col": 8, "rowspan":2, "colspan":1},
				 {"row": 0, "col": 9, "rowspan":2, "colspan":1},
				 {"row": 0, "col": 10, "rowspan":2, "colspan":1},
				 {"row": 0, "col": 11, "rowspan":2, "colspan":1},
				 {"row": 0, "col": 12, "rowspan":2, "colspan":1}
    ],
    "fixedColumnsLeft": 4,
    "fixedRowsTop": 2,
    "height": "76vh",
    "manualColumnMove": true,
    "licenseKey": "non-commercial-and-evaluation",
    "hiddenColumns": {
      "columns": [13, 14]
    }
  },
  "row": 2,
"colNum":15,
  "col": 4
}');
INSERT INTO "public"."sys_dict_data" VALUES (301, 0, '水样', '水样', 'test_entrust_type', '', 'default', NULL, '0', 'admin', '2024-06-14 11:23:23.130469', 'admin', '2024-06-18 15:53:35.470861', '{
  "setting": {
    "data": [
      [
         "野外编号\nNo.", "取样深度(m)","取样\n日期","水样\n来源","水对混凝土结构腐蚀性",
				"特殊\n要求","备注",null
      ],
      [
        null,null,null,null,"pH值、Ca2+、Mg2+、Cl-、SO42-、HCO3-、CO32-、侵蚀性CO2、游离CO2、NH4+、OH-、总矿化度",null,null,null
      ]
    ],
    "mergeCells": [

			{"row": 0, "col": 0, "rowspan": 2, "colspan": 1},
      {"row": 0, "col": 1, "rowspan": 2, "colspan": 1},
      {"row": 0, "col": 2, "rowspan":2, "colspan":1},
      {"row": 0, "col": 3, "rowspan":2, "colspan":1},
			{"row": 0, "col": 5, "rowspan":2, "colspan":1},

      {"row": 0, "col": 6, "rowspan":2, "colspan":2}

    ],
    "fixedColumnsLeft": 4,
    "fixedRowsTop": 2,
    "height": "76vh",
    "manualColumnMove": true,
    "licenseKey": "non-commercial-and-evaluation",
    "hiddenColumns": {
      "columns": [6, 7]
    }
  },
  "row": 2,
"colNum":8,
  "col": 4
}');

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_dict_type";
CREATE TABLE "public"."sys_dict_type" (
  "dict_id" int8 NOT NULL DEFAULT nextval('sys_dict_type_dict_id_seq'::regclass),
  "dict_name" varchar(100) COLLATE "pg_catalog"."default",
  "dict_type" varchar(100) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(500) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_dict_type"."dict_id" IS '字典主键';
COMMENT ON COLUMN "public"."sys_dict_type"."dict_name" IS '字典名称';
COMMENT ON COLUMN "public"."sys_dict_type"."dict_type" IS '字典类型';
COMMENT ON COLUMN "public"."sys_dict_type"."status" IS '状态（0正常 1停用）';
COMMENT ON COLUMN "public"."sys_dict_type"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_dict_type"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_dict_type"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_dict_type"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_dict_type"."remark" IS '备注';
COMMENT ON TABLE "public"."sys_dict_type" IS '字典类型表';

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO "public"."sys_dict_type" VALUES (2, '菜单状态', 'sys_show_hide', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '菜单状态列表');
INSERT INTO "public"."sys_dict_type" VALUES (3, '系统开关', 'sys_normal_disable', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '系统开关列表');
INSERT INTO "public"."sys_dict_type" VALUES (4, '任务状态', 'sys_job_status', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '任务状态列表');
INSERT INTO "public"."sys_dict_type" VALUES (5, '任务分组', 'sys_job_group', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '任务分组列表');
INSERT INTO "public"."sys_dict_type" VALUES (6, '系统是否', 'sys_yes_no', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '系统是否列表');
INSERT INTO "public"."sys_dict_type" VALUES (7, '通知类型', 'sys_notice_type', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '通知类型列表');
INSERT INTO "public"."sys_dict_type" VALUES (8, '通知状态', 'sys_notice_status', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '通知状态列表');
INSERT INTO "public"."sys_dict_type" VALUES (9, '操作类型', 'sys_oper_type', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '操作类型列表');
INSERT INTO "public"."sys_dict_type" VALUES (10, '系统状态', 'sys_common_status', '0', 'admin', '2021-05-26 18:56:30', '', NULL, '登录状态列表');
INSERT INTO "public"."sys_dict_type" VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', '2021-05-26 18:56:30', 'admin', '2021-05-27 10:07:12.015926', '用户性别列表');
INSERT INTO "public"."sys_dict_type" VALUES (11, '数据导出类型', 'data_export_type', '0', 'admin', '2024-05-06 10:15:05.945364', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (12, '取样类型与地层对应', 'zk_sampling_stratum', '0', 'admin', '2024-05-06 10:55:41.951041', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (15, '钻机类型', 'drilling_rig_type', '0', 'admin', '2024-05-08 15:03:23.887623', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (16, '地层类型', 'layer_type', '0', 'admin', '2024-05-09 11:21:29.766813', 'admin', '2024-05-09 11:26:53.035664', NULL);
INSERT INTO "public"."sys_dict_type" VALUES (18, '地层颜色', 'layer_color', '0', 'admin', '2024-05-09 11:30:12.683119', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (19, '地层状态', 'layer_state', '0', 'admin', '2024-05-09 11:33:20.963219', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (20, '地层湿度', 'layer_humidity', '0', 'admin', '2024-05-09 11:35:12.578397', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (21, '地层成因', 'layer_origin', '0', 'admin', '2024-05-09 11:36:14.720757', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (22, '风化程度', 'weathering_degree', '0', 'admin', '2024-05-09 11:39:46.501865', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (23, '完整程度', 'layer_completeness', '0', 'admin', '2024-05-09 11:41:29.434314', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (24, '坚硬程度', 'layer_hardness', '0', 'admin', '2024-05-09 11:42:28.072478', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (17, '土层名称', 'layer_name_tu', '0', 'admin', '2024-05-09 11:26:41.605816', 'admin', '2024-05-09 11:56:41.998566', NULL);
INSERT INTO "public"."sys_dict_type" VALUES (25, '岩层名称', 'layer_name_yan', '0', 'admin', '2024-05-09 11:56:59.965137', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (26, '空洞名称', 'layer_name_kd', '0', 'admin', '2024-05-09 11:57:12.425206', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (27, '地层年代', 'layer_age', '0', 'admin', '2024-05-09 12:59:38.022558', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (30, '钻孔状态', 'borehole_status', '0', 'admin', '2024-05-11 10:33:29.766348', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (31, '钻孔类型', 'borehole_type', '0', 'admin', '2024-05-11 10:34:37.079138', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (32, '回次记录工作类型', 'round_trip_type', '0', 'admin', '2024-05-13 13:35:44.776095', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (33, '钻进方式', 'drilling_type', '0', 'admin', '2024-05-13 13:36:49.194276', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (34, '护臂类型', 'dado_type', '0', 'admin', '2024-05-13 13:40:47.412069', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (35, '钻具类型', 'drilling_tool_type', '0', 'admin', '2024-05-13 13:43:05.194325', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (36, '原位试验类型', 'insitu_test_type', '0', 'admin', '2024-05-13 18:15:54.842485', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (37, '取样类型', 'sampling_type', '0', 'admin', '2024-05-14 09:44:35.74467', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (38, '取土类型', 'soil_sample_type', '0', 'admin', '2024-05-14 09:58:02.309694', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (39, '取水类型', 'water_sample_type', '0', 'admin', '2024-05-14 09:59:00.200922', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (40, '终孔材料', 'hole_sealing_material', '0', 'admin', '2024-05-14 19:38:10.669089', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (41, '项目类型', 'uk_project_type', '0', 'admin', '2024-05-07 18:08:15.844952', NULL, NULL, '项目类型');
INSERT INTO "public"."sys_dict_type" VALUES (42, '项目状态', 'uk_project_status', '0', 'admin', '2024-05-07 18:22:35.873383', NULL, NULL, '项目状态');
INSERT INTO "public"."sys_dict_type" VALUES (43, '项目设备类型', 'uk_device_type', '0', 'admin', '2024-05-09 14:10:51.943504', NULL, NULL, '项目设备类型');
INSERT INTO "public"."sys_dict_type" VALUES (44, '设备状态', 'uk_device_status', '0', 'admin', '2024-05-09 15:19:44.031315', 'admin', '2024-05-09 15:19:53.459696', '设备状态');
INSERT INTO "public"."sys_dict_type" VALUES (45, '钻具直径', 'drilling_tool_diameter', '0', 'admin', '2024-05-20 14:24:30.299817', 'admin', '2024-05-20 15:00:04.915784', NULL);
INSERT INTO "public"."sys_dict_type" VALUES (46, '原位试验类型app', 'insitu_test_type_app', '0', 'admin', '2024-05-21 10:09:01.925519', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (47, '取样工具', 'sampling_tool', '0', 'admin', '2024-05-21 12:01:31.307025', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (48, '钻孔柱状图模板', 'borehole_log_template', '0', 'admin', '2024-05-31 15:56:44.573964', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (49, '规范文件类别', 'authorityfile_type', '0', 'admin', '2024-06-01 15:48:07.830016', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" VALUES (50, '实验委托类型', 'test_entrust_type', '0', 'admin', '2024-06-14 11:23:10.171892', NULL, NULL, NULL);

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_job";
CREATE TABLE "public"."sys_job" (
  "job_id" int8 NOT NULL DEFAULT nextval('sys_job_job_id_seq'::regclass),
  "job_name" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "job_group" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "invoke_target" varchar(500) COLLATE "pg_catalog"."default" NOT NULL,
  "cron_expression" varchar(255) COLLATE "pg_catalog"."default",
  "misfire_policy" varchar(20) COLLATE "pg_catalog"."default",
  "concurrent" char(1) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(500) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_job"."job_id" IS '任务ID';
COMMENT ON COLUMN "public"."sys_job"."job_name" IS '任务名称';
COMMENT ON COLUMN "public"."sys_job"."job_group" IS '任务组名';
COMMENT ON COLUMN "public"."sys_job"."invoke_target" IS '调用目标字符串';
COMMENT ON COLUMN "public"."sys_job"."cron_expression" IS 'cron执行表达式';
COMMENT ON COLUMN "public"."sys_job"."misfire_policy" IS '计划执行错误策略（1立即执行 2执行一次 3放弃执行）';
COMMENT ON COLUMN "public"."sys_job"."concurrent" IS '是否并发执行（0允许 1禁止）';
COMMENT ON COLUMN "public"."sys_job"."status" IS '状态（0正常 1暂停）';
COMMENT ON COLUMN "public"."sys_job"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_job"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_job"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_job"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_job"."remark" IS '备注信息';
COMMENT ON TABLE "public"."sys_job" IS '定时任务调度表';

-- ----------------------------
-- Records of sys_job
-- ----------------------------
INSERT INTO "public"."sys_job" VALUES (1, '系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams', '0/10 * * * * ?', '3', '1', '1', 'admin', '2021-05-26 18:56:31', '', NULL, '');
INSERT INTO "public"."sys_job" VALUES (2, '系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(''utum'')', '0/15 * * * * ?', '3', '1', '1', 'admin', '2021-05-26 18:56:31', '', NULL, '');
INSERT INTO "public"."sys_job" VALUES (3, '系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(''utum'', true, 2000L, 316.50D, 100)', '0/20 * * * * ?', '3', '1', '1', 'admin', '2021-05-26 18:56:31', '', NULL, '');

-- ----------------------------
-- Table structure for sys_job_log
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_job_log";
CREATE TABLE "public"."sys_job_log" (
  "job_log_id" int8 NOT NULL DEFAULT nextval('sys_job_log_job_log_id_seq'::regclass),
  "job_name" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "job_group" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "invoke_target" varchar(500) COLLATE "pg_catalog"."default" NOT NULL,
  "job_message" varchar(500) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "exception_info" varchar(2000) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."sys_job_log"."job_log_id" IS '任务日志ID';
COMMENT ON COLUMN "public"."sys_job_log"."job_name" IS '任务名称';
COMMENT ON COLUMN "public"."sys_job_log"."job_group" IS '任务组名';
COMMENT ON COLUMN "public"."sys_job_log"."invoke_target" IS '调用目标字符串';
COMMENT ON COLUMN "public"."sys_job_log"."job_message" IS '日志信息';
COMMENT ON COLUMN "public"."sys_job_log"."status" IS '执行状态（0正常 1失败）';
COMMENT ON COLUMN "public"."sys_job_log"."exception_info" IS '异常信息';
COMMENT ON COLUMN "public"."sys_job_log"."create_time" IS '创建时间';
COMMENT ON TABLE "public"."sys_job_log" IS '定时任务调度日志表';

-- ----------------------------
-- Records of sys_job_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_logininfor
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_logininfor";
CREATE TABLE "public"."sys_logininfor" (
  "info_id" int8 NOT NULL DEFAULT nextval('sys_logininfor_info_id_seq'::regclass),
  "user_name" varchar(50) COLLATE "pg_catalog"."default",
  "ipaddr" varchar(128) COLLATE "pg_catalog"."default",
  "login_location" varchar(255) COLLATE "pg_catalog"."default",
  "browser" varchar(50) COLLATE "pg_catalog"."default",
  "os" varchar(50) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "msg" varchar(255) COLLATE "pg_catalog"."default",
  "login_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."sys_logininfor"."info_id" IS '访问ID';
COMMENT ON COLUMN "public"."sys_logininfor"."user_name" IS '用户账号';
COMMENT ON COLUMN "public"."sys_logininfor"."ipaddr" IS '登录IP地址';
COMMENT ON COLUMN "public"."sys_logininfor"."login_location" IS '登录地点';
COMMENT ON COLUMN "public"."sys_logininfor"."browser" IS '浏览器类型';
COMMENT ON COLUMN "public"."sys_logininfor"."os" IS '操作系统';
COMMENT ON COLUMN "public"."sys_logininfor"."status" IS '登录状态（0成功 1失败）';
COMMENT ON COLUMN "public"."sys_logininfor"."msg" IS '提示消息';
COMMENT ON COLUMN "public"."sys_logininfor"."login_time" IS '访问时间';
COMMENT ON TABLE "public"."sys_logininfor" IS '系统访问记录';

-- ----------------------------
-- Records of sys_logininfor
-- ----------------------------
INSERT INTO "public"."sys_logininfor" VALUES (1, 'admin', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 10:42:33.56604');
INSERT INTO "public"."sys_logininfor" VALUES (2, 'admin', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 11:06:16.329684');
INSERT INTO "public"."sys_logininfor" VALUES (3, 'zhayi', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 11:10:09.696938');
INSERT INTO "public"."sys_logininfor" VALUES (4, 'zhayi', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 11:10:23.631715');
INSERT INTO "public"."sys_logininfor" VALUES (5, 'admin', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 11:10:29.380308');
INSERT INTO "public"."sys_logininfor" VALUES (6, 'admin', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 11:20:40.913682');
INSERT INTO "public"."sys_logininfor" VALUES (7, 'zhayi', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 11:20:46.261933');
INSERT INTO "public"."sys_logininfor" VALUES (34, 'zhayi', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 15:28:00.125108');
INSERT INTO "public"."sys_logininfor" VALUES (35, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-06-24 15:30:05.119586');
INSERT INTO "public"."sys_logininfor" VALUES (36, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码错误', '2024-06-24 15:30:12.525203');
INSERT INTO "public"."sys_logininfor" VALUES (37, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 15:30:14.989761');
INSERT INTO "public"."sys_logininfor" VALUES (38, 'zhayi', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 15:32:01.986951');
INSERT INTO "public"."sys_logininfor" VALUES (39, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 15:32:07.341409');
INSERT INTO "public"."sys_logininfor" VALUES (40, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 15:46:19.233159');
INSERT INTO "public"."sys_logininfor" VALUES (41, 'zhayi', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 15:46:27.866087');
INSERT INTO "public"."sys_logininfor" VALUES (42, 'zhayi', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 15:46:46.468682');
INSERT INTO "public"."sys_logininfor" VALUES (43, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 19:38:55.387103');
INSERT INTO "public"."sys_logininfor" VALUES (44, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 19:48:39.106283');
INSERT INTO "public"."sys_logininfor" VALUES (45, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 19:49:51.699136');
INSERT INTO "public"."sys_logininfor" VALUES (46, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 19:54:58.962516');
INSERT INTO "public"."sys_logininfor" VALUES (47, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 19:55:21.858754');
INSERT INTO "public"."sys_logininfor" VALUES (48, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 19:56:30.147425');
INSERT INTO "public"."sys_logininfor" VALUES (49, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 19:56:44.776594');
INSERT INTO "public"."sys_logininfor" VALUES (50, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-24 19:57:29.300969');
INSERT INTO "public"."sys_logininfor" VALUES (51, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-24 19:57:45.371705');
INSERT INTO "public"."sys_logininfor" VALUES (52, 'zhayi', '2.0.15.100', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-24 20:18:58.952725');
INSERT INTO "public"."sys_logininfor" VALUES (53, 'zhayi', '2.0.15.100', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-06-24 20:21:02.688194');
INSERT INTO "public"."sys_logininfor" VALUES (54, 'admin', '2.0.15.100', 'XX XX', 'Chrome Mobile', 'Android Mobile', '1', '验证码错误', '2024-06-24 20:25:54.45939');
INSERT INTO "public"."sys_logininfor" VALUES (55, 'admin', '2.0.15.100', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-24 20:25:57.878291');
INSERT INTO "public"."sys_logininfor" VALUES (56, 'admin', '192.168.0.253', '内网IP', 'Apple WebKit', 'Mac OS X (iPhone)', '0', '登录成功', '2024-06-24 21:00:44.124951');
INSERT INTO "public"."sys_logininfor" VALUES (57, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 10:29:06.069859');
INSERT INTO "public"."sys_logininfor" VALUES (58, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 10:34:20.699855');
INSERT INTO "public"."sys_logininfor" VALUES (59, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 10:39:59.969475');
INSERT INTO "public"."sys_logininfor" VALUES (60, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 10:43:22.010979');
INSERT INTO "public"."sys_logininfor" VALUES (61, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 10:43:32.615624');
INSERT INTO "public"."sys_logininfor" VALUES (62, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 10:43:39.52403');
INSERT INTO "public"."sys_logininfor" VALUES (63, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 10:43:51.541088');
INSERT INTO "public"."sys_logininfor" VALUES (64, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 10:44:44.010284');
INSERT INTO "public"."sys_logininfor" VALUES (65, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 10:44:52.445312');
INSERT INTO "public"."sys_logininfor" VALUES (66, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-06-25 14:51:46.384718');
INSERT INTO "public"."sys_logininfor" VALUES (67, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 14:52:01.390914');
INSERT INTO "public"."sys_logininfor" VALUES (68, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 19:39:13.958818');
INSERT INTO "public"."sys_logininfor" VALUES (69, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 19:39:22.68694');
INSERT INTO "public"."sys_logininfor" VALUES (70, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 19:39:49.559492');
INSERT INTO "public"."sys_logininfor" VALUES (71, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 19:39:57.171075');
INSERT INTO "public"."sys_logininfor" VALUES (72, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 19:51:48.543917');
INSERT INTO "public"."sys_logininfor" VALUES (73, 'cq', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-06-25 19:53:11.988229');
INSERT INTO "public"."sys_logininfor" VALUES (74, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 20:00:10.233525');
INSERT INTO "public"."sys_logininfor" VALUES (75, 'cq', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '退出成功', '2024-06-25 20:17:31.667122');
INSERT INTO "public"."sys_logininfor" VALUES (76, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-06-25 20:17:38.517956');
INSERT INTO "public"."sys_logininfor" VALUES (77, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 20:21:14.612677');
INSERT INTO "public"."sys_logininfor" VALUES (78, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 20:21:22.3414');
INSERT INTO "public"."sys_logininfor" VALUES (79, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-25 20:57:12.063228');
INSERT INTO "public"."sys_logininfor" VALUES (80, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-25 20:57:18.970224');
INSERT INTO "public"."sys_logininfor" VALUES (81, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 09:12:26.000219');
INSERT INTO "public"."sys_logininfor" VALUES (82, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '退出成功', '2024-06-26 09:42:12.16329');
INSERT INTO "public"."sys_logininfor" VALUES (83, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-06-26 09:42:23.866194');
INSERT INTO "public"."sys_logininfor" VALUES (84, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 09:55:45.032244');
INSERT INTO "public"."sys_logininfor" VALUES (85, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 09:55:51.425978');
INSERT INTO "public"."sys_logininfor" VALUES (86, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '退出成功', '2024-06-26 09:59:49.703655');
INSERT INTO "public"."sys_logininfor" VALUES (87, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-06-26 09:59:58.422331');
INSERT INTO "public"."sys_logininfor" VALUES (88, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '退出成功', '2024-06-26 10:06:11.113684');
INSERT INTO "public"."sys_logininfor" VALUES (89, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '退出成功', '2024-06-26 10:06:11.113908');
INSERT INTO "public"."sys_logininfor" VALUES (90, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '退出成功', '2024-06-26 10:06:11.113671');
INSERT INTO "public"."sys_logininfor" VALUES (91, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-06-26 10:06:43.228532');
INSERT INTO "public"."sys_logininfor" VALUES (92, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-06-26 10:16:34.913212');
INSERT INTO "public"."sys_logininfor" VALUES (93, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '1', '验证码错误', '2024-06-26 10:16:46.907342');
INSERT INTO "public"."sys_logininfor" VALUES (94, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-26 10:16:51.089043');
INSERT INTO "public"."sys_logininfor" VALUES (95, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-26 10:34:24.640683');
INSERT INTO "public"."sys_logininfor" VALUES (96, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-06-26 10:41:53.964164');
INSERT INTO "public"."sys_logininfor" VALUES (97, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-26 10:42:07.203011');
INSERT INTO "public"."sys_logininfor" VALUES (98, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-06-26 10:42:14.265383');
INSERT INTO "public"."sys_logininfor" VALUES (101, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-26 10:44:49.420674');
INSERT INTO "public"."sys_logininfor" VALUES (102, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-26 10:59:54.421663');
INSERT INTO "public"."sys_logininfor" VALUES (104, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-26 11:23:33.833421');
INSERT INTO "public"."sys_logininfor" VALUES (99, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-06-26 10:42:35.13053');
INSERT INTO "public"."sys_logininfor" VALUES (100, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-06-26 10:44:42.183917');
INSERT INTO "public"."sys_logininfor" VALUES (103, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-06-26 11:23:24.621612');
INSERT INTO "public"."sys_logininfor" VALUES (105, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 11:37:46.924637');
INSERT INTO "public"."sys_logininfor" VALUES (106, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 11:37:51.744006');
INSERT INTO "public"."sys_logininfor" VALUES (107, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 13:35:45.355984');
INSERT INTO "public"."sys_logininfor" VALUES (108, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 13:36:03.98476');
INSERT INTO "public"."sys_logininfor" VALUES (109, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 14:26:49.613299');
INSERT INTO "public"."sys_logininfor" VALUES (110, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 14:26:59.85082');
INSERT INTO "public"."sys_logininfor" VALUES (111, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 14:33:15.001699');
INSERT INTO "public"."sys_logininfor" VALUES (112, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-06-26 14:34:34.451425');
INSERT INTO "public"."sys_logininfor" VALUES (113, 'admin', '59.173.70.119', 'XX XX', 'Chrome 12', 'Windows 10', '1', '验证码已失效', '2024-06-26 14:36:49.275277');
INSERT INTO "public"."sys_logininfor" VALUES (114, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 14:36:55.606365');
INSERT INTO "public"."sys_logininfor" VALUES (115, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 15:02:05.869795');
INSERT INTO "public"."sys_logininfor" VALUES (116, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 15:07:02.058095');
INSERT INTO "public"."sys_logininfor" VALUES (117, '18928875702', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 15:07:06.853229');
INSERT INTO "public"."sys_logininfor" VALUES (118, 'zhayi', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 15:07:25.720954');
INSERT INTO "public"."sys_logininfor" VALUES (119, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-06-26 15:07:30.797053');
INSERT INTO "public"."sys_logininfor" VALUES (120, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-06-26 15:07:34.174665');
INSERT INTO "public"."sys_logininfor" VALUES (121, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码错误', '2024-06-26 15:07:39.60236');
INSERT INTO "public"."sys_logininfor" VALUES (122, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-06-26 15:07:42.367008');
INSERT INTO "public"."sys_logininfor" VALUES (123, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-06-26 15:07:48.274805');
INSERT INTO "public"."sys_logininfor" VALUES (124, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 15:07:56.250772');
INSERT INTO "public"."sys_logininfor" VALUES (125, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 15:09:49.993343');
INSERT INTO "public"."sys_logininfor" VALUES (126, '15377186128', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 15:09:54.316479');
INSERT INTO "public"."sys_logininfor" VALUES (127, 'pengxiaopu', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 15:10:09.514419');
INSERT INTO "public"."sys_logininfor" VALUES (128, '15377186128', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 15:10:11.934835');
INSERT INTO "public"."sys_logininfor" VALUES (129, 'pengxiaopu', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 15:22:43.133443');
INSERT INTO "public"."sys_logininfor" VALUES (130, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 15:22:47.44631');
INSERT INTO "public"."sys_logininfor" VALUES (131, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 15:48:09.657241');
INSERT INTO "public"."sys_logininfor" VALUES (132, 'pengxiaopu', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-06-26 15:48:17.480449');
INSERT INTO "public"."sys_logininfor" VALUES (133, '15377186128', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 15:48:35.095245');
INSERT INTO "public"."sys_logininfor" VALUES (134, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:28:02.798315');
INSERT INTO "public"."sys_logininfor" VALUES (135, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:28:21.252866');
INSERT INTO "public"."sys_logininfor" VALUES (136, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:28:30.574099');
INSERT INTO "public"."sys_logininfor" VALUES (137, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:28:36.410833');
INSERT INTO "public"."sys_logininfor" VALUES (138, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:28:59.261634');
INSERT INTO "public"."sys_logininfor" VALUES (139, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:29:10.487465');
INSERT INTO "public"."sys_logininfor" VALUES (140, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:31:46.60475');
INSERT INTO "public"."sys_logininfor" VALUES (141, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:31:51.522539');
INSERT INTO "public"."sys_logininfor" VALUES (142, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:32:13.793297');
INSERT INTO "public"."sys_logininfor" VALUES (143, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:32:20.552757');
INSERT INTO "public"."sys_logininfor" VALUES (144, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:34:30.39247');
INSERT INTO "public"."sys_logininfor" VALUES (145, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:34:47.164524');
INSERT INTO "public"."sys_logininfor" VALUES (146, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:35:20.792699');
INSERT INTO "public"."sys_logininfor" VALUES (147, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:35:38.631049');
INSERT INTO "public"."sys_logininfor" VALUES (148, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:38:10.761059');
INSERT INTO "public"."sys_logininfor" VALUES (149, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:38:41.571081');
INSERT INTO "public"."sys_logininfor" VALUES (150, 'cq', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:43:33.712884');
INSERT INTO "public"."sys_logininfor" VALUES (151, 'cq', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:44:37.614641');
INSERT INTO "public"."sys_logininfor" VALUES (152, 'cq', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:44:40.702044');
INSERT INTO "public"."sys_logininfor" VALUES (153, 'utum', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:52:38.864226');
INSERT INTO "public"."sys_logininfor" VALUES (154, 'utum', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:52:56.996737');
INSERT INTO "public"."sys_logininfor" VALUES (155, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 16:58:37.750495');
INSERT INTO "public"."sys_logininfor" VALUES (156, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 16:58:46.906346');
INSERT INTO "public"."sys_logininfor" VALUES (157, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 17:05:11.806516');
INSERT INTO "public"."sys_logininfor" VALUES (158, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:05:18.158112');
INSERT INTO "public"."sys_logininfor" VALUES (159, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 17:05:26.747051');
INSERT INTO "public"."sys_logininfor" VALUES (160, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:05:34.785869');
INSERT INTO "public"."sys_logininfor" VALUES (161, 'cq', '2.0.15.100', 'XX XX', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:07:02.243721');
INSERT INTO "public"."sys_logininfor" VALUES (162, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 17:10:12.95354');
INSERT INTO "public"."sys_logininfor" VALUES (163, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:10:22.189231');
INSERT INTO "public"."sys_logininfor" VALUES (164, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 17:10:43.782072');
INSERT INTO "public"."sys_logininfor" VALUES (165, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:10:49.618379');
INSERT INTO "public"."sys_logininfor" VALUES (166, 'utum', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 17:20:40.85339');
INSERT INTO "public"."sys_logininfor" VALUES (167, 'admin', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:20:48.411547');
INSERT INTO "public"."sys_logininfor" VALUES (168, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 17:38:03.556674');
INSERT INTO "public"."sys_logininfor" VALUES (169, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:38:16.932965');
INSERT INTO "public"."sys_logininfor" VALUES (170, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 17:38:32.764651');
INSERT INTO "public"."sys_logininfor" VALUES (171, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:38:40.426763');
INSERT INTO "public"."sys_logininfor" VALUES (172, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 17:42:23.07272');
INSERT INTO "public"."sys_logininfor" VALUES (173, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码错误', '2024-06-26 17:42:30.742413');
INSERT INTO "public"."sys_logininfor" VALUES (174, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 17:42:36.637363');
INSERT INTO "public"."sys_logininfor" VALUES (175, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 18:20:02.744301');
INSERT INTO "public"."sys_logininfor" VALUES (176, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 18:20:13.246016');
INSERT INTO "public"."sys_logininfor" VALUES (177, 'pengxiaopu', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-26 19:12:58.038231');
INSERT INTO "public"."sys_logininfor" VALUES (178, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-26 19:13:03.806236');
INSERT INTO "public"."sys_logininfor" VALUES (179, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-28 13:47:21.140969');
INSERT INTO "public"."sys_logininfor" VALUES (180, 'cq', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-28 13:47:46.596361');
INSERT INTO "public"."sys_logininfor" VALUES (181, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-28 13:47:53.822687');
INSERT INTO "public"."sys_logininfor" VALUES (182, 'cq', '2.0.15.101', 'XX XX', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-28 13:49:03.054717');
INSERT INTO "public"."sys_logininfor" VALUES (183, 'cq', '2.0.15.101', 'XX XX', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-28 13:51:30.77776');
INSERT INTO "public"."sys_logininfor" VALUES (184, 'zhayi', '2.0.15.101', 'XX XX', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-28 13:51:41.329607');
INSERT INTO "public"."sys_logininfor" VALUES (185, 'admin', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-28 17:40:41.235408');
INSERT INTO "public"."sys_logininfor" VALUES (186, 'admin', '127.0.0.1', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-28 17:40:44.003449');
INSERT INTO "public"."sys_logininfor" VALUES (187, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-06-28 18:22:48.541518');
INSERT INTO "public"."sys_logininfor" VALUES (188, 'zhayi', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-06-28 18:25:03.158696');
INSERT INTO "public"."sys_logininfor" VALUES (189, 'zhayi', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-06-28 18:25:55.435842');
INSERT INTO "public"."sys_logininfor" VALUES (190, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码已失效', '2024-06-28 18:27:07.186034');
INSERT INTO "public"."sys_logininfor" VALUES (191, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-06-28 18:27:11.505223');
INSERT INTO "public"."sys_logininfor" VALUES (192, '13380079819', '192.168.48.104', '内网IP', 'Chrome 9', 'Windows 10', '1', '用户不存在/密码错误', '2024-07-01 10:14:38.33596');
INSERT INTO "public"."sys_logininfor" VALUES (193, '13380079819', '192.168.48.104', '内网IP', 'Chrome 9', 'Windows 10', '0', '登录成功', '2024-07-01 10:14:56.116308');
INSERT INTO "public"."sys_logininfor" VALUES (194, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-01 11:00:47.940962');
INSERT INTO "public"."sys_logininfor" VALUES (195, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-01 11:17:16.013611');
INSERT INTO "public"."sys_logininfor" VALUES (196, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-07-01 11:29:10.616484');
INSERT INTO "public"."sys_logininfor" VALUES (197, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-01 11:29:45.020104');
INSERT INTO "public"."sys_logininfor" VALUES (198, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码已失效', '2024-07-01 13:30:42.031039');
INSERT INTO "public"."sys_logininfor" VALUES (199, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-07-01 13:37:38.932875');
INSERT INTO "public"."sys_logininfor" VALUES (200, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-07-01 13:39:12.123245');
INSERT INTO "public"."sys_logininfor" VALUES (201, 'admin', '2.0.15.103', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-01 13:41:38.996649');
INSERT INTO "public"."sys_logininfor" VALUES (202, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码已失效', '2024-07-01 13:48:08.277788');
INSERT INTO "public"."sys_logininfor" VALUES (203, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-01 13:48:14.195203');
INSERT INTO "public"."sys_logininfor" VALUES (204, '13380079819', '192.168.48.104', '内网IP', 'Chrome 9', 'Windows 10', '0', '登录成功', '2024-07-01 14:06:18.097008');
INSERT INTO "public"."sys_logininfor" VALUES (205, 'gsw', '192.168.48.104', '内网IP', 'Chrome 9', 'Windows 10', '0', '退出成功', '2024-07-01 14:06:48.733674');
INSERT INTO "public"."sys_logininfor" VALUES (206, '13380079819', '192.168.0.253', '内网IP', 'Apple WebKit', 'Mac OS X (iPhone)', '1', '验证码已失效', '2024-07-01 14:33:17.367108');
INSERT INTO "public"."sys_logininfor" VALUES (207, '13380079819', '192.168.0.253', '内网IP', 'Apple WebKit', 'Mac OS X (iPhone)', '0', '登录成功', '2024-07-01 14:33:25.77315');
INSERT INTO "public"."sys_logininfor" VALUES (208, '13380079819', '192.168.48.104', '内网IP', 'Chrome 9', 'Windows 10', '1', '验证码已失效', '2024-07-01 14:35:54.425499');
INSERT INTO "public"."sys_logininfor" VALUES (209, '13380079819', '192.168.48.104', '内网IP', 'Chrome 9', 'Windows 10', '0', '登录成功', '2024-07-01 14:36:00.26327');
INSERT INTO "public"."sys_logininfor" VALUES (210, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-07-01 15:22:32.018878');
INSERT INTO "public"."sys_logininfor" VALUES (211, 'admin', '192.168.0.253', '内网IP', 'Chrome Mobile', 'Android 1.x', '0', '登录成功', '2024-07-01 15:25:53.807348');
INSERT INTO "public"."sys_logininfor" VALUES (212, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码已失效', '2024-07-01 15:26:18.277872');
INSERT INTO "public"."sys_logininfor" VALUES (213, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-01 15:26:23.269314');
INSERT INTO "public"."sys_logininfor" VALUES (214, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码已失效', '2024-07-01 17:15:32.348542');
INSERT INTO "public"."sys_logininfor" VALUES (215, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码错误', '2024-07-01 17:15:35.143131');
INSERT INTO "public"."sys_logininfor" VALUES (216, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-07-01 17:16:19.741529');
INSERT INTO "public"."sys_logininfor" VALUES (217, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-07-01 17:16:27.978876');
INSERT INTO "public"."sys_logininfor" VALUES (218, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码错误', '2024-07-01 17:16:31.250299');
INSERT INTO "public"."sys_logininfor" VALUES (219, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-07-01 17:16:35.627579');
INSERT INTO "public"."sys_logininfor" VALUES (220, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-07-01 17:16:40.152633');
INSERT INTO "public"."sys_logininfor" VALUES (221, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '验证码错误', '2024-07-01 17:16:40.812989');
INSERT INTO "public"."sys_logininfor" VALUES (222, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-07-01 17:16:41.084362');
INSERT INTO "public"."sys_logininfor" VALUES (223, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '0', '注册成功', '2024-07-01 17:17:29.942447');
INSERT INTO "public"."sys_logininfor" VALUES (224, '13380079610', '192.168.48.125', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-01 17:17:42.87919');
INSERT INTO "public"."sys_logininfor" VALUES (225, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-07-01 17:52:03.401497');
INSERT INTO "public"."sys_logininfor" VALUES (226, 'gsw', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '1', '用户不存在/密码错误', '2024-07-01 17:52:23.119464');
INSERT INTO "public"."sys_logininfor" VALUES (227, 'cq', '2.0.15.103', 'XX XX', 'Chrome Mobile', 'Android Mobile', '1', '验证码已失效', '2024-07-01 17:53:52.414848');
INSERT INTO "public"."sys_logininfor" VALUES (228, 'cq', '2.0.15.103', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-01 17:53:55.595052');
INSERT INTO "public"."sys_logininfor" VALUES (229, 'cq', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:15:43.00937');
INSERT INTO "public"."sys_logininfor" VALUES (230, 'cq', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:16:00.364595');
INSERT INTO "public"."sys_logininfor" VALUES (231, 'cq', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:16:15.203699');
INSERT INTO "public"."sys_logininfor" VALUES (232, 'cq', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:16:21.229157');
INSERT INTO "public"."sys_logininfor" VALUES (233, 'cq', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:17:05.894247');
INSERT INTO "public"."sys_logininfor" VALUES (234, 'cq', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:17:12.234191');
INSERT INTO "public"."sys_logininfor" VALUES (235, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-02 09:21:41.73528');
INSERT INTO "public"."sys_logininfor" VALUES (236, 'cq', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:27:56.709708');
INSERT INTO "public"."sys_logininfor" VALUES (237, 'zhayi', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:28:03.794544');
INSERT INTO "public"."sys_logininfor" VALUES (238, 'zhayi', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:28:08.516524');
INSERT INTO "public"."sys_logininfor" VALUES (239, 'cq', '2.0.15.102', 'XX XX', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:29:27.080124');
INSERT INTO "public"."sys_logininfor" VALUES (240, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:52:50.392155');
INSERT INTO "public"."sys_logininfor" VALUES (241, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:55:28.572084');
INSERT INTO "public"."sys_logininfor" VALUES (242, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:55:35.502316');
INSERT INTO "public"."sys_logininfor" VALUES (243, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:55:47.671637');
INSERT INTO "public"."sys_logininfor" VALUES (244, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '1', '验证码错误', '2024-07-02 09:55:56.09738');
INSERT INTO "public"."sys_logininfor" VALUES (247, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:56:31.154762');
INSERT INTO "public"."sys_logininfor" VALUES (249, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:57:40.347927');
INSERT INTO "public"."sys_logininfor" VALUES (245, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 09:55:58.908216');
INSERT INTO "public"."sys_logininfor" VALUES (246, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:56:25.120062');
INSERT INTO "public"."sys_logininfor" VALUES (248, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 09:57:28.661101');
INSERT INTO "public"."sys_logininfor" VALUES (250, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-02 10:03:04.632931');
INSERT INTO "public"."sys_logininfor" VALUES (251, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-02 11:00:04.450048');
INSERT INTO "public"."sys_logininfor" VALUES (252, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 14:54:05.563998');
INSERT INTO "public"."sys_logininfor" VALUES (253, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 14:54:11.888223');
INSERT INTO "public"."sys_logininfor" VALUES (254, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 14:58:00.390773');
INSERT INTO "public"."sys_logininfor" VALUES (255, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 14:58:11.331778');
INSERT INTO "public"."sys_logininfor" VALUES (256, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:02:54.53071');
INSERT INTO "public"."sys_logininfor" VALUES (257, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:03:01.732816');
INSERT INTO "public"."sys_logininfor" VALUES (258, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:03:23.045122');
INSERT INTO "public"."sys_logininfor" VALUES (259, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:03:32.550225');
INSERT INTO "public"."sys_logininfor" VALUES (260, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:03:36.183348');
INSERT INTO "public"."sys_logininfor" VALUES (261, 'cym', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:03:54.194068');
INSERT INTO "public"."sys_logininfor" VALUES (262, 'cym', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:03:59.621294');
INSERT INTO "public"."sys_logininfor" VALUES (263, 'zs', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:04:44.499445');
INSERT INTO "public"."sys_logininfor" VALUES (264, 'zs', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:04:54.011862');
INSERT INTO "public"."sys_logininfor" VALUES (265, 'wwy', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:05:03.154205');
INSERT INTO "public"."sys_logininfor" VALUES (266, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '退出成功', '2024-07-02 15:07:20.158629');
INSERT INTO "public"."sys_logininfor" VALUES (267, 'admin', '192.168.0.253', '内网IP', 'Chrome 12', 'Windows 10', '0', '登录成功', '2024-07-02 15:07:25.351001');
INSERT INTO "public"."sys_logininfor" VALUES (268, 'wwy', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:19:45.431021');
INSERT INTO "public"."sys_logininfor" VALUES (269, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '1', '验证码已失效', '2024-07-02 15:22:14.693637');
INSERT INTO "public"."sys_logininfor" VALUES (270, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:22:19.07809');
INSERT INTO "public"."sys_logininfor" VALUES (271, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:22:45.494291');
INSERT INTO "public"."sys_logininfor" VALUES (272, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:22:54.686879');
INSERT INTO "public"."sys_logininfor" VALUES (273, 'admin', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:25:23.826346');
INSERT INTO "public"."sys_logininfor" VALUES (274, 'lds', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:25:30.706345');
INSERT INTO "public"."sys_logininfor" VALUES (275, 'lds', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:38:18.709735');
INSERT INTO "public"."sys_logininfor" VALUES (276, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '1', '验证码已失效', '2024-07-02 15:42:05.416038');
INSERT INTO "public"."sys_logininfor" VALUES (277, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:42:08.894103');
INSERT INTO "public"."sys_logininfor" VALUES (278, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:42:20.295964');
INSERT INTO "public"."sys_logininfor" VALUES (279, 'hcr', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:42:31.203906');
INSERT INTO "public"."sys_logininfor" VALUES (280, 'hcr', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:46:08.536293');
INSERT INTO "public"."sys_logininfor" VALUES (281, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:46:21.954316');
INSERT INTO "public"."sys_logininfor" VALUES (282, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:57:36.375933');
INSERT INTO "public"."sys_logininfor" VALUES (283, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:57:47.348638');
INSERT INTO "public"."sys_logininfor" VALUES (284, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 15:58:02.608633');
INSERT INTO "public"."sys_logininfor" VALUES (285, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 15:58:14.781808');
INSERT INTO "public"."sys_logininfor" VALUES (286, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 16:01:51.881895');
INSERT INTO "public"."sys_logininfor" VALUES (287, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 16:01:59.897632');
INSERT INTO "public"."sys_logininfor" VALUES (288, 'zhayi', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 16:02:09.282145');
INSERT INTO "public"."sys_logininfor" VALUES (289, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 16:02:15.36963');
INSERT INTO "public"."sys_logininfor" VALUES (290, 'cq', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 16:02:23.729219');
INSERT INTO "public"."sys_logininfor" VALUES (291, 'lcd', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '1', '验证码错误', '2024-07-02 16:02:32.147586');
INSERT INTO "public"."sys_logininfor" VALUES (292, 'lcd', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '1', '用户不存在/密码错误', '2024-07-02 16:02:35.400234');
INSERT INTO "public"."sys_logininfor" VALUES (293, 'ldc', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '1', '用户不存在/密码错误', '2024-07-02 16:02:41.38877');
INSERT INTO "public"."sys_logininfor" VALUES (294, 'lds', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '登录成功', '2024-07-02 16:02:59.970994');
INSERT INTO "public"."sys_logininfor" VALUES (295, 'lds', '192.168.1.56', '内网IP', 'Chrome Mobile', 'Android Mobile', '0', '退出成功', '2024-07-02 16:03:11.542353');

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_menu";
CREATE TABLE "public"."sys_menu" (
  "menu_id" int8 NOT NULL DEFAULT nextval('sys_menu_menu_id_seq'::regclass),
  "menu_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "parent_id" int8 DEFAULT 0,
  "order_num" int4,
  "path" varchar(200) COLLATE "pg_catalog"."default",
  "component" varchar(255) COLLATE "pg_catalog"."default",
  "query" varchar(255) COLLATE "pg_catalog"."default",
  "is_frame" char(1) COLLATE "pg_catalog"."default",
  "is_cache" char(1) COLLATE "pg_catalog"."default" DEFAULT '0'::bpchar,
  "menu_type" char(1) COLLATE "pg_catalog"."default",
  "visible" char(1) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "perms" varchar(100) COLLATE "pg_catalog"."default",
  "icon" varchar(100) COLLATE "pg_catalog"."default",
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(500) COLLATE "pg_catalog"."default",
  "use_type" char(1) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_menu"."menu_id" IS '菜单ID';
COMMENT ON COLUMN "public"."sys_menu"."menu_name" IS '菜单名称';
COMMENT ON COLUMN "public"."sys_menu"."parent_id" IS '父菜单ID';
COMMENT ON COLUMN "public"."sys_menu"."order_num" IS '显示顺序';
COMMENT ON COLUMN "public"."sys_menu"."path" IS '路由地址';
COMMENT ON COLUMN "public"."sys_menu"."component" IS '组件路径';
COMMENT ON COLUMN "public"."sys_menu"."query" IS '路由参数';
COMMENT ON COLUMN "public"."sys_menu"."is_frame" IS '是否为外链（0是 1否）';
COMMENT ON COLUMN "public"."sys_menu"."is_cache" IS '是否缓存（0缓存 1不缓存）';
COMMENT ON COLUMN "public"."sys_menu"."menu_type" IS '菜单类型（M目录 C菜单 F按钮）';
COMMENT ON COLUMN "public"."sys_menu"."visible" IS '菜单状态（0显示 1隐藏）';
COMMENT ON COLUMN "public"."sys_menu"."status" IS '菜单状态（0正常 1停用）';
COMMENT ON COLUMN "public"."sys_menu"."perms" IS '权限标识';
COMMENT ON COLUMN "public"."sys_menu"."icon" IS '菜单图标';
COMMENT ON COLUMN "public"."sys_menu"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_menu"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_menu"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_menu"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_menu"."remark" IS '备注';
COMMENT ON COLUMN "public"."sys_menu"."use_type" IS '作用类型(M为普通菜单,P为项目菜单)';
COMMENT ON TABLE "public"."sys_menu" IS '菜单权限表';

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO "public"."sys_menu" VALUES (3001, '企业管理', 0, 3, 'home/businessmanage', NULL, NULL, '1', '0', 'M', '0', '0', '', 'businessmanagement', 'admin', '2024-04-30 13:48:47.855518', 'admin', '2024-05-07 12:01:33.08111', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2008, '项目管理', 0, 4, 'home/projectmanage', NULL, NULL, '1', '0', 'M', '0', '0', '', 'projectmanage', 'admin', '2024-04-30 13:54:27.508256', 'admin', '2024-05-07 12:01:41.752895', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2023, '钻孔设计', 2020, 3, 'drillingdesign', 'project/prepare/drillingdesign/index', NULL, '1', '0', 'C', '0', '0', NULL, NULL, 'admin', '2024-04-30 14:22:30.745073', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2033, '批次管理', 2030, 3, 'subsamping', 'project/soiltest/subsamping/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-05-06 09:44:57.935178', 'admin', '2024-06-13 09:54:08.922302', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2034, '任务派发', 2030, 4, 'subsmapingdistribute', 'project/soiltest/subsmapingdistribute/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-05-06 09:45:40.935101', 'admin', '2024-06-13 09:54:13.308278', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2036, '过程数据', 2030, 6, 'processdata', 'project/soiltest/processdata/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-05-06 09:48:03.955773', 'admin', '2024-06-13 09:54:26.024253', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2025, '外业阶段', 0, 4, 'project/field', NULL, NULL, '1', '0', 'M', '0', '0', '', 'prestage', 'admin', '2024-04-30 14:25:03.706211', 'admin', '2024-05-06 11:25:48.784018', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2037, '内业阶段', 0, 6, 'project/inside', NULL, NULL, '1', '0', 'M', '0', '0', '', 'fieldwork', 'admin', '2024-05-06 09:50:41.985358', 'admin', '2024-05-06 11:25:57.903657', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2012, '项目信息', 0, 1, 'project', 'project/projectinfo/index', NULL, '1', '0', 'C', '0', '0', '', 'projectmap', 'admin', '2024-04-30 14:06:12.167597', 'admin', '2024-04-30 14:11:44.723282', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2026, '钻孔数据', 2025, 1, 'drillingdata', 'project/field/drillingdata/index', NULL, '1', '0', 'C', '0', '0', NULL, NULL, 'admin', '2024-04-30 14:25:57.789715', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2003, '钻孔地图', 2001, 2, 'drillingmap', 'home/businessmap/drillingmap/index', NULL, '1', '0', 'C', '0', '0', '', NULL, 'admin', '2024-04-30 13:30:11.479172', 'admin', '2024-05-06 11:17:59.958574', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2013, '项目管理', 0, 2, 'project/manage', NULL, NULL, '1', '0', 'M', '0', '0', '', 'soiltest', 'admin', '2024-04-30 14:06:53.359184', 'admin', '2024-05-06 11:24:45.133022', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2041, '数据对接', 0, 7, 'project/datamanage', 'project/datamanage/index', NULL, '1', '0', 'C', '0', '0', '', 'businessmanagement', 'admin', '2024-05-06 11:04:20.993677', 'admin', '2024-05-06 11:26:10.22342', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2042, '资料归档', 0, 8, 'project/filemanage', 'project/filemanage/index', NULL, '1', '0', 'C', '0', '0', '', 'businessmanagement', 'admin', '2024-05-06 11:05:03.042573', 'admin', '2024-05-06 11:26:14.57267', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2001, '企业地图', 0, 2, 'home/businessmap', NULL, NULL, '1', '0', 'M', '0', '0', '', 'projectmap', 'admin', '2024-04-30 13:23:59.729981', 'admin', '2024-05-07 12:01:22.167871', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (500, '操作日志', 1, 1, 'log/operlog', 'manage/monitor/operlog/index', '', '1', '0', 'C', '0', '0', 'monitor:operlog:list', 'form', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-04-11 16:12:26.756716', '操作日志菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (102, '菜单管理', 1, 3, 'menu', 'manage/system/menu/index', '', '1', '0', 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '菜单管理菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (2, '系统监控', 0, 2, 'monitor', NULL, '', '1', '0', 'M', '0', '0', '', 'monitor', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '系统监控目录', 'M');
INSERT INTO "public"."sys_menu" VALUES (3, '系统工具', 0, 3, 'tool', NULL, '', '1', '0', 'M', '0', '0', '', 'tool', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '系统工具目录', 'M');
INSERT INTO "public"."sys_menu" VALUES (117, '系统接口', 3, 3, 'swagger', 'manage/tool/swagger/index', '', '1', '0', 'C', '0', '1', 'tool:swagger:list', 'swagger', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-04-11 16:49:11.422157', '系统接口菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (107, '通知公告', 2004, 8, 'notice', 'manage/system/notice/index', '', '1', '0', 'C', '0', '0', 'system:notice:list', 'message', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2023-12-25 14:36:35.201754', '通知公告菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (101, '角色管理', 2004, 2, 'role', 'manage/system/role/index', '', '1', '0', 'C', '0', '0', 'system:role:list', 'peoples', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2023-12-25 14:38:08.285452', '角色管理菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (105, '字典管理', 1, 6, 'dict', 'manage/system/dict/index', '', '1', '0', 'C', '0', '0', 'system:dict:list', 'dict', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '字典管理菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (106, '参数设置', 1, 7, 'config', 'manage/system/config/index', '', '1', '0', 'C', '0', '0', 'system:config:list', 'edit', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '参数设置菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (104, '岗位管理', 2004, 5, 'post', 'manage/system/post/index', '', '1', '0', 'C', '0', '0', 'system:post:list', 'post', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2023-12-25 14:37:33.549834', '岗位管理菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (109, '在线用户', 2, 1, 'online', 'manage/monitor/online/index', '', '1', '0', 'C', '0', '0', 'monitor:online:list', 'online', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '在线用户菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (1, '系统管理', 0, 1, 'system', NULL, '', '1', '0', 'M', '0', '0', '', 'system', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-04-11 16:25:46.388152', '系统管理目录', 'M');
INSERT INTO "public"."sys_menu" VALUES (110, '定时任务', 2, 2, 'job', 'manage/monitor/job/index', '', '1', '0', 'C', '0', '0', 'monitor:job:list', 'job', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '定时任务菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (111, '数据监控', 2, 3, 'druid', 'manage/monitor/druid/index', '', '1', '0', 'C', '0', '1', 'monitor:druid:list', 'druid', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-04-11 16:48:40.943394', '数据监控菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (2019, '视频监控', 2013, 4, 'camera', 'project/manage/camera/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-04-30 14:17:06.555993', 'admin', '2024-05-16 15:33:36.078423', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (113, '缓存监控', 2, 5, 'cache', 'manage/monitor/cache/index', '', '1', '0', 'C', '0', '0', 'monitor:cache:list', 'redis', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-05-15 16:25:00.04909', '缓存监控菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (2005, '人员管理', 3001, 1, 'usermanage', 'home/businessmanage/usermanage/index', NULL, '1', '0', 'C', '1', '1', '', NULL, 'admin', '2024-04-30 13:49:27.810894', 'admin', '2024-05-16 15:33:22.202427', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2022, '标签打印', 2020, 2, 'labelprint', 'project/prepare/labelprint/index', NULL, '1', '0', 'C', '0', '0', '', NULL, 'admin', '2024-04-30 14:21:41.570764', 'admin', '2024-06-11 13:41:11.387755', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2038, '钻孔审核', 2037, 1, 'drillingexamine', 'project/inside/drillingexamine/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-05-06 09:51:26.301745', 'admin', '2024-05-16 15:34:28.005949', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (501, '登录日志', 1, 2, 'log/logininfor', 'manage/monitor/logininfor/index', '', '1', '0', 'C', '0', '0', 'monitor:logininfor:list', 'logininfor', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-04-11 16:12:21.874197', '登录日志菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (2006, '设备管理', 3001, 2, 'devicemanage', 'home/businessmanage/devicemanage/index', NULL, '1', '0', 'C', '0', '0', 'device:device:list', NULL, 'admin', '2024-04-30 13:51:07.476976', 'admin', '2024-06-04 10:33:38.266084', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2007, '外包管理', 3001, 3, 'outsourcingmanage', 'home/businessmanage/outsourcingmanage/index', NULL, '1', '0', 'C', '0', '0', 'system:outcompanies:list', NULL, 'admin', '2024-04-30 13:52:17.27646', 'admin', '2024-06-04 10:36:51.202667', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2009, '我的项目', 2008, 1, 'myproject', 'home/projectmanage/myproject/index', NULL, '1', '0', 'C', '0', '0', 'project:project:list', NULL, 'admin', '2024-04-30 13:54:54.2055', 'admin', '2024-06-04 10:50:10.897118', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2002, '项目地图', 2001, 1, 'projectmap', 'home/businessmap/projectmap/index', NULL, '1', '0', 'C', '0', '0', 'project:project:list', NULL, 'admin', '2024-04-30 13:25:20.256175', 'admin', '2024-06-04 10:50:39.927355', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2000, '我的主页', 0, 1, 'home', 'home/index', NULL, '1', '0', 'C', '0', '0', 'project:project:list', 'myhomepage', 'admin', '2024-04-30 13:22:21.625623', 'admin', '2024-06-04 10:51:48.811409', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2016, '人员管理', 2013, 1, 'projectmember', 'project/manage/member/index', NULL, '1', '0', 'C', '0', '0', 'project:user:list', NULL, 'admin', '2024-04-30 14:13:06.682802', 'admin', '2024-06-04 10:59:05.288693', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2017, '钻机管理', 2013, 2, 'drillingrig', 'project/manage/drillingrig/index', NULL, '1', '0', 'C', '0', '0', 'device:rig:list', NULL, 'admin', '2024-04-30 14:15:12.415759', 'admin', '2024-06-04 11:06:56.260545', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2024, '钻孔测量', 2020, 4, 'drillingmeasure', 'project/prepare/drillingmeasure/index', NULL, '1', '0', 'C', '0', '0', 'borehole:measure:list', NULL, 'admin', '2024-04-30 14:23:28.830873', 'admin', '2024-06-04 13:48:14.271284', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (116, '代码生成', 3, 2, 'gen', 'manage/tool/gen/index', '', '1', '0', 'C', '0', '0', 'tool:gen:list', 'code', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '代码生成菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (2044, '三维地质', 0, 10, 'project/geologyscene', 'project/geologyscene/index', NULL, '1', '0', 'C', '0', '0', '', 'geomap', 'admin', '2024-05-06 11:06:04.374258', 'admin', '2024-06-28 16:38:44.152451', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (115, '表单构建', 3, 1, 'build', 'manage/tool/build/index', '', '1', '0', 'C', '0', '1', 'tool:build:list', 'build', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-04-11 16:49:08.128493', '表单构建菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (103, '部门管理', 2004, 4, 'dept', 'manage/system/dept/index', '', '1', '0', 'C', '0', '0', 'system:dept:list', 'tree', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2023-12-25 14:36:26.477807', '部门管理菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (1000, '用户查询', 100, 1, '', '', '', '1', '0', 'F', '0', '0', 'system:user:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1001, '用户新增', 100, 2, '', '', '', '1', '0', 'F', '0', '0', 'system:user:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1002, '用户修改', 100, 3, '', '', '', '1', '0', 'F', '0', '0', 'system:user:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1003, '用户删除', 100, 4, '', '', '', '1', '0', 'F', '0', '0', 'system:user:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1004, '用户导出', 100, 5, '', '', '', '1', '0', 'F', '0', '0', 'system:user:export', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1005, '用户导入', 100, 6, '', '', '', '1', '0', 'F', '0', '0', 'system:user:import', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1006, '重置密码', 100, 7, '', '', '', '1', '0', 'F', '0', '0', 'system:user:resetPwd', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1007, '角色查询', 101, 1, '', '', '', '1', '0', 'F', '0', '0', 'system:role:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1008, '角色新增', 101, 2, '', '', '', '1', '0', 'F', '0', '0', 'system:role:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1009, '角色修改', 101, 3, '', '', '', '1', '0', 'F', '0', '0', 'system:role:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1010, '角色删除', 101, 4, '', '', '', '1', '0', 'F', '0', '0', 'system:role:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1011, '角色导出', 101, 5, '', '', '', '1', '0', 'F', '0', '0', 'system:role:export', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1012, '菜单查询', 102, 1, '', '', '', '1', '0', 'F', '0', '0', 'system:menu:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1013, '菜单新增', 102, 2, '', '', '', '1', '0', 'F', '0', '0', 'system:menu:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1014, '菜单修改', 102, 3, '', '', '', '1', '0', 'F', '0', '0', 'system:menu:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1015, '菜单删除', 102, 4, '', '', '', '1', '0', 'F', '0', '0', 'system:menu:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1016, '部门查询', 103, 1, '', '', '', '1', '0', 'F', '0', '0', 'system:dept:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1017, '部门新增', 103, 2, '', '', '', '1', '0', 'F', '0', '0', 'system:dept:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1018, '部门修改', 103, 3, '', '', '', '1', '0', 'F', '0', '0', 'system:dept:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1019, '部门删除', 103, 4, '', '', '', '1', '0', 'F', '0', '0', 'system:dept:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1020, '岗位查询', 104, 1, '', '', '', '1', '0', 'F', '0', '0', 'system:post:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1021, '岗位新增', 104, 2, '', '', '', '1', '0', 'F', '0', '0', 'system:post:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1022, '岗位修改', 104, 3, '', '', '', '1', '0', 'F', '0', '0', 'system:post:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1023, '岗位删除', 104, 4, '', '', '', '1', '0', 'F', '0', '0', 'system:post:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1024, '岗位导出', 104, 5, '', '', '', '1', '0', 'F', '0', '0', 'system:post:export', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1025, '字典查询', 105, 1, '#', '', '', '1', '0', 'F', '0', '0', 'system:dict:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1026, '字典新增', 105, 2, '#', '', '', '1', '0', 'F', '0', '0', 'system:dict:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1027, '字典修改', 105, 3, '#', '', '', '1', '0', 'F', '0', '0', 'system:dict:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1028, '字典删除', 105, 4, '#', '', '', '1', '0', 'F', '0', '0', 'system:dict:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1029, '字典导出', 105, 5, '#', '', '', '1', '0', 'F', '0', '0', 'system:dict:export', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1030, '参数查询', 106, 1, '#', '', '', '1', '0', 'F', '0', '0', 'system:config:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1048, '单条强退', 109, 3, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1031, '参数新增', 106, 2, '#', '', '', '1', '0', 'F', '0', '0', 'system:config:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1032, '参数修改', 106, 3, '#', '', '', '1', '0', 'F', '0', '0', 'system:config:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1033, '参数删除', 106, 4, '#', '', '', '1', '0', 'F', '0', '0', 'system:config:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1034, '参数导出', 106, 5, '#', '', '', '1', '0', 'F', '0', '0', 'system:config:export', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1035, '公告查询', 107, 1, '#', '', '', '1', '0', 'F', '0', '0', 'system:notice:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1036, '公告新增', 107, 2, '#', '', '', '1', '0', 'F', '0', '0', 'system:notice:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1037, '公告修改', 107, 3, '#', '', '', '1', '0', 'F', '0', '0', 'system:notice:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1038, '公告删除', 107, 4, '#', '', '', '1', '0', 'F', '0', '0', 'system:notice:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1039, '操作查询', 500, 1, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:operlog:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1040, '操作删除', 500, 2, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:operlog:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1041, '日志导出', 500, 3, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:operlog:export', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1042, '登录查询', 501, 1, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:logininfor:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1043, '登录删除', 501, 2, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:logininfor:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1044, '日志导出', 501, 3, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:logininfor:export', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1045, '账户解锁', 501, 4, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:logininfor:unlock', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (2040, '影像管理', 2037, 3, 'imagemanage', 'project/inside/imagemanage/index', NULL, '1', '0', 'C', '0', '0', '', NULL, 'admin', '2024-05-06 09:55:09.481693', 'admin', '2024-05-11 07:54:01.981622', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (114, '缓存列表', 2, 6, 'cacheList', 'manage/monitor/cache/list', '', '1', '0', 'C', '0', '0', 'monitor:cache:list', 'redis-list', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-05-15 16:25:07.408865', '缓存列表菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (2018, '钻孔地图', 2013, 3, 'boremap', 'project/manage/boremap/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-04-30 14:15:49.908672', 'admin', '2024-05-16 15:33:45.884573', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2027, '勘察日志', 2025, 2, 'surveylog', 'project/field/surveylog/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-05-06 09:33:39.717809', 'admin', '2024-05-16 15:34:02.420847', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2029, '外业调绘', 2025, 4, 'fieldadjustment', 'project/field/fieldadjustment/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-05-06 09:36:49.168082', 'admin', '2024-05-16 15:34:08.431773', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2030, '土工试验', 0, 5, 'project/test', NULL, NULL, '1', '0', 'M', '0', '0', '', 'dataInterface', 'admin', '2024-05-06 09:40:23.550779', 'admin', '2024-06-13 09:41:42.683769', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (1046, '在线查询', 109, 1, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:online:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1047, '批量强退', 109, 2, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1049, '任务查询', 110, 1, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:job:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1050, '任务新增', 110, 2, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:job:add', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1051, '任务修改', 110, 3, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:job:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1052, '任务删除', 110, 4, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:job:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1053, '状态修改', 110, 5, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:job:changeStatus', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1054, '任务导出', 110, 6, '#', '', '', '1', '0', 'F', '0', '0', 'monitor:job:export', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1055, '生成查询', 116, 1, '#', '', '', '1', '0', 'F', '0', '0', 'tool:gen:query', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1056, '生成修改', 116, 2, '#', '', '', '1', '0', 'F', '0', '0', 'tool:gen:edit', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1057, '生成删除', 116, 3, '#', '', '', '1', '0', 'F', '0', '0', 'tool:gen:remove', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1058, '导入代码', 116, 4, '#', '', '', '1', '0', 'F', '0', '0', 'tool:gen:import', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1059, '预览代码', 116, 5, '#', '', '', '1', '0', 'F', '0', '0', 'tool:gen:preview', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (1060, '生成代码', 116, 6, '#', '', '', '1', '0', 'F', '0', '0', 'tool:gen:code', '#', 'admin', '2023-12-21 07:50:20.674769', '', NULL, '', 'M');
INSERT INTO "public"."sys_menu" VALUES (100, '用户管理', 2004, 1, 'user', 'manage/system/user/index', '', '1', '0', 'C', '0', '0', 'system:user:list', 'user', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2023-12-25 14:36:17.070914', '用户管理菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (112, '服务监控', 2, 4, 'server', 'manage/monitor/server/index', '', '1', '0', 'C', '0', '1', 'monitor:server:list', 'server', 'admin', '2023-12-21 07:50:20.674769', 'admin', '2024-04-11 16:48:46.134906', '服务监控菜单', 'M');
INSERT INTO "public"."sys_menu" VALUES (2004, '组织管理', 0, 6, 'company', NULL, NULL, '1', '0', 'M', '0', '0', '', 'monitor', 'admin', '2023-12-25 14:36:04.265403', 'admin', '2024-04-30 13:48:11.933065', NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (2031, '试验委托', 2030, 1, 'testentrust', 'project/soiltest/testentrust/index', NULL, '1', '0', 'C', '0', '0', '', NULL, 'admin', '2024-05-06 09:42:03.335222', 'admin', '2024-06-13 09:53:54.538972', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2035, '我的任务', 2030, 5, 'mytesttask', 'project/soiltest/mytesttask/index', NULL, '1', '0', 'C', '0', '1', '', NULL, 'admin', '2024-05-06 09:47:19.353674', 'admin', '2024-06-19 11:55:49.256932', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2020, '准备阶段', 0, 3, 'project/prepare', NULL, NULL, '1', '0', 'M', '0', '0', '', 'officework', 'admin', '2024-04-30 14:18:34.276679', 'admin', '2024-05-06 11:25:42.247664', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3025, '设备删除', 2006, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:device:remove', NULL, 'admin', '2024-06-04 10:35:35.397448', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3002, '系统扩展表', 1, 4, 'extra', 'manage/system/extra/index', NULL, '1', '0', 'C', '0', '0', 'system:extra:list', 'code', 'admin', '2024-05-16 16:22:17.473335', 'admin', '2024-05-16 16:22:43.048616', NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (2028, '静探数据', 2025, 3, 'staticdata', 'project/field/staticdata/index', NULL, '1', '0', 'C', '1', '0', '', NULL, 'admin', '2024-05-06 09:35:43.306077', 'admin', '2024-05-28 11:13:13.601539', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3003, '扩展表导出', 3002, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:extra:export', NULL, 'admin', '2024-06-04 10:16:33.215942', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3005, '扩展表查询', 3002, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:extra:query', NULL, 'admin', '2024-06-04 10:17:38.051535', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3006, '扩展表新增', 3002, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:extra:add', NULL, 'admin', '2024-06-04 10:18:03.84618', 'admin', '2024-06-04 10:18:18.233605', NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3007, '扩展表编辑', 3002, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:extra:edit', NULL, 'admin', '2024-06-04 10:18:47.443515', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3008, '扩展表删除', 3002, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:extra:remove', NULL, 'admin', '2024-06-04 10:19:19.624571', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3010, '扩展属性导出', 3002, 7, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:attribute:export', NULL, 'admin', '2024-06-04 10:20:20.825587', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3009, '扩展属性列表查询', 3002, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:attribute:list', NULL, 'admin', '2024-06-04 10:19:48.871863', 'admin', '2024-06-04 10:20:42.135645', NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3011, '扩展属性查询', 3002, 8, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:attribute:query', NULL, 'admin', '2024-06-04 10:21:26.075644', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3012, '扩展属性增加', 3002, 9, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:attribute:add', NULL, 'admin', '2024-06-04 10:21:53.975909', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3013, '扩展属性编辑', 3002, 10, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:attribute:edit', NULL, 'admin', '2024-06-04 10:23:43.782133', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3014, '扩展属性删除', 3002, 11, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:attribute:remove', NULL, 'admin', '2024-06-04 10:24:55.985527', NULL, NULL, NULL, 'M');
INSERT INTO "public"."sys_menu" VALUES (3030, '外包删除', 2007, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:outcompanies:remove', NULL, 'admin', '2024-06-04 10:38:39.537035', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2011, '规范文件', 0, 5, 'home/authorityfile', 'home/authorityfile/index', NULL, '1', '0', 'C', '0', '0', 'system:authorityfile:list', 'specfile', 'admin', '2024-04-30 13:58:40.271236', 'admin', '2024-06-04 10:29:30.876306', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3016, '规范文件导出', 2011, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:authorityfile:export', NULL, 'admin', '2024-06-04 10:30:00.223139', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3017, '规范文件查询', 2011, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:authorityfile:query', NULL, 'admin', '2024-06-04 10:30:25.368952', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3018, '规范文件增加', 2011, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:authorityfile:add', NULL, 'admin', '2024-06-04 10:30:46.245844', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3019, '规范文件编辑', 2011, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:authorityfile:edit', NULL, 'admin', '2024-06-04 10:31:13.080864', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3020, '规范文件删除', 2011, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:authorityfile:remove', NULL, 'admin', '2024-06-04 10:31:36.059978', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3021, '设备导出', 2006, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:device:export', NULL, 'admin', '2024-06-04 10:33:56.84689', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3022, '设备查询', 2006, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:device:query', NULL, 'admin', '2024-06-04 10:34:24.497044', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3024, '设备修改', 2006, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:device:edit', NULL, 'admin', '2024-06-04 10:35:06.460215', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3031, '钻孔圆形查询', 2003, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'map:circle:query', NULL, 'admin', '2024-06-04 10:40:44.3362', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3026, '外包导出', 2007, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:outcompanies:export', NULL, 'admin', '2024-06-04 10:37:15.046503', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3027, '外包查询', 2007, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:outcompanies:query', NULL, 'admin', '2024-06-04 10:37:36.209913', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3028, '外包新增', 2007, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:outcompanies:add', NULL, 'admin', '2024-06-04 10:38:00.091757', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3037, '反馈新增', 2000, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:feedback:add', NULL, 'admin', '2024-06-04 10:45:43.438438', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3029, '外包修改', 2007, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:outcompanies:edit', NULL, 'admin', '2024-06-04 10:38:19.774454', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3032, '钻孔多边形查询', 2003, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'map:polygon:query', NULL, 'admin', '2024-06-04 10:41:10.079523', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3034, '钻孔地图绘制线缓冲区', 2003, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'map:line:draw', NULL, 'admin', '2024-06-04 10:41:48.561064', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3035, '钻孔地图生成桩号', 2003, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'map:mileage:draw', NULL, 'admin', '2024-06-04 10:42:14.32177', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3036, '地图绘制kml', 2003, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'map:kml:draw', NULL, 'admin', '2024-06-04 10:42:44.81052', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2043, '打印导出', 0, 9, 'project/dataexport', 'project/dataexport/index', NULL, '1', '0', 'C', '0', '0', 'transfer:export:export', 'fieldwork', 'admin', '2024-05-06 11:05:31.8851', 'admin', '2024-06-04 13:57:50.561195', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2021, '标准地层', 2020, 1, 'standardstratum', 'project/prepare/standardstratum/index', '', '1', '0', 'C', '0', '0', 'stratum:stratum:list', NULL, 'admin', '2024-04-30 14:19:17.815254', 'admin', '2024-06-04 14:29:52.707721', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3038, '反馈列表', 2000, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:feedback:list', NULL, 'admin', '2024-06-04 10:47:37.124131', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3040, '反馈查询', 2000, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:feedback:query', NULL, 'admin', '2024-06-04 10:48:15.03314', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3041, '反馈编辑', 2000, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:feedback:edit', NULL, 'admin', '2024-06-04 10:48:47.164633', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3042, '反馈删除', 2000, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:feedback:remove', NULL, 'admin', '2024-06-04 10:49:05.23518', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3045, '项目增加', 2009, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:project:add', NULL, 'admin', '2024-06-04 10:53:18.215412', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3046, '项目修改', 2009, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:project:edit', NULL, 'admin', '2024-06-04 10:53:41.33655', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3039, '反馈导出', 2000, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'system:feedback:export', NULL, 'admin', '2024-06-04 10:47:59.625538', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (2010, '企业项目', 2008, 2, 'companyproject', 'home/projectmanage/companyproject/index', NULL, '1', '0', 'C', '0', '0', 'project:project:list', NULL, 'admin', '2024-04-30 13:55:31.938373', 'admin', '2024-06-04 10:50:15.21302', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3043, '项目导出', 2009, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:project:export', NULL, 'admin', '2024-06-04 10:52:26.828144', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3044, '项目查询', 2009, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:project:query', NULL, 'admin', '2024-06-04 10:52:53.491819', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3047, '项目删除', 2009, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:project:remove', NULL, 'admin', '2024-06-04 10:54:11.808939', NULL, NULL, NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3051, '用户查询', 2016, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:user:list', NULL, 'admin', '2024-06-04 10:59:33.903496', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3054, '成员导出', 2016, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:user:export', NULL, 'admin', '2024-06-04 11:00:49.012187', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3055, '成员查询', 2016, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:user:query', NULL, 'admin', '2024-06-04 11:01:11.462052', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3056, '成员增加', 2016, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:user:add', NULL, 'admin', '2024-06-04 11:01:31.94495', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3058, '成员批量增加', 2016, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:user:batchAdd', NULL, 'admin', '2024-06-04 11:02:27.360435', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3059, '删除成员', 2016, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'project:user:remove', NULL, 'admin', '2024-06-04 11:02:54.370505', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3060, '查询钻机树', 2017, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:rig:treelist', NULL, 'admin', '2024-06-04 11:07:38.29424', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3061, '导出钻机', 2017, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:rig:export', NULL, 'admin', '2024-06-04 11:08:11.388373', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3062, '钻机查询', 2017, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:rig:query', NULL, 'admin', '2024-06-04 11:08:48.287142', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3063, '钻机增加', 2017, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:rig:add', NULL, 'admin', '2024-06-04 11:09:18.166614', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3064, '钻机修改', 2017, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:rig:edit', NULL, 'admin', '2024-06-04 11:09:50.313704', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3065, '钻机删除', 2017, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:rig:remove', NULL, 'admin', '2024-06-04 11:10:09.761327', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3066, '钻机迁移', 2017, 7, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:rig:copy', NULL, 'admin', '2024-06-04 11:10:53.89511', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3068, '钻机组列表', 2017, 8, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:riggroup:list', NULL, 'admin', '2024-06-04 11:12:02.255803', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3069, '钻机组导出', 2017, 9, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:riggroup:export', NULL, 'admin', '2024-06-04 11:12:23.754091', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3071, '钻机组查询', 2017, 10, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:riggroup:query', NULL, 'admin', '2024-06-04 11:12:41.542727', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3072, '钻机组增加', 2017, 11, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:riggroup:add', NULL, 'admin', '2024-06-04 11:13:05.478477', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3091, '钻孔更新', 2023, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:design:update', NULL, 'admin', '2024-06-04 11:46:03.501099', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3073, '钻机组编辑', 2017, 12, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:riggroup:edit', NULL, 'admin', '2024-06-04 11:13:29.138895', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3074, '钻机组删除', 2017, 13, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:riggroup:remove', NULL, 'admin', '2024-06-04 11:14:17.483117', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3092, '钻孔导入', 2023, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:design:import', NULL, 'admin', '2024-06-04 11:46:19.669558', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3093, '获取工点名称', 2023, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:design:query', NULL, 'admin', '2024-06-04 11:46:35.86287', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3023, '设备增加', 2006, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'device:device:add', NULL, 'admin', '2024-06-04 10:34:43.76304', 'admin', '2024-06-04 11:24:51.908436', NULL, 'H');
INSERT INTO "public"."sys_menu" VALUES (3088, '钻孔设计列表', 2023, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:design:list', NULL, 'admin', '2024-06-04 11:45:09.941468', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3089, '钻孔新增', 2023, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:design:add', NULL, 'admin', '2024-06-04 11:45:25.953476', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3090, '钻孔删除', 2023, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:design:remove', NULL, 'admin', '2024-06-04 11:45:37.739449', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3094, '列表', 2040, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'imagemanage:select', NULL, 'admin', '2024-06-04 11:47:22.891493', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3095, '理政勘察导入', 2041, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'transfer:import:import', NULL, 'admin', '2024-06-04 11:47:51.417914', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3096, '加载文件夹内容', 2042, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'filemanage:loadFolder', NULL, 'admin', '2024-06-04 11:48:22.829057', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3097, '文件上传到指定路径', 2042, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'filemanage:uploadfile', NULL, 'admin', '2024-06-04 11:48:58.149109', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3098, '添加新文件夹', 2042, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'filemanage:addfolder', NULL, 'admin', '2024-06-04 11:49:16.523898', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3099, '删除选定的文件', 2042, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'filemanage:deletefile', NULL, 'admin', '2024-06-04 11:49:28.729164', 'admin', '2024-06-04 11:49:44.292265', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3100, '复制文件', 2042, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'filemanage:copyfile', NULL, 'admin', '2024-06-04 11:50:06.077653', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3101, '移动文件', 2042, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'filemanage:movefile', NULL, 'admin', '2024-06-04 11:50:23.479963', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3102, '重命名文件', 2042, 7, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'filemanage:filerename', NULL, 'admin', '2024-06-04 11:50:35.669907', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3104, '获取静探钻孔数据', 2028, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:static:list', NULL, 'admin', '2024-06-04 11:55:08.262256', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3105, '删除静探钻孔数据', 2028, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:static:remove', NULL, 'admin', '2024-06-04 11:55:27.557843', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3106, '上传静探数据', 2028, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:static:upload', NULL, 'admin', '2024-06-04 11:56:03.279675', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3107, '获取水位记录', 2026, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:water:list', NULL, 'admin', '2024-06-04 11:58:28.754593', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3108, '添加水位记录', 2026, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:water:add', NULL, 'admin', '2024-06-04 11:58:54.302167', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3109, '更新水位记录', 2026, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:water:update', NULL, 'admin', '2024-06-04 11:59:16.344118', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3110, '删除水位记录', 2026, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:water:remove', NULL, 'admin', '2024-06-04 11:59:50.944186', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3111, '获取终孔记录', 2026, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:ending:list', NULL, 'admin', '2024-06-04 12:00:36.423795', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3112, '添加终孔记录', 2026, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:ending:add', NULL, 'admin', '2024-06-04 12:00:55.670778', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3113, '删除终孔记录', 2026, 7, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:ending:remove', NULL, 'admin', '2024-06-04 12:01:12.340321', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3114, '更新终孔记录', 2026, 8, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:ending:update', NULL, 'admin', '2024-06-04 12:01:34.224159', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3103, '下载文件', 2042, 8, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'filemanage:downloadfile', NULL, 'admin', '2024-06-04 11:50:49.927578', 'admin', '2024-06-04 13:31:29.511839', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3116, '钻孔设计导出', 2023, 7, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:design:export', NULL, 'admin', '2024-06-04 13:38:25.698668', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3115, '钻孔单条数据获取', 2023, 8, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:design:get', NULL, 'admin', '2024-06-04 13:36:46.690366', 'admin', '2024-06-04 13:38:53.057122', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3146, '地层描述导出', 2026, 32, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:description:export', NULL, 'admin', '2024-06-04 14:19:21.479532', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3118, '钻孔测量修改', 2024, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:measure:edit', NULL, 'admin', '2024-06-04 13:44:36.050619', 'admin', '2024-06-04 13:48:20.090174', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3117, '钻孔测量添加', 2024, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:measure:add', NULL, 'admin', '2024-06-04 13:42:17.74653', 'admin', '2024-06-04 13:48:24.837133', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3119, '钻孔测量删除', 2024, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:measure:remove', NULL, 'admin', '2024-06-04 13:45:01.971503', 'admin', '2024-06-04 13:48:28.860626', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3120, '钻孔测量查询', 2024, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:measure:query', NULL, 'admin', '2024-06-04 13:45:27.154169', 'admin', '2024-06-04 13:48:32.553868', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3121, '钻孔测量导出', 2024, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:measure:export', NULL, 'admin', '2024-06-04 13:45:56.559674', 'admin', '2024-06-04 13:48:36.74383', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3122, '钻孔测量导入', 2024, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:measure:import', NULL, 'admin', '2024-06-04 13:49:17.295337', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2039, '钻孔柱状图', 2037, 2, 'drillinghistogram', 'project/inside/drillinghistogram/index', NULL, '1', '0', 'C', '0', '0', 'transfer:export:export', NULL, 'admin', '2024-05-06 09:53:26.537116', 'admin', '2024-06-04 13:58:50.223064', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3123, '原位试验列表', 2026, 9, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:test:list', NULL, 'admin', '2024-06-04 14:04:07.553139', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3124, '原位实验添加', 2026, 10, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:test:add', NULL, 'admin', '2024-06-04 14:04:45.260035', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3125, '原位实验修改', 2026, 11, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:test:edit', NULL, 'admin', '2024-06-04 14:05:47.996669', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3126, '原位实验删除', 2026, 12, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:test:remove', NULL, 'admin', '2024-06-04 14:06:14.517779', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3127, '原位实验查询', 2026, 13, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:test:query', NULL, 'admin', '2024-06-04 14:06:46.648921', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3128, '原位实验导出', 2026, 14, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:test:export', NULL, 'admin', '2024-06-04 14:07:13.509401', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3129, '回次记录列表', 2026, 15, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:trip:list', NULL, 'admin', '2024-06-04 14:09:19.906447', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3130, '回次记录添加', 2026, 16, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:trip:add', NULL, 'admin', '2024-06-04 14:09:48.010175', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3131, '回次记录修改', 2026, 17, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:trip:edit', NULL, 'admin', '2024-06-04 14:10:08.731334', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3132, '回次记录删除', 2026, 18, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:trip:remove', NULL, 'admin', '2024-06-04 14:10:31.033314', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3133, '回次记录查询', 2026, 19, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:trip:query', NULL, 'admin', '2024-06-04 14:10:57.86044', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3134, '回次记录导出', 2026, 20, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:trip:export', NULL, 'admin', '2024-06-04 14:11:37.260651', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3135, '取样记录列表', 2026, 21, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:sampling:list', NULL, 'admin', '2024-06-04 14:14:50.470762', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3136, '取样记录导出', 2026, 22, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:sampling:export', NULL, 'admin', '2024-06-04 14:15:12.77757', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3137, '取样记录查询', 2026, 23, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:sampling:query', NULL, 'admin', '2024-06-04 14:15:33.385559', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3138, '取样记录添加', 2026, 24, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:sampling:add', NULL, 'admin', '2024-06-04 14:16:02.346315', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3139, '取样记录修改', 2026, 25, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:sampling:edit', NULL, 'admin', '2024-06-04 14:16:19.227891', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3140, '取样记录删除', 2026, 26, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:sampling:remove', NULL, 'admin', '2024-06-04 14:16:35.829809', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3141, '地层描述列表', 2026, 27, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:description:list', NULL, 'admin', '2024-06-04 14:17:32.969245', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3142, '地层描述添加', 2026, 28, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:description:add', NULL, 'admin', '2024-06-04 14:17:54.244639', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3143, '地层描述修改', 2026, 29, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:description:edit', NULL, 'admin', '2024-06-04 14:18:14.643242', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3144, '地层描述删除', 2026, 30, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:description:remove', NULL, 'admin', '2024-06-04 14:18:33.428373', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3145, '地层描述查询', 2026, 31, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:description:query', NULL, 'admin', '2024-06-04 14:18:57.817503', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3147, '标准地层添加', 2021, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'stratum:stratum:add', NULL, 'admin', '2024-06-04 14:30:12.461208', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3148, '标准地层查询', 2021, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'stratum:stratum:query', NULL, 'admin', '2024-06-04 14:30:44.422105', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3149, '标准地层修改', 2021, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'stratum:stratum:edit', NULL, 'admin', '2024-06-04 14:31:04.573761', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3150, '标准地层删除', 2021, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'stratum:stratum:remove', NULL, 'admin', '2024-06-04 14:31:20.02289', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3151, '标准地层导入', 2021, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'stratum:stratum:import', NULL, 'admin', '2024-06-04 14:32:06.907724', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3152, '标准地层导出', 2021, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'stratum:stratum:export', NULL, 'admin', '2024-06-04 14:41:36.159546', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3157, '同步外业地层', 3154, 3, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'inside:description:pull', NULL, 'admin', '2024-06-14 16:05:11.0127', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3158, '合并地层', 3154, 4, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'inside:description:merge', NULL, 'admin', '2024-06-14 16:05:41.031727', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3159, '拆分地层', 3154, 5, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'inside:description:split', NULL, 'admin', '2024-06-14 16:06:21.20677', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3160, '恢复原始地层', 3154, 6, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'inside:description:recover', NULL, 'admin', '2024-06-14 16:08:20.484213', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3153, '外业调整', 2037, 0, 'fieldadjustment', 'project/inside/fieldadjustment/index', NULL, '1', '0', 'C', '0', '0', 'inside:description:list', '', 'admin', '2024-06-12 20:16:06.245507', 'admin', '2024-06-14 16:01:23.590043', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3154, '记录调整', 2037, 4, 'recordadjustment', 'project/inside/fieldadjustment/recordadjustment/index', NULL, '1', '0', 'C', '1', '0', 'inside:description:list', NULL, 'admin', '2024-06-13 09:38:02.985614', 'admin', '2024-06-14 16:02:16.688288', NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3155, '导出地层列表', 3154, 1, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'inside:description:export', NULL, 'admin', '2024-06-14 16:02:52.595814', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3156, '查询地层详情', 3154, 2, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'inside:description:query', NULL, 'admin', '2024-06-14 16:04:19.43607', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (3161, '编辑地层', 3154, 7, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'inside:description:edit', NULL, 'admin', '2024-06-14 16:08:44.370242', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (4, '开孔列表', 2026, 35, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:hole:list', NULL, 'admin', '2024-06-24 15:42:52.962902', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (5, '开孔导出', 2026, 36, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:hole:export', NULL, 'admin', '2024-06-24 15:43:41.474886', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (6, '开孔查询', 2026, 37, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:hole:query', NULL, 'admin', '2024-06-24 15:44:03.828902', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (7, '新增开孔', 2026, 38, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:hole:add', NULL, 'admin', '2024-06-24 15:44:38.893755', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (8, '开孔修改', 2026, 39, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:hole:edit', NULL, 'admin', '2024-06-24 15:45:00.354861', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (9, '开孔删除', 2026, 40, NULL, NULL, NULL, '1', '0', 'F', '0', '0', 'borehole:hole:remove', NULL, 'admin', '2024-06-24 15:45:16.196642', NULL, NULL, NULL, 'P');
INSERT INTO "public"."sys_menu" VALUES (2032, '样品管理', 2030, 2, 'sampingmanage', 'project/soiltest/sampingmanage/index', NULL, '1', '0', 'C', '0', '0', '', NULL, 'admin', '2024-05-06 09:43:22.920647', 'admin', '2024-06-25 10:32:06.832521', NULL, 'P');

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_notice";
CREATE TABLE "public"."sys_notice" (
  "notice_id" int8 NOT NULL DEFAULT nextval('sys_notice_notice_id_seq'::regclass),
  "notice_title" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "notice_type" char(1) COLLATE "pg_catalog"."default" NOT NULL,
  "notice_content" text COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(255) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_notice"."notice_id" IS '公告ID';
COMMENT ON COLUMN "public"."sys_notice"."notice_title" IS '公告标题';
COMMENT ON COLUMN "public"."sys_notice"."notice_type" IS '公告类型（1通知 2公告）';
COMMENT ON COLUMN "public"."sys_notice"."notice_content" IS '公告内容';
COMMENT ON COLUMN "public"."sys_notice"."status" IS '公告状态（0正常 1关闭）';
COMMENT ON COLUMN "public"."sys_notice"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_notice"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_notice"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_notice"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_notice"."remark" IS '备注';
COMMENT ON TABLE "public"."sys_notice" IS '通知公告表';

-- ----------------------------
-- Records of sys_notice
-- ----------------------------
INSERT INTO "public"."sys_notice" VALUES (2, '维护通知：2024-06-25 优勘系统凌晨维护', '1', '<p>\</p>', '0', 'admin', '2021-05-26 18:56:31', 'admin', '2024-06-26 17:24:32.775892', '管理员');
INSERT INTO "public"."sys_notice" VALUES (1, '温馨提醒：2024-06-26 优勘新版本发布啦', '2', '<p>\</p>', '0', 'admin', '2021-05-26 18:56:31', 'admin', '2024-06-26 17:25:21.69371', '管理员');

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_oper_log";
CREATE TABLE "public"."sys_oper_log" (
  "oper_id" int8 NOT NULL DEFAULT nextval('sys_oper_log_oper_id_seq'::regclass),
  "title" varchar(50) COLLATE "pg_catalog"."default",
  "business_type" char(1) COLLATE "pg_catalog"."default",
  "method" varchar(100) COLLATE "pg_catalog"."default",
  "request_method" varchar(10) COLLATE "pg_catalog"."default",
  "operator_type" char(1) COLLATE "pg_catalog"."default",
  "oper_name" varchar(50) COLLATE "pg_catalog"."default",
  "dept_name" varchar(50) COLLATE "pg_catalog"."default",
  "oper_url" varchar(255) COLLATE "pg_catalog"."default",
  "oper_ip" varchar(128) COLLATE "pg_catalog"."default",
  "oper_location" varchar(255) COLLATE "pg_catalog"."default",
  "oper_param" varchar(2000) COLLATE "pg_catalog"."default",
  "json_result" varchar(2000) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "error_msg" varchar(2000) COLLATE "pg_catalog"."default",
  "oper_time" timestamp(6),
  "cost_time" int8 DEFAULT 0
)
;
COMMENT ON COLUMN "public"."sys_oper_log"."oper_id" IS '日志主键';
COMMENT ON COLUMN "public"."sys_oper_log"."title" IS '模块标题';
COMMENT ON COLUMN "public"."sys_oper_log"."business_type" IS '业务类型（0其它 1新增 2修改 3删除）';
COMMENT ON COLUMN "public"."sys_oper_log"."method" IS '方法名称';
COMMENT ON COLUMN "public"."sys_oper_log"."request_method" IS '请求方式';
COMMENT ON COLUMN "public"."sys_oper_log"."operator_type" IS '操作类别（0其它 1后台用户 2手机端用户）';
COMMENT ON COLUMN "public"."sys_oper_log"."oper_name" IS '操作人员';
COMMENT ON COLUMN "public"."sys_oper_log"."dept_name" IS '部门名称';
COMMENT ON COLUMN "public"."sys_oper_log"."oper_url" IS '请求URL';
COMMENT ON COLUMN "public"."sys_oper_log"."oper_ip" IS '主机地址';
COMMENT ON COLUMN "public"."sys_oper_log"."oper_location" IS '操作地点';
COMMENT ON COLUMN "public"."sys_oper_log"."oper_param" IS '请求参数';
COMMENT ON COLUMN "public"."sys_oper_log"."json_result" IS '返回参数';
COMMENT ON COLUMN "public"."sys_oper_log"."status" IS '操作状态（0正常 1异常）';
COMMENT ON COLUMN "public"."sys_oper_log"."error_msg" IS '错误消息';
COMMENT ON COLUMN "public"."sys_oper_log"."oper_time" IS '操作时间';
COMMENT ON TABLE "public"."sys_oper_log" IS '操作日志记录';

-- ----------------------------
-- Records of sys_oper_log
-- ----------------------------
INSERT INTO "public"."sys_oper_log" VALUES (1, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":["61725"],"isCoordinateReversed":false,"projectId":"144","type":"房建柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-06-24 11:04:23.667492', 187);
INSERT INTO "public"."sys_oper_log" VALUES (2, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":["61726"],"isCoordinateReversed":false,"projectId":"144","type":"房建柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-06-24 11:04:26.91062', 174);
INSERT INTO "public"."sys_oper_log" VALUES (3, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":["61727"],"isCoordinateReversed":false,"projectId":"144","type":"房建柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-06-24 11:04:28.764163', 164);
INSERT INTO "public"."sys_oper_log" VALUES (4, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":["61728"],"isCoordinateReversed":false,"projectId":"144","type":"房建柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-06-24 11:04:30.418628', 178);
INSERT INTO "public"."sys_oper_log" VALUES (5, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":["61729"],"isCoordinateReversed":false,"projectId":"144","type":"房建柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-06-24 11:04:33.103079', 169);
INSERT INTO "public"."sys_oper_log" VALUES (6, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":["61468"],"isCoordinateReversed":false,"projectId":"143","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-24 11:05:11.515475', 639);
INSERT INTO "public"."sys_oper_log" VALUES (7, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":["61468"],"isCoordinateReversed":false,"projectId":"143","type":"市政道路柱状图"}', NULL, '0', NULL, '2024-06-24 11:05:20.042959', 312);
INSERT INTO "public"."sys_oper_log" VALUES (8, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":[],"projectId":"143","type":"岩芯照片"}', NULL, '1', '项目内暂无岩芯照片', '2024-06-24 11:05:30.410755', 395);
INSERT INTO "public"."sys_oper_log" VALUES (9, '钻孔设计', '2', 'com.utum.borehole.controller.ZkDesignController.update()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole-design/update', '127.0.0.1', '内网IP', '{"belongProjectId":"143","boreCreator":"表格录入","boreDepth":"30.38","boreRequireText":"进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风","boreStatus":1,"boreType":"静力触探孔","boreholeCode":"ZK01","boreholeProperty":"一般孔","coordinateE":490293.979,"coordinateN":2854273.417,"epsg":2429,"holeDiameter":null,"id":"61467","isFrozen":0,"offsetValue":null,"orificeElevation":null,"waterLevel":null,"wellDepth":null}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:06:00.660457', 64);
INSERT INTO "public"."sys_oper_log" VALUES (10, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '127.0.0.1', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[1,102,105,106,1012,1025,1030,2000,2001,3001,2008,2011,3037,3038,3039,3040,3041,3042,2002,2003,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2009,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2006,2007,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:11:58.272705', 196);
INSERT INTO "public"."sys_oper_log" VALUES (11, '用户管理', '4', 'com.utum.web.controller.system.SysUserController.insertAuthRole()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user/authRole', '127.0.0.1', '内网IP', '{"roleIds":"2","userId":"171"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:12:31.135596', 62);
INSERT INTO "public"."sys_oper_log" VALUES (12, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":18,"deptName":"勘测一所","leader":"","orderNum":1,"params":{},"parentId":1,"status":"0"},"deptId":18,"email":"wf@gdadri.com","nickName":"王芳","params":{},"phonenumber":"13380079605","postIds":[],"roleIds":[2],"roles":[{"admin":false,"dataScope":"2","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"params":{},"roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0"}],"status":"0","updateBy":"admin","userId":171,"userName":"wf"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:12:35.502952', 194);
INSERT INTO "public"."sys_oper_log" VALUES (13, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"xfl@gdadri.com","nickName":"谢福林","params":{},"phonenumber":"13822216580","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":162,"userName":"xfl"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:13:43.673604', 200);
INSERT INTO "public"."sys_oper_log" VALUES (14, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":18,"deptName":"勘测一所","leader":"","orderNum":1,"params":{},"parentId":1,"status":"0"},"deptId":18,"email":"zcz@gdadri.com","nickName":"张传智","params":{},"phonenumber":"19902277331","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":161,"userName":"zcz"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:13:59.772636', 199);
INSERT INTO "public"."sys_oper_log" VALUES (15, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":18,"deptName":"勘测一所","leader":"","orderNum":1,"params":{},"parentId":1,"status":"0"},"deptId":18,"email":"yj@gdadri.com","nickName":"余健","params":{},"phonenumber":"19902277102","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":163,"userName":"yj"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:03.852655', 200);
INSERT INTO "public"."sys_oper_log" VALUES (16, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":30,"deptName":"检测鉴定所","leader":"","orderNum":6,"params":{},"parentId":1,"status":"0"},"deptId":30,"email":"66190151@qq.com","nickName":"陈小花","params":{},"phonenumber":"13560140037","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":189,"userName":"cxh"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:08.322772', 200);
INSERT INTO "public"."sys_oper_log" VALUES (18, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,2,24","children":[],"deptId":25,"deptName":"开发部","leader":"","orderNum":1,"params":{},"parentId":24,"status":"0"},"deptId":25,"email":"1009608874@qq.com","nickName":"彭孝谱","params":{},"phonenumber":"15377186128","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":165,"userName":"pengxiaopu"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:16.439538', 196);
INSERT INTO "public"."sys_oper_log" VALUES (20, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":18,"deptName":"勘测一所","leader":"","orderNum":1,"params":{},"parentId":1,"status":"0"},"deptId":18,"email":"19928319768@gdadri.com","nickName":"吴海祥","params":{},"phonenumber":"19928319768","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":172,"userName":"whx"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:24.055908', 198);
INSERT INTO "public"."sys_oper_log" VALUES (22, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"402244410@qq.com","nickName":"黄创荣","params":{},"phonenumber":"19925818720","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":167,"userName":"hcr"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:29.657534', 190);
INSERT INTO "public"."sys_oper_log" VALUES (23, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"402244410@qq.com","nickName":"黄创荣","params":{},"phonenumber":"19925818720","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":167,"userName":"hcr"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:30.141027', 193);
INSERT INTO "public"."sys_oper_log" VALUES (25, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":18,"deptName":"勘测一所","leader":"","orderNum":1,"params":{},"parentId":1,"status":"0"},"deptId":18,"email":"17729992129@gdadri.com","nickName":"邢振新","params":{},"phonenumber":"17729992129","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":170,"userName":"xzx"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:20.72417', 190);
INSERT INTO "public"."sys_oper_log" VALUES (27, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"756519162@qq.com","nickName":"王衍飞","params":{},"phonenumber":"19902277195","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":174,"userName":"wyf"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:31.225953', 192);
INSERT INTO "public"."sys_oper_log" VALUES (30, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":29,"deptName":"物探所","leader":"","orderNum":5,"params":{},"parentId":1,"status":"0"},"deptId":29,"email":"ligy@gdadri.com","nickName":"李关勇","params":{},"phonenumber":"18002239878","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":179,"userName":"lgy"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:42.477406', 191);
INSERT INTO "public"."sys_oper_log" VALUES (32, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":29,"deptName":"物探所","leader":"","orderNum":5,"params":{},"parentId":1,"status":"0"},"deptId":29,"email":"zky@gdadri.com","nickName":"赵凯阳","params":{},"phonenumber":"18002239880","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":181,"userName":"zky"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:49.543055', 196);
INSERT INTO "public"."sys_oper_log" VALUES (34, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":26,"deptName":"总师室","leader":"","orderNum":3,"params":{},"parentId":1,"status":"0"},"deptId":26,"email":"zhb@gdadri.com","nickName":"周洪波","params":{},"phonenumber":"13380061177","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":184,"userName":"zhb"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:57.510636', 198);
INSERT INTO "public"."sys_oper_log" VALUES (36, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1","children":[],"deptId":1,"deptName":"内部架构","leader":"","orderNum":1,"params":{},"parentId":-1,"status":"0"},"deptId":1,"email":"gdt@gdadri.com","nickName":"郭典塔","params":{},"phonenumber":"13392631006","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":186,"userName":"gdt"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:16:06.759632', 187);
INSERT INTO "public"."sys_oper_log" VALUES (38, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":18,"deptName":"勘测一所","leader":"","orderNum":1,"params":{},"parentId":1,"status":"0"},"deptId":18,"email":"zhs@gdadri.com","nickName":"赵骕","params":{},"phonenumber":"13380079607","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":194,"userName":"zs"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:17:00.673887', 188);
INSERT INTO "public"."sys_oper_log" VALUES (129, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"市政道路柱状图"}', NULL, '0', NULL, '2024-06-26 15:26:28.626217', 347);
INSERT INTO "public"."sys_oper_log" VALUES (17, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":26,"deptName":"总师室","leader":"","orderNum":3,"params":{},"parentId":1,"status":"0"},"deptId":26,"email":"gsw@gdadri.com","nickName":"龚仕伟","params":{},"phonenumber":"13380079819","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":166,"userName":"gsw"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:12.806688', 186);
INSERT INTO "public"."sys_oper_log" VALUES (19, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,2,24","children":[],"deptId":25,"deptName":"开发部","leader":"","orderNum":1,"params":{},"parentId":24,"status":"0"},"deptId":25,"email":"1009608874@qq.com","nickName":"彭孝谱","params":{},"phonenumber":"15377186128","postIds":[],"roleIds":[2],"roles":[{"admin":false,"dataScope":"2","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"params":{},"roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0"}],"status":"0","updateBy":"admin","userId":165,"userName":"pengxiaopu"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:20.440869', 200);
INSERT INTO "public"."sys_oper_log" VALUES (21, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"glg@gdadri.com","nickName":"郭利国","params":{},"phonenumber":"19902217525","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":169,"userName":"glg"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:26.874508', 197);
INSERT INTO "public"."sys_oper_log" VALUES (24, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":18,"deptName":"勘测一所","leader":"","orderNum":1,"params":{},"parentId":1,"status":"0"},"deptId":18,"email":"19928319768@gdadri.com","nickName":"吴海祥","params":{},"phonenumber":"19928319768","postIds":[],"roleIds":[2],"roles":[{"admin":false,"dataScope":"2","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"params":{},"roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0"}],"status":"0","updateBy":"admin","userId":172,"userName":"whx"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:14:33.77345', 212);
INSERT INTO "public"."sys_oper_log" VALUES (26, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"zhbzh@gdadri.com","nickName":"周波照","params":{},"phonenumber":"13380079599","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":173,"userName":"zbz"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:26.527463', 204);
INSERT INTO "public"."sys_oper_log" VALUES (28, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"19902277153@gdadri.com","nickName":"宋雨浩","params":{},"phonenumber":"19902277153","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":176,"userName":"syh"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:35.027834', 198);
INSERT INTO "public"."sys_oper_log" VALUES (29, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":27,"deptName":"办公室","leader":"","orderNum":4,"params":{},"parentId":1,"status":"0"},"deptId":27,"email":"cm@gdadri.com","nickName":"蔡梅","params":{},"phonenumber":"18928875772","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":177,"userName":"cm"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:38.858012', 198);
INSERT INTO "public"."sys_oper_log" VALUES (31, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":29,"deptName":"物探所","leader":"","orderNum":5,"params":{},"parentId":1,"status":"0"},"deptId":29,"email":"18922100872@gdadri.com","nickName":"张亮亮","params":{},"phonenumber":"18922100872","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":180,"userName":"zll"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:46.128544', 196);
INSERT INTO "public"."sys_oper_log" VALUES (33, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":29,"deptName":"物探所","leader":"","orderNum":5,"params":{},"parentId":1,"status":"0"},"deptId":29,"email":"nightbarboss@qq.com","nickName":"陈一旼","params":{},"phonenumber":"19925818426","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":182,"userName":"cym"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:15:53.758994', 200);
INSERT INTO "public"."sys_oper_log" VALUES (35, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1","children":[],"deptId":1,"deptName":"内部架构","leader":"","orderNum":1,"params":{},"parentId":-1,"status":"0"},"deptId":1,"email":"ljun@gdadri.com","nickName":"吕军","params":{},"phonenumber":"13380079866","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":185,"userName":"ljun"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:16:03.045543', 200);
INSERT INTO "public"."sys_oper_log" VALUES (37, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":18,"deptName":"勘测一所","leader":"","orderNum":1,"params":{},"parentId":1,"status":"0"},"deptId":18,"email":"zhayi@gdadri.com","loginDate":"2024-06-24 11:10:09.799","loginIp":"127.0.0.1","nickName":"张毅","params":{},"phonenumber":"18928875702","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":159,"userName":"zhayi"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:16:54.063424', 199);
INSERT INTO "public"."sys_oper_log" VALUES (39, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":30,"deptName":"检测鉴定所","leader":"","orderNum":6,"params":{},"parentId":1,"status":"0"},"deptId":30,"email":"18922100398@gdadri.com","nickName":"周明南","params":{},"phonenumber":"18922100398","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":192,"userName":"zmn"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:17:06.197987', 199);
INSERT INTO "public"."sys_oper_log" VALUES (40, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":30,"deptName":"检测鉴定所","leader":"","orderNum":6,"params":{},"parentId":1,"status":"0"},"deptId":30,"email":"18819431480@gdadri.com","nickName":"齐培杉","params":{},"phonenumber":"18819431480","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":190,"userName":"qps"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:17:11.56341', 186);
INSERT INTO "public"."sys_oper_log" VALUES (42, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"hlh@gdadri.com","nickName":"黄林海","params":{},"phonenumber":"13380079606","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":175,"userName":"hlh"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:18:12.018443', 199);
INSERT INTO "public"."sys_oper_log" VALUES (44, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":30,"deptName":"检测鉴定所","leader":"","orderNum":6,"params":{},"parentId":1,"status":"0"},"deptId":30,"email":"xln@gdadri.com","nickName":"谢琳","params":{},"phonenumber":"18002239509","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":191,"userName":"xl"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:19:03.402092', 226);
INSERT INTO "public"."sys_oper_log" VALUES (46, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":27,"deptName":"办公室","leader":"","orderNum":4,"params":{},"parentId":1,"status":"0"},"deptId":27,"email":"19925818721@gdadri.com","nickName":"李美玲","params":{},"phonenumber":"19925818721","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":178,"userName":"lml"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:19:16.974832', 200);
INSERT INTO "public"."sys_oper_log" VALUES (48, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":30,"deptName":"检测鉴定所","leader":"","orderNum":6,"params":{},"parentId":1,"status":"0"},"deptId":30,"email":"llm@gdadri.com","nickName":"李丽敏","params":{},"phonenumber":"18002239508","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":188,"userName":"lilm"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:19:25.738759', 201);
INSERT INTO "public"."sys_oper_log" VALUES (50, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"gsb@gdadri.com","nickName":"郭盛宾","params":{},"phonenumber":"19925817949","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":160,"userName":"gsb"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:19:37.529705', 198);
INSERT INTO "public"."sys_oper_log" VALUES (41, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":26,"deptName":"总师室","leader":"","orderNum":3,"params":{},"parentId":1,"status":"0"},"deptId":26,"email":"shs@gdadri.com","nickName":"石汉生","params":{},"phonenumber":"13380079228","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":183,"userName":"shs"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:17:18.881959', 190);
INSERT INTO "public"."sys_oper_log" VALUES (43, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"wwy@gdadri.com","nickName":"吴文远","params":{},"phonenumber":"19925818863","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":168,"userName":"wwy"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:18:44.167671', 198);
INSERT INTO "public"."sys_oper_log" VALUES (45, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":30,"deptName":"检测鉴定所","leader":"","orderNum":6,"params":{},"parentId":1,"status":"0"},"deptId":30,"email":"zhzhd@gdadri.com","nickName":"周志东","params":{},"phonenumber":"18928875840","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":193,"userName":"zzd"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:19:08.603547', 195);
INSERT INTO "public"."sys_oper_log" VALUES (47, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":30,"deptName":"检测鉴定所","leader":"","orderNum":6,"params":{},"parentId":1,"status":"0"},"deptId":30,"email":"13539991624@gdadri.com","nickName":"刘丽媚","params":{},"phonenumber":"13539991624","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":187,"userName":"llm"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:19:21.935386', 191);
INSERT INTO "public"."sys_oper_log" VALUES (49, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '127.0.0.1', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1,1","children":[],"deptId":19,"deptName":"勘测二所","leader":"","orderNum":2,"params":{},"parentId":1,"status":"0"},"deptId":19,"email":"lds@gdadri.com","nickName":"罗东生","params":{},"phonenumber":"18002239506","postIds":[],"roleIds":[2],"roles":[],"status":"0","updateBy":"admin","userId":158,"userName":"lds"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-24 11:19:32.533515', 198);
INSERT INTO "public"."sys_oper_log" VALUES (51, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[{"data":"[true,true,true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"15ed8806de2e49499857de08cdbb8acc","params":{},"sampingCode":"s1","sampingDepth":"1.0-2.0","sampingId":"72907967c7a2bd5ce9f497f54fd45d42","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:04","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[null,null,true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"1fcb6e2d3f554b78972d7f8132597e3a","params":{},"sampingCode":"s3","sampingDepth":"3.0-4.0","sampingId":"4219973063aad895fb06f0eee0cebd15","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:19","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 12:11:58.93499', 14);
INSERT INTO "public"."sys_oper_log" VALUES (52, '下载委托单', '5', 'com.utum.soiltest.controller.UkTestEntrustController.downEntrustExcel()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust/downEntrustExcel', '192.168.0.253', '内网IP', '{"entrustingOrganization":"123","entrustingPersonPhone":"123","entrustingPerson":"123","entrustDate":"2024-06-25","receiverPerson":"123","testType":"土样","remark":"123","id":"42e22a8b6851499aa85dc7ec9f00a109","requiresCompletionDate":"2024-06-26","receiverOrganization":"123123","projectName":"25test","projectId":"b24387b6c6ba420c9cb05783a130a1a4"}', NULL, '0', NULL, '2024-06-25 12:12:02.185956', 1227);
INSERT INTO "public"."sys_oper_log" VALUES (53, '【请填写功能名称】', '1', 'com.utum.soiltest.controller.UkTestEntrustController.add()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust/add', '192.168.0.253', '内网IP', '{"createTime":"2024-06-25 13:39:01","entrustDate":"2024-06-25","id":"560fe59b827e44098812e40147bf2a9c","params":{},"projectId":"b24387b6c6ba420c9cb05783a130a1a4","projectName":"25test","requiresCompletionDate":"2024-06-26","testType":"水样","updateTime":"2024-06-25 13:39:01"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 13:39:01.564759', 100);
INSERT INTO "public"."sys_oper_log" VALUES (54, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"560fe59b827e44098812e40147bf2a9c","zkEntrustSampings":[]}', '{"msg":"操作失败","code":500}', '0', NULL, '2024-06-25 13:39:14.630978', 5);
INSERT INTO "public"."sys_oper_log" VALUES (68, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'cq', '开发部', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":[],"projectId":"b24387b6c6ba420c9cb05783a130a1a4","type":"岩芯照片"}', NULL, '0', NULL, '2024-06-25 20:11:18.014519', 756);
INSERT INTO "public"."sys_oper_log" VALUES (130, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"地铁柱状图"}', NULL, '0', NULL, '2024-06-26 15:26:33.946331', 394);
INSERT INTO "public"."sys_oper_log" VALUES (55, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"560fe59b827e44098812e40147bf2a9c","zkEntrustSampings":[{"data":"[]","entrustId":"560fe59b827e44098812e40147bf2a9c","id":"9ae92f65d86244518ef59fc594cd3153","params":{},"sampingCode":"s5","sampingDepth":"1.0-5.0","sampingId":"cecadae07f89666a6490b89a65b6d584","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:41","smapingStatus":0,"smapingType":"水样","zkCode":"zk1"},{"data":"[]","entrustId":"560fe59b827e44098812e40147bf2a9c","id":"39c2787851184d1ebf9c1411ebfa8493","params":{},"sampingCode":"s7","sampingDepth":"1.0-10.0","sampingId":"335f3384cf43c2ebb3d0795a47e3e3a7","sampingName":"岩石","samplingTime":"2024-06-25 12:11:13","smapingStatus":0,"smapingType":"水样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 13:39:25.70516', 13);
INSERT INTO "public"."sys_oper_log" VALUES (56, '下载委托单', '5', 'com.utum.soiltest.controller.UkTestEntrustController.downEntrustExcel()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust/downEntrustExcel', '192.168.0.253', '内网IP', '{"entrustDate":"2024-06-25","testType":"水样","id":"560fe59b827e44098812e40147bf2a9c","requiresCompletionDate":"2024-06-26","projectName":"25test","projectId":"b24387b6c6ba420c9cb05783a130a1a4"}', NULL, '0', NULL, '2024-06-25 13:39:27.675282', 94);
INSERT INTO "public"."sys_oper_log" VALUES (57, '【请填写功能名称】', '1', 'com.utum.soiltest.controller.UkTestEntrustController.add()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust/add', '192.168.0.253', '内网IP', '{"createTime":"2024-06-25 13:40:36","entrustDate":"2024-06-25","id":"67c0eaae87fa4ec6ad9f9a6624145634","params":{},"projectId":"b24387b6c6ba420c9cb05783a130a1a4","projectName":"25test","requiresCompletionDate":"2024-06-26","testType":"岩样","updateTime":"2024-06-25 13:40:36"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 13:40:36.7735', 7);
INSERT INTO "public"."sys_oper_log" VALUES (58, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","zkEntrustSampings":[]}', '{"msg":"操作失败","code":500}', '0', NULL, '2024-06-25 13:40:41.200283', 4);
INSERT INTO "public"."sys_oper_log" VALUES (59, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","zkEntrustSampings":[{"data":"[]","entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","id":"cb8a41c9a9b44b76af0869041e23386d","params":{},"sampingCode":"s4","sampingDepth":"4.0-5.0","sampingId":"80c6beb11d8fa967ace16376579545bf","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:31","smapingStatus":0,"smapingType":"岩样","zkCode":"zk1"},{"data":"[]","entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","id":"8276175018984732ac972f6de3a4d11e","params":{},"sampingCode":"s6","sampingDepth":"7.0-8.0","sampingId":"b19f80c54b910ff8f75525981743d0f9","sampingName":"岩石","samplingTime":"2024-06-25 12:11:00","smapingStatus":0,"smapingType":"岩样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 13:40:45.891893', 12);
INSERT INTO "public"."sys_oper_log" VALUES (60, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","zkEntrustSampings":[{"data":"[null,null,true,true,true,true,true,true]","entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","id":"ac4ebfd4314341f889adbf77b550d2b0","params":{},"sampingCode":"s4","sampingDepth":"4.0-5.0","sampingId":"80c6beb11d8fa967ace16376579545bf","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:31","smapingStatus":0,"smapingType":"岩样","zkCode":"zk1"},{"data":"[]","entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","id":"dcbf88992b5348a9814e16d05cf0f9dc","params":{},"sampingCode":"s6","sampingDepth":"7.0-8.0","sampingId":"b19f80c54b910ff8f75525981743d0f9","sampingName":"岩石","samplingTime":"2024-06-25 12:11:00","smapingStatus":0,"smapingType":"岩样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 13:40:58.475139', 14);
INSERT INTO "public"."sys_oper_log" VALUES (61, '下载委托单', '5', 'com.utum.soiltest.controller.UkTestEntrustController.downEntrustExcel()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust/downEntrustExcel', '192.168.0.253', '内网IP', '{"entrustDate":"2024-06-25","testType":"岩样","id":"67c0eaae87fa4ec6ad9f9a6624145634","requiresCompletionDate":"2024-06-26","projectName":"25test","projectId":"b24387b6c6ba420c9cb05783a130a1a4"}', NULL, '0', NULL, '2024-06-25 13:40:59.95519', 101);
INSERT INTO "public"."sys_oper_log" VALUES (62, '字典类型', '9', 'com.utum.web.controller.system.SysDictTypeController.refreshCache()', 'DELETE', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/dict/type/refreshCache', '192.168.0.253', '内网IP', '{}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 19:39:41.19934', 81);
INSERT INTO "public"."sys_oper_log" VALUES (63, '地层描述', '2', 'com.utum.borehole.controller.ZkStratumDescriptionController.edit()', 'POST', '1', 'cq', '开发部', '/borehole/description/update', '192.168.0.253', '内网IP', '{"boreholeId":"17ca00eb56d6410e819895816f30cf7a","createTime":"2024-06-25 12:08:29","geologicalOrigin":"ml 人工填土","id":"532379e8520344ee840b4d1cc2389687","stratumBottomDepth":2.0,"stratumCode":"1-1-5","stratumColor":"褐黄","stratumHumidity":"稍湿","stratumIsChange":0,"stratumName":"黄土状粉质黏土","stratumStatus":"坚硬","stratumTopDepth":0.0,"stratumType":"土层","updateTime":"2024-06-25 12:08:29"}', NULL, '1', '不允许修改中间地层', '2024-06-25 19:56:49.260638', 14);
INSERT INTO "public"."sys_oper_log" VALUES (64, '岩芯照片', '1', 'com.utum.borehole.controller.ZkCorePhotoController.add()', 'POST', '1', 'cq', '开发部', '/borehole/core-photo/add', '192.168.0.253', '内网IP', '{"boreholeId":"17ca00eb56d6410e819895816f30cf7a","count":1,"createTime":"2024-06-25 19:59:01","description":"dhgrvr","endDepth":"10","id":"904bace2ee864c1db4ab5d55fa352d1d","images":"[\"/profile/upload/2024/06/25/17193167382040_20240625195858A015.jpg\"]","params":{},"sort":1,"startDepth":"5"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 19:59:01.588253', 17);
INSERT INTO "public"."sys_oper_log" VALUES (65, '岩芯照片', '1', 'com.utum.borehole.controller.ZkCorePhotoController.add()', 'POST', '1', 'cq', '开发部', '/borehole/core-photo/add', '192.168.0.253', '内网IP', '{"boreholeId":"17ca00eb56d6410e819895816f30cf7a","count":1,"createTime":"2024-06-25 19:59:36","description":"rjbrvvduid","endDepth":"21","id":"fca408bfac9b46ad88fb21b344c7c129","images":"[\"/profile/upload/2024/06/25/17193167741831_20240625195934A016.jpg\"]","params":{},"sort":1,"startDepth":"20"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 19:59:36.834503', 5);
INSERT INTO "public"."sys_oper_log" VALUES (66, '编辑岩芯照片', '2', 'com.utum.borehole.controller.ZkCorePhotoController.edit()', 'POST', '1', 'cq', '开发部', '/borehole/core-photo/edit', '192.168.0.253', '内网IP', '{"boreholeId":"17ca00eb56d6410e819895816f30cf7a","count":1,"createTime":"2024-06-25 19:59:36","description":"rjbrvvduid","endDepth":"21","id":"fca408bfac9b46ad88fb21b344c7c129","images":"[\"/profile/upload/2024/06/25/17193167741831_20240625195934A016.jpg\"]","params":{},"sort":2,"startDepth":"20","updateTime":"2024-06-25 19:59:42"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 19:59:42.575842', 5);
INSERT INTO "public"."sys_oper_log" VALUES (67, '编辑岩芯照片', '2', 'com.utum.borehole.controller.ZkCorePhotoController.edit()', 'POST', '1', 'cq', '开发部', '/borehole/core-photo/edit', '192.168.0.253', '内网IP', '{"boreholeId":"17ca00eb56d6410e819895816f30cf7a","count":1,"createTime":"2024-06-25 19:59:01","description":"dhgrvr","endDepth":"10","id":"904bace2ee864c1db4ab5d55fa352d1d","images":"[\"/profile/upload/2024/06/25/17193167382040_20240625195858A015.jpg\",\"/profile/upload/2024/06/25/17193168654932_20240625200105A017.jpg\"]","params":{},"sort":1,"startDepth":"5","updateTime":"2024-06-25 20:01:10"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 20:01:10.53015', 7);
INSERT INTO "public"."sys_oper_log" VALUES (69, '钻孔设计', '1', 'com.utum.borehole.controller.ZkDesignController.add()', 'POST', '1', 'cq', '开发部', '/borehole-design/add', '192.168.0.253', '内网IP', '{"belongProjectId":"b24387b6c6ba420c9cb05783a130a1a4","boreCreator":"cq","boreDepth":"10","boreStatus":0,"boreType":"取水试样钻孔","boreholeCode":"zk02","boreholeProperty":"控制孔","coordinateE":114.335495,"coordinateN":30.525914,"epsg":4326,"holeDiameter":null,"id":"QXWHLg0nOgNWZHha8UWmcX3yCydfBxiJ","isFrozen":0,"offsetValue":null,"orificeElevation":null,"waterLevel":null,"wellDepth":null}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 20:14:27.980808', 16);
INSERT INTO "public"."sys_oper_log" VALUES (70, '钻孔开孔', '1', 'com.utum.borehole.controller.ZkOpenHoleController.add()', 'POST', '1', 'cq', '开发部', '/borehole/hole', '192.168.0.253', '内网IP', '{"boreholeId":"QXWHLg0nOgNWZHha8UWmcX3yCydfBxiJ","createTime":"2024-06-25 20:14:41","id":"0e1da272cbf9755755610dd23b734c4c","imageUrl":"[\"/profile/upload/2024/06/25/17193176798783_20240625201440A018.jpg\"]","isDeviation":0,"isHinder":0,"openHoleUser":"cq","rigCaptain":"jizah","rigCode":"钻机1","rigId":"128276a4f7b9410a911dc79ef3e03c5b","updateTime":"2024-06-25 20:14:41"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 20:14:41.135588', 19);
INSERT INTO "public"."sys_oper_log" VALUES (71, '岩芯照片', '1', 'com.utum.borehole.controller.ZkCorePhotoController.add()', 'POST', '1', 'cq', '开发部', '/borehole/core-photo/add', '192.168.0.253', '内网IP', '{"boreholeId":"QXWHLg0nOgNWZHha8UWmcX3yCydfBxiJ","count":1,"createTime":"2024-06-25 20:14:59","description":"urbvbsne","endDepth":"6","id":"395910c3e57b419b9ae92684759f5dfc","images":"[\"/profile/upload/2024/06/25/17193176972574_20240625201457A019.jpg\"]","params":{},"sort":1,"startDepth":"5"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 20:14:59.486928', 54);
INSERT INTO "public"."sys_oper_log" VALUES (72, '项目', '2', 'com.utum.project.controller.UkProjectController.edit()', 'POST', '1', 'cq', '开发部', '/project/project/modify', '192.168.0.253', '内网IP', '{"belongDeptId":25,"id":"b24387b6c6ba420c9cb05783a130a1a4","ownerCompany":"","projectArea":"湖北省,武汉市","projectCode":"25test","projectConfig":"{\"singlePointMultiPoint\":true,\"isStandardLayerStronglyAssociated\":false,\"isIterationRecordingRequired\":true}","projectCoordinates":"POINT Z (114.313787 30.273775 0)","projectDescription":"","projectImageUrl":"","projectLeader":195,"projectLocation":"湖北省武汉市江夏区乌龙泉街道工人村路西北约729米","projectName":"25test","projectPlanEndTime":"2024-06-26 00:00:00","projectPlanStartTime":"2024-06-25 00:00:00","projectStage":"未开始","projectType":"公路","soilTestCompany":"","subpackageCompany":"","surveyCompany":"","updateTime":"2024-06-25 20:15:40.487"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 20:15:40.515635', 19);
INSERT INTO "public"."sys_oper_log" VALUES (73, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'cq', '开发部', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":[],"projectId":"b24387b6c6ba420c9cb05783a130a1a4","type":"岩芯照片"}', NULL, '0', NULL, '2024-06-25 20:16:26.328058', 122);
INSERT INTO "public"."sys_oper_log" VALUES (74, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"钻孔柱状图"}', NULL, '0', NULL, '2024-06-25 20:21:34.47642', 814);
INSERT INTO "public"."sys_oper_log" VALUES (75, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-25 20:24:10.434287', 476);
INSERT INTO "public"."sys_oper_log" VALUES (76, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61612"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2024-06-25 20:24:18.471671', 18);
INSERT INTO "public"."sys_oper_log" VALUES (77, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61612"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2024-06-25 20:24:21.908209', 17);
INSERT INTO "public"."sys_oper_log" VALUES (78, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61612"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2024-06-25 20:24:25.627512', 16);
INSERT INTO "public"."sys_oper_log" VALUES (79, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61612"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2024-06-25 20:24:28.919667', 17);
INSERT INTO "public"."sys_oper_log" VALUES (80, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61612"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2024-06-25 20:24:36.584275', 15);
INSERT INTO "public"."sys_oper_log" VALUES (81, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664","61612"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2024-06-25 20:28:08.5226', 47);
INSERT INTO "public"."sys_oper_log" VALUES (82, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-25 20:28:11.30807', 233);
INSERT INTO "public"."sys_oper_log" VALUES (83, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-25 20:28:24.694387', 214);
INSERT INTO "public"."sys_oper_log" VALUES (84, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-25 20:30:03.093643', 272);
INSERT INTO "public"."sys_oper_log" VALUES (85, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":true,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-25 20:30:08.966018', 190);
INSERT INTO "public"."sys_oper_log" VALUES (86, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":true,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-25 20:30:24.818981', 184);
INSERT INTO "public"."sys_oper_log" VALUES (87, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":true,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-25 20:33:40.811105', 198);
INSERT INTO "public"."sys_oper_log" VALUES (88, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":true,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-25 20:33:44.489184', 181);
INSERT INTO "public"."sys_oper_log" VALUES (89, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":true,"projectId":"148","type":"市政道路柱状图"}', NULL, '0', NULL, '2024-06-25 20:34:39.218576', 329);
INSERT INTO "public"."sys_oper_log" VALUES (90, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":true,"projectId":"148","type":"市政道路柱状图"}', NULL, '0', NULL, '2024-06-25 20:34:42.773965', 211);
INSERT INTO "public"."sys_oper_log" VALUES (91, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":true,"projectId":"148","type":"地铁柱状图"}', NULL, '0', NULL, '2024-06-25 20:35:34.798079', 301);
INSERT INTO "public"."sys_oper_log" VALUES (92, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"checkList":[1],"projectId":"148","type":"岩土工程钻探Excel","userId":1}', NULL, '0', NULL, '2024-06-25 20:40:47.986255', 421);
INSERT INTO "public"."sys_oper_log" VALUES (93, '地层描述调整', '2', 'com.utum.inside.controller.ZkStratumDescriptionAdjustmentController.split()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/inside/description/split', '192.168.0.253', '内网IP', '{"boreholeId":"61612","completeness":"","createTime":"2024-06-25 20:52:14","description":"以填粘性土为主，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。","fillerDescription":"","fillerName":"","fillingStatus":"","hardness":"","id":"34d8ef2687c02fb8d5da6b23648de82a","imageUrl":"[]","recoveryRatio":"","rockRqd":"","standardStratumId":"","stratumBottomDepth":6.1,"stratumCode":"1-0-0","stratumColor":"棕红","stratumHumidity":"稍湿","stratumIsChange":0,"stratumName":"素填土","stratumStatus":"松散","stratumTopDepth":3.0,"stratumType":"土层","updateTime":"2024-06-25 20:52:14","weatheringDegree":""}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-25 20:52:14.860334', 70);
INSERT INTO "public"."sys_oper_log" VALUES (94, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","zkEntrustSampings":[{"data":"[null,null,true,true,true,true,true,true]","entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","id":"ce678b96f1834856bac0e70653a1bf0a","params":{},"sampingCode":"s4","sampingDepth":"4.0-5.0","sampingId":"80c6beb11d8fa967ace16376579545bf","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:31","smapingStatus":0,"smapingType":"岩样","zkCode":"zk1"},{"data":"[]","entrustId":"67c0eaae87fa4ec6ad9f9a6624145634","id":"ce6702cab02c49ad8d74b2e4c3f72e3b","params":{},"sampingCode":"s6","sampingDepth":"7.0-8.0","sampingId":"b19f80c54b910ff8f75525981743d0f9","sampingName":"岩石","samplingTime":"2024-06-25 12:11:00","smapingStatus":0,"smapingType":"岩样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 09:19:12.178967', 21);
INSERT INTO "public"."sys_oper_log" VALUES (95, '【请填写功能名称】', '1', 'com.utum.soiltest.controller.UkTestEntrustController.add()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust/add', '192.168.0.253', '内网IP', '{"createTime":"2024-06-26 09:20:06","entrustDate":"2024-06-26","entrustingOrganization":"utum","entrustingPerson":"utum","entrustingPersonPhone":"188","id":"9b3e8868fe95473da9a2377c5ee6e694","params":{},"projectId":"b24387b6c6ba420c9cb05783a130a1a4","projectName":"25test","receiverOrganization":"utum1","receiverPerson":"utum1","requiresCompletionDate":"2024-06-27","testType":"土样","updateTime":"2024-06-26 09:20:06"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 09:20:06.745926', 8);
INSERT INTO "public"."sys_oper_log" VALUES (96, '【请填写功能名称】', '3', 'com.utum.soiltest.controller.UkTestEntrustController.remove()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust/delete', '192.168.0.253', '内网IP', '{"ids":["9b3e8868fe95473da9a2377c5ee6e694"]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 09:20:11.592681', 23);
INSERT INTO "public"."sys_oper_log" VALUES (97, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[{"data":"[true,true,true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"58f92eba33544bfc8304a720a7e655b8","params":{},"sampingCode":"s1","sampingDepth":"1.0-2.0","sampingId":"72907967c7a2bd5ce9f497f54fd45d42","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:04","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[null,null,true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"ef4f32e620c84d99931c0141d601e7d9","params":{},"sampingCode":"s3","sampingDepth":"3.0-4.0","sampingId":"4219973063aad895fb06f0eee0cebd15","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:19","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 09:20:14.491038', 12);
INSERT INTO "public"."sys_oper_log" VALUES (98, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[{"data":"[true,true,true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"20389f49e3384d15827deee539f17dca","params":{},"sampingCode":"s1","sampingDepth":"1.0-2.0","sampingId":"72907967c7a2bd5ce9f497f54fd45d42","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:04","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[null,null,true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"3a0e3b13fc134a56a3a57e643a779738","params":{},"sampingCode":"s3","sampingDepth":"3.0-4.0","sampingId":"4219973063aad895fb06f0eee0cebd15","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:19","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 09:22:23.105891', 39);
INSERT INTO "public"."sys_oper_log" VALUES (99, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[]}', '{"msg":"操作失败","code":500}', '0', NULL, '2024-06-26 09:22:26.446921', 50);
INSERT INTO "public"."sys_oper_log" VALUES (100, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[]}', '{"msg":"操作失败","code":500}', '0', NULL, '2024-06-26 09:23:26.182647', 5);
INSERT INTO "public"."sys_oper_log" VALUES (101, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[]}', '{"msg":"操作失败","code":500}', '0', NULL, '2024-06-26 09:26:47.895806', 7);
INSERT INTO "public"."sys_oper_log" VALUES (102, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[{"data":"[]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"a907909d760e43eaa961336c9595621f","params":{},"sampingCode":"s1","sampingDepth":"1.0-2.0","sampingId":"72907967c7a2bd5ce9f497f54fd45d42","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:04","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"1d44abf7bbe9421e87196addd008d8b8","params":{},"sampingCode":"s3","sampingDepth":"3.0-4.0","sampingId":"4219973063aad895fb06f0eee0cebd15","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:19","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 09:26:50.278948', 12);
INSERT INTO "public"."sys_oper_log" VALUES (103, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[{"data":"[true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"4823ac6cf80d4affb5de857254584cd7","params":{},"sampingCode":"s1","sampingDepth":"1.0-2.0","sampingId":"72907967c7a2bd5ce9f497f54fd45d42","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:04","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[null,null,null,\"true\",true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"42fe74f34859452f9c89877cfec0eae8","params":{},"sampingCode":"s3","sampingDepth":"3.0-4.0","sampingId":"4219973063aad895fb06f0eee0cebd15","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:19","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 09:28:10.812166', 19);
INSERT INTO "public"."sys_oper_log" VALUES (104, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[{"data":"[true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"f6a4571eeb6645c5b197e49d0913a0d9","params":{},"sampingCode":"s1","sampingDepth":"1.0-2.0","sampingId":"72907967c7a2bd5ce9f497f54fd45d42","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:04","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[null,null,null,\"true\",true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"c4cf3ea062b340048d83f8820d41617c","params":{},"sampingCode":"s3","sampingDepth":"3.0-4.0","sampingId":"4219973063aad895fb06f0eee0cebd15","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:19","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 09:28:34.978177', 13);
INSERT INTO "public"."sys_oper_log" VALUES (105, '下载委托单', '5', 'com.utum.soiltest.controller.UkTestEntrustController.downEntrustExcel()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust/downEntrustExcel', '192.168.0.253', '内网IP', '{"entrustingOrganization":"123","entrustingPersonPhone":"123","entrustingPerson":"123","entrustDate":"2024-06-25","receiverPerson":"123","testType":"土样","remark":"123","id":"42e22a8b6851499aa85dc7ec9f00a109","requiresCompletionDate":"2024-06-26","receiverOrganization":"123123","projectName":"25test","projectId":"b24387b6c6ba420c9cb05783a130a1a4"}', NULL, '0', NULL, '2024-06-26 09:30:22.850476', 134);
INSERT INTO "public"."sys_oper_log" VALUES (106, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61612"],"isCoordinateReversed":false,"projectId":"148","type":"钻孔柱状图"}', NULL, '0', NULL, '2024-06-26 09:56:03.405917', 189);
INSERT INTO "public"."sys_oper_log" VALUES (107, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61612","61664"],"isCoordinateReversed":false,"projectId":"148","type":"钻孔柱状图"}', NULL, '0', NULL, '2024-06-26 09:56:07.11849', 304);
INSERT INTO "public"."sys_oper_log" VALUES (108, '离线同步', '6', 'com.utum.web.controller.system.SysSyncController.single()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/sync/single', '192.168.1.56', '内网IP', '{"data":{"id":"5609d6dbe9a042a7a0f553fc056da689","boreholeId":"61470","stratumCode":"1-1-3","stratumType":"土层","stratumName":"素填土","stratumTopDepth":0,"stratumBottomDepth":5,"stratumIsChange":0},"id":"5609d6dbe9a042a7a0f553fc056da689","operationType":"INSERT","projectId":"143","state":"HANDLING","tableName":"zk_stratum_description"}', '{"msg":"同步成功","code":200}', '0', NULL, '2024-06-26 10:36:14.409916', 131);
INSERT INTO "public"."sys_oper_log" VALUES (109, '地层描述', '1', 'com.utum.borehole.controller.ZkStratumDescriptionController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole/description', '192.168.1.56', '内网IP', '{"boreholeId":"61471","geologicalOrigin":"333","id":"225fb0fd10df47f3b39caf29e5763bb5","stratumBottomDepth":0.0,"stratumCode":"3-45-5","stratumIsChange":0,"stratumName":"3333","stratumTopDepth":0.0,"stratumType":"土层"}', NULL, '1', '起始深度大于等于结束深度,添加失败', '2024-06-26 11:12:47.948599', 45);
INSERT INTO "public"."sys_oper_log" VALUES (110, '地层描述', '1', 'com.utum.borehole.controller.ZkStratumDescriptionController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole/description', '192.168.1.56', '内网IP', '{"boreholeId":"61471","createTime":"2024-06-26 11:12:52","geologicalOrigin":"333","id":"b0d933a4f4874125b6414b62b5b831e3","stratumBottomDepth":12.0,"stratumCode":"3-45-5","stratumIsChange":0,"stratumName":"3333","stratumTopDepth":0.0,"stratumType":"土层","updateTime":"2024-06-26 11:12:52"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 11:12:52.658614', 59);
INSERT INTO "public"."sys_oper_log" VALUES (111, '地层描述', '2', 'com.utum.borehole.controller.ZkStratumDescriptionController.edit()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole/description/update', '192.168.1.56', '内网IP', '{"boreholeId":"61471","createTime":"2024-06-26 11:12:52","geologicalOrigin":"3333","id":"b0d933a4f4874125b6414b62b5b831e3","stratumBottomDepth":12.0,"stratumCode":"3-45-5","stratumIsChange":0,"stratumName":"3333","stratumTopDepth":0.0,"stratumType":"土层","updateTime":"2024-06-26 11:13:00"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 11:13:00.454315', 96);
INSERT INTO "public"."sys_oper_log" VALUES (112, '岩芯照片', '1', 'com.utum.borehole.controller.ZkCorePhotoController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole/core-photo/add', '192.168.1.56', '内网IP', '{"boreholeId":"61470","count":1,"createTime":"2024-06-26 11:18:56","description":"aaaa","endDepth":"5","id":"33b6b56377a24d0e8ecbd86123081c4a","images":"[\"/profile/upload/2024/06/26/17193719343550_20240626111856A001.jpg\"]","params":{},"sort":1,"startDepth":"1"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 11:18:57.327141', 83);
INSERT INTO "public"."sys_oper_log" VALUES (113, '编辑岩芯照片', '2', 'com.utum.borehole.controller.ZkCorePhotoController.edit()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole/core-photo/edit', '192.168.1.56', '内网IP', '{"boreholeId":"17ca00eb56d6410e819895816f30cf7a","count":1,"createTime":"2024-06-25 19:59:36","description":"rjbrvvduid","endDepth":"15","id":"fca408bfac9b46ad88fb21b344c7c129","images":"[\"/profile/upload/2024/06/25/17193167741831_20240625195934A016.jpg\"]","params":{},"sort":2,"startDepth":"10","updateTime":"2024-06-26 12:09:01"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 12:09:01.901969', 49);
INSERT INTO "public"."sys_oper_log" VALUES (114, '岩芯照片', '1', 'com.utum.borehole.controller.ZkCorePhotoController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole/core-photo/add', '192.168.1.56', '内网IP', '{"boreholeId":"17ca00eb56d6410e819895816f30cf7a","count":1,"createTime":"2024-06-26 12:09:26","description":"sadasd","endDepth":"20","id":"ee4a9aabf916408bb6a8d681d2110c30","images":"[\"/profile/upload/2024/06/26/17193749597201_20240626120921A001.jpg\"]","params":{},"sort":3,"startDepth":"15"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 12:09:26.620072', 56);
INSERT INTO "public"."sys_oper_log" VALUES (115, '项目', '5', 'com.utum.project.controller.UkLabelPrintController.export()', 'POST', '1', 'cq', '开发部', '/project/label/download', '192.168.0.253', '内网IP', '{"templateNum":"1","pageNum":"1","belongProjectId":"b24387b6c6ba420c9cb05783a130a1a4"}', NULL, '0', NULL, '2024-06-26 13:39:39.068529', 88);
INSERT INTO "public"."sys_oper_log" VALUES (116, '项目', '5', 'com.utum.project.controller.UkLabelPrintController.export()', 'POST', '1', 'cq', '开发部', '/project/label/download', '192.168.0.253', '内网IP', '{"templateNum":"1","pageNum":"1","belongProjectId":"b24387b6c6ba420c9cb05783a130a1a4"}', NULL, '0', NULL, '2024-06-26 13:39:47.62963', 20);
INSERT INTO "public"."sys_oper_log" VALUES (117, '项目', '5', 'com.utum.project.controller.UkLabelPrintController.export()', 'POST', '1', 'cq', '开发部', '/project/label/download', '192.168.0.253', '内网IP', '{"templateNum":"1","pageNum":"1","belongProjectId":"b24387b6c6ba420c9cb05783a130a1a4"}', NULL, '0', NULL, '2024-06-26 13:49:57.398499', 678);
INSERT INTO "public"."sys_oper_log" VALUES (118, '取样记录', '1', 'com.utum.borehole.controller.ZkSamplingController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole/sampling', '192.168.0.253', '内网IP', '{"boreholeId":"17ca00eb56d6410e819895816f30cf7a","bottomDepth":25.0,"createTime":"2024-06-26 13:56:18","id":"b20a63d8b5864e99894ea325c4050bc5","sampleRqCode":"ZO1W4X","samplingCode":"s10","samplingType":"土样","soilSampleType":"原状土样","stratumName":"填土","topDepth":24.0,"updateTime":"2024-06-26 13:56:18","waterSampleType":""}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 13:56:18.869466', 24);
INSERT INTO "public"."sys_oper_log" VALUES (119, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[{"data":"[true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"751b8131369144fcb0a9cb08c90ffb4e","params":{},"sampingCode":"s1","sampingDepth":"1.0-2.0","sampingId":"72907967c7a2bd5ce9f497f54fd45d42","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:04","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[null,null,null,\"true\",true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"0ea6686fe0594fa2a97eb9fbdeeaccb2","params":{},"sampingCode":"s3","sampingDepth":"3.0-4.0","sampingId":"4219973063aad895fb06f0eee0cebd15","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:19","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 14:01:37.312127', 14);
INSERT INTO "public"."sys_oper_log" VALUES (120, '批量插入', '1', 'com.utum.soiltest.controller.ZkEntrustSampingController.saveBatch()', 'POST', '1', 'cq', '开发部', '/soil-test/entrust-samping/save-batch', '192.168.0.253', '内网IP', '{"entrustId":"42e22a8b6851499aa85dc7ec9f00a109","zkEntrustSampings":[{"data":"[true,true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"e9c2abb87c7d4969bf7d19ca424936ef","params":{},"sampingCode":"s1","sampingDepth":"1.0-2.0","sampingId":"72907967c7a2bd5ce9f497f54fd45d42","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:04","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[null,null,null,\"true\",true,true]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"c1e700ae48994bd59aa6fa2ef96ff1a0","params":{},"sampingCode":"s3","sampingDepth":"3.0-4.0","sampingId":"4219973063aad895fb06f0eee0cebd15","sampingName":"黄土状粉质黏土","samplingTime":"2024-06-25 12:10:19","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"},{"data":"[]","entrustId":"42e22a8b6851499aa85dc7ec9f00a109","id":"90d60a7d59844b4da46de7ae46e98e73","params":{},"sampingCode":"s10","sampingDepth":"24.0-25.0","sampingId":"b20a63d8b5864e99894ea325c4050bc5","sampingName":"填土","samplingTime":"2024-06-26 13:56:18","smapingStatus":0,"smapingType":"土样","zkCode":"zk1"}]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 14:04:11.983926', 17);
INSERT INTO "public"."sys_oper_log" VALUES (121, '参数管理', '2', 'com.utum.web.controller.system.SysConfigController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/config', '192.168.0.253', '内网IP', '{"configId":15,"configKey":"system.app.android","configName":"安卓下载路径","configResource":"/profile/upload/2024/06/26/__UNI__ACAA7E5__20240626142535_20240626142802A001.apk","configResourceType":1,"configType":"Y","configValue":"/profile/android/app.apk","createBy":"admin","createTime":"2024-06-02 21:27:02","params":{},"updateBy":"admin","updateTime":"2024-06-24 20:38:20"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 14:28:11.649286', 31);
INSERT INTO "public"."sys_oper_log" VALUES (122, '参数管理', '2', 'com.utum.web.controller.system.SysConfigController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/config', '192.168.0.253', '内网IP', '{"configId":16,"configKey":"system.app.ios","configName":"苹果下载路径","configResourceType":1,"configType":"Y","configValue":"https://www.pgyer.com/Ymy5aDib","createBy":"admin","createTime":"2024-06-02 21:27:20","params":{},"updateBy":"admin","updateTime":"2024-06-02 22:11:10"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 14:32:53.312801', 18);
INSERT INTO "public"."sys_oper_log" VALUES (123, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2000,2001,3001,2008,2011,3037,3038,3039,3040,3041,3042,2002,2003,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2009,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2006,2007,2012,2013,2020,2025,2030,2037,2041,2042,2043,2044,2016,2017,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2021,2022,2023,2024,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2026,2027,2028,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,2040,3154,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 15:05:53.58466', 63);
INSERT INTO "public"."sys_oper_log" VALUES (124, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 15:06:10.526158', 40);
INSERT INTO "public"."sys_oper_log" VALUES (125, '用户管理', '2', 'com.utum.web.controller.system.SysUserController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/user', '192.168.0.253', '内网IP', '{"admin":false,"delFlag":"0","dept":{"ancestors":"0,-1","children":[],"deptId":1,"deptName":"内部架构","leader":"","orderNum":1,"params":{},"parentId":-1,"status":"0"},"deptId":1,"email":"gdt@gdadri.com","nickName":"郭典塔","params":{},"phonenumber":"13392631006","postIds":[],"roleIds":[2],"roles":[{"admin":false,"dataScope":"2","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"params":{},"roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0"}],"status":"0","updateBy":"admin","userId":186,"userName":"gdt"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 15:08:57.24132', 26);
INSERT INTO "public"."sys_oper_log" VALUES (126, '钻孔设计', '5', 'com.utum.borehole.controller.ZkDesignController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole-design/export', '192.168.0.253', '内网IP', '{"pageSize":"10000","pageNum":"1","belongProjectId":"148"}', NULL, '0', NULL, '2024-06-26 15:25:29.050806', 1171);
INSERT INTO "public"."sys_oper_log" VALUES (127, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"钻孔柱状图"}', NULL, '0', NULL, '2024-06-26 15:26:04.803002', 1178);
INSERT INTO "public"."sys_oper_log" VALUES (128, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"房建柱状图"}', NULL, '0', NULL, '2024-06-26 15:26:12.211759', 516);
INSERT INTO "public"."sys_oper_log" VALUES (131, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 15:45:18.296224', 41);
INSERT INTO "public"."sys_oper_log" VALUES (132, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 15:45:25.124108', 39);
INSERT INTO "public"."sys_oper_log" VALUES (133, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 15:45:37.356952', 25);
INSERT INTO "public"."sys_oper_log" VALUES (134, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 16:59:51.079021', 34);
INSERT INTO "public"."sys_oper_log" VALUES (135, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 17:01:32.356335', 49);
INSERT INTO "public"."sys_oper_log" VALUES (136, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 17:01:51.43381', 28);
INSERT INTO "public"."sys_oper_log" VALUES (166, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61729"],"isCoordinateReversed":false,"projectId":"144","type":"钻孔柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-07-01 11:50:10.800626', 35);
INSERT INTO "public"."sys_oper_log" VALUES (137, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 17:04:27.867701', 31);
INSERT INTO "public"."sys_oper_log" VALUES (138, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[3037,3038,3039,3040,3041,3042,2002,3031,3032,3034,3035,3036,2005,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2009,3043,3044,3045,3046,3047,2010,3016,3017,3018,3019,3020,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 17:05:06.425777', 29);
INSERT INTO "public"."sys_oper_log" VALUES (139, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2043,2044,2018,2019,3051,3054,3055,3056,3058,3059,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2022,3147,3148,3149,3150,3151,3152,3088,3089,3090,3091,3092,3093,3116,3115,3118,3117,3119,3120,3121,3122,2027,2029,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,3104,3105,3106,2031,2032,2033,2034,2035,2036,3153,2038,2039,3094,3095,3096,3097,3098,3099,3100,3101,3102,3103,3155,3156,3157,3158,3159,3160,3161],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 17:06:37.983407', 31);
INSERT INTO "public"."sys_oper_log" VALUES (140, '通知公告', '2', 'com.utum.web.controller.system.SysNoticeController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/notice', '192.168.0.253', '内网IP', '{"createBy":"admin","createTime":"2021-05-26 18:56:31","noticeContent":"<p>\\</p>","noticeId":2,"noticeTitle":"维护通知：2024-06-25 优勘系统凌晨维护","noticeType":"1","params":{},"remark":"管理员","status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 17:24:32.809064', 24);
INSERT INTO "public"."sys_oper_log" VALUES (141, '通知公告', '2', 'com.utum.web.controller.system.SysNoticeController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/notice', '59.173.70.119', 'XX XX', '{"createBy":"admin","createTime":"2021-05-26 18:56:31","noticeContent":"<p>\\</p>","noticeId":1,"noticeTitle":"温馨提醒：2024-06-26 优勘新版本发布啦","noticeType":"2","params":{},"remark":"管理员","status":"0","updateBy":"admin","updateTime":"2021-05-27 09:08:41"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 17:25:21.709712', 5);
INSERT INTO "public"."sys_oper_log" VALUES (142, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[2000,2001,3001,2008,2011,3037,3038,3039,3040,3041,3042,2002,2003,3031,3032,3034,3035,3036,3021,3022,3023,3024,3025,3026,3027,3028,3029,3030,2009,2010,3043,3044,3045,3046,3047,3016,3017,3018,3019,3020,2005,2006,2007,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 17:40:53.717595', 42);
INSERT INTO "public"."sys_oper_log" VALUES (143, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664"],"isCoordinateReversed":false,"projectId":"148","type":"钻孔柱状图"}', NULL, '0', NULL, '2024-06-26 18:20:22.47153', 232);
INSERT INTO "public"."sys_oper_log" VALUES (144, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61664","61612"],"isCoordinateReversed":false,"projectId":"148","type":"钻孔柱状图"}', NULL, '0', NULL, '2024-06-26 18:20:27.737036', 289);
INSERT INTO "public"."sys_oper_log" VALUES (145, '钻孔设计', '2', 'com.utum.borehole.controller.ZkDesignController.update()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole-design/update', '192.168.0.253', '内网IP', '{"belongProjectId":"148","boreCreator":"hcr","boreDepth":"25","boreRequireText":"要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m","boreStatus":0,"boreType":"取土标贯钻孔","boreholeCode":"ZK1","boreholeProperty":"一般孔","coordinateE":0.0,"coordinateN":0.0,"holeDiameter":null,"id":"61524","isFrozen":0,"offsetValue":null,"orificeElevation":null,"waterLevel":null,"wellDepth":null}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 18:20:43.458105', 42);
INSERT INTO "public"."sys_oper_log" VALUES (146, '钻孔设计', '2', 'com.utum.borehole.controller.ZkDesignController.update()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole-design/update', '192.168.0.253', '内网IP', '{"belongProjectId":"148","boreCreator":"hcr","boreDepth":"20","boreRequireText":"要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m","boreStatus":0,"boreType":"标准贯入孔","boreholeCode":"ZK10","boreholeProperty":"一般孔","coordinateE":0.0,"coordinateN":0.0,"holeDiameter":null,"id":"61590","isFrozen":0,"offsetValue":null,"orificeElevation":null,"waterLevel":null,"wellDepth":null}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-26 18:20:49.16251', 8);
INSERT INTO "public"."sys_oper_log" VALUES (147, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 13:50:05.513375', 101);
INSERT INTO "public"."sys_oper_log" VALUES (148, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 13:50:06.135199', 46);
INSERT INTO "public"."sys_oper_log" VALUES (149, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 13:50:22.886407', 48);
INSERT INTO "public"."sys_oper_log" VALUES (150, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 13:50:30.817262', 44);
INSERT INTO "public"."sys_oper_log" VALUES (151, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 13:50:44.966406', 39);
INSERT INTO "public"."sys_oper_log" VALUES (152, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 13:50:59.621608', 37);
INSERT INTO "public"."sys_oper_log" VALUES (153, '菜单管理', '2', 'com.utum.web.controller.system.SysMenuController.edit()', 'PUT', '1', 'admin', '研发部门', '/system/menu', '127.0.0.1', '内网IP', '{"children":[],"component":"project/geologyscene/index","createTime":"2024-05-06 11:06:04","icon":"geomap","isCache":"0","isFrame":"1","menuId":2044,"menuName":"三维地质","menuType":"C","orderNum":10,"params":{},"parentId":0,"path":"project/geologyscene","perms":"","status":"0","updateBy":"admin","useType":"P","visible":"0"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 16:38:44.204794', 40);
INSERT INTO "public"."sys_oper_log" VALUES (154, '参数管理', '9', 'com.utum.web.controller.system.SysConfigController.refreshCache()', 'DELETE', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/config/refreshCache', '192.168.0.253', '内网IP', '{}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 17:37:14.521236', 49);
INSERT INTO "public"."sys_oper_log" VALUES (155, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '127.0.0.1', '内网IP', '{"boreholeIds":["61737"],"isCoordinateReversed":false,"projectId":"150","type":"房建柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-06-28 17:42:14.558525', 224);
INSERT INTO "public"."sys_oper_log" VALUES (156, '参数管理', '2', 'com.utum.web.controller.system.SysConfigController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/config', '192.168.0.253', '内网IP', '{"configId":16,"configKey":"system.app.ios","configName":"苹果下载路径","configResourceType":1,"configType":"Y","configValue":"https://www.pgyer.com/O8wxQgzh","createBy":"admin","createTime":"2024-06-02 21:27:20","params":{},"updateBy":"admin","updateTime":"2024-06-26 14:32:53"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 18:09:52.127016', 48);
INSERT INTO "public"."sys_oper_log" VALUES (157, '【请填写功能名称】', '1', 'com.utum.geoscene.controller.ModEffFileController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/geoscene/eff/add', '192.168.0.253', '内网IP', '{"epsg":"4548","filePath":"/model/2024/06/28/中一路.eff","layerList":[{"id":0,"layerName":"杂填土"},{"id":1,"layerName":"素填土"},{"id":2,"layerName":"淤泥"},{"id":3,"layerName":"黏土"},{"id":4,"layerName":"淤泥质黏土"},{"id":5,"layerName":"粉质黏土、粉土、粉砂互层"},{"id":6,"layerName":"粉砂"},{"id":7,"layerName":"细砂"},{"id":8,"layerName":"中粗砂"},{"id":9,"layerName":"砾卵石"},{"id":10,"layerName":"强风化粉砂质泥岩"},{"id":11,"layerName":"中风化粉砂质泥岩"},{"id":12,"layerName":"中-弱胶结砂砾岩"}],"projectId":"150"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-06-28 18:31:58.612468', 5202);
INSERT INTO "public"."sys_oper_log" VALUES (158, '个人信息', '2', 'com.utum.web.controller.system.SysProfileController.updatePwd()', 'PUT', '1', 'gsw', '总师室', '/system/user/profile/updatePwd', '192.168.48.104', '内网IP', '{}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 10:16:41.559473', 405);
INSERT INTO "public"."sys_oper_log" VALUES (159, '钻孔设计', '2', 'com.utum.borehole.controller.ZkDesignController.update()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole-design/update', '192.168.0.253', '内网IP', '{"belongProjectId":"150","boreCreator":"表格录入","boreDepth":"50.00000","boreRequireText":"进入中风化灰岩不少于3m，进入中风化灰岩不少于5m","boreStatus":1,"boreType":"鉴别孔","boreholeCode":"BP-02","boreholeProperty":"一般孔","coordinateE":522679.329,"coordinateN":2562479.985,"epsg":4513,"holeDiameter":null,"id":"61736","isFrozen":0,"offsetValue":null,"orificeElevation":null,"waterLevel":null,"wellDepth":null}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:24:15.878259', 64);
INSERT INTO "public"."sys_oper_log" VALUES (160, '钻孔测量', '1', 'com.utum.borehole.controller.ZkMeasureController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/borehole/measure', '192.168.0.253', '内网IP', '{"altitude":45.0,"boreholeCode":"BP-03","boreholeId":"61737","coordinateE":567890.0,"coordinateN":2543456.0,"createTime":"2024-07-01 11:25:40","epsg":4546,"id":"2da20d1330de4c29a71dbbfaf4099a93","updateTime":"2024-07-01 11:25:40"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:25:40.240097', 63);
INSERT INTO "public"."sys_oper_log" VALUES (161, '参数管理', '2', 'com.utum.web.controller.system.SysConfigController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/config', '192.168.0.253', '内网IP', '{"configId":15,"configKey":"system.app.android","configName":"安卓下载路径","configResource":"/profile/upload/2024/07/01/__UNI__ACAA7E5_0701113551_20240701114448A001.apk","configResourceType":1,"configType":"Y","configValue":"/profile/android/app.apk","createBy":"admin","createTime":"2024-06-02 21:27:02","params":{},"updateBy":"admin","updateTime":"2024-06-26 14:28:11"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:45:06.810434', 20);
INSERT INTO "public"."sys_oper_log" VALUES (162, '参数管理', '2', 'com.utum.web.controller.system.SysConfigController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/config', '192.168.0.253', '内网IP', '{"configId":16,"configKey":"system.app.ios","configName":"苹果下载路径","configResourceType":1,"configType":"Y","configValue":"https://www.pgyer.com/O8wxQgzh","createBy":"admin","createTime":"2024-06-02 21:27:20","params":{},"updateBy":"admin","updateTime":"2024-06-28 18:09:52"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:47:41.69754', 16);
INSERT INTO "public"."sys_oper_log" VALUES (163, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61726"],"isCoordinateReversed":false,"projectId":"144","type":"钻孔柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-07-01 11:50:00.366805', 106);
INSERT INTO "public"."sys_oper_log" VALUES (164, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61727"],"isCoordinateReversed":false,"projectId":"144","type":"钻孔柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-07-01 11:50:04.953169', 36);
INSERT INTO "public"."sys_oper_log" VALUES (165, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61728"],"isCoordinateReversed":false,"projectId":"144","type":"钻孔柱状图"}', NULL, '1', '选择了地层描述为空的钻孔，导出失败', '2024-07-01 11:50:07.960234', 30);
INSERT INTO "public"."sys_oper_log" VALUES (167, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:50:20.846195', 63);
INSERT INTO "public"."sys_oper_log" VALUES (168, '数据导出', '5', 'com.utum.transfer.controller.DataExportController.export()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/transfer/export', '192.168.0.253', '内网IP', '{"boreholeIds":["61468"],"isCoordinateReversed":false,"projectId":"143","type":"钻孔柱状图"}', NULL, '0', NULL, '2024-07-01 11:51:38.259075', 1100);
INSERT INTO "public"."sys_oper_log" VALUES (169, '【请填写功能名称】', '1', 'com.utum.geoscene.controller.ModEffFileController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/geoscene/eff/add', '192.168.0.253', '内网IP', '{"epsg":"4526","filePath":"/model/2024/07/01/20240620-10矿-地层年代模型.eff","layerList":[{"id":0,"layerName":"第四系"},{"id":1,"layerName":"刘家沟组"},{"id":2,"layerName":"石千峰组"},{"id":3,"layerName":"上石盒子组"},{"id":4,"layerName":"下石盒子组"},{"id":5,"layerName":"山西组"},{"id":6,"layerName":"太原组"},{"id":7,"layerName":"本溪组"},{"id":8,"layerName":"寒武系"}],"projectId":"143"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:54:43.629621', 1583);
INSERT INTO "public"."sys_oper_log" VALUES (170, '【请填写功能名称】', '1', 'com.utum.geoscene.controller.ModEffFileController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/geoscene/eff/add', '192.168.0.253', '内网IP', '{"epsg":"4526","filePath":"/model/2024/07/01/20240620-10矿-地层年代模型.eff","layerList":[{"id":0,"layerName":"第四系"},{"id":1,"layerName":"刘家沟组"},{"id":2,"layerName":"石千峰组"},{"id":3,"layerName":"上石盒子组"},{"id":4,"layerName":"下石盒子组"},{"id":5,"layerName":"山西组"},{"id":6,"layerName":"太原组"},{"id":7,"layerName":"本溪组"},{"id":8,"layerName":"寒武系"}],"projectId":"143"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:54:45.180356', 1602);
INSERT INTO "public"."sys_oper_log" VALUES (171, '【请填写功能名称】', '1', 'com.utum.geoscene.controller.ModEffFileController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/geoscene/eff/add', '192.168.0.253', '内网IP', '{"epsg":"4526","filePath":"/model/2024/07/01/20240620-10矿-地层年代模型.eff","layerList":[{"id":0,"layerName":"第四系"},{"id":1,"layerName":"刘家沟组"},{"id":2,"layerName":"石千峰组"},{"id":3,"layerName":"上石盒子组"},{"id":4,"layerName":"下石盒子组"},{"id":5,"layerName":"山西组"},{"id":6,"layerName":"太原组"},{"id":7,"layerName":"本溪组"},{"id":8,"layerName":"寒武系"}],"projectId":"143"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:54:45.187981', 1833);
INSERT INTO "public"."sys_oper_log" VALUES (172, '【请填写功能名称】', '3', 'com.utum.geoscene.controller.ModEffFileController.remove()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/geoscene/eff/delete', '192.168.0.253', '内网IP', '{"ids":["bfa653d6246043e3a12221421dfe0060"]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:54:50.636206', 15);
INSERT INTO "public"."sys_oper_log" VALUES (173, '【请填写功能名称】', '3', 'com.utum.geoscene.controller.ModEffFileController.remove()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/geoscene/eff/delete', '192.168.0.253', '内网IP', '{"ids":["c380776f337649ce90fc66872973fda1"]}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:54:52.730447', 6);
INSERT INTO "public"."sys_oper_log" VALUES (174, '角色管理', '1', 'com.utum.web.controller.system.SysRoleController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createBy":"admin","deptCheckStrictly":true,"deptIds":[],"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"roleKey":"test","roleName":"测试角色","roleSort":3,"status":"0"}', NULL, '1', '
### Error updating database.  Cause: org.postgresql.util.PSQLException: ERROR: duplicate key value violates unique constraint "sys_role_pkey"
  Detail: Key (role_id)=(1) already exists.
### The error may exist in URL [jar:file:/app/utum-admin.jar!/BOOT-INF/lib/utum-system-3.8.7.jar!/mapper/system/SysRoleMapper.xml]
### The error may involve com.utum.system.mapper.SysRoleMapper.insertRole-Inline
### The error occurred while setting parameters
### SQL: insert into sys_role(            role_name,       role_key,       role_sort,             menu_check_strictly,       dept_check_strictly,       status,             create_by,      create_time    )values(            ?,       ?,       ?,             ?,       ?,       ?,             ?,      now()    )
### Cause: org.postgresql.util.PSQLException: ERROR: duplicate key value violates unique constraint "sys_role_pkey"
  Detail: Key (role_id)=(1) already exists.
; ERROR: duplicate key value violates unique constraint "sys_role_pkey"
  Detail: Key (role_id)=(1) already exists.; nested exception is org.postgresql.util.PSQLException: ERROR: duplicate key value violates unique constraint "sys_role_pkey"
  Detail: Key (role_id)=(1) already exists.', '2024-07-01 11:55:19.538982', 194);
INSERT INTO "public"."sys_oper_log" VALUES (176, '角色管理', '1', 'com.utum.web.controller.system.SysRoleController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createBy":"admin","deptCheckStrictly":true,"deptIds":[],"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"roleId":3,"roleKey":"test","roleName":"测试角色","roleSort":3,"status":"0"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:56:46.911823', 34);
INSERT INTO "public"."sys_oper_log" VALUES (177, '角色管理', '3', 'com.utum.web.controller.system.SysRoleController.remove()', 'DELETE', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role/3', '192.168.0.253', '内网IP', '{}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:57:32.895095', 21);
INSERT INTO "public"."sys_oper_log" VALUES (175, '角色管理', '1', 'com.utum.web.controller.system.SysRoleController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createBy":"admin","deptCheckStrictly":true,"deptIds":[],"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"roleKey":"test","roleName":"测试角色","roleSort":3,"status":"0"}', NULL, '1', '
### Error updating database.  Cause: org.postgresql.util.PSQLException: ERROR: duplicate key value violates unique constraint "sys_role_pkey"
  Detail: Key (role_id)=(2) already exists.
### The error may exist in URL [jar:file:/app/utum-admin.jar!/BOOT-INF/lib/utum-system-3.8.7.jar!/mapper/system/SysRoleMapper.xml]
### The error may involve com.utum.system.mapper.SysRoleMapper.insertRole-Inline
### The error occurred while setting parameters
### SQL: insert into sys_role(            role_name,       role_key,       role_sort,             menu_check_strictly,       dept_check_strictly,       status,             create_by,      create_time    )values(            ?,       ?,       ?,             ?,       ?,       ?,             ?,      now()    )
### Cause: org.postgresql.util.PSQLException: ERROR: duplicate key value violates unique constraint "sys_role_pkey"
  Detail: Key (role_id)=(2) already exists.
; ERROR: duplicate key value violates unique constraint "sys_role_pkey"
  Detail: Key (role_id)=(2) already exists.; nested exception is org.postgresql.util.PSQLException: ERROR: duplicate key value violates unique constraint "sys_role_pkey"
  Detail: Key (role_id)=(2) already exists.', '2024-07-01 11:55:32.918865', 13);
INSERT INTO "public"."sys_oper_log" VALUES (178, '角色管理', '1', 'com.utum.web.controller.system.SysRoleController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createBy":"admin","deptCheckStrictly":true,"deptIds":[],"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"roleId":4,"roleKey":"test","roleName":"test","roleSort":0,"status":"0"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:57:42.578322', 29);
INSERT INTO "public"."sys_oper_log" VALUES (179, '角色管理', '3', 'com.utum.web.controller.system.SysRoleController.remove()', 'DELETE', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role/4', '192.168.0.253', '内网IP', '{}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 11:57:55.068667', 16);
INSERT INTO "public"."sys_oper_log" VALUES (180, '角色管理', '1', 'com.utum.web.controller.system.SysRoleController.add()', 'POST', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createBy":"admin","deptCheckStrictly":true,"deptIds":[],"flag":false,"menuCheckStrictly":true,"menuIds":[],"params":{},"roleId":5,"roleKey":"test","roleName":"test","roleSort":0,"status":"0"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 12:00:13.625922', 13);
INSERT INTO "public"."sys_oper_log" VALUES (181, '角色管理', '3', 'com.utum.web.controller.system.SysRoleController.remove()', 'DELETE', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role/5', '192.168.0.253', '内网IP', '{}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-01 12:00:23.755909', 14);
INSERT INTO "public"."sys_oper_log" VALUES (182, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[1,500,501,102,3002,105,106,1039,1042,1012,3005,3009,3011,1025,1030,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:09:43.166062', 40);
INSERT INTO "public"."sys_oper_log" VALUES (183, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:10:14.039045', 33);
INSERT INTO "public"."sys_oper_log" VALUES (184, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[1039,1042,1012,3005,3009,3011,1025,1030,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:11:18.205105', 36);
INSERT INTO "public"."sys_oper_log" VALUES (185, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[1039,1042,1012,3005,3009,3011,1025,1030,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:13:41.75479', 31);
INSERT INTO "public"."sys_oper_log" VALUES (186, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[1,500,1039,1040,1041,501,1042,1043,1044,1045,102,1012,1013,1014,1015,3002,3003,3005,3006,3007,3008,3009,3010,3011,3012,3013,3014,105,1025,1026,1027,1028,1029,106,1030,1031,1032,1033,1034,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:14:05.040699', 34);
INSERT INTO "public"."sys_oper_log" VALUES (188, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:14:26.298958', 31);
INSERT INTO "public"."sys_oper_log" VALUES (192, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[1,500,1039,1040,1041,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:16:55.886418', 29);
INSERT INTO "public"."sys_oper_log" VALUES (196, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[1,500,1039,501,1042,102,1012,3002,3003,3005,3006,3007,3008,3009,3010,3011,3012,3013,3014,105,1025,106,1030,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:18:37.703527', 27);
INSERT INTO "public"."sys_oper_log" VALUES (187, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[500,1039,1040,1041,501,1042,1043,1044,1045,102,1012,1013,1014,1015,3002,3003,3005,3006,3007,3008,3009,3010,3011,3012,3013,3014,105,1025,1026,1027,1028,1029,106,1030,1031,1032,1033,1034,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:14:14.692318', 28);
INSERT INTO "public"."sys_oper_log" VALUES (189, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[1040,1041,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:16:09.553954', 31);
INSERT INTO "public"."sys_oper_log" VALUES (190, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:16:22.415221', 30);
INSERT INTO "public"."sys_oper_log" VALUES (191, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[1,500,1039,1040,1041,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:16:45.732828', 36);
INSERT INTO "public"."sys_oper_log" VALUES (193, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:17:25.327886', 27);
INSERT INTO "public"."sys_oper_log" VALUES (194, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":true,"menuIds":[1,500,1041,2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:17:43.258777', 26);
INSERT INTO "public"."sys_oper_log" VALUES (195, '角色管理', '2', 'com.utum.web.controller.system.SysRoleController.edit()', 'PUT', '1', 'admin', '广东省建筑设计研究院有限公司', '/system/role', '192.168.0.253', '内网IP', '{"admin":false,"createTime":"2021-05-26 18:56:28","dataScope":"2","delFlag":"0","deptCheckStrictly":false,"flag":false,"menuCheckStrictly":false,"menuIds":[2000,3037,3038,3039,3040,3041,3042,2001,2002,2003,3031,3032,3034,3035,3036,3001,2005,2006,3021,3022,3023,3024,3025,2007,3026,3027,3028,3029,3030,2008,2009,3043,3044,3045,3046,3047,2010,2011,3016,3017,3018,3019,3020,2012,2013,2016,3051,3054,3055,3056,3058,3059,2017,3060,3061,3062,3063,3064,3065,3066,3068,3069,3071,3072,3073,3074,2018,2019,2020,2021,3147,3148,3149,3150,3151,3152,2022,2023,3088,3089,3090,3091,3092,3093,3116,3115,2024,3118,3117,3119,3120,3121,3122,2025,2026,3107,3108,3109,3110,3111,3112,3113,3114,3123,3124,3125,3126,3127,3128,3129,3130,3131,3132,3133,3134,3135,3136,3137,3138,3139,3140,3141,3142,3143,3144,3145,3146,4,5,6,7,8,9,2027,2028,3104,3105,3106,2029,2030,2031,2032,2033,2034,2035,2036,2037,3153,2038,2039,2040,3094,3154,3155,3156,3157,3158,3159,3160,3161,2041,3095,2042,3096,3097,3098,3099,3100,3101,3102,3103,2043,2044],"params":{},"remark":"普通角色","roleId":2,"roleKey":"common","roleName":"普通角色","roleSort":2,"status":"0","updateBy":"admin"}', '{"msg":"操作成功","code":200}', '0', NULL, '2024-07-02 15:17:56.123082', 27);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_post";
CREATE TABLE "public"."sys_post" (
  "post_id" int8 NOT NULL DEFAULT nextval('sys_post_post_id_seq'::regclass),
  "post_code" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "post_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "post_sort" int4 NOT NULL,
  "status" char(1) COLLATE "pg_catalog"."default" NOT NULL,
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(500) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_post"."post_id" IS '岗位ID';
COMMENT ON COLUMN "public"."sys_post"."post_code" IS '岗位编码';
COMMENT ON COLUMN "public"."sys_post"."post_name" IS '岗位名称';
COMMENT ON COLUMN "public"."sys_post"."post_sort" IS '显示顺序';
COMMENT ON COLUMN "public"."sys_post"."status" IS '状态（0正常 1停用）';
COMMENT ON COLUMN "public"."sys_post"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_post"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_post"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_post"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_post"."remark" IS '备注';
COMMENT ON TABLE "public"."sys_post" IS '岗位信息表';

-- ----------------------------
-- Records of sys_post
-- ----------------------------
INSERT INTO "public"."sys_post" VALUES (2, 'se', '项目经理', 2, '0', 'admin', '2021-05-26 18:56:28', '', NULL, '');
INSERT INTO "public"."sys_post" VALUES (3, 'hr', '人力资源', 3, '0', 'admin', '2021-05-26 18:56:28', '', NULL, '');
INSERT INTO "public"."sys_post" VALUES (4, 'user', '普通员工', 4, '0', 'admin', '2021-05-26 18:56:28', '', NULL, '');
INSERT INTO "public"."sys_post" VALUES (1, 'ceo', '董事长', 1, '0', 'admin', '2021-05-26 18:56:28', 'admin', '2021-05-27 09:07:17.160973', '');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_role";
CREATE TABLE "public"."sys_role" (
  "role_id" int8 NOT NULL DEFAULT nextval('sys_role_role_id_seq'::regclass),
  "role_name" varchar(30) COLLATE "pg_catalog"."default" NOT NULL,
  "role_key" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "role_sort" int4 NOT NULL,
  "data_scope" char(1) COLLATE "pg_catalog"."default",
  "menu_check_strictly" bool,
  "dept_check_strictly" bool,
  "status" char(1) COLLATE "pg_catalog"."default" NOT NULL,
  "del_flag" char(1) COLLATE "pg_catalog"."default" DEFAULT 0,
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(500) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_role"."role_id" IS '角色ID';
COMMENT ON COLUMN "public"."sys_role"."role_name" IS '角色名称';
COMMENT ON COLUMN "public"."sys_role"."role_key" IS '角色权限字符串';
COMMENT ON COLUMN "public"."sys_role"."role_sort" IS '显示顺序';
COMMENT ON COLUMN "public"."sys_role"."data_scope" IS '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）';
COMMENT ON COLUMN "public"."sys_role"."menu_check_strictly" IS '菜单树选择项是否关联显示';
COMMENT ON COLUMN "public"."sys_role"."dept_check_strictly" IS '部门树选择项是否关联显示';
COMMENT ON COLUMN "public"."sys_role"."status" IS '角色状态（0正常 1停用）';
COMMENT ON COLUMN "public"."sys_role"."del_flag" IS '删除标志（0代表存在 2代表删除）';
COMMENT ON COLUMN "public"."sys_role"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_role"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_role"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_role"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_role"."remark" IS '备注';
COMMENT ON TABLE "public"."sys_role" IS '角色信息表';

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO "public"."sys_role" VALUES (1, '超级管理员', 'admin', 1, '1', 't', 't', '0', '0', 'admin', '2021-05-26 18:56:28', '', NULL, '超级管理员');
INSERT INTO "public"."sys_role" VALUES (3, '测试角色', 'test', 3, NULL, 't', 't', '0', '2', 'admin', '2024-07-01 11:56:46.873332', NULL, NULL, NULL);
INSERT INTO "public"."sys_role" VALUES (4, 'test', 'test', 0, NULL, 't', 't', '0', '2', 'admin', '2024-07-01 11:57:42.545752', NULL, NULL, NULL);
INSERT INTO "public"."sys_role" VALUES (5, 'test', 'test', 0, NULL, 't', 't', '0', '2', 'admin', '2024-07-01 12:00:13.609747', NULL, NULL, NULL);
INSERT INTO "public"."sys_role" VALUES (2, '普通角色', 'common', 2, '2', 'f', 'f', '0', '0', 'admin', '2021-05-26 18:56:28', 'admin', '2024-07-02 15:18:37.670422', '普通角色');

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_role_dept";
CREATE TABLE "public"."sys_role_dept" (
  "role_id" int8 NOT NULL,
  "dept_id" int8 NOT NULL
)
;
COMMENT ON COLUMN "public"."sys_role_dept"."role_id" IS '角色ID';
COMMENT ON COLUMN "public"."sys_role_dept"."dept_id" IS '部门ID';
COMMENT ON TABLE "public"."sys_role_dept" IS '角色和部门关联表';

-- ----------------------------
-- Records of sys_role_dept
-- ----------------------------
INSERT INTO "public"."sys_role_dept" VALUES (2, 100);
INSERT INTO "public"."sys_role_dept" VALUES (2, 101);
INSERT INTO "public"."sys_role_dept" VALUES (2, 105);

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_role_menu";
CREATE TABLE "public"."sys_role_menu" (
  "role_id" int8 NOT NULL,
  "menu_id" int8 NOT NULL
)
;
COMMENT ON COLUMN "public"."sys_role_menu"."role_id" IS '角色ID';
COMMENT ON COLUMN "public"."sys_role_menu"."menu_id" IS '菜单ID';
COMMENT ON TABLE "public"."sys_role_menu" IS '角色和菜单关联表';

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO "public"."sys_role_menu" VALUES (2, 1);
INSERT INTO "public"."sys_role_menu" VALUES (2, 500);
INSERT INTO "public"."sys_role_menu" VALUES (2, 1039);
INSERT INTO "public"."sys_role_menu" VALUES (2, 501);
INSERT INTO "public"."sys_role_menu" VALUES (2, 1042);
INSERT INTO "public"."sys_role_menu" VALUES (2, 102);
INSERT INTO "public"."sys_role_menu" VALUES (2, 1012);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3002);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3003);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3005);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3006);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3007);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3008);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3009);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3010);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3011);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3012);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3013);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3014);
INSERT INTO "public"."sys_role_menu" VALUES (2, 105);
INSERT INTO "public"."sys_role_menu" VALUES (2, 1025);
INSERT INTO "public"."sys_role_menu" VALUES (2, 106);
INSERT INTO "public"."sys_role_menu" VALUES (2, 1030);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2000);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3037);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3038);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3039);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3040);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3041);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3042);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2001);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2002);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2003);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3031);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3032);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3034);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3035);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3036);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3001);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2005);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2006);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3021);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3022);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3023);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3024);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3025);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2007);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3026);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3027);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3028);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3029);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3030);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2008);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2009);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3043);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3044);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3045);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3046);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3047);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2010);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2011);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3016);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3017);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3018);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3019);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3020);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2012);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2013);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2016);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3051);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3054);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3055);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3056);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3058);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3059);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2017);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3060);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3061);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3062);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3063);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3064);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3065);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3066);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3068);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3069);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3071);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3072);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3073);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3074);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2018);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2019);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2020);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2021);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3147);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3148);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3149);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3150);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3151);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3152);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2022);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2023);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3088);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3089);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3090);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3091);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3092);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3093);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3116);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3115);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2024);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3118);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3117);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3119);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3120);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3121);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3122);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2025);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2026);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3107);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3108);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3109);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3110);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3111);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3112);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3113);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3114);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3123);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3124);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3125);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3126);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3127);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3128);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3129);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3130);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3131);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3132);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3133);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3134);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3135);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3136);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3137);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3138);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3139);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3140);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3141);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3142);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3143);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3144);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3145);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3146);
INSERT INTO "public"."sys_role_menu" VALUES (2, 4);
INSERT INTO "public"."sys_role_menu" VALUES (2, 5);
INSERT INTO "public"."sys_role_menu" VALUES (2, 6);
INSERT INTO "public"."sys_role_menu" VALUES (2, 7);
INSERT INTO "public"."sys_role_menu" VALUES (2, 8);
INSERT INTO "public"."sys_role_menu" VALUES (2, 9);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2027);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2028);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3104);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3105);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3106);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2029);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2030);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2031);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2032);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2033);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2034);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2035);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2036);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2037);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3153);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2038);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2039);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2040);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3094);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3154);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3155);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3156);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3157);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3158);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3159);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3160);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3161);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2041);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3095);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2042);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3096);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3097);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3098);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3099);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3100);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3101);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3102);
INSERT INTO "public"."sys_role_menu" VALUES (2, 3103);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2043);
INSERT INTO "public"."sys_role_menu" VALUES (2, 2044);

-- ----------------------------
-- Table structure for sys_table_extra
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_table_extra";
CREATE TABLE "public"."sys_table_extra" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_table_extra"."id" IS 'id';
COMMENT ON COLUMN "public"."sys_table_extra"."name" IS '表名';
COMMENT ON COLUMN "public"."sys_table_extra"."description" IS '表描述';
COMMENT ON TABLE "public"."sys_table_extra" IS '项目扩展表管理';

-- ----------------------------
-- Records of sys_table_extra
-- ----------------------------
INSERT INTO "public"."sys_table_extra" VALUES ('2ec4a827b8cf46fe9a1e6f88e159c160', 'sys_user_extra_attribute', '用户扩展属性');
INSERT INTO "public"."sys_table_extra" VALUES ('f0bf1dbd50cf4d129d190106a9883a00', 'uk_project_extra_attribute', '项目扩展属性');
INSERT INTO "public"."sys_table_extra" VALUES ('2af334ebee9a43e28d54b4cf4293d6d6', 'uk_standard_stratum_extra_attribute', '标准地层扩展属性');
INSERT INTO "public"."sys_table_extra" VALUES ('f443b74eef4d4256bcc50b14de326f46', 'zk_open_hole_extra_attribute', '钻孔开孔扩展属性');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_user";
CREATE TABLE "public"."sys_user" (
  "user_id" int8 NOT NULL DEFAULT nextval('sys_user_user_id_seq'::regclass),
  "dept_id" int8,
  "user_name" varchar(30) COLLATE "pg_catalog"."default" NOT NULL,
  "nick_name" varchar(30) COLLATE "pg_catalog"."default" NOT NULL,
  "user_type" varchar(2) COLLATE "pg_catalog"."default",
  "email" varchar(50) COLLATE "pg_catalog"."default",
  "phonenumber" varchar(11) COLLATE "pg_catalog"."default",
  "sex" char(1) COLLATE "pg_catalog"."default",
  "avatar" varchar(100) COLLATE "pg_catalog"."default",
  "password" varchar(100) COLLATE "pg_catalog"."default",
  "status" char(1) COLLATE "pg_catalog"."default",
  "del_flag" char(1) COLLATE "pg_catalog"."default" DEFAULT '0'::bpchar,
  "login_ip" varchar(128) COLLATE "pg_catalog"."default",
  "login_date" timestamp(6),
  "create_by" varchar(64) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_by" varchar(64) COLLATE "pg_catalog"."default",
  "update_time" timestamp(6),
  "remark" varchar(500) COLLATE "pg_catalog"."default",
  "user_sign" varchar(500) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_user"."user_id" IS '用户ID';
COMMENT ON COLUMN "public"."sys_user"."dept_id" IS '部门ID';
COMMENT ON COLUMN "public"."sys_user"."user_name" IS '用户账号';
COMMENT ON COLUMN "public"."sys_user"."nick_name" IS '用户昵称';
COMMENT ON COLUMN "public"."sys_user"."user_type" IS '用户类型（00系统用户）';
COMMENT ON COLUMN "public"."sys_user"."email" IS '用户邮箱';
COMMENT ON COLUMN "public"."sys_user"."phonenumber" IS '手机号码';
COMMENT ON COLUMN "public"."sys_user"."sex" IS '用户性别（0男 1女 2未知）';
COMMENT ON COLUMN "public"."sys_user"."avatar" IS '头像地址';
COMMENT ON COLUMN "public"."sys_user"."password" IS '密码';
COMMENT ON COLUMN "public"."sys_user"."status" IS '帐号状态（0正常 1停用）';
COMMENT ON COLUMN "public"."sys_user"."del_flag" IS '删除标志（0代表存在 2代表删除）';
COMMENT ON COLUMN "public"."sys_user"."login_ip" IS '最后登录IP';
COMMENT ON COLUMN "public"."sys_user"."login_date" IS '最后登录时间';
COMMENT ON COLUMN "public"."sys_user"."create_by" IS '创建者';
COMMENT ON COLUMN "public"."sys_user"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_user"."update_by" IS '更新者';
COMMENT ON COLUMN "public"."sys_user"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."sys_user"."remark" IS '备注';
COMMENT ON COLUMN "public"."sys_user"."user_sign" IS '用户签名';
COMMENT ON TABLE "public"."sys_user" IS '用户信息表';

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO "public"."sys_user" VALUES (162, 19, 'xfl', '谢福林', '00', 'xfl@gdadri.com', '13822216580', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:13:43.528621', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (161, 18, 'zcz', '张传智', '00', 'zcz@gdadri.com', '19902277331', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:13:59.633866', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (173, 19, 'zbz', '周波照', '00', 'zhbzh@gdadri.com', '13380079599', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:26.375787', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (174, 19, 'wyf', '王衍飞', '00', '756519162@qq.com', '19902277195', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:31.075855', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (169, 19, 'glg', '郭利国', '00', 'glg@gdadri.com', '19902217525', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:14:26.731509', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (172, 18, 'whx', '吴海祥', '00', '19928319768@gdadri.com', '19928319768', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:14:33.617503', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (163, 18, 'yj', '余健', '00', 'yj@gdadri.com', '19902277102', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:14:03.700341', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (176, 19, 'syh', '宋雨浩', '00', '19902277153@gdadri.com', '19902277153', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:34.887583', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (191, 30, 'xl', '谢琳', '00', 'xln@gdadri.com', '18002239509', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:19:03.23868', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (170, 18, 'xzx', '邢振新', '00', '17729992129@gdadri.com', '17729992129', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:20.582312', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (177, 27, 'cm', '蔡梅', '00', 'cm@gdadri.com', '18928875772', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:38.703434', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (179, 29, 'lgy', '李关勇', '00', 'ligy@gdadri.com', '18002239878', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:42.332442', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (180, 29, 'zll', '张亮亮', '00', '18922100872@gdadri.com', '18922100872', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:45.9837', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (181, 29, 'zky', '赵凯阳', '00', 'zky@gdadri.com', '18002239880', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:49.396152', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (193, 30, 'zzd', '周志东', '00', 'zhzhd@gdadri.com', '18928875840', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:19:08.460755', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (184, 26, 'zhb', '周洪波', '00', 'zhb@gdadri.com', '13380061177', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:15:57.369089', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (185, 1, 'ljun', '吕军', '00', 'ljun@gdadri.com', '13380079866', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:16:02.896903', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (175, 19, 'hlh', '黄林海', '00', 'hlh@gdadri.com', '13380079606', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:18:11.873875', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (192, 30, 'zmn', '周明南', '00', '18922100398@gdadri.com', '18922100398', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:17:06.0538', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (190, 30, 'qps', '齐培杉', '00', '18819431480@gdadri.com', '18819431480', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:17:11.418471', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (183, 26, 'shs', '石汉生', '00', 'shs@gdadri.com', '13380079228', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:17:18.73878', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (178, 27, 'lml', '李美玲', '00', '19925818721@gdadri.com', '19925818721', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:19:16.828039', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (187, 30, 'llm', '刘丽媚', '00', '13539991624@gdadri.com', '13539991624', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:19:21.79113', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (188, 30, 'lilm', '李丽敏', '00', 'llm@gdadri.com', '18002239508', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:19:25.597592', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (189, 30, 'cxh', '陈小花', '00', '66190151@qq.com', '13560140037', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:14:08.180208', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (160, 19, 'gsb', '郭盛宾', '00', 'gsb@gdadri.com', '19925817949', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:19:37.378997', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (171, 18, 'wf', '王芳', '00', 'wf@gdadri.com', '13380079605', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-24 11:12:35.361224', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (166, 26, 'gsw', '龚仕伟', '00', 'gsw@gdadri.com', '13380079819', NULL, NULL, '$2a$10$tHM1XW1pXIGDLLwcUKFsnu/ScNl5vyvaKwhxBAjVwRbjF3CLHxZwq', '0', '0', '192.168.48.104', '2024-07-01 14:36:00.252', NULL, NULL, 'admin', '2024-07-01 14:36:00.255088', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (165, 25, 'pengxiaopu', '彭孝谱', '00', '1009608874@qq.com', '15377186128', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.0.253', '2024-06-26 15:48:35.084', NULL, NULL, 'admin', '2024-06-26 15:48:35.08601', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (1, -1, 'admin', '管理员', '00', 'utum@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.1.56', '2024-07-02 15:22:54.157', 'admin', '2021-05-26 18:56:28', '', '2024-07-02 15:22:54.679173', '管理员', '');
INSERT INTO "public"."sys_user" VALUES (186, 1, 'gdt', '郭典塔', '00', 'gdt@gdadri.com', '13392631006', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NULL, NULL, NULL, NULL, 'admin', '2024-06-26 15:08:57.215012', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (182, 29, 'cym', '陈一旼', '00', 'nightbarboss@qq.com', '19925818426', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.1.56', '2024-07-02 15:03:53.718', NULL, NULL, 'admin', '2024-07-02 15:03:54.183054', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (2, -1, 'utum', '优土优木', '00', 'utum@qq.com', '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', '2024-06-26 16:52:55.76', 'admin', '2021-05-26 18:56:28', 'admin', '2024-06-26 16:52:56.99616', '测试员', '');
INSERT INTO "public"."sys_user" VALUES (167, 19, 'hcr', '黄创荣', '00', '402244410@qq.com', '19925818720', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.1.56', '2024-07-02 15:42:30.62', NULL, NULL, 'admin', '2024-07-02 15:42:31.195345', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (200, 1, '13380079610', '13380079610', NULL, NULL, '13380079610', NULL, NULL, '$2a$10$6hCkuMCInDT/62Yzrk6j3e5AswLNyeuYQb5.Hj70QPQmDfA2EtLMm', '0', '0', '192.168.48.125', '2024-07-01 17:17:42.867', '主动注册', '2024-07-01 17:17:29.827487', NULL, '2024-07-01 17:17:42.870459', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (158, 19, 'lds', '罗东生', '00', 'lds@gdadri.com', '18002239506', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.1.56', '2024-07-02 16:02:59.327', NULL, NULL, 'admin', '2024-07-02 16:02:59.960903', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (194, 18, 'zs', '赵骕', '00', 'zhs@gdadri.com', '13380079607', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.1.56', '2024-07-02 15:04:44.021', NULL, NULL, 'admin', '2024-07-02 15:04:44.490157', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (168, 19, 'wwy', '吴文远', '00', 'wwy@gdadri.com', '19925818863', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.1.56', '2024-07-02 15:05:02.673', NULL, NULL, 'admin', '2024-07-02 15:05:03.14137', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (159, 18, 'zhayi', '张毅', '00', 'zhayi@gdadri.com', '18928875702', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.1.56', '2024-07-02 16:01:59.258', NULL, NULL, 'admin', '2024-07-02 16:01:59.887467', NULL, NULL);
INSERT INTO "public"."sys_user" VALUES (195, 25, 'cq', 'cq', '00', '', '', NULL, NULL, '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.1.56', '2024-07-02 16:02:14.728', NULL, NULL, 'admin', '2024-07-02 16:02:15.359658', NULL, NULL);

-- ----------------------------
-- Table structure for sys_user_extra_attribute
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_user_extra_attribute";
CREATE TABLE "public"."sys_user_extra_attribute" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "type" int2 NOT NULL,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "public"."sys_user_extra_attribute"."id" IS '属性id';
COMMENT ON COLUMN "public"."sys_user_extra_attribute"."type" IS '属性类型 1 String 2 Number';
COMMENT ON COLUMN "public"."sys_user_extra_attribute"."name" IS '属性名';
COMMENT ON COLUMN "public"."sys_user_extra_attribute"."description" IS '属性描述';
COMMENT ON TABLE "public"."sys_user_extra_attribute" IS '用户扩展属性';

-- ----------------------------
-- Records of sys_user_extra_attribute
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_extra_value
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_user_extra_value";
CREATE TABLE "public"."sys_user_extra_value" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "attribute_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_value" varchar(255) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "public"."sys_user_extra_value"."id" IS '值id';
COMMENT ON COLUMN "public"."sys_user_extra_value"."data_id" IS '数据id';
COMMENT ON COLUMN "public"."sys_user_extra_value"."attribute_id" IS '属性id';
COMMENT ON COLUMN "public"."sys_user_extra_value"."data_value" IS '值';
COMMENT ON TABLE "public"."sys_user_extra_value" IS '用户扩展属性值';

-- ----------------------------
-- Records of sys_user_extra_value
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_user_post";
CREATE TABLE "public"."sys_user_post" (
  "user_id" int8 NOT NULL,
  "post_id" int8 NOT NULL
)
;
COMMENT ON COLUMN "public"."sys_user_post"."user_id" IS '用户ID';
COMMENT ON COLUMN "public"."sys_user_post"."post_id" IS '岗位ID';
COMMENT ON TABLE "public"."sys_user_post" IS '用户与岗位关联表';

-- ----------------------------
-- Records of sys_user_post
-- ----------------------------
INSERT INTO "public"."sys_user_post" VALUES (1, 1);
INSERT INTO "public"."sys_user_post" VALUES (2, 2);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_user_role";
CREATE TABLE "public"."sys_user_role" (
  "user_id" int8 NOT NULL,
  "role_id" int8 NOT NULL
)
;
COMMENT ON COLUMN "public"."sys_user_role"."user_id" IS '用户ID';
COMMENT ON COLUMN "public"."sys_user_role"."role_id" IS '角色ID';
COMMENT ON TABLE "public"."sys_user_role" IS '用户和角色关联表';

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO "public"."sys_user_role" VALUES (1, 1);
INSERT INTO "public"."sys_user_role" VALUES (2, 2);
INSERT INTO "public"."sys_user_role" VALUES (171, 2);
INSERT INTO "public"."sys_user_role" VALUES (162, 2);
INSERT INTO "public"."sys_user_role" VALUES (161, 2);
INSERT INTO "public"."sys_user_role" VALUES (163, 2);
INSERT INTO "public"."sys_user_role" VALUES (189, 2);
INSERT INTO "public"."sys_user_role" VALUES (166, 2);
INSERT INTO "public"."sys_user_role" VALUES (165, 2);
INSERT INTO "public"."sys_user_role" VALUES (169, 2);
INSERT INTO "public"."sys_user_role" VALUES (167, 2);
INSERT INTO "public"."sys_user_role" VALUES (172, 2);
INSERT INTO "public"."sys_user_role" VALUES (170, 2);
INSERT INTO "public"."sys_user_role" VALUES (173, 2);
INSERT INTO "public"."sys_user_role" VALUES (174, 2);
INSERT INTO "public"."sys_user_role" VALUES (176, 2);
INSERT INTO "public"."sys_user_role" VALUES (177, 2);
INSERT INTO "public"."sys_user_role" VALUES (179, 2);
INSERT INTO "public"."sys_user_role" VALUES (180, 2);
INSERT INTO "public"."sys_user_role" VALUES (181, 2);
INSERT INTO "public"."sys_user_role" VALUES (182, 2);
INSERT INTO "public"."sys_user_role" VALUES (184, 2);
INSERT INTO "public"."sys_user_role" VALUES (185, 2);
INSERT INTO "public"."sys_user_role" VALUES (159, 2);
INSERT INTO "public"."sys_user_role" VALUES (194, 2);
INSERT INTO "public"."sys_user_role" VALUES (192, 2);
INSERT INTO "public"."sys_user_role" VALUES (190, 2);
INSERT INTO "public"."sys_user_role" VALUES (183, 2);
INSERT INTO "public"."sys_user_role" VALUES (175, 2);
INSERT INTO "public"."sys_user_role" VALUES (168, 2);
INSERT INTO "public"."sys_user_role" VALUES (191, 2);
INSERT INTO "public"."sys_user_role" VALUES (193, 2);
INSERT INTO "public"."sys_user_role" VALUES (178, 2);
INSERT INTO "public"."sys_user_role" VALUES (187, 2);
INSERT INTO "public"."sys_user_role" VALUES (188, 2);
INSERT INTO "public"."sys_user_role" VALUES (158, 2);
INSERT INTO "public"."sys_user_role" VALUES (160, 2);
INSERT INTO "public"."sys_user_role" VALUES (195, 2);
INSERT INTO "public"."sys_user_role" VALUES (186, 2);
INSERT INTO "public"."sys_user_role" VALUES (200, 2);

-- ----------------------------
-- Table structure for uk_authority_file
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_authority_file";
CREATE TABLE "public"."uk_authority_file" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "file_name" varchar(255) COLLATE "pg_catalog"."default",
  "file_time" varchar(255) COLLATE "pg_catalog"."default",
  "upload_user" varchar(255) COLLATE "pg_catalog"."default",
  "file_type" varchar(255) COLLATE "pg_catalog"."default",
  "file_path" varchar(255) COLLATE "pg_catalog"."default",
  "file_code" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_authority_file"."id" IS '规范文件id';
COMMENT ON COLUMN "public"."uk_authority_file"."file_name" IS '规范名称';
COMMENT ON COLUMN "public"."uk_authority_file"."file_time" IS '规范时间';
COMMENT ON COLUMN "public"."uk_authority_file"."upload_user" IS '上传人';
COMMENT ON COLUMN "public"."uk_authority_file"."file_type" IS '规范类别';
COMMENT ON COLUMN "public"."uk_authority_file"."file_path" IS '文件路径';
COMMENT ON COLUMN "public"."uk_authority_file"."file_code" IS '规范编号';
COMMENT ON COLUMN "public"."uk_authority_file"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_authority_file"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."uk_authority_file" IS '规范文件';

-- ----------------------------
-- Records of uk_authority_file
-- ----------------------------

-- ----------------------------
-- Table structure for uk_camera
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_camera";
CREATE TABLE "public"."uk_camera" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "belong_project_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "camera_name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "manufacturer" varchar(255) COLLATE "pg_catalog"."default",
  "camera_type" varchar(255) COLLATE "pg_catalog"."default",
  "rtsp_addr" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_camera"."belong_project_id" IS '所属项目';
COMMENT ON COLUMN "public"."uk_camera"."camera_name" IS '摄像机名称';
COMMENT ON COLUMN "public"."uk_camera"."manufacturer" IS '厂商名称';
COMMENT ON COLUMN "public"."uk_camera"."camera_type" IS '摄像机型号';
COMMENT ON COLUMN "public"."uk_camera"."rtsp_addr" IS 'RTSP流地址';
COMMENT ON COLUMN "public"."uk_camera"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_camera"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."uk_camera" IS '项目视频设备';

-- ----------------------------
-- Records of uk_camera
-- ----------------------------

-- ----------------------------
-- Table structure for uk_device
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_device";
CREATE TABLE "public"."uk_device" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "device_name" varchar(255) COLLATE "pg_catalog"."default",
  "device_code" varchar(255) COLLATE "pg_catalog"."default",
  "device_type" varchar(11) COLLATE "pg_catalog"."default",
  "manufacturer" varchar(255) COLLATE "pg_catalog"."default",
  "purchase_date" timestamp(6),
  "device_status" varchar(255) COLLATE "pg_catalog"."default",
  "device_remark" varchar(1000) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_device"."id" IS '设备id';
COMMENT ON COLUMN "public"."uk_device"."device_name" IS '设备名称';
COMMENT ON COLUMN "public"."uk_device"."device_code" IS '管理编号';
COMMENT ON COLUMN "public"."uk_device"."device_type" IS '设备类型 1勘探设备 2 土木实验设备';
COMMENT ON COLUMN "public"."uk_device"."manufacturer" IS '设备制造商';
COMMENT ON COLUMN "public"."uk_device"."purchase_date" IS '购入日期';
COMMENT ON COLUMN "public"."uk_device"."device_status" IS '设备状态';
COMMENT ON COLUMN "public"."uk_device"."device_remark" IS '设备备注';
COMMENT ON COLUMN "public"."uk_device"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_device"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."uk_device" IS '设备';

-- ----------------------------
-- Records of uk_device
-- ----------------------------

-- ----------------------------
-- Table structure for uk_drilling_rig
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_drilling_rig";
CREATE TABLE "public"."uk_drilling_rig" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "belong_project_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "belong_drilling_group_id" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "drilling_rig_code" varchar(60) COLLATE "pg_catalog"."default",
  "drilling_rig_type" varchar(60) COLLATE "pg_catalog"."default",
  "drilling_rig_model" varchar(60) COLLATE "pg_catalog"."default",
  "drilling_rig_height" numeric(24,2),
  "drilling_rig_captain" varchar(60) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_drilling_rig"."id" IS '主键id';
COMMENT ON COLUMN "public"."uk_drilling_rig"."belong_project_id" IS '所属项目';
COMMENT ON COLUMN "public"."uk_drilling_rig"."belong_drilling_group_id" IS '所属钻机班组id';
COMMENT ON COLUMN "public"."uk_drilling_rig"."drilling_rig_code" IS '钻机编号';
COMMENT ON COLUMN "public"."uk_drilling_rig"."drilling_rig_type" IS '设备类型';
COMMENT ON COLUMN "public"."uk_drilling_rig"."drilling_rig_model" IS '设备型号';
COMMENT ON COLUMN "public"."uk_drilling_rig"."drilling_rig_height" IS '机台高';
COMMENT ON COLUMN "public"."uk_drilling_rig"."drilling_rig_captain" IS '机长';
COMMENT ON COLUMN "public"."uk_drilling_rig"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_drilling_rig"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."uk_drilling_rig" IS '钻机';

-- ----------------------------
-- Records of uk_drilling_rig
-- ----------------------------
INSERT INTO "public"."uk_drilling_rig" VALUES ('128276a4f7b9410a911dc79ef3e03c5b', 'b24387b6c6ba420c9cb05783a130a1a4', '158e4f3e729146c08a8cc0b54699f9d5', '钻机1', '回转式钻机', '深度发文', 10.00, 'jizah', '2024-06-25 12:04:29.004', '2024-06-25 12:04:29.004');

-- ----------------------------
-- Table structure for uk_drilling_rig_group
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_drilling_rig_group";
CREATE TABLE "public"."uk_drilling_rig_group" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "belong_project_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "team_name" varchar(128) COLLATE "pg_catalog"."default",
  "captain" varchar(64) COLLATE "pg_catalog"."default",
  "headcount" varchar(32) COLLATE "pg_catalog"."default",
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_drilling_rig_group"."id" IS '钻机班组id';
COMMENT ON COLUMN "public"."uk_drilling_rig_group"."belong_project_id" IS '所属项目';
COMMENT ON COLUMN "public"."uk_drilling_rig_group"."team_name" IS '班组名称';
COMMENT ON COLUMN "public"."uk_drilling_rig_group"."captain" IS '班组队长';
COMMENT ON COLUMN "public"."uk_drilling_rig_group"."headcount" IS '班组人员数量';
COMMENT ON COLUMN "public"."uk_drilling_rig_group"."description" IS '班组描述';
COMMENT ON COLUMN "public"."uk_drilling_rig_group"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_drilling_rig_group"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."uk_drilling_rig_group" IS '钻机班组';

-- ----------------------------
-- Records of uk_drilling_rig_group
-- ----------------------------
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('112', '143', '示例班组', '示例队长', '1', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('113', '144', '许烈文机组', '', '0', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('114', '145', '示例班组', '示例队长', '1', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('115', '145', '1121331', '123', '1', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('116', '146', '1', '谢中花', '2', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('117', '148', '孙鸿诗', '孙洪光', '3', '彭汉山，陈胜富', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('118', '148', '1', '2', '3', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('119', '146', '钻探机长', '谭中兴', '1', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('120', '149', '鸿运', '张三', '2', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('121', '150', '1#机', '马永民', '2', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('122', '150', '2#机', '陈建明', '2', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('123', '150', '3#', '马方圆', '0', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('124', '143', '1121212', '112', '5', '', NULL, NULL);
INSERT INTO "public"."uk_drilling_rig_group" VALUES ('158e4f3e729146c08a8cc0b54699f9d5', 'b24387b6c6ba420c9cb05783a130a1a4', '班组1', '队长1', '5', 'hd asd ', '2024-06-25 12:04:10.63', '2024-06-25 12:04:10.63');

-- ----------------------------
-- Table structure for uk_feedback
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_feedback";
CREATE TABLE "public"."uk_feedback" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "content" varchar(2000) COLLATE "pg_catalog"."default",
  "username" varchar(255) COLLATE "pg_catalog"."default",
  "user_id" int8,
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_feedback"."id" IS '反馈id';
COMMENT ON COLUMN "public"."uk_feedback"."content" IS '反馈内容';
COMMENT ON COLUMN "public"."uk_feedback"."username" IS '反馈人';
COMMENT ON COLUMN "public"."uk_feedback"."user_id" IS '反馈人ID';
COMMENT ON COLUMN "public"."uk_feedback"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_feedback"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."uk_feedback" IS '反馈';

-- ----------------------------
-- Records of uk_feedback
-- ----------------------------

-- ----------------------------
-- Table structure for uk_outsourcing_companies
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_outsourcing_companies";
CREATE TABLE "public"."uk_outsourcing_companies" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "company_name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "credit_code" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "contact_name" varchar(255) COLLATE "pg_catalog"."default",
  "contact_email" varchar(255) COLLATE "pg_catalog"."default",
  "contact_phone" varchar(50) COLLATE "pg_catalog"."default",
  "address" text COLLATE "pg_catalog"."default",
  "established_date" date,
  "description" text COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."id" IS '唯一标识符';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."company_name" IS '公司名称';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."credit_code" IS '信用代码';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."contact_name" IS '联系人姓名';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."contact_email" IS '联系人邮箱';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."contact_phone" IS '联系电话';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."address" IS '公司地址';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."established_date" IS '成立日期';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."description" IS '公司描述或备注';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."create_time" IS '记录创建时间';
COMMENT ON COLUMN "public"."uk_outsourcing_companies"."update_time" IS '记录最后更新时间';
COMMENT ON TABLE "public"."uk_outsourcing_companies" IS '外包公司信息表';

-- ----------------------------
-- Records of uk_outsourcing_companies
-- ----------------------------

-- ----------------------------
-- Table structure for uk_project
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_project";
CREATE TABLE "public"."uk_project" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "project_name" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "project_code" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "project_leader" int8 NOT NULL,
  "project_area" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "project_location" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "project_coordinates" geometry(GEOMETRY) NOT NULL,
  "project_type" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "project_stage" varchar(32) COLLATE "pg_catalog"."default",
  "project_plan_start_time" timestamp(6) NOT NULL,
  "project_plan_end_time" timestamp(6) NOT NULL,
  "survey_company" varchar(60) COLLATE "pg_catalog"."default",
  "soil_test_company" varchar(60) COLLATE "pg_catalog"."default",
  "owner_company" varchar(60) COLLATE "pg_catalog"."default",
  "subpackage_company" varchar(60) COLLATE "pg_catalog"."default",
  "project_description" varchar(60) COLLATE "pg_catalog"."default",
  "project_image_url" varchar(200) COLLATE "pg_catalog"."default",
  "belong_dept_id" int8,
  "create_time" timestamp(6),
  "update_time" timestamp(6),
  "project_config" jsonb
)
;
COMMENT ON COLUMN "public"."uk_project"."id" IS '项目id';
COMMENT ON COLUMN "public"."uk_project"."project_name" IS '项目名称';
COMMENT ON COLUMN "public"."uk_project"."project_code" IS '工程编号';
COMMENT ON COLUMN "public"."uk_project"."project_leader" IS '项目负责人';
COMMENT ON COLUMN "public"."uk_project"."project_area" IS '项目所在地区';
COMMENT ON COLUMN "public"."uk_project"."project_location" IS '项目详细地址';
COMMENT ON COLUMN "public"."uk_project"."project_coordinates" IS '项目经纬度坐标';
COMMENT ON COLUMN "public"."uk_project"."project_type" IS '项目类型';
COMMENT ON COLUMN "public"."uk_project"."project_stage" IS '项目阶段';
COMMENT ON COLUMN "public"."uk_project"."project_plan_start_time" IS '计划开始时间';
COMMENT ON COLUMN "public"."uk_project"."project_plan_end_time" IS '计划结束时间';
COMMENT ON COLUMN "public"."uk_project"."survey_company" IS '勘察单位';
COMMENT ON COLUMN "public"."uk_project"."soil_test_company" IS '土工试验单位';
COMMENT ON COLUMN "public"."uk_project"."owner_company" IS '业主单位';
COMMENT ON COLUMN "public"."uk_project"."subpackage_company" IS '分包单位';
COMMENT ON COLUMN "public"."uk_project"."project_description" IS '项目简介';
COMMENT ON COLUMN "public"."uk_project"."project_image_url" IS '项目图片地址';
COMMENT ON COLUMN "public"."uk_project"."belong_dept_id" IS '所属部门id';
COMMENT ON COLUMN "public"."uk_project"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_project"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."uk_project"."project_config" IS '项目配置';
COMMENT ON TABLE "public"."uk_project" IS '项目';

-- ----------------------------
-- Records of uk_project
-- ----------------------------
INSERT INTO "public"."uk_project" VALUES ('148', '湛江空港经济区起步区一期工程', '物流园', 167, '广东省,湛江市', '广东省湛江市霞山区海头街道刘家宗祠东北约513米', '01010000A0E6100000A8918B72B1965B4022E965337B3635400000000000000000', '房建', '1', '2024-04-06 00:00:00', '2024-05-10 00:00:00', '广东省建筑设计研究院有限公司', '广东省建筑设计研究院有限公司', '湛江空港经济区发展有限公司', '', '', NULL, 19, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('149', '广州中医药大学', '001', 166, '广东省,广州市', '广东省广州市白云区景泰街道广园中路211号', '01010000A0E6100000729AC0D0D7505C40DF2D1AF02F2937400000000000000000', '房建', '1', '2024-04-20 00:00:00', '2024-04-27 00:00:00', '', '', '', '', '', NULL, 26, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('150', '肇庆新区数字金融项目', '2024-3', 162, '广东省,肇庆市', '广东省肇庆市鼎湖区坑口街道文昌4街', '01010000A0E61000006165AC6E30245C400B18396E892937400000000000000000', '桥梁', '1', '2024-04-01 00:00:00', '2024-04-15 00:00:00', '广东省建筑设计研究院有限公司', '广东省建筑设计研究院有限公司', '肇庆新区投资公司', '', '', NULL, 19, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('151', '11111', '111111', 177, '', '111', '01010000A0E6100000E8EE3FF792935C40F77177ECFF873E400000000000000000', '房建', '1', '2024-04-09 00:00:00', '2024-04-12 00:00:00', '', '', '', '', '', NULL, 27, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('144', '棉湖镇振兴路整顿提升工程勘察设计', 'D1-2024-56', 159, '广东省,揭阳市', '广东省揭阳市揭西县棉湖镇洪棉公路135号棉湖华侨医院西北约134米', '01010000A0E6100000D613A7552B095D40DE7B6DA2FC7137400000000000000000', '市政', '1', '2024-03-29 00:00:00', '2024-04-10 00:00:00', '广东省建筑设计研究院有限公司', '广东省建筑设计研究院有限公司', '揭西县棉湖镇人民政府', '许烈文', '棉湖镇振兴路全长约440米，布置5个钻孔', 'c54304f8731342e.png', 18, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('145', 'test', '2313', 1, '湖北省,武汉市', '湖北省武汉市江夏区纸坊街道复江道164号柒牌', '01010000A0E61000003F81DB3BBC935C40107E37C74C5A3E400000000000000000', '铁路', '1', '2024-03-29 00:00:00', '2024-03-30 00:00:00', '', '', '', '', '', '86f2b7b6345c49c.png', -1, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('146', '博罗技师学院', '2024-001', 158, '广东省,惠州市', '广东省惠州市博罗县罗阳镇桂园1西北约100米', '01010000A0E610000093C36CFFE0915C40B76C0DE8BF2F37400000000000000000', '房建', '1', '2024-03-03 00:00:00', '2025-03-03 00:00:00', '广东省建筑设计研究院有限公司', '广东省建筑设计研究院有限公司', '', '', '', NULL, 19, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('152', '123', '24-02', 187, '广东省,广州市', '广东省广州市越秀区六榕街道解放北路960号越天大厦', '01010000A0E6100000FD536A7572505C40BCE1631FB62337400000000000000000', '市政', '1', '2024-05-01 00:00:00', '2024-05-30 00:00:00', '', '', '', '', '', NULL, 30, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('153', '20240517项目演示', '20240517', 1, '广东省,广州市', '广东省广州市越秀区白云街道晴澜路', '01010000A0E6100000E1D44F8C8C535C406E0200A76D1D37400000000000000000', '市政', '1', '2024-05-17 00:00:00', '2024-05-31 00:00:00', '', '', '', '', '', NULL, -1, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('143', '示例项目', '20240101', 1, '湖北省,武汉市', '湖北省武汉市武昌区文化路139号西北方向140米东北约105米', '01010000A0E6100000E8EE3FF792935C40F77177ECFF873E400000000000000000', '公路', '1', '2024-01-01 00:00:00', '2024-12-31 00:00:00', '', '', '', '', '', 'f142bb0101244be.jpg', -1, NULL, NULL, '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');
INSERT INTO "public"."uk_project" VALUES ('b24387b6c6ba420c9cb05783a130a1a4', '25test', '25test', 195, '湖北省,武汉市', '湖北省武汉市江夏区乌龙泉街道工人村路西北约729米', '01010000A0E61000003DBA111615945C4060764F1E16463E400000000000000000', '地铁', '未开始', '2024-06-25 00:00:00', '2024-06-26 00:00:00', '', '', '', '', '', '', 25, '2024-06-25 11:38:05.052', '2024-06-25 20:15:40.487', '{"singlePointMultiPoint": true, "isIterationRecordingRequired": true, "isStandardLayerStronglyAssociated": false}');

-- ----------------------------
-- Table structure for uk_project_extra_attribute
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_project_extra_attribute";
CREATE TABLE "public"."uk_project_extra_attribute" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "type" int2 NOT NULL,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "public"."uk_project_extra_attribute"."id" IS '属性id';
COMMENT ON COLUMN "public"."uk_project_extra_attribute"."type" IS '属性类型 1 String 2 Number';
COMMENT ON COLUMN "public"."uk_project_extra_attribute"."name" IS '属性名';
COMMENT ON COLUMN "public"."uk_project_extra_attribute"."description" IS '属性描述';
COMMENT ON TABLE "public"."uk_project_extra_attribute" IS '项目扩展属性';

-- ----------------------------
-- Records of uk_project_extra_attribute
-- ----------------------------

-- ----------------------------
-- Table structure for uk_project_extra_value
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_project_extra_value";
CREATE TABLE "public"."uk_project_extra_value" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "attribute_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_value" varchar(255) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "public"."uk_project_extra_value"."id" IS '值id';
COMMENT ON COLUMN "public"."uk_project_extra_value"."data_id" IS '数据id';
COMMENT ON COLUMN "public"."uk_project_extra_value"."attribute_id" IS '属性id';
COMMENT ON COLUMN "public"."uk_project_extra_value"."data_value" IS '值';
COMMENT ON TABLE "public"."uk_project_extra_value" IS '项目扩展属性值';

-- ----------------------------
-- Records of uk_project_extra_value
-- ----------------------------

-- ----------------------------
-- Table structure for uk_project_user
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_project_user";
CREATE TABLE "public"."uk_project_user" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "user_id" int8 NOT NULL,
  "project_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_project_user"."id" IS '项目用户关系id';
COMMENT ON COLUMN "public"."uk_project_user"."user_id" IS '项目成员id';
COMMENT ON COLUMN "public"."uk_project_user"."project_id" IS '项目id';
COMMENT ON COLUMN "public"."uk_project_user"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_project_user"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."uk_project_user" IS '项目成员';

-- ----------------------------
-- Records of uk_project_user
-- ----------------------------
INSERT INTO "public"."uk_project_user" VALUES ('d3fea76d6f414099858bcd8629cac408', 167, '148', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('514d12884059480f95853b7aaef46565', 166, '149', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('c32cef4931274ef9954e16c30cb6947e', 162, '150', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('5dd44ba9df2a4af3aba796c9f42671d0', 177, '151', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('a5c7ac01846f4325a67308bc4ff0e72e', 159, '144', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('3079b20b9e53461b94b51906179cf90f', 1, '145', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('0d2f083ab3014a50be566db4f2726045', 158, '146', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('dbbf7c8a21f14f5dbd71e1ab178d2390', 187, '152', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('ea085c6f18884760a9c6e6df94f6d560', 1, '153', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('5fec9624fe5240e4a5c235a61f57963a', 1, '143', '2024-07-02 15:37:10', '2024-07-02 15:37:14');
INSERT INTO "public"."uk_project_user" VALUES ('59a4015bd55843ba9f6b834f67733f04', 195, 'b24387b6c6ba420c9cb05783a130a1a4', '2024-07-02 15:37:10', '2024-07-02 15:37:14');

-- ----------------------------
-- Table structure for uk_standard_stratum
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_standard_stratum";
CREATE TABLE "public"."uk_standard_stratum" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "belong_project_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "layer_code" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "layer_type" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "layer_name" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "layer_age" varchar(60) COLLATE "pg_catalog"."default",
  "layer_origin" varchar(60) COLLATE "pg_catalog"."default",
  "layer_color" varchar(60) COLLATE "pg_catalog"."default",
  "layer_state" varchar(60) COLLATE "pg_catalog"."default",
  "layer_humidity" varchar(60) COLLATE "pg_catalog"."default",
  "weathering_degree" varchar(60) COLLATE "pg_catalog"."default",
  "layer_completeness" varchar(60) COLLATE "pg_catalog"."default",
  "layer_hardness" varchar(60) COLLATE "pg_catalog"."default",
  "layer_description" varchar(900) COLLATE "pg_catalog"."default",
  "histogram_color" varchar(60) COLLATE "pg_catalog"."default",
  "image_url" varchar(512) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_standard_stratum"."id" IS '主键id';
COMMENT ON COLUMN "public"."uk_standard_stratum"."belong_project_id" IS '所属项目id';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_code" IS '地层编号';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_type" IS '地层类型';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_name" IS '地层名称';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_age" IS '地层时代';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_origin" IS '地层成因';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_color" IS '颜色';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_state" IS '状态';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_humidity" IS '湿度';
COMMENT ON COLUMN "public"."uk_standard_stratum"."weathering_degree" IS '风化程度';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_completeness" IS '完整程度';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_hardness" IS '坚硬程度';
COMMENT ON COLUMN "public"."uk_standard_stratum"."layer_description" IS '地层描述';
COMMENT ON COLUMN "public"."uk_standard_stratum"."histogram_color" IS '柱状图颜色';
COMMENT ON COLUMN "public"."uk_standard_stratum"."image_url" IS '图片地址';
COMMENT ON COLUMN "public"."uk_standard_stratum"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."uk_standard_stratum"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."uk_standard_stratum" IS '标准地层';

-- ----------------------------
-- Records of uk_standard_stratum
-- ----------------------------
INSERT INTO "public"."uk_standard_stratum" VALUES ('2519', '144', '1-1-0', '土层', '杂填土', '', 'ml 人工填土', '褐黄~灰褐', '松散', '稍湿', '', '', '', '主要由粘性土、砂土、碎石、建筑垃圾等组成，硬物含量约为', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2520', '144', '1-2-0', '土层', '素填土', '', 'ml 人工填土', '褐黄~灰褐', '松散~', '稍湿', '', '', '', '主要由粘性土、砂土组成。', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2521', '145', '1-1-0', '土层', '杂填土', '', '', '杂色', '松散', '湿', '', '', '', '主要由混凝土碎块，砖渣，生活垃圾混合粘性土组成', '#1485FA', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2522', '146', '1-1-0', '土层', '杂填土', 'Q4', 'ml 人工填土', '褐黄', '松散', '稍湿', '', '', '', '主要成分为粘土、碎石块及建筑垃圾', '#9e9e9e', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2528', '146', '2-5-0', '土层', '中粗砂', 'Q4', 'al pl', '褐黄~灰黄', '稍密', '饱和', '', '', '', '级配良好，主要成份为石英颗粒', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2611', '148', '2-2-0', '土层', '粗砂', 'Q显生宇新生界第四系上全新统', 'al+pl冲击层', '浅黄', '稍密', '饱和', '', '', '', '主要成分为石英，局部含较多粘粒，颗粒级配良，饱和，稍密为主。', '#54FAEE', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2612', '148', '3-1-2', '土层', '砂质粉土', 'Q显生宇新生界第四系上全新统', 'el 残积层', '灰', '硬塑', '稍湿', '残积土', '', '', '以粉粘柆、石英砂为主，含少量长石风化变异产物—高岭土，为混合花岗岩风化残积土，呈硬塑状态为主。本层遇水易软化、崩解。', '#85E7DC', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2613', '148', '3-1-1', '土层', '砂质粉土', 'Q显生宇新生界第四系上全新统', 'el 残积层', '浅黄', '可塑', '湿', '残积土', '', '', '以粉粘粒为主，含较多粉细砂，湿，可塑，为变质粉砂岩风化残积土，遇水易软化。', '#AAF07A', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2614', '148', '3-2-1', '土层', '粉质黏土', 'Q显生宇新生界第四系上全新统', 'el 残积层', '浅黄', '可塑', '湿', '残积土', '', '', '以粉粘粒为主，含较多粉细砂，湿，可塑，为变质粉砂岩风化残积土，遇水易软化。', '#9DA775', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2615', '148', '3-2-2', '土层', '粉质黏土', 'Q显生宇新生界第四系上全新统', 'el 残积层', '浅黄', '硬塑', '湿', '残积土', '', '', '以粉粘粒为主，含较多粉细砂，硬塑，为变质粉砂岩风化残积土，遇水易软化。', '#447AE4', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2617', '148', '4-2-0', '岩层', '变质粉砂岩', 'Z', NULL, '褐黄', NULL, NULL, '全风化', '', NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', '#7A0AA1', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2618', '148', '5-1-0', '岩层', '混合花岗岩', 'Mγ', NULL, '灰黄', NULL, NULL, '强风化', '', NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状～碎块状，以碎块状为主，呈土状及半岩半土状岩层遇水易软化、崩解。', '#809DD4', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2619', '148', '5-2-0', '岩层', '变质粉砂岩', 'Z', NULL, '褐黄', NULL, NULL, '强风化', '', NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状～碎块状，呈土状及半岩半土状岩层遇水易软化。', '#D7137A', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2620', '148', '6-1-0', '岩层', '混合花岗岩', 'Mγ', NULL, '灰白', NULL, NULL, '中风化', '', NULL, '中细粒花岗结构，块状构造，矿物成分以长石、石英、黑云母为主，裂隙发育～较发育，岩芯多呈块状～短柱状为主，局部夹微风化岩薄层或强风化岩。', '#EA085D', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2621', '148', '6-2-0', '岩层', '变质粉砂岩', 'Z', NULL, '灰褐', NULL, NULL, '中风化', '', NULL, '粉粒砂质结构，层状构造，矿物成分以石英为主，裂隙极发育～发育，岩芯多呈块状～碎块状为主，局部夹强风化岩。', '#2F3C9C', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2622', '148', '7-1-0', '岩层', '混合花岗岩', 'Mγ', NULL, '青灰', NULL, NULL, '微风化', '', NULL, '中细粒花岗结构，块状构造，矿物成分以长石、石英、黑云母为主，裂隙稍发育，岩芯多呈短柱状～长柱状为主，局部块状，局部夹中风化岩薄。', '#3F5E8A', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2623', '148', '7-2-0', '岩层', '变质粉砂岩', 'Z', NULL, '灰褐', NULL, NULL, '微风化', '', NULL, '粉粒砂质结构，层状构造，矿物成分以石英为主，裂隙稍发育，岩芯多呈短柱状～长柱状为主，局部夹中风化岩薄。', '#FE7345', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2609', '148', '1-0-0', '土层', '素填土', 'Q显生宇新生界第四系上全新统', 'ml 人工填土', '褐黄', '松散', '稍湿', '', '', '', '以填粘性土为主，含少量碎石，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', '#186854', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2523', '146', '1-2-0', '土层', '素填土', 'Q4', 'ml 人工填土', '褐黄', '松散-稍压实', '稍湿', '', '', '', '褐黄色，松散-稍压实，主要成份为粘土', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2524', '146', '2-1-0', '土层', '淤泥', 'Q4', 'al pl', '灰黑', '流塑', '饱和', '', '', '', '灰黑色，饱和，流塑，具有腥臭味，含有机质', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2526', '146', '2-3-0', '土层', '粉质黏土', 'Q4', 'al pl', '褐黄', '可塑', '湿', '', '', '', '褐黄色，可塑，粘性一般，主要成份为粉粒、粘粒', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2525', '146', '2-2-0', '土层', '粉质黏土', 'Q4', 'al pl', '褐黄', '软塑', '湿', '', '', '', '褐黄色，软塑，粘性一般，主要成份为粉粒、粘粒', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2527', '146', '2-4-0', '土层', '粉细砂', 'Q4', 'al pl', '褐黄~灰黄', '稍密', '饱和', '', '', '', '灰黄色，饱和，稍密，级配良好，主要成份为石英颗粒', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2624', '144', '2-1-0', '土层', '粉质黏土', 'Q', 'al 冲击层', '棕红', '可塑', '湿', '', '', '', '以粉黏粒为主，含少量石英颗粒。', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2625', '144', '2-2-0', '土层', '淤泥质土', 'Q', 'al 冲击层', '灰褐', '流塑', '饱和', '', '', '', '以粉黏粒为主，含少量粉细砂。', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2629', '150', '1-1-0', '土层', '杂填土', 'Q', 'ML', '杂色', '松散', '湿', '', '', '', '主要由混凝土碎块，砖渣，生活垃圾混合粘性土组成', '#2D5A2B', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2630', '150', '2-0-0', '土层', '淤泥', 'Q', 'AL+PL', '灰黑色', '', '', '', '', '', '灰黑色，饱和，流塑，含有机质，具有腥臭味', '#57DE2C', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2631', '150', '2-1-0', '土层', '粉质粘土', 'Q', 'AL+PL', '褐黄', '', '', '', '', '', '褐黄色，软塑，粘性一般，主要成分为粉粒，粘粒', '#EEEA11', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2632', '150', '2-2-0', '土层', '粉质粘土', 'Q', 'AL+PL', '褐黄', '', '', '', '', '', '褐黄色，可塑，粘性一般，主要成分为粉粒，粘粒', '#962C21', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2633', '150', '2-3-0', '土层', '粉细砂', 'Q', 'AL+PL', '灰黄', '', '', '', '', '', '灰黄色，饱和，松散，级配不良，主要成分为石英颗粒', '#B8AE6E', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2634', '150', '2-4-0', '土层', '中粗砂', 'Q', 'AL+PL', '灰黄', '', '', '', '', '', '灰黄色，饱和，稍密，级配不良，主要成分为石英颗粒', '#B85128', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2635', '150', '2-5-0', '土层', '卵石', 'Q', 'AL+PL', '灰黄', '', '', '', '', '', '灰黄色，饱和，稍密-中密，级配不良，粒径约为2-5mm，充填中粗砂', '#330270', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2636', '150', '3-1-0', '土层', '粉质粘土', 'Q', 'el', '褐黄', '', '', '', '', '', '褐黄色，可塑，粘性差，为风化残机土', '#BD936A', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2518', '143', '1-1-0', '土层', '杂填土', '', '', '杂色', '松散', '湿', '', '', '', '主要由混凝土碎块，砖渣，生活垃圾混合粘性土组成', '#1485FA', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2610', '148', '2-1-0', '土层', '黏质粉土', 'Q显生宇新生界第四系上全新统', 'al+pl冲击层', '褐黄', '可塑', '湿', '', '', '', '以粉粘粒为主，含较多粉细砂，湿，可塑。', '#C5E39B', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2616', '148', '4-1-0', '岩层', '混合花岗岩', 'Mγ', NULL, '褐黄', NULL, NULL, '全风化', '', NULL, '母岩已完全风化，呈硬土状，结构已基本破坏，尚可辨认，矿物成份除石英外，风化后的呈粘性土，含少量云母碎片及长石风化变异产物—高岭土，多呈坚硬状态，稍湿，遇水软化崩解，并强度大幅度降低', '#7A7A67', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2637', '150', '3-2-0', '土层', '粉质粘土', 'Q', 'el', '褐黄', '', '', '', '', '', '褐黄色，硬塑，粘性差，为风化残机土', '#BF2DED', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2561', '146', '3-2-0', '土层', '粉质黏土', 'Q', 'el 残积层', '褐黄', '坚硬', '湿', '', '', '', '粘性差，为砂岩风化残机土', '#DA6E9E', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2638', '150', '4-0-0', '岩层', '泥质粉砂岩', 'C', '', '灰黄', '', '', '全风化', '', '', '褐黄色，灰黄色，原岩结构构造基本被破坏，岩芯呈坚硬土状，岩质软，遇水软化，崩解', '#B0E470', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2639', '150', '5-0-0', '岩层', '强风化泥质粉砂岩', 'C', '', '灰黄', '', '', '风化化', '', '', '褐黄色，岩石风化强烈，，岩芯呈半岩半土状，碎块状，岩质较软', '#7D90F7', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2640', '150', '6-0-0', '岩层', '石灰岩', 'C', '', '青灰', '', '', '中风化', '', '', '青灰色，隐晶质结构，块状构造，裂隙较发育，岩芯呈块状，块径3-8cm，少量短柱状，岩质较硬', '#952AE2', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2641', '150', '7-0-0', '岩层', '石灰岩', 'C', '', '青灰', '', '', '微风化', '', '', '青灰色，隐晶质结构，块状构造，裂隙稍发育，岩芯呈柱状，节长8-20cm，发育方解石细脉，岩质较硬，RQD为  %', '#6A2E5F', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2642', '150', '0-0-0', '空洞', '溶洞', '', '', '', '', '', '', '', '', '半充填软塑状粘土，漏水', '#E927CD', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2566', '146', '6-0-0', '岩层', '石灰岩', 'C1	显生宇古生界下石炭系', 'el 残积层', '灰黑', '硬塑', '湿', '微风化', '较完整', '较硬岩', '青灰色，隐晶质结构，块状构造，岩芯呈柱状，节长8-30cm，岩质较硬，RQD为：%，发育方解石细脉', '#5EDF4D', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2559', '146', '3-1-0', '土层', '粉质黏土', 'Q', 'el 残积层', '褐黄', '可塑', '湿', '', '', '', '粘性差，为砂岩风化残机土', '#E018EB', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2560', '146', '2-6-0', '覆盖物', '卵石', 'Q', 'al 冲击层', '褐黄', '稍密', '湿', '', '', '', '粒径2-5mm，主要成分为石英颗粒，充填中粗砂', '#1D0F2F', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2562', '146', '4-0-0', '岩层', '泥质粉砂岩', 'k', '', '褐黄', '硬塑', '湿', '全风化', '', '软岩', '原岩结构构造基本被破坏，岩芯呈坚硬土状，岩 质较软，遇水软化，崩解', '#6A2CA1', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2563', '146', '5-0-0', '岩层', '泥质粉砂岩', 'k', '', '褐黄', '硬塑', '湿', '强风化', '', '软岩', '裂隙发育，岩石风化强烈，岩芯呈半岩半土状，碎块状，岩质较软', '#002628', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2565', '146', '6-0-0', '岩层', '石灰岩', 'c', '', '灰黑', '硬塑', '湿', '中风化', '较破碎', '较硬岩', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，岩质较硬，RQD为：', '#CC2231', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2567', '146', '7-0-0', '岩层', '石灰岩', 'c', '', '', '', '', '微风化', '较完整', '坚硬岩', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－30cm，岩质较硬，发育方解石细脉，RQD为%', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2564', '146', '0-0-0', '空洞', '溶洞-半填充', '', '', '褐黄', '硬塑', '湿', '全风化', '', '软岩', '', '#5EB530', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2626', '144', '2-3-0', '土层', '中粗砂', 'Q', 'al 冲击层', '灰~灰黄', '松散', '饱和', '', '', '', '主要成分为石英，含少量黏粒。', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2643', '143', '1-0-0', '土层', '泥炭', 'Q41	显生宇新生界第四系下全新统', 'ml 人工填土', '褐黄', '硬塑', '稍湿', '未风化', '', '', '', '#83610B', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2627', '149', '01-001-0001', '土层', '断层泥', 'Q43	显生宇新生界第四系上全新统', 'ml 人工填土', '褐黄', '硬塑', '稍湿', '', '', '', '', '#7d7d7d', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2649', '153', '1-1-0', '土层', '杂填土', '', '', '杂色', '松散', '湿', '', '', '', '主要由混凝土碎块，砖渣，生活垃圾混合粘性土组成', '#1485FA', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('2650', '153', '1-0-0', '土层', '泥炭', 'Q41	显生宇新生界第四系下全新统', 'ml 人工填土', '褐黄', '硬塑', '稍湿', '未风化', '', '', '', '#83610B', NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."uk_standard_stratum" VALUES ('e8ae955f80f443088b8748ff3deb6ae9', 'b24387b6c6ba420c9cb05783a130a1a4', '1-1-1', '土层', '黄土状粉质黏土', 'Q43	显生宇新生界第四系上全新统', 'ml 人工填土', '褐黄', '坚硬', '稍湿', NULL, NULL, NULL, NULL, '#e6b397', '["/profile/upload/images/2024/06/25/2cg9mt6d09v1xu4dkko2cjokzwvmczjw_20240625120537A012_20240625120556A013.jpg","/profile/upload/images/2024/06/25/4ogmj27l1pp9kpwdqw4h2msvf1evkjfh_20240625120557A014.jpg"]', '2024-06-25 12:05:38', '2024-06-25 12:05:59.151');

-- ----------------------------
-- Table structure for uk_standard_stratum_extra_attribute
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_standard_stratum_extra_attribute";
CREATE TABLE "public"."uk_standard_stratum_extra_attribute" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "type" int2 NOT NULL,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "public"."uk_standard_stratum_extra_attribute"."id" IS '属性id';
COMMENT ON COLUMN "public"."uk_standard_stratum_extra_attribute"."type" IS '属性类型 1 String 2 Number';
COMMENT ON COLUMN "public"."uk_standard_stratum_extra_attribute"."name" IS '属性名';
COMMENT ON COLUMN "public"."uk_standard_stratum_extra_attribute"."description" IS '属性描述';
COMMENT ON TABLE "public"."uk_standard_stratum_extra_attribute" IS '标准地层扩展属性';

-- ----------------------------
-- Records of uk_standard_stratum_extra_attribute
-- ----------------------------

-- ----------------------------
-- Table structure for uk_standard_stratum_extra_value
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_standard_stratum_extra_value";
CREATE TABLE "public"."uk_standard_stratum_extra_value" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "attribute_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_value" varchar(255) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "public"."uk_standard_stratum_extra_value"."id" IS '值id';
COMMENT ON COLUMN "public"."uk_standard_stratum_extra_value"."data_id" IS '数据id';
COMMENT ON COLUMN "public"."uk_standard_stratum_extra_value"."attribute_id" IS '属性id';
COMMENT ON COLUMN "public"."uk_standard_stratum_extra_value"."data_value" IS '值';
COMMENT ON TABLE "public"."uk_standard_stratum_extra_value" IS '标准地层扩展属性值';

-- ----------------------------
-- Records of uk_standard_stratum_extra_value
-- ----------------------------

-- ----------------------------
-- Table structure for uk_test_entrust
-- ----------------------------
DROP TABLE IF EXISTS "public"."uk_test_entrust";
CREATE TABLE "public"."uk_test_entrust" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "project_name" varchar(255) COLLATE "pg_catalog"."default",
  "entrust_date" timestamp(6),
  "requires_completion_date" timestamp(6),
  "test_type" varchar(32) COLLATE "pg_catalog"."default",
  "remark" varchar(255) COLLATE "pg_catalog"."default",
  "entrusting_organization" varchar(255) COLLATE "pg_catalog"."default",
  "entrusting_person" varchar(255) COLLATE "pg_catalog"."default",
  "entrusting_person_phone" varchar(255) COLLATE "pg_catalog"."default",
  "receiver_organization" varchar(255) COLLATE "pg_catalog"."default",
  "receiver_person" varchar(255) COLLATE "pg_catalog"."default",
  "head_info" varchar(15000) COLLATE "pg_catalog"."default",
  "project_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "state" int4,
  "title" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."uk_test_entrust"."id" IS 'id';
COMMENT ON COLUMN "public"."uk_test_entrust"."project_name" IS '项目名称';
COMMENT ON COLUMN "public"."uk_test_entrust"."entrust_date" IS '委托时间';
COMMENT ON COLUMN "public"."uk_test_entrust"."requires_completion_date" IS '要求交付时间';
COMMENT ON COLUMN "public"."uk_test_entrust"."test_type" IS '试验类型 ';
COMMENT ON COLUMN "public"."uk_test_entrust"."remark" IS '备注';
COMMENT ON COLUMN "public"."uk_test_entrust"."entrusting_organization" IS '委托单位';
COMMENT ON COLUMN "public"."uk_test_entrust"."entrusting_person" IS '委托人';
COMMENT ON COLUMN "public"."uk_test_entrust"."entrusting_person_phone" IS '委托人手机号';
COMMENT ON COLUMN "public"."uk_test_entrust"."receiver_organization" IS '接收单位';
COMMENT ON COLUMN "public"."uk_test_entrust"."receiver_person" IS '接收人';
COMMENT ON COLUMN "public"."uk_test_entrust"."head_info" IS '数据信息';
COMMENT ON COLUMN "public"."uk_test_entrust"."project_id" IS '所属项目id';
COMMENT ON COLUMN "public"."uk_test_entrust"."state" IS '委托表状态 0：编辑中  1：已保存 2：已投递 3：委托已返回';
COMMENT ON COLUMN "public"."uk_test_entrust"."title" IS '标题 【日期+类型】';

-- ----------------------------
-- Records of uk_test_entrust
-- ----------------------------
INSERT INTO "public"."uk_test_entrust" VALUES ('42e22a8b6851499aa85dc7ec9f00a109', '25test', '2024-06-25 00:00:00', '2024-06-26 00:00:00', '土样', '123', '123', '123', '123', '123123', '123', NULL, 'b24387b6c6ba420c9cb05783a130a1a4', NULL, NULL, '2024-06-25 12:11:37.328', '2024-06-25 12:11:37.328');
INSERT INTO "public"."uk_test_entrust" VALUES ('560fe59b827e44098812e40147bf2a9c', '25test', '2024-06-25 00:00:00', '2024-06-26 00:00:00', '水样', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'b24387b6c6ba420c9cb05783a130a1a4', NULL, NULL, '2024-06-25 13:39:01.451', '2024-06-25 13:39:01.451');
INSERT INTO "public"."uk_test_entrust" VALUES ('67c0eaae87fa4ec6ad9f9a6624145634', '25test', '2024-06-25 00:00:00', '2024-06-26 00:00:00', '岩样', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'b24387b6c6ba420c9cb05783a130a1a4', NULL, NULL, '2024-06-25 13:40:36.753', '2024-06-25 13:40:36.753');

-- ----------------------------
-- Table structure for zk_core_photo
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_core_photo";
CREATE TABLE "public"."zk_core_photo" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "images" text COLLATE "pg_catalog"."default",
  "target_url" varchar(255) COLLATE "pg_catalog"."default",
  "borehole_id" varchar(32) COLLATE "pg_catalog"."default",
  "sort" int4,
  "start_depth" varchar(255) COLLATE "pg_catalog"."default",
  "end_depth" varchar(255) COLLATE "pg_catalog"."default",
  "count" int4,
  "description" varchar(900) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_core_photo"."images" IS '拍照图片地址';
COMMENT ON COLUMN "public"."zk_core_photo"."target_url" IS '目标生成的图片地址';
COMMENT ON COLUMN "public"."zk_core_photo"."borehole_id" IS '关联id';
COMMENT ON COLUMN "public"."zk_core_photo"."sort" IS '序号';
COMMENT ON COLUMN "public"."zk_core_photo"."start_depth" IS '开始深度';
COMMENT ON COLUMN "public"."zk_core_photo"."end_depth" IS '结束深度';
COMMENT ON COLUMN "public"."zk_core_photo"."count" IS '岩芯箱数';
COMMENT ON COLUMN "public"."zk_core_photo"."description" IS '描述';
COMMENT ON TABLE "public"."zk_core_photo" IS '岩芯照片表';

-- ----------------------------
-- Records of zk_core_photo
-- ----------------------------
INSERT INTO "public"."zk_core_photo" VALUES ('904bace2ee864c1db4ab5d55fa352d1d', '["/profile/upload/2024/06/25/17193167382040_20240625195858A015.jpg","/profile/upload/2024/06/25/17193168654932_20240625200105A017.jpg"]', NULL, '17ca00eb56d6410e819895816f30cf7a', 1, '5', '10', 1, 'dhgrvr', '2024-06-25 19:59:01', '2024-06-25 20:01:10.511');
INSERT INTO "public"."zk_core_photo" VALUES ('395910c3e57b419b9ae92684759f5dfc', '["/profile/upload/2024/06/25/17193176972574_20240625201457A019.jpg"]', NULL, 'QXWHLg0nOgNWZHha8UWmcX3yCydfBxiJ', 1, '5', '6', 1, 'urbvbsne', '2024-06-25 20:14:59.421', NULL);
INSERT INTO "public"."zk_core_photo" VALUES ('33b6b56377a24d0e8ecbd86123081c4a', '["/profile/upload/2024/06/26/17193719343550_20240626111856A001.jpg"]', NULL, '61470', 1, '1', '5', 1, 'aaaa', '2024-06-26 11:18:56.939', NULL);
INSERT INTO "public"."zk_core_photo" VALUES ('fca408bfac9b46ad88fb21b344c7c129', '["/profile/upload/2024/06/25/17193167741831_20240625195934A016.jpg"]', NULL, '17ca00eb56d6410e819895816f30cf7a', 2, '10', '15', 1, 'rjbrvvduid', '2024-06-25 19:59:36', '2024-06-26 12:09:01.403');
INSERT INTO "public"."zk_core_photo" VALUES ('ee4a9aabf916408bb6a8d681d2110c30', '["/profile/upload/2024/06/26/17193749597201_20240626120921A001.jpg"]', NULL, '17ca00eb56d6410e819895816f30cf7a', 3, '15', '20', 1, 'sadasd', '2024-06-26 12:09:26.121', NULL);

-- ----------------------------
-- Table structure for zk_design
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_design";
CREATE TABLE "public"."zk_design" (
  "id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_code" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "bore_type" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "bore_depth" varchar(60) COLLATE "pg_catalog"."default",
  "coordinate_n" numeric(24,9),
  "coordinate_e" numeric(24,9),
  "offset_value" numeric(24,2),
  "orifice_elevation" numeric(24,2),
  "water_level" numeric(24,2),
  "well_depth" numeric(24,2),
  "hole_diameter" numeric(24,2),
  "bore_require_text" varchar(255) COLLATE "pg_catalog"."default",
  "belong_project_id" varchar(60) COLLATE "pg_catalog"."default",
  "bore_status" int4 NOT NULL,
  "is_frozen" int4 NOT NULL,
  "bore_creator" varchar(30) COLLATE "pg_catalog"."default" NOT NULL,
  "station_name" varchar(60) COLLATE "pg_catalog"."default",
  "structure_type" varchar(60) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6),
  "geom" geometry(GEOMETRY),
  "epsg" int4,
  "borehole_property" varchar(255) COLLATE "pg_catalog"."default",
  "is_pull" int4
)
;
COMMENT ON COLUMN "public"."zk_design"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_design"."borehole_code" IS '钻孔编号';
COMMENT ON COLUMN "public"."zk_design"."bore_type" IS '钻孔类型';
COMMENT ON COLUMN "public"."zk_design"."bore_depth" IS '设计深度';
COMMENT ON COLUMN "public"."zk_design"."coordinate_n" IS '坐标北方向';
COMMENT ON COLUMN "public"."zk_design"."coordinate_e" IS '坐标东方向';
COMMENT ON COLUMN "public"."zk_design"."offset_value" IS '偏移量';
COMMENT ON COLUMN "public"."zk_design"."orifice_elevation" IS '孔口标高';
COMMENT ON COLUMN "public"."zk_design"."water_level" IS '水面标高';
COMMENT ON COLUMN "public"."zk_design"."well_depth" IS '探井深度';
COMMENT ON COLUMN "public"."zk_design"."hole_diameter" IS '钻孔直径';
COMMENT ON COLUMN "public"."zk_design"."bore_require_text" IS '技术要求';
COMMENT ON COLUMN "public"."zk_design"."belong_project_id" IS '所属项目';
COMMENT ON COLUMN "public"."zk_design"."bore_status" IS '钻孔进度;0代表未开始，1代表进行中，2代表审核中，3代表完成，';
COMMENT ON COLUMN "public"."zk_design"."is_frozen" IS '是否冻结;0代表未冻结，1代表冻结';
COMMENT ON COLUMN "public"."zk_design"."bore_creator" IS '钻孔创建人';
COMMENT ON COLUMN "public"."zk_design"."station_name" IS '工点名称';
COMMENT ON COLUMN "public"."zk_design"."structure_type" IS '结构物型式';
COMMENT ON COLUMN "public"."zk_design"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_design"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."zk_design"."epsg" IS 'epsg坐标值';
COMMENT ON COLUMN "public"."zk_design"."borehole_property" IS '钻孔性质';
COMMENT ON COLUMN "public"."zk_design"."is_pull" IS '是否拉取数据到外业调整（只拉取一次）';
COMMENT ON TABLE "public"."zk_design" IS '钻孔设计表';

-- ----------------------------
-- Records of zk_design
-- ----------------------------
INSERT INTO "public"."zk_design" VALUES ('61471', 'ZK05', '取水试样钻孔', '30.42', 2853720.261000000, 491113.111000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于9m，进入中风', '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C3110000E7FBA971A4F91D41B0726821ACC54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61472', 'ZK06', '取水试样钻孔', '30.43', 2853581.972000000, 491317.894000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于10m，进入中风', '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C31100006ABC7493D7FC1D41FA7E6AFC66C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61473', 'ZK07', '取水试样钻孔', '30.44', 2853443.683000000, 491522.677000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于11m，进入中风', '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C3110000EE7C3FB50A001E41448B6CD721C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61474', 'ZK08', '取水试样钻孔', '30.45', 2853305.394000000, 491727.460000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于12m，进入中风', '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C3110000713D0AD73D031E418D976EB2DCC44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61475', 'ZK09', '取水试样钻孔', '30.46', 2853167.105000000, 491932.243000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于13m，进入中风', '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C3110000F4FDD4F870061E41D7A3708D97C44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61476', 'ZK10', '取水试样钻孔', '30.47', 2853028.816000000, 492137.026000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于14m，进入中风', '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C311000077BE9F1AA4091E4121B0726852C44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61477', 'ZK11', '取水试样钻孔', '30.48', 2852890.527000000, 492341.809000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于15m，进入中风', '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C3110000FA7E6A3CD70C1E416ABC74430DC44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61478', 'ZK12', '取水试样钻孔', '30.49', 2852752.238000000, 492546.592000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.152', NULL, '0101000020C31100007D3F355E0A101E41B4C8761EC8C34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61479', 'ZK13', '取水试样钻孔', '30.50', 2852613.949000000, 492751.375000000, NULL, NULL, NULL, NULL, NULL, NULL, '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.154', NULL, '0101000020C3110000000000803D131E41FED478F982C34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61480', 'ZK14', '取水试样钻孔', '30.51', 2852475.660000000, 492956.158000000, NULL, NULL, NULL, NULL, NULL, NULL, '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.156', NULL, '0101000020C311000083C0CAA170161E4148E17AD43DC34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61481', 'ZK15', '取水试样钻孔', '30.52', 2852337.371000000, 493160.941000000, NULL, NULL, NULL, NULL, NULL, NULL, '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.159', NULL, '0101000020C3110000068195C3A3191E4191ED7CAFF8C24541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61482', 'ZK16', '取水试样钻孔', '30.53', 2852199.082000000, 493365.724000000, NULL, NULL, NULL, NULL, NULL, NULL, '143', 0, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.161', NULL, '0101000020C3110000894160E5D61C1E41DBF97E8AB3C24541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61468', 'ZK02', '取水试样钻孔', '30.39', 2854135.128000000, 490498.762000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于6m，进入中风', '143', 3, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C31100005EBA490C0BF01D41D34D62907BC64541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61470', 'ZK04', '取水试样钻孔', '30.41', 2853858.550000000, 490908.328000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于8m，进入中风', '143', 1, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C3110000643BDF4F71F61D4166666646F1C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61488', 'ZK01', '取水试样钻孔', '30.38', 2854273.417000000, 490293.979000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.918', NULL, '0101000020C3110000DBF97EEAD7EC1D41894160B5C0C64541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61489', 'ZK02', '取水试样钻孔', '30.39', 2854135.128000000, 490498.762000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于6m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C31100005EBA490C0BF01D41D34D62907BC64541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61635', 'ZK78', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:26:32.317', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61637', 'ZK81', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:27:06.099', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61638', 'ZK83', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:27:26.509', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61639', 'ZK84', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:27:49.163', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61636', 'ZK80', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 09:26:48.72', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61490', 'ZK03', '取水试样钻孔', '30.40', 2853996.839000000, 490703.545000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于7m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C3110000E17A142E3EF31D411D5A646B36C64541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61492', 'ZK04', '取水试样钻孔', '30.41', 2853858.550000000, 490908.328000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于8m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C3110000643BDF4F71F61D4166666646F1C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61493', 'ZK05', '取水试样钻孔', '30.42', 2853720.261000000, 491113.111000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于9m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C3110000E7FBA971A4F91D41B0726821ACC54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61494', 'ZK06', '取水试样钻孔', '30.43', 2853581.972000000, 491317.894000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于10m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C31100006ABC7493D7FC1D41FA7E6AFC66C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61495', 'ZK07', '取水试样钻孔', '30.44', 2853443.683000000, 491522.677000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于11m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C3110000EE7C3FB50A001E41448B6CD721C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61496', 'ZK08', '取水试样钻孔', '30.45', 2853305.394000000, 491727.460000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于12m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C3110000713D0AD73D031E418D976EB2DCC44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61497', 'ZK09', '取水试样钻孔', '30.46', 2853167.105000000, 491932.243000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于13m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C3110000F4FDD4F870061E41D7A3708D97C44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61498', 'ZK10', '取水试样钻孔', '30.47', 2853028.816000000, 492137.026000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于14m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C311000077BE9F1AA4091E4121B0726852C44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61499', 'ZK11', '取水试样钻孔', '30.48', 2852890.527000000, 492341.809000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于15m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C3110000FA7E6A3CD70C1E416ABC74430DC44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61500', 'ZK12', '取水试样钻孔', '30.49', 2852752.238000000, 492546.592000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.919', NULL, '0101000020C31100007D3F355E0A101E41B4C8761EC8C34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61501', 'ZK13', '取水试样钻孔', '30.50', 2852613.949000000, 492751.375000000, NULL, NULL, NULL, NULL, NULL, NULL, '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.922', NULL, '0101000020C3110000000000803D131E41FED478F982C34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61502', 'ZK14', '取水试样钻孔', '30.51', 2852475.660000000, 492956.158000000, NULL, NULL, NULL, NULL, NULL, NULL, '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.925', NULL, '0101000020C311000083C0CAA170161E4148E17AD43DC34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61503', 'ZK15', '取水试样钻孔', '30.52', 2852337.371000000, 493160.941000000, NULL, NULL, NULL, NULL, NULL, NULL, '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.929', NULL, '0101000020C3110000068195C3A3191E4191ED7CAFF8C24541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61504', 'ZK16', '取水试样钻孔', '30.53', 2852199.082000000, 493365.724000000, NULL, NULL, NULL, NULL, NULL, NULL, '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.935', NULL, '0101000020C3110000894160E5D61C1E41DBF97E8AB3C24541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61640', 'ZK86', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:28:07.926', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61641', 'ZK87', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:28:24.051', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61642', 'ZK89', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:28:42.942', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61643', 'ZK90', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:28:55.198', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61644', 'ZK92', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:29:11.458', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61645', 'ZK93', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:29:25.391', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61646', 'ZK95', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:29:43.115', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61647', 'ZK96', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:29:55.776', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61648', 'ZK99', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:30:12.374', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61649', 'ZK100', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:30:23', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61525', 'ZK5', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:11:22.436', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61527', 'ZK11', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:12:19.04', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61528', 'ZK14', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:12:45.135', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61529', 'ZK17', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:13:10.973', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61530', 'ZK20', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:13:36.53', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61531', 'ZK23', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:13:58.77', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61533', 'ZK29', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:14:45.173', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61534', 'ZK32', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:15:06.52', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61535', 'ZK35', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:15:30.258', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61536', 'ZK38', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:15:55.529', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61537', 'ZK40', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:16:16.314', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61538', 'ZK41', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:16:40.327', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61539', 'ZK44', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:17:00.716', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61540', 'ZK47', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:17:25.793', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61541', 'ZK50', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:17:52.026', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61542', 'ZK53', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:18:12.006', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61543', 'ZK56', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:18:36.959', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61544', 'ZK62', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:19:18.949', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61545', 'ZK65', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:19:37.884', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61546', 'ZK68', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:20:04.619', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61547', 'ZK71', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:20:26.987', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61548', 'ZK74', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:20:45.812', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61549', 'ZK77', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:21:09.019', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61550', 'ZK79', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:21:26.749', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61551', 'ZK82', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:21:45.677', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61552', 'ZK85', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:22:06.884', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61553', 'ZK88', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:22:28.077', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61554', 'ZK91', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:22:47.074', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61555', 'ZK94', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:23:07.499', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61556', 'ZK97', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:23:31.87', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61651', 'ZK103', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:31:24.897', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61652', 'ZK105', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:31:42.578', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61653', 'ZK106', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:31:59.838', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61654', 'ZK108', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:32:18.238', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61655', 'ZK109', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:32:31.989', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61532', 'ZK26', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 06:14:21.457', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61526', 'ZK8', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 06:11:57.119', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61650', 'ZK102', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 09:31:11.236', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61557', 'ZK98', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:23:56.616', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61558', 'ZK101', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:24:14.612', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61559', 'ZK104', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:24:32.227', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61560', 'ZK107', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:24:53.202', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61561', 'ZK110', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:25:12.097', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61656', 'ZK111', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:28:00.051', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61657', 'ZK112', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:28:12.409', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61658', 'ZK114', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:28:31.295', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61562', 'ZK113', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:25:38.679', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61563', 'ZK116', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:26:03.678', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61659', 'ZK115', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:28:44.252', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61660', 'ZK117', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:29:05.208', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61661', 'ZK118', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:29:17.805', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61662', 'ZK119', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:29:31.358', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61663', 'ZK121', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 10:29:49.589', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61564', 'ZK120', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:26:28.479', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61665', 'ZK124', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:30:19.972', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61666', 'ZK125', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:30:33.062', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61667', 'ZK127', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:30:49.367', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61668', 'ZK128', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:31:01.586', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61669', 'ZK130', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:31:32.745', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61670', 'ZK131', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:31:51.375', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61671', 'ZK133', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:32:08.379', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61672', 'ZK134', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:32:22.647', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61673', 'ZK136', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:32:40.853', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61674', 'ZK137', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:32:57.731', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61677', 'ZK142', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:33:50.356', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61679', 'ZK145', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:34:25.06', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61680', 'ZK146', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:34:38.332', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61681', 'ZK148', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:34:55.512', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61682', 'ZK149', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:35:07.253', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61683', 'ZK151', '取土样钻孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:35:23.612', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61684', 'ZK152', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:35:35.26', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61685', 'ZK154', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:35:52.362', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61686', 'ZK155', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:36:04.325', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61687', 'ZK156', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:36:15.726', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61688', 'ZK158', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:36:33.631', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61689', 'ZK159', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:36:48.732', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61692', 'ZK164', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:37:33.901', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61693', 'ZK165', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:37:47.244', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61694', 'ZK167', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:38:04.459', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61695', 'ZK168', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:38:16.595', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61696', 'ZK170', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:38:34.349', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61697', 'ZK171', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:38:48.749', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61698', 'ZK173', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:39:05.112', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61699', 'ZK174', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 10:39:18.106', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61676', 'ZK140', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 10:33:33.55', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61690', 'ZK161', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 10:37:05.497', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61675', 'ZK139', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 10:33:20.476', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61691', 'ZK162', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 10:37:18.028', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61678', 'ZK143', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 10:34:03.349', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61565', 'ZK123', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:26:49.443', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61566', 'ZK126', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:27:09.027', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61700', 'AQK1', '鉴别孔', '0', 2562845.130000000, 522613.673000000, NULL, NULL, NULL, NULL, NULL, '', '146', 1, 0, 'xfl', NULL, NULL, '2024-04-10 07:28:57.524', NULL, '01010000208B11000079E926B1D6E51F410AD7A3908E8D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61567', 'ZK129', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:27:27.976', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61568', 'ZK132', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:27:46.414', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61569', 'ZK135', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:28:04.343', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61701', 'AQK1', '取水试样钻孔', '50.00000', 2562845.130000000, 522613.673000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B11000079E926B1D6E51F410AD7A3908E8D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61704', 'AQK4', '取水试样钻孔', '50.00000', 2562784.832000000, 522854.737000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于8m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000C520B0F29AE91F41DBF97E6A708D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61705', 'AQK5', '取水试样钻孔', '50.00000', 2562729.792000000, 522877.867000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于9m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B11000017D9CE77F7E91F41894160E5548D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61706', 'AQK6', '取水试样钻孔', '50.00000', 2562734.555000000, 522899.719000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于10m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000378941E04EEA1F41713D0A47578D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61707', 'AQK7', '取水试样钻孔', '50.00000', 2562479.985000000, 522679.329000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于11m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B1100004260E550DDE61F41E17A14FED78C4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61709', 'AQK9', '取水试样钻孔', '50.00000', 2562595.277000000, 522969.590000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于13m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000C3F5285C66EB1F416ABC74A3118D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61710', 'AQK10', '取水试样钻孔', '50.00000', 2562602.426000000, 522979.473000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于14m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000AC1C5AE48DEB1F41022B8736158D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61711', 'AQK11', '取水试样钻孔', '50.00000', 2562734.639000000, 522825.756000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于15m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B1100002FDD240627E91F4183C0CA51578D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61712', 'QK34', '取水试样钻孔', '50.00000', 2562751.646000000, 522816.135000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000A4703D8A00E91F41C520B0D25F8D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61713', 'QK35', '取水试样钻孔', '50.00000', 2562769.485000000, 522850.424000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000560E2DB289E91F41E17A14BE688D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61714', 'QK36', '取水试样钻孔', '50.00000', 2562757.329000000, 522862.231000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B11000096438BECB8E91F4108AC1CAA628D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61715', 'QK37', '取水试样钻孔', '50.00000', 2562642.101000000, 522646.263000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B1100003BDF4F0D59E61F416891ED0C298D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61718', 'QK40', '取水试样钻孔', '50.00000', 2562486.351000000, 522892.631000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B1100002FDD248632EA1F416891ED2CDB8C4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61719', 'QK41', '取水试样钻孔', '50.00000', 2562484.358000000, 522946.831000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000FCA9F1520BEB1F41AAF1D22DDA8C4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61720', 'QK67', '取水试样钻孔', '50.00000', 2562655.092000000, 522655.413000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000D578E9A67DE61F41F0A7C68B2F8D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61721', 'QK68', '取水试样钻孔', '50.00000', 2562646.664000000, 522802.610000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B1100000AD7A370CAE81F41B6F3FD542B8D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61703', 'AQK3', '取水试样钻孔', '50.00000', 2562461.383000000, 522676.508000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于7m，进入中风', '146', 1, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000E9263108D2E61F41DD2406B1CE8C4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61717', 'QK39', '取水试样钻孔', '50.00000', 2562476.267000000, 522867.837000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 3, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B1100002B871659CFE91F41560E2D22D68C4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61708', 'AQK8', '取水试样钻孔', '50', 2562876.485000000, 522914.743000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于12m，进入中风', '146', 3, 0, 'xfl', NULL, NULL, '2024-04-10 07:33:34', NULL, '01010000208B110000F4FDD4F88AEA1F41E17A143E9E8D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61716', 'QK38', '取水试样钻孔', '50.00000', 2562649.697000000, 522825.805000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 1, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B11000085EB513827E91F41C74B37D92C8D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61722', 'A1', '取水试样钻孔', '50.00000', 2562691.041000000, 522815.781000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000C976BE1FFFE81F41EE7C3F85418D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61603', 'ZK30', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:18:02.206', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61723', 'B2', '取水试样钻孔', '50.00000', 2562516.144000000, 522885.674000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '146', 0, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000560E2DB216EA1F418D976E12EA8C4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61570', 'ZK138', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 06:28:23.879', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61571', 'ZK141', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:28:57.31', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61608', 'ZK37', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:19:22.413', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61702', 'AQK2', '取水试样钻孔', '50.00000', 2562941.153000000, 522620.296000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于6m，进入中风', '146', 3, 0, '表格录入', NULL, NULL, '2024-04-10 07:33:34.14', NULL, '01010000208B110000BE9F1A2FF1E51F4106819593BE8D4341', 4491, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61573', 'ZK147', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:29:33.86', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61574', 'ZK150', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:29:58.29', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61575', 'ZK153', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:30:15.204', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61576', 'ZK157', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:30:37.445', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61577', 'ZK160', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:30:58.905', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61578', 'ZK163', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:31:17.74', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61724', '测试', '取土试样钻孔', '30', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '', '148', 1, 0, 'yj', NULL, NULL, '2024-04-11 14:53:37.204', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61572', 'ZK144', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 06:29:16.559', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61579', 'ZK166', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:31:35.086', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61580', 'ZK169', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:31:55.482', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61581', 'ZK172', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:32:15.828', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61582', 'ZK175', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:32:32.487', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61725', '张所ZK1', '取土试样钻孔', '9', 2593971.834000000, 412308.351000000, NULL, NULL, NULL, NULL, NULL, '', '144', 3, 0, 'yj', NULL, NULL, '2024-04-22 03:01:19', NULL, '0101000020C4110000448B6C67512A19411283C0EA59CA4341', 4548, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61726', '张所ZK2', '取土试样钻孔', '0', 2594059.742000000, 412288.421000000, NULL, NULL, NULL, NULL, NULL, '', '144', 3, 0, 'yj', NULL, NULL, '2024-04-22 03:01:36', NULL, '0101000020C4110000BE9F1AAF012A194123DBF9DE85CA4341', 4548, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61727', '张所ZK3', '取土试样钻孔', '0', 2594089.484000000, 412410.728000000, NULL, NULL, NULL, NULL, NULL, '', '144', 3, 0, 'yj', NULL, NULL, '2024-04-22 03:02:01', NULL, '0101000020C4110000FED478E9EA2B194146B6F3BD94CA4341', 4548, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61729', '张所ZK5', '取土试样钻孔', '0', 2594053.625000000, 412612.949000000, NULL, NULL, NULL, NULL, NULL, '', '144', 3, 0, 'yj', NULL, NULL, '2024-04-22 03:02:33', NULL, '0101000020C4110000F0A7C6CB132F1941000000D082CA4341', 4548, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61583', 'ZK2', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:34:37.238', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61584', 'ZK3', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:34:59.955', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61585', 'ZK4', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:35:24.688', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61586', 'ZK4', '标准贯入孔', '0', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:35:39.539', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61728', '张所ZK4', '取土试样钻孔', '0', 2594098.923000000, 412496.350000000, NULL, NULL, NULL, NULL, NULL, '', '144', 3, 0, 'yj', NULL, NULL, '2024-04-22 03:02:15', NULL, '0101000020C411000066666666412D19412FDD247699CA4341', 4548, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61587', 'ZK6', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:12:55.202', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61588', 'ZK7', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:13:09.568', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61589', 'ZK9', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:13:28.901', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61591', 'ZK12', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:14:16.402', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61592', 'ZK13', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:14:30.887', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61593', 'ZK15', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:14:52.621', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61594', 'ZK16', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:15:10.861', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61595', 'ZK18', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:15:31.977', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61596', 'ZK19', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:15:46.347', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61597', 'ZK21', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:16:05.909', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61600', 'ZK25', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:16:57.812', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61601', 'ZK27', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:17:15.531', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61602', 'ZK28', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:17:45.267', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61604', 'ZK31', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:18:18.491', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61605', 'ZK33', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:18:36.235', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61606', 'ZK34', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:18:50.7', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61607', 'ZK36', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:19:09.041', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61609', 'ZK39', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:19:45.521', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61610', 'ZK42', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:20:02.919', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61611', 'ZK43', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:20:17.775', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61613', 'ZK46', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:20:49.64', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61614', 'ZK48', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:21:11.49', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61615', 'ZK49', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:21:25.464', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61616', 'ZK51', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:21:43.589', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61617', 'ZK52', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:21:57.429', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61599', 'ZK24', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 09:16:43.788', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61598', 'ZK22', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 1, 0, 'hcr', NULL, NULL, '2024-04-06 09:16:21.093', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61618', 'ZK54', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:22:15.028', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61619', 'ZK55', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:22:26.898', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61620', 'ZK57', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:22:45.096', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61621', 'ZK58', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:23:01.085', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61735', '1', '取土试样钻孔', '10', 23.000000000, 60.000000000, NULL, NULL, NULL, NULL, NULL, '', '149', 3, 0, 'gsw', NULL, NULL, '2024-04-24 02:54:47', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61622', 'ZK59', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:23:15.634', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61623', 'ZK60', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:23:28.604', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61738', 'BP-04', '鉴别孔', '50.00000', 2562602.426000000, 522979.473000000, NULL, NULL, NULL, NULL, NULL, '进入中风化灰岩不少于3m，进入中风化灰岩不少于5m', '150', 0, 0, '表格录入', NULL, NULL, '2024-04-26 01:14:29.255', NULL, '0101000020A1110000AC1C5AE48DEB1F41022B8736158D4341', 4513, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61739', 'BP-05', '鉴别孔', '50.00000', 2562734.639000000, 522825.756000000, NULL, NULL, NULL, NULL, NULL, '进入中风化灰岩不少于3m，进入中风化灰岩不少于5m', '150', 0, 0, '表格录入', NULL, NULL, '2024-04-26 01:14:29.255', NULL, '0101000020A11100002FDD240627E91F4183C0CA51578D4341', 4513, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61740', 'BP-06', '鉴别孔', '50.00000', 2562751.646000000, 522816.135000000, NULL, NULL, NULL, NULL, NULL, '进入中风化灰岩不少于3m，进入中风化灰岩不少于5m', '150', 0, 0, '表格录入', NULL, NULL, '2024-04-26 01:14:29.255', NULL, '0101000020A1110000A4703D8A00E91F41C520B0D25F8D4341', 4513, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61741', 'BP-07', '鉴别孔', '50.00000', 2562769.485000000, 522850.424000000, NULL, NULL, NULL, NULL, NULL, '进入中风化灰岩不少于3m，进入中风化灰岩不少于5m', '150', 0, 0, '表格录入', NULL, NULL, '2024-04-26 01:14:29.255', NULL, '0101000020A1110000560E2DB289E91F41E17A14BE688D4341', 4513, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61742', 'BP-08', '鉴别孔', '50.00000', 2562757.329000000, 522862.231000000, NULL, NULL, NULL, NULL, NULL, '进入中风化灰岩不少于3m，进入中风化灰岩不少于5m', '150', 0, 0, '表格录入', NULL, NULL, '2024-04-26 01:14:29.255', NULL, '0101000020A111000096438BECB8E91F4108AC1CAA628D4341', 4513, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61737', 'BP-03', '鉴别孔', '50.00000', 2562595.277000000, 522969.590000000, NULL, NULL, NULL, NULL, NULL, '进入中风化灰岩不少于3m，进入中风化灰岩不少于5m', '150', 3, 0, '表格录入', NULL, NULL, '2024-04-26 01:14:29.255', NULL, '0101000020A1110000C3F5285C66EB1F416ABC74A3118D4341', 4513, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61624', 'ZK61', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:23:41.549', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61625', 'ZK63', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:23:58.939', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61626', 'ZK64', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:24:12.555', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61627', 'ZK66', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:24:28.555', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61628', 'ZK67', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:24:41.567', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61629', 'ZK69', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:24:56.839', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61630', 'ZK70', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:25:09.102', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61631', 'ZK72', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:25:28.082', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61632', 'ZK73', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:25:41.854', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61633', 'ZK75', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:26:00.606', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61634', 'ZK76', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:26:13.956', NULL, NULL, NULL, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61491', 'ZK01', '取水试样钻孔', '30.38', 2854273.417000000, 490293.979000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C3110000DBF97EEAD7EC1D41894160B5C0C64541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61505', 'ZK02', '取水试样钻孔', '30.39', 2854135.128000000, 490498.762000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于6m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C31100005EBA490C0BF01D41D34D62907BC64541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61506', 'ZK03', '取水试样钻孔', '30.40', 2853996.839000000, 490703.545000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于7m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C3110000E17A142E3EF31D411D5A646B36C64541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61736', 'BP-02', '鉴别孔', '50.00000', 2562479.985000000, 522679.329000000, NULL, NULL, NULL, NULL, NULL, '进入中风化灰岩不少于3m，进入中风化灰岩不少于5m', '150', 1, 0, '表格录入', NULL, NULL, '2024-04-26 01:14:29.255', '2024-07-01 11:24:15.82651', '0101000020A11100004260E550DDE61F41E17A14FED78C4341', 4513, '一般孔', NULL);
INSERT INTO "public"."zk_design" VALUES ('61507', 'ZK04', '取水试样钻孔', '30.41', 2853858.550000000, 490908.328000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于8m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C3110000643BDF4F71F61D4166666646F1C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61508', 'ZK05', '取水试样钻孔', '30.42', 2853720.261000000, 491113.111000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于9m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C3110000E7FBA971A4F91D41B0726821ACC54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61509', 'ZK06', '取水试样钻孔', '30.43', 2853581.972000000, 491317.894000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于10m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C31100006ABC7493D7FC1D41FA7E6AFC66C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61510', 'ZK07', '取水试样钻孔', '30.44', 2853443.683000000, 491522.677000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于11m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C3110000EE7C3FB50A001E41448B6CD721C54541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61511', 'ZK08', '取水试样钻孔', '30.45', 2853305.394000000, 491727.460000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于12m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C3110000713D0AD73D031E418D976EB2DCC44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61512', 'ZK09', '取水试样钻孔', '30.46', 2853167.105000000, 491932.243000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于13m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C3110000F4FDD4F870061E41D7A3708D97C44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61513', 'ZK10', '取水试样钻孔', '30.47', 2853028.816000000, 492137.026000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于14m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C311000077BE9F1AA4091E4121B0726852C44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61514', 'ZK11', '取水试样钻孔', '30.48', 2852890.527000000, 492341.809000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于15m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C3110000FA7E6A3CD70C1E416ABC74430DC44541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61515', 'ZK12', '取水试样钻孔', '30.49', 2852752.238000000, 492546.592000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于16m，进入中风', '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.923', NULL, '0101000020C31100007D3F355E0A101E41B4C8761EC8C34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61516', 'ZK13', '取水试样钻孔', '30.50', 2852613.949000000, 492751.375000000, NULL, NULL, NULL, NULL, NULL, NULL, '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.927', NULL, '0101000020C3110000000000803D131E41FED478F982C34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61517', 'ZK14', '取水试样钻孔', '30.51', 2852475.660000000, 492956.158000000, NULL, NULL, NULL, NULL, NULL, NULL, '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.932', NULL, '0101000020C311000083C0CAA170161E4148E17AD43DC34541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61518', 'ZK15', '取水试样钻孔', '30.52', 2852337.371000000, 493160.941000000, NULL, NULL, NULL, NULL, NULL, NULL, '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.938', NULL, '0101000020C3110000068195C3A3191E4191ED7CAFF8C24541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61519', 'ZK16', '取水试样钻孔', '30.53', 2852199.082000000, 493365.724000000, NULL, NULL, NULL, NULL, NULL, NULL, '145', 0, 0, '表格录入', NULL, NULL, '2024-03-29 06:48:43.941', NULL, '0101000020C3110000894160E5D61C1E41DBF97E8AB3C24541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61467', 'ZK01', '静力触探孔', '30.38', 2854273.417000000, 490293.979000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风', '143', 1, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23', '2024-06-24 11:06:00.589058', '01010000207D090000DBF97EEAD7EC1D41894160B5C0C64541', 2429, '一般孔', NULL);
INSERT INTO "public"."zk_design" VALUES ('17ca00eb56d6410e819895816f30cf7a', 'zk1', '取土试样钻孔', '10', 30.000000000, 114.000000000, NULL, NULL, NULL, NULL, 10.00, '', 'b24387b6c6ba420c9cb05783a130a1a4', 1, 0, 'cq', '', '', '2024-06-25 12:07:02.869309', '2024-06-25 12:07:54.293855', '0101000020E61000000000000000805C400000000000003E40', 4326, '一般孔', NULL);
INSERT INTO "public"."zk_design" VALUES ('QXWHLg0nOgNWZHha8UWmcX3yCydfBxiJ', 'zk02', '取水试样钻孔', '10', 30.525914000, 114.335495000, NULL, NULL, NULL, NULL, NULL, NULL, 'b24387b6c6ba420c9cb05783a130a1a4', 1, 0, 'cq', NULL, NULL, '2024-06-25 20:14:27.954902', '2024-06-25 20:14:41.11039', '0101000020E61000002D3E05C078955C403082C64CA2863E40', 4326, '控制孔', NULL);
INSERT INTO "public"."zk_design" VALUES ('61664', 'ZK122', '标准贯入孔', '20', 30.000000000, 114.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 3, 0, 'hcr', NULL, NULL, '2024-04-06 10:30:02.731', '2024-06-25 14:53:09.461311', NULL, NULL, NULL, 1);
INSERT INTO "public"."zk_design" VALUES ('61612', 'ZK45', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 3, 0, 'hcr', NULL, NULL, '2024-04-06 09:20:36.318', '2024-06-25 20:44:32.384964', NULL, NULL, NULL, 1);
INSERT INTO "public"."zk_design" VALUES ('61469', 'ZK03', '取水试样钻孔', '30.40', 2853996.839000000, 490703.545000000, NULL, NULL, NULL, NULL, NULL, '进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于5m，进入中风化白云岩不少于7m，进入中风', '143', 3, 0, '表格录入', NULL, NULL, '2024-03-26 05:19:23.151', NULL, '0101000020C3110000E17A142E3EF31D411D5A646B36C64541', 4547, NULL, NULL);
INSERT INTO "public"."zk_design" VALUES ('61524', 'ZK1', '取土标贯钻孔', '25', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥8.0m或进入连续中、微风化岩≥5.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 06:10:49.916', '2024-06-26 18:20:43.4187', NULL, NULL, '一般孔', NULL);
INSERT INTO "public"."zk_design" VALUES ('61590', 'ZK10', '标准贯入孔', '20', 0.000000000, 0.000000000, NULL, NULL, NULL, NULL, NULL, '要求进入连续强风化岩≥6.0m或进入连续中、微风化岩≥3.0m，最小深度要求≥20m', '148', 0, 0, 'hcr', NULL, NULL, '2024-04-06 09:13:41', '2024-06-26 18:20:49.14394', NULL, NULL, '一般孔', NULL);

-- ----------------------------
-- Table structure for zk_ending_info
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_ending_info";
CREATE TABLE "public"."zk_ending_info" (
  "id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "process_description" varchar(60) COLLATE "pg_catalog"."default",
  "images_urls" text COLLATE "pg_catalog"."default",
  "ending_time" timestamp(6) NOT NULL,
  "hole_sealing_material" varchar(60) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_ending_info"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_ending_info"."borehole_id" IS '所属开孔钻孔id';
COMMENT ON COLUMN "public"."zk_ending_info"."process_description" IS '过程记录';
COMMENT ON COLUMN "public"."zk_ending_info"."images_urls" IS '图片';
COMMENT ON COLUMN "public"."zk_ending_info"."ending_time" IS '终孔时间';
COMMENT ON COLUMN "public"."zk_ending_info"."hole_sealing_material" IS '封孔材料';
COMMENT ON COLUMN "public"."zk_ending_info"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_ending_info"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_ending_info" IS '终孔记录表';

-- ----------------------------
-- Records of zk_ending_info
-- ----------------------------
INSERT INTO "public"."zk_ending_info" VALUES ('15', '61468', '', '[]', '2024-03-29 08:15:53.799', '原状土', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('16', '61483', '', '["5c843f29e003464.jpg"]', '2024-04-03 02:13:54.949', '水泥浆', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('17', '61702', '', '[]', '2024-04-10 08:49:39.903', '原状土', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('18', '61612', '', '[]', '2024-04-11 15:43:10.816', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('19', '61526', '达到终孔要求', '[]', '2024-04-11 23:55:06.437', '原状土', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('20', '61708', '完成终孔', '[]', '2024-04-12 07:33:47.964', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('21', '61717', '完成终孔', '[]', '2024-04-15 15:22:30', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('22', '61724', '', '[]', '2024-04-16 08:01:07.722', '', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('23', '61735', '一，二，三', '["f9b7e68595c24f8.jpg"]', '2024-04-24 06:50:10.282', '原状土', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_ending_info" VALUES ('24', '61469', '', '[]', '2024-04-28 07:25:46.161', '黄泥球', '2024-03-29 03:08:58.754', NULL);

-- ----------------------------
-- Table structure for zk_entrust_samping
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_entrust_samping";
CREATE TABLE "public"."zk_entrust_samping" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "zk_code" varchar(255) COLLATE "pg_catalog"."default",
  "samping_code" varchar(255) COLLATE "pg_catalog"."default",
  "samping_depth" varchar(255) COLLATE "pg_catalog"."default",
  "samping_name" varchar(255) COLLATE "pg_catalog"."default",
  "stratum_code" varchar(255) COLLATE "pg_catalog"."default",
  "smaping_type" varchar(255) COLLATE "pg_catalog"."default",
  "color" varchar(255) COLLATE "pg_catalog"."default",
  "status" varchar(255) COLLATE "pg_catalog"."default",
  "receiving_user" varchar(255) COLLATE "pg_catalog"."default",
  "receiving_time" varchar(255) COLLATE "pg_catalog"."default",
  "smaping_status" int4 NOT NULL,
  "field_name" varchar(255) COLLATE "pg_catalog"."default",
  "inclusion" varchar(255) COLLATE "pg_catalog"."default",
  "is_excavation" varchar(255) COLLATE "pg_catalog"."default",
  "data" varchar(255) COLLATE "pg_catalog"."default",
  "entrust_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "samping_id" varchar(32) COLLATE "pg_catalog"."default",
  "entrust_order" int4,
  "is_packaging_intact" int4,
  "are_labels_complete" int4,
  "sample_quantity" int4,
  "sample_packaging" varchar(255) COLLATE "pg_catalog"."default",
  "type" varchar(255) COLLATE "pg_catalog"."default",
  "batch_order" int4,
  "batch_sample_number" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6),
  "sampling_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_entrust_samping"."id" IS 'id';
COMMENT ON COLUMN "public"."zk_entrust_samping"."zk_code" IS '钻孔编号';
COMMENT ON COLUMN "public"."zk_entrust_samping"."samping_code" IS '样品编号';
COMMENT ON COLUMN "public"."zk_entrust_samping"."samping_depth" IS '样品深度';
COMMENT ON COLUMN "public"."zk_entrust_samping"."samping_name" IS '野外定名';
COMMENT ON COLUMN "public"."zk_entrust_samping"."stratum_code" IS '地层编号';
COMMENT ON COLUMN "public"."zk_entrust_samping"."smaping_type" IS '取样类型';
COMMENT ON COLUMN "public"."zk_entrust_samping"."color" IS '颜色';
COMMENT ON COLUMN "public"."zk_entrust_samping"."status" IS '状态';
COMMENT ON COLUMN "public"."zk_entrust_samping"."receiving_user" IS '收样人';
COMMENT ON COLUMN "public"."zk_entrust_samping"."receiving_time" IS '收样时间';
COMMENT ON COLUMN "public"."zk_entrust_samping"."smaping_status" IS '试验状态 0 已委托  1 已收样  2已分样';
COMMENT ON COLUMN "public"."zk_entrust_samping"."field_name" IS '样品定名';
COMMENT ON COLUMN "public"."zk_entrust_samping"."inclusion" IS '包含物';
COMMENT ON COLUMN "public"."zk_entrust_samping"."is_excavation" IS '是否开土';
COMMENT ON COLUMN "public"."zk_entrust_samping"."data" IS '试验数据';
COMMENT ON COLUMN "public"."zk_entrust_samping"."entrust_id" IS '所属委托';
COMMENT ON COLUMN "public"."zk_entrust_samping"."samping_id" IS '所属样品Id';
COMMENT ON COLUMN "public"."zk_entrust_samping"."entrust_order" IS '委托序号';
COMMENT ON COLUMN "public"."zk_entrust_samping"."is_packaging_intact" IS '包装是否完整';
COMMENT ON COLUMN "public"."zk_entrust_samping"."are_labels_complete" IS '样签是否完整';
COMMENT ON COLUMN "public"."zk_entrust_samping"."sample_quantity" IS '样品数量';
COMMENT ON COLUMN "public"."zk_entrust_samping"."sample_packaging" IS '样品包装';
COMMENT ON COLUMN "public"."zk_entrust_samping"."type" IS '取样类型';
COMMENT ON COLUMN "public"."zk_entrust_samping"."batch_order" IS '批次顺序号';
COMMENT ON COLUMN "public"."zk_entrust_samping"."sampling_time" IS '取样日期';

-- ----------------------------
-- Records of zk_entrust_samping
-- ----------------------------
INSERT INTO "public"."zk_entrust_samping" VALUES ('9ae92f65d86244518ef59fc594cd3153', 'zk1', 's5', '1.0-5.0', '黄土状粉质黏土', NULL, '水样', NULL, NULL, NULL, NULL, 0, NULL, NULL, NULL, '[]', '560fe59b827e44098812e40147bf2a9c', 'cecadae07f89666a6490b89a65b6d584', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:10:41');
INSERT INTO "public"."zk_entrust_samping" VALUES ('39c2787851184d1ebf9c1411ebfa8493', 'zk1', 's7', '1.0-10.0', '岩石', NULL, '水样', NULL, NULL, NULL, NULL, 0, NULL, NULL, NULL, '[]', '560fe59b827e44098812e40147bf2a9c', '335f3384cf43c2ebb3d0795a47e3e3a7', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:11:13');
INSERT INTO "public"."zk_entrust_samping" VALUES ('ce678b96f1834856bac0e70653a1bf0a', 'zk1', 's4', '4.0-5.0', '黄土状粉质黏土', NULL, '岩样', NULL, NULL, NULL, NULL, 0, NULL, NULL, NULL, '[null,null,true,true,true,true,true,true]', '67c0eaae87fa4ec6ad9f9a6624145634', '80c6beb11d8fa967ace16376579545bf', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:10:31');
INSERT INTO "public"."zk_entrust_samping" VALUES ('ce6702cab02c49ad8d74b2e4c3f72e3b', 'zk1', 's6', '7.0-8.0', '岩石', NULL, '岩样', NULL, NULL, NULL, NULL, 0, NULL, NULL, NULL, '[]', '67c0eaae87fa4ec6ad9f9a6624145634', 'b19f80c54b910ff8f75525981743d0f9', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:11:00');
INSERT INTO "public"."zk_entrust_samping" VALUES ('e9c2abb87c7d4969bf7d19ca424936ef', 'zk1', 's1', '1.0-2.0', '黄土状粉质黏土', NULL, '土样', NULL, NULL, NULL, NULL, 0, NULL, NULL, NULL, '[true,true,true]', '42e22a8b6851499aa85dc7ec9f00a109', '72907967c7a2bd5ce9f497f54fd45d42', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:10:04');
INSERT INTO "public"."zk_entrust_samping" VALUES ('c1e700ae48994bd59aa6fa2ef96ff1a0', 'zk1', 's3', '3.0-4.0', '黄土状粉质黏土', NULL, '土样', NULL, NULL, NULL, NULL, 0, NULL, NULL, NULL, '[null,null,null,"true",true,true]', '42e22a8b6851499aa85dc7ec9f00a109', '4219973063aad895fb06f0eee0cebd15', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:10:19');
INSERT INTO "public"."zk_entrust_samping" VALUES ('90d60a7d59844b4da46de7ae46e98e73', 'zk1', 's10', '24.0-25.0', '填土', NULL, '土样', NULL, NULL, 'admin', '2024/6/26 14:05:25', 1, NULL, NULL, NULL, '[]', '42e22a8b6851499aa85dc7ec9f00a109', 'b20a63d8b5864e99894ea325c4050bc5', NULL, 0, 0, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-26 14:05:25.47', '2024-06-26 13:56:18');

-- ----------------------------
-- Table structure for zk_evaluations
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_evaluations";
CREATE TABLE "public"."zk_evaluations" (
  "id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "role1_results" varchar(255) COLLATE "pg_catalog"."default",
  "role2_results" varchar(255) COLLATE "pg_catalog"."default",
  "role3_results" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_evaluations"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_evaluations"."borehole_id" IS '钻孔id';
COMMENT ON COLUMN "public"."zk_evaluations"."role1_results" IS '评价1';
COMMENT ON COLUMN "public"."zk_evaluations"."role2_results" IS '评价2';
COMMENT ON COLUMN "public"."zk_evaluations"."role3_results" IS '评价3';
COMMENT ON COLUMN "public"."zk_evaluations"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_evaluations"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_evaluations" IS '钻孔评定表';

-- ----------------------------
-- Records of zk_evaluations
-- ----------------------------

-- ----------------------------
-- Table structure for zk_examine
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_examine";
CREATE TABLE "public"."zk_examine" (
  "id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "handle_status" int4,
  "apply_user" varchar(60) COLLATE "pg_catalog"."default",
  "handle_user" varchar(60) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6),
  "description" text COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."zk_examine"."id" IS 'id';
COMMENT ON COLUMN "public"."zk_examine"."borehole_id" IS '关联的钻孔id(不是编号)';
COMMENT ON COLUMN "public"."zk_examine"."handle_status" IS '处理状态（0：未处理 1：通过 2：拒绝）';
COMMENT ON COLUMN "public"."zk_examine"."apply_user" IS '申请人';
COMMENT ON COLUMN "public"."zk_examine"."handle_user" IS '处理人';
COMMENT ON COLUMN "public"."zk_examine"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_examine"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."zk_examine"."description" IS '申请描述';
COMMENT ON TABLE "public"."zk_examine" IS '钻孔审查表';

-- ----------------------------
-- Records of zk_examine
-- ----------------------------

-- ----------------------------
-- Table structure for zk_insitu_test
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_insitu_test";
CREATE TABLE "public"."zk_insitu_test" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "test_type" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "top_depth" numeric(24,2) NOT NULL,
  "bottom_depth" numeric(24,2) NOT NULL,
  "blow_count" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "total_blow_count" int4 NOT NULL,
  "rod_length" numeric(24,2) NOT NULL,
  "image_url" text COLLATE "pg_catalog"."default",
  "characteristic_value" varchar(255) COLLATE "pg_catalog"."default",
  "burst_length" numeric(24,2),
  "standard_penetration_correction_factor" varchar(255) COLLATE "pg_catalog"."default",
  "test_segment_length" numeric(24,2),
  "penetration_depth" varchar(255) COLLATE "pg_catalog"."default",
  "burst_hit" int4,
  "corrected_hit" int4,
  "is_corrected" int4,
  "is_participated" int4,
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_insitu_test"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_insitu_test"."borehole_id" IS '所属钻孔id';
COMMENT ON COLUMN "public"."zk_insitu_test"."test_type" IS '实验类型';
COMMENT ON COLUMN "public"."zk_insitu_test"."top_depth" IS '实验顶深';
COMMENT ON COLUMN "public"."zk_insitu_test"."bottom_depth" IS '底深';
COMMENT ON COLUMN "public"."zk_insitu_test"."blow_count" IS '实验击数';
COMMENT ON COLUMN "public"."zk_insitu_test"."total_blow_count" IS '总击数';
COMMENT ON COLUMN "public"."zk_insitu_test"."rod_length" IS '总杆长';
COMMENT ON COLUMN "public"."zk_insitu_test"."image_url" IS '照片';
COMMENT ON COLUMN "public"."zk_insitu_test"."characteristic_value" IS '特征值-标贯';
COMMENT ON COLUMN "public"."zk_insitu_test"."burst_length" IS '一阵击数的长度-标贯';
COMMENT ON COLUMN "public"."zk_insitu_test"."standard_penetration_correction_factor" IS '标贯修正系数（中间结果）-标贯';
COMMENT ON COLUMN "public"."zk_insitu_test"."test_segment_length" IS '试验段长度-动探';
COMMENT ON COLUMN "public"."zk_insitu_test"."penetration_depth" IS '贯入度-动探';
COMMENT ON COLUMN "public"."zk_insitu_test"."burst_hit" IS '一阵击数-公共';
COMMENT ON COLUMN "public"."zk_insitu_test"."corrected_hit" IS '修正后的击数-公共';
COMMENT ON COLUMN "public"."zk_insitu_test"."is_corrected" IS '修正否-公共';
COMMENT ON COLUMN "public"."zk_insitu_test"."is_participated" IS '参与否-公共';
COMMENT ON COLUMN "public"."zk_insitu_test"."create_time" IS '原位试验添加时间';
COMMENT ON COLUMN "public"."zk_insitu_test"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_insitu_test" IS '原位实验表';

-- ----------------------------
-- Records of zk_insitu_test
-- ----------------------------
INSERT INTO "public"."zk_insitu_test" VALUES ('82', '61702', '标贯', 20.30, 20.75, '5,5,6', 16, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('83', '61702', '标贯', 22.80, 23.25, '4,4,5', 13, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('84', '61702', '标贯', 25.10, 25.55, '4,5,6', 15, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('85', '61702', '标贯', 27.60, 28.05, '3,4,5', 12, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('86', '61612', '标贯', 5.25, 5.70, '1,2,2', 5, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('87', '61612', '标贯', 1.50, 1.95, '1,1,2', 4, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('91', '61612', '标贯', 11.50, 11.95, '10,12,14', 36, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('92', '61612', '标贯', 13.75, 14.20, '12,13,15', 40, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('93', '61612', '标贯', 15.70, 16.15, '16,18,18', 52, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('94', '61612', '标贯', 17.65, 18.10, '17,18,18', 53, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('95', '61532', '标贯', 1.50, 1.95, '17,18,17', 52, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('96', '61532', '标贯', 3.30, 3.75, '18,19,18', 55, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('97', '61532', '标贯', 5.25, 5.70, '17,19,19', 55, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('98', '61532', '标贯', 7.30, 7.75, '19,20,21', 60, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('99', '61532', '标贯', 9.35, 9.80, '21,20,21', 62, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('100', '61532', '标贯', 11.50, 11.95, '20,21,23', 64, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('101', '61532', '标贯', 13.55, 14.00, '17,17,18', 52, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('102', '61532', '标贯', 15.50, 15.95, '20,19,22', 61, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('103', '61532', '标贯', 17.55, 18.00, '16,22,25', 63, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('104', '61532', '标贯', 19.50, 19.95, '11,10,14', 35, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('105', '61708', '标贯', 3.20, 3.65, '2,3,3', 8, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('106', '61708', '标贯', 6.00, 6.45, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('107', '61708', '标贯', 8.50, 8.95, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('108', '61708', '标贯', 10.60, 11.05, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('122', '61708', '标贯', 13.00, 13.45, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('123', '61708', '标贯', 15.60, 16.05, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('124', '61708', '标贯', 18.00, 18.45, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('125', '61708', '标贯', 20.30, 20.75, '1,1,2', 4, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('126', '61708', '标贯', 22.80, 23.25, '2,2,3', 7, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('127', '61664', '标贯', 1.50, 1.95, '1,2,2', 5, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('128', '61664', '标贯', 3.30, 3.75, '2,2,2', 6, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('129', '61664', '标贯', 5.25, 5.70, '5,5,8', 18, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('130', '61664', '标贯', 7.30, 7.75, '5,6,9', 20, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('131', '61664', '标贯', 9.45, 9.90, '10,11,11', 32, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('132', '61664', '标贯', 11.50, 11.95, '10,11,13', 34, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('133', '61664', '标贯', 13.45, 13.90, '11,13,14', 38, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('134', '61664', '标贯', 15.50, 15.95, '10,20,22', 52, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('135', '61664', '标贯', 17.60, 18.05, '15,20,21', 56, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('136', '61716', '标贯', 2.20, 2.65, '2,2,4', 8, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('137', '61716', '标贯', 7.50, 7.95, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('138', '61716', '标贯', 11.30, 11.75, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('139', '61716', '标贯', 16.30, 16.75, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('140', '61716', '标贯', 22.30, 22.75, '3,5,8', 16, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('141', '61717', '标贯', 3.60, 4.05, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('142', '61717', '标贯', 12.40, 12.85, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('143', '61717', '标贯', 20.20, 20.65, '3,6,7', 16, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('144', '61725', '标贯', 3.00, 3.45, '5,5,5', 15, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('145', '61725', '标贯', 5.50, 5.95, '4,4,5', 13, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('146', '61725', '标贯', 8.40, 8.85, '3,3,4', 10, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('147', '61725', '标贯', 14.60, 15.05, '5,5,6', 16, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('148', '61726', '标贯', 4.00, 4.45, '5,5,7', 17, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('149', '61726', '标贯', 7.90, 8.35, '5,6,7', 18, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('150', '61727', '标贯', 4.30, 4.75, '5,5,6', 16, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('151', '61727', '标贯', 6.80, 7.25, '4,5,5', 14, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('152', '61728', '标贯', 4.00, 4.45, '5,5,6', 16, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('153', '61728', '标贯', 6.80, 7.25, '5,6,6', 17, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('154', '61729', '标贯', 3.50, 3.95, '5,5,6', 16, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('155', '61729', '标贯', 6.10, 6.55, '5,6,6', 17, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('156', '61469', '标贯', 4.15, 4.60, '6,3,3', 12, 4.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('157', '61469', '动探-重型', 6.00, 6.45, '5,3,5,4,4,4', 25, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('77', '61702', '标贯', 6.00, 6.45, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('76', '61702', '标贯', 3.20, 3.65, '2,2,3', 7, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('78', '61702', '标贯', 8.50, 8.95, '1,1,1', 3, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('79', '61702', '标贯', 12.00, 12.45, '1,1,2', 4, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('80', '61702', '标贯', 15.60, 16.05, '1,1,2', 4, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('81', '61702', '标贯', 18.00, 18.45, '4,5,6', 15, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('88', '61612', '标贯', 3.30, 3.75, '2,2,2', 6, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('89', '61612', '标贯', 7.30, 7.75, '10,11,11', 32, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('90', '61612', '标贯', 9.45, 9.90, '11,13,13', 37, 0.00, '[]', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_insitu_test" VALUES ('682f8984fe1c30ffb6dd3a6e1eb9a5fc', '17ca00eb56d6410e819895816f30cf7a', '标贯', 1.00, 2.00, '1,1,1', 3, 10.00, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:09:36', '2024-06-25 12:09:36');
INSERT INTO "public"."zk_insitu_test" VALUES ('9192faed7eea326b4b9829eeae42ed55', '17ca00eb56d6410e819895816f30cf7a', '标贯', 2.00, 3.00, '2,1,1', 4, 10.00, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:09:44', '2024-06-25 12:09:44');

-- ----------------------------
-- Table structure for zk_measure
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_measure";
CREATE TABLE "public"."zk_measure" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_code" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "altitude" numeric(24,2) NOT NULL,
  "coordinate_e" numeric(24,9) NOT NULL,
  "coordinate_n" numeric(24,9) NOT NULL,
  "geom" geometry(GEOMETRY),
  "epsg" int4,
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_measure"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_measure"."borehole_id" IS '所属钻孔id';
COMMENT ON COLUMN "public"."zk_measure"."borehole_code" IS '测量钻孔编号';
COMMENT ON COLUMN "public"."zk_measure"."altitude" IS '高程';
COMMENT ON COLUMN "public"."zk_measure"."coordinate_e" IS 'X 坐标东方向';
COMMENT ON COLUMN "public"."zk_measure"."coordinate_n" IS 'Y 坐标北方向 ';
COMMENT ON COLUMN "public"."zk_measure"."geom" IS '地理';
COMMENT ON COLUMN "public"."zk_measure"."epsg" IS 'epsg编号';
COMMENT ON COLUMN "public"."zk_measure"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_measure"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_measure" IS '钻孔测量表';

-- ----------------------------
-- Records of zk_measure
-- ----------------------------
INSERT INTO "public"."zk_measure" VALUES ('394562ff7da94a749c2c1cc02a5baa75', '17ca00eb56d6410e819895816f30cf7a', 'zk1', 20.00, 114.000000000, 30.000000000, '0101000020E61000000000000000805C400000000000003E40', 4326, '2024-06-25 12:07:26', '2024-06-25 12:07:26');
INSERT INTO "public"."zk_measure" VALUES ('2da20d1330de4c29a71dbbfaf4099a93', '61737', 'BP-03', 45.00, 567890.000000000, 2543456.000000000, '0101000020C211000000000000A454214100000000B0674341', 4546, '2024-07-01 11:25:40', '2024-07-01 11:25:40');

-- ----------------------------
-- Table structure for zk_open_hole
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_open_hole";
CREATE TABLE "public"."zk_open_hole" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "rig_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "rig_code" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "rig_captain" varchar(60) COLLATE "pg_catalog"."default",
  "is_deviation" int4 NOT NULL,
  "deviation_azimuth" varchar(60) COLLATE "pg_catalog"."default",
  "deviation_distance" varchar(60) COLLATE "pg_catalog"."default",
  "is_hinder" int4 NOT NULL,
  "barrier_description" varchar(255) COLLATE "pg_catalog"."default",
  "image_url" text COLLATE "pg_catalog"."default",
  "open_hole_user" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_open_hole"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_open_hole"."borehole_id" IS '所属钻孔id';
COMMENT ON COLUMN "public"."zk_open_hole"."rig_id" IS '钻机id';
COMMENT ON COLUMN "public"."zk_open_hole"."rig_code" IS '钻机编号';
COMMENT ON COLUMN "public"."zk_open_hole"."rig_captain" IS '钻机机长';
COMMENT ON COLUMN "public"."zk_open_hole"."is_deviation" IS '钻孔是否偏移;0代表否 1代表是';
COMMENT ON COLUMN "public"."zk_open_hole"."deviation_azimuth" IS '偏移方位';
COMMENT ON COLUMN "public"."zk_open_hole"."deviation_distance" IS '偏移距离';
COMMENT ON COLUMN "public"."zk_open_hole"."is_hinder" IS '是否有地下障碍物;0代表否 1代表是';
COMMENT ON COLUMN "public"."zk_open_hole"."barrier_description" IS '障碍物描述';
COMMENT ON COLUMN "public"."zk_open_hole"."image_url" IS '现场图片';
COMMENT ON COLUMN "public"."zk_open_hole"."open_hole_user" IS '开孔人';
COMMENT ON COLUMN "public"."zk_open_hole"."create_time" IS '开孔时间';
COMMENT ON COLUMN "public"."zk_open_hole"."update_time" IS '修改时间';
COMMENT ON TABLE "public"."zk_open_hole" IS '钻孔开孔表';

-- ----------------------------
-- Records of zk_open_hole
-- ----------------------------
INSERT INTO "public"."zk_open_hole" VALUES ('17414', '61468', '', 'KFS23', NULL, 0, '', '', 0, '', '[]', 'admin', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17415', '61469', '', 'KFS23', NULL, 0, '', '', 0, '', '[]', 'admin', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17426', '61486', '', '1', NULL, 0, '', '', 0, '', '["f7a434f37a7144c.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17431', '61487', '', '1', NULL, 0, '', '', 0, '', '[]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17408', '61483', '', '1', NULL, 0, '', '', 0, '', '["e39cc7681e1945a.jpg","87f6a1a1265745f.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17432', '61521', '', '1', NULL, 0, '', '', 0, '', '["bb3fcc1fcee84f9.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17433', '61522', '', '1', NULL, 0, '', '', 0, '', '["f2c08ecbae5c4b7.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17434', '61599', '', '孙洪光', NULL, 0, '', '', 0, '', '["0e8c8aa050994fa.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17436', '61700', '', 'AQK1', NULL, 0, '', '', 0, '', '["7adcc6e5fa824f1.jpg"]', 'xfl', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17437', '61702', '', 'AQK2', NULL, 0, '', '', 0, '', '[]', 'xfl', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17438', '61703', '', 'AQK2', NULL, 0, '', '', 0, '', '[]', 'xfl', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17439', '61598', '', '黄明金', NULL, 0, '', '', 0, '', '["12f74ae302cb4be.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17441', '61724', '', '黄明金', NULL, 0, '', '', 0, '', '["0b05ea9b7bd8491.jpg","7fdccb40964645a.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17442', '61612', '', '彭春伟', NULL, 0, '', '', 0, '', '["8de568c2956c42e.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17444', '61532', '', '彭春伟', NULL, 0, '', '', 0, '', '["1931eb904804454.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17445', '61526', '', '孙洪光', NULL, 1, '往北', '5', 0, '', '[]', 'hcr', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17447', '61663', '', '黄明金', NULL, 0, '', '', 0, '', '["e2af4a9b39d2464.jpg","a80e6e4729da421.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17459', '61570', '', '陈华隆', NULL, 0, '', '', 0, '', '["356f9ca15918433.jpg","bf67de225dfd478.jpg","130e51e59232472.jpg","92b9e1025e4a43e.jpg","e376fc0df6db426.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17465', '61675', '', '孙洪光', NULL, 0, '', '', 0, '', '["e5f97e58e16740d.jpg","bdf33d74245e449.jpg","be9718bb0c2645d.jpg","5d170d52a1514d0.jpg","cd990f2d196348a.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17473', '61676', '', '黄明金', NULL, 0, '', '', 0, '', '["379049c8291644c.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17474', '61708', '', 'AQK1', NULL, 0, '', '', 0, '', '[]', 'xfl', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17475', '61664', '', '彭春伟', NULL, 0, '', '', 0, '', '["c0578923a0894b2.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17476', '61650', '', '彭春伟', NULL, 0, '', '', 0, '', '["5f08f9e2b3e34a7.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17477', '61691', '', '陈华隆', NULL, 0, '', '', 0, '', '["10f2562ab8f047a.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17479', '61678', '', '孙洪光', NULL, 0, '', '', 0, '', '["5b8d53805b5849d.jpg","92a2922fe89f402.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17480', '61572', '', '黄明金', NULL, 0, '', '', 0, '', '["5ca7cfaa5c4e4ff.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17481', '61716', '', 'AQK1', NULL, 0, '', '', 0, '', '["29e1456feac643b.jpg"]', 'xfl', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17483', '61717', '', 'AQK3', NULL, 0, '', '', 0, '', '[]', 'xfl', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17484', '61636', '', '孙洪光', NULL, 0, '', '', 0, '', '["015510a6d90e491.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17485', '61725', '', '1', NULL, 0, '', '', 0, '', '["7e8a940a3fd8488.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17407', '61467', '', 'KFS23', NULL, 0, '', '0', 0, '', NULL, 'admin', '2024-03-26 05:32:02.287', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17416', '61484', '', '1', NULL, 0, '', '', 0, '', '["4b3adba3e7954f4.jpg","b780ca2e621d4c0.jpg","9ea7ec4afca24ec.jpg","bab0d19185c4432.jpg","893df033cc96416.jpg","38771a24a7d8462.jpg","20b825e07cb345a.jpg","46b32663c64741c.jpg","d59792e2c3b441a.jpg","6aafe6df2bbc457.jpg","cf1a491271134fc.jpg","1ef8079fd7c1400.jpg","a8b102ec514c428.jpg","6298e257a7ec49d.jpg","2c7e664d6304457.jpg","5c0c371cd49f449.jpg","d75fbdd678d44aa.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17452', '61690', '', '彭春伟', NULL, 0, '', '', 0, '', '["3b51d40b76c540e.jpg","9cbc91f067db4c9.jpg","655c6ad245584b6.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17486', '61726', '', '1', NULL, 0, '', '', 0, '', '["bb850ea4a4c64bb.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17487', '61727', '', '1', NULL, 0, '', '', 0, '', '["5aa9f1e3c2d54df.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17488', '61728', '', '1', NULL, 0, '', '', 0, '', '["a8910bb309f9464.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17489', '61729', '', '1', NULL, 0, '', '', 0, '', '["7573423d6a3e490.jpg"]', 'yj', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17490', '61735', '', 'z01', NULL, 0, '', '', 0, '', '["af9d5bf15453472.jpg"]', 'gsw', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17491', '61736', '', '马永民', NULL, 0, '', '', 0, '', '["0aa00dc31ed245a.jpg"]', 'xfl', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17492', '61737', '', '马永民', NULL, 0, '', '', 0, '', '["2774662be2bf4e7.jpg"]', 'xfl', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('17493', '61470', '', 'KFS23', NULL, 0, '', '', 0, '', '[]', 'admin', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_open_hole" VALUES ('baa4e3e8bbbe224006afc91dcde32fc8', '17ca00eb56d6410e819895816f30cf7a', '128276a4f7b9410a911dc79ef3e03c5b', '钻机1', 'jizah', 1, 'dong', '10', 0, NULL, NULL, 'cq', '2024-06-25 12:07:54', '2024-06-25 12:07:54');
INSERT INTO "public"."zk_open_hole" VALUES ('0e1da272cbf9755755610dd23b734c4c', 'QXWHLg0nOgNWZHha8UWmcX3yCydfBxiJ', '128276a4f7b9410a911dc79ef3e03c5b', '钻机1', 'jizah', 0, NULL, NULL, 0, NULL, '["/profile/upload/2024/06/25/17193176798783_20240625201440A018.jpg"]', 'cq', '2024-06-25 20:14:41', '2024-06-25 20:14:41');

-- ----------------------------
-- Table structure for zk_open_hole_extra_attribute
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_open_hole_extra_attribute";
CREATE TABLE "public"."zk_open_hole_extra_attribute" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "type" int2 NOT NULL
)
;
COMMENT ON COLUMN "public"."zk_open_hole_extra_attribute"."id" IS '属性id';
COMMENT ON COLUMN "public"."zk_open_hole_extra_attribute"."name" IS '属性名称';
COMMENT ON COLUMN "public"."zk_open_hole_extra_attribute"."description" IS '属性描述';
COMMENT ON COLUMN "public"."zk_open_hole_extra_attribute"."type" IS '属性类型 1：String  2：Number';
COMMENT ON TABLE "public"."zk_open_hole_extra_attribute" IS '钻孔开孔扩展属性';

-- ----------------------------
-- Records of zk_open_hole_extra_attribute
-- ----------------------------

-- ----------------------------
-- Table structure for zk_open_hole_extra_value
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_open_hole_extra_value";
CREATE TABLE "public"."zk_open_hole_extra_value" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "attribute_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_value" varchar(255) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."zk_open_hole_extra_value"."id" IS '值id';
COMMENT ON COLUMN "public"."zk_open_hole_extra_value"."data_id" IS '数据id';
COMMENT ON COLUMN "public"."zk_open_hole_extra_value"."attribute_id" IS '属性id';
COMMENT ON COLUMN "public"."zk_open_hole_extra_value"."data_value" IS '值';

-- ----------------------------
-- Records of zk_open_hole_extra_value
-- ----------------------------

-- ----------------------------
-- Table structure for zk_round_trip
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_round_trip";
CREATE TABLE "public"."zk_round_trip" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "round_trip_type" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "start_depth" numeric(24,2) NOT NULL,
  "ending_depth" numeric(24,2) NOT NULL,
  "dado_type" varchar(60) COLLATE "pg_catalog"."default",
  "drilling_type" varchar(60) COLLATE "pg_catalog"."default",
  "drilling_description" varchar(255) COLLATE "pg_catalog"."default",
  "drill_pipe_length" numeric(24,2),
  "drill_piper_remain_length" varchar(24) COLLATE "pg_catalog"."default",
  "drilling_tool_type" varchar(24) COLLATE "pg_catalog"."default",
  "drilling_tool_diameter" varchar(24) COLLATE "pg_catalog"."default",
  "drilling_tool_length" numeric(24,2),
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_round_trip"."id" IS '主键';
COMMENT ON COLUMN "public"."zk_round_trip"."borehole_id" IS '所属钻孔id';
COMMENT ON COLUMN "public"."zk_round_trip"."round_trip_type" IS '工作类型';
COMMENT ON COLUMN "public"."zk_round_trip"."start_depth" IS '起始深度';
COMMENT ON COLUMN "public"."zk_round_trip"."ending_depth" IS '终止深度';
COMMENT ON COLUMN "public"."zk_round_trip"."dado_type" IS '护壁方式';
COMMENT ON COLUMN "public"."zk_round_trip"."drilling_type" IS '钻进方式';
COMMENT ON COLUMN "public"."zk_round_trip"."drilling_description" IS '钻进情况记录';
COMMENT ON COLUMN "public"."zk_round_trip"."drill_pipe_length" IS '钻杆长度';
COMMENT ON COLUMN "public"."zk_round_trip"."drill_piper_remain_length" IS '机上余尺';
COMMENT ON COLUMN "public"."zk_round_trip"."drilling_tool_type" IS '钻具类型';
COMMENT ON COLUMN "public"."zk_round_trip"."drilling_tool_diameter" IS '钻具直径，decimal -> varchar 因为可选择输入中带单位';
COMMENT ON COLUMN "public"."zk_round_trip"."drilling_tool_length" IS '钻具长度';
COMMENT ON COLUMN "public"."zk_round_trip"."create_time" IS '回次时间';
COMMENT ON COLUMN "public"."zk_round_trip"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_round_trip" IS '回次记录表';

-- ----------------------------
-- Records of zk_round_trip
-- ----------------------------
INSERT INTO "public"."zk_round_trip" VALUES ('190', '61468', '钻进', 0.00, 15.00, '套管', '回转钻进（水钻）', '', 6.00, '2', '冲筒', '91mm', 1.00, '2024-03-29 07:53:08.635', NULL);
INSERT INTO "public"."zk_round_trip" VALUES ('191', '61526', '钻进', 0.00, 5.80, '泥浆  ', '回转钻进（水钻）', '', 4.40, '2', '复合片', '91mm', 3.40, '2024-04-11 23:56:23.396', NULL);
INSERT INTO "public"."zk_round_trip" VALUES ('acf4e9894e0da3dfd9b8d7acbe53edf2', '17ca00eb56d6410e819895816f30cf7a', '钻进', 0.00, 10.00, '套管', '回转钻进（水钻）', NULL, 10.00, '10', '冲筒', '10', 10.00, '2024-06-25 12:08:14', '2024-06-25 12:08:14');

-- ----------------------------
-- Table structure for zk_sampling
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_sampling";
CREATE TABLE "public"."zk_sampling" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "sampling_type" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "sampling_code" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "top_depth" numeric(24,2) NOT NULL,
  "bottom_depth" numeric(24,2) NOT NULL,
  "soil_sample_type" varchar(60) COLLATE "pg_catalog"."default",
  "water_sample_type" varchar(60) COLLATE "pg_catalog"."default",
  "stratum_name" varchar(255) COLLATE "pg_catalog"."default",
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "sample_rq_code" varchar(60) COLLATE "pg_catalog"."default",
  "sampling_tool" varchar(60) COLLATE "pg_catalog"."default",
  "image_url" text COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_sampling"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_sampling"."borehole_id" IS '所属钻孔id';
COMMENT ON COLUMN "public"."zk_sampling"."sampling_type" IS '取样类型';
COMMENT ON COLUMN "public"."zk_sampling"."sampling_code" IS '取样编号';
COMMENT ON COLUMN "public"."zk_sampling"."top_depth" IS '实验顶深';
COMMENT ON COLUMN "public"."zk_sampling"."bottom_depth" IS '底深';
COMMENT ON COLUMN "public"."zk_sampling"."soil_sample_type" IS '取土类型';
COMMENT ON COLUMN "public"."zk_sampling"."water_sample_type" IS '取水类型';
COMMENT ON COLUMN "public"."zk_sampling"."stratum_name" IS '地层名称';
COMMENT ON COLUMN "public"."zk_sampling"."description" IS '地层描述';
COMMENT ON COLUMN "public"."zk_sampling"."sample_rq_code" IS '样品二维码';
COMMENT ON COLUMN "public"."zk_sampling"."sampling_tool" IS '取样工具';
COMMENT ON COLUMN "public"."zk_sampling"."image_url" IS '取样照片';
COMMENT ON COLUMN "public"."zk_sampling"."create_time" IS '取样时间';
COMMENT ON COLUMN "public"."zk_sampling"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_sampling" IS '取样记录表';

-- ----------------------------
-- Records of zk_sampling
-- ----------------------------
INSERT INTO "public"."zk_sampling" VALUES ('77', '61468', '土样', '12', 3.00, 3.40, '原状样', '', '冲填土', '', '', '厚壁取土器', '[]', '2024-03-29 08:13:03.837', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('79', '61702', '土样', 'T2', 5.80, 6.00, '原状样', '', '淤泥', '', '', '', '[]', '2024-04-10 08:35:45.59', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('80', '61702', '土样', 'T3', 10.40, 10.60, '原状样', '', '淤泥', '', '', '', '[]', '2024-04-10 08:36:25.766', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('81', '61702', '土样', 'T4', 15.40, 15.60, '原状样', '', '淤泥', '', '', '', '[]', '2024-04-10 08:36:48.969', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('82', '61702', '土样', 'T5', 17.80, 18.00, '原状样', '', '粉质黏土', '', '', '', '[]', '2024-04-10 08:37:08.624', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('83', '61702', '土样', 'T6', 20.00, 20.20, '原状样', '', '粉质黏土', '', '', '', '[]', '2024-04-10 08:37:35.912', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('84', '61702', '土样', 'T7', 22.60, 22.80, '原状样', '', '粉细砂', '', '', '', '[]', '2024-04-10 08:38:07.836', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('85', '61702', '土样', 'T8', 27.40, 27.60, '原状样', '', '粉质黏土', '', '', '', '[]', '2024-04-10 08:38:30.225', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('78', '61702', '土样', 'T1', 3.00, 3.20, '原状样', '', '粉质黏土', '', '', '', '[]', '2024-04-10 16:35:12', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('86', '61532', '岩样', '1', 6.80, 7.00, '', '', '变质粉砂岩', '', '', '', '[]', '2024-04-11 16:02:07.184', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('87', '61532', '岩样', '2', 18.70, 18.90, '', '', '变质粉砂岩', '', '', '', '[]', '2024-04-11 16:02:19.177', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('88', '61708', '岩样', 'y1', 44.00, 44.30, '', '', '石灰岩', '', '', '', '[]', '2024-04-12 07:35:33.147', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('89', '61716', '土样', '1', 2.00, 2.20, '', '', '素填土', '', '', '', '[]', '2024-04-13 08:38:24.907', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('90', '61716', '土样', '2', 7.30, 7.50, '', '', '淤泥', '', '', '', '[]', '2024-04-13 08:38:54.94', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('91', '61716', '土样', '3', 22.10, 22.31, '', '', '粉质黏土', '', '', '', '[]', '2024-04-13 08:41:34.677', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('92', '61716', '岩样', 'y1', 51.00, 51.30, '', '', '微风化灰岩', '', '', '', '[]', '2024-04-13 08:43:20.953', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('93', '61725', '土样', '1', 0.70, 0.90, '', '', '素填土', '', '', '', '[]', '2024-04-22 03:08:50.114', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('94', '61725', '土样', '2', 2.70, 2.90, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:09:07.373', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('95', '61725', '土样', '3', 5.20, 5.40, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:09:17.814', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('96', '61725', '土样', '4', 8.10, 8.30, '', '', '中粗砂', '', '', '', '[]', '2024-04-22 03:09:34.661', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('97', '61725', '土样', '5', 10.60, 10.80, '', '', '中粗砂', '', '', '', '[]', '2024-04-22 03:09:47.827', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('98', '61725', '土样', '6', 14.30, 14.50, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:10:03.159', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('99', '61726', '土样', '1', 0.80, 1.00, '', '', '素填土', '', '', '', '[]', '2024-04-22 03:16:37.479', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('100', '61726', '土样', '2', 1.20, 1.40, '', '', '素填土', '', '', '', '[]', '2024-04-22 03:16:49.801', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('101', '61726', '土样', '3', 3.70, 3.90, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 11:16:59', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('102', '61726', '土样', '4', 7.60, 7.80, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:17:18.87', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('103', '61727', '土样', '1', 0.20, 0.40, '', '', '', '', '', '', '[]', '2024-04-22 03:22:16.707', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('104', '61727', '土样', '2', 4.00, 4.20, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:22:26.336', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('105', '61727', '土样', '3', 6.50, 6.70, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:22:37.096', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('106', '61728', '土样', '1', 0.30, 0.50, '', '', '素填土', '', '', '', '[]', '2024-04-22 03:29:37.941', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('107', '61728', '土样', '2', 3.70, 3.90, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:29:48.135', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('108', '61728', '土样', '3', 6.50, 6.70, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:29:57.969', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('109', '61729', '土样', '1', 0.20, 0.40, '', '', '素填土', '', '', '', '[]', '2024-04-22 03:33:38.028', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('110', '61729', '土样', '2', 3.20, 3.40, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 03:33:49.128', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('111', '61729', '土样', '3', 5.80, 6.00, '', '', '粉质黏土', '', '', '', '[]', '2024-04-22 11:33:59', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('112', '61469', '土样', 'zk01-01', 3.00, 3.50, '原状样', '', '杂填土', '', '', '敞口薄壁取土器', '[]', '2024-04-28 07:21:28.061', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('113', '61470', '土样', '01', 2.00, 2.20, '原状样', '', '杂填土', '', 'B678l1', '敞口薄壁取土器', '[]', '2024-05-17 05:09:14.981', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('114', '61470', '土样', '02', 4.00, 4.20, '扰动样', '', '泥炭', '', '57g5Xb', '敞口薄壁取土器', '[]', '2024-05-17 05:09:42.441', NULL);
INSERT INTO "public"."zk_sampling" VALUES ('72907967c7a2bd5ce9f497f54fd45d42', '17ca00eb56d6410e819895816f30cf7a', '土样', 's1', 1.00, 2.00, '原状土样', NULL, '黄土状粉质黏土', NULL, NULL, NULL, NULL, '2024-06-25 12:10:04', '2024-06-25 12:10:04');
INSERT INTO "public"."zk_sampling" VALUES ('4219973063aad895fb06f0eee0cebd15', '17ca00eb56d6410e819895816f30cf7a', '土样', 's3', 3.00, 4.00, '砂样', NULL, '黄土状粉质黏土', NULL, NULL, NULL, NULL, '2024-06-25 12:10:19', '2024-06-25 12:10:19');
INSERT INTO "public"."zk_sampling" VALUES ('80c6beb11d8fa967ace16376579545bf', '17ca00eb56d6410e819895816f30cf7a', '岩样', 's4', 4.00, 5.00, NULL, NULL, '黄土状粉质黏土', NULL, NULL, NULL, NULL, '2024-06-25 12:10:31', '2024-06-25 12:10:31');
INSERT INTO "public"."zk_sampling" VALUES ('cecadae07f89666a6490b89a65b6d584', '17ca00eb56d6410e819895816f30cf7a', '水样', 's5', 1.00, 5.00, NULL, '地表水', '黄土状粉质黏土', NULL, NULL, NULL, NULL, '2024-06-25 12:10:41', '2024-06-25 12:10:41');
INSERT INTO "public"."zk_sampling" VALUES ('b19f80c54b910ff8f75525981743d0f9', '17ca00eb56d6410e819895816f30cf7a', '岩样', 's6', 7.00, 8.00, NULL, NULL, '岩石', NULL, NULL, NULL, NULL, '2024-06-25 12:11:00', '2024-06-25 12:11:00');
INSERT INTO "public"."zk_sampling" VALUES ('335f3384cf43c2ebb3d0795a47e3e3a7', '17ca00eb56d6410e819895816f30cf7a', '水样', 's7', 1.00, 10.00, NULL, '钻孔水', '岩石', NULL, NULL, NULL, NULL, '2024-06-25 12:11:13', '2024-06-25 12:11:13');
INSERT INTO "public"."zk_sampling" VALUES ('b20a63d8b5864e99894ea325c4050bc5', '17ca00eb56d6410e819895816f30cf7a', '土样', 's10', 24.00, 25.00, '原状土样', '', '填土', NULL, 'ZO1W4X', NULL, NULL, '2024-06-26 13:56:18', '2024-06-26 13:56:18');

-- ----------------------------
-- Table structure for zk_static_exploration
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_static_exploration";
CREATE TABLE "public"."zk_static_exploration" (
  "id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "test_type" varchar(60) COLLATE "pg_catalog"."default",
  "degree_depth" numeric(24,2),
  "file_type" varchar(60) COLLATE "pg_catalog"."default",
  "pusher_resistance" varchar(255) COLLATE "pg_catalog"."default",
  "sidewall_friction" varchar(255) COLLATE "pg_catalog"."default",
  "penetration_resistance" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_static_exploration"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_static_exploration"."borehole_id" IS '所属开孔钻孔id';
COMMENT ON COLUMN "public"."zk_static_exploration"."test_type" IS '实验类型';
COMMENT ON COLUMN "public"."zk_static_exploration"."degree_depth" IS '单位深度';
COMMENT ON COLUMN "public"."zk_static_exploration"."file_type" IS '文件类型';
COMMENT ON COLUMN "public"."zk_static_exploration"."pusher_resistance" IS '推头阻力';
COMMENT ON COLUMN "public"."zk_static_exploration"."sidewall_friction" IS '侧壁摩阻力';
COMMENT ON COLUMN "public"."zk_static_exploration"."penetration_resistance" IS '比贯入阻力';
COMMENT ON COLUMN "public"."zk_static_exploration"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_static_exploration"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_static_exploration" IS '静探数据';

-- ----------------------------
-- Records of zk_static_exploration
-- ----------------------------

-- ----------------------------
-- Table structure for zk_stratum_description
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_stratum_description";
CREATE TABLE "public"."zk_stratum_description" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "standard_stratum_id" varchar(32) COLLATE "pg_catalog"."default",
  "stratum_code" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "stratum_type" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "stratum_name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "stratum_top_depth" numeric(24,2) NOT NULL,
  "stratum_bottom_depth" numeric(24,2) NOT NULL,
  "stratum_color" varchar(60) COLLATE "pg_catalog"."default",
  "stratum_status" varchar(255) COLLATE "pg_catalog"."default",
  "stratum_humidity" varchar(60) COLLATE "pg_catalog"."default",
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "stratum_is_change" int4 NOT NULL,
  "weathering_degree" varchar(255) COLLATE "pg_catalog"."default",
  "completeness" varchar(255) COLLATE "pg_catalog"."default",
  "hardness" varchar(255) COLLATE "pg_catalog"."default",
  "rock_rqd" varchar(255) COLLATE "pg_catalog"."default",
  "recovery_ratio" varchar(255) COLLATE "pg_catalog"."default",
  "filling_status" varchar(255) COLLATE "pg_catalog"."default",
  "filler_description" varchar(255) COLLATE "pg_catalog"."default",
  "filler_name" varchar(255) COLLATE "pg_catalog"."default",
  "image_url" text COLLATE "pg_catalog"."default",
  "geological_era" varchar(255) COLLATE "pg_catalog"."default",
  "geological_origin" varchar(255) COLLATE "pg_catalog"."default",
  "density" varchar(255) COLLATE "pg_catalog"."default",
  "plasticity" varchar(255) COLLATE "pg_catalog"."default",
  "roundness" varchar(255) COLLATE "pg_catalog"."default",
  "uniformity" varchar(255) COLLATE "pg_catalog"."default",
  "layer_dip_direction" varchar(255) COLLATE "pg_catalog"."default",
  "layer_dip_angle" varchar(255) COLLATE "pg_catalog"."default",
  "mineral_composition" varchar(255) COLLATE "pg_catalog"."default",
  "structural_formation" varchar(255) COLLATE "pg_catalog"."default",
  "inclusions" varchar(255) COLLATE "pg_catalog"."default",
  "odor" varchar(255) COLLATE "pg_catalog"."default",
  "degree_of_fragmentation" varchar(255) COLLATE "pg_catalog"."default",
  "joint_development" varchar(255) COLLATE "pg_catalog"."default",
  "joint_spacing" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_stratum_description"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_stratum_description"."borehole_id" IS '所属钻孔id';
COMMENT ON COLUMN "public"."zk_stratum_description"."standard_stratum_id" IS '标准层id 强关联时 需要根据这个id来同步更新';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_code" IS '地层编号';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_type" IS '地层类型';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_name" IS '地层（土层岩层空洞覆盖物）名称';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_top_depth" IS '层底（土层岩层空洞覆盖物）顶深';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_bottom_depth" IS '层底（土层岩层空洞覆盖物）深度';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_color" IS '颜色';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_status" IS '状态';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_humidity" IS '湿度';
COMMENT ON COLUMN "public"."zk_stratum_description"."description" IS '描述';
COMMENT ON COLUMN "public"."zk_stratum_description"."stratum_is_change" IS '是否变层;1代表是 0 代表否';
COMMENT ON COLUMN "public"."zk_stratum_description"."weathering_degree" IS '风化程度';
COMMENT ON COLUMN "public"."zk_stratum_description"."completeness" IS '完整程度';
COMMENT ON COLUMN "public"."zk_stratum_description"."hardness" IS '坚硬程度';
COMMENT ON COLUMN "public"."zk_stratum_description"."rock_rqd" IS 'RQD';
COMMENT ON COLUMN "public"."zk_stratum_description"."recovery_ratio" IS '岩心采取率';
COMMENT ON COLUMN "public"."zk_stratum_description"."filling_status" IS '填充物状态';
COMMENT ON COLUMN "public"."zk_stratum_description"."filler_description" IS '填充物描述';
COMMENT ON COLUMN "public"."zk_stratum_description"."filler_name" IS '填充物名称';
COMMENT ON COLUMN "public"."zk_stratum_description"."image_url" IS '地层描述照片';
COMMENT ON COLUMN "public"."zk_stratum_description"."geological_era" IS '地质时代';
COMMENT ON COLUMN "public"."zk_stratum_description"."geological_origin" IS '地质成因';
COMMENT ON COLUMN "public"."zk_stratum_description"."density" IS '密实度';
COMMENT ON COLUMN "public"."zk_stratum_description"."plasticity" IS '可塑性';
COMMENT ON COLUMN "public"."zk_stratum_description"."roundness" IS '浑圆度';
COMMENT ON COLUMN "public"."zk_stratum_description"."uniformity" IS '均匀性';
COMMENT ON COLUMN "public"."zk_stratum_description"."layer_dip_direction" IS '岩层倾向';
COMMENT ON COLUMN "public"."zk_stratum_description"."layer_dip_angle" IS '岩层倾角';
COMMENT ON COLUMN "public"."zk_stratum_description"."mineral_composition" IS '矿物成分';
COMMENT ON COLUMN "public"."zk_stratum_description"."structural_formation" IS '结构构造';
COMMENT ON COLUMN "public"."zk_stratum_description"."inclusions" IS '包含物 ';
COMMENT ON COLUMN "public"."zk_stratum_description"."odor" IS '气味';
COMMENT ON COLUMN "public"."zk_stratum_description"."degree_of_fragmentation" IS '破碎程度';
COMMENT ON COLUMN "public"."zk_stratum_description"."joint_development" IS '节理发育';
COMMENT ON COLUMN "public"."zk_stratum_description"."joint_spacing" IS '节理间距';
COMMENT ON COLUMN "public"."zk_stratum_description"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_stratum_description"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_stratum_description" IS '地层描述';

-- ----------------------------
-- Records of zk_stratum_description
-- ----------------------------
INSERT INTO "public"."zk_stratum_description" VALUES ('380051', '61598', '', '1-0-0', '土层', '素填土', 0.00, 0.90, '褐黄~棕红', '松散', '稍湿', '褐黄、褐红、棕红等，以填粘性土，强风化岩块为主，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380072', '61690', '', '5-2-0', '岩层', '变质粉砂岩', 18.30, 25.20, '褐黄~褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状～碎块状，呈土状及半岩半土状岩层遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380099', '61664', '', '4-2-0', '岩层', '变质粉砂岩', 8.30, 15.50, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低，局部夹强风化薄层。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380110', '61691', '', '1-0-0', '土层', '素填土', 0.00, 5.50, '褐黄~褐红', '松散', '稍湿', '以填碎石、粘性土为主，碎石含量约70%，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '["e15d1c3ad5a8414.jpg"]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380125', '61716', '', '7-0-0', '岩层', '石灰岩', 24.50, 27.40, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－20cm，岩质较硬，发育方解石细脉，RQD为80%', 0, '微风化', '较完整', '坚硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380033', '61468', '', '--', '土层', '冲填土', 3.00, 4.00, '', '', '', '', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380031', '61468', '', '--', '土层', '1', 0.00, 3.00, '深灰', '中密', '很湿', '', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380059', '61532', '', '4-2-0', '岩层', '变质粉砂岩', 18.00, 21.45, '褐黄~灰褐', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380034', '61469', '', '1-1-0', '土层', '杂填土', 0.00, 5.00, '杂色', NULL, '湿', '主要由混凝土碎块，砖渣，生活垃圾混合粘性土组成', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380035', '61487', '', '1--', '土层', '填土', 0.00, 0.50, '褐', '松散', '湿', '主要由粘性土组成，顶部20cm为砼路面。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380036', '61483', '', '1-1-0', '土层', '杂填土', 0.00, 9.00, '褐黄~灰褐', NULL, '稍湿', '主要由粘性土、砂土、碎石、建筑垃圾等组成，硬物含量约为', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380038', '61702', '', '2-3-0', '土层', '粉质黏土', 2.80, 4.00, '褐黄', '可塑', '湿', '主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380037', '61702', '', '1-2-0', '土层', '素填土', 0.00, 2.80, '褐黄', '松散', '湿', '主要由粘性土回填', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380039', '61702', '', '2-1-0', '土层', '淤泥', 4.00, 16.10, '褐黄', '流塑', '饱和', '具有腥臭味，含有机质', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380040', '61702', '', '2-3-0', '土层', '粉质黏土', 16.10, 21.90, '褐黄', '可塑', '湿', '主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380041', '61702', '', '2-4-0', '土层', '粉细砂', 21.90, 25.80, '褐黄~灰黄', NULL, '饱和', '级配良好，主要成份为石英颗粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380046', '61702', '', '6-0-0', '岩层', '石灰岩', 30.20, 30.70, '灰黑', NULL, '湿', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，岩质较硬', 0, '中风化', '较破碎', '较硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380048', '61702', '', '6-0-0', '岩层', '石灰岩', 33.40, 34.20, '灰黑', NULL, '湿', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，溶蚀半边状，岩质较硬', 0, '中风化', '较破碎', '较硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380049', '61702', '', '0-0-0', '空洞', '溶洞-半填充', 34.20, 39.40, '褐黄', NULL, '湿', '全漏水', 0, '全风化', '', '软岩', '', '', '', '软塑状粘土', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380050', '61702', '', '7-0-0', '岩层', '石灰岩', 39.40, 46.88, '灰黑', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－30cm，岩质较硬，发育方解石细脉，RQD为92%', 0, '微风化', '较完整', '坚硬岩', '', '95', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380042', '61702', '', '2-3-0', '土层', '粉质黏土', 25.80, 28.40, '褐黄', '可塑', '湿', '主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380043', '61702', '', '6-0-0', '岩层', '石灰岩', 28.40, 29.40, '灰黑', NULL, '湿', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，岩质较硬', 0, '中风化', '较破碎', '较硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380044', '61702', '', '0-0-0', '空洞', '溶洞-半填充', 29.40, 30.20, '褐黄', NULL, '湿', '全漏水', 0, '全风化', '', '软岩', '', '', '', '软塑粘土', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380047', '61702', '', '0-0-0', '空洞', '溶洞-半填充', 30.70, 33.40, '褐黄', NULL, '湿', '全漏水', 0, '全风化', '', '软岩', '', '', '', '软塑状粘土', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380052', '61724', '', '1-0-0', '土层', '素填土', 0.00, 1.20, '褐黄~棕红', '稍密', '稍湿', '以填粘性土为主，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380053', '61612', '', '1-0-0', '土层', '素填土', 0.00, 6.10, '棕红', '松散', '稍湿', '以填粘性土为主，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380054', '61612', '', '4-2-0', '岩层', '变质粉砂岩', 6.10, 10.20, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, NULL, '全风化', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380056', '61612', '', '4-2-0', '岩层', '变质粉砂岩', 11.00, 14.70, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, NULL, '全风化', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380057', '61612', '', '5-2-0', '岩层', '变质粉砂岩', 14.70, 21.80, '褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状，遇水易软化。', 0, NULL, '强风化', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380055', '61612', '', '5-2-0', '岩层', '变质粉砂岩', 10.20, 11.00, '褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯呈半岩半土状，遇水易软化。', 0, NULL, '强风化', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380058', '61532', '', '5-2-0', '岩层', '变质粉砂岩', 0.00, 18.00, '褐黄~褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状～碎块状，呈土状及半岩半土状岩层遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380060', '61526', '', '1--', '土层', '素填土', 0.00, 3.00, '褐黄', '松散', '稍湿', '', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380061', '61663', '', '1-0-0', '土层', '素填土', 0.00, 4.00, '褐红~褐黄', '松散', '稍湿', '以填粘性土为主，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380062', '61663', '', '3-2-1', '土层', '粉质黏土', 4.00, 8.00, '褐黄~灰黄', '可塑', '湿', '以粉粘粒为主，含较多粉细砂，湿，可塑，为变质粉砂岩风化残积土，遇水易软化。', 0, '残积土', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380063', '61663', '', '4-2-0', '岩层', '变质粉砂岩', 8.00, 23.40, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。风化不均匀，局部夹强风化薄层', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380069', '61663', '', '5-2-0', '岩层', '变质粉砂岩', 23.40, 30.20, '褐黄~灰褐', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状～碎块状，呈土状及半岩半土状岩层遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380070', '61690', '', '1-0-0', '土层', '素填土', 0.00, 0.50, '褐红', NULL, '稍湿', '以填粘性土为主，含少量碎石，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380071', '61690', '', '4-2-0', '岩层', '变质粉砂岩', 0.50, 18.30, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380073', '61675', '', '1-0-0', '土层', '素填土', 0.00, 3.30, '褐红', '松散', '稍湿', '以填粘性土为主，含少量碎石，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380074', '61675', '', '2-1-0', '土层', '黏质粉土', 3.30, 4.50, '褐黄', NULL, '湿', '以粉粘粒为主，含较多粉细砂，湿，可塑。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380075', '61675', '', '4-2-0', '岩层', '变质粉砂岩', 4.50, 27.20, '褐黄', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380076', '61675', '', '5-2-0', '岩层', '变质粉砂岩', 27.20, 33.70, '褐黄', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状，遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380078', '61676', '', '1-0-0', '土层', '素填土', 0.00, 5.00, '褐黄~褐红', '松散', '稍湿', '以填粘性土为主，含少量碎石，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380079', '61676', '', '4-2-0', '岩层', '变质粉砂岩', 5.00, 23.20, '褐黄', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380080', '61676', '', '5-2-0', '岩层', '变质粉砂岩', 23.20, 30.15, '褐黄', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状～碎块状，呈土状及半岩半土状岩层遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380081', '61708', '', '1-2-0', '土层', '素填土', 0.00, 3.80, '褐黄', NULL, '稍湿', '褐黄色，松散-稍密，主要成份为粘土，上部0.2m为砼', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380082', '61708', '', '2-3-0', '土层', '粉质黏土', 3.80, 5.50, '褐黄', '可塑', '湿', '褐黄色，可塑，粘性一般，主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380083', '61708', '', '2-1-0', '土层', '淤泥', 5.50, 21.20, '灰黑', '流塑', '饱和', '灰黑色，饱和，流塑，具有腥臭味，含有机质', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380084', '61708', '', '2-3-0', '土层', '粉质黏土', 21.20, 24.70, '褐黄', '可塑', '湿', '褐黄色，粘性一般，主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380085', '61708', '', '6-0-0', '岩层', '石灰岩', 24.70, 25.10, '灰黑', NULL, '湿', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，岩质较硬，少量柱状', 0, '中风化', '较破碎', '较硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380086', '61708', '', '0-0-0', '空洞', '溶洞-半填充', 25.10, 28.70, '褐黄', NULL, '湿', '', 0, '全风化', '', '软岩', '', '', '', '半充填软塑状粘土', '黏土', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380087', '61708', '', '7-0-0', '岩层', '石灰岩', 28.70, 29.90, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－35cm，岩质较硬，发育方解石细脉，RQD为80%', 0, '微风化', '较完整', '坚硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380088', '61708', '', '0-0-0', '空洞', '溶洞-半填充', 29.90, 31.40, '褐黄', NULL, '湿', '半充填软塑状粘土', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380089', '61708', '', '7-0-0', '岩层', '石灰岩', 31.40, 35.40, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－80cm，岩质较硬，发育方解石细脉，RQD为92%', 0, '微风化', '较完整', '坚硬岩', '', '95', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380090', '61708', '', '0-0-0', '空洞', '溶洞-半填充', 35.40, 38.20, '褐黄', NULL, '湿', '半充填软塑状粘土', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380091', '61708', '', '6-0-0', '岩层', '石灰岩', 38.20, 38.70, '灰黑', NULL, '湿', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，岩质较硬', 0, '中风化', '较破碎', '较硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380092', '61708', '', '0-0-0', '空洞', '溶洞-半填充', 38.70, 41.10, '褐黄', NULL, '湿', '半充填软塑状粘土，全漏水', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380093', '61708', '', '6-0-0', '岩层', '石灰岩', 41.10, 41.50, '灰黑', NULL, '湿', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，岩质较硬，少量短柱状，RQD为：50%', 0, '中风化', '较破碎', '较硬岩', '', '89', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380094', '61708', '', '0-0-0', '空洞', '溶洞-半填充', 41.50, 42.40, '褐黄', NULL, '湿', '半充填软塑状粘土，半漏水', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380095', '61708', '', '7-0-0', '岩层', '石灰岩', 42.40, 51.28, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－80cm，岩质较硬，发育方解石细脉，RQD为92%', 0, '微风化', '较完整', '坚硬岩', '', '95', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380096', '61664', '', '1-0-0', '土层', '素填土', 0.00, 3.20, '褐红', '松散', '稍湿', '以填粘性土为主，含少量碎石，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380097', '61664', '', '2-1-0', '土层', '黏质粉土', 3.20, 4.40, '褐黄', '可塑', '湿', '以粉粘粒为主，含较多粉细砂', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380098', '61664', '', '3-2-2', '土层', '粉质黏土', 4.40, 8.30, '褐黄~褐红', '硬塑', '稍湿', '以粉粘粒为主，含较多粉细砂，为变质粉砂岩风化残积土，遇水易软化。', 0, '残积土', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380101', '61664', '', '5-2-0', '岩层', '变质粉砂岩', 15.50, 19.50, '褐黄~褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状～碎块状，呈土状及半岩半土状岩层遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380102', '61664', '', '4-2-0', '岩层', '变质粉砂岩', 19.50, 20.40, '褐黄', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380103', '61664', '', '5-2-0', '岩层', '变质粉砂岩', 20.40, 24.00, '褐黄', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状，遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380104', '61664', '', '4-2-0', '岩层', '变质粉砂岩', 24.00, 26.30, '褐黄', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380135', '61700', '', '2-3-0', '土层', '粉质黏土', 2.80, 3.90, '褐黄', NULL, '湿', '褐黄色，可塑，粘性一般，主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380111', '61691', '', '3-2-2', '土层', '粉质黏土', 5.50, 7.00, '褐红', '硬塑', '稍湿', '以粉粘粒为主，含较多粉细砂，硬塑，为变质粉砂岩风化残积土，遇水易软化。', 0, '残积土', '', '', '', '', '', '', '', '["a5f10aee64f1435.jpg"]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380112', '61691', '', '4-2-0', '岩层', '变质粉砂岩', 7.00, 26.60, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，局部夹强风化岩，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '80', '', '', '', '["5bb3a512f5404df.jpg"]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380129', '61716', '', '7-0-0', '岩层', '石灰岩', 35.80, 40.10, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－50cm，岩质较硬，发育方解石细脉，RQD为92%', 0, '微风化', '较完整', '坚硬岩', '', '95', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380113', '61678', '', '1-0-0', '土层', '素填土', 0.00, 3.30, '褐黄~褐红~褐红', '松散', '稍湿', '以填粘性土为主，含少量碎石，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '["446a098d784a4e4.jpg","bf0281f69ba74e4.jpg"]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380114', '61678', '', '3-2-2', '土层', '粉质黏土', 3.30, 5.00, '灰白~褐红', '硬塑', '湿', '以粉粘粒为主，含较多粉细砂，硬塑，为变质粉砂岩风化残积土，遇水易软化。', 0, '残积土', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380115', '61678', '', '4-2-0', '岩层', '变质粉砂岩', 5.00, 19.00, '褐黄', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，局部夹强风化岩，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '85', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380116', '61678', '', '5-2-0', '岩层', '变质粉砂岩', 19.00, 25.25, '褐黄~褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土，遇水易软化。', 0, '强风化', '', NULL, '', '80', '', '', '', '["bd59da2e6ab746c.jpg"]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380117', '61572', '', '1-0-0', '土层', '素填土', 0.00, 2.80, '褐红', '松散', '稍湿', '以填粘性土为主，含少量碎石，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '["c4165a5337f3452.jpg"]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380118', '61572', '', '3-2-1', '土层', '粉质黏土', 2.80, 8.50, '浅黄', '可塑', '湿', '以粉粘粒为主，含较多粉细砂，湿，可塑，局部硬塑，为变质粉砂岩风化残积土，遇水易软化。', 0, '残积土', '', '', '', '', '', '', '', '["c36ec2c804c8477.jpg"]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380119', '61572', '', '4-2-0', '岩层', '变质粉砂岩', 8.50, 19.00, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，局部夹强风化岩，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '86', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380120', '61572', '', '5-2-0', '岩层', '变质粉砂岩', 19.00, 28.10, '褐黄', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状，遇水易软化。', 0, '强风化', '', NULL, '', '78', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380121', '61716', '', '1-2-0', '土层', '素填土', 0.00, 3.00, '褐黄', NULL, '稍湿', '褐黄色，松散-稍密，主要成份为粘土', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380122', '61716', '', '2-3-0', '土层', '粉质黏土', 3.00, 4.30, '褐黄', NULL, '湿', '褐黄色，可塑，粘性一般，主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380123', '61716', '', '2-1-0', '土层', '淤泥', 4.30, 20.80, '灰黑', NULL, '饱和', '深灰色，饱和，流塑，具有腥臭味，含有机质', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380124', '61716', '', '2-3-0', '土层', '粉质黏土', 20.80, 24.50, '褐黄', NULL, '湿', '褐黄色，可塑，粘性一般，主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380126', '61716', '', '0-0-0', '空洞', '溶洞-半填充', 27.40, 31.00, '褐黄', NULL, '湿', '全充填软塑状粘土', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380127', '61716', '', '7-0-0', '岩层', '石灰岩', 31.00, 31.40, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－25cm，岩质较硬，发育方解石细脉，RQD为85%', 0, '微风化', '较完整', '坚硬岩', '', '95', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380128', '61716', '', '0-0-0', '空洞', '溶洞-半填充', 31.40, 35.80, '褐黄', NULL, '湿', '半充填软塑状粘土', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380130', '61716', '', '0-0-0', '空洞', '溶洞-半填充', 40.10, 45.30, '褐黄', NULL, '湿', '半充填软塑状粘土，半漏水', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380131', '61716', '', '6-0-0', '岩层', '石灰岩', 45.30, 45.50, '灰黑', NULL, '湿', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，少量柱状，岩质较硬，RQD为：65%', 0, '中风化', '较破碎', '较硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380132', '61716', '', '0-0-0', '空洞', '溶洞-半填充', 45.50, 54.80, '褐黄', NULL, '湿', '半充填软塑状粘土，全漏水', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380133', '61716', '', '7-0-0', '岩层', '石灰岩', 54.80, 64.19, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－60cm，岩质较硬，发育方解石细脉，RQD为92%', 0, '微风化', '较完整', '坚硬岩', '', '95', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380134', '61700', '', '1-2-0', '土层', '素填土', 0.00, 2.80, '褐黄', NULL, '稍湿', '褐黄色，稍压实，主要成份为粘土回填', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380136', '61700', '', '2-1-0', '土层', '淤泥', 3.90, 17.50, '灰黑', NULL, '饱和', '灰黑色，饱和，流塑，具有腥臭味，含有机质', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380137', '61700', '', '2-2-0', '土层', '粉质黏土', 17.50, 19.50, '褐黄', NULL, '湿', '褐灰色，软塑，粘性一般，主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380138', '61700', '', '2-4-0', '土层', '粉细砂', 19.50, 23.40, '褐黄~灰黄', NULL, '饱和', '灰黄色，饱和，稍密，级配良好，主要成份为石英颗粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380139', '61700', '', '2-3-0', '土层', '粉质黏土', 23.40, 24.80, '褐黄', NULL, '湿', '褐黄色，可塑，粘性一般，主要成份为粉粒、粘粒', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380140', '61700', '', '7-0-0', '岩层', '石灰岩', 24.80, 25.50, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－40cm，岩质较硬，发育方解石细脉，RQD为85%', 0, '微风化', '较完整', '坚硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380141', '61700', '', '0-0-0', '空洞', '溶洞-半填充', 25.50, 26.40, '褐黄', NULL, '湿', '半充填软塑状粘土', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380142', '61700', '', '7-0-0', '岩层', '石灰岩', 26.40, 30.10, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－35cm，岩质较硬，发育方解石细脉，RQD为80%', 0, '微风化', '较完整', '坚硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380143', '61700', '', '0-0-0', '空洞', '溶洞-半填充', 30.10, 30.70, '褐黄', NULL, '湿', '半充填软塑状粘土', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380144', '61700', '', '7-0-0', '岩层', '石灰岩', 30.70, 35.10, '', NULL, '', '青灰色，隐晶质结构，层状构造，裂隙较发育，岩芯呈柱状，节长8－50cm，岩质较硬，发育方解石细脉，RQD为84%。', 0, '微风化', '较完整', '坚硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380145', '61700', '', '0-0-0', '空洞', '溶洞-半填充', 35.10, 43.50, '褐黄', NULL, '湿', '半充填软塑状粘土，全漏水', 0, '全风化', '', '软岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('380146', '61700', '', '6-0-0', '岩层', '石灰岩', 43.50, 44.30, '灰黑', NULL, '湿', '青灰色，隐晶质结构，块状构造，岩芯呈块状，块径3-8cm，岩质较硬', 0, '中风化', '较破碎', '较硬岩', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_stratum_description" VALUES ('532379e8520344ee840b4d1cc2389687', '17ca00eb56d6410e819895816f30cf7a', NULL, '1-1-1', '土层', '黄土状粉质黏土', 0.00, 2.00, '褐黄', '坚硬', '稍湿', NULL, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'ml 人工填土', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:08:29', '2024-06-25 12:08:29');
INSERT INTO "public"."zk_stratum_description" VALUES ('843528102aa3f68402395a66da2f0acf', '17ca00eb56d6410e819895816f30cf7a', NULL, '1-1-1', '土层', '黄土状粉质黏土', 2.00, 3.00, '褐黄', '坚硬', '稍湿', NULL, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'ml 人工填土', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:08:37', '2024-06-25 12:08:37');
INSERT INTO "public"."zk_stratum_description" VALUES ('4be6f9e498c26435d9d1bdc7cdaa5b39', '17ca00eb56d6410e819895816f30cf7a', NULL, '1-1-1', '土层', '黄土状粉质黏土', 3.00, 4.00, '褐黄', '坚硬', '稍湿', NULL, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'ml 人工填土', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:08:41', '2024-06-25 12:08:41');
INSERT INTO "public"."zk_stratum_description" VALUES ('509e5385bdd7816680fb1f03c142bf11', '17ca00eb56d6410e819895816f30cf7a', NULL, '2-1-1', '土层', '冲填土', 4.00, 6.00, '褐', '可塑', '稍湿', NULL, 0, NULL, NULL, NULL, NULL, '30', NULL, NULL, NULL, NULL, NULL, 'ml 人工填土', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 12:08:58', '2024-06-25 12:08:58');
INSERT INTO "public"."zk_stratum_description" VALUES ('5609d6dbe9a042a7a0f553fc056da689', '61470', NULL, '1-1-3', '土层', '素填土', 0.00, 5.00, NULL, NULL, NULL, NULL, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-26 10:36:14', '2024-06-26 10:36:14');
INSERT INTO "public"."zk_stratum_description" VALUES ('b0d933a4f4874125b6414b62b5b831e3', '61471', NULL, '3-45-5', '土层', '3333', 0.00, 12.00, NULL, NULL, NULL, NULL, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '3333', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-26 11:12:52', '2024-06-26 11:13:00');

-- ----------------------------
-- Table structure for zk_stratum_description_adjustment
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_stratum_description_adjustment";
CREATE TABLE "public"."zk_stratum_description_adjustment" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "standard_stratum_id" varchar(32) COLLATE "pg_catalog"."default",
  "is_merged" int4,
  "is_from_merge" int4,
  "merge_source_ids" text COLLATE "pg_catalog"."default",
  "stratum_code" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "stratum_type" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "stratum_name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "stratum_top_depth" numeric(24,2) NOT NULL,
  "stratum_bottom_depth" numeric(24,2) NOT NULL,
  "stratum_color" varchar(60) COLLATE "pg_catalog"."default",
  "stratum_status" varchar(255) COLLATE "pg_catalog"."default",
  "stratum_humidity" varchar(60) COLLATE "pg_catalog"."default",
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "stratum_is_change" int4 NOT NULL,
  "weathering_degree" varchar(255) COLLATE "pg_catalog"."default",
  "completeness" varchar(255) COLLATE "pg_catalog"."default",
  "hardness" varchar(255) COLLATE "pg_catalog"."default",
  "rock_rqd" varchar(255) COLLATE "pg_catalog"."default",
  "recovery_ratio" varchar(255) COLLATE "pg_catalog"."default",
  "filling_status" varchar(255) COLLATE "pg_catalog"."default",
  "filler_description" varchar(255) COLLATE "pg_catalog"."default",
  "filler_name" varchar(255) COLLATE "pg_catalog"."default",
  "image_url" text COLLATE "pg_catalog"."default",
  "geological_era" varchar(255) COLLATE "pg_catalog"."default",
  "geological_origin" varchar(255) COLLATE "pg_catalog"."default",
  "density" varchar(255) COLLATE "pg_catalog"."default",
  "plasticity" varchar(255) COLLATE "pg_catalog"."default",
  "roundness" varchar(255) COLLATE "pg_catalog"."default",
  "uniformity" varchar(255) COLLATE "pg_catalog"."default",
  "layer_dip_direction" varchar(255) COLLATE "pg_catalog"."default",
  "layer_dip_angle" varchar(255) COLLATE "pg_catalog"."default",
  "mineral_composition" varchar(255) COLLATE "pg_catalog"."default",
  "structural_formation" varchar(255) COLLATE "pg_catalog"."default",
  "inclusions" varchar(255) COLLATE "pg_catalog"."default",
  "odor" varchar(255) COLLATE "pg_catalog"."default",
  "degree_of_fragmentation" varchar(255) COLLATE "pg_catalog"."default",
  "joint_development" varchar(255) COLLATE "pg_catalog"."default",
  "joint_spacing" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."borehole_id" IS '所属钻孔id';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."standard_stratum_id" IS '标准层id 强关联时 需要根据这个id来同步更新';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."is_merged" IS '是否被合并';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."is_from_merge" IS '是否通过合并而来';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."merge_source_ids" IS '从哪些 ID 合并而来';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_code" IS '地层编号';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_type" IS '地层类型';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_name" IS '地层（土层岩层空洞覆盖物）名称';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_top_depth" IS '层底（土层岩层空洞覆盖物）顶深';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_bottom_depth" IS '层底（土层岩层空洞覆盖物）深度';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_color" IS '颜色';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_status" IS '状态';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_humidity" IS '湿度';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."description" IS '描述';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."stratum_is_change" IS '是否变层;1代表是 0 代表否';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."weathering_degree" IS '风化程度';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."completeness" IS '完整程度';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."hardness" IS '坚硬程度';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."rock_rqd" IS 'RQD';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."recovery_ratio" IS '岩心采取率';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."filling_status" IS '填充物状态';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."filler_description" IS '填充物描述';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."filler_name" IS '填充物名称';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."image_url" IS '地层描述照片';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."geological_era" IS '地质时代';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."geological_origin" IS '地质成因';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."density" IS '密实度';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."plasticity" IS '可塑性';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."roundness" IS '浑圆度';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."uniformity" IS '均匀性';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."layer_dip_direction" IS '岩层倾向';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."layer_dip_angle" IS '岩层倾角';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."mineral_composition" IS '矿物成分';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."structural_formation" IS '结构构造';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."inclusions" IS '包含物 ';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."odor" IS '气味';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."degree_of_fragmentation" IS '破碎程度';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."joint_development" IS '节理发育';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."joint_spacing" IS '节理间距';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_stratum_description_adjustment"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_stratum_description_adjustment" IS '地层描述';

-- ----------------------------
-- Records of zk_stratum_description_adjustment
-- ----------------------------
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380099', '61664', '', NULL, NULL, NULL, '4-2-0', '岩层', '变质粉砂岩', 8.30, 15.50, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低，局部夹强风化薄层。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 14:53:09', '2024-06-25 14:53:09');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380096', '61664', '', NULL, NULL, NULL, '1-0-0', '土层', '素填土', 0.00, 3.20, '褐红', '松散', '稍湿', '以填粘性土为主，含少量碎石，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 14:53:09', '2024-06-25 14:53:09');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380097', '61664', '', NULL, NULL, NULL, '2-1-0', '土层', '黏质粉土', 3.20, 4.40, '褐黄', '可塑', '湿', '以粉粘粒为主，含较多粉细砂', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 14:53:09', '2024-06-25 14:53:09');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380098', '61664', '', NULL, NULL, NULL, '3-2-2', '土层', '粉质黏土', 4.40, 8.30, '褐黄~褐红', '硬塑', '稍湿', '以粉粘粒为主，含较多粉细砂，为变质粉砂岩风化残积土，遇水易软化。', 0, '残积土', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 14:53:09', '2024-06-25 14:53:09');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380101', '61664', '', NULL, NULL, NULL, '5-2-0', '岩层', '变质粉砂岩', 15.50, 19.50, '褐黄~褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状～碎块状，呈土状及半岩半土状岩层遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 14:53:09', '2024-06-25 14:53:09');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380102', '61664', '', NULL, NULL, NULL, '4-2-0', '岩层', '变质粉砂岩', 19.50, 20.40, '褐黄', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 14:53:09', '2024-06-25 14:53:09');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380103', '61664', '', NULL, NULL, NULL, '5-2-0', '岩层', '变质粉砂岩', 20.40, 24.00, '褐黄', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状，遇水易软化。', 0, '强风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 14:53:09', '2024-06-25 14:53:09');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380104', '61664', '', NULL, NULL, NULL, '4-2-0', '岩层', '变质粉砂岩', 24.00, 26.30, '褐黄', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, '全风化', '', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 14:53:09', '2024-06-25 14:53:09');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380054', '61612', '', NULL, NULL, NULL, '4-2-0', '岩层', '变质粉砂岩', 6.10, 10.20, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, NULL, '全风化', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 20:44:32', '2024-06-25 20:44:32');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380056', '61612', '', NULL, NULL, NULL, '4-2-0', '岩层', '变质粉砂岩', 11.00, 14.70, '褐黄~褐红', NULL, NULL, '原岩结构已基本破坏，尚结构可辨认，矿物成份除石英外已发生变化，呈硬土状，多呈坚硬状态，遇水软化，并强度降低。', 0, NULL, '全风化', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 20:44:32', '2024-06-25 20:44:32');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380057', '61612', '', NULL, NULL, NULL, '5-2-0', '岩层', '变质粉砂岩', 14.70, 21.80, '褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯多呈半岩半土状，遇水易软化。', 0, NULL, '强风化', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 20:44:32', '2024-06-25 20:44:32');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380055', '61612', '', NULL, NULL, NULL, '5-2-0', '岩层', '变质粉砂岩', 10.20, 11.00, '褐红', NULL, NULL, '原岩结构大部分已破坏，矿物成分除石英外已显著变化，风化强烈，裂隙很发育，岩芯呈半岩半土状，遇水易软化。', 0, NULL, '强风化', NULL, '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 20:44:32', '2024-06-25 20:44:32');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('380053', '61612', '', NULL, NULL, NULL, '1-0-0', '土层', '素填土', 0.00, 3.00, '棕红', '松散', '稍湿', '以填粘性土为主，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 20:44:32', '2024-06-25 20:52:14');
INSERT INTO "public"."zk_stratum_description_adjustment" VALUES ('34d8ef2687c02fb8d5da6b23648de82a', '61612', '', NULL, NULL, NULL, '1-0-0', '土层', '素填土', 3.00, 6.10, '棕红', '松散', '稍湿', '以填粘性土为主，为新近平整场地填土，填土时间较短，填土堆积年限约0.1～2年，土质较均匀。', 0, '', '', '', '', '', '', '', '', '[]', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2024-06-25 20:52:14', '2024-06-25 20:52:14');

-- ----------------------------
-- Table structure for zk_water_level
-- ----------------------------
DROP TABLE IF EXISTS "public"."zk_water_level";
CREATE TABLE "public"."zk_water_level" (
  "id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "borehole_id" varchar(60) COLLATE "pg_catalog"."default" NOT NULL,
  "groundwater_type" varchar(60) COLLATE "pg_catalog"."default",
  "groundwater_temperature" numeric(24,2) DEFAULT NULL::numeric,
  "first_water_level" numeric(24,2),
  "stable_water_level" numeric(24,2),
  "first_water_time" timestamp(6),
  "stable_water_time" timestamp(6),
  "create_time" timestamp(6),
  "update_time" timestamp(6)
)
;
COMMENT ON COLUMN "public"."zk_water_level"."id" IS '主键id';
COMMENT ON COLUMN "public"."zk_water_level"."borehole_id" IS '所属开孔钻孔id';
COMMENT ON COLUMN "public"."zk_water_level"."groundwater_type" IS '地下水类型';
COMMENT ON COLUMN "public"."zk_water_level"."groundwater_temperature" IS '地下水温';
COMMENT ON COLUMN "public"."zk_water_level"."first_water_level" IS '初见水位';
COMMENT ON COLUMN "public"."zk_water_level"."stable_water_level" IS '稳定水位';
COMMENT ON COLUMN "public"."zk_water_level"."first_water_time" IS '初见水位记录时间';
COMMENT ON COLUMN "public"."zk_water_level"."stable_water_time" IS '稳定水位记录时间';
COMMENT ON COLUMN "public"."zk_water_level"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."zk_water_level"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."zk_water_level" IS '地下水记录表';

-- ----------------------------
-- Records of zk_water_level
-- ----------------------------
INSERT INTO "public"."zk_water_level" VALUES ('13518', '61522', '潜水', NULL, 1.90, 2.10, '2024-04-02 00:00:00', '2024-04-03 00:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13519', '61702', '未定义地下水', NULL, 2.60, 2.30, '2024-04-10 00:00:00', '2024-04-11 00:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13520', '61708', '潜水', NULL, 1.80, 1.40, '2024-04-11 00:00:00', '2024-04-12 00:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13521', '61664', '潜水', NULL, 4.10, 4.30, '2024-04-12 00:00:00', '2024-04-12 00:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13524', '61727', '上层滞水', NULL, 0.60, 0.80, '2024-03-31 00:00:00', '2024-03-31 00:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13523', '61726', '上层滞水', NULL, 1.20, 1.40, '2024-03-30 08:00:00', '2024-03-30 08:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13522', '61725', '上层滞水', NULL, 1.80, 2.00, '2024-03-30 08:00:00', '2024-03-30 08:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13525', '61728', '上层滞水', NULL, 0.70, 0.90, '2024-03-31 00:00:00', '2024-03-31 00:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13526', '61729', '上层滞水', NULL, 1.40, 1.60, '2024-03-31 00:00:00', '2024-03-31 00:00:00', '2024-03-29 03:08:58.754', NULL);
INSERT INTO "public"."zk_water_level" VALUES ('13527', '61469', '潜水', NULL, 5.00, NULL, '2024-04-21 00:00:00', NULL, '2024-03-29 03:08:58.754', NULL);

-- ----------------------------
-- Primary Key structure for table mod_eff_file
-- ----------------------------
ALTER TABLE "public"."mod_eff_file" ADD CONSTRAINT "mod_eff_file_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table sys_config
-- ----------------------------
ALTER TABLE "public"."sys_config" ADD CONSTRAINT "sys_config_pkey" PRIMARY KEY ("config_id");

-- ----------------------------
-- Primary Key structure for table sys_dept
-- ----------------------------
ALTER TABLE "public"."sys_dept" ADD CONSTRAINT "sys_dept_pkey" PRIMARY KEY ("dept_id");

-- ----------------------------
-- Primary Key structure for table sys_dict_data
-- ----------------------------
ALTER TABLE "public"."sys_dict_data" ADD CONSTRAINT "sys_dict_data_pkey" PRIMARY KEY ("dict_code");

-- ----------------------------
-- Indexes structure for table sys_dict_type
-- ----------------------------
CREATE INDEX "dict_type" ON "public"."sys_dict_type" USING btree (
  "dict_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_dict_type
-- ----------------------------
ALTER TABLE "public"."sys_dict_type" ADD CONSTRAINT "sys_dict_type_pkey" PRIMARY KEY ("dict_id");

-- ----------------------------
-- Primary Key structure for table sys_job
-- ----------------------------
ALTER TABLE "public"."sys_job" ADD CONSTRAINT "sys_job_pkey" PRIMARY KEY ("job_id", "job_name", "job_group");

-- ----------------------------
-- Primary Key structure for table sys_job_log
-- ----------------------------
ALTER TABLE "public"."sys_job_log" ADD CONSTRAINT "sys_job_log_pkey" PRIMARY KEY ("job_log_id");

-- ----------------------------
-- Primary Key structure for table sys_logininfor
-- ----------------------------
ALTER TABLE "public"."sys_logininfor" ADD CONSTRAINT "sys_logininfor_pkey" PRIMARY KEY ("info_id");

-- ----------------------------
-- Primary Key structure for table sys_menu
-- ----------------------------
ALTER TABLE "public"."sys_menu" ADD CONSTRAINT "sys_menu_pkey" PRIMARY KEY ("menu_id");

-- ----------------------------
-- Primary Key structure for table sys_notice
-- ----------------------------
ALTER TABLE "public"."sys_notice" ADD CONSTRAINT "sys_notice_pkey" PRIMARY KEY ("notice_id");

-- ----------------------------
-- Primary Key structure for table sys_oper_log
-- ----------------------------
ALTER TABLE "public"."sys_oper_log" ADD CONSTRAINT "sys_oper_log_pkey" PRIMARY KEY ("oper_id");

-- ----------------------------
-- Primary Key structure for table sys_post
-- ----------------------------
ALTER TABLE "public"."sys_post" ADD CONSTRAINT "sys_post_pkey" PRIMARY KEY ("post_id");

-- ----------------------------
-- Primary Key structure for table sys_role
-- ----------------------------
ALTER TABLE "public"."sys_role" ADD CONSTRAINT "sys_role_pkey" PRIMARY KEY ("role_id");

-- ----------------------------
-- Primary Key structure for table sys_role_dept
-- ----------------------------
ALTER TABLE "public"."sys_role_dept" ADD CONSTRAINT "sys_role_dept_pkey" PRIMARY KEY ("role_id", "dept_id");

-- ----------------------------
-- Primary Key structure for table sys_role_menu
-- ----------------------------
ALTER TABLE "public"."sys_role_menu" ADD CONSTRAINT "sys_role_menu_pkey" PRIMARY KEY ("role_id", "menu_id");

-- ----------------------------
-- Primary Key structure for table sys_table_extra
-- ----------------------------
ALTER TABLE "public"."sys_table_extra" ADD CONSTRAINT "_copy_2_copy_1_copy_1" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table sys_user
-- ----------------------------
ALTER TABLE "public"."sys_user" ADD CONSTRAINT "sys_user_pkey" PRIMARY KEY ("user_id");

-- ----------------------------
-- Primary Key structure for table sys_user_extra_attribute
-- ----------------------------
ALTER TABLE "public"."sys_user_extra_attribute" ADD CONSTRAINT "_copy_2_copy_1" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table sys_user_extra_value
-- ----------------------------
ALTER TABLE "public"."sys_user_extra_value" ADD CONSTRAINT "_copy_1_copy_1_copy_1" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table sys_user_post
-- ----------------------------
ALTER TABLE "public"."sys_user_post" ADD CONSTRAINT "sys_user_post_pkey" PRIMARY KEY ("user_id", "post_id");

-- ----------------------------
-- Primary Key structure for table sys_user_role
-- ----------------------------
ALTER TABLE "public"."sys_user_role" ADD CONSTRAINT "sys_user_role_pkey" PRIMARY KEY ("user_id", "role_id");

-- ----------------------------
-- Primary Key structure for table uk_authority_file
-- ----------------------------
ALTER TABLE "public"."uk_authority_file" ADD CONSTRAINT "sys_authority_file_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table uk_camera
-- ----------------------------
CREATE INDEX "cameraBelong" ON "public"."uk_camera" USING btree (
  "belong_project_id" COLLATE "pg_catalog"."default" "pg_catalog"."varchar_ops" ASC NULLS LAST
);
CREATE INDEX "cameraNameUi" ON "public"."uk_camera" USING btree (
  "camera_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table uk_camera
-- ----------------------------
ALTER TABLE "public"."uk_camera" ADD CONSTRAINT "uk_camera_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_device
-- ----------------------------
ALTER TABLE "public"."uk_device" ADD CONSTRAINT "uk_device_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_drilling_rig
-- ----------------------------
ALTER TABLE "public"."uk_drilling_rig" ADD CONSTRAINT "zk_drilling_rig_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_drilling_rig_group
-- ----------------------------
ALTER TABLE "public"."uk_drilling_rig_group" ADD CONSTRAINT "zk_drilling_rig_group_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_feedback
-- ----------------------------
ALTER TABLE "public"."uk_feedback" ADD CONSTRAINT "sys_feedback_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_outsourcing_companies
-- ----------------------------
ALTER TABLE "public"."uk_outsourcing_companies" ADD CONSTRAINT "sys_outsourcing_companies_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_project_extra_attribute
-- ----------------------------
ALTER TABLE "public"."uk_project_extra_attribute" ADD CONSTRAINT "_copy_2" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_project_extra_value
-- ----------------------------
ALTER TABLE "public"."uk_project_extra_value" ADD CONSTRAINT "_copy_1_copy_1" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_project_user
-- ----------------------------
ALTER TABLE "public"."uk_project_user" ADD CONSTRAINT "sys_project_user_table_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_standard_stratum
-- ----------------------------
ALTER TABLE "public"."uk_standard_stratum" ADD CONSTRAINT "zk_standard_stratum_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_standard_stratum_extra_attribute
-- ----------------------------
ALTER TABLE "public"."uk_standard_stratum_extra_attribute" ADD CONSTRAINT "uk_standard_stratum_extra_attribute_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_standard_stratum_extra_value
-- ----------------------------
ALTER TABLE "public"."uk_standard_stratum_extra_value" ADD CONSTRAINT "_copy_1" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table uk_test_entrust
-- ----------------------------
ALTER TABLE "public"."uk_test_entrust" ADD CONSTRAINT "uk_test_entrust_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_core_photo
-- ----------------------------
ALTER TABLE "public"."zk_core_photo" ADD CONSTRAINT "whole_hole_core_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_design
-- ----------------------------
ALTER TABLE "public"."zk_design" ADD CONSTRAINT "zk_design_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_ending_info
-- ----------------------------
ALTER TABLE "public"."zk_ending_info" ADD CONSTRAINT "zk_ending_info_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_entrust_samping
-- ----------------------------
ALTER TABLE "public"."zk_entrust_samping" ADD CONSTRAINT "zk_entrust_samping_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_evaluations
-- ----------------------------
ALTER TABLE "public"."zk_evaluations" ADD CONSTRAINT "zk_evaluations_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_examine
-- ----------------------------
ALTER TABLE "public"."zk_examine" ADD CONSTRAINT "zk_examine_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_insitu_test
-- ----------------------------
ALTER TABLE "public"."zk_insitu_test" ADD CONSTRAINT "zk_insitu_test_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_measure
-- ----------------------------
ALTER TABLE "public"."zk_measure" ADD CONSTRAINT "zk_measure_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_open_hole
-- ----------------------------
ALTER TABLE "public"."zk_open_hole" ADD CONSTRAINT "zk_openhole_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_open_hole_extra_attribute
-- ----------------------------
ALTER TABLE "public"."zk_open_hole_extra_attribute" ADD CONSTRAINT "zk_open_hole_extra_attribute_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_open_hole_extra_value
-- ----------------------------
ALTER TABLE "public"."zk_open_hole_extra_value" ADD CONSTRAINT "zk_open_hole_extra_value_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_round_trip
-- ----------------------------
ALTER TABLE "public"."zk_round_trip" ADD CONSTRAINT "zk_roundtrip_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_sampling
-- ----------------------------
ALTER TABLE "public"."zk_sampling" ADD CONSTRAINT "zk_sampling_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_static_exploration
-- ----------------------------
ALTER TABLE "public"."zk_static_exploration" ADD CONSTRAINT "zk_static_exploration_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table zk_water_level
-- ----------------------------
ALTER TABLE "public"."zk_water_level" ADD CONSTRAINT "zk_water_level_pkey" PRIMARY KEY ("id");
