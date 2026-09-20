package com.utum.inside.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.mapper.ZkDesignMapper;

import com.utum.borehole.mapper.ZkStratumDescriptionMapper;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.bean.BeanUtils;
import com.utum.inside.domain.ZkStratumDescriptionAdjustment;
import com.utum.inside.domain.dto.ZkStratumDescriptionAdjustmentQuery;
import com.utum.inside.mapper.ZkStratumDescriptionAdjustmentMapper;
import com.utum.inside.service.ZkStratumDescriptionAdjustmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 地层描述Service业务层处理
 *
 * @author cq
 * @date 2024-04-22
 */
@Service
@RequiredArgsConstructor
public class ZkStratumDescriptionAdjustmentServiceImpl extends ServiceImpl<ZkStratumDescriptionAdjustmentMapper, ZkStratumDescriptionAdjustment> implements ZkStratumDescriptionAdjustmentService {

    private final ZkStratumDescriptionAdjustmentMapper zkStratumDescriptionAdjustmentMapper;

    private final ZkStratumDescriptionMapper zkStratumDescriptionMapper;

    private final ZkDesignMapper zkDesignMapper;

    /**
     * 查询调整地层描述列表
     *
     * @return 地层描述
     */
    @Override
    public List<ZkStratumDescriptionAdjustment> selectZkStratumDescriptionAdjustmentList(ZkStratumDescriptionAdjustmentQuery zkStratumDescriptionAdjustmentQuery) {
        List<ZkStratumDescriptionAdjustment> zkStratumDescriptionAdjustments = zkStratumDescriptionAdjustmentMapper.selectZkStratumDescriptionAdjustmentList(zkStratumDescriptionAdjustmentQuery);

        // 获取调整后的地层描述
        List<ZkStratumDescriptionAdjustment> adjustedList = zkStratumDescriptionAdjustments.stream()
                .filter(zkStratumDescriptionAdjustment -> zkStratumDescriptionAdjustment.getIsMerged() == null || zkStratumDescriptionAdjustment.getIsMerged() == 0)
                .collect(Collectors.toList());

        //需要展示原始地层
        if (zkStratumDescriptionAdjustmentQuery.getShowOriginalRecords() != null && zkStratumDescriptionAdjustmentQuery.getShowOriginalRecords()) {
            // 获取原始的地层描述，并转换为调整类型
            LambdaQueryWrapper<ZkStratumDescription> descriptionLambdaQueryWrapper = new LambdaQueryWrapper<>();
            descriptionLambdaQueryWrapper.eq(ZkStratumDescription::getBoreholeId, zkStratumDescriptionAdjustmentQuery.getBoreholeId());
            List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectList(descriptionLambdaQueryWrapper);

            List<ZkStratumDescriptionAdjustment> originalList = zkStratumDescriptions.stream().map(zkStratumDescription -> {
                ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment = new ZkStratumDescriptionAdjustment();
                BeanUtils.copyBeanProp(zkStratumDescriptionAdjustment, zkStratumDescription);
                return zkStratumDescriptionAdjustment;
            }).collect(Collectors.toList());

            // 使用HashMap来合并和去重，key是基于所有字段组合的字符串
            Map<String, ZkStratumDescriptionAdjustment> map = new HashMap<>();

            // 定义一个方法来生成复合键 用于去重
            Function<ZkStratumDescriptionAdjustment, String> createCompositeKey = adj -> String.join("|",
                    adj.getId(),
                    adj.getStratumCode(),
                    adj.getStratumName(),
                    adj.getStratumType(),
                    adj.getGeologicalEra(),
                    adj.getGeologicalOrigin(),
                    Double.toString(adj.getStratumTopDepth()),
                    Double.toString(adj.getStratumBottomDepth()),
                    adj.getDescription(),
                    adj.getStratumStatus());

            // 先加入原始数据
            originalList.forEach(orig -> {
                String key = createCompositeKey.apply(orig);
                orig.setIsMerged(-1); // 标记为原始数据 用于前端区分
                map.putIfAbsent(key, orig);
            });

            // 调整数据覆盖原始数据（如果有重复）
            adjustedList.forEach(adj -> {
                String key = createCompositeKey.apply(adj);
                map.put(key, adj);  // 这里直接覆盖，保证调整数据优先级更高
            });

            // 提取结果并设置原始数据为禁用状态
            List<ZkStratumDescriptionAdjustment> resultList = new ArrayList<>(map.values());

            // 对结果列表按底深进行升序排序
            resultList.sort(Comparator.comparingDouble(ZkStratumDescriptionAdjustment::getStratumBottomDepth));
            return resultList;
        }

        return adjustedList;
    }


    /**
     * @return 影响行数
     * @Description: 更新地层描述 更新前进行校验 如果地层不是最后一层则不允许更新
     * @author cq
     * @date 2024/4/26
     */
    @Override
    public int updateStratum(ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment) {

        // 检验终止深度是否大于起始深度
        verifySave(zkStratumDescriptionAdjustment);
        return zkStratumDescriptionAdjustmentMapper.updateById(zkStratumDescriptionAdjustment);
    }

