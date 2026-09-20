#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
Excel模板结构分析工具
快速分析Excel模板的分页打印参数
"""

import xlrd
import sys

def analyze_template_structure(file_path):
    """分析模板结构并输出关键参数"""
    
    print("=" * 80)
    print("Excel模板分页结构分析")
    print("=" * 80)
    
    try:
        workbook = xlrd.open_workbook(file_path, formatting_info=True)
        sheet = workbook.sheet_by_index(0)
        
        print(f"\n📊 基本信息:")
        print(f"   工作表名: {sheet.name}")
        print(f"   总行数: {sheet.nrows}")
        print(f"   总列数: {sheet.ncols}")
        print(f"   合并单元格数量: {len(sheet.merged_cells)}")
        
        print(f"\n📋 行内容预览 (前35行):")
        print("-" * 80)
        
        for row_idx in range(min(35, sheet.nrows)):
            values = sheet.row_values(row_idx)
            # 过滤空白单元格并限制长度
            content = " | ".join([str(v)[:20] for v in values if str(v).strip()])
            
            if content:
                print(f"   行 {row_idx+1:2d} (0-idx:{row_idx:2d}): {content}")
        
        print("\n" + "=" * 80)
        print("📝 手动确定分页参数:")
        print("=" * 80)
        print("""
根据上面的内容预览,请手动确定以下参数:

1. 表头结束行 (headerEndRow):
   - 找到列标题行,比如"试样编号"、"钻孔编号"等
   - 该行就是表头的最后一行
   - 示例: 如果列标题在Excel第8行,则 headerEndRow = 7 (0-indexed)

2. 数据起始行 (dataStartRow):  
   - 列标题下一行就是数据起始行
   - 示例: 如果列标题在第8行,则 dataStartRow = 8 (0-indexed)

3. 数据行数 (rowsPerPage):
   - 模板中预留的数据行数量
   - 从第一行数据到最后一行数据(不包括页脚)
   - 示例: 如果数据占用第9-28行(Excel),则 rowsPerPage = 20

4. 页脚起始行 (footerStartRow):
   - 审核、备注等信息开始的行
   - 示例: 如果页脚从Excel第29行开始,则 footerStartRow = 28 (0-indexed)

5. 页脚行数 (footerRows):
   - 页脚占用的行数
   - 示例: 如果页脚占用第29-33行,则 footerRows = 5
        """)
        
        print("\n" + "=" * 80)
        print("💻 Java代码参数示例:")
        print("=" * 80)
        print("""
// 根据模板结构设置以下参数
private int getDataStartRow(int templateType) {
    return 8;  // 数据起始行 (0-indexed)
}

private int getRowsPerPage(int templateType) {
    return 20;  // 每页数据行数
}

private int getFooterStartRow(int templateType) {
    return 28;  // 页脚起始行 (0-indexed)
}

private int getFooterRows(int templateType) {
    return 5;  // 页脚行数
}

// 复制范围计算
int copyStartRow = getDataStartRow(templateType);  // 8
int copyEndRow = getFooterStartRow(templateType) + getFooterRows(templateType) - 1;  // 32
int copyRowCount = copyEndRow - copyStartRow + 1;  // 25行 (20行数据 + 5行页脚)
        """)
        
        print("\n" + "=" * 80)
        print("🔍 合并单元格信息 (前30个):")
        print("=" * 80)
        
        for idx, (rlo, rhi, clo, chi) in enumerate(list(sheet.merged_cells)[:30], 1):
            try:
                value = sheet.cell_value(rlo, clo)
                value_str = str(value)[:30] if value else "(空)"
            except:
                value_str = "(无法读取)"
            
            print(f"   [{idx:2d}] Excel行{rlo+1:2d}-{rhi:2d} × 列{clo+1:2d}-{chi:2d} "
                  f"(0-idx: 行{rlo:2d}-{rhi-1:2d}, 列{clo:2d}-{chi-1:2d}) | {value_str}")
        
        if len(sheet.merged_cells) > 30:
            print(f"   ... 还有 {len(sheet.merged_cells) - 30} 个合并单元格")
        
        print("\n" + "=" * 80)
        print("✅ 分析完成!")
        print("=" * 80)
        
    except Exception as e:
        print(f"\n❌ 分析失败: {e}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    template_path = r"d:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——地铁.xls"
    
    if len(sys.argv) > 1:
        template_path = sys.argv[1]
    
    print(f"\n分析模板: {template_path}\n")
    analyze_template_structure(template_path)
