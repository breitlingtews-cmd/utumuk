package com.utum.transfer.service.impl.fetchData;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.*;
import com.utum.borehole.mapper.*;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.bean.BeanUtils;
import com.utum.inside.domain.ZkStratumDescriptionAdjustment;
import com.utum.inside.mapper.ZkStratumDescriptionAdjustmentMapper;
import com.utum.project.domain.UkProject;
import com.utum.project.domain.vo.UkProjectVo;
import com.utum.project.mapper.UkProjectMapper;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.stratum.mapper.UkStandardStratumMapper;
import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.domain.dto.boreholeLog.BoreholeLogData;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.BoreholeData;
import com.utum.transfer.service.fetchData.IBoreholeLogFetchDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author cq
 * @description 获取钻孔柱状图导出所需数据
 * @date 2024/4/29
 */
@Service
@Slf4j
public class BoreholeLogFetchDataServiceImpl implements IBoreholeLogFetchDataService {
    @Autowired
    private ZkDesignMapper zkDesignMapper;
    @Autowired
    private ZkMeasureMapper zkMeasureMapper;
    @Autowired
    private ZkOpenHoleMapper zkOpenHoleMapper;
    @Autowired
    private ZkEndingInfoMapper zkEndingInfoMapper;
    @Autowired
    private ZkInsituTestMapper zkInsituTestMapper;
    @Autowired
    private ZkSamplingMapper zkSamplingMapper;
    @Autowired
    private ZkStratumDescriptionMapper zkStratumDescriptionMapper;

    @Autowired
    private ZkStratumDescriptionAdjustmentMapper zkStratumDescriptionAdjustmentMapper;

    @Autowired
    private ZkWaterLevelMapper zkWaterLevelMapper;
    @Autowired
    private UkProjectMapper ukProjectMapper;
    @Autowired
    private UkStandardStratumMapper ukStandardStratumMapper;

