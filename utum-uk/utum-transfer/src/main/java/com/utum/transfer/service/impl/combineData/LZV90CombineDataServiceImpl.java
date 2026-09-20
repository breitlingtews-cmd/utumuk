package com.utum.transfer.service.impl.combineData;

import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.domain.ZkSamplingRock;
import com.utum.common.core.domain.BaseEntity;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.utils.bean.BeanUtils;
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

            // 常规土样取样信息
            soilSamplings.forEach(zkSampling -> {
                    Uk2LiZhengTxtRowDTO samplingDto = new Uk2LiZhengTxtRowDTO();
                    samplingDto.setCategory("QY");
                    zkSampling.setSamplingLength(0.15d);
                    zkSampling.setStratumCode("");
                    fieldHandler.handleObj(zkSampling, samplingDto);
                    children.add(samplingDto);
            });

            // 岩样取样信息
            rockSamplings.forEach(zkSamplingRock -> {
                    Uk2LiZhengTxtRowDTO samplingDto = new Uk2LiZhengTxtRowDTO();
                    samplingDto.setCategory("YY");
                    zkSamplingRock.setSamplingLength(0.15d);
                    zkSamplingRock.setStratumCode("");
                    fieldHandler.handleObj(zkSamplingRock, samplingDto);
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
        return Collections.emptyList();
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
