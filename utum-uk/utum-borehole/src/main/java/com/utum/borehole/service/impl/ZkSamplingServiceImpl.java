package com.utum.borehole.service.impl;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.EntrustSampingUpdate;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.dto.ZkSamplingQuery;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.borehole.mapper.ZkStratumDescriptionMapper;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.DictUtils;
import com.utum.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkSamplingMapper;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.service.IZkSamplingService;

/**
 * 取样记录Service业务层处理
 *
 * @author cq
 * @date 2024-04-22
 */
@Service
@RequiredArgsConstructor
public class ZkSamplingServiceImpl extends ServiceImpl<ZkSamplingMapper, ZkSampling> implements IZkSamplingService {

    private static final String STAT_GROUP_BY_STRATUM = "stratum";
    private static final String UNKNOWN_STRATUM = "未匹配地层";

    private final ZkSamplingMapper zkSamplingMapper;

    private final ZkDesignMapper zkDesignMapper;

    private final ZkStratumDescriptionMapper zkStratumDescriptionMapper;

    /**
     * 查询取样记录列表
     *
     * @param zkSamplingQuery 取样记录
     * @return 取样记录
     */
    @Override
    public List<ZkSampling> selectZkSamplingList(ZkSamplingQuery zkSamplingQuery) {
        return zkSamplingMapper.selectZkSamplingList(zkSamplingQuery);
    }

    @Override
    public int saveSampling(ZkSampling zkSampling) {
        verifySampling(zkSampling);
        return zkSamplingMapper.insert(zkSampling);
    }

    /**
     * @param zkSampling 取样记录
     * @return 匹配到的地层
     * @Description: 根据取样的顶深和底深匹配地层描述
     * 匹配规则：
     * 1. 常规匹配：根据钻孔ID、深度范围、地层类型匹配
     * 2. 特殊匹配：若取样类型为土样，且未找到土层，则查找岩层中风化程度为"强风化"的地层
     * @author cq
     * @date 2024/4/26
     */
    @Override
    public ZkStratumDescription matchStratum(ZkSampling zkSampling) {
        // 取得字典中 取样类型对应的底层类型名称 如 土样-土层
        String stratumType = DictUtils.getDictValue("zk_sampling_stratum", zkSampling.getSamplingType());
        
        LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
        // 查询地层描述列表中 顶深小于等于取样顶深 且底深大于等于取样底深的 地层
        queryWrapper.eq(ZkStratumDescription::getBoreholeId, zkSampling.getBoreholeId())
                .le(ZkStratumDescription::getStratumTopDepth, zkSampling.getTopDepth())
                .ge(ZkStratumDescription::getStratumBottomDepth, zkSampling.getBottomDepth())
                .eq(!StringUtils.isEmpty(stratumType), ZkStratumDescription::getStratumType, stratumType);
        
        ZkStratumDescription result = zkStratumDescriptionMapper.selectOne(queryWrapper);
        
        // 若取样类型为土样，且未匹配到土层，则尝试匹配岩层中的强风化或全风化地层
        if (result == null && "土层".equals(stratumType)) {
            LambdaQueryWrapper<ZkStratumDescription> rockQueryWrapper = new LambdaQueryWrapper<>();
            rockQueryWrapper.eq(ZkStratumDescription::getBoreholeId, zkSampling.getBoreholeId())
                    .le(ZkStratumDescription::getStratumTopDepth, zkSampling.getTopDepth())
                    .ge(ZkStratumDescription::getStratumBottomDepth, zkSampling.getBottomDepth())
                    .eq(ZkStratumDescription::getStratumType, "岩层")
                    .in(ZkStratumDescription::getWeatheringDegree, "强风化", "全风化");
            result = zkStratumDescriptionMapper.selectOne(rockQueryWrapper);
        }
        
        return result;
    }

