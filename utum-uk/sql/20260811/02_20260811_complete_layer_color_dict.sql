BEGIN;

-- 补全地层/岩石颜色字典。已有数据只调整显示名称和排序，避免重复插入。
DO $$
DECLARE
    color_record record;
BEGIN
    FOR color_record IN
        SELECT *
        FROM (VALUES
            (10,  '白'),
            (20,  '灰'),
            (30,  '黑'),
            (40,  '黄'),
            (50,  '红'),
            (60,  '褐'),
            (70,  '棕'),
            (80,  '绿'),
            (90,  '青'),
            (100, '蓝'),
            (110, '紫'),
            (120, '杂色'),

            (200, '浅灰'),
            (210, '深灰'),
            (220, '灰白'),
            (230, '灰黑'),
            (240, '青灰'),
            (250, '麻灰'),
            (260, '灰黄'),
            (270, '黄灰'),
            (280, '灰褐'),
            (290, '褐灰'),
            (300, '灰绿'),
            (310, '浅灰绿'),
            (320, '灰蓝'),
            (330, '紫灰'),

            (400, '浅黄'),
            (410, '暗黄'),
            (420, '土黄'),
            (430, '草黄'),
            (440, '黄褐'),
            (450, '褐黄'),
            (460, '棕黄'),
            (470, '棕褐'),
            (480, '橘黄'),

            (600, '浅红'),
            (610, '暗红'),
            (620, '肉红'),
            (630, '浅肉红'),
            (640, '灰红'),
            (650, '黄红'),
            (660, '红黄'),
            (670, '褐红'),
            (680, '红褐'),
            (690, '棕红'),
            (700, '紫红'),
            (710, '橘红'),

            (800, '黄白'),
            (810, '红白'),
            (820, '褐黑'),
            (830, '深黑'),
            (840, '暗黑'),
            (850, '暗绿'),
            (860, '褐绿'),
            (870, '褐蓝')
        ) AS colors(dict_sort, dict_value)
    LOOP
        UPDATE sys_dict_data
        SET dict_sort = color_record.dict_sort,
            dict_label = color_record.dict_value,
            update_by = 'admin',
            update_time = CURRENT_TIMESTAMP
        WHERE dict_type = 'layer_color'
          AND dict_value = color_record.dict_value;

        IF NOT FOUND THEN
            INSERT INTO sys_dict_data (
                dict_sort,
                dict_label,
                dict_value,
                dict_type,
                css_class,
                list_class,
                is_default,
                status,
                create_by,
                create_time,
                remark
            ) VALUES (
                color_record.dict_sort,
                color_record.dict_value,
                color_record.dict_value,
                'layer_color',
                NULL,
                'default',
                NULL,
                '0',
                'admin',
                CURRENT_TIMESTAMP,
                '参考理正标准地层颜色及现有项目数据补全'
            );
        END IF;
    END LOOP;
END $$;

-- “稍密”属于密实状态，保留记录用于审计，但不再作为颜色候选返回。
UPDATE sys_dict_data
SET status = '1',
    update_by = 'admin',
    update_time = CURRENT_TIMESTAMP,
    remark = '误录的密实状态值，已从颜色字典停用'
WHERE dict_type = 'layer_color'
  AND dict_value = '稍密';

COMMIT;
