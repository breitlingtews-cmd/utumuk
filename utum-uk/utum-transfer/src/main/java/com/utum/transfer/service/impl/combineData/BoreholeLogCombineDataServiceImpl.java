package com.utum.transfer.service.impl.combineData;

import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkMeasure;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.ZkWaterLevel;
import com.utum.common.core.domain.entity.SysDictData;
import com.utum.common.utils.DictUtils;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.transfer.domain.dto.boreholeLog.BoreholeLogData;
import com.utum.transfer.domain.dto.boreholeLog.DrillLogDataDTO;
import com.utum.transfer.domain.dto.boreholeLog.DrillStratumDTO;
import com.utum.transfer.service.combineData.IBoreholeLogCombineDataService;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author cq
 * @description 将钻孔数据组合成导出理正8.5txt所需的格式化的数据
 * @date 2024/5/6
 */
@Service
public class BoreholeLogCombineDataServiceImpl implements IBoreholeLogCombineDataService {

    private static final String LAYER_AGE_DICT_TYPE = "layer_age";
    private static final String LAYER_ORIGIN_DICT_TYPE = "layer_origin";
    private static final String UNKNOWN_AGE = "未知";

    /**
     * @param boreholeLogDataList 某项目的钻孔数据集合
     * @return 钻孔柱状图数据集合
     * @Description: 将钻孔数据组合成DrillLogData1DTO钻孔柱状图数据
     * @author cq
     * @date 2024/5/6
     */
    @Override
    public List<DrillLogDataDTO> combineData(List<BoreholeLogData> boreholeLogDataList) {
        List<DrillLogDataDTO> drillLogDataDTOList = boreholeLogDataList.stream().map(boreholeData -> {
            // 每个钻孔创建一个DrillLogData1DTO
            DrillLogDataDTO drillLogDataDTO = new DrillLogDataDTO();

            // 设置项目名称
            drillLogDataDTO.setProjectName(boreholeData.getUkProject().getProjectName());

            // 设置标题
            drillLogDataDTO.setTitle("钻孔柱状图");

            // 设置钻孔编号
            drillLogDataDTO.setBoreholeNumber(boreholeData.getZkDesign().getBoreholeCode());

            //设置里程
            drillLogDataDTO.setStationName(boreholeData.getZkDesign().getStationName());

            //设置孔口直径
            drillLogDataDTO.setHoleDiameter(boreholeData.getZkDesign().getHoleDiameter());

            //设置钻孔类型
            drillLogDataDTO.setBoreType(boreholeData.getZkDesign().getBoreType());

            // 设置钻孔性质
            drillLogDataDTO.setBoreholeProperty(boreholeData.getZkDesign().getBoreholeProperty());

            // 设置孔口高程
            ZkDesign zkDesign = boreholeData.getZkDesign();
            ZkMeasure zkMeasure = boreholeData.getZkMeasure();
/*            if (zkMeasure != null) {
                drillLogDataDTO.setOrificeElevation(zkMeasure.getAltitude());
                drillLogDataDTO.setX(String.valueOf(zkMeasure.getCoordinateE()));
                drillLogDataDTO.setY(String.valueOf(zkMeasure.getCoordinateN()));
            } else {
                drillLogDataDTO.setOrificeElevation(zkDesign.getOrificeElevation());
                drillLogDataDTO.setX(String.valueOf(zkDesign.getCoordinateE()));
                drillLogDataDTO.setY(String.valueOf(zkDesign.getCoordinateN()));
            }*/
            if (zkMeasure != null) {
                drillLogDataDTO.setOrificeElevation(zkMeasure.getAltitude());
            } else {
                drillLogDataDTO.setOrificeElevation(zkDesign.getOrificeElevation());
            }
            drillLogDataDTO.setX(formatText(zkDesign.getCoordinateE()));
            drillLogDataDTO.setY(formatText(zkDesign.getCoordinateN()));


            // 设置开孔终孔
            // 定义日期格式
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd");
            if (boreholeData.getZkOpenhole() != null && boreholeData.getZkOpenhole().getCreateTime() != null) {
                // 格式化日期
                String startDate = boreholeData.getZkOpenhole().getCreateTime().format(formatter);
                drillLogDataDTO.setStartDate(startDate);
            }
            if (boreholeData.getZkEndingInfo() != null && boreholeData.getZkEndingInfo().getCreateTime() != null) {
                // 格式化日期
                String endDate = boreholeData.getZkEndingInfo().getCreateTime().format(formatter);
                if (endDate.length() > 10) {
                    endDate = endDate.substring(0, 10);
                }
                drillLogDataDTO.setEndDate(endDate);
            }

            // 设置原位试验
            drillLogDataDTO.setZkInsituTests(boreholeData.getZkInsituTestList());

            // 设置取样信息
            drillLogDataDTO.setZkSamplings(boreholeData.getZkSamplingList());

            // 设置水位信息
            ZkWaterLevel zkWaterLevel = boreholeData.getZkWaterLevel();
            if (zkWaterLevel != null) {
                if (zkWaterLevel.getFirstWaterLevel() != null) {
                    // 设置初见水位深度
                    drillLogDataDTO.setInitialWaterLevelDepth(zkWaterLevel.getFirstWaterLevel().toString());
                }
                if (zkWaterLevel.getStableWaterLevel() != null) {
                    // 设置稳定水位深度
                    drillLogDataDTO.setFixedWaterLevelDepth(zkWaterLevel.getStableWaterLevel().toString());
                }
                if (zkWaterLevel.getStableWaterTime() != null) {
                    // 设置稳定水位日期
                    String fixedWaterLevelDate = zkWaterLevel.getStableWaterTime().format(formatter);
                    drillLogDataDTO.setFixedWaterLevelDate(fixedWaterLevelDate);
                }
            }

            // 设置地层信息
            List<DrillStratumDTO> stratums = getDrillStratumDTOS(boreholeData);
            drillLogDataDTO.setStratums(stratums);

            return drillLogDataDTO;
        }).collect(Collectors.toList());
        
        // 对钻孔编号进行排序
        sortDrillLogDataByBoreholeNumber(drillLogDataDTOList);
        
        return drillLogDataDTOList;
    }

