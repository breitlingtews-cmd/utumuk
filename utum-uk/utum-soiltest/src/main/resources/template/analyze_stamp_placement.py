# -*- coding: utf-8 -*-
"""
分析所有Excel模板表头区域，确定签章合适放置位置

签章图片信息:
- MA章: 948×678 像素, 纵横比 1.40
- 检验检测专用章: 1003×924 像素, 纵横比 1.09
"""

import os
from openpyxl import load_workbook
from openpyxl.utils import get_column_letter
import xlrd

def analyze_xlsx_template(filepath):
    """分析XLSX格式模板"""
    print(f"\n{'='*60}")
    print(f"分析模板: {os.path.basename(filepath)}")
    print(f"格式: XLSX")
    print(f"{'='*60}")
    
    wb = load_workbook(filepath)
    sheet = wb.active
    
    # 分析前10行（表头区域）
    print("\n表头区域结构（前10行）:")
    print("-" * 80)
    
    max_col = sheet.max_column
    print(f"总列数: {max_col}")
    
    # 获取列宽信息
    print("\n列宽信息:")
    total_width = 0
    col_widths = []
    for col in range(1, min(max_col + 1, 50)):
        col_letter = get_column_letter(col)
        width = sheet.column_dimensions[col_letter].width or 8.43  # 默认宽度
        col_widths.append((col_letter, width))
        total_width += width
    
    print(f"前{len(col_widths)}列宽度: ", end="")
    for letter, width in col_widths[:10]:
        print(f"{letter}:{width:.1f} ", end="")
    print("...")
    print(f"总宽度(前{len(col_widths)}列): {total_width:.1f}")
    
    # 获取行高信息
    print("\n行高信息（前10行）:")
    for row in range(1, 11):
        height = sheet.row_dimensions[row].height or 15  # 默认行高
        print(f"  行{row}: {height:.1f}pt")
    
    # 分析合并单元格（表头区域）
    print("\n表头区域合并单元格:")
    header_merges = []
    for merged_range in sheet.merged_cells.ranges:
        if merged_range.min_row <= 10:
            header_merges.append(str(merged_range))
    for merge in sorted(header_merges)[:20]:
        print(f"  {merge}")
    if len(header_merges) > 20:
        print(f"  ... 还有 {len(header_merges) - 20} 个合并区域")
    
    # 分析表头内容
    print("\n表头内容（前6行）:")
    for row in range(1, 7):
        row_content = []
        for col in range(1, min(max_col + 1, 15)):
            cell = sheet.cell(row=row, column=col)
            if cell.value:
                row_content.append(f"{get_column_letter(col)}{row}:{str(cell.value)[:15]}")
        if row_content:
            print(f"  行{row}: {', '.join(row_content)}")
    
    # 建议签章放置位置
    print("\n" + "=" * 40)
    print("【签章放置位置建议】")
    print("=" * 40)
    
    # MA章放在左上角（A1区域）
    # 估算合适大小：假设1列约7个字符宽≈50像素，1行≈20像素
    # MA章按比例缩放后约 150×107 像素，大约需要 3列 × 5行
    print(f"MA章（左侧）:")
    print(f"  起始位置: A1 (col=0, row=0)")
    print(f"  建议缩放: 0.15-0.20")
    print(f"  预估覆盖: 约3-4列 × 4-5行")
    
    # 检验检测章放在右侧
    right_col = max_col - 4 if max_col > 10 else max_col - 2
    print(f"检验检测专用章（右侧）:")
    print(f"  起始位置: {get_column_letter(right_col)}1 (col={right_col-1}, row=0)")
    print(f"  建议缩放: 0.12-0.15 (圆形章可稍小)")
    print(f"  预估覆盖: 约4-5列 × 4-5行")
    
    wb.close()
    return {
        'type': 'xlsx',
        'max_col': max_col,
        'ma_position': (0, 0),
        'inspection_position': (right_col - 1, 0)
    }

