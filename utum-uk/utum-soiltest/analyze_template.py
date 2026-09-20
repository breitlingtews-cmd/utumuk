#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
分析岩石-单轴抗压试验报告表（地铁模版）的Excel结构
找出打印时出现空白页的原因
"""

try:
    import xlrd
    from xlrd import open_workbook
except ImportError:
    print("正在安装xlrd...")
    import subprocess
    subprocess.check_call(["pip", "install", "xlrd==1.2.0"])
    import xlrd
    from xlrd import open_workbook

template_path = r"d:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——地铁.xls"

print("=" * 80)
print("分析模版: 岩石-单轴抗压试验报告表——地铁.xls")
print("=" * 80)

# 打开工作簿
wb = open_workbook(template_path, formatting_info=True)
sheet = wb.sheet_by_index(0)

print(f"\n【基本信息】")
print(f"工作表名称: {sheet.name}")
print(f"总行数: {sheet.nrows}")
print(f"总列数: {sheet.ncols}")

# 分析每一行
print(f"\n【详细行分析】")
print("-" * 80)

last_data_row = -1
for row_idx in range(sheet.nrows):
    row_values = sheet.row_values(row_idx)
    
    # 检查该行是否有数据（非空）
    has_data = any(str(cell).strip() for cell in row_values if cell)
    
    if has_data:
        last_data_row = row_idx
        # 显示前60行的详细信息
        if row_idx < 60:
            # 获取非空单元格
            non_empty = [(i, str(v)[:30]) for i, v in enumerate(row_values) if str(v).strip()]
            if non_empty:
                print(f"行{row_idx + 1:3d} (idx:{row_idx:2d}): {non_empty[:5]}")  # 只显示前5个

print("-" * 80)
print(f"\n最后有数据的行: 行{last_data_row + 1} (0-indexed: {last_data_row})")
print(f"最后有数据行之后的空行数: {sheet.nrows - last_data_row - 1}")

# 分析合并单元格
print(f"\n【合并单元格信息】")
if hasattr(sheet, 'merged_cells'):
    merged_cells = sheet.merged_cells
    print(f"合并单元格区域数量: {len(merged_cells)}")
    
    # 按行分组显示合并单元格
    for i, (rlo, rhi, clo, chi) in enumerate(merged_cells):
        if i < 50:  # 只显示前50个
            print(f"  区域{i + 1}: 行{rlo + 1}-{rhi} (idx:{rlo}-{rhi-1}), 列{clo + 1}-{chi} (idx:{clo}-{chi-1})")
else:
    print("该Excel版本不支持读取合并单元格信息")

# 分析建议的页面结构
print(f"\n【推荐的分页结构分析】")
print("-" * 80)

# 根据代码中的定义
DATA_START_ROW = 8  # 0-indexed
ROWS_PER_PAGE = 20
FOOTER_START_ROW = 28
FOOTER_ROWS = 5

print(f"表头区域: 行1-{DATA_START_ROW} (0-indexed: 0-{DATA_START_ROW - 1})")
print(f"数据区域: 行{DATA_START_ROW + 1}-{FOOTER_START_ROW} (0-indexed: {DATA_START_ROW}-{FOOTER_START_ROW - 1})")
print(f"  -> 数据行数: {FOOTER_START_ROW - DATA_START_ROW} 行")
print(f"页脚区域: 行{FOOTER_START_ROW + 1}-{FOOTER_START_ROW + FOOTER_ROWS} (0-indexed: {FOOTER_START_ROW}-{FOOTER_START_ROW + FOOTER_ROWS - 1})")
print(f"第一页总行数: {FOOTER_START_ROW + FOOTER_ROWS}")

# 检查是否有多余的行
if last_data_row > FOOTER_START_ROW + FOOTER_ROWS - 1:
    extra_rows = last_data_row - (FOOTER_START_ROW + FOOTER_ROWS - 1)
    print(f"\n⚠️  警告: 模版中最后有数据的行({last_data_row + 1})超出了预期的页脚结束行({FOOTER_START_ROW + FOOTER_ROWS})")
    print(f"    多余行数: {extra_rows} 行")
    print(f"    这可能导致打印时出现空白页！")
    
    # 检查多余行的内容
    print(f"\n【检查多余行内容】")
    for row_idx in range(FOOTER_START_ROW + FOOTER_ROWS, min(last_data_row + 5, sheet.nrows)):
        row_values = sheet.row_values(row_idx)
        non_empty = [(i, str(v)[:30]) for i, v in enumerate(row_values) if str(v).strip()]
        if non_empty:
            print(f"  行{row_idx + 1} (idx:{row_idx}): {non_empty}")

# 分析打印设置（xlrd可能无法读取）
print(f"\n【打印设置建议】")
print("-" * 80)
print(f"建议打印区域: A1:Y{FOOTER_START_ROW + FOOTER_ROWS} (列A到列Y，第1行到第{FOOTER_START_ROW + FOOTER_ROWS}行)")
print(f"建议在行{FOOTER_START_ROW + FOOTER_ROWS}之后添加分页符")

print("\n" + "=" * 80)
print("分析完成!")
print("=" * 80)
