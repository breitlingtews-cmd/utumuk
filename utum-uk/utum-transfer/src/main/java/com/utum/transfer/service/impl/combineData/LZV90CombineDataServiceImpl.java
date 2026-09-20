package com.utum.transfer.service.impl.combineData;

import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.domain.ZkSamplingRock;
import com.utum.common.core.domain.BaseEntity;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.utils.bean.BeanUtils;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import com.utum.system.mapper.SysUserMapper;
import com.utum.transfer.common.FieldHandler;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.BoreholeData;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.Uk2LiZhengTxtRowDTO;
import com.utum.transfer.service.combineData.ILZV90CombineDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author cq
 * @description 将钻孔数据组合成导出理正9.0txt所需的格式化的数据
 * @date 2024/4/29
 */
@Slf4j
@Service
public class LZV90CombineDataServiceImpl implements ILZV90CombineDataService {

    private static final int QY_INDEX_WET_DENSITY = 6;
    private static final int QY_INDEX_DRY_DENSITY = 44;
    private static final int QY_INDEX_VOID_RATIO = 45;
    private static final int QY_INDEX_SATURATION = 46;
    private static final int QY_INDEX_LIQUIDITY_INDEX = 47;
    private static final int QY_INDEX_PLASTICITY_INDEX = 48;
    private static final int QY_INDEX_SPECIFIC_GRAVITY = 7;
    private static final int QY_INDEX_WATER_CONTENT = 8;
    private static final int QY_INDEX_LIQUID_LIMIT = 9;
    private static final int QY_INDEX_PLASTIC_LIMIT = 10;
    private static final int QY_INDEX_ANGLE_DRY = 13;
    private static final int QY_INDEX_ANGLE_WET = 14;
    private static final int QY_INDEX_PERMEABILITY_V = 17;
    private static final int QY_INDEX_SHEAR_STRENGTH = 22;
    private static final int QY_INDEX_UNCONFINED_UNDISTURBED = 27;
    private static final int QY_INDEX_UNCONFINED_REMOLDED = 28;
    private static final int QY_INDEX_SENSITIVITY = 29;
    private static final int QY_INDEX_ORGANIC_CONTENT = 37;

    private static final int GJ_INDEX_METHOD = 1;
    private static final int GJ_INDEX_SAMPLE_HEIGHT = 2;
    private static final int GJ_INDEX_COMPRESSIBILITY_COEFF_2 = 5;
    private static final int GJ_INDEX_COMPRESSION_MODULUS_2 = 6;
    private static final int GJ_INDEX_COMPRESSION_INDEX = 81;
    private static final int GJ_INDEX_SWELLING_INDEX = 82;
    private static final int GJ_INDEX_PRE_CONSOLIDATION_PRESSURE = 83;
    private static final int GJ_INDEX_VERTICAL_CONSOLIDATION_COEFF_100KPA = 88;
    private static final int GJ_INDEX_VERTICAL_CONSOLIDATION_COEFF_200KPA = 89;
    private static final int SGJYL_INDEX_PRESSURE_100KPA = 1;
    private static final int SGJYL_INDEX_PRESSURE_200KPA = 2;

    private static final int KF_INDEX_METHOD = 1;
    private static final int KF_INDEX_GRAVEL_GT_2MM = 10;
    private static final int KF_INDEX_COARSE_SAND_GT_0_5MM = 12;
    private static final int KF_INDEX_MEDIUM_SAND_GT_0_25MM = 13;
    private static final int KF_INDEX_FINE_SAND_GT_0_075MM = 15;
    private static final int KF_INDEX_SILT_GT_0_005MM = 19;
    private static final int KF_INDEX_EFFECTIVE_DIAMETER_D10 = 22;
    private static final int KF_INDEX_AVERAGE_DIAMETER_D50 = 25;
    private static final int KF_INDEX_LIMITING_DIAMETER_D60 = 26;
    private static final int KF_INDEX_CLAY_CONTENT = 30;
    private static final int KF_INDEX_UNIFORMITY_COEFF = 31;
    private static final int KF_INDEX_CURVATURE_COEFF = 32;

    private static final int YY_INDEX_FIELD_NAME = 5;
    private static final int YY_INDEX_NATURAL_DENSITY = 7;
    private static final int YY_INDEX_DRY_DENSITY = 8;
    private static final int YY_INDEX_SATURATED_DENSITY = 9;
    private static final int YY_INDEX_NATURAL_STRENGTH = 12;
    private static final int YY_INDEX_DRY_STRENGTH = 13;
    private static final int YY_INDEX_SATURATED_STRENGTH = 14;
    private static final int YY_INDEX_SOFTENING_COEFF = 15;
    private static final int YY_INDEX_POINT_LOAD_STRENGTH = 36;

    private static final int ZJ_INDEX_METHOD = 1;
    private static final int ZJ_INDEX_AREA = 2;
    private static final int ZJ_INDEX_FAST_FRICTION = 3;
    private static final int ZJ_INDEX_FAST_COHESION = 4;
    private static final int ZJ_INDEX_CONSOLIDATED_FAST_FRICTION = 5;
    private static final int ZJ_INDEX_CONSOLIDATED_FAST_COHESION = 6;
    private static final int ZJ_INDEX_SLOW_FRICTION = 7;
    private static final int ZJ_INDEX_SLOW_COHESION = 8;

    private static final int SZ_INDEX_METHOD = 1;
    private static final int SZ_INDEX_TEST_DATE = 2;
    private static final int SZ_INDEX_UU_TOTAL_FRICTION = 3;
    private static final int SZ_INDEX_UU_TOTAL_COHESION = 4;
    private static final int SZ_INDEX_CU_EFFECTIVE_FRICTION = 5;
    private static final int SZ_INDEX_CU_EFFECTIVE_COHESION = 6;
    private static final int SZ_INDEX_CU_TOTAL_FRICTION = 7;
    private static final int SZ_INDEX_CU_TOTAL_COHESION = 8;
    private static final int SZ_INDEX_CD_EFFECTIVE_COHESION = 9;
    private static final int SZ_INDEX_CD_EFFECTIVE_FRICTION = 10;
    private static final int SZ_INDEX_UU_TOTAL_COHESION_ENABLED = 11;
    private static final int SZ_INDEX_UU_TOTAL_FRICTION_ENABLED = 12;
    private static final int SZ_INDEX_CU_EFFECTIVE_COHESION_ENABLED = 13;
    private static final int SZ_INDEX_CU_EFFECTIVE_FRICTION_ENABLED = 14;
    private static final int SZ_INDEX_CU_TOTAL_COHESION_ENABLED = 15;
    private static final int SZ_INDEX_CU_TOTAL_FRICTION_ENABLED = 16;
    private static final int SZ_INDEX_CD_EFFECTIVE_COHESION_ENABLED = 17;
    private static final int SZ_INDEX_CD_EFFECTIVE_FRICTION_ENABLED = 18;

