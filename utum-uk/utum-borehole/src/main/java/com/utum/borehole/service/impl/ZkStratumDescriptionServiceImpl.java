package com.utum.borehole.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.UkStandardStratumQuery;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.dto.ZkStratumDescriptionQuery;
import com.utum.borehole.domain.vo.ZkStratumDescriptionSpilt;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.ServiceException;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.bean.BeanUtils;
import com.utum.common.utils.uuid.IdUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkStratumDescriptionMapper;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.service.IZkStratumDescriptionService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 地层描述Service业务层处理
 *
 * @author cq
 * @date 2024-04-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ZkStratumDescriptionServiceImpl extends ServiceImpl<ZkStratumDescriptionMapper, ZkStratumDescription> implements IZkStratumDescriptionService {

    private final ZkStratumDescriptionMapper zkStratumDescriptionMapper;

    private final ZkDesignMapper zkDesignMapper;


    /**
     * 查询地层描述列表
     *
     * @param zkStratumDescriptionQuery 地层描述
     * @return 地层描述
     */
    @Override
    public List<ZkStratumDescription> selectZkStratumDescriptionList(ZkStratumDescriptionQuery zkStratumDescriptionQuery) {
        return zkStratumDescriptionMapper.selectZkStratumDescriptionList(zkStratumDescriptionQuery);
    }

    /**
     * @param boreholeId 钻孔id
     * @return 深度
     * @Description: 查询钻孔最后一层地层描述的深度
     * @author cq
     * @date 2024/4/25
     */
    @Override
    public Double getLatestBottomDepth(String boreholeId) {
        // 查询该钻孔下的底深最大回次记录
        LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId).orderByDesc(ZkStratumDescription::getStratumBottomDepth).last("limit 1");
        // 如果未查询到记录 则返回深度为0 否则返回上一次的底深
        ZkStratumDescription zkStratumDescription = zkStratumDescriptionMapper.selectOne(queryWrapper);
        return zkStratumDescription == null ? 0D : zkStratumDescription.getStratumBottomDepth();
    }

    /**
     * @param zkStratumDescription 地层描述
     * @return 是否插入成功
     * @Description: 插入底层描述，需要修改上一层和下一层的地层数据
     * @author cq
     * @date 2024/4/25
     */
    @Override
    public boolean insert(ZkStratumDescription zkStratumDescription) {
        String boreholeId = zkStratumDescription.getBoreholeId();
        // 验证钻机是否运行
        verifyIsRun(zkStratumDescription);
        // 查询是否有与待插入地层的层底深度相同的地层 如果有则抛出异常
        LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId)
                .eq(ZkStratumDescription::getStratumBottomDepth, zkStratumDescription.getStratumBottomDepth());
        ZkStratumDescription existZkStratumDescription = zkStratumDescriptionMapper.selectOne(queryWrapper);
        if (existZkStratumDescription != null) {
            throw new BaseException("插入的层底深度和已有地层的层底深度相同，插入失败");
        }
        // 如果插入地层的底深大于任何一层的底深，则直接执行新增操作
        queryWrapper.clear();
        queryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId)
                .gt(ZkStratumDescription::getStratumBottomDepth, zkStratumDescription.getStratumBottomDepth());
        Long count = zkStratumDescriptionMapper.selectCount(queryWrapper);
        if (count == 0) {
            // 设置插入的顶深为上一层的底深 直接执行新增操作
            zkStratumDescription.setStratumTopDepth(getLatestBottomDepth(boreholeId));
            // 新增前的验证
            verifySave(zkStratumDescription);
            // 查询是否为标准层 层信息，若地层编号匹配则复制地层成因和地层时代信息
            verifyIfStandardStratum(zkStratumDescription);
            zkStratumDescriptionMapper.insert(zkStratumDescription);
        } else {
            // 修改当前所在地层
            queryWrapper.clear();
            queryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId)
                    .lt(ZkStratumDescription::getStratumTopDepth, zkStratumDescription.getStratumBottomDepth())
                    .gt(ZkStratumDescription::getStratumBottomDepth, zkStratumDescription.getStratumBottomDepth());
            // 查询当前地层
            ZkStratumDescription currentStratum = zkStratumDescriptionMapper.selectOne(queryWrapper);
            // 新插入的地层 设置新插入的顶深为当前地层的顶深
            zkStratumDescription.setStratumTopDepth(currentStratum.getStratumTopDepth());
            // 新增前的验证
            verifySave(zkStratumDescription);
            // 查询是否为标准层 层信息，若地层编号匹配则复制地层成因和地层时代信息
            verifyIfStandardStratum(zkStratumDescription);
            zkStratumDescriptionMapper.insert(zkStratumDescription);
            // 查询到当前所处的地层 修改当前地层的顶深为插入的底深
            currentStratum.setStratumTopDepth(zkStratumDescription.getStratumBottomDepth());
            zkStratumDescriptionMapper.updateById(currentStratum);
        }
        return true;
    }

    /**
     * @param zkStratumDescription 地层描述
     * @return 是否新增成功
     * @Description: 新增地层描述 需要进行校验
     * @author cq
     * @date 2024/4/26
     */
    @Override
    public int saveStratumDescription(ZkStratumDescription zkStratumDescription) {
        // 校验钻机是否运行
        verifyIsRun(zkStratumDescription);
        // 设置新增地层的顶部深度为上一层的底深 没有上一层时设置为0
        zkStratumDescription.setStratumTopDepth(getLatestBottomDepth(zkStratumDescription.getBoreholeId()));
        // 校验是否能添加
        verifySave(zkStratumDescription);
        // 查询是否为标准层 层信息，若地层编号匹配则复制地层成因和地层时代信息
        verifyIfStandardStratum(zkStratumDescription);

        return zkStratumDescriptionMapper.insert(zkStratumDescription);
    }

    /**
     * 验证是否匹配标准层
     * @param zkStratumDescription 地层描述信息
     */
    private void verifyIfStandardStratum(ZkStratumDescription zkStratumDescription) {
        // 钻孔编号
        String boreholeId = zkStratumDescription.getBoreholeId();
        // 根据钻孔编号查询钻孔信息中的项目id
        ZkDesign zkDesign = zkDesignMapper.findById(boreholeId);
        if (zkDesign != null) {
            // 查询标准层信息
            String projectId = zkDesign.getBelongProjectId();
            String stratumCode = zkStratumDescription.getStratumCode();
            UkStandardStratumQuery query = new UkStandardStratumQuery();
            query.setBelongProjectId(projectId);
            query.setLayerCode(stratumCode);
            List<UkStandardStratumQuery> standardStratumList = zkStratumDescriptionMapper.listStandardStratumByLayerCodeAndProjectId(query);
            UkStandardStratumQuery re = resolveStandardStratum(zkStratumDescription, standardStratumList, projectId, stratumCode);
            if(re!=null){
                log.info("地层匹配标准地层成功：{}",zkStratumDescription.getStratumCode());
                log.info("地层匹配标准地层信息：{}",re);
                zkStratumDescription.setGeologicalEra(re.getLayerAge()!=null?re.getLayerAge().replaceAll("[\\s\\p{IsHan}]", ""):"");
                zkStratumDescription.setGeologicalOrigin(re.getLayerOrigin()!=null?re.getLayerOrigin().replaceAll("[\\s\\p{IsHan}]", ""):"");
//                zkStratumDescription.setGeologicalEra(re.getLayerAge());
//                zkStratumDescription.setGeologicalOrigin(re.getLayerOrigin());
            }


        }

    }

    /**
     * 同一项目内允许相同地层编号存在多条标准层（例如同一编号下按湿度/可塑性区分）。
     * 这里不能使用 selectOne 按编号直接查询，否则会抛 TooManyResultsException，前端只能看到系统异常。
     * 当可以通过录入字段唯一定位时自动匹配；无法唯一定位时返回明确业务错误。
     */
    private UkStandardStratumQuery resolveStandardStratum(ZkStratumDescription zkStratumDescription,
                                                          List<UkStandardStratumQuery> standardStratumList,
                                                          String projectId,
                                                          String stratumCode) {
        if (standardStratumList == null || standardStratumList.isEmpty()) {
            return null;
        }
        if (standardStratumList.size() == 1) {
            return standardStratumList.get(0);
        }

        UkStandardStratumQuery bestMatch = null;
        int bestScore = -1;
        int bestScoreCount = 0;
        for (UkStandardStratumQuery standardStratum : standardStratumList) {
            int score = scoreStandardStratum(zkStratumDescription, standardStratum);
            if (score > bestScore) {
                bestScore = score;
                bestScoreCount = 1;
                bestMatch = standardStratum;
            } else if (score == bestScore) {
                bestScoreCount++;
            }
        }

        if (bestScore > 0 && bestScoreCount == 1) {
            return bestMatch;
        }

        String message = "地层编号[" + stratumCode + "]存在多个标准地层，请补充湿度或可塑性后重试";
        log.warn("标准地层匹配不唯一，projectId={}, stratumCode={}, input={}, candidates={}",
                projectId, stratumCode, zkStratumDescription, standardStratumList);
        throw new ServiceException(message);
    }

    private int scoreStandardStratum(ZkStratumDescription zkStratumDescription, UkStandardStratumQuery standardStratum) {
        int score = 0;
        score += exactScore(zkStratumDescription.getStratumType(), standardStratum.getLayerType(), 20);
        score += layerNameScore(zkStratumDescription.getStratumName(), standardStratum.getLayerName());
        score += exactScore(zkStratumDescription.getStratumHumidity(), standardStratum.getLayerHumidity(), 40);
        score += exactScore(zkStratumDescription.getPlasticity(), standardStratum.getLayerPlasticity(), 50);
        score += exactScore(zkStratumDescription.getDensity(), standardStratum.getLayerDensity(), 40);
        score += exactScore(zkStratumDescription.getStratumStatus(), standardStratum.getLayerState(), 40);
        score += exactScore(zkStratumDescription.getWeatheringDegree(), standardStratum.getWeatheringDegree(), 40);
        score += exactScore(zkStratumDescription.getCompleteness(), standardStratum.getLayerCompleteness(), 40);
        score += exactScore(zkStratumDescription.getHardness(), standardStratum.getLayerHardness(), 40);
        return score;
    }

    private int layerNameScore(String inputName, String standardName) {
        String input = normalizeText(inputName);
        String standard = normalizeText(standardName);
        if (input == null || standard == null) {
            return 0;
        }
        if (input.equals(standard)) {
            return 60;
        }
        if (standard.contains(input) || input.contains(standard)) {
            return 10;
        }
        return 0;
    }

    private int exactScore(String inputValue, String standardValue, int score) {
        String input = normalizeText(inputValue);
        String standard = normalizeText(standardValue);
        if (input == null || standard == null) {
            return 0;
        }
        return input.equals(standard) ? score : 0;
    }

    private String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.replaceAll("\\s+", "").trim();
        return normalized.isEmpty() ? null : normalized;
    }

    /**
     * @param zkStratumDescription 地层描述
     * @return 影响行数
     * @Description: 更新地层描述 更新前进行校验 如果地层不是最后一层则不允许更新
     * @author cq
     * @date 2024/4/26
     */
    @Override
    public int updateStratum(ZkStratumDescription zkStratumDescription) {
        // 查询到要修改的地层的原始数据
        ZkStratumDescription originZkStratumDescription = zkStratumDescriptionMapper.selectById(zkStratumDescription.getId());
        // 20250124 取消不允许修改中间层限制
//        LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
//        // 查询原始地层是否是最后一层
//        queryWrapper.eq(ZkStratumDescription::getBoreholeId, zkStratumDescription.getBoreholeId())
//                .gt(ZkStratumDescription::getStratumBottomDepth, originZkStratumDescription.getStratumBottomDepth());
//        Long count = zkStratumDescriptionMapper.selectCount(queryWrapper);
//        if (count > 0) {
//            throw new BaseException("不允许修改中间地层");
//        }
        zkStratumDescription.setStratumTopDepth(originZkStratumDescription.getStratumTopDepth());
        // 检验终止深度是否大于起始深度
        verifySave(zkStratumDescription);
        // 查询是否为标准层 层信息，若地层编号匹配则复制地层成因和地层时代信息
        verifyIfStandardStratum(zkStratumDescription);
        
        // 检测底深是否发生变化
//        boolean bottomDepthChanged = !originZkStratumDescription.getStratumBottomDepth().equals(zkStratumDescription.getStratumBottomDepth());
//        if (bottomDepthChanged) {
            // 查询下一层地层并更新其顶深
            updateNextStratumTopDepth(zkStratumDescription.getBoreholeId(), 
                                      zkStratumDescription.getId(), 
                                      zkStratumDescription.getStratumBottomDepth());
//        }
        
        return zkStratumDescriptionMapper.updateById(zkStratumDescription);
    }
    
    /**
     * 更新下一层地层的顶深
     *
     * @param boreholeId 钻孔ID
     * @param currentStratumId 当前地层ID
     * @param newBottomDepth 新底深
     */
    private void updateNextStratumTopDepth(String boreholeId, String currentStratumId, Double newBottomDepth) {
        // 查询该钻孔所有地层，按底深由小到大排序
        LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId)
                .orderByAsc(ZkStratumDescription::getStratumBottomDepth);
        List<ZkStratumDescription> stratumList = zkStratumDescriptionMapper.selectList(queryWrapper);
        
        // 查找当前地层在列表中的位置
        int currentIndex = -1;
        for (int i = 0; i < stratumList.size(); i++) {
            if (stratumList.get(i).getId().equals(currentStratumId)) {
                currentIndex = i;
                break;
            }
        }
        
        // 判断是否有下一层
        if (currentIndex != -1 && currentIndex < stratumList.size() - 1) {
            // 存在下一层，修改下一层的顶深为当前修改地层的底深
            ZkStratumDescription nextStratum = stratumList.get(currentIndex + 1);
            Double originalTopDepth = nextStratum.getStratumTopDepth();
            nextStratum.setStratumTopDepth(newBottomDepth);
            zkStratumDescriptionMapper.updateById(nextStratum);
            log.info("修改下一层地层顶深，地层ID：{}，原顶深：{}，新顶深：{}", 
                    nextStratum.getId(), originalTopDepth, newBottomDepth);
        }
    }

    /**
     * 删除地层，判断是否有下一层，有则将下一层合并删除的层深（即下一层顶深改为删除层的顶深）
     *
     * @param id 地层ID
     * @return 操作结果
     */
    @Override
    public AjaxResult removeWithMerge(String id) {
        // 查询要删除的地层信息
        ZkStratumDescription zkStratumDescription = zkStratumDescriptionMapper.selectById(id);
        if (zkStratumDescription == null) {
            return AjaxResult.error("要删除的地层不存在");
        }
        
        String boreholeId = zkStratumDescription.getBoreholeId();
        Double currentTopDepth = zkStratumDescription.getStratumTopDepth();
        Double currentBottomDepth = zkStratumDescription.getStratumBottomDepth();
        
        // 查询该钻孔所有地层，按底深由小到大排序
        LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId)
                .orderByAsc(ZkStratumDescription::getStratumBottomDepth);
        List<ZkStratumDescription> stratumList = zkStratumDescriptionMapper.selectList(queryWrapper);
        
        // 查找当前地层在列表中的位置
        int currentIndex = -1;
        for (int i = 0; i < stratumList.size(); i++) {
            if (stratumList.get(i).getId().equals(id)) {
                currentIndex = i;
                break;
            }
        }
        
        if (currentIndex == -1) {
            return AjaxResult.error("未找到要删除的地层");
        }
        
        // 判断是否有下一层
        if (currentIndex < stratumList.size() - 1) {
            // 有下一层，修改下一层的顶深为删除层的顶深
            ZkStratumDescription nextStratum = stratumList.get(currentIndex + 1);
            nextStratum.setStratumTopDepth(currentTopDepth);
            zkStratumDescriptionMapper.updateById(nextStratum);
            log.info("修改下一层地层顶深，地层ID：{}，新顶深：{}", nextStratum.getId(), currentTopDepth);
        }
        
        // 删除当前地层
        int result = zkStratumDescriptionMapper.deleteById(id);
        if (result > 0) {
            return AjaxResult.success("删除地层成功");
        } else {
            return AjaxResult.error("删除地层失败");
        }
    }


    /**
     * 拆分地层
     *
     * @param zkStratumDescription 其中originalId为原地层id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult spilt(ZkStratumDescriptionSpilt zkStratumDescription) {
        String originalId = zkStratumDescription.getOriginalId();
        if (StringUtils.isEmpty(originalId)) {
            throw new ServiceException("原地层信息缺失");
        }
        ZkStratumDescription currentZkStratumDescription = new ZkStratumDescription();
        BeanUtils.copyBeanProp(currentZkStratumDescription, zkStratumDescription);
        currentZkStratumDescription.setId(IdUtils.fastSimpleUUID());
        currentZkStratumDescription.setCreateTime(LocalDateTime.now());

        // 设置原来的顶深为插入的底深
        ZkStratumDescription originalZkStratumDescription = zkStratumDescriptionMapper.selectById(originalId);
        originalZkStratumDescription.setStratumTopDepth(currentZkStratumDescription.getStratumBottomDepth());

        //先插入新的
        zkStratumDescriptionMapper.insert(currentZkStratumDescription);

        //后更新原来的
        zkStratumDescriptionMapper.updateById(originalZkStratumDescription);


        return AjaxResult.success("地层插入拆分更新成功");
    }

    /**
     * 新增地层描述前的校验 校验失败则抛出异常
     *
     * @param zkStratumDescription 地层描述
     */
    void verifySave(ZkStratumDescription zkStratumDescription) {
        // 底深未大于顶深 抛出异常
        if (zkStratumDescription.getStratumBottomDepth() <= zkStratumDescription.getStratumTopDepth()) {
            throw new BaseException("起始深度大于等于结束深度,添加失败");
        }
    }

    /**
     * 验证钻机是否运行，底深是否大于0
     *
     * @param zkStratumDescription 地层描述
     */
    void verifyIsRun(ZkStratumDescription zkStratumDescription) {
        // 查询钻孔是否处于运行中 未在运行中则抛出异常
//        ZkDesign zkDesign = zkDesignMapper.selectById(zkStratumDescription.getBoreholeId());
//        if (zkDesign.getBoreStatus() != 1) {
//            throw new BaseException("钻孔未在运行中，添加失败");
//        }
        // 底深未大于0 抛出异常
        if (zkStratumDescription.getStratumBottomDepth() < 0) {
            throw new BaseException("结束深度小于零，添加失败");
        }
    }

}
