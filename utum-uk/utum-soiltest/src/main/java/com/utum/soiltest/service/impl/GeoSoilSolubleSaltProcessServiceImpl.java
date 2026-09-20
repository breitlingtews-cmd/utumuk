package com.utum.soiltest.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.soiltest.mapper.GeoSoilSolubleSaltProcessMapper;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.service.IGeoSoilSolubleSaltProcessService;
import com.utum.soiltest.util.SoilSolubleSaltProcessCalculator;
import com.utum.soiltest.util.WaterSoilProcessInputCalculator;
import com.utum.soiltest.util.WaterSoilDilutionFactorHelper;
import com.utum.common.exception.ServiceException;

/**
 * 土的易溶盐试验过程数据Service业务层处理
 * 
 * @author utum
 * @date 2025-12-30
 */
@Service
public class GeoSoilSolubleSaltProcessServiceImpl implements IGeoSoilSolubleSaltProcessService {
    
    @Autowired
    private GeoSoilSolubleSaltProcessMapper geoSoilSolubleSaltProcessMapper;

    /**
     * 查询土的易溶盐试验过程数据
     * 
     * @param id 主键
     * @return 土的易溶盐试验过程数据
     */
    @Override
    public GeoSoilSolubleSaltProcess selectGeoSoilSolubleSaltProcessById(String id) {
        return geoSoilSolubleSaltProcessMapper.selectGeoSoilSolubleSaltProcessById(id);
    }

    /**
     * 查询土的易溶盐试验过程数据列表
     * 
     * @param geoSoilSolubleSaltProcess 土的易溶盐试验过程数据
     * @return 土的易溶盐试验过程数据
     */
    @Override
    public List<GeoSoilSolubleSaltProcess> selectGeoSoilSolubleSaltProcessList(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess) {
        return geoSoilSolubleSaltProcessMapper.selectGeoSoilSolubleSaltProcessList(geoSoilSolubleSaltProcess);
    }

    /**
     * 根据样品ID查询
     * 
     * @param sampleId 样品ID
     * @return 土的易溶盐试验过程数据
     */
    @Override
    public GeoSoilSolubleSaltProcess selectBySampleId(String sampleId) {
        return geoSoilSolubleSaltProcessMapper.selectBySampleId(sampleId);
    }

    @Override
    public GeoSoilSolubleSaltProcess selectBySamplingId(String samplingId) {
        return geoSoilSolubleSaltProcessMapper.selectBySamplingId(samplingId);
    }

    /**
     * 新增土的易溶盐试验过程数据
     * 
     * @param geoSoilSolubleSaltProcess 土的易溶盐试验过程数据
     * @return 结果
     */
    @Override
    public int insertGeoSoilSolubleSaltProcess(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess) {
        if (geoSoilSolubleSaltProcess.getSampleId() != null
                && geoSoilSolubleSaltProcessMapper.selectBySamplingId(geoSoilSolubleSaltProcess.getSampleId()) != null) {
            throw new ServiceException("该取样已存在土易溶盐过程数据，请直接编辑");
        }
        WaterSoilDilutionFactorHelper.normalize(geoSoilSolubleSaltProcess);
        WaterSoilProcessInputCalculator.fillWaterContent(geoSoilSolubleSaltProcess);
        SoilSolubleSaltProcessCalculator.fillCalculatedFields(geoSoilSolubleSaltProcess);
        return geoSoilSolubleSaltProcessMapper.insertGeoSoilSolubleSaltProcess(geoSoilSolubleSaltProcess);
    }

    /**
     * 修改土的易溶盐试验过程数据
     * 
     * @param geoSoilSolubleSaltProcess 土的易溶盐试验过程数据
     * @return 结果
     */
    @Override
    public int updateGeoSoilSolubleSaltProcess(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess) {
        WaterSoilDilutionFactorHelper.normalize(geoSoilSolubleSaltProcess);
        WaterSoilProcessInputCalculator.fillWaterContent(geoSoilSolubleSaltProcess);
        SoilSolubleSaltProcessCalculator.fillCalculatedFields(geoSoilSolubleSaltProcess);
        return geoSoilSolubleSaltProcessMapper.updateGeoSoilSolubleSaltProcess(geoSoilSolubleSaltProcess);
    }

    /**
     * 批量删除土的易溶盐试验过程数据
     * 
     * @param ids 需要删除的数据主键
     * @return 结果
     */
    @Override
    public int deleteGeoSoilSolubleSaltProcessByIds(String[] ids) {
        return geoSoilSolubleSaltProcessMapper.deleteGeoSoilSolubleSaltProcessByIds(ids);
    }

    /**
     * 删除土的易溶盐试验过程数据信息
     * 
     * @param id 主键
     * @return 结果
     */
    @Override
    public int deleteGeoSoilSolubleSaltProcessById(String id) {
        return geoSoilSolubleSaltProcessMapper.deleteGeoSoilSolubleSaltProcessById(id);
    }
}