    private static final int ZH_INDEX_SAMPLE_CODE = 1;
    private static final int ZH_INDEX_WATER_DEPTH = 2;
    private static final int ZH_INDEX_WATER_SOURCE = 3;
    private static final int ZH_INDEX_ROOM_TEMPERATURE = 6;
    private static final int ZH_INDEX_PH = 11;
    private static final int ZH_INDEX_NA_K_MOLAR = 14;
    private static final int ZH_INDEX_NA_K_CONTENT = 15;
    private static final int ZH_INDEX_CA_MOLAR = 16;
    private static final int ZH_INDEX_CA_CONTENT = 17;
    private static final int ZH_INDEX_MG_MOLAR = 18;
    private static final int ZH_INDEX_MG_CONTENT = 19;
    private static final int ZH_INDEX_NH4_MOLAR = 20;
    private static final int ZH_INDEX_NH4_CONTENT = 21;
    private static final int ZH_INDEX_CATION_TOTAL_MOLAR = 28;
    private static final int ZH_INDEX_CATION_TOTAL_CONTENT = 29;
    private static final int ZH_INDEX_ION_TOTAL_MOLAR = 30;
    private static final int ZH_INDEX_ION_TOTAL_CONTENT = 31;
    private static final int ZH_INDEX_CL_MOLAR = 32;
    private static final int ZH_INDEX_CL_CONTENT = 33;
    private static final int ZH_INDEX_SO4_MOLAR = 34;
    private static final int ZH_INDEX_SO4_CONTENT = 35;
    private static final int ZH_INDEX_HCO3_MOLAR = 36;
    private static final int ZH_INDEX_HCO3_CONTENT = 37;
    private static final int ZH_INDEX_CO3_MOLAR = 38;
    private static final int ZH_INDEX_CO3_CONTENT = 39;
    private static final int ZH_INDEX_OH_MOLAR = 40;
    private static final int ZH_INDEX_OH_CONTENT = 41;
    private static final int ZH_INDEX_ANION_TOTAL_MOLAR = 46;
    private static final int ZH_INDEX_ANION_TOTAL_CONTENT = 47;
    private static final int ZH_INDEX_CATION_AMOUNT_MOLAR = 48;
    private static final int ZH_INDEX_CATION_AMOUNT_CONTENT = 49;
    private static final int ZH_INDEX_TOTAL_HARDNESS_MOLAR = 50;
    private static final int ZH_INDEX_TOTAL_HARDNESS_CONTENT = 51;
    private static final int ZH_INDEX_TEMPORARY_HARDNESS_MOLAR = 52;
    private static final int ZH_INDEX_TEMPORARY_HARDNESS_CONTENT = 53;
    private static final int ZH_INDEX_PERMANENT_HARDNESS_MOLAR = 54;
    private static final int ZH_INDEX_PERMANENT_HARDNESS_CONTENT = 55;
    private static final int ZH_INDEX_FREE_CO2_CONTENT = 58;
    private static final int ZH_INDEX_CORROSIVE_CO2_CONTENT = 59;
    private static final int ZH_INDEX_TEST_DATE = 65;
    private static final int ZH_INDEX_REPORT_DATE = 66;
    private static final int ZH_INDEX_TOTAL_MINERALIZATION = 67;
    private static final int ZH_INDEX_EVALUATION = 68;

    private static final int WATER_ZH_INDEX_WATER_SOURCE = 1;
    private static final int WATER_ZH_INDEX_WATER_DEPTH = 2;
    private static final int WATER_ZH_INDEX_ROOM_TEMPERATURE = 5;
    private static final int WATER_ZH_INDEX_TEST_DATE = 7;
    private static final int WATER_ZH_INDEX_REPORT_DATE = 8;
    private static final int WATER_ZH_INDEX_EVALUATION = 14;

    private static final int SOIL_SALT_ZH_INDEX_WATER_SOURCE = 1;
    private static final int SOIL_SALT_ZH_INDEX_WATER_DEPTH = 2;
    private static final int SOIL_SALT_ZH_INDEX_ROOM_TEMPERATURE = 5;
    private static final int SOIL_SALT_ZH_INDEX_TEST_DATE = 7;
    private static final int SOIL_SALT_ZH_INDEX_REPORT_DATE = 8;
    private static final int SOIL_SALT_ZH_INDEX_EVALUATION = 14;

    private static final int ZH_ITEM_INDEX_NAME = 1;
    private static final int ZH_ITEM_INDEX_RESULT = 2;
    private static final int ZH_ITEM_INDEX_TYPE = 3;
    private static final int ZH_ITEM_INDEX_METHOD = 4;

