package com.utum.borehole.service.impl;

import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.*;
import com.utum.borehole.domain.dto.ZkDesignBatchUpdateDTO;
import com.utum.borehole.domain.dto.ZkDesignImportDTO;
import com.utum.borehole.domain.vo.Ids;
import com.utum.borehole.domain.vo.ZkDesignAndDescriptionVo;
import com.utum.borehole.mapper.*;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.ServiceException;
import com.utum.common.exception.base.BaseException;
import com.utum.borehole.domain.dto.ZkDesignImportVerifyDTO;
import com.utum.borehole.factory.IZkDesignImportFactory;
import com.utum.borehole.service.IZkDesignFileImportService;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.borehole.service.IZkDesignService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import static com.baomidou.mybatisplus.core.toolkit.StringUtils.isBlank;

/**
 * 钻孔设计Service业务层处理
 * 本类提供钻孔设计数据的增、删、改、查操作。
 *
 * @author gjh
 * @date 2024-04-23
 */
@Service
@Slf4j
public class ZkDesignServiceImpl extends ServiceImpl<ZkDesignMapper, ZkDesign> implements IZkDesignService {

    private static final String STAT_GROUP_BY_STRATUM = "stratum";
    private static final String UNKNOWN_STRATUM = "未匹配地层";

    @Autowired
    private ZkDesignMapper zkDesignMapper;

    @Autowired
    private IZkDesignImportFactory iZkDesignImportFactory;

    @Autowired
    private ZkOpenHoleMapper zkOpenHoleMapper;
    @Autowired
    private ZkEndingInfoMapper zkEndingInfoMapper;
    @Autowired
    private ZkSamplingMapper zkSamplingMapper;
    @Autowired
    private ZkRoundTripMapper zkRoundTripMapper;
    @Autowired
    private ZkInsituTestMapper zkInsituTestMapper;
    @Autowired
    private ZkMeasureMapper zkMeasureMapper;
    @Autowired
    private ZkStratumDescriptionMapper zkStratumDescriptionMapper;



    /**
     * @param zkDesign 钻孔设计的查询条件
     * @param orderBy  排序字段和方向
     * @return 返回符合条件的钻孔设计列表
     * @Description 查询所有钻孔设计表数据，包括条件筛选和排序功能
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public List<ZkDesign> listAll(ZkDesign zkDesign, String orderBy) {
        return zkDesignMapper.findAll(zkDesign, orderBy);
    }

    @Override
    public List<ZkDesign> listAllLikeBoreholeCode(ZkDesign zkDesign, String orderBy) {
        return zkDesignMapper.findAllLikeBoreholeCode(zkDesign, orderBy);
    }

    /**
     * @param zkDesign 钻孔设计的查询条件
     * @param orderBy  排序字段和方向
     * @return 返回符合条件的钻孔设计列表（包含终孔时间）
     * @Description 查询所有钻孔设计表数据并关联终孔时间，包括条件筛选和排序功能
     * @Author system
     * @Date 2025/11/19
     */
    @Override
    public List<ZkDesign> listAllWithEndingTime(ZkDesign zkDesign, String orderBy) {
        return zkDesignMapper.findAllWithEndingTime(zkDesign, orderBy);
    }