def analyze_xls_template(filepath):
    """分析XLS格式模板"""
    print(f"\n{'='*60}")
    print(f"分析模板: {os.path.basename(filepath)}")
    print(f"格式: XLS (HSSF)")
    print(f"{'='*60}")
    
    wb = xlrd.open_workbook(filepath, formatting_info=True)
    sheet = wb.sheet_by_index(0)
    
    print(f"\n总行数: {sheet.nrows}, 总列数: {sheet.ncols}")
    
    # 获取列宽信息（xlrd中列宽单位是1/256个字符宽度）
    print("\n列宽信息（前15列）:")
    col_widths = []
    for col in range(min(sheet.ncols, 15)):
        width = sheet.colinfo_map.get(col)
        if width:
            # 转换为字符宽度
            char_width = width.width / 256
            col_widths.append(char_width)
            col_letter = chr(65 + col) if col < 26 else chr(64 + col // 26) + chr(65 + col % 26)
            print(f"  {col_letter}: {char_width:.1f}字符 ({width.width}单位)")
        else:
            col_widths.append(8.43)  # 默认
            col_letter = chr(65 + col) if col < 26 else chr(64 + col // 26) + chr(65 + col % 26)
            print(f"  {col_letter}: 8.43字符 (默认)")
    
    # 获取行高信息
    print("\n行高信息（前10行）:")
    for row in range(min(10, sheet.nrows)):
        row_info = sheet.rowinfo_map.get(row)
        height = row_info.height / 20 if row_info else 15  # 转换为点
        print(f"  行{row+1}: {height:.1f}pt")
    
    # 分析合并单元格
    print("\n表头区域合并单元格:")
    header_merges = []
    for merge in sheet.merged_cells:
        rlo, rhi, clo, chi = merge
        if rlo < 10:  # 只看前10行
            header_merges.append(f"{chr(65+clo)}{rlo+1}:{chr(65+chi-1)}{rhi}")
    for merge in sorted(header_merges)[:15]:
        print(f"  {merge}")
    if len(header_merges) > 15:
        print(f"  ... 还有 {len(header_merges) - 15} 个合并区域")
    
    # 分析表头内容
    print("\n表头内容（前6行）:")
    for row in range(min(6, sheet.nrows)):
        row_content = []
        for col in range(min(sheet.ncols, 15)):
            cell_value = sheet.cell_value(row, col)
            if cell_value:
                col_letter = chr(65 + col) if col < 26 else chr(64 + col // 26) + chr(65 + col % 26)
                row_content.append(f"{col_letter}{row+1}:{str(cell_value)[:15]}")
        if row_content:
            print(f"  行{row+1}: {', '.join(row_content)}")
    
    # 建议签章放置位置
    print("\n" + "=" * 40)
    print("【签章放置位置建议】")
    print("=" * 40)
    
    print(f"MA章（左侧）:")
    print(f"  起始位置: A1 (col=0, row=0)")
    print(f"  建议缩放: 0.15-0.20")
    
    right_col = sheet.ncols - 4 if sheet.ncols > 10 else sheet.ncols - 2
    col_letter = chr(65 + right_col) if right_col < 26 else chr(64 + right_col // 26) + chr(65 + right_col % 26)
    print(f"检验检测专用章（右侧）:")
    print(f"  起始位置: {col_letter}1 (col={right_col}, row=0)")
    print(f"  建议缩放: 0.12-0.15")
    
    return {
        'type': 'xls',
        'ncols': sheet.ncols,
        'nrows': sheet.nrows,
        'ma_position': (0, 0),
        'inspection_position': (right_col, 0)
    }

def main():
    print("=" * 60)
    print("电子签章放置位置分析工具")
    print("=" * 60)
    
    # 签章图片信息
    print("\n【签章图片信息】")
    print(f"  MA章: 948×678 像素, 纵横比 1.40")
    print(f"  检验检测专用章: 1003×924 像素, 纵横比 1.09")
    
    # 获取当前目录下所有模板
    template_dir = os.path.dirname(os.path.abspath(__file__))
    templates = []
    
    for f in os.listdir(template_dir):
        if f.endswith('.xlsx'):
            templates.append((os.path.join(template_dir, f), 'xlsx'))
        elif f.endswith('.xls') and not f.startswith('~'):
            templates.append((os.path.join(template_dir, f), 'xls'))
    
    print(f"\n找到 {len(templates)} 个模板文件:")
    for path, fmt in templates:
        print(f"  - {os.path.basename(path)} ({fmt})")
    
    # 分析每个模板
    results = {}
    for filepath, fmt in templates:
        try:
            if fmt == 'xlsx':
                result = analyze_xlsx_template(filepath)
            else:
                result = analyze_xls_template(filepath)
            results[os.path.basename(filepath)] = result
        except Exception as e:
            print(f"\n分析 {os.path.basename(filepath)} 时出错: {e}")
    
    # 汇总建议
    print("\n" + "=" * 60)
    print("【汇总：各模板签章放置建议】")
    print("=" * 60)
    print(f"\n{'模板名称':<35} {'格式':<6} {'MA章位置':<15} {'检验章位置':<15}")
    print("-" * 75)
    for name, info in results.items():
        ma_col, ma_row = info['ma_position']
        ins_col, ins_row = info['inspection_position']
        ma_letter = chr(65 + ma_col) if ma_col < 26 else chr(64 + ma_col // 26) + chr(65 + ma_col % 26)
        ins_letter = chr(65 + ins_col) if ins_col < 26 else chr(64 + ins_col // 26) + chr(65 + ins_col % 26)
        print(f"{name:<35} {info['type']:<6} {ma_letter}{ma_row+1} (col={ma_col}){'':<4} {ins_letter}{ins_row+1} (col={ins_col})")
    
    print("\n【通用建议缩放比例】")
    print("  MA章: 0.15 - 0.20")
    print("  检验检测专用章: 0.12 - 0.15")
    print("\n分析完成！")

if __name__ == '__main__':
    main()
