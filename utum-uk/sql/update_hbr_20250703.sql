ALTER TABLE public.uk_standard_stratum ADD layer_density varchar NULL;
COMMENT ON COLUMN public.uk_standard_stratum.layer_density IS '地层密实度';
ALTER TABLE public.uk_standard_stratum ADD layer_plasticity varchar NULL;
COMMENT ON COLUMN public.uk_standard_stratum.layer_plasticity IS '地层可塑性';


INSERT INTO "public"."sys_dict_type" ("dict_name", "dict_type", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ('地层密实度', 'layer_density', '0', 'admin', '2025-07-03 14:42:13.430742', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_type" ( "dict_name", "dict_type", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ('地层可塑性', 'layer_plasticity', '0', 'admin', '2025-07-03 14:42:44.703048', NULL, NULL, NULL);

INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES (0, '坚硬', '坚硬', 'layer_plasticity', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:43:46.464524', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ( 1, '可塑', '可塑', 'layer_plasticity', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:43:58.573949', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES (2, '软塑', '软塑', 'layer_plasticity', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:44:10.703935', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ( 3, '流塑', '流塑', 'layer_plasticity', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:44:24.130547', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ( 0, '松散', '松散', 'layer_density', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:44:44.300105', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ( 1, '稍密', '稍密', 'layer_density', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:44:53.156454', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ( 2, '中密', '中密', 'layer_density', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:45:03.211128', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ( 3, '密实', '密实', 'layer_density', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:45:13.399695', NULL, NULL, NULL);
INSERT INTO "public"."sys_dict_data" ( "dict_sort", "dict_label", "dict_value", "dict_type", "css_class", "list_class", "is_default", "status", "create_by", "create_time", "update_by", "update_time", "remark") VALUES ( 4, '很密', '很密', 'layer_density', NULL, 'default', NULL, '0', 'admin', '2025-07-03 14:45:24.445208', NULL, NULL, NULL);


