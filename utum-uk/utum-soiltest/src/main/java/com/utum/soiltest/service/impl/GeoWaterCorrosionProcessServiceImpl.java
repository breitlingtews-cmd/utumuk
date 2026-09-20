package com.utum.soiltest.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.soiltest.mapper.GeoWaterCorrosionProcessMapper;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import com.utum.soiltest.service.IGeoWaterCorrosionProcessService;
import com.utum.soiltest.util.WaterCorrosionAlkalinityCalculator;
import com.utum.soiltest.util.WaterSoilDilutionFactorHelper;
import com.utum.common.exception.ServiceException;

/**
 * 水腐蚀性试验过程数据Service业务层处理
 * 
 * @author utum
 * @date 2025-12-29
 */
@Service
public class GeoWaterCorrosionProcessServiceImpl implements IGeoWaterCorrosionProcessService {
    
    @Autowired
    private GeoWaterCorrosionProcessMapper geoWaterCorrosionProcessMapper;

    /**
     * 查询水腐蚀性试验过程数据
     * 
     * @param id 主键
     * @return 水腐蚀性试验过程数据
     */
    @Override
    public GeoWaterCorrosionProcess selectGeoWaterCorrosionProcessById(String id) {
        return geoWaterCorrosionProcessMapper.selectGeoWaterCorrosionProcessById(id);
    }

    /**
     * 查询水腐蚀性试验过程数据列表
     * 
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 水腐蚀性试验过程数据
     */
    @Override
    public List<GeoWaterCorrosionProcess> selectGeoWaterCorrosionProcessList(GeoWaterCorrosionProcess geoWaterCorrosionProcess) {
        return geoWaterCorrosionProcessMapper.selectGeoWaterCorrosionProcessList(geoWaterCorrosionProcess);
    }

    /**
     * 根据样品ID查询
     * 
     * @param sampleId 样品ID
     * @return 水腐蚀性试验过程数据
     */
    @Override
    public GeoWaterCorrosionProcess selectBySampleId(String sampleId) {
        return geoWaterCorrosionProcessMapper.selectBySampleId(sampleId);
    }

    @Override
    public GeoWaterCorrosionProcess selectBySamplingId(String samplingId) {
        return geoWaterCorrosionProcessMapper.selectBySamplingId(samplingId);
    }

    /**
     * 新增水腐蚀性试验过程数据
     * 
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 结果
     */
    @Override
    public int insertGeoWaterCorrosionProcess(GeoWaterCorrosionProcess geoWaterCorrosionProcess) {
        if (geoWaterCorrosionProcess.getSampleId() != null
                && geoWaterCorrosionProcessMapper.selectBySamplingId(geoWaterCorrosionProcess.getSampleId()) != null) {
            throw new ServiceException("该取样已存在水腐蚀过程数据，请直接编辑");
        }
        WaterSoilDilutionFactorHelper.normalize(geoWaterCorrosionProcess);
        WaterCorrosionAlkalinityCalculator.fillCalculatedFields(geoWaterCorrosionProcess);
        return geoWaterCorrosionProcessMapper.insertGeoWaterCorrosionProcess(geoWaterCorrosionProcess);
    }

    /**
     * 修改水腐蚀性试验过程数据
     * 
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 结果
     */
    @Override
    public int updateGeoWaterCorrosionProcess(GeoWaterCorrosionProcess geoWaterCorrosionProcess) {
        WaterSoilDilutionFactorHelper.normalize(geoWaterCorrosionProcess);
        WaterCorrosionAlkalinityCalculator.fillCalculatedFields(geoWaterCorrosionProcess);
        int result = geoWaterCorrosionProcessMapper.updateGeoWaterCorrosionProcess(geoWaterCorrosionProcess);
        geoWaterCorrosionProcessMapper.updateAlkalinityFields(geoWaterCorrosionProcess);
        return result;
    }

    /**
     * 批量删除水腐蚀性试验过程数据
     * 
     * @param ids 需要删除的数据主键
     * @return 结果
     */
    @Override
    public int deleteGeoWaterCorrosionProcessByIds(String[] ids) {
        return geoWaterCorrosionProcessMapper.deleteGeoWaterCorrosionProcessByIds(ids);
    }

    /**
     * 删除水腐蚀性试验过程数据信息
     * 
     * @param id 主键
     * @return 结果
     */
    @Override
    public int deleteGeoWaterCorrosionProcessById(String id) {
        return geoWaterCorrosionProcessMapper.deleteGeoWaterCorrosionProcessById(id);
    }
}