    /**
     * @param boreholeData 钻孔日志数据，包含英国标准地层列表和钻孔地层描述列表。
     * @return DrillStratumDTO 地层数据传输对象列表，每个对象包含地层的年龄、编号、名称、底部深度
     * @Description: 根据钻孔数据获取钻探地层数据传输对象列表。
     * @author cq
     * @date 2024/5/6
     */
    private List<DrillStratumDTO> getDrillStratumDTOS(BoreholeLogData boreholeData) {
        List<DrillStratumDTO> stratums = new ArrayList<>();
        List<UkStandardStratum> ukStandardStratumList = boreholeData.getUkStandardStratumList();
        List<ZkStratumDescription> zkStratumDescriptionList = boreholeData.getZkStratumDescriptionList();
        // 把每一个地层描述信息都添加到DrillLogDataDTO的stratums列表中
        zkStratumDescriptionList.forEach(zkStratumDescription -> {
            Optional<UkStandardStratum> matchingStratum = findMatchingStratum(ukStandardStratumList, zkStratumDescription);
            UkStandardStratum standardStratum = matchingStratum.orElse(null);

            // 钻孔柱状图导出只展示时代成因符号；原始数据只有中文时，使用字典反查符号。
            String age = getAge(zkStratumDescription, standardStratum);
            DrillStratumDTO drillStratumDTO = new DrillStratumDTO(age
                    , zkStratumDescription.getStratumCode()
                    , zkStratumDescription.getStratumName()
                    , zkStratumDescription.getStratumBottomDepth()
                    , zkStratumDescription.getStratumTopDepth()
                    , buildStratumDescription(zkStratumDescription, standardStratum),
                    zkStratumDescription.getRecoveryRatio());
            stratums.add(drillStratumDTO);
        });
        return stratums;
    }