    @Autowired
    private FieldHandler fieldHandler;
    
    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * @param boreholeDataList 某项目的钻孔数据集合
     * @return 理正行数据集合
     * @Description: 将钻孔数据组合成Uk2LiZhengTxtRowDTO理正行数据
     * @author cq
     * @date 2024/4/29
     */
    @Override
    public List<Uk2LiZhengTxtRowDTO> combineData(List<BoreholeData> boreholeDataList) {
        List<Uk2LiZhengTxtRowDTO> uk2LiZhengTxtRowDTOList = boreholeDataList.stream().map(boreholeData -> {
            // 每个钻孔创建一个Uk2LiZhengTxtRowDTO
            Uk2LiZhengTxtRowDTO uk2LiZhengTxtRowDTO = new Uk2LiZhengTxtRowDTO();
            // 获取子信息
            List<Uk2LiZhengTxtRowDTO> children = uk2LiZhengTxtRowDTO.getChildren();

            // 设置类别为 ZK
            uk2LiZhengTxtRowDTO.setCategory("ZK");
            if( boreholeData.getZkDesign().getBoreCreator()!=null){
                SysUser sysUser = sysUserMapper.selectUserByUserName(boreholeData.getZkDesign().getBoreCreator());
                if(sysUser!=null){
                    boreholeData.getZkDesign().setBoreCreator(sysUser.getNickName());
                }
            }
            // 处理钻孔设计
            //钻孔校对-管理员
            boreholeData.getZkDesign().setBoreChecker("管理员");
            //获取钻孔录入员
            
            fieldHandler.handleObj(boreholeData.getZkDesign(), uk2LiZhengTxtRowDTO);
            // 处理钻孔测量
            fieldHandler.handleObj(boreholeData.getZkMeasure(), uk2LiZhengTxtRowDTO);
            // 处理钻孔开孔
            fieldHandler.handleObj(boreholeData.getZkOpenhole(), uk2LiZhengTxtRowDTO);
            // 处理钻孔终孔
            fieldHandler.handleObj(boreholeData.getZkEndingInfo(), uk2LiZhengTxtRowDTO);

            // 添加地层子信息
            boreholeData.getZkStratumDescriptionList().forEach(zkStratumDescription -> {
                Uk2LiZhengTxtRowDTO stratumDescriptionDto = new Uk2LiZhengTxtRowDTO();
                // 设置类别为 TC
                stratumDescriptionDto.setCategory("TC");
                fieldHandler.handleObj(zkStratumDescription, stratumDescriptionDto);
                children.add(stratumDescriptionDto);
            });
            //添加 采取率和RQD子信息
            boreholeData.getStrataRecoveryRateInfoList().forEach(strataRecoveryRateInfo -> {
                Uk2LiZhengTxtRowDTO strataRecoveryRateInfoDTO = new Uk2LiZhengTxtRowDTO();
                // 设置类别为 YR
                strataRecoveryRateInfoDTO.setCategory("YR");
                fieldHandler.handleObj(strataRecoveryRateInfo, strataRecoveryRateInfoDTO);
                children.add(strataRecoveryRateInfoDTO);
            });


            // 取样信息需要区分岩样和土样

             List<ZkSampling> soilSamplings = boreholeData.getZkSamplingList().stream()
                     .filter(zkSampling -> "土样".equals(zkSampling.getSamplingType()))
                     .collect(Collectors.toList());

            List<ZkSamplingRock> rockSamplings = boreholeData.getZkSamplingList().stream()
                    .filter(zkSampling -> "岩样".equals(zkSampling.getSamplingType()))
                    .map(zkSampling -> {ZkSamplingRock a = new ZkSamplingRock();
                        BeanUtils.copyBeanProp(a,zkSampling);
                        return a;
                    }) // Assuming ZkSamplingRock has a constructor that takes ZkSampling
                    .collect(Collectors.toList());

            // 按用户给定规则关联土工/岩石原始数据
            Map<String, List<UkProjectSoilTestGeoOriginal>> soilBySampleNo = groupByKey(
                    boreholeData.getSoilTestGeoOriginalList(), UkProjectSoilTestGeoOriginal::getSampleNo
            );
            Map<String, List<UkProjectRockUniaxialOriginal>> rockUniaxialByFieldNo = groupByKey(
                    boreholeData.getRockUniaxialOriginalList(), UkProjectRockUniaxialOriginal::getFieldNo
            );
            Map<String, List<UkProjectRockPointLoadOriginal>> rockPointLoadByDrillHoleNo = groupByKey(
                    boreholeData.getRockPointLoadOriginalList(), UkProjectRockPointLoadOriginal::getDrillHoleNo
            );
            Map<String, List<GeoWaterCorrosionProcess>> waterCorrosionBySampleId = groupByKey(
                    boreholeData.getWaterCorrosionProcessList(), GeoWaterCorrosionProcess::getSampleId
            );
            Map<String, List<GeoSoilSolubleSaltProcess>> soilSaltBySampleId = groupByKey(
                    boreholeData.getSoilSolubleSaltProcessList(), GeoSoilSolubleSaltProcess::getSampleId
            );

            // 常规土样取样信息
            soilSamplings.forEach(zkSampling -> {
                    String samplingCodeKey = normalizeKey(zkSampling.getSamplingCode());
                    UkProjectSoilTestGeoOriginal soilOriginal = pickPreferredRecord(
                            soilBySampleNo.get(samplingCodeKey),
                            UkProjectSoilTestGeoOriginal::getSortOrder
                    );
                    List<GeoWaterCorrosionProcess> linkedWaterList =
                            waterCorrosionBySampleId.get(normalizeKey(zkSampling.getId()));
                    List<GeoSoilSolubleSaltProcess> linkedSoilSaltList =
                            soilSaltBySampleId.get(normalizeKey(zkSampling.getId()));
                    if (soilOriginal == null
                            && ((linkedWaterList != null && !linkedWaterList.isEmpty())
                            || (linkedSoilSaltList != null && !linkedSoilSaltList.isEmpty()))) {
                        return;
                    }

                    Uk2LiZhengTxtRowDTO samplingDto = new Uk2LiZhengTxtRowDTO();
                    // 设置类别为 QY
                    samplingDto.setCategory("QY");
                    zkSampling.setSamplingLength(0.15d);//取样深度默认0.15m
                    zkSampling.setStratumCode("");//取样深度默认0.15m
                    fieldHandler.handleObj(zkSampling, samplingDto);

                    mergeSoilTestIntoQyMap(soilOriginal, samplingDto.getMap());
                    addDirectShearRow(samplingDto, soilOriginal);
                    addTriaxialRow(samplingDto, soilOriginal);
                    addConsolidationRow(samplingDto, soilOriginal);
                    addParticleGradingRow(samplingDto, soilOriginal);
                    children.add(samplingDto);
            });

            // 岩样取样信息
            rockSamplings.forEach(zkSamplingRock -> {
                    Uk2LiZhengTxtRowDTO samplingDto = new Uk2LiZhengTxtRowDTO();
                    // 设置类别为 YY
                    samplingDto.setCategory("YY");
                    zkSamplingRock.setSamplingLength(0.15d);//取样深度默认0.15m
                    zkSamplingRock.setStratumCode("");//取样深度默认0.15m
                    fieldHandler.handleObj(zkSamplingRock, samplingDto);

                    List<UkProjectRockUniaxialOriginal> uniaxialOriginalList =
                            rockUniaxialByFieldNo.get(normalizeKey(zkSamplingRock.getSamplingCode()));
                    List<UkProjectRockPointLoadOriginal> pointLoadOriginalList =
                            rockPointLoadByDrillHoleNo.get(normalizeKey(zkSamplingRock.getSamplingCode()));
                    mergeRockTestIntoYyMap(uniaxialOriginalList, pointLoadOriginalList, samplingDto.getMap());
                    children.add(samplingDto);

            });

            //添加水位子信息
            boreholeData.getZkWaterLevelList().forEach(zkWaterLevel -> {
                Uk2LiZhengTxtRowDTO waterLevelDto = new Uk2LiZhengTxtRowDTO();
                // 设置类别为 SW
                waterLevelDto.setCategory("SW");
                //设置默认参与否
                zkWaterLevel.setIsParticipated(1);
                fieldHandler.handleObj(zkWaterLevel, waterLevelDto);
                children.add(waterLevelDto);
            });

            //添加原位实验信息
            boreholeData.getZkInsituTestList().forEach(zkInsituTest -> {
                //原位实验需要对类型进行判断之后再去确定 BG 还是DT
                String testType = zkInsituTest.getTestType();
                // 特征值设置默认由fieldHandler处理默认
                zkInsituTest.setCharacteristicValue("0");
                zkInsituTest.setIsParticipated(1);
                // 检查 testType 是否包含"标贯" 1代表标贯
                if (testType != null && testType.contains("标贯")) {
                    // 设置类别为 BG
                    Uk2LiZhengTxtRowDTO insituTestDto = new Uk2LiZhengTxtRowDTO();
                    insituTestDto.setCategory("BG");
                    fieldHandler.handleObj(zkInsituTest, insituTestDto);
                    children.add(insituTestDto);
                } else {
                    // 动探类型 - 检查是否需要拆分
                    String blowCount = zkInsituTest.getBlowCount();
                    if (blowCount != null && blowCount.contains(",")) {
                        // blowCount 包含多个值，需要拆分为多行
                        String[] blowCounts = blowCount.split(",");
                        Double originalTopDepth = zkInsituTest.getTopDepth();
                        
                        for (int i = 0; i < blowCounts.length; i++) {
                            // 创建新的 ZkInsituTest 副本，复制所有公共参数
                            ZkInsituTest splitTest = new ZkInsituTest();
                            BeanUtils.copyBeanProp(splitTest, zkInsituTest);
                            
                            // 计算新的顶深和底深，每个击数对应 0.1 米
                            double newTopDepth = originalTopDepth + i * 0.1;
                            double newBottomDepth = originalTopDepth + (i + 1) * 0.1;
                            splitTest.setTopDepth(newTopDepth);
                            splitTest.setBottomDepth(newBottomDepth);
                            
                            // 设置对应的总击数
                            try {
                                splitTest.setTotalBlowCount(Integer.parseInt(blowCounts[i].trim()));
                            } catch (NumberFormatException e) {
                                log.warn("无法解析击数值: {}", blowCounts[i]);
                                splitTest.setTotalBlowCount(0);
                            }
                            
                            // 生成导出行
                            Uk2LiZhengTxtRowDTO insituTestDto = new Uk2LiZhengTxtRowDTO();
                            insituTestDto.setCategory("DT");
                            fieldHandler.handleDT(splitTest, insituTestDto);
                            children.add(insituTestDto);
                        }
                    } else {
                        // 单个击数，保持原有逻辑
                        Uk2LiZhengTxtRowDTO insituTestDto = new Uk2LiZhengTxtRowDTO();
                        insituTestDto.setCategory("DT");
                        fieldHandler.handleDT(zkInsituTest, insituTestDto);
                        children.add(insituTestDto);
                    }
                }
            });

            return uk2LiZhengTxtRowDTO;
        }).collect(Collectors.toList());

        return uk2LiZhengTxtRowDTOList;
    }

