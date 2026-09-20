import xlrd

wb = xlrd.open_workbook(r'd:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——地铁.xls', formatting_info=True)
sh = wb.sheet_by_index(0)

print('总行数:', sh.nrows)
print()
print('---前35行内容（一页的范围）---')
for i in range(min(35, sh.nrows)):
    vals = [str(v)[:25] for v in sh.row_values(i) if str(v).strip()]
    content = ' | '.join(vals[:5]) if vals else '(空行)'
    print('行' + str(i+1).rjust(2) + ' (idx ' + str(i).rjust(2) + '): ' + content)
