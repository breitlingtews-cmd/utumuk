import xlrd

# 打开Excel文件
wb = xlrd.open_workbook(r'd:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\水工-土中易溶盐分析报告.xls', formatting_info=True)
sheet = wb.sheet_by_index(0)

output = []
output.append(f"=== 水工-土中易溶盐分析报告 模板分析 ===")
output.append(f"Sheet名称: {sheet.name}")
output.append(f"总行数: {sheet.nrows}, 总列数: {sheet.ncols}")
output.append("")

# 遍历所有行列
output.append("=== 逐行单元格内容 ===")
for row in range(sheet.nrows):
    row_content = []
    for col in range(sheet.ncols):
        value = sheet.cell_value(row, col)
        if value:
            if isinstance(value, str):
                value = value.replace('\n', ' ').replace('\r', ' ').strip()
                if len(value) > 40:
                    value = value[:40] + "..."
            row_content.append(f"[{chr(65+col)}{row+1}]={value}")
    if row_content:
        output.append(f"Row {row+1}: " + " | ".join(row_content))
    else:
        output.append(f"Row {row+1}: (空行)")

output.append("")
output.append("=== 合并单元格区域 ===")
for crange in sheet.merged_cells:
    rlo, rhi, clo, chi = crange
    cell_range = f"{chr(65+clo)}{rlo+1}:{chr(65+chi-1)}{rhi}"
    value = sheet.cell_value(rlo, clo)
    if isinstance(value, str):
        value = value.replace('\n', ' ').replace('\r', ' ').strip()[:50]
    output.append(f"  {cell_range}: '{value}'")

# 输出到文件
with open(r'd:\MyProject\gdadri\utum-uk\template_analysis.txt', 'w', encoding='utf-8') as f:
    f.write('\n'.join(output))

print("分析结果已保存到 template_analysis.txt")
print('\n'.join(output))
