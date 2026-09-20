-- Open source 3.0: hide soiltest / geoscene / WeCom login menus and configs.
-- Run after existing schema if upgrading from a full internal database.

DELETE FROM sys_role_menu WHERE menu_id IN (
    SELECT menu_id FROM sys_menu
    WHERE menu_name IN ('土工试验', '三维地质', '试验委托', '样品管理', '批次管理', '过程数据', '成果数据', '溶液管理', '原始记录校核')
       OR perms LIKE 'soiltest:%'
       OR perms LIKE 'geoscene:%'
       OR path LIKE '%soiltest%'
       OR path LIKE '%geologyscene%'
       OR component LIKE '%soiltest%'
       OR component LIKE '%geologyscene%'
);

DELETE FROM sys_menu
WHERE menu_name IN ('土工试验', '三维地质', '试验委托', '样品管理', '批次管理', '过程数据', '成果数据', '溶液管理', '原始记录校核')
   OR perms LIKE 'soiltest:%'
   OR perms LIKE 'geoscene:%'
   OR path LIKE '%soiltest%'
   OR path LIKE '%geologyscene%'
   OR component LIKE '%soiltest%'
   OR component LIKE '%geologyscene%';

UPDATE sys_config SET config_value = 'false'
WHERE config_key IN ('sys.corpWeixinLogin', 'sys.account.registerUser');