    /**
     * @param dataExportBo 包含项目id和钻孔id
     * @return 导出钻孔柱状图所需的数据集合
     * @Description: 调用钻孔柱状图获取数据的Service获取所需数据
     * @author cq
     * @date 2024/5/6
     */
    @Override
    public List<BoreholeLogData> fetchData(DataExportBo dataExportBo) {
        List<String> boreholeIds = dataExportBo.getBoreholeIds();
        if (boreholeIds == null || boreholeIds.isEmpty()) {
            throw new BaseException("请先选择钻孔后重试");
        }

        // 获取该项目的钻孔设计列表
        LambdaQueryWrapper<ZkDesign> zkDesignLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkDesignLambdaQueryWrapper.in(ZkDesign::getId, boreholeIds);
        List<ZkDesign> zkDesignList = zkDesignMapper.selectList(zkDesignLambdaQueryWrapper);
        if (zkDesignList.isEmpty()) {
            throw new BaseException("选择的钻孔中没有钻孔数据，导出失败");
        }

        // 查询项目信息
        UkProjectVo ukProject = ukProjectMapper.selectUkProjectById(dataExportBo.getProjectId());

        // 查询项目的标准地层列表
        UkStandardStratum ukStandardStratum = new UkStandardStratum();
        ukStandardStratum.setBelongProjectId(dataExportBo.getProjectId());
        List<UkStandardStratum> ukStandardStratumList = ukStandardStratumMapper.selectUkStandardStratumList(ukStandardStratum);

        // 根据每一个钻孔设计，查询该钻孔关联的钻孔测量，开孔等数据并封装成BoreholeData类型的数据
        List<BoreholeLogData> boreholeLogDataList = zkDesignList.stream().map(zkDesign -> {
            String boreholeId = zkDesign.getId();

            // 查询钻孔测量数据
            ZkMeasure zkMeasure = zkMeasureMapper.selectOne(new LambdaQueryWrapper<ZkMeasure>().eq(ZkMeasure::getBoreholeId, boreholeId));

            // 查询开孔数据
            ZkOpenHole zkOpenHole = zkOpenHoleMapper.selectOne(new LambdaQueryWrapper<ZkOpenHole>().eq(ZkOpenHole::getBoreholeId, boreholeId));

            // 查询终孔数据
            ZkEndingInfo zkEndingInfo = zkEndingInfoMapper.findByBoreholeIdSingle(boreholeId);


            List<ZkStratumDescription> zkStratumDescriptionList = null;
            //查询原始数据
            if(!dataExportBo.getAdjustment()){
                // 查询地层描述数据 根据层底深度升序排列
                log.info("===============查询原始地层数据===============");
                LambdaQueryWrapper<ZkStratumDescription> zkStratumDescriptionLambdaQueryWrapper = new LambdaQueryWrapper<>();
                zkStratumDescriptionLambdaQueryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId).orderByAsc(ZkStratumDescription::getStratumBottomDepth);
                zkStratumDescriptionList  = zkStratumDescriptionMapper.selectList(zkStratumDescriptionLambdaQueryWrapper);
                if (zkStratumDescriptionList.isEmpty()) {
                    throw new BaseException("选择了地层描述为空的钻孔，导出失败");
                }
            } else {
                // 查询调整后数据
                log.info("===============查询调整后地层数据===============");
                LambdaQueryWrapper<ZkStratumDescriptionAdjustment> zkStratumDescriptionLambdaQueryWrapper = new LambdaQueryWrapper<>();
                zkStratumDescriptionLambdaQueryWrapper.eq(ZkStratumDescriptionAdjustment::getBoreholeId, boreholeId).orderByAsc(ZkStratumDescriptionAdjustment::getStratumBottomDepth);
                List<ZkStratumDescriptionAdjustment> list2 = zkStratumDescriptionAdjustmentMapper.selectList(zkStratumDescriptionLambdaQueryWrapper);
                if (list2.isEmpty()) {
                    throw new BaseException("选择了地层描述未调整的钻孔，导出失败");
                }
                List<ZkStratumDescriptionAdjustment> adjustedList = list2.stream()
                        .filter(zkStratumDescriptionAdjustment -> zkStratumDescriptionAdjustment.getIsMerged() == null || zkStratumDescriptionAdjustment.getIsMerged() == 0)
                        .collect(Collectors.toList());

                zkStratumDescriptionList = adjustedList.stream().map(zkStratumDescription -> {
                    ZkStratumDescription zkStratumDescription1 = new ZkStratumDescription();
                    BeanUtils.copyBeanProp(zkStratumDescription1, zkStratumDescription);
                    return zkStratumDescription1;
                }).collect(Collectors.toList());

            }


            // 查询取样数据
            LambdaQueryWrapper<ZkSampling> zkSamplingLambdaQueryWrapper = new LambdaQueryWrapper<>();
            zkSamplingLambdaQueryWrapper.eq(ZkSampling::getBoreholeId, boreholeId);
            List<ZkSampling> zkSamplingList = zkSamplingMapper.selectList(zkSamplingLambdaQueryWrapper);

            // 查询原位试验数据
            LambdaQueryWrapper<ZkInsituTest> zkInsituTestLambdaQueryWrapper = new LambdaQueryWrapper<>();
            zkInsituTestLambdaQueryWrapper.eq(ZkInsituTest::getBoreholeId, boreholeId);
            List<ZkInsituTest> zkInsituTestList = zkInsituTestMapper.selectList(zkInsituTestLambdaQueryWrapper);

            // 查询最新的一条地下水数据
            LambdaQueryWrapper<ZkWaterLevel> zkWaterLevelLambdaQueryWrapper = new LambdaQueryWrapper<>();
            zkWaterLevelLambdaQueryWrapper.eq(ZkWaterLevel::getBoreholeId, boreholeId).orderByDesc(ZkWaterLevel::getCreateTime).last("Limit 1");
            ZkWaterLevel zkWaterLevel = zkWaterLevelMapper.selectOne(zkWaterLevelLambdaQueryWrapper);

            // 返回封装好的钻孔数据
            return new BoreholeLogData(ukProject, zkDesign, zkMeasure, zkOpenHole, zkEndingInfo, zkSamplingList, zkStratumDescriptionList, zkWaterLevel, zkInsituTestList, ukStandardStratumList);
        }).collect(Collectors.toList());
        return boreholeLogDataList;
    }
}
