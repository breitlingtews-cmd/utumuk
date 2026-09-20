package com.utum.borehole.service.impl;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.dto.ZkInsituTestQuery;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.borehole.mapper.ZkStratumDescriptionMapper;
import com.utum.common.exception.base.BaseException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkInsituTestMapper;
import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.service.IZkInsituTestService;

/**
 * 原位实验Service业务层处理
 *
 * @author cq
 * @date 2024-04-22
 */
@Service
@RequiredArgsConstructor
public class ZkInsituTestServiceImpl extends ServiceImpl<ZkInsituTestMapper, ZkInsituTest> implements IZkInsituTestService {

    private static final String STAT_GROUP_BY_STRATUM = "stratum";
    private static final String UNKNOWN_STRATUM = "未匹配地层";

    private final ZkInsituTestMapper zkInsituTestMapper;

    private final ZkDesignMapper zkDesignMapper;

    private final ZkStratumDescriptionMapper zkStratumDescriptionMapper;

    /**
     * 查询原位实验列表
     *
     * @param zkInsituTestQuery 原位试验
     * @return 原位实验
     */
    @Override
    public List<ZkInsituTest> selectZkInsituTestList(ZkInsituTestQuery zkInsituTestQuery) {
        return zkInsituTestMapper.selectZkInsituTestList(zkInsituTestQuery);
    }

    @Override
    public int saveInsituTest(ZkInsituTest zkInsituTest) {
        verifySave(zkInsituTest);
        //校验通过 新增原位试验
        // 设置默认特征值和是否参与
        zkInsituTest.setCharacteristicValue("0");
        zkInsituTest.setIsParticipated(1);
        return zkInsituTestMapper.insert(zkInsituTest);
    }

    /**
     * @param zkInsituTest 原位试验
     * @return 影响行数
     * @Description: 修改原位试验 修改前先校验 试验范围不可相互包含
     * @author cq
     * @date 2024/4/28
     */
    @Override
    public int updateAndVerify(ZkInsituTest zkInsituTest) {
        verifyUpdate(zkInsituTest);
        return zkInsituTestMapper.updateById(zkInsituTest);
    }

    @Override
    public Map<String, Integer> getTestWithType(String projectId, String groupBy) {
        // 初始化采样类型统计映射，各类型初始值为0
        Map<String, Integer> map = new HashMap<>();
        map.put("动探", 0);
        map.put("标贯", 0);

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

        // 根据钻孔ID查询对应的原位试验信息
        LambdaQueryWrapper<ZkInsituTest> zkInsituTestLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkInsituTestLambdaQueryWrapper.in(ZkInsituTest::getBoreholeId, boreholeIds);
        List<ZkInsituTest> zkInsituTests = zkInsituTestMapper.selectList(zkInsituTestLambdaQueryWrapper);

        if (isStratumStatistic(groupBy)) {
            return getTestWithStratum(zkInsituTests, boreholeIds);
        }

        // 统计各类型原位试验的数量
        zkInsituTests
                .forEach(s -> {
                    // 遍历map的每个键，检查测试类型是否包含这个键
                    map.keySet().forEach(key -> {
                        if (s.getTestType() != null && s.getTestType().contains(key)) {
                            map.merge(key, 1, Integer::sum); // 如果包含，对应的map计数加1
                        }
                    });
                });

        return map;
    }

