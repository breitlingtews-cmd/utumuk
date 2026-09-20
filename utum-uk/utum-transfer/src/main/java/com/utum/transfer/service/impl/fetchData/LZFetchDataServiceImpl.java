package com.utum.transfer.service.impl.fetchData;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.*;
import com.utum.borehole.mapper.*;
import com.utum.common.exception.base.BaseException;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import com.utum.soiltest.mapper.GeoSoilSolubleSaltProcessMapper;
import com.utum.soiltest.mapper.GeoWaterCorrosionProcessMapper;
import com.utum.soiltest.mapper.UkProjectRockPointLoadOriginalMapper;
import com.utum.soiltest.mapper.UkProjectRockUniaxialOriginalMapper;
import com.utum.soiltest.mapper.UkProjectSoilTestGeoOriginalMapper;
import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.BoreholeData;
import com.utum.transfer.service.fetchData.ILZFetchDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author cq
 * @description 获取理正导出所需数据
 * @date 2024/4/29
 */
@Slf4j
@Service
public class LZFetchDataServiceImpl implements ILZFetchDataService {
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
    private ZkWaterLevelMapper zkWaterLevelMapper;
    @Autowired
    private UkProjectSoilTestGeoOriginalMapper ukProjectSoilTestGeoOriginalMapper;
    @Autowired
    private UkProjectRockUniaxialOriginalMapper ukProjectRockUniaxialOriginalMapper;
    @Autowired
    private UkProjectRockPointLoadOriginalMapper ukProjectRockPointLoadOriginalMapper;
    @Autowired
    private GeoWaterCorrosionProcessMapper geoWaterCorrosionProcessMapper;
    @Autowired
    private GeoSoilSolubleSaltProcessMapper geoSoilSolubleSaltProcessMapper;