    /**
     * @param zkSampling 取样记录
     * @return 修改是否成功
     * @Description: 修改取样记录 校验修改后的值是否重复
     * @author cq
     * @date 2024/4/28
     */
    @Override
    public int updateAndVerify(ZkSampling zkSampling) {
        // 取样记录修改校验
        verifyUpdate(zkSampling);
        //是否有委托包含此样品
        String stratumName = zkSampling.getStratumName();
        ZkStratumDescription stratum = null;
        if(stratumName!=null&& !StringUtils.isEmpty(stratumName)){
             Long count =  zkSamplingMapper.hasZkEntrustSamping(zkSampling.getId());
             if(count>0){
                 EntrustSampingUpdate zkEntrustSamping = new EntrustSampingUpdate();
                 stratum = zkSamplingMapper.getStratumCodeByStratumNameAndDepth(zkSampling);
                 if(stratum!=null){
                     zkEntrustSamping.setSampingId(zkSampling.getId());
                     zkEntrustSamping.setSmapingType(zkSampling.getSamplingType());
                     zkEntrustSamping.setSampingName(zkSampling.getStratumName());
                     zkEntrustSamping.setSampingCode(zkSampling.getSamplingCode());
                     zkEntrustSamping.setSamplingTime(zkSampling.getSamplingTime() != null
                             ? zkSampling.getSamplingTime()
                             : zkSampling.getCreateTime());
                     zkEntrustSamping.setSampingDepth(zkSampling.getTopDepth() + "-" + zkSampling.getBottomDepth());
                     zkEntrustSamping.setStratumCode(stratum.getStratumCode());//设置地层编号
                     zkEntrustSamping.setColor(stratum.getStratumColor());//设置地层颜色
                     zkEntrustSamping.setStatus(stratum.getStratumStatus());//设置地层状态
                     //更新地层
                     zkSamplingMapper.updateZkEntrustSampingStratumKey(zkEntrustSamping);
                 }
             }

        }

        return zkSamplingMapper.updateById(zkSampling);
    }

    /**
     * 获取指定项目类型的采样数量统计。
     *
     * @param projectId 项目ID，用于查询该项目下的钻孔设计与采样数据。
     * @return 返回一个包含采样类型及其数量的映射。映射中的键为采样类型（如水样、土样、岩样），值为该类型采样的数量。
     * @author cq
     */
    @Override
    public Map<String, Integer> getSamplingWithType(String projectId, String groupBy) {
        // 初始化采样类型统计映射，各类型初始值为0
        Map<String, Integer> map = new HashMap<>();
        map.put("水样", 0);
        map.put("土样", 0);
        map.put("岩样", 0);

        // 查询项目下的钻孔设计信息
        LambdaQueryWrapper<ZkDesign> zkDesignLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkDesignLambdaQueryWrapper.eq(ZkDesign::getBelongProjectId, projectId);
        List<ZkDesign> zkDesignList = zkDesignMapper.selectList(zkDesignLambdaQueryWrapper);

        // 若项目下无钻孔设计，则直接返回0
        if (zkDesignList.isEmpty()) {
            return isStratumStatistic(groupBy) ? new LinkedHashMap<>() : map;
        }

        // 提取钻孔ID列表
        List<String> boreholeIds = zkDesignList.stream().map(ZkDesign::getId).collect(Collectors.toList());

        // 根据钻孔ID查询对应的采样信息
        LambdaQueryWrapper<ZkSampling> zkSamplingLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkSamplingLambdaQueryWrapper.in(ZkSampling::getBoreholeId, boreholeIds);
        List<ZkSampling> zkSamplings = zkSamplingMapper.selectList(zkSamplingLambdaQueryWrapper);

        if (isStratumStatistic(groupBy)) {
            return getSamplingWithStratum(zkSamplings, boreholeIds);
        }

        // 统计各类型采样的数量
        zkSamplings.stream()
                .filter(s -> map.containsKey(s.getSamplingType())) // 筛选需要统计的采样类型
                .forEach(s -> map.merge(s.getSamplingType(), 1, Integer::sum)); // 对采样类型计数

        return map;
    }