    /**
     * @param ukStandardStratum 标准地层
     * @return 地层时代和成因
     * @Description: 获取地层时代和成因
     * @author cq
     * @date 2024/5/6
     */
    public String getAge(UkStandardStratum ukStandardStratum) {
        return getAge(null, ukStandardStratum);
    }

    private String getAge(ZkStratumDescription zkStratumDescription, UkStandardStratum ukStandardStratum) {
        String layerAge = null;
        String layerOrigin = null;
        if (ukStandardStratum != null) {
            layerAge = ukStandardStratum.getLayerAge();
            layerOrigin = ukStandardStratum.getLayerOrigin();
        }
        if (!hasText(layerAge) && zkStratumDescription != null) {
            layerAge = zkStratumDescription.getGeologicalEra();
        }
        if (!hasText(layerOrigin) && zkStratumDescription != null) {
            layerOrigin = zkStratumDescription.getGeologicalOrigin();
        }

        LayerDictInfo ageInfo = resolveDictInfo(layerAge, LAYER_AGE_DICT_TYPE, false);
        LayerDictInfo originInfo = resolveDictInfo(layerOrigin, LAYER_ORIGIN_DICT_TYPE, true);
        String codeText = formatGeologicalCode(ageInfo.getCode(), originInfo.getCode());

        if (hasText(codeText)) {
            return codeText;
        }
        return UNKNOWN_AGE;
    }

    private Optional<UkStandardStratum> findMatchingStratum(List<UkStandardStratum> ukStandardStratumList,
                                                           ZkStratumDescription zkStratumDescription) {
        if (ukStandardStratumList == null || ukStandardStratumList.isEmpty() || zkStratumDescription == null) {
            return Optional.empty();
        }
        String standardStratumId = zkStratumDescription.getStandardStratumId();
        if (hasText(standardStratumId)) {
            Optional<UkStandardStratum> matchingStratum = ukStandardStratumList.stream()
                    .filter(ukStandardStratum -> standardStratumId.equals(ukStandardStratum.getId()))
                    .findFirst();
            if (matchingStratum.isPresent()) {
                return matchingStratum;
            }
        }
        String stratumCode = zkStratumDescription.getStratumCode();
        if (hasText(stratumCode)) {
            Optional<UkStandardStratum> matchingStratum = ukStandardStratumList.stream()
                    .filter(ukStandardStratum -> stratumCode.equals(ukStandardStratum.getLayerCode()))
                    .findFirst();
            if (matchingStratum.isPresent()) {
                return matchingStratum;
            }
        }
        String stratumName = zkStratumDescription.getStratumName();
        if (!hasText(stratumName)) {
            return Optional.empty();
        }
        return ukStandardStratumList.stream()
                .filter(ukStandardStratum -> stratumName.equals(ukStandardStratum.getLayerName()))
                .findFirst();
    }

    private LayerDictInfo resolveDictInfo(String rawValue, String dictType, boolean origin) {
        String rawText = trimToEmpty(rawValue);
        String code = origin ? normalizeOriginCode(extractCode(rawText)) : normalizeAgeCode(extractCode(rawText));
        String dictText = findDictTextByCode(dictType, code);
        String textForMeaning = hasText(dictText) ? dictText : rawText;
        String meaning = extractChineseMeaning(textForMeaning);
        if (!hasText(code) && hasText(meaning)) {
            code = origin ? normalizeOriginCode(findDictCodeByMeaning(dictType, meaning))
                    : normalizeAgeCode(findDictCodeByMeaning(dictType, meaning));
            if (!hasText(dictText) && hasText(code)) {
                dictText = findDictTextByCode(dictType, code);
                meaning = extractChineseMeaning(dictText);
            }
        }

        if (origin) {
            meaning = resolveOriginMeaning(code, rawText, meaning);
        } else {
            meaning = compactAgeMeaning(code, meaning);
        }
        return new LayerDictInfo(code, meaning);
    }

