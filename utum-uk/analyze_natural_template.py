# -*- coding: utf-8 -*-
"""
分析天然风干饱和模板结构
"""
import xlrd

wb = xlrd.open_workbook(r'd:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——天然风干饱和.xls', formatting_info=True)
sh = wb.sheet_by_index(0)

print('=' * 60)
print('天然风干饱和模板结构分析')
print('=' * 60)
print('总行数:', sh.nrows)
print('总列数:', sh.ncols)
print('合并单元格数:', len(sh.merged_cells))
print()

print('---前40行内容---')
for i in range(min(40, sh.nrows)):
    vals = [str(v)[:20] for v in sh.row_values(i) if str(v).strip()]
    content = ' | '.join(vals[:4]) if vals else '(空)'
    print('行' + str(i+1).rjust(2) + ' (idx ' + str(i).rjust(2) + '): ' + content)

print()
print('---合并单元格（前30条）---')
for i, (rlo, rhi, clo, chi) in enumerate(sh.merged_cells[:30]):
    print('合并区域', i+1, ': 行', rlo+1, '-', rhi, ', 列', clo+1, '-', chi)
