# -*- coding: utf-8 -*-
"""
查看饱和模板表头具体单元格内容
"""
import xlrd

wb = xlrd.open_workbook(r'd:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——饱和.xls', formatting_info=True)
sh = wb.sheet_by_index(0)

print('饱和模板表头区域 (行0-9)')
print('=' * 80)

for row_idx in range(min(10, sh.nrows)):
    print(f'\n行 {row_idx+1} (idx {row_idx}):')
    row = sh.row_values(row_idx)
    for col_idx, val in enumerate(row[:15]):  # 只看前15列
        if val and str(val).strip():
            print(f'  列 {chr(65+col_idx)} (idx {col_idx}): {str(val)[:50]}')