    private String findDictTextByCode(String dictType, String code) {
        if (!hasText(dictType) || !hasText(code)) {
            return "";
        }
        List<SysDictData> dictDataList = DictUtils.getDictCache(dictType);
        if (dictDataList == null || dictDataList.isEmpty()) {
            return "";
        }
        String normalizedCode = normalizeCompareCode(code);
        for (SysDictData dictData : dictDataList) {
            String dictLabel = firstText(dictData.getDictLabel(), dictData.getDictValue());
            String dictValue = firstText(dictData.getDictValue(), dictData.getDictLabel());
            if (normalizedCode.equals(normalizeCompareCode(extractCode(dictLabel)))
                    || normalizedCode.equals(normalizeCompareCode(extractCode(dictValue)))) {
                return hasText(dictLabel) ? dictLabel : dictValue;
            }
        }
        return "";
    }

    private String findDictCodeByMeaning(String dictType, String meaning) {
        if (!hasText(dictType) || !hasText(meaning)) {
            return "";
        }
        List<SysDictData> dictDataList = DictUtils.getDictCache(dictType);
        if (dictDataList == null || dictDataList.isEmpty()) {
            return "";
        }
        String normalizedMeaning = normalizeMeaningForMatch(meaning);
        StringBuilder codeBuilder = new StringBuilder();
        for (SysDictData dictData : dictDataList) {
            String dictText = firstText(dictData.getDictLabel(), dictData.getDictValue());
            String dictMeaning = extractChineseMeaning(dictText);
            String normalizedDictMeaning = normalizeMeaningForMatch(dictMeaning);
            if (hasText(normalizedDictMeaning)
                    && (normalizedMeaning.contains(normalizedDictMeaning)
                    || normalizedDictMeaning.contains(normalizedMeaning))) {
                String code = extractCode(dictText);
                if (hasText(code)) {
                    if (codeBuilder.length() > 0) {
                        codeBuilder.append("+");
                    }
                    codeBuilder.append(code);
                }
            }
        }
        return codeBuilder.toString();
    }

    private String resolveOriginMeaning(String originCode, String rawText, String meaning) {
        String normalizedCode = normalizeOriginCode(originCode);
        if (normalizedCode.contains("+")) {
            String combinedMeaning = buildCombinedOriginMeaning(normalizedCode);
            if (hasText(combinedMeaning)) {
                return combinedMeaning;
            }
        }
        if (!hasText(meaning)) {
            meaning = extractChineseMeaning(rawText);
        }
        return ensureLayerSuffix(meaning);
    }

    private String buildCombinedOriginMeaning(String originCode) {
        String[] codes = originCode.split("\\+");
        StringBuilder builder = new StringBuilder();
        for (String code : codes) {
            String dictText = findDictTextByCode(LAYER_ORIGIN_DICT_TYPE, code);
            String meaning = removeLayerSuffix(extractChineseMeaning(dictText));
            if (hasText(meaning)) {
                builder.append(meaning);
            }
        }
        return builder.length() > 0 ? builder.append("层").toString() : "";
    }

    private String buildStratumDescription(ZkStratumDescription zkStratumDescription, UkStandardStratum ukStandardStratum) {
        String weatheringDegree = trimToEmpty(zkStratumDescription.getWeatheringDegree());
        if (!hasText(weatheringDegree) && ukStandardStratum != null) {
            weatheringDegree = trimToEmpty(ukStandardStratum.getWeatheringDegree());
        }

        StringBuilder descriptionBuilder = new StringBuilder();
        String stratumName = trimToEmpty(zkStratumDescription.getStratumName());
        String description = trimToEmpty(zkStratumDescription.getDescription());
        if (hasText(stratumName)) {
            descriptionBuilder.append(stratumName);
        }
        if (hasText(description)) {
            if (descriptionBuilder.length() > 0) {
                descriptionBuilder.append(":");
            }
            descriptionBuilder.append(description);
        }

        if (hasText(weatheringDegree) && descriptionBuilder.length() > 0) {
            return weatheringDegree + descriptionBuilder;
        }
        if (hasText(weatheringDegree)) {
            return weatheringDegree;
        }
        return descriptionBuilder.toString();
    }

