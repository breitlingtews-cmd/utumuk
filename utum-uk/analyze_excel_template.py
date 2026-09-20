#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
Excel模板分页打印分析工具
分析Excel模板的打印设置、合并单元格、数据区域等信息
"""

import xlrd
from xlrd import open_workbook
from xlrd.formatting import XF
import json

def analyze_excel_template(file_path):
    """
    分析Excel模板的结构和打印设置
    """
    print(f"正在分析模板: {file_path}\n")
    print("=" * 80)
    
    # 打开工作簿
    workbook = open_workbook(file_path, formatting_info=True)
    
    for sheet_idx, sheet in enumerate(workbook.sheets()):
        print(f"\n【工作表 {sheet_idx + 1}: {sheet.name}】")
        print("-" * 80)
        
        # 1. 基本信息
        print(f"\n1. 基本信息:")
        print(f"   - 总行数: {sheet.nrows}")
        print(f"   - 总列数: {sheet.ncols}")
        
        # 2. 合并单元格信息
        print(f"\n2. 合并单元格信息 (共 {len(sheet.merged_cells)} 个):")
        if sheet.merged_cells:
            for idx, (rlo, rhi, clo, chi) in enumerate(sheet.merged_cells, 1):
                cell_value = sheet.cell_value(rlo, clo) if rlo < sheet.nrows and clo < sheet.ncols else ""
                print(f"   [{idx}] 行{rlo+1}-{rhi} × 列{clo+1}-{chi} | 内容: {str(cell_value)[:30]}")
        
        # 3. 打印设置分析
        print(f"\n3. 打印设置:")
        
        # 获取打印区域
        try:
            print(f"   - 默认列宽: {sheet.defcolwidth if hasattr(sheet, 'defcolwidth') else '未知'}")
            print(f"   - 默认行高: {sheet.default_row_height if hasattr(sheet, 'default_row_height') else '未知'}")
        except:
            print(f"   - 打印设置信息不可用")
        
        # 分析列宽
        print(f"\n4. 列宽设置:")
        for col in range(min(20, sheet.ncols)):  # 只显示前20列
            if col in sheet.colinfo_map:
                col_info = sheet.colinfo_map[col]
                print(f"   列 {col+1}: 宽度={col_info.width/256:.2f}")
        
        # 分析行高
        print(f"\n5. 行高设置:")
        significant_rows = []
        default_height = getattr(sheet, 'default_row_height', 256) if hasattr(sheet, 'default_row_height') else 256
        for row in range(sheet.nrows):
            if row in sheet.rowinfo_map:
                row_info = sheet.rowinfo_map[row]
                if row_info.height != default_height:
                    significant_rows.append((row + 1, row_info.height / 20))
        
        if significant_rows:
            print(f"   发现 {len(significant_rows)} 个非默认高度的行:")
            for row_num, height in significant_rows[:20]:  # 只显示前20个
                print(f"   行 {row_num}: 高度={height:.2f} 磅")
        
        # 6. 内容分析 - 识别表头、数据区、表尾
        print(f"\n6. 内容区域分析:")
        
        # 扫描非空行
        non_empty_rows = []
        for row in range(sheet.nrows):
            row_values = sheet.row_values(row)
            if any(str(val).strip() for val in row_values):
                non_empty_rows.append(row)
        
        if non_empty_rows:
            print(f"   - 非空行范围: 第 {non_empty_rows[0]+1} 行 到 第 {non_empty_rows[-1]+1} 行")
            print(f"   - 总共 {len(non_empty_rows)} 个非空行")
        
        # 分析表头区域（通常在前几行）
        print(f"\n   【表头区域分析】(前10行):")
        for row in range(min(10, sheet.nrows)):
            row_values = sheet.row_values(row)
            content = " | ".join([str(v)[:20] for v in row_values if str(v).strip()])
            if content:
                print(f"   行 {row+1}: {content}")
        
        # 7. 识别可重复的数据行区域
        print(f"\n7. 数据行模式识别:")
        print(f"   提示: 需要根据模板特征手动确定可重复的数据行区域")
        
        # 分析中间部分（可能是数据区）
        if sheet.nrows > 20:
            print(f"\n   【中间区域示例】(行11-20):")
            for row in range(10, min(20, sheet.nrows)):
                row_values = sheet.row_values(row)
                content = " | ".join([str(v)[:20] for v in row_values if str(v).strip()])
                if content:
                    print(f"   行 {row+1}: {content}")
        
        # 分析尾部
        if sheet.nrows > 10:
            print(f"\n   【表尾区域】(最后5行):")
            for row in range(max(0, sheet.nrows - 5), sheet.nrows):
                row_values = sheet.row_values(row)
                content = " | ".join([str(v)[:20] for v in row_values if str(v).strip()])
                if content:
                    print(f"   行 {row+1}: {content}")
        
        # 8. 分页建议
        print(f"\n8. 分页打印建议:")
        print(f"""
   【方案概述】
   1. 确定固定区域:
      - 表头区域: 通常是前N行（包含标题、表头信息等）
      - 数据行区域: 中间可重复的数据行模板
      - 表尾区域: 最后几行（签名、日期等）
   
   2. 分页策略:
      - 第1页: 表头 + 数据行(N条) + 表尾
      - 第2页及后续: 数据行(M条) + 表尾
      或
      - 每页: 表头 + 数据行(M条) + 表尾
   
   3. 实现步骤:
      a) 复制模板sheet作为基础
      b) 根据数据量计算需要的总行数
      c) 插入足够的行来容纳所有数据
      d) 复制数据行的格式（包括合并单元格、样式）
      e) 填充数据
      f) 设置打印分页符（HPageBreak）在适当位置
        """)
        
        print("\n" + "=" * 80)

def generate_pagination_example():
    """
    生成分页打印的示例代码
    """
    example_code = '''
# 使用Apache POI实现分页打印的Java示例代码

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import java.util.List;

public class ExcelPaginationExample {
    
    /**
     * 实现分页打印
     * @param templatePath 模板文件路径
     * @param dataList 数据列表
     * @param headerEndRow 表头结束行（0-based）
     * @param dataRowTemplate 数据行模板行号（0-based）
     * @param footerStartRow 表尾开始行（0-based）
     * @param rowsPerPage 每页数据行数
     */
    public void generatePaginatedReport(
            String templatePath, 
            List<DataObject> dataList,
            int headerEndRow,
            int dataRowTemplate,
            int footerStartRow,
            int rowsPerPage) {
        
        // 1. 加载模板
        Workbook workbook = WorkbookFactory.create(new File(templatePath));
        Sheet sheet = workbook.getSheetAt(0);
        
        // 2. 计算需要插入的行数
        int totalDataRows = dataList.size();
        int templateDataRows = footerStartRow - dataRowTemplate;
        int rowsToInsert = totalDataRows - templateDataRows;
        
        if (rowsToInsert > 0) {
            // 3. 在数据区域后插入新行
            sheet.shiftRows(footerStartRow, sheet.getLastRowNum(), rowsToInsert, true, false);
            
            // 4. 复制数据行样式和合并单元格
            for (int i = 0; i < rowsToInsert; i++) {
                int sourceRow = dataRowTemplate;
                int targetRow = dataRowTemplate + templateDataRows + i;
                copyRow(sheet, sourceRow, targetRow);
            }
        }
        
        // 5. 填充数据
        for (int i = 0; i < dataList.size(); i++) {
            int rowIndex = dataRowTemplate + i;
            fillDataRow(sheet.getRow(rowIndex), dataList.get(i));
        }
        
        // 6. 设置分页符
        int currentRow = headerEndRow + 1;
        while (currentRow < sheet.getLastRowNum()) {
            currentRow += rowsPerPage;
            if (currentRow < sheet.getLastRowNum()) {
                sheet.setRowBreak(currentRow - 1);
            }
        }
        
        // 7. 设置打印区域
        String printArea = "$A$1:$" + getColumnLetter(sheet.getRow(0).getLastCellNum() - 1) 
                          + "$" + (sheet.getLastRowNum() + 1);
        workbook.setPrintArea(0, printArea);
        
        // 8. 保存文件
        // workbook.write(outputStream);
    }
    
    /**
     * 复制行（包括样式和合并单元格）
     */
    private void copyRow(Sheet sheet, int sourceRowNum, int targetRowNum) {
        Row sourceRow = sheet.getRow(sourceRowNum);
        Row targetRow = sheet.createRow(targetRowNum);
        
        if (sourceRow == null) return;
        
        // 复制行高
        targetRow.setHeight(sourceRow.getHeight());
        
        // 复制每个单元格
        for (int i = 0; i < sourceRow.getLastCellNum(); i++) {
            Cell sourceCell = sourceRow.getCell(i);
            if (sourceCell != null) {
                Cell targetCell = targetRow.createCell(i);
                copyCellStyle(sourceCell, targetCell);
            }
        }
        
        // 复制合并单元格
        for (CellRangeAddress mergedRegion : sheet.getMergedRegions()) {
            if (mergedRegion.getFirstRow() == sourceRowNum) {
                CellRangeAddress newMergedRegion = new CellRangeAddress(
                    targetRowNum,
                    targetRowNum + (mergedRegion.getLastRow() - mergedRegion.getFirstRow()),
                    mergedRegion.getFirstColumn(),
                    mergedRegion.getLastColumn()
                );
                sheet.addMergedRegion(newMergedRegion);
            }
        }
    }
    
    /**
     * 复制单元格样式
     */
    private void copyCellStyle(Cell sourceCell, Cell targetCell) {
        targetCell.setCellStyle(sourceCell.getCellStyle());
        // 不复制内容，只复制格式
    }
    
    private String getColumnLetter(int column) {
        StringBuilder sb = new StringBuilder();
        while (column >= 0) {
            sb.insert(0, (char)('A' + (column % 26)));
            column = column / 26 - 1;
        }
        return sb.toString();
    }
}
'''
    
    print("\n" + "=" * 80)
    print("【分页打印实现示例代码】")
    print("=" * 80)
    print(example_code)

if __name__ == "__main__":
    # 模板文件路径
    template_path = r"d:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——地铁.xls"
    
    try:
        # 分析模板
        analyze_excel_template(template_path)
        
        # 显示示例代码
        generate_pagination_example()
        
        print("\n" + "=" * 80)
        print("【总结】")
        print("=" * 80)
        print("""
分页打印的关键步骤:
1. 分析模板，识别三个区域: 表头、数据行模板、表尾
2. 根据数据量计算需要插入的行数
3. 在适当位置插入行，并复制数据行的格式（样式、合并单元格）
4. 填充数据到对应的单元格
5. 在每页的结束位置设置分页符（Sheet.setRowBreak()）
6. 设置打印区域（Workbook.setPrintArea()）

注意事项:
- 不修改模板的布局结构，只是复制已有的行格式
- 保持所有的合并单元格设置
- 保持所有的样式（边框、字体、对齐方式等）
- 使用Excel的分页符功能实现打印分页
        """)
        
    except Exception as e:
        print(f"分析出错: {str(e)}")
        import traceback
        traceback.print_exc()