    private Map<String, Integer> getSamplingWithStratum(List<ZkSampling> zkSamplings, List<String> boreholeIds) {
        Map<String, Integer> map = new LinkedHashMap<>();
        Map<String, List<ZkStratumDescription>> descriptionsByBorehole = getDescriptionsByBorehole(boreholeIds);

        for (ZkSampling sampling : zkSamplings) {
            String stratumLabel = resolveStratumLabel(sampling.getBoreholeId(), sampling.getTopDepth(), sampling.getBottomDepth(), descriptionsByBorehole);
            if (stratumLabel == null) {
                stratumLabel = normalizeStratumName(sampling.getStratumName());
            }
            map.merge(stratumLabel == null ? UNKNOWN_STRATUM : stratumLabel, 1, Integer::sum);
        }

        return map;
    }

    private Map<String, List<ZkStratumDescription>> getDescriptionsByBorehole(List<String> boreholeIds) {
        if (boreholeIds == null || boreholeIds.isEmpty()) {
            return new HashMap<>();
        }
        LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ZkStratumDescription::getBoreholeId, boreholeIds)
                .orderByAsc(ZkStratumDescription::getBoreholeId)
                .orderByAsc(ZkStratumDescription::getStratumTopDepth);
        return zkStratumDescriptionMapper.selectList(queryWrapper).stream()
                .collect(Collectors.groupingBy(ZkStratumDescription::getBoreholeId));
    }

    private String resolveStratumLabel(String boreholeId, Double topDepth, Double bottomDepth,
                                      Map<String, List<ZkStratumDescription>> descriptionsByBorehole) {
        Double depth = getMatchDepth(topDepth, bottomDepth);
        if (StringUtils.isEmpty(boreholeId) || depth == null) {
            return null;
        }
        List<ZkStratumDescription> descriptions = descriptionsByBorehole.get(boreholeId);
        if (descriptions == null || descriptions.isEmpty()) {
            return null;
        }
        return descriptions.stream()
                .filter(description -> isDepthInStratum(depth, description))
                .map(this::formatStratumLabel)
                .filter(label -> label != null)
                .findFirst()
                .orElse(null);
    }

    private String formatStratumLabel(ZkStratumDescription description) {
        if (description == null) {
            return null;
        }
        String stratumCode = normalizeStratumName(description.getStratumCode());
        String stratumName = normalizeStratumName(description.getStratumName());
        if (stratumCode != null && stratumName != null) {
            return stratumName + " " + stratumCode;
        }
        return stratumCode != null ? stratumCode : stratumName;
    }

    private Double getMatchDepth(Double topDepth, Double bottomDepth) {
        if (topDepth != null && bottomDepth != null) {
            return (topDepth + bottomDepth) / 2;
        }
        return topDepth != null ? topDepth : bottomDepth;
    }

    private boolean isDepthInStratum(Double depth, ZkStratumDescription description) {
        Double topDepth = description.getStratumTopDepth();
        Double bottomDepth = description.getStratumBottomDepth();
        boolean topMatched = topDepth == null || depth + 0.000001 >= topDepth;
        boolean bottomMatched = bottomDepth == null || depth - 0.000001 <= bottomDepth;
        return topMatched && bottomMatched;
    }

    private String normalizeStratumName(String stratumName) {
        if (StringUtils.isEmpty(stratumName) || stratumName.trim().isEmpty()) {
            return null;
        }
        return stratumName.trim();
    }

    private boolean isStratumStatistic(String groupBy) {
        return STAT_GROUP_BY_STRATUM.equalsIgnoreCase(groupBy);
    }

    /**
     * @param zkSampling 取样记录
     * @Description: 添加取样记录前的校验
     * @author cq
     * @date 2024/4/26
     */
    void verifySampling(ZkSampling zkSampling) {
        // 查询钻孔是否处于运行中 未在运行中则抛出异常
//        ZkDesign zkDesign = zkDesignMapper.selectById(zkSampling.getBoreholeId());
//        if (zkDesign.getBoreStatus() != 1) {
//            throw new BaseException("钻孔未在运行中，添加失败");
//        }

        Double topDepth = zkSampling.getTopDepth();
        Double bottomDepth = zkSampling.getBottomDepth();
        // 底深或顶深未大于0 抛出异常
        if (topDepth < 0 || bottomDepth < 0) {
            throw new BaseException("顶深或底深小于零，修改失败");
        }
        // 底深未大于顶深 抛出异常
        if (bottomDepth <= topDepth) {
            throw new BaseException("顶深大于等于底深,添加失败");
        }
        LambdaQueryWrapper<ZkSampling> queryWrapper = new LambdaQueryWrapper<>();
        // 样品编号重复 抛出异常
        queryWrapper.clear();
        queryWrapper.eq(ZkSampling::getSamplingCode, zkSampling.getSamplingCode()).eq(ZkSampling::getBoreholeId, zkSampling.getBoreholeId());
        Long codeCount = zkSamplingMapper.selectCount(queryWrapper);
        if (codeCount > 0) {
            throw new BaseException("取样编号重复，添加失败");
        }
        if (!StringUtils.isEmpty(zkSampling.getSampleRqCode())) {
            queryWrapper.clear();
            queryWrapper.eq(ZkSampling::getSampleRqCode, zkSampling.getSampleRqCode());
            Long qrCount = zkSamplingMapper.selectCount(queryWrapper);
            if (qrCount > 0) {
                throw new BaseException("该二维码已使用，请更换");
            }
        }
        // 取样记录重复 抛出异常 不需要校验水样
        if (!"水样".equals(zkSampling.getSamplingType())) {
            queryWrapper.clear();
            queryWrapper.eq(ZkSampling::getBoreholeId, zkSampling.getBoreholeId()).ne(ZkSampling::getSamplingType, "水样");
            List<ZkSampling> zkSamplings = zkSamplingMapper.selectList(queryWrapper);
            zkSamplings.forEach(sampling -> {
                Double topDepthOld = sampling.getTopDepth();
                Double bottomDepthOld = sampling.getBottomDepth();
                // 当前顶深在某个已有取样记录的顶深和底深之间
                if (topDepth > topDepthOld && topDepth < bottomDepthOld) {
                    throw new BaseException("起始深度出错，取样记录不可重复，添加失败");
                }
                // 当前底深在某个已有取样记录的顶深和底深之间
                if (bottomDepth > topDepthOld && bottomDepth < bottomDepthOld) {
                    throw new BaseException("终止深度出错，取样记录不可重复，添加失败");
                }
                //当前取样记录的顶深和底深完全包含某个已有取样的范围
                if (topDepth <= topDepthOld && bottomDepth >= bottomDepthOld) {
                    throw new BaseException("本次取样记录范围内已有其他取样记录，添加失败");
                }
            });
        }

    }

    /**
     * @param zkSampling 取样记录
     * @Description: 修改取样记录前的校验
     * @author cq
     * @date 2024/4/26
     */
    void verifyUpdate(ZkSampling zkSampling) {
        // 查询钻孔是否处于运行中 未在运行中则抛出异常
//        ZkDesign zkDesign = zkDesignMapper.selectById(zkSampling.getBoreholeId());
//        if (zkDesign.getBoreStatus() != 1) {
//            throw new BaseException("钻孔未在运行中，修改失败");
//        }

        Double topDepth = zkSampling.getTopDepth();
        Double bottomDepth = zkSampling.getBottomDepth();
        // 底深或顶深未大于0 抛出异常
        if (bottomDepth < 0 || topDepth < 0) {
            throw new BaseException("顶深或底深小于零，修改失败");
        }
        // 底深未大于顶深 抛出异常
        if (bottomDepth <= topDepth) {
            throw new BaseException("顶深大于等于底深,修改失败");
        }
        LambdaQueryWrapper<ZkSampling> queryWrapper = new LambdaQueryWrapper<>();
        // 样品编号重复 抛出异常
        queryWrapper.clear();
        queryWrapper.eq(ZkSampling::getSamplingCode, zkSampling.getSamplingCode()).eq(ZkSampling::getBoreholeId, zkSampling.getBoreholeId()).ne(ZkSampling::getId, zkSampling.getId());
        Long codeCount = zkSamplingMapper.selectCount(queryWrapper);
        if (codeCount > 0) {
            throw new BaseException("取样编号重复，修改失败");
        }
        if (!StringUtils.isEmpty(zkSampling.getSampleRqCode())) {
            queryWrapper.clear();
            queryWrapper.eq(ZkSampling::getSampleRqCode, zkSampling.getSampleRqCode()).ne(ZkSampling::getId, zkSampling.getId());
            Long qrCount = zkSamplingMapper.selectCount(queryWrapper);
            if (qrCount > 0) {
                throw new BaseException("该二维码已使用，请更换");
            }
        }
        // 取样记录重复 抛出异常 不需要校验水样
        if (!"水样".equals(zkSampling.getSamplingType())) {
            // 取样记录重复 抛出异常
            queryWrapper.clear();
            queryWrapper.eq(ZkSampling::getBoreholeId, zkSampling.getBoreholeId()).ne(ZkSampling::getId, zkSampling.getId()).ne(ZkSampling::getSamplingType, "水样");
            List<ZkSampling> zkSamplings = zkSamplingMapper.selectList(queryWrapper);
            zkSamplings.forEach(sampling -> {
                Double topDepthOld = sampling.getTopDepth();
                Double bottomDepthOld = sampling.getBottomDepth();
                // 当前顶深在某个已有取样记录的顶深和底深之间
                if (topDepth > topDepthOld && topDepth < bottomDepthOld) {
                    throw new BaseException("起始深度出错，取样记录不可重复，修改失败");
                }
                // 当前底深在某个已有取样记录的顶深和底深之间
                if (bottomDepth > topDepthOld && bottomDepth < bottomDepthOld) {
                    throw new BaseException("终止深度出错，取样记录不可重复，修改失败");
                }
                //当前取样记录的顶深和底深完全包含某个已有取样的范围
                if (topDepth <= topDepthOld && bottomDepth >= bottomDepthOld) {
                    throw new BaseException("本次取样记录范围内已有其他取样记录，修改失败");
                }
            });
        }

    }

    /**
     * 自动生成对应类型的采样编号
     *
     * @param zkSamplingQuery 条件
     * @return 取样编码
     */
    @Override
    public String getNextSamplingCode(ZkSamplingQuery zkSamplingQuery) {
        LambdaQueryWrapper<ZkDesign> designLambdaQueryWrapper = new LambdaQueryWrapper<>();
        designLambdaQueryWrapper.eq(ZkDesign::getId, zkSamplingQuery.getBoreholeId()).last("limit 1");
        ZkDesign zkDesign = zkDesignMapper.selectOne(designLambdaQueryWrapper);
        if (zkDesign == null || StringUtils.isEmpty(zkDesign.getBoreholeCode())) {
            throw new BaseException("钻孔不存在，无法生成取样编号");
        }

        LambdaQueryWrapper<ZkSampling> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkSampling::getBoreholeId, zkSamplingQuery.getBoreholeId())
                .eq(ZkSampling::getSamplingType, zkSamplingQuery.getSamplingType());
        List<ZkSampling> samplings = zkSamplingMapper.selectList(queryWrapper);

        int maxSerial = samplings.stream()
                .map(ZkSampling::getSamplingCode)
                .map(code -> parseSamplingSerial(code, zkSamplingQuery.getSamplingType()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .max(Integer::compareTo)
                .orElse(0);

        return buildSamplingCode(zkDesign.getBoreholeCode(), zkSamplingQuery.getSamplingType(), maxSerial + 1);
    }

    private Optional<Integer> parseSamplingSerial(String samplingCode, String samplingType) {
        if (StringUtils.isEmpty(samplingCode)) {
            return Optional.empty();
        }
        String regex;
        if ("水样".equals(samplingType)) {
            regex = "-S(\\d+)$";
        } else if ("岩样".equals(samplingType)) {
            regex = "-Y(\\d+)$";
        } else {
            // 土样：兼容 -01、-10、-001 等编号
            regex = "-(\\d+)$";
        }

        Matcher matcher = Pattern.compile(regex).matcher(samplingCode.trim());
        if (!matcher.find()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(matcher.group(1)));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private String buildSamplingCode(String boreholeCode, String samplingType, int serial) {
        if ("水样".equals(samplingType)) {
            return boreholeCode + "-S" + serial;
        } else if ("岩样".equals(samplingType)) {
            return boreholeCode + "-Y" + serial;
        } else if ("土样".equals(samplingType)) {
            return boreholeCode + "-" + String.format("%02d", serial);
        }
        return boreholeCode + "-" + serial;
    }
}
