# -*- coding: utf-8 -*-
"""
使用openpyxl精简xls模板
由于openpyxl不支持xls，先转换为xlsx再处理
"""
import os
import shutil

# 首先尝试使用xlrd+xlwt直接创建精简版本
from xlrd import open_workbook
import xlwt

def create_minimal_template(src_path, dst_path, keep_rows=33):
    """
    从源文件创建精简模板
    保留前N行的所有内容和格式
    """
    print('=' * 60)
    print('创建精简Excel模板')
    print('=' * 60)
    print('源文件:', src_path)
    print('目标文件:', dst_path)
    print('保留行数:', keep_rows)
    print()
    
    # 读取源文件
    rb = open_workbook(src_path, formatting_info=True)
    rs = rb.sheet_by_index(0)
    
    print('原始行数:', rs.nrows)
    print('原始列数:', rs.ncols)
    print()
    
    # 创建新工作簿
    wb = xlwt.Workbook(encoding='utf-8')
    ws = wb.add_sheet(rs.name, cell_overwrite_ok=True)
    
    # 复制列宽
    print('复制列宽...')
    for col_idx in range(rs.ncols):
        if col_idx in rs.colinfo_map:
            col_info = rs.colinfo_map[col_idx]
            ws.col(col_idx).width = col_info.width
    
    # 复制行高和单元格（只复制前keep_rows行）
    print('复制行数据...')
    for row_idx in range(keep_rows):
        # 复制行高
        if row_idx in rs.rowinfo_map:
            row_info = rs.rowinfo_map[row_idx]
            ws.row(row_idx).height = row_info.height
            ws.row(row_idx).height_mismatch = True
        
        # 复制单元格值
        for col_idx in range(rs.ncols):
            cell = rs.cell(row_idx, col_idx)
            if cell.ctype == 1:  # 文本
                ws.write(row_idx, col_idx, cell.value)
            elif cell.ctype == 2:  # 数字
                ws.write(row_idx, col_idx, cell.value)
    
    # 复制合并单元格（只复制在范围内的）
    print('复制合并单元格...')
    merge_count = 0
    for rlo, rhi, clo, chi in rs.merged_cells:
        # 检查是否完全在保留范围内
        if rhi <= keep_rows:
            try:
                # 获取左上角单元格的值
                value = rs.cell_value(rlo, clo)
                # xlwt的write_merge: row1, row2, col1, col2
                # 注意: merged_cells返回的是[rlo, rhi), [clo, chi)
                ws.write_merge(rlo, rhi-1, clo, chi-1, value)
                merge_count += 1
            except Exception as e:
                # 如果合并区域已存在，忽略错误
                pass
    print('复制了', merge_count, '个合并单元格')
    
    # 保存
    print()
    print('保存文件...')
    wb.save(dst_path)
    
    # 检查文件大小
    src_size = os.path.getsize(src_path) / 1024
    dst_size = os.path.getsize(dst_path) / 1024
    print()
    print('=' * 60)
    print('结果')
    print('=' * 60)
    print('原始文件大小: %.1f KB' % src_size)
    print('精简文件大小: %.1f KB' % dst_size)
    print('压缩比例: %.1f%%' % (dst_size / src_size * 100))
    print()
    print('完成！请用Excel打开验证:', dst_path)
    print()
    print('注意: xlwt有一些限制，可能丢失部分样式。')
    print('建议: 用Excel打开精简版文件，手动调整样式后另存为。')


if __name__ == '__main__':
    src = r'd:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——地铁.xls'
    dst = r'd:\MyProject\gdadri\utum-uk\utum-soiltest\src\main\resources\template\岩石-单轴抗压试验报告表——地铁-精简版.xls'
    
    # 保留33行（一页完整结构）
    create_minimal_template(src, dst, keep_rows=33)
