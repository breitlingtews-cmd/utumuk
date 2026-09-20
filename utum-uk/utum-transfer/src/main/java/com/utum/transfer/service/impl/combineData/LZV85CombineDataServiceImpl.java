package com.utum.transfer.service.impl.combineData;

import com.utum.borehole.domain.ZkInsituTest;
import com.utum.common.utils.bean.BeanUtils;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import com.utum.transfer.common.FieldHandler;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.BoreholeData;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.Uk2LiZhengTxtRowDTO;
import com.utum.transfer.service.combineData.ILZV85CombineDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author cq
 * @description 将钻孔数据组合成导出理正8.5txt所需的格式化的数据
 * @date 2024/4/29
 */
@Slf4j
@Service
public class LZV85CombineDataServiceImpl implements ILZV85CombineDataService {

    private static final int QY_INDEX_ANGLE_DRY = 13;
    private static final int QY_INDEX_ANGLE_WET = 14;
    private static final int GJ_INDEX_COMPRESSION_INDEX = 81;
    private static final int GJ_INDEX_SWELLING_INDEX = 82;
    private static final int GJ_INDEX_PRE_CONSOLIDATION_PRESSURE = 83;

    @Autowired
    private FieldHandler fieldHandler;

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

            // 处理钻孔设计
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

            Map<String, List<UkProjectSoilTestGeoOriginal>> soilBySampleNo = groupSoilBySampleNo(
                    boreholeData.getSoilTestGeoOriginalList()
            );

            // 添加取样子信息
            boreholeData.getZkSamplingList().forEach(zkSampling -> {
                Uk2LiZhengTxtRowDTO samplingDto = new Uk2LiZhengTxtRowDTO();
                // 设置类别为 QY
                samplingDto.setCategory("QY");
                fieldHandler.handleObj(zkSampling, samplingDto);
                UkProjectSoilTestGeoOriginal soilOriginal = pickPreferredSoilOriginal(
                        soilBySampleNo.get(normalizeKey(zkSampling.getSamplingCode()))
                );
                mergeSoilTestAngleIntoQyMap(soilOriginal, samplingDto.getMap());
                addConsolidationRow(samplingDto, soilOriginal);
                children.add(samplingDto);
            });

            //添加水位子信息
            boreholeData.getZkWaterLevelList().forEach(zkWaterLevel -> {
                // 8.5版本中 一条数据库中的水位数据 需要存储为两条理正数据 所以手动进行处理
                if (zkWaterLevel.getFirstWaterLevel() != null && zkWaterLevel.getFirstWaterTime() != null) {
                    // 添加一条初见水位数据
                    Uk2LiZhengTxtRowDTO FirstWaterLevelDto = createWaterLevelDto(zkWaterLevel.getFirstWaterLevel(), "0", zkWaterLevel.getFirstWaterTime(), zkWaterLevel.getGroundwaterTemperature(), zkWaterLevel.getGroundwaterType());
                    children.add(FirstWaterLevelDto);
                }
                if (zkWaterLevel.getStableWaterLevel() != null && zkWaterLevel.getStableWaterTime() != null) {
                    // 添加一条稳定水位数据
                    Uk2LiZhengTxtRowDTO stableWaterLevelDto = createWaterLevelDto(zkWaterLevel.getStableWaterLevel(), "1", zkWaterLevel.getStableWaterTime(), zkWaterLevel.getGroundwaterTemperature(), zkWaterLevel.getGroundwaterType());
                    children.add(stableWaterLevelDto);
                }
            });