    @Override
    public List<Uk2LiZhengTxtRowDTO> combineChemicalData(List<BoreholeData> boreholeDataList) {
        if (boreholeDataList == null || boreholeDataList.isEmpty()) {
            return Collections.emptyList();
        }

        return boreholeDataList.stream()
                .map(this::buildChemicalZkRow)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private Uk2LiZhengTxtRowDTO buildChemicalZkRow(BoreholeData boreholeData) {
        if (boreholeData == null || boreholeData.getZkDesign() == null) {
            return null;
        }

        Uk2LiZhengTxtRowDTO zkRow = new Uk2LiZhengTxtRowDTO();
        zkRow.setCategory("ZK");
        fieldHandler.handleObj(boreholeData.getZkDesign(), zkRow);

        Map<String, List<GeoWaterCorrosionProcess>> waterCorrosionBySampleId = groupByKey(
                boreholeData.getWaterCorrosionProcessList(), GeoWaterCorrosionProcess::getSampleId
        );
        Map<String, List<GeoSoilSolubleSaltProcess>> soilSaltBySampleId = groupByKey(
                boreholeData.getSoilSolubleSaltProcessList(), GeoSoilSolubleSaltProcess::getSampleId
        );

        if ((waterCorrosionBySampleId == null || waterCorrosionBySampleId.isEmpty())
                && (soilSaltBySampleId == null || soilSaltBySampleId.isEmpty())) {
            return null;
        }

        List<Uk2LiZhengTxtRowDTO> children = zkRow.getChildren();
        if (boreholeData.getZkSamplingList() != null) {
            for (ZkSampling zkSampling : boreholeData.getZkSamplingList()) {
                String sampleIdKey = normalizeKey(zkSampling == null ? null : zkSampling.getId());
                if (sampleIdKey.isEmpty()) {
                    continue;
                }

                List<GeoWaterCorrosionProcess> waterList = waterCorrosionBySampleId.get(sampleIdKey);
                if (waterList != null) {
                    waterList.forEach(process -> {
                        Uk2LiZhengTxtRowDTO qyRow = buildChemicalQyRow(zkSampling);
                        if (qyRow != null) {
                            qyRow.getChildren().add(buildZhRowForWater(zkSampling, process));
                            children.add(qyRow);
                        }
                    });
                }

                List<GeoSoilSolubleSaltProcess> soilSaltList = soilSaltBySampleId.get(sampleIdKey);
                if (soilSaltList != null) {
                    soilSaltList.forEach(process -> {
                        Uk2LiZhengTxtRowDTO qyRow = buildChemicalQyRow(zkSampling);
                        if (qyRow != null) {
                            qyRow.getChildren().add(buildZhRowForSoilSalt(zkSampling, process));
                            children.add(qyRow);
                        }
                    });
                }
            }
        }

        return children.isEmpty() ? null : zkRow;
    }

    private Uk2LiZhengTxtRowDTO buildChemicalQyRow(ZkSampling zkSampling) {
        if (zkSampling == null || normalizeDisplayString(zkSampling.getSamplingCode()).isEmpty()) {
            return null;
        }

        Uk2LiZhengTxtRowDTO qyRow = new Uk2LiZhengTxtRowDTO();
        qyRow.setCategory("QY");
        zkSampling.setSamplingLength(0.15d);
        zkSampling.setStratumCode("");
        fieldHandler.handleObj(zkSampling, qyRow);
        return qyRow;
    }

    private Uk2LiZhengTxtRowDTO buildZhRowForWater(ZkSampling zkSampling, GeoWaterCorrosionProcess process) {
        Uk2LiZhengTxtRowDTO zhRow = new Uk2LiZhengTxtRowDTO();
        zhRow.setCategory("ZH");

        Map<Integer, String> map = zhRow.getMap();
        // 当前理正导入器按旧版 #ZH# 14列解析；水质详细指标不放在这一行，避免第1列被误判为水源。
        putString(map, WATER_ZH_INDEX_WATER_SOURCE, "钻孔");
        putNumber(map, WATER_ZH_INDEX_WATER_DEPTH, toBigDecimal(zkSampling.getTopDepth()));
        putNumber(map, WATER_ZH_INDEX_ROOM_TEMPERATURE, process.getPhTemperature());
        putDate(map, WATER_ZH_INDEX_TEST_DATE, process.getTestDate());
        putDate(map, WATER_ZH_INDEX_REPORT_DATE, process.getTestDate());
        putString(map, WATER_ZH_INDEX_EVALUATION, process.getCorrosionEvaluation());
        ensureColumn(map, WATER_ZH_INDEX_EVALUATION);
        addWaterZhItems(zhRow, process);

        return zhRow;
    }

    private void addWaterZhItems(Uk2LiZhengTxtRowDTO zhRow, GeoWaterCorrosionProcess process) {
        // %ZH% is the real LiZheng item-detail import marker for z_c_ShuiZhiCSXM.
        addZhItem(zhRow, "PH值", process.getPhValue(), "水腐蚀", "电位法");
        addWaterIonItems(zhRow, "(Na+)+(K+)", calculateSodiumPotassiumContent(process),
                calculateSodiumPotassiumMolar(process), "计算");
        addWaterIonItems(zhRow, "NH4+", process.getNh4Content(), process.getNh4MolarCalculate(), "分光光度法");
        addWaterIonItems(zhRow, "Ca2+", process.getCaEquivCalculate(), process.getCaMolarCalculate(), "滴定法");
        addWaterIonItems(zhRow, "Mg2+", process.getMgEquivCalculate(), process.getMgMolarCalculate(), "滴定法");
        addWaterIonItems(zhRow, "Cl-", process.getClEquivCalculate(), process.getClMolarCalculate(), "滴定法");
        addWaterIonItems(zhRow, "(SO4)2-", process.getSo4EquivCalculate(), process.getSo4MolarCalculate(), "滴定法");
        addWaterIonItems(zhRow, "(HCO3)-", process.getHco3MethylEquivCalculate(),
                process.getHco3MethylMolarCalculate(), "滴定法");
        addWaterIonItems(zhRow, "(CO3)2-", process.getCo3EquivCalculate(), process.getCo3MolarCalculate(), "滴定法");
        addWaterIonItems(zhRow, "(OH)-", process.getOhEquivCalculate(), process.getOhMolarCalculate(), "滴定法");

        addZhItem(zhRow, "总硬度(mg/L)", process.getTotalAlkaliHardnessCalculate(), "水腐蚀", "计算");
        addZhItem(zhRow, "总硬度(mmol/L)", calculateTotalHardnessMolar(process), "水腐蚀", "计算");
        addZhItem(zhRow, "暂时硬度(mg/L)", getTemporaryHardnessContent(process), "水腐蚀", "计算");
        addZhItem(zhRow, "暂时硬度(mmol/L)", getTemporaryHardnessMolar(process), "水腐蚀", "计算");
        addZhItem(zhRow, "永久硬度(mg/L)", calculatePermanentHardnessContent(process), "水腐蚀", "计算");
        addZhItem(zhRow, "永久硬度(mmol/L)", calculatePermanentHardnessMolar(process), "水腐蚀", "计算");
        addZhItem(zhRow, "负硬度(mg/L)", calculateNegativeHardnessContent(process), "水腐蚀", "计算");
        addZhItem(zhRow, "负硬度(mmol/L)", calculateNegativeHardnessMolar(process), "水腐蚀", "计算");
        addZhItem(zhRow, "侵蚀性CO2(mg/L)", process.getCo2CorrEquivCalculate(), "水腐蚀", "滴定法");
        addZhItem(zhRow, "游离CO2(mg/L)", process.getCo2FreeEquivCalculate(), "水腐蚀", "滴定法");
        addZhItem(zhRow, "总矿化度(mg/L)", calculateTotalMineralization(process), "水腐蚀", "计算");
    }

    private Uk2LiZhengTxtRowDTO buildZhRowForSoilSalt(ZkSampling zkSampling, GeoSoilSolubleSaltProcess process) {
        Uk2LiZhengTxtRowDTO zhRow = new Uk2LiZhengTxtRowDTO();
        zhRow.setCategory("ZH");

        Map<Integer, String> map = zhRow.getMap();
        putString(map, SOIL_SALT_ZH_INDEX_WATER_SOURCE, "土样浸出液");
        putNumber(map, SOIL_SALT_ZH_INDEX_WATER_DEPTH, toBigDecimal(zkSampling.getTopDepth()));
        putNumber(map, SOIL_SALT_ZH_INDEX_ROOM_TEMPERATURE, process.getPhTemperature());
        putDate(map, SOIL_SALT_ZH_INDEX_TEST_DATE, process.getTestDate());
        putDate(map, SOIL_SALT_ZH_INDEX_REPORT_DATE, process.getTestDate());
        putString(map, SOIL_SALT_ZH_INDEX_EVALUATION, buildSoilSaltEvaluation(process));
        ensureColumn(map, SOIL_SALT_ZH_INDEX_EVALUATION);

        // %ZH% 项目数据
        addZhItem(zhRow, "pH值", process.getPhValue(), "土易溶盐", "电位法");
        addSoilSaltIonItems(zhRow, "CO3^2-", process.getCo3MmolKg(), process.getCo3Percent(), process.getCo3MgKg());
        addSoilSaltIonItems(zhRow, "HCO3-", process.getHco3MmolKg(), process.getHco3Percent(), process.getHco3MgKg());
        addSoilSaltIonItems(zhRow, "Cl-", process.getClMmolKg(), process.getClPercent(), process.getClMgKg());
        addSoilSaltIonItems(zhRow, "SO4^2-", process.getSo4MmolKg(), process.getSo4Percent(), process.getSo4MgKg());
        addSoilSaltIonItems(zhRow, "Ca^2+", process.getCaMmolKg(), process.getCaPercent(), process.getCaMgKg());
        addSoilSaltIonItems(zhRow, "Mg^2+", process.getMgMmolKg(), process.getMgPercent(), process.getMgMgKg());
        addZhItem(zhRow, "含水量(%)", process.getWaterContent(), "土易溶盐", "烘干法");
        return zhRow;
    }

    private void addSoilSaltIonItems(Uk2LiZhengTxtRowDTO zhRow,
                                     String ionName,
                                     BigDecimal mmolKg,
                                     BigDecimal percent,
                                     BigDecimal mgKg) {
        addZhItem(zhRow, ionName + " (mmol/kg)", mmolKg, "土易溶盐", "滴定法");
        addZhItem(zhRow, ionName + " (%)", percent, "土易溶盐", "计算");
        addZhItem(zhRow, ionName + " (mg/kg)", mgKg, "土易溶盐", "计算");
    }

    private String buildSoilSaltEvaluation(GeoSoilSolubleSaltProcess process) {
        if (process == null) {
            return null;
        }
        String standardType = process.getStandardType();
        if (standardType == null || standardType.trim().isEmpty()) {
            return "土易溶盐分析";
        }
        return "土易溶盐分析(" + standardType.trim() + ")";
    }

    private void mergeSoilTestIntoQyMap(UkProjectSoilTestGeoOriginal soilOriginal, Map<Integer, String> map) {
        if (soilOriginal == null) {
            return;
        }
        putNumber(map, QY_INDEX_WET_DENSITY, soilOriginal.getNaturalDensity());
        putNumber(map, QY_INDEX_DRY_DENSITY, soilOriginal.getDryDensity());
        putNumber(map, QY_INDEX_VOID_RATIO, soilOriginal.getVoidRatio());
        putNumber(map, QY_INDEX_SATURATION, soilOriginal.getSaturation());
        putNumber(map, QY_INDEX_LIQUIDITY_INDEX, soilOriginal.getLiquidityIndex());
        putNumber(map, QY_INDEX_PLASTICITY_INDEX, soilOriginal.getPlasticityIndex());
        putNumber(map, QY_INDEX_SPECIFIC_GRAVITY, soilOriginal.getSpecificGravity());
        putNumber(map, QY_INDEX_WATER_CONTENT, soilOriginal.getWaterContent());
        putNumber(map, QY_INDEX_LIQUID_LIMIT, soilOriginal.getLiquidLimit());
        putNumber(map, QY_INDEX_PLASTIC_LIMIT, soilOriginal.getPlasticLimit());
        putNumber(map, QY_INDEX_ANGLE_DRY, soilOriginal.getAngleOfReposeDry());
        putNumber(map, QY_INDEX_ANGLE_WET, soilOriginal.getAngleOfReposeWet());
        // 固结试验推算渗透系数(t90)仅写入竖向渗透系数(QYCZSTXS)
        putNumber(map, QY_INDEX_PERMEABILITY_V, soilOriginal.getPermeabilityCoeff50kpa());
        putNumber(map, QY_INDEX_SHEAR_STRENGTH, firstNonNull(soilOriginal.getTriaxialUuCohesionCu(), soilOriginal.getCohesionC()));
        putNumber(map, QY_INDEX_UNCONFINED_UNDISTURBED, soilOriginal.getUnconfinedStrengthUndisturbed());
        putNumber(map, QY_INDEX_UNCONFINED_REMOLDED, soilOriginal.getUnconfinedStrengthRemolded());
        putNumber(map, QY_INDEX_SENSITIVITY, soilOriginal.getSensitivitySt());
        putNumber(map, QY_INDEX_ORGANIC_CONTENT, soilOriginal.getOrganicContent());
    }

    private void addDirectShearRow(Uk2LiZhengTxtRowDTO samplingDto, UkProjectSoilTestGeoOriginal soilOriginal) {
        if (samplingDto == null || soilOriginal == null) {
            return;
        }
        ShearMethodType shearMethodType = resolveShearMethodType(soilOriginal.getShearMethod());
        if (shearMethodType == null) {
            return;
        }
        if (soilOriginal.getCohesionC() == null && soilOriginal.getInternalFrictionAngle() == null) {
            return;
        }
        Uk2LiZhengTxtRowDTO zjRow = new Uk2LiZhengTxtRowDTO();
        zjRow.setCategory("ZJ");
        Map<Integer, String> map = zjRow.getMap();
        putString(map, ZJ_INDEX_METHOD, shearMethodType.label);
        switch (shearMethodType) {
            case FAST:
                putNumber(map, ZJ_INDEX_FAST_FRICTION, soilOriginal.getInternalFrictionAngle());
                putNumber(map, ZJ_INDEX_FAST_COHESION, soilOriginal.getCohesionC());
                break;
            case CONSOLIDATED_FAST:
                putNumber(map, ZJ_INDEX_CONSOLIDATED_FAST_FRICTION, soilOriginal.getInternalFrictionAngle());
                putNumber(map, ZJ_INDEX_CONSOLIDATED_FAST_COHESION, soilOriginal.getCohesionC());
                break;
            case SLOW:
                putNumber(map, ZJ_INDEX_SLOW_FRICTION, soilOriginal.getInternalFrictionAngle());
                putNumber(map, ZJ_INDEX_SLOW_COHESION, soilOriginal.getCohesionC());
                break;
            default:
                return;
        }
        samplingDto.getChildren().add(zjRow);
    }

    private void addTriaxialRow(Uk2LiZhengTxtRowDTO samplingDto, UkProjectSoilTestGeoOriginal soilOriginal) {
        if (samplingDto == null || soilOriginal == null) {
            return;
        }
        if (soilOriginal.getTriaxialUuCohesionCu() == null && soilOriginal.getTriaxialUuFrictionAngle() == null) {
            return;
        }

        TriaxialMethodType triaxialMethodType = resolveTriaxialMethodType(soilOriginal.getTriaxialTestMethod());
        if (triaxialMethodType == null) {
            triaxialMethodType = TriaxialMethodType.UU;
        }

        Uk2LiZhengTxtRowDTO szRow = new Uk2LiZhengTxtRowDTO();
        szRow.setCategory("SZ");
        Map<Integer, String> map = szRow.getMap();
        putString(map, SZ_INDEX_METHOD, triaxialMethodType.label);

        switch (triaxialMethodType) {
            case UU:
                putNumber(map, SZ_INDEX_UU_TOTAL_FRICTION, soilOriginal.getTriaxialUuFrictionAngle());
                putNumber(map, SZ_INDEX_UU_TOTAL_COHESION, soilOriginal.getTriaxialUuCohesionCu());
                putParticipation(map, SZ_INDEX_UU_TOTAL_COHESION_ENABLED, soilOriginal.getTriaxialUuCohesionCu());
                putParticipation(map, SZ_INDEX_UU_TOTAL_FRICTION_ENABLED, soilOriginal.getTriaxialUuFrictionAngle());
                break;
            case CU:
                putNumber(map, SZ_INDEX_CU_TOTAL_FRICTION, soilOriginal.getTriaxialUuFrictionAngle());
                putNumber(map, SZ_INDEX_CU_TOTAL_COHESION, soilOriginal.getTriaxialUuCohesionCu());
                putParticipation(map, SZ_INDEX_CU_TOTAL_COHESION_ENABLED, soilOriginal.getTriaxialUuCohesionCu());
                putParticipation(map, SZ_INDEX_CU_TOTAL_FRICTION_ENABLED, soilOriginal.getTriaxialUuFrictionAngle());
                break;
            case CD:
                putNumber(map, SZ_INDEX_CD_EFFECTIVE_COHESION, soilOriginal.getTriaxialUuCohesionCu());
                putNumber(map, SZ_INDEX_CD_EFFECTIVE_FRICTION, soilOriginal.getTriaxialUuFrictionAngle());
                putParticipation(map, SZ_INDEX_CD_EFFECTIVE_COHESION_ENABLED, soilOriginal.getTriaxialUuCohesionCu());
                putParticipation(map, SZ_INDEX_CD_EFFECTIVE_FRICTION_ENABLED, soilOriginal.getTriaxialUuFrictionAngle());
                break;
            default:
                return;
        }
        samplingDto.getChildren().add(szRow);
    }

    private void addConsolidationRow(Uk2LiZhengTxtRowDTO samplingDto, UkProjectSoilTestGeoOriginal soilOriginal) {
        if (samplingDto == null || soilOriginal == null) {
            return;
        }
        if (soilOriginal.getCompressionIndexCc() == null
                && soilOriginal.getSwellingIndexCs() == null
                && soilOriginal.getPreConsolidationPressure() == null
                && soilOriginal.getCompressibilityCoeffA12() == null
                && soilOriginal.getCompressionModulusEs12() == null
                && soilOriginal.getCv100() == null
                && soilOriginal.getCv200() == null) {
            return;
        }

        Uk2LiZhengTxtRowDTO gjRow = new Uk2LiZhengTxtRowDTO();
        gjRow.setCategory("GJ");
        Map<Integer, String> map = gjRow.getMap();
        putString(map, GJ_INDEX_METHOD, "常规");
        putString(map, GJ_INDEX_SAMPLE_HEIGHT, "20");
        putNumber(map, GJ_INDEX_COMPRESSIBILITY_COEFF_2, soilOriginal.getCompressibilityCoeffA12());
        putNumber(map, GJ_INDEX_COMPRESSION_MODULUS_2, soilOriginal.getCompressionModulusEs12());
        putNumber(map, GJ_INDEX_COMPRESSION_INDEX, soilOriginal.getCompressionIndexCc());
        putNumber(map, GJ_INDEX_SWELLING_INDEX, soilOriginal.getSwellingIndexCs());
        putNumber(map, GJ_INDEX_PRE_CONSOLIDATION_PRESSURE, soilOriginal.getPreConsolidationPressure());
        putNumber(map, GJ_INDEX_VERTICAL_CONSOLIDATION_COEFF_100KPA, soilOriginal.getCv100());
        putNumber(map, GJ_INDEX_VERTICAL_CONSOLIDATION_COEFF_200KPA, soilOriginal.getCv200());
        addConsolidationPressureLevelRow(gjRow);
        samplingDto.getChildren().add(gjRow);
    }

    private void addConsolidationPressureLevelRow(Uk2LiZhengTxtRowDTO gjRow) {
        Uk2LiZhengTxtRowDTO pressureLevelRow = new Uk2LiZhengTxtRowDTO();
        pressureLevelRow.setCategory("SGJYL");
        pressureLevelRow.setRowPrefix("%");
        Map<Integer, String> map = pressureLevelRow.getMap();
        putString(map, SGJYL_INDEX_PRESSURE_100KPA, "100");
        putString(map, SGJYL_INDEX_PRESSURE_200KPA, "200");
        gjRow.getChildren().add(pressureLevelRow);
    }

    private void addParticleGradingRow(Uk2LiZhengTxtRowDTO samplingDto, UkProjectSoilTestGeoOriginal soilOriginal) {
        if (samplingDto == null || soilOriginal == null) {
            return;
        }
        if (soilOriginal.getParticleGravel() == null
                && soilOriginal.getParticleSandCoarse() == null
                && soilOriginal.getParticleSandMedium() == null
                && soilOriginal.getParticleSandFine() == null
                && soilOriginal.getParticleSilt() == null
                && soilOriginal.getParticleClay() == null
                && soilOriginal.getEffectiveDiameterD10() == null
                && soilOriginal.getAverageDiameterD50() == null
                && soilOriginal.getLimitingDiameterD60() == null
                && soilOriginal.getUniformityCoeffCu() == null
                && soilOriginal.getCurvatureCoeffCc() == null) {
            return;
        }

        Uk2LiZhengTxtRowDTO kfRow = new Uk2LiZhengTxtRowDTO();
        kfRow.setCategory("KF");
        Map<Integer, String> map = kfRow.getMap();
        putString(map, KF_INDEX_METHOD, soilOriginal.getParticleClay() == null ? "筛分法" : "比重计法");
        putNumber(map, KF_INDEX_GRAVEL_GT_2MM, soilOriginal.getParticleGravel());
        putNumber(map, KF_INDEX_COARSE_SAND_GT_0_5MM, soilOriginal.getParticleSandCoarse());
        putNumber(map, KF_INDEX_MEDIUM_SAND_GT_0_25MM, soilOriginal.getParticleSandMedium());
        putNumber(map, KF_INDEX_FINE_SAND_GT_0_075MM, soilOriginal.getParticleSandFine());
        putNumber(map, KF_INDEX_SILT_GT_0_005MM, soilOriginal.getParticleSilt());
        putNumber(map, KF_INDEX_CLAY_CONTENT, soilOriginal.getParticleClay());
        putNumber(map, KF_INDEX_EFFECTIVE_DIAMETER_D10, soilOriginal.getEffectiveDiameterD10());
        putNumber(map, KF_INDEX_AVERAGE_DIAMETER_D50, soilOriginal.getAverageDiameterD50());
        putNumber(map, KF_INDEX_LIMITING_DIAMETER_D60, soilOriginal.getLimitingDiameterD60());
        putNumber(map, KF_INDEX_UNIFORMITY_COEFF, soilOriginal.getUniformityCoeffCu());
        putNumber(map, KF_INDEX_CURVATURE_COEFF, soilOriginal.getCurvatureCoeffCc());
        samplingDto.getChildren().add(kfRow);
    }

    private void mergeRockTestIntoYyMap(List<UkProjectRockUniaxialOriginal> uniaxialOriginalList,
                                        List<UkProjectRockPointLoadOriginal> pointLoadOriginalList,
                                        Map<Integer, String> map) {
        UkProjectRockUniaxialOriginal uniaxialOriginal = pickPreferredRecord(
                uniaxialOriginalList, UkProjectRockUniaxialOriginal::getSortOrder
        );
        if (uniaxialOriginal != null) {
            putString(map, YY_INDEX_FIELD_NAME, uniaxialOriginal.getFieldName());
            putNumber(map, YY_INDEX_NATURAL_DENSITY, uniaxialOriginal.getNaturalDensity());
            putNumber(map, YY_INDEX_DRY_DENSITY, uniaxialOriginal.getDriedDensity());
            putNumber(map, YY_INDEX_SATURATED_DENSITY, uniaxialOriginal.getSaturatedDensity());
        }

        BigDecimal naturalStrength = averageUniaxialStrength(
                uniaxialOriginalList,
                UkProjectRockUniaxialOriginal::getNaturalAvgStrength,
                UkProjectRockUniaxialOriginal::getNaturalStrength1,
                UkProjectRockUniaxialOriginal::getNaturalStrength2,
                UkProjectRockUniaxialOriginal::getNaturalStrength3
        );
        BigDecimal driedStrength = averageUniaxialStrength(
                uniaxialOriginalList,
                UkProjectRockUniaxialOriginal::getDriedAvgStrength,
                UkProjectRockUniaxialOriginal::getDriedStrength1,
                UkProjectRockUniaxialOriginal::getDriedStrength2,
                UkProjectRockUniaxialOriginal::getDriedStrength3
        );
        BigDecimal saturatedStrength = averageUniaxialStrength(
                uniaxialOriginalList,
                UkProjectRockUniaxialOriginal::getSaturatedAvgStrength,
                UkProjectRockUniaxialOriginal::getSaturatedStrength1,
                UkProjectRockUniaxialOriginal::getSaturatedStrength2,
                UkProjectRockUniaxialOriginal::getSaturatedStrength3
        );
        putNumber(map, YY_INDEX_NATURAL_STRENGTH, naturalStrength);
        putNumber(map, YY_INDEX_DRY_STRENGTH, driedStrength);
        putNumber(map, YY_INDEX_SATURATED_STRENGTH, saturatedStrength);
        putNumber(map, YY_INDEX_SOFTENING_COEFF, calculateSofteningCoefficient(saturatedStrength, driedStrength));

        UkProjectRockPointLoadOriginal pointLoadOriginal = pickPreferredRecord(
                pointLoadOriginalList, UkProjectRockPointLoadOriginal::getSortOrder
        );
        if (pointLoadOriginal != null) {
            if (!map.containsKey(YY_INDEX_FIELD_NAME)) {
                putString(map, YY_INDEX_FIELD_NAME, pointLoadOriginal.getFieldName());
            }
        }
        putNumber(map, YY_INDEX_POINT_LOAD_STRENGTH, averagePointLoadStrength(pointLoadOriginalList));
    }

    private BigDecimal calculateSofteningCoefficient(BigDecimal saturated, BigDecimal dried) {
        if (saturated == null || dried == null || dried.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        return saturated.divide(dried, 4, BigDecimal.ROUND_HALF_UP);
    }

    private BigDecimal averageUniaxialStrength(List<UkProjectRockUniaxialOriginal> recordList,
                                               Function<UkProjectRockUniaxialOriginal, BigDecimal> averageExtractor,
                                               Function<UkProjectRockUniaxialOriginal, BigDecimal> firstExtractor,
                                               Function<UkProjectRockUniaxialOriginal, BigDecimal> secondExtractor,
                                               Function<UkProjectRockUniaxialOriginal, BigDecimal> thirdExtractor) {
        if (recordList == null || recordList.isEmpty()) {
            return null;
        }
        List<BigDecimal> values = new ArrayList<>();
        for (UkProjectRockUniaxialOriginal record : recordList) {
            if (record == null) {
                continue;
            }
            BigDecimal average = averageExtractor.apply(record);
            if (average != null) {
                values.add(average);
                continue;
            }
            BigDecimal calculatedAverage = averageValues(
                    firstExtractor.apply(record),
                    secondExtractor.apply(record),
                    thirdExtractor.apply(record)
            );
            if (calculatedAverage != null) {
                values.add(calculatedAverage);
            }
        }
        return averageValues(values);
    }

    private BigDecimal averagePointLoadStrength(List<UkProjectRockPointLoadOriginal> recordList) {
        if (recordList == null || recordList.isEmpty()) {
            return null;
        }
        List<BigDecimal> values = recordList.stream()
                .filter(Objects::nonNull)
                .map(UkProjectRockPointLoadOriginal::getPointLoadIndex)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return averageValues(values);
    }

    private BigDecimal averageValues(BigDecimal first, BigDecimal second, BigDecimal third) {
        List<BigDecimal> values = new ArrayList<>();
        if (first != null) {
            values.add(first);
        }
        if (second != null) {
            values.add(second);
        }
        if (third != null) {
            values.add(third);
        }
        return averageValues(values);
    }

    private BigDecimal averageValues(List<BigDecimal> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(values.size()), 4, BigDecimal.ROUND_HALF_UP);
    }

    private BigDecimal sumIfAny(BigDecimal... values) {
        if (values == null || values.length == 0) {
            return null;
        }
        BigDecimal sum = BigDecimal.ZERO;
        boolean hasValue = false;
        for (BigDecimal value : values) {
            if (value != null) {
                sum = sum.add(value);
                hasValue = true;
            }
        }
        return hasValue ? sum : null;
    }

    private BigDecimal subtractIfBoth(BigDecimal left, BigDecimal right) {
        if (left == null || right == null) {
            return null;
        }
        return left.subtract(right);
    }

    private BigDecimal getTemporaryHardnessMolar(GeoWaterCorrosionProcess process) {
        if (process == null) {
            return null;
        }
        return usePhenolHardness(process)
                ? process.getHco3PhenolMolarCalculate()
                : process.getHco3MethylMolarCalculate();
    }

    private BigDecimal getTemporaryHardnessContent(GeoWaterCorrosionProcess process) {
        if (process == null) {
            return null;
        }
        return usePhenolHardness(process)
                ? process.getHco3PhenolHardnessCalculate()
                : process.getHco3MethylHardnessCalculate();
    }

    private boolean usePhenolHardness(GeoWaterCorrosionProcess process) {
        BigDecimal ohEquiv = process.getOhEquivCalculate();
        BigDecimal co3Equiv = process.getCo3EquivCalculate();
        return ohEquiv != null && ohEquiv.compareTo(BigDecimal.ZERO) != 0
                && co3Equiv != null && co3Equiv.compareTo(BigDecimal.ZERO) != 0;
    }

    private void addWaterIonItems(Uk2LiZhengTxtRowDTO zhRow,
                                  String ionName,
                                  BigDecimal content,
                                  BigDecimal molar,
                                  String method) {
        addZhItem(zhRow, ionName + "(mg/L)", content, "水腐蚀", method);
        addZhItem(zhRow, ionName + "(mmol/L)", molar, "水腐蚀", method);
    }

    private BigDecimal calculateSodiumPotassiumMolar(GeoWaterCorrosionProcess process) {
        if (process == null) {
            return null;
        }
        BigDecimal anionMolarTotal = sumIfAny(
                process.getClMolarCalculate(),
                process.getSo4MolarCalculate(),
                process.getHco3MethylMolarCalculate(),
                process.getCo3MolarCalculate(),
                process.getOhMolarCalculate()
        );
        if (anionMolarTotal == null) {
            return null;
        }
        BigDecimal result = anionMolarTotal;
        if (process.getCaMolarCalculate() != null) {
            result = result.subtract(process.getCaMolarCalculate());
        }
        if (process.getMgMolarCalculate() != null) {
            result = result.subtract(process.getMgMolarCalculate());
        }
        if (process.getNh4MolarCalculate() != null) {
            result = result.subtract(process.getNh4MolarCalculate());
        }
        return result;
    }

    private BigDecimal calculateSodiumPotassiumContent(GeoWaterCorrosionProcess process) {
        BigDecimal molar = calculateSodiumPotassiumMolar(process);
        return molar == null ? null : molar.multiply(new BigDecimal("25"));
    }

    private BigDecimal calculateTotalHardnessMolar(GeoWaterCorrosionProcess process) {
        if (process == null) {
            return null;
        }
        return sumIfAny(process.getCaMolarCalculate(), process.getMgMolarCalculate());
    }

    private BigDecimal calculatePermanentHardnessContent(GeoWaterCorrosionProcess process) {
        BigDecimal diff = subtractIfBoth(
                process == null ? null : process.getTotalAlkaliHardnessCalculate(),
                getTemporaryHardnessContent(process)
        );
        return diff == null || diff.compareTo(BigDecimal.ZERO) < 0 ? null : diff;
    }

    private BigDecimal calculatePermanentHardnessMolar(GeoWaterCorrosionProcess process) {
        BigDecimal diff = subtractIfBoth(calculateTotalHardnessMolar(process), getTemporaryHardnessMolar(process));
        return diff == null || diff.compareTo(BigDecimal.ZERO) < 0 ? null : diff;
    }

    private BigDecimal calculateNegativeHardnessContent(GeoWaterCorrosionProcess process) {
        BigDecimal diff = subtractIfBoth(
                getTemporaryHardnessContent(process),
                process == null ? null : process.getTotalAlkaliHardnessCalculate()
        );
        return diff == null || diff.compareTo(BigDecimal.ZERO) <= 0 ? null : diff;
    }

    private BigDecimal calculateNegativeHardnessMolar(GeoWaterCorrosionProcess process) {
        BigDecimal diff = subtractIfBoth(getTemporaryHardnessMolar(process), calculateTotalHardnessMolar(process));
        return diff == null || diff.compareTo(BigDecimal.ZERO) <= 0 ? null : diff;
    }

    private BigDecimal calculateTotalMineralization(GeoWaterCorrosionProcess process) {
        if (process == null) {
            return null;
        }
        BigDecimal halfHco3 = process.getHco3MethylEquivCalculate() == null
                ? null
                : process.getHco3MethylEquivCalculate().multiply(new BigDecimal("0.5"));
        return sumIfAny(
                calculateSodiumPotassiumContent(process),
                process.getCaEquivCalculate(),
                process.getMgEquivCalculate(),
                process.getNh4Content(),
                process.getClEquivCalculate(),
                process.getSo4EquivCalculate(),
                process.getCo3EquivCalculate(),
                process.getOhEquivCalculate(),
                halfHco3
        );
    }

    private void addZhItem(Uk2LiZhengTxtRowDTO parent, String itemName, BigDecimal itemValue, String itemType, String method) {
        if (itemValue == null) {
            return;
        }
        Uk2LiZhengTxtRowDTO itemRow = new Uk2LiZhengTxtRowDTO();
        itemRow.setCategory("ZH");
        itemRow.setRowPrefix("%");

        Map<Integer, String> map = itemRow.getMap();
        putString(map, ZH_ITEM_INDEX_NAME, itemName);
        putNumber(map, ZH_ITEM_INDEX_RESULT, itemValue);
        putString(map, ZH_ITEM_INDEX_TYPE, itemType);
        putString(map, ZH_ITEM_INDEX_METHOD, method);
        parent.getChildren().add(itemRow);
    }

    private <T extends BaseEntity> T pickPreferredRecord(List<T> recordList, Function<T, Integer> sortExtractor) {
        if (recordList == null || recordList.isEmpty()) {
            return null;
        }
        return recordList.stream()
                .filter(Objects::nonNull)
                .sorted(
                        Comparator
                                .comparing((T item) -> normalizeSort(sortExtractor.apply(item)))
                                .thenComparing(item -> normalizeDate(item.getCreateTime()), Comparator.reverseOrder())
                )
                .findFirst()
                .orElse(null);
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

    private Integer normalizeSort(Integer sortOrder) {
        return sortOrder == null ? Integer.MAX_VALUE : sortOrder;
    }

    private Date normalizeDate(Date date) {
        return date == null ? new Date(0L) : date;
    }

    private void putString(Map<Integer, String> map, Integer index, String value) {
        if (value == null) {
            return;
        }
        String trimValue = value.trim();
        if (!trimValue.isEmpty()) {
            map.put(index, trimValue);
        }
    }

    private void putNumber(Map<Integer, String> map, Integer index, BigDecimal value) {
        if (value == null) {
            return;
        }
        map.put(index, formatNumber(value));
    }

    private void putDate(Map<Integer, String> map, Integer index, Date date) {
        if (date == null) {
            return;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy.M.d", Locale.CHINA);
        map.put(index, format.format(date));
    }

    private void ensureColumn(Map<Integer, String> map, Integer index) {
        if (!map.containsKey(index)) {
            map.put(index, "");
        }
    }

    private void putParticipation(Map<Integer, String> map, Integer index, BigDecimal value) {
        if (value == null) {
            return;
        }
        map.put(index, "1");
    }

    private String formatNumber(BigDecimal value) {
        if (value == null) {
            return null;
        }
        BigDecimal normalized = value.stripTrailingZeros();
        return normalized.toPlainString();
    }

    private String normalizeKey(String source) {
        if (source == null) {
            return "";
        }
        return source.trim().toLowerCase();
    }

    private String normalizeDisplayString(String source) {
        if (source == null) {
            return "";
        }
        String normalized = source.trim();
        return "null".equalsIgnoreCase(normalized) ? "" : normalized;
    }

    private BigDecimal toBigDecimal(Double value) {
        if (value == null) {
            return null;
        }
        return new BigDecimal(String.valueOf(value));
    }

    private BigDecimal firstNonNull(BigDecimal first, BigDecimal second) {
        return first != null ? first : second;
    }

    private ShearMethodType resolveShearMethodType(String shearMethod) {
        if (shearMethod == null) {
            return null;
        }
        String normalized = shearMethod.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return null;
        }
        if ("cq".equals(normalized) || normalized.contains("固结快剪")) {
            return ShearMethodType.CONSOLIDATED_FAST;
        }
        if ("s".equals(normalized) || normalized.contains("慢剪")) {
            return ShearMethodType.SLOW;
        }
        if ("q".equals(normalized) || normalized.contains("快剪")) {
            return ShearMethodType.FAST;
        }
        return null;
    }

    private TriaxialMethodType resolveTriaxialMethodType(String triaxialMethod) {
        if (triaxialMethod == null) {
            return null;
        }
        String normalized = triaxialMethod.trim()
                .replaceAll("\\s+", "")
                .replace('（', '(')
                .replace('）', ')')
                .toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return null;
        }
        if (normalized.contains("不固结不排水") || normalized.contains("UU")) {
            return TriaxialMethodType.UU;
        }
        if (normalized.contains("固结不排水") || normalized.contains("CU")) {
            return TriaxialMethodType.CU;
        }
        if (normalized.contains("固结排水") || normalized.contains("CD")) {
            return TriaxialMethodType.CD;
        }
        return null;
    }

    private enum ShearMethodType {
        FAST("快剪"),
        CONSOLIDATED_FAST("固结快剪"),
        SLOW("慢剪");

        private final String label;

        ShearMethodType(String label) {
            this.label = label;
        }
    }

    private enum TriaxialMethodType {
        UU("不固结不排水剪"),
        CU("固结不排水剪"),
        CD("固结排水剪");

        private final String label;

        TriaxialMethodType(String label) {
            this.label = label;
        }
    }

}