    /**
     * @param id 钻孔设计的唯一标识ID
     * @return 若找到相应的钻孔设计则返回其实体，否则返回null
     * @Description 根据钻孔设计ID查询单条数据
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public ZkDesign findById(String id) {
        return zkDesignMapper.findById(id);
    }

    /**
     * @param zkDesign 待添加的钻孔设计实体
     * @return 添加成功返回true，失败返回false
     * @Description 添加一条新的钻孔设计记录
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    @Transactional
    public boolean add(ZkDesign zkDesign) {
        int count = zkDesignMapper.countByProjectIdAndBoreholeCode(zkDesign.getBelongProjectId(), zkDesign.getBoreholeCode());
        if (count > 0) {
            // 如果存在重复记录，则返回false，不进行添加操作
            return false;
        }
        if (zkDesign.getId()==null){
            zkDesign.setId(IdUtils.fastSimpleUUID());
        }
        zkDesign.setBoreCreator(SecurityUtils.getLoginUser().getUser().getNickName());
        // 如果不存在重复记录，则执行插入操作
        return zkDesignMapper.insert(zkDesign) > 0;
    }

    /**
     * @param ids 钻孔设计的唯一标识ID的集合
     * @return 删除成功返回true，失败返回false
     * @Description 根据ID删除钻孔设计记录
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    @Transactional
    public Map<String, Integer> delete(List<String> ids) {
        int successCount = 0;
        int failedCount = 0;
        for (String id : ids) {
            boolean deleted = zkDesignMapper.deleteById(id) > 0; // 假设delete方法返回影响的行数
            if (deleted) {
                successCount++;
            } else {
                failedCount++;
            }
            LambdaQueryWrapper<ZkMeasure> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ZkMeasure::getBoreholeId, id);
            Long count = zkMeasureMapper.selectCount(queryWrapper);
            if (count > 0) {
                int delete = zkMeasureMapper.delete(queryWrapper);
                if (delete <= 0) {
                    failedCount++;
                }
            }

        }
        Map<String, Integer> result = new HashMap<>();
        result.put("success", successCount);
        result.put("failed", failedCount);
        return result;
    }


    /**
     * @param zkDesign 钻孔设计的更新信息
     * @return 更新成功返回true，失败返回false
     * @Description 更新钻孔设计
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    @Transactional
    public boolean update(ZkDesign zkDesign) {
        return zkDesignMapper.update(zkDesign) > 0;
    }


    /**
     * @param zkDesignsList   上传的Excel文件
     * @param belongProjectId 所属项目ID
     * @param epsg            EPSG坐标代码
     * @return AjaxResult 处理结果，成功或错误信息
     * @throws BaseException 文件导入或数据处理失败时抛出
     * @Description 处理上传的Excel文件并将钻孔设计数据导入到数据库。
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public String uploadZKDesign(List<ZkDesign> zkDesignsList, String belongProjectId, Integer epsg,String boreCreator) {
        if (StringUtils.isNull(zkDesignsList) || zkDesignsList.isEmpty()) {
            throw new ServiceException("导入钻孔设计数据不能为空！");
        }
        // 创建验证器工厂和验证器
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        int successNum = 0;
        int failureNum = 0;

        for (ZkDesign zkDesignSingle : zkDesignsList) {
            try {
                zkDesignSingle.setId(IdUtils.fastSimpleUUID());
                zkDesignSingle.setBelongProjectId(belongProjectId);
                zkDesignSingle.setBoreStatus(0);
                zkDesignSingle.setIsFrozen(0);
                zkDesignSingle.setEpsg(epsg);
                zkDesignSingle.setBoreCreator(boreCreator);
                // 验证字段
                Set<ConstraintViolation<ZkDesign>> violations = validator.validate(zkDesignSingle);
                StringBuilder errorMsg = new StringBuilder();
                if (!violations.isEmpty()) {
                    for (ConstraintViolation<ZkDesign> violation : violations) {
                        errorMsg.append(violation.getMessage()).append("; ");
                    }
                    failureNum++;
                    String msg = "<br/>" + failureNum + "、钻孔 " + zkDesignSingle.getBoreholeCode() + " 导入失败：" + errorMsg.toString();
                    log.error(msg);
                    continue;  // 跳过当前记录
                }
                // 手动检查空字符串
                if (isBlank(zkDesignSingle.getBoreholeCode())) {
                    errorMsg.append("钻孔编号不能为空; ");
                }
                if (isBlank(zkDesignSingle.getBelongProjectId())) {
                    errorMsg.append("所属项目不能为空; ");
                }
                if (isBlank(zkDesignSingle.getBoreCreator())) {
                    errorMsg.append("钻孔创建人不能为空; ");
                }
                if (!isBlank(zkDesignSingle.getBoreDepth())) {
                    String boreDepth = zkDesignSingle.getBoreDepth().trim();
                    if (!isNumericValue(boreDepth)) {
                        errorMsg.append("设计深度必须为数值类型; ");
                    } else {
                        zkDesignSingle.setBoreDepth(boreDepth);
                    }
                }

                if (errorMsg.length() > 0) {
                    failureNum++;
                    String msg = "<br/>" + failureNum + "、钻孔 " + zkDesignSingle.getBoreholeCode() + " 导入失败：" + errorMsg.toString();
                    log.error(msg);
                    continue;  // 跳过当前记录
                }

                // 验证钻孔设计表中 该项目下是否存在这个钻孔编号
                int count = zkDesignMapper.countByProjectIdAndBoreholeCode(zkDesignSingle.getBelongProjectId(), zkDesignSingle.getBoreholeCode());
                if (count > 0) {
                    // 如果存在重复记录，则返回false，不进行添加操作
                    failureNum++;
                } else {

                    // 钻孔设计表中不存在该钻孔，执行插入操作
                    zkDesignMapper.insert(zkDesignSingle);
                    successNum++;
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、钻孔 " + zkDesignSingle.getBoreholeCode() + " 导入失败：";
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            return "导入成功数据共 " + successNum + " 条" + "<br/>" + "导入失败数据共 " + failureNum + " 条，钻孔不存在或数据格式错误";
        }
        return "恭喜您，数据已全部导入成功！共 " + successNum + " 条";
    }

    private boolean isNumericValue(String value) {
        if (isBlank(value)) {
            return false;
        }
        try {
            new BigDecimal(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public Map<String, Integer> getDesignWithStatus(String projectId, String groupBy) {
        // 映射boreStatus的整数值到字符串描述
        Map<Integer, String> statusMapping = new HashMap<>();
        statusMapping.put(0, "未开始");
        statusMapping.put(1, "进行中");
        statusMapping.put(2, "审核中");
        statusMapping.put(3, "已完成");

        Map<String, Integer> map = new HashMap<>();
        map.put("未开始", 0);
        map.put("进行中", 0);
        map.put("已完成", 0);

        LambdaQueryWrapper<ZkDesign> zkDesignLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkDesignLambdaQueryWrapper.eq(ZkDesign::getBelongProjectId, projectId);
        List<ZkDesign> zkDesignList = zkDesignMapper.selectList(zkDesignLambdaQueryWrapper);

        if (isStratumStatistic(groupBy)) {
            return getDesignWithStratum(zkDesignList);
        }

        if (zkDesignList.isEmpty()) {
            return map;
        }

        // 遍历列表并更新对应状态的计数
        zkDesignList.stream()
                .map(s -> statusMapping.get(s.getBoreStatus())) // 将boreStatus转换为字符串描述
                .filter(map::containsKey) // 确保只统计你初始化的几种状态
                .forEach(status -> map.merge(status, 1, Integer::sum)); // 更新计数

        return map;
    }

    private Map<String, Integer> getDesignWithStratum(List<ZkDesign> zkDesignList) {
        Map<String, Integer> map = new LinkedHashMap<>();
        if (zkDesignList == null || zkDesignList.isEmpty()) {
            return map;
        }

        List<String> boreholeIds = zkDesignList.stream().map(ZkDesign::getId).collect(Collectors.toList());
        Map<String, List<ZkStratumDescription>> descriptionsByBorehole = getDescriptionsByBorehole(boreholeIds);

        for (ZkDesign zkDesign : zkDesignList) {
            List<ZkStratumDescription> descriptions = descriptionsByBorehole.get(zkDesign.getId());
            if (descriptions == null || descriptions.isEmpty()) {
                map.merge(UNKNOWN_STRATUM, 1, Integer::sum);
                continue;
            }

            Set<String> stratumLabels = descriptions.stream()
                    .map(this::formatStratumLabel)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(LinkedHashSet::new));

            if (stratumLabels.isEmpty()) {
                map.merge(UNKNOWN_STRATUM, 1, Integer::sum);
            } else {
                stratumLabels.forEach(stratumLabel -> map.merge(stratumLabel, 1, Integer::sum));
            }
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

    private String normalizeStratumName(String stratumName) {
        if (isBlank(stratumName)) {
            return null;
        }
        return stratumName.trim();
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

    private boolean isStratumStatistic(String groupBy) {
        return STAT_GROUP_BY_STRATUM.equalsIgnoreCase(groupBy);
    }

    @Override
    public Map<String, List<Integer>> getBoreInfoByMonth(String projectId, String month) {


        LocalDate date = getSpecifiedOrCurrentMonth(month);
        int specifiedYear = date.getYear();
        int specifiedMonth = date.getMonthValue();

        Map<String, List<Integer>> map = new HashMap<>();
        String[] categories = {"开孔", "终孔", "运行中钻孔", "取样", "回次记录", "原位试验"};
        for (String category : categories) {
            List<Integer> counts = new ArrayList<>(Collections.nCopies(31, 0));
            map.put(category, counts);
        }

        // 查询项目下的钻孔设计信息
        LambdaQueryWrapper<ZkDesign> zkDesignLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkDesignLambdaQueryWrapper.eq(ZkDesign::getBelongProjectId, projectId);
        List<ZkDesign> zkDesignList = zkDesignMapper.selectList(zkDesignLambdaQueryWrapper);

        // 若项目下无钻孔设计，则直接返回初始map
        if (zkDesignList.isEmpty()) {
            return map;
        }

        // 提取钻孔ID列表
        List<String> boreholeIds = zkDesignList.stream().map(ZkDesign::getId).collect(Collectors.toList());

        // 查询开孔
        LambdaQueryWrapper<ZkOpenHole> zkOpenHoleLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkOpenHoleLambdaQueryWrapper.in(ZkOpenHole::getBoreholeId, boreholeIds);
        List<ZkOpenHole> zkOpenHoles = zkOpenHoleMapper.selectList(zkOpenHoleLambdaQueryWrapper);
        // 遍历记录并更新计数
        for (ZkOpenHole hole : zkOpenHoles) {
            LocalDate createDate = hole.getCreateTime().toLocalDate();
            if (createDate.getYear() == specifiedYear && createDate.getMonthValue() == specifiedMonth) {
                int dayIndex = createDate.getDayOfMonth() - 1; // 获取月份中的天数并转换为索引
                map.get("开孔").set(dayIndex, map.get("开孔").get(dayIndex) + 1); // 更新对应天数的计数
            }
        }
        // todo 查询终孔

        // 运行中钻孔
        // 过滤boreStatus等于1的钻孔
        List<ZkDesign> runList = zkDesignList.stream()
                .filter(zkDesign -> zkDesign.getBoreStatus() != null && zkDesign.getBoreStatus() == 1)
                .collect(Collectors.toList());
        // 遍历记录并更新计数
        for (ZkDesign runHole : runList) {
            LocalDate createDate = runHole.getCreateTime().toLocalDate();
            if (createDate.getYear() == specifiedYear && createDate.getMonthValue() == specifiedMonth) {
                int dayIndex = createDate.getDayOfMonth() - 1; // 获取月份中的天数并转换为索引
                map.get("运行中钻孔").set(dayIndex, map.get("运行中钻孔").get(dayIndex) + 1); // 更新对应天数的计数
            }
        }

        // 取样
        LambdaQueryWrapper<ZkSampling> zkSamplingLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkSamplingLambdaQueryWrapper.in(ZkSampling::getBoreholeId, boreholeIds);
        List<ZkSampling> zkSamplings = zkSamplingMapper.selectList(zkSamplingLambdaQueryWrapper);
        // 遍历记录并更新计数
        for (ZkSampling sampling : zkSamplings) {
            LocalDate createDate = sampling.getCreateTime().toLocalDate();
            if (createDate.getYear() == specifiedYear && createDate.getMonthValue() == specifiedMonth) {
                int dayIndex = createDate.getDayOfMonth() - 1; // 获取月份中的天数并转换为索引
                map.get("取样").set(dayIndex, map.get("取样").get(dayIndex) + 1); // 更新对应天数的计数
           }
       }

        // 回次记录
        LambdaQueryWrapper<ZkRoundTrip> zkRoundTripLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkRoundTripLambdaQueryWrapper.in(ZkRoundTrip::getBoreholeId, boreholeIds);
        List<ZkRoundTrip> zkRoundTrips = zkRoundTripMapper.selectList(zkRoundTripLambdaQueryWrapper);
        // 遍历记录并更新计数
        for (ZkRoundTrip roundTrip : zkRoundTrips) {
            LocalDate createDate = roundTrip.getCreateTime().toLocalDate();
            if (createDate.getYear() == specifiedYear && createDate.getMonthValue() == specifiedMonth) {
                int dayIndex = createDate.getDayOfMonth() - 1; // 获取月份中的天数并转换为索引
                map.get("回次记录").set(dayIndex, map.get("回次记录").get(dayIndex) + 1); // 更新对应
            }
        }

        // 原位试验
        LambdaQueryWrapper<ZkInsituTest> zkInsituTestLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkInsituTestLambdaQueryWrapper.in(ZkInsituTest::getBoreholeId, boreholeIds);
        List<ZkInsituTest> zkInsituTests = zkInsituTestMapper.selectList(zkInsituTestLambdaQueryWrapper);
        // 遍历记录并更新计数
        for (ZkInsituTest insituTest : zkInsituTests) {
            LocalDate createDate = insituTest.getCreateTime().toLocalDate();
            if (createDate.getYear() == specifiedYear && createDate.getMonthValue() == specifiedMonth) {
                int dayIndex = createDate.getDayOfMonth() - 1; // 获取月份中的天数并转换为索引
                map.get("原位试验").set(dayIndex, map.get("原位试验").get(dayIndex) + 1); // 更新对应天数
            }
        }

        return map;
    }

    @Override
    public List<ZkDesign> listWithGeom(ZkDesign zkDesign) {
        return zkDesignMapper.selectDrillHolesWithGeom(zkDesign);
    }

    @Override
    public List<ZkDesign> listWithGeom4326(ZkDesign zkDesign) {
        return zkDesignMapper.selectDrillHolesWithGeom4326(zkDesign);
    }

    @Override
    public List<String> getWorkPoints(String belongProjectId) {
        return zkDesignMapper.getWorkPoints(belongProjectId);
    }

    @Override
    public List<ZkDesignAndDescriptionVo> boreHoleAndDescriptionByIds(Ids ids) {
        if (ids.getIds() != null && !ids.getIds().isEmpty()) {
            // 从数据库获取数据
            List<ZkDesignAndDescriptionVo> fetchedData = zkDesignMapper.boreHoleAndDescriptionByIds(ids.getIds());

            // 创建一个映射，以便快速查找
            Map<String, ZkDesignAndDescriptionVo> idToDataMap = fetchedData.stream()
                    .collect(Collectors.toMap(ZkDesignAndDescriptionVo::getId, data -> data));

            // 根据传入的 ID 列表顺序重新排序
            List<ZkDesignAndDescriptionVo> sortedData = ids.getIds().stream()
                    .map(idToDataMap::get)
                    .filter(Objects::nonNull)  // 过滤掉可能因为数据不存在而返回 null 的情况
                    .collect(Collectors.toList());

            return sortedData;
        } else {
            return new ArrayList<>();
        }
    }

    /**
     * @Description: 解析日期
     * @author cq
     * @date 2024/5/7
     */
    public LocalDate getSpecifiedOrCurrentMonth(String monthStr) {
        LocalDate date;
        if (monthStr == null || monthStr.isEmpty()) {
            // 使用当前月份
            date = LocalDate.now(ZoneId.systemDefault());
        } else {
            try {
                // 适用于 "YYYY-MM" 格式
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                YearMonth yearMonth = YearMonth.parse(monthStr, formatter);
                date = yearMonth.atDay(1); // 获取该月的第一天
            } catch (Exception e) {
                // 解析失败，使用当前月份
                System.out.println("Date parsing failed, using current month. Error: " + e.getMessage());
                date = LocalDate.now(ZoneId.systemDefault());
            }
        }
        return date;
    }


    @Override
    public AjaxResult batchUpdate(ZkDesignBatchUpdateDTO batchUpdateDTO) {
        try{
            int updateCount =  zkDesignMapper.batchUpdate(batchUpdateDTO);
            log.info("批量更新成功数量：{}" ,updateCount);
        } catch (Exception e){
            log.error("批量更新失败:{}",e.getMessage());
            throw new ServiceException("钻孔批量更新失败");
        }
         return AjaxResult.success();
    }
}