    @Override
    @Transactional
    public boolean pullStratum(String id) {
        ZkDesign zkDesign = zkDesignMapper.selectById(id);
        if (zkDesign.getBoreStatus() != 3) {
            throw new BaseException("钻孔状态未完成，不能同步");
        }
        if (zkDesign.getIsPull() == null || zkDesign.getIsPull() == 0) {
            // 同步该钻孔的地层描述数据至外业调整表中
            LambdaQueryWrapper<ZkStratumDescription> descriptionLambdaQueryWrapper = new LambdaQueryWrapper<>();
            descriptionLambdaQueryWrapper.eq(ZkStratumDescription::getBoreholeId, id);
            List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectList(descriptionLambdaQueryWrapper);
            if (!zkStratumDescriptions.isEmpty()) {
                List<ZkStratumDescriptionAdjustment> zkStratumDescriptionAdjustments = zkStratumDescriptions.stream().map(zkStratumDescription -> {
                    ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment = new ZkStratumDescriptionAdjustment();
                    BeanUtils.copyBeanProp(zkStratumDescriptionAdjustment, zkStratumDescription);
                    return zkStratumDescriptionAdjustment;
                }).collect(Collectors.toList());
                boolean flag = this.saveBatch(zkStratumDescriptionAdjustments);
                // 设置钻孔为已拉取
                zkDesign.setIsPull(1);
                zkDesignMapper.update(zkDesign);
                return flag;
            }
        }
        return false;
    }

    @Override
    @Transactional
    public int mergeStratumDescription(ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment) {
        String mergeSourceIds = zkStratumDescriptionAdjustment.getMergeSourceIds();
        if (mergeSourceIds == null || mergeSourceIds.isEmpty()) {
            throw new BaseException("尚未选择地层");
        }
        String[] split = mergeSourceIds.split(",");


        // 使用List存储所有待合并的地层对象
        List<ZkStratumDescriptionAdjustment> adjustments = new ArrayList<>();

        for (String id : split) {
            ZkStratumDescriptionAdjustment adjustment = zkStratumDescriptionAdjustmentMapper.selectById(id);
            if (adjustment == null) {
                throw new BaseException("未找到该地层");
            }
            adjustments.add(adjustment);
        }

        // 按顶深排序
        adjustments.sort(Comparator.comparingDouble(ZkStratumDescriptionAdjustment::getStratumTopDepth));


        // 检查是否连续
        for (int i = 0; i < adjustments.size() - 1; i++) {
            double currentBottomDepth = adjustments.get(i).getStratumBottomDepth();
            double nextTopDepth = adjustments.get(i + 1).getStratumTopDepth();
            if (currentBottomDepth != nextTopDepth) {
                throw new BaseException("地层不连续，无法合并");
            }
        }

        // 获取最小的顶深（第一个元素的顶深）
        double minTopDepth = adjustments.get(0).getStratumTopDepth();
        // 获取最大的底深（最后一个元素的底深）
        double maxBottomDepth = adjustments.get(adjustments.size() - 1).getStratumBottomDepth();
        // 设置合并对象的顶深和底深
        zkStratumDescriptionAdjustment.setStratumTopDepth(minTopDepth);
        zkStratumDescriptionAdjustment.setStratumBottomDepth(maxBottomDepth);

        // 定义一个StringBuilder来动态构建最终的ID字符串
        StringBuilder mergedIds = new StringBuilder();

        for (ZkStratumDescriptionAdjustment adjustment : adjustments) {
            if (mergedIds.length() > 0) {
                mergedIds.append(",");
            }

            // 检查getMergeSourceIds返回的值是否为空
            if (adjustment.getMergeSourceIds() != null && !adjustment.getMergeSourceIds().isEmpty()) {
                // 如果不为空，添加getMergeSourceIds的结果
                mergedIds.append(adjustment.getMergeSourceIds());
                // 如果是通过合并而来的地层，则把该地层删除掉,只需保留原始层id，添加到待合并的地层中
                zkStratumDescriptionAdjustmentMapper.deleteById(adjustment);
            } else {
                // 如果为空，添加当前的id
                mergedIds.append(adjustment.getId());
                // 更新地层状态为被合并
                adjustment.setIsMerged(1);
                zkStratumDescriptionAdjustmentMapper.updateById(adjustment);
            }
        }

        // 设置合并后的新地层是通过合并而来
        zkStratumDescriptionAdjustment.setIsFromMerge(1);
        zkStratumDescriptionAdjustment.setMergeSourceIds(mergedIds.toString());

        return zkStratumDescriptionAdjustmentMapper.insert(zkStratumDescriptionAdjustment);
    }