    private Map<String, Integer> getTestWithStratum(List<ZkInsituTest> zkInsituTests, List<String> boreholeIds) {
        Map<String, Integer> map = new LinkedHashMap<>();
        Map<String, List<ZkStratumDescription>> descriptionsByBorehole = getDescriptionsByBorehole(boreholeIds);

        for (ZkInsituTest insituTest : zkInsituTests) {
            String stratumLabel = resolveStratumLabel(insituTest.getBoreholeId(), insituTest.getTopDepth(), insituTest.getBottomDepth(), descriptionsByBorehole);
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
        if (isBlank(boreholeId) || depth == null) {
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
        if (isBlank(stratumName)) {
            return null;
        }
        return stratumName.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isStratumStatistic(String groupBy) {
        return STAT_GROUP_BY_STRATUM.equalsIgnoreCase(groupBy);
    }

    void verifySave(ZkInsituTest zkInsituTest) {
        // 查询钻孔是否处于运行中 未在运行中则抛出异常
//        ZkDesign zkDesign = zkDesignMapper.selectById(zkInsituTest.getBoreholeId());
//        if (zkDesign.getBoreStatus() != 1) {
//            throw new BaseException("钻孔未在运行中，添加失败");
//        }
        Double topDepth = zkInsituTest.getTopDepth();
        Double bottomDepth = zkInsituTest.getBottomDepth();
        if (topDepth < 0 || bottomDepth < 0) {
            throw new BaseException("起始深度或终止深度小于零，修改失败");
        }
        if (topDepth >= bottomDepth) {
            throw new BaseException("试验底深未大于实验顶深，添加失败");
        }
        LambdaQueryWrapper<ZkInsituTest> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkInsituTest::getBoreholeId, zkInsituTest.getBoreholeId());
        List<ZkInsituTest> zkInsituTests = zkInsituTestMapper.selectList(queryWrapper);
        zkInsituTests.forEach(insituTest -> {
            Double topDepthOld = insituTest.getTopDepth();
            Double bottomDepthOld = insituTest.getBottomDepth();
            // 当前顶深在某个已有测试的顶深和底深之间
            if (topDepth > topDepthOld && topDepth < bottomDepthOld) {
                throw new BaseException("顶深出错，原位实验不可重复，操作失败");
            }
            // 当前底深在某个已有测试的顶深和底深之间
            if (bottomDepth > topDepthOld && bottomDepth < bottomDepthOld) {
                throw new BaseException("底深出错，原位实验不可重复，操作失败");
            }
            //当前测试的顶深和底深完全包含某个已有测试的范围
            if (topDepth <= topDepthOld && bottomDepth >= bottomDepthOld) {
                throw new BaseException("本次原位实验范围内已有其他实验，操作失败");
            }
        });
    }

    void verifyUpdate(ZkInsituTest zkInsituTest) {
        // 查询钻孔是否处于运行中 未在运行中则抛出异常
//        ZkDesign zkDesign = zkDesignMapper.selectById(zkInsituTest.getBoreholeId());
//        if (zkDesign.getBoreStatus() != 1) {
//            throw new BaseException("钻孔未在运行中，修改失败");
//        }
        Double topDepth = zkInsituTest.getTopDepth();
        Double bottomDepth = zkInsituTest.getBottomDepth();
        if (topDepth < 0 || bottomDepth < 0) {
            throw new BaseException("起始深度或终止深度小于零，修改失败");
        }
        if (topDepth >= bottomDepth) {
            throw new BaseException("试验底深未大于实验顶深，修改失败");
        }
        // 获取除了待修改的原位试验的其他原位试验 进行校验
        LambdaQueryWrapper<ZkInsituTest> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkInsituTest::getBoreholeId, zkInsituTest.getBoreholeId()).ne(ZkInsituTest::getId, zkInsituTest.getId());
        List<ZkInsituTest> zkInsituTests = zkInsituTestMapper.selectList(queryWrapper);
        zkInsituTests.forEach(insituTest -> {
            Double topDepthOld = insituTest.getTopDepth();
            Double bottomDepthOld = insituTest.getBottomDepth();
            // 当前顶深在某个已有测试的顶深和底深之间
            if (topDepth > topDepthOld && topDepth < bottomDepthOld) {
                throw new BaseException("顶深出错，原位实验不可重复，修改失败");
            }
            // 当前底深在某个已有测试的顶深和底深之间
            if (bottomDepth > topDepthOld && bottomDepth < bottomDepthOld) {
                throw new BaseException("底深出错，原位实验不可重复，修改失败");
            }
            //当前测试的顶深和底深完全包含某个已有测试的范围
            if (topDepth <= topDepthOld && bottomDepth >= bottomDepthOld) {
                throw new BaseException("本次原位实验范围内已有其他实验，修改失败");
            }
        });
    }
}
