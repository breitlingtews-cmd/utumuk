# -*- coding: utf-8 -*-
"""
分析饱和模板结构 - 简洁版
"""
import xlrd

wb = xlrd.open_workbook(r'd:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——饱和.xls', formatting_info=True)
sh = wb.sheet_by_index(0)

print('饱和模板结构分析')
print('=' * 50)
print('Sheet名称:', sh.name)
print('总行数:', sh.nrows)
print('总列数:', sh.ncols)
print()

print('前35行内容:')
for i in range(min(35, sh.nrows)):
    vals = [str(v)[:15] for v in sh.row_values(i) if str(v).strip()]
    if vals:
        print(f'行{i+1:2d}: {vals[0]}' + (f' ... {vals[-1]}' if len(vals) > 1 else ''))
    else:
        print(f'行{i+1:2d}: (空)')