    /**
     * @author cq
     * @description 获取理正导出所需数据
     * @date 2024/4/29
     */
    @Override
    public List<BoreholeData> fetchData(DataExportBo dataExportBo) {
        String projectId = dataExportBo.getProjectId();
        String lizhengContent = dataExportBo.getLizhengContent();
        List<String> boreholeIds = dataExportBo.getBoreholeIds();
        
        // 构建查询条件
        LambdaQueryWrapper<ZkDesign> zkDesignLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkDesignLambdaQueryWrapper.eq(ZkDesign::getBelongProjectId, projectId);
        
        // 根据理正导出内容类型添加过滤条件
        if ("已完成".equals(lizhengContent)) {
            // 若为已完成则只查询状态为3（完成）的钻孔
            zkDesignLambdaQueryWrapper.eq(ZkDesign::getBoreStatus, 3);
        } else if ("自定义".equals(lizhengContent)) {
            // 若为自定义则根据传入的钻孔ID列表进行范围查询
            if (boreholeIds == null || boreholeIds.isEmpty()) {
                throw new BaseException("自定义导出时必须选择钻孔");
            }
            zkDesignLambdaQueryWrapper.in(ZkDesign::getId, boreholeIds);
        }
        // 若为全部则不添加过滤条件，查询所有钻孔
        
        List<ZkDesign> zkDesignList = zkDesignMapper.selectList(zkDesignLambdaQueryWrapper);
        if (zkDesignList.isEmpty()) {
            String errorMsg = "已完成".equals(lizhengContent) ? 
                    "该项目没有已完成的钻孔数据，导出失败" : 
                    "自定义".equals(lizhengContent) ?
                    "所选钻孔不存在，导出失败" :
                    "该项目没有钻孔数据，导出失败";
            throw new BaseException(errorMsg);
        }

        // 土工试验模块数据（按项目一次性查询，后续按规则回填到每个钻孔）
        List<UkProjectSoilTestGeoOriginal> soilTestGeoOriginalAll = querySoilTestGeoOriginal(projectId);
        List<UkProjectRockUniaxialOriginal> rockUniaxialOriginalAll = queryRockUniaxialOriginal(projectId);
        List<UkProjectRockPointLoadOriginal> rockPointLoadOriginalAll = queryRockPointLoadOriginal(projectId);
        List<GeoWaterCorrosionProcess> waterCorrosionProcessAll = queryWaterCorrosionProcess(projectId);
        List<GeoSoilSolubleSaltProcess> soilSolubleSaltProcessAll = querySoilSolubleSaltProcess(projectId);

        Map<String, List<UkProjectSoilTestGeoOriginal>> soilBySampleNoMap = groupByKey(
                soilTestGeoOriginalAll, UkProjectSoilTestGeoOriginal::getSampleNo
        );
        Map<String, List<UkProjectRockUniaxialOriginal>> rockUniaxialByFieldNoMap = groupByKey(
                rockUniaxialOriginalAll, UkProjectRockUniaxialOriginal::getFieldNo
        );
        Map<String, List<UkProjectRockPointLoadOriginal>> rockPointLoadByDrillHoleNoMap = groupByKey(
                rockPointLoadOriginalAll, UkProjectRockPointLoadOriginal::getDrillHoleNo
        );
        Map<String, List<GeoWaterCorrosionProcess>> waterCorrosionBySampleIdMap = groupByKey(
                waterCorrosionProcessAll, GeoWaterCorrosionProcess::getSampleId
        );
        Map<String, List<GeoSoilSolubleSaltProcess>> soilSolubleSaltBySampleIdMap = groupByKey(
                soilSolubleSaltProcessAll, GeoSoilSolubleSaltProcess::getSampleId
        );

        // 根据每一个钻孔设计，查询该钻孔关联的钻孔测量，开孔等数据并封装成BoreholeData类型的数据
        List<BoreholeData> boreholeDataList = zkDesignList.stream().map(zkDesign -> {
            String boreholeId = zkDesign.getId();

            // 查询钻孔测量数据
            ZkMeasure zkMeasure = zkMeasureMapper.selectOne(new LambdaQueryWrapper<ZkMeasure>().eq(ZkMeasure::getBoreholeId, boreholeId) .last("LIMIT 1"));

            // 方案二：在 selectOne() 上加 LIMIT 1
            ZkOpenHole zkOpenHole = zkOpenHoleMapper.selectOne(
                    new LambdaQueryWrapper<ZkOpenHole>()
                            .eq(ZkOpenHole::getBoreholeId, boreholeId)
                            .last("LIMIT 1")
            );
            // 查询终孔数据
            ZkEndingInfo zkEndingInfo = zkEndingInfoMapper.findByBoreholeIdSingle(boreholeId);

            // 查询地层描述数据
            LambdaQueryWrapper<ZkStratumDescription> zkStratumDescriptionLambdaQueryWrapper = new LambdaQueryWrapper<>();
            zkStratumDescriptionLambdaQueryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId);
            List<ZkStratumDescription> zkStratumDescriptionList = zkStratumDescriptionMapper.selectList(zkStratumDescriptionLambdaQueryWrapper);
            //匹配标准地层编号，赋值地层时代和成因信息
            if(zkStratumDescriptionList!=null&& !zkStratumDescriptionList.isEmpty()){
                for (ZkStratumDescription zkStratumDescription : zkStratumDescriptionList) {
                    String stratumCode = zkStratumDescription.getStratumCode();
                    UkStandardStratumQuery query = new UkStandardStratumQuery();
                    query.setBelongProjectId(projectId);
                    query.setLayerCode(stratumCode);
                    UkStandardStratumQuery re = zkStratumDescriptionMapper.getStandardStratumByLayerCodeAndProjectId(query);
                    if(re!=null){
                        log.info("地层匹配标准地层成功：{}",zkStratumDescription.getStratumCode());
                        log.info("地层匹配标准地层信息：{}",re);
                        zkStratumDescription.setGeologicalEra(re.getLayerAge()!=null?re.getLayerAge().replaceAll("[\\s\\p{IsHan}]", ""):"");
                        zkStratumDescription.setGeologicalOrigin(re.getLayerOrigin()!=null?re.getLayerOrigin().replaceAll("[\\s\\p{IsHan}]", ""):"");
                    }
                }
            }

            // 查询地层采取率、QRD信息
            List<StrataRecoveryRateInfo> strataRecoveryRateInfoList = zkStratumDescriptionMapper.selectRecoveryRateInfo(boreholeId);


            // 查询取样数据
            LambdaQueryWrapper<ZkSampling> zkSamplingLambdaQueryWrapper = new LambdaQueryWrapper<>();
            zkSamplingLambdaQueryWrapper.eq(ZkSampling::getBoreholeId, boreholeId);
            List<ZkSampling> zkSamplingList = zkSamplingMapper.selectList(zkSamplingLambdaQueryWrapper);

            // 查询原位试验数据
            LambdaQueryWrapper<ZkInsituTest> zkInsituTestLambdaQueryWrapper = new LambdaQueryWrapper<>();
            zkInsituTestLambdaQueryWrapper.eq(ZkInsituTest::getBoreholeId, boreholeId);
            List<ZkInsituTest> zkInsituTestList = zkInsituTestMapper.selectList(zkInsituTestLambdaQueryWrapper);
//            zkInsituTestList.stream()
//                    .filter(zkInsituTest -> "标贯".equals(zkInsituTest.getTestType()))  // 根据testType筛选出为"标贯"的对象
//                    .forEach(zkInsituTest -> zkInsituTest.setTestType("1"));  // 将testType设置为1
//
//            zkInsituTestList.stream()
//                    .filter(zkInsituTest -> "动探-轻型".equals(zkInsituTest.getTestType()))  // 根据testType筛选出为"标贯"的对象
//                    .forEach(zkInsituTest -> zkInsituTest.setTestType("1"));  // 将testType设置为1
//            zkInsituTestList.stream()
//                    .filter(zkInsituTest -> "动探-重型".equals(zkInsituTest.getTestType()))  // 根据testType筛选出为"标贯"的对象
//                    .forEach(zkInsituTest -> zkInsituTest.setTestType("2"));  // 将testType设置为1
//            zkInsituTestList.stream()
//                    .filter(zkInsituTest -> "动探-超重型".equals(zkInsituTest.getTestType()))  // 根据testType筛选出为"标贯"的对象
//                    .forEach(zkInsituTest -> zkInsituTest.setTestType("3"));  // 将testType设置为1



            // 查询地下水数据
            LambdaQueryWrapper<ZkWaterLevel> zkWaterLevelLambdaQueryWrapper = new LambdaQueryWrapper<>();
            zkWaterLevelLambdaQueryWrapper.eq(ZkWaterLevel::getBoreholeId, boreholeId);
            List<ZkWaterLevel> zkWaterLevelList = zkWaterLevelMapper.selectList(zkWaterLevelLambdaQueryWrapper);

            // 过程数据与成果数据挂接到当前钻孔
            List<UkProjectSoilTestGeoOriginal> soilTestGeoOriginalList = collectMatched(
                    zkSamplingList,
                    ZkSampling::getSamplingCode,
                    soilBySampleNoMap,
                    UkProjectSoilTestGeoOriginal::getId
            );
            List<UkProjectRockUniaxialOriginal> rockUniaxialOriginalList = collectMatched(
                    zkSamplingList,
                    ZkSampling::getSamplingCode,
                    rockUniaxialByFieldNoMap,
                    UkProjectRockUniaxialOriginal::getId
            );
            List<UkProjectRockPointLoadOriginal> rockPointLoadOriginalList = collectMatched(
                    zkSamplingList,
                    ZkSampling::getSamplingCode,
                    rockPointLoadByDrillHoleNoMap,
                    UkProjectRockPointLoadOriginal::getId
            );
            List<GeoWaterCorrosionProcess> waterCorrosionProcessList = collectMatched(
                    zkSamplingList,
                    ZkSampling::getId,
                    waterCorrosionBySampleIdMap,
                    GeoWaterCorrosionProcess::getId
            );
            List<GeoSoilSolubleSaltProcess> soilSolubleSaltProcessList = collectMatched(
                    zkSamplingList,
                    ZkSampling::getId,
                    soilSolubleSaltBySampleIdMap,
                    GeoSoilSolubleSaltProcess::getId
            );

            // 返回封装好的钻孔数据
            return new BoreholeData(
                    zkDesign,
                    zkMeasure,
                    zkOpenHole,
                    zkEndingInfo,
                    zkSamplingList,
                    zkStratumDescriptionList,
                    zkWaterLevelList,
                    zkInsituTestList,
                    strataRecoveryRateInfoList,
                    soilTestGeoOriginalList,
                    rockUniaxialOriginalList,
                    rockPointLoadOriginalList,
                    waterCorrosionProcessList,
                    soilSolubleSaltProcessList
            );
        }).collect(Collectors.toList());
        return boreholeDataList;
    }

    private List<UkProjectSoilTestGeoOriginal> querySoilTestGeoOriginal(String projectId) {
        UkProjectSoilTestGeoOriginal query = new UkProjectSoilTestGeoOriginal();
        query.setProjectId(projectId);
        return ukProjectSoilTestGeoOriginalMapper.selectUkProjectSoilTestGeoOriginalList(query);
    }

    private List<UkProjectRockUniaxialOriginal> queryRockUniaxialOriginal(String projectId) {
        UkProjectRockUniaxialOriginal query = new UkProjectRockUniaxialOriginal();
        query.setProjectId(projectId);
        return ukProjectRockUniaxialOriginalMapper.selectUkProjectRockUniaxialOriginalList(query);
    }

    private List<UkProjectRockPointLoadOriginal> queryRockPointLoadOriginal(String projectId) {
        UkProjectRockPointLoadOriginal query = new UkProjectRockPointLoadOriginal();
        query.setProjectId(projectId);
        return ukProjectRockPointLoadOriginalMapper.selectUkProjectRockPointLoadOriginalList(query);
    }

    private List<GeoWaterCorrosionProcess> queryWaterCorrosionProcess(String projectId) {
        GeoWaterCorrosionProcess query = new GeoWaterCorrosionProcess();
        query.setProjectId(projectId);
        return geoWaterCorrosionProcessMapper.selectGeoWaterCorrosionProcessList(query);
    }

    private List<GeoSoilSolubleSaltProcess> querySoilSolubleSaltProcess(String projectId) {
        GeoSoilSolubleSaltProcess query = new GeoSoilSolubleSaltProcess();
        query.setProjectId(projectId);
        return geoSoilSolubleSaltProcessMapper.selectGeoSoilSolubleSaltProcessList(query);
    }

    private <T> Map<String, List<T>> groupByKey(List<T> source, Function<T, String> keyExtractor) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        return source.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(item -> normalizeKey(keyExtractor.apply(item))))
                .entrySet()
                .stream()
                .filter(entry -> !entry.getKey().isEmpty())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    private <T> List<T> collectMatched(List<ZkSampling> zkSamplingList,
                                       Function<ZkSampling, String> samplingKeyExtractor,
                                       Map<String, List<T>> dataMap,
                                       Function<T, String> dataIdExtractor) {
        if (zkSamplingList == null || zkSamplingList.isEmpty() || dataMap == null || dataMap.isEmpty()) {
            return Collections.emptyList();
        }

        List<T> matchedList = new ArrayList<>();
        Set<String> uniqueDataIdSet = new HashSet<>();

        for (ZkSampling zkSampling : zkSamplingList) {
            if (zkSampling == null) {
                continue;
            }
            String key = normalizeKey(samplingKeyExtractor.apply(zkSampling));
            if (key.isEmpty()) {
                continue;
            }

            List<T> candidates = dataMap.get(key);
            if (candidates == null || candidates.isEmpty()) {
                continue;
            }

            for (T candidate : candidates) {
                if (candidate == null) {
                    continue;
                }
                String candidateId = normalizeKey(dataIdExtractor.apply(candidate));
                if (candidateId.isEmpty()) {
                    matchedList.add(candidate);
                    continue;
                }
                if (uniqueDataIdSet.add(candidateId)) {
                    matchedList.add(candidate);
                }
            }
        }
        return matchedList;
    }

    private String normalizeKey(String source) {
        if (source == null) {
            return "";
        }
        return source.trim().toLowerCase();
    }
}