    private String buildAgeMeaning(String ageMeaning, String originMeaning) {
        if (!hasText(ageMeaning) && !hasText(originMeaning)) {
            return "";
        }
        if (!hasText(originMeaning)) {
            return ageMeaning;
        }
        if (!hasText(ageMeaning)) {
            return ensureLayerSuffix(originMeaning);
        }
        return ageMeaning + ensureLayerSuffix(originMeaning);
    }

    private String compactAgeMeaning(String ageCode, String meaning) {
        String value = trimToEmpty(meaning);
        String normalizedAgeCode = normalizeAgeCode(ageCode);
        if ("Q".equals(normalizedAgeCode) || "Q4".equals(normalizedAgeCode)) {
            int fourthSystemIndex = value.indexOf("第四系");
            if (fourthSystemIndex >= 0) {
                return "第四系";
            }
        }
        int worldIndex = value.lastIndexOf("界");
        if (worldIndex >= 0 && worldIndex < value.length() - 1) {
            return value.substring(worldIndex + 1).trim();
        }
        return value;
    }

    private String formatGeologicalCode(String ageCode, String originCode) {
        String formattedAgeCode = formatAgeCode(ageCode);
        String formattedOriginCode = toSuperscript(normalizeOriginCode(originCode));
        if (hasText(formattedAgeCode) && hasText(formattedOriginCode)) {
            return formattedAgeCode + formattedOriginCode;
        }
        return hasText(formattedAgeCode) ? formattedAgeCode : formattedOriginCode;
    }

    private String formatAgeCode(String ageCode) {
        String normalizedAgeCode = normalizeAgeCode(ageCode);
        if (!hasText(normalizedAgeCode)) {
            return "";
        }
        int digitStart = -1;
        for (int i = 0; i < normalizedAgeCode.length(); i++) {
            if (Character.isDigit(normalizedAgeCode.charAt(i))) {
                digitStart = i;
                break;
            }
        }
        if (digitStart < 0) {
            return normalizedAgeCode;
        }
        String prefix = normalizedAgeCode.substring(0, digitStart);
        String digits = normalizedAgeCode.substring(digitStart);
        if (digits.length() > 1 && prefix.equalsIgnoreCase("Q")) {
            return prefix + toSubscript(digits.substring(0, 1)) + toSuperscript(digits.substring(1));
        }
        return prefix + toSubscript(digits);
    }

    private String toSubscript(String value) {
        StringBuilder builder = new StringBuilder();
        String text = trimToEmpty(value);
        for (int i = 0; i < text.length(); i++) {
            switch (text.charAt(i)) {
                case '0': builder.append('₀'); break;
                case '1': builder.append('₁'); break;
                case '2': builder.append('₂'); break;
                case '3': builder.append('₃'); break;
                case '4': builder.append('₄'); break;
                case '5': builder.append('₅'); break;
                case '6': builder.append('₆'); break;
                case '7': builder.append('₇'); break;
                case '8': builder.append('₈'); break;
                case '9': builder.append('₉'); break;
                default: builder.append(text.charAt(i)); break;
            }
        }
        return builder.toString();
    }

