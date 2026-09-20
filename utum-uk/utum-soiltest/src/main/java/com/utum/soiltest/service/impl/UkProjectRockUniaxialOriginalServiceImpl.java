package com.utum.soiltest.service.impl;

import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import com.utum.soiltest.domain.vo.RockUniaxialOriginalExcelData;
import com.utum.soiltest.listener.RockUniaxialOriginalListener;
import com.utum.soiltest.mapper.UkProjectRockUniaxialOriginalMapper;
import com.utum.soiltest.service.IUkProjectRockUniaxialOriginalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 岩石单轴抗压试验数据表-原始记录Service业务层处理
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Service
public class UkProjectRockUniaxialOriginalServiceImpl implements IUkProjectRockUniaxialOriginalService 
{
    @Autowired
    private UkProjectRockUniaxialOriginalMapper ukProjectRockUniaxialOriginalMapper;

    /**
     * 查询岩石单轴抗压试验数据
     * 
     * @param id 主键
     * @return 岩石单轴抗压试验数据
     */
    @Override
    public UkProjectRockUniaxialOriginal selectUkProjectRockUniaxialOriginalById(String id)
    {
        return ukProjectRockUniaxialOriginalMapper.selectUkProjectRockUniaxialOriginalById(id);
    }

    /**
     * 查询岩石单轴抗压试验数据列表
     * 
     * @param ukProjectRockUniaxialOriginal 查询条件
     * @return 岩石单轴抗压试验数据集合
     */
    @Override
    public List<UkProjectRockUniaxialOriginal> selectUkProjectRockUniaxialOriginalList(UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal)
    {
        return ukProjectRockUniaxialOriginalMapper.selectUkProjectRockUniaxialOriginalList(ukProjectRockUniaxialOriginal);
    }

    /**
     * 新增岩石单轴抗压试验数据
     * 
     * @param ukProjectRockUniaxialOriginal 岩石单轴抗压试验数据
     * @return 结果
     */
    @Override
    public int insertUkProjectRockUniaxialOriginal(UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal)
    {
        ukProjectRockUniaxialOriginal.setCreateTime(DateUtils.getnowDate());
        if (ukProjectRockUniaxialOriginal.getId() == null) {
            ukProjectRockUniaxialOriginal.setId(IdUtils.fastSimpleUUID());
        }
        return ukProjectRockUniaxialOriginalMapper.insertUkProjectRockUniaxialOriginal(ukProjectRockUniaxialOriginal);
    }

    /**
     * 修改岩石单轴抗压试验数据
     * 
     * @param ukProjectRockUniaxialOriginal 岩石单轴抗压试验数据
     * @return 结果
     */
    @Override
    public int updateUkProjectRockUniaxialOriginal(UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal)
    {
        ukProjectRockUniaxialOriginal.setUpdateTime(DateUtils.getnowDate());
        return ukProjectRockUniaxialOriginalMapper.updateUkProjectRockUniaxialOriginal(ukProjectRockUniaxialOriginal);
    }

    /**
     * 批量删除岩石单轴抗压试验数据
     * 
     * @param ids 需要删除的主键
     * @return 结果
     */
    @Override
    public int deleteUkProjectRockUniaxialOriginalByIds(String[] ids)
    {
        return ukProjectRockUniaxialOriginalMapper.deleteUkProjectRockUniaxialOriginalByIds(ids);
    }

    /**
     * 删除岩石单轴抗压试验数据
     * 
     * @param id 主键
     * @return 结果
     */
    @Override
    public int deleteUkProjectRockUniaxialOriginalById(String id)
    {
        return ukProjectRockUniaxialOriginalMapper.deleteUkProjectRockUniaxialOriginalById(id);
    }

    /**
     * 导入岩石单轴抗压试验数据
     * 
     * @param file Excel文件
     * @param projectId 项目ID
     * @param entrustId 委托ID
     * @return 导入结果信息
     */
    @Override
    public String importData(org.springframework.web.multipart.MultipartFile file, String projectId, String entrustId)
    {
        try {
            // 如果指定了委托ID，先删除该委托下的已有数据（实现覆盖）
            if (entrustId != null && !entrustId.isEmpty()) {
                ukProjectRockUniaxialOriginalMapper.deleteByEntrustId(entrustId);
            }
            
            // 获取当前登录用户ID
            String userId = String.valueOf(SecurityUtils.getUserId());
            RockUniaxialOriginalListener listener = new RockUniaxialOriginalListener(ukProjectRockUniaxialOriginalMapper, projectId, userId, entrustId);
            
            // 使用 EasyExcel 读取文件
            com.alibaba.excel.EasyExcel.read(file.getInputStream(), RockUniaxialOriginalExcelData.class, listener)
                    .sheet()
                    .headRowNumber(4) // 从第5行开始读取数据
                    .doRead();
            
            int successCount = listener.getSuccessCount();
            int failCount = listener.getFailCount();
            
            if (failCount > 0) {
                return String.format("导入完成，成功导入 %d 条，失败 %d 条", successCount, failCount);
            } else {
                return String.format("导入成功，共导入 %d 条数据", successCount);
            }
        } catch (java.io.IOException e) {
            throw new RuntimeException("文件读取失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据项目ID删除岩石单轴抗压试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    @Override
    public int deleteByProjectId(String projectId)
    {
        return ukProjectRockUniaxialOriginalMapper.deleteByProjectId(projectId);
    }

    @Override
    public int deleteByEntrustId(String entrustId)
    {
        return ukProjectRockUniaxialOriginalMapper.deleteByEntrustId(entrustId);
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> selectDistinctEntrustByProjectId(String projectId)
    {
        return ukProjectRockUniaxialOriginalMapper.selectDistinctEntrustByProjectId(projectId);
    }
}