            //添加原位实验信息
            boreholeData.getZkInsituTestList().forEach(zkInsituTest -> {
                //原位实验需要对类型进行判断之后再去确定 BG 还是DT
                String testType = zkInsituTest.getTestType();
                // 检查 testType 是否包含"标贯""1" 代表标贯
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

    private void mergeSoilTestAngleIntoQyMap(UkProjectSoilTestGeoOriginal soilOriginal, Map<Integer, String> map) {
        if (soilOriginal == null) {
            return;
        }
        putNumber(map, QY_INDEX_ANGLE_DRY, soilOriginal.getAngleOfReposeDry());
        putNumber(map, QY_INDEX_ANGLE_WET, soilOriginal.getAngleOfReposeWet());
    }

    private void addConsolidationRow(Uk2LiZhengTxtRowDTO samplingDto, UkProjectSoilTestGeoOriginal soilOriginal) {
        if (samplingDto == null || soilOriginal == null) {
            return;
        }
        if (soilOriginal.getCompressionIndexCc() == null
                && soilOriginal.getSwellingIndexCs() == null
                && soilOriginal.getPreConsolidationPressure() == null) {
            return;
        }

        Uk2LiZhengTxtRowDTO gjRow = new Uk2LiZhengTxtRowDTO();
        gjRow.setCategory("GJ");
        Map<Integer, String> map = gjRow.getMap();
        putNumber(map, GJ_INDEX_COMPRESSION_INDEX, soilOriginal.getCompressionIndexCc());
        putNumber(map, GJ_INDEX_SWELLING_INDEX, soilOriginal.getSwellingIndexCs());
        putNumber(map, GJ_INDEX_PRE_CONSOLIDATION_PRESSURE, soilOriginal.getPreConsolidationPressure());
        samplingDto.getChildren().add(gjRow);
    }

    private Map<String, List<UkProjectSoilTestGeoOriginal>> groupSoilBySampleNo(List<UkProjectSoilTestGeoOriginal> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        return source.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(item -> normalizeKey(item.getSampleNo())))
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

    private UkProjectSoilTestGeoOriginal pickPreferredSoilOriginal(List<UkProjectSoilTestGeoOriginal> recordList) {
        if (recordList == null || recordList.isEmpty()) {
            return null;
        }
        return recordList.stream()
                .filter(Objects::nonNull)
                .sorted(
                        Comparator
                                .comparing((UkProjectSoilTestGeoOriginal item) -> normalizeSort(item.getSortOrder()))
                                .thenComparing(item -> normalizeDate(item.getCreateTime()), Comparator.reverseOrder())
                )
                .findFirst()
                .orElse(null);
    }

    private Integer normalizeSort(Integer sortOrder) {
        return sortOrder == null ? Integer.MAX_VALUE : sortOrder;
    }

    private Date normalizeDate(Date date) {
        return date == null ? new Date(0L) : date;
    }

    private void putNumber(Map<Integer, String> map, Integer index, BigDecimal value) {
        if (value == null) {
            return;
        }
        map.put(index, formatNumber(value));
    }

    private String formatNumber(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.stripTrailingZeros().toPlainString();
    }

    private String normalizeKey(String source) {
        if (source == null) {
            return "";
        }
        return source.trim().toLowerCase();
    }

    /**
     * @Description: 创建水位子信息
     * @author cq
     * @date 2024/4/30
     */
    private Uk2LiZhengTxtRowDTO createWaterLevelDto(Double waterLevel, String waterType, LocalDateTime waterTime, Double groundwaterTemp, String groundwaterType) {
        // 添加一条初见水位数据
        Uk2LiZhengTxtRowDTO waterLevelDto = new Uk2LiZhengTxtRowDTO();
        // 设置类别为 SW
        waterLevelDto.setCategory("SW");
        Map<Integer, String> map = waterLevelDto.getMap();
        map.put(1, waterLevel.toString()); // 存储水位深度
        map.put(2, waterType);  // 地下水类型

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.M.d");
        String dateValue = waterTime.format(formatter);
        map.put(4, dateValue);  // 存储水位日期

        map.put(5, groundwaterTemp == null ? null : groundwaterTemp.toString()); // 存储地下水温度


        switch (groundwaterType) {
            case "上层滞水":
                map.put(7, "1");
                break;
            case "潜水":
                map.put(7, "2");
                break;
            case "承压水":
                map.put(7, "3");
                break;
            default:
                map.put(7, "4"); // 其他类型
                break;
        }
        return waterLevelDto;
    }

}