    private String toSuperscript(String value) {
        StringBuilder builder = new StringBuilder();
        String text = trimToEmpty(value);
        for (int i = 0; i < text.length(); i++) {
            switch (text.charAt(i)) {
                case '0': builder.append('⁰'); break;
                case '1': builder.append('¹'); break;
                case '2': builder.append('²'); break;
                case '3': builder.append('³'); break;
                case '4': builder.append('⁴'); break;
                case '5': builder.append('⁵'); break;
                case '6': builder.append('⁶'); break;
                case '7': builder.append('⁷'); break;
                case '8': builder.append('⁸'); break;
                case '9': builder.append('⁹'); break;
                case '+': builder.append('⁺'); break;
                case '-': builder.append('⁻'); break;
                case 'a': builder.append('ᵃ'); break;
                case 'b': builder.append('ᵇ'); break;
                case 'c': builder.append('ᶜ'); break;
                case 'd': builder.append('ᵈ'); break;
                case 'e': builder.append('ᵉ'); break;
                case 'f': builder.append('ᶠ'); break;
                case 'g': builder.append('ᵍ'); break;
                case 'h': builder.append('ʰ'); break;
                case 'i': builder.append('ⁱ'); break;
                case 'j': builder.append('ʲ'); break;
                case 'k': builder.append('ᵏ'); break;
                case 'l': builder.append('ˡ'); break;
                case 'm': builder.append('ᵐ'); break;
                case 'n': builder.append('ⁿ'); break;
                case 'o': builder.append('ᵒ'); break;
                case 'p': builder.append('ᵖ'); break;
                case 'r': builder.append('ʳ'); break;
                case 's': builder.append('ˢ'); break;
                case 't': builder.append('ᵗ'); break;
                case 'u': builder.append('ᵘ'); break;
                case 'v': builder.append('ᵛ'); break;
                case 'w': builder.append('ʷ'); break;
                case 'x': builder.append('ˣ'); break;
                case 'y': builder.append('ʸ'); break;
                case 'z': builder.append('ᶻ'); break;
                default: builder.append(text.charAt(i)); break;
            }
        }
        return builder.toString();
    }