    @Override
    @Transactional
    public int cancelMergeStratumDescription(List<String> ids) {
        if (ids != null && !ids.isEmpty()) {
            List<ZkStratumDescriptionAdjustment> zkStratumDescriptionAdjustments = zkStratumDescriptionAdjustmentMapper.selectBatchIds(ids);
            // 判断集合中所有元素是否全是未合并的
            boolean allFromMergeAreNullOrZero = zkStratumDescriptionAdjustments.stream()
                    .allMatch(desc -> desc.getIsFromMerge() == null || desc.getIsFromMerge() == 0);
            if (allFromMergeAreNullOrZero) {
                throw new BaseException("当前没有已合并记录");
            }
            // 遍历要取消合并的地层
            zkStratumDescriptionAdjustments.forEach(zkStratumDescriptionAdjustment -> {
                String mergeSourceIds = zkStratumDescriptionAdjustment.getMergeSourceIds();

                if (mergeSourceIds != null && !mergeSourceIds.isEmpty()) {
                    String[] split = mergeSourceIds.split(",");
                    // 根据合并的id集合进行拆分后 ，根据每个id查询到原始的地层，并且设置回未合并状态
                    for (String id : split) {
                        ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment1 = zkStratumDescriptionAdjustmentMapper.selectById(id);
                        if (zkStratumDescriptionAdjustment1 != null) {
                            zkStratumDescriptionAdjustment1.setIsMerged(0);
                            zkStratumDescriptionAdjustmentMapper.updateById(zkStratumDescriptionAdjustment1);
                        }
                    }
                    // 恢复原始地层后 该合并的地层被删除掉
                    zkStratumDescriptionAdjustmentMapper.deleteById(zkStratumDescriptionAdjustment.getId());
                }

            });
        }
        return 1;
    }

    @Override
    @Transactional
    public int splitStratumDescription(ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment) {
        // 查询原始地层
        ZkStratumDescriptionAdjustment originalStratum = zkStratumDescriptionAdjustmentMapper.selectById(zkStratumDescriptionAdjustment.getId());
        if (originalStratum == null) {
            throw new BaseException("未找到该地层");
        }
        if (originalStratum.getIsFromMerge() != null && originalStratum.getIsFromMerge() == 1) {
            throw new BaseException("该地层为合并地层，无法拆分");
        }

        // 拿到拆分值
        Double splitDepth = zkStratumDescriptionAdjustment.getStratumBottomDepth();

        // 拿到原始底深
        Double originalBottomDepth = originalStratum.getStratumBottomDepth();

        if (splitDepth==null || splitDepth <= originalStratum.getStratumTopDepth() || splitDepth >= originalBottomDepth) {
            throw new BaseException("拆分值请填写正确的层深值！");
        }

        // 修改原始地层的底深为拆分值 更新原始地层
        originalStratum.setStratumBottomDepth(splitDepth);
        zkStratumDescriptionAdjustmentMapper.updateById(originalStratum);

        //设置新地层的顶深为拆分值 底深为原始底深  插入新地层
        zkStratumDescriptionAdjustment.setId(null);
        zkStratumDescriptionAdjustment.setStratumTopDepth(splitDepth);
        zkStratumDescriptionAdjustment.setStratumBottomDepth(originalBottomDepth);
        return zkStratumDescriptionAdjustmentMapper.insert(zkStratumDescriptionAdjustment);
    }

    @Override
    @Transactional
    public AjaxResult cancelAllOperation(String boreholeId) {
        LambdaQueryWrapper<ZkStratumDescriptionAdjustment> adjustmentLambdaQueryWrapper = new LambdaQueryWrapper<>();
        adjustmentLambdaQueryWrapper.eq(ZkStratumDescriptionAdjustment::getBoreholeId, boreholeId);
        //删除外业调整表中该钻孔的所有地层描述数据
        int delete = zkStratumDescriptionAdjustmentMapper.delete(adjustmentLambdaQueryWrapper);

        // 同步该钻孔的地层描述数据至外业调整表中
        LambdaQueryWrapper<ZkStratumDescription> descriptionLambdaQueryWrapper = new LambdaQueryWrapper<>();
        descriptionLambdaQueryWrapper.eq(ZkStratumDescription::getBoreholeId, boreholeId);
        List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectList(descriptionLambdaQueryWrapper);
        if (!zkStratumDescriptions.isEmpty()) {
            List<ZkStratumDescriptionAdjustment> zkStratumDescriptionAdjustments = zkStratumDescriptions.stream().map(zkStratumDescription -> {
                ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment = new ZkStratumDescriptionAdjustment();
                BeanUtils.copyBeanProp(zkStratumDescriptionAdjustment, zkStratumDescription);
                return zkStratumDescriptionAdjustment;
            }).collect(Collectors.toList());
            this.saveBatch(zkStratumDescriptionAdjustments);
        }
        return AjaxResult.success();
    }

    /**
     * 新增地层描述前的校验 校验失败则抛出异常
     */
    void verifySave(ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment) {
        // 底深未大于顶深 抛出异常
        if (zkStratumDescriptionAdjustment.getStratumBottomDepth() <= zkStratumDescriptionAdjustment.getStratumTopDepth()) {
            throw new BaseException("起始深度大于等于结束深度,添加失败");
        }
    }


}