    private String extractCode(String text) {
        String value = trimToEmpty(text);
        if (!hasText(value)) {
            return "";
        }
        boolean containsChinese = containsChinese(value);
        StringBuilder builder = new StringBuilder();
        boolean previousIsSeparator = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (isCodeCharacter(c)) {
                builder.append(c);
                previousIsSeparator = false;
            } else if (Character.isWhitespace(c)) {
                if (containsChinese) {
                    break;
                }
                if (builder.length() > 0 && !previousIsSeparator) {
                    builder.append('+');
                    previousIsSeparator = true;
                }
            } else {
                break;
            }
        }
        String code = builder.toString();
        return code.endsWith("+") ? code.substring(0, code.length() - 1) : code;
    }

    private boolean isCodeCharacter(char c) {
        return (c >= '0' && c <= '9')
                || (c >= 'a' && c <= 'z')
                || (c >= 'A' && c <= 'Z')
                || c == '+'
                || c == '-';
    }

    private String extractChineseMeaning(String text) {
        String value = trimToEmpty(text);
        for (int i = 0; i < value.length(); i++) {
            if (isChinese(value.charAt(i))) {
                return value.substring(i).trim();
            }
        }
        return "";
    }

    private boolean containsChinese(String text) {
        return trimToEmpty(text).chars().anyMatch(c -> isChinese((char) c));
    }

    private boolean isChinese(char c) {
        return Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN;
    }

    private String normalizeAgeCode(String code) {
        return trimToEmpty(code).replaceAll("\\s+", "").toUpperCase();
    }

    private String normalizeOriginCode(String code) {
        return trimToEmpty(code)
                .replace('＋', '+')
                .replaceAll("\\s+", "+")
                .toLowerCase();
    }

    private String normalizeCompareCode(String code) {
        return normalizeOriginCode(code);
    }

    private String ensureLayerSuffix(String meaning) {
        String value = trimToEmpty(meaning);
        if (!hasText(value) || value.endsWith("层")) {
            return value;
        }
        return value + "层";
    }

    private String removeLayerSuffix(String meaning) {
        String value = trimToEmpty(meaning);
        return value.endsWith("层") ? value.substring(0, value.length() - 1) : value;
    }

    private String normalizeMeaningForMatch(String meaning) {
        return trimToEmpty(meaning)
                .replace("层", "")
                .replace("土", "")
                .replace("沉积", "")
                .replaceAll("\\s+", "");
    }

    private String firstText(String first, String second) {
        return hasText(first) ? first : trimToEmpty(second);
    }

    private boolean hasText(String text) {
        return text != null && !text.trim().isEmpty();
    }

    private String trimToEmpty(String text) {
        if (text == null) {
            return "";
        }
        String value = text.trim();
        return "null".equalsIgnoreCase(value) ? "" : value;
    }

    private String formatText(Object value) {
        return value == null ? "" : trimToEmpty(String.valueOf(value));
    }

    private static class LayerDictInfo {
        private final String code;
        private final String meaning;

        private LayerDictInfo(String code, String meaning) {
            this.code = code;
            this.meaning = meaning;
        }

        private String getCode() {
            return code;
        }

        private String getMeaning() {
            return meaning;
        }
    }

    /**
     * 对钻孔柱状图数据按钻孔编号排序
     * 排序逻辑：先按照字母部分排序，然后按照数字部分排序
     *
     * @param drillLogDataDTOList 钻孔柱状图数据列表
     */
    private void sortDrillLogDataByBoreholeNumber(List<DrillLogDataDTO> drillLogDataDTOList) {
        // 使用自定义的排序规则
        drillLogDataDTOList.sort((dto1, dto2) -> {
            String code1 = dto1.getBoreholeNumber();
            String code2 = dto2.getBoreholeNumber();
            
            if (code1 == null) return -1;
            if (code2 == null) return 1;
            
            // 提取字母前缀和数字部分
            String prefix1 = extractLetterPrefix(code1);
            String prefix2 = extractLetterPrefix(code2);
            
            // 首先比较字母前缀
            int prefixComparison = prefix1.compareTo(prefix2);
            if (prefixComparison != 0) {
                return prefixComparison;
            }
            
            // 提取数字部分
            Integer num1 = extractNumber(code1);
            Integer num2 = extractNumber(code2);
            
            // 如果两个数字都存在，按数字大小排序
            if (num1 != null && num2 != null) {
                return num1.compareTo(num2);
            }
            
            // 如果只有一个有数字，有数字的排在前面
            if (num1 != null) return -1;
            if (num2 != null) return 1;
            
            // 如果都没有提取到数字，则按原始字符串比较
            return code1.compareTo(code2);
        });
    }

    /**
     * 从钻孔编号中提取字母前缀部分
     *
     * @param code 钻孔编号
     * @return 字母前缀
     */
    private String extractLetterPrefix(String code) {
        if (code == null) return "";
        
        StringBuilder prefix = new StringBuilder();
        for (char c : code.toCharArray()) {
            if (Character.isLetter(c)) {
                prefix.append(c);
            } else {
                break;
            }
        }
        return prefix.toString();
    }

    /**
     * 从钻孔编号中提取数字部分
     *
     * @param code 钻孔编号
     * @return 提取的数字，如果没有数字则返回null
     */
    private Integer extractNumber(String code) {
        if (code == null) return null;
        
        // 找到第一个数字的位置
        int startIndex = -1;
        for (int i = 0; i < code.length(); i++) {
            if (Character.isDigit(code.charAt(i))) {
                startIndex = i;
                break;
            }
        }
        
        if (startIndex == -1) return null;
        
        // 提取连续的数字部分
        StringBuilder numStr = new StringBuilder();
        for (int i = startIndex; i < code.length(); i++) {
            char c = code.charAt(i);
            if (Character.isDigit(c)) {
                numStr.append(c);
            } else {
                // 遇到非数字字符停止提取
                break;
            }
        }
        
        try {
            return Integer.parseInt(numStr.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
