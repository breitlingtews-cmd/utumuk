package com.utum.soiltest.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.borehole.mapper.ZkSamplingMapper;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.BatchEntrustSampingVo;
import com.utum.soiltest.domain.vo.ZkEntrustSampingQuery;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.mapper.ZkEntrustSampingMapper;
import com.utum.soiltest.service.IZkEntrustSampingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 【请填写功能名称】Service业务层处理
 * 
 * @author huangboran
 * @date 2024-06-14
 */
@Service
@Slf4j
public class ZkEntrustSampingServiceImpl implements IZkEntrustSampingService
{
    @Autowired
    private ZkEntrustSampingMapper zkEntrustSampingMapper;

    @Autowired
    private UkEntrustBatchMapper ukEntrustBatchMapper;

    @Autowired
    private ZkDesignMapper zkDesignMapper;

    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    @Override
    public ZkEntrustSamping selectZkEntrustSampingById(String id)
    {
        return zkEntrustSampingMapper.selectZkEntrustSampingById(id);
    }

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param zkEntrustSamping 【请填写功能名称】
     * @return 【请填写功能名称】
     */
    @Override
    public List<ZkEntrustSamping> selectZkEntrustSampingList(ZkEntrustSamping zkEntrustSamping)
    {
        return zkEntrustSampingMapper.selectZkEntrustSampingList(zkEntrustSamping);
    }

    @Override
    public List<ZkEntrustSamping> selectZkEntrustSampingListByProjectId(ZkEntrustSampingQuery zkEntrustSampingQuery)
    {
        return zkEntrustSampingMapper.selectZkEntrustSampingListByProjectId(zkEntrustSampingQuery);
    }

    @Override
    public List<ZkEntrustSamping> selectAllSamplingByProjectId(String projectId, boolean includeTemporary) {
        return zkEntrustSampingMapper.selectAllSamplingByProjectId(projectId, includeTemporary);
    }

    /**
     * 新增【请填写功能名称】
     * 
     * @param zkEntrustSamping 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int insertZkEntrustSamping(ZkEntrustSamping zkEntrustSamping)
    {
        zkEntrustSamping.setCreateTime(DateUtils.getnowDate());
        return zkEntrustSampingMapper.insertZkEntrustSamping(zkEntrustSamping);
    }

    /**
     * 修改【请填写功能名称】
     * 
     * @param zkEntrustSamping 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int updateZkEntrustSamping(ZkEntrustSamping zkEntrustSamping)
    {
        zkEntrustSamping.setUpdateTime(DateUtils.getnowDate());
        zkEntrustSamping.setReceivingUser(SecurityUtils.getUsername());
        return zkEntrustSampingMapper.updateZkEntrustSamping(zkEntrustSamping);
    }

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteZkEntrustSampingByIds(ArrayList<String> ids)
    {
        return zkEntrustSampingMapper.deleteZkEntrustSampingByIds(ids);
    }

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteZkEntrustSampingById(String id)
    {
        return zkEntrustSampingMapper.deleteZkEntrustSampingById(id);
    }




    @Autowired
    ZkSamplingMapper zkSamplingMapper;

    /**
     *
     * @author pxp
     * @date 2024/6/17 14:21
     * * @param options
     * * @return List<List<String>>
     * TODO  根据样品的选择查询对应的样品  并返回对应的hot表格的数据
     */
    @Override
    public List<ZkEntrustSamping> getEntrustSamplingByOptions(ArrayList<ArrayList<String>> options) {


        List<ZkEntrustSamping> zkEntrustSamplings = new ArrayList<>();
        for (ArrayList<String> option : options) {

            ZkEntrustSamping zkEntrustSamping = new ZkEntrustSamping();

            String label = option.get(0);
            String id = option.get(1);

            ZkSampling zkSampling = zkSamplingMapper.selectById(id);
            String stratumName = zkSampling.getStratumName();
            String boreholeId  = zkSampling.getBoreholeId();
            ZkStratumDescription stratum = null;
            if(stratumName!=null&& !StringUtils.isEmpty(stratumName)){
                log.info("委托试验-样本匹配地层名称地层编码");
                stratum = zkSamplingMapper.getStratumCodeByStratumNameAndDepth(zkSampling);
                if (stratum != null) {
                    zkEntrustSamping.setStratumCode(stratum.getStratumCode());//设置地层编号
                    zkEntrustSamping.setColor(stratum.getStratumColor());//设置地层颜色
                    zkEntrustSamping.setStatus(stratum.getStratumStatus());//设置地层状态
                } else {
                    zkEntrustSamping.setStratumCode("");//设置空字符串
                    zkEntrustSamping.setColor("");//设置空字符串
                    zkEntrustSamping.setStatus("");//设置空字符串
                }
            }

            zkEntrustSamping.setSampingId(id);
            zkEntrustSamping.setSmapingType(zkSampling.getSamplingType());
            zkEntrustSamping.setSampingName(zkSampling.getStratumName());
            zkEntrustSamping.setSampingCode(zkSampling.getSamplingCode());
            zkEntrustSamping.setSamplingTime(zkSampling.getSamplingTime() != null
                    ? zkSampling.getSamplingTime()
                    : zkSampling.getCreateTime());
            zkEntrustSamping.setZkCode(label);
            zkEntrustSamping.setSampingDepth(zkSampling.getTopDepth() + "-" + zkSampling.getBottomDepth());
            zkEntrustSamping.setData("[]");

            zkEntrustSamplings.add(zkEntrustSamping);
        }


        return zkEntrustSamplings;
    }


    /**
     *
     * @author pxp
     * @date 2024/6/17 17:20
     * * @param zkEntrustSampings
     * * @return int
     * TODO  批量保存委托
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult saveBatch(BatchEntrustSampingVo zkEntrustSampingvo) {

        int i = zkEntrustSampingMapper.deleteByEntrustId(zkEntrustSampingvo.getEntrustId());

        List<ZkEntrustSamping> zkEntrustSampings = zkEntrustSampingvo.getZkEntrustSampings();

        for (ZkEntrustSamping zkEntrustSamping : zkEntrustSampings) {

            zkEntrustSamping.setId(IdUtils.fastSimpleUUID());
            if(zkEntrustSamping.getSmapingStatus()==null){
                 zkEntrustSamping.setSmapingStatus(0);
            }

        }
        int  j = zkEntrustSampingMapper.saveBatch(zkEntrustSampings);

        // 存在批次则重新进行编号
        UkEntrustBatch ukEntrustBatch = ukEntrustBatchMapper.selectUkEntrustBatchByEntrustId(zkEntrustSampingvo.getEntrustId());
        if(ukEntrustBatch!=null){
            //委托编号
            String entrustId =  ukEntrustBatch.getEntrustId();
            String sampleNumber =  ukEntrustBatch.getSampleNumber();
            if(!sampleNumber.matches("^[SWR]\\d{2}-\\d{5}$")){
                log.error("样品起始编号格式不正确，请检查");
                throw new ServiceException("样品起始编号格式不正确，请检查");
            }
            // 更新委托取样中(已搜样)的层号和批次试样编号
            ZkEntrustSamping query =  new ZkEntrustSamping();
            query.setEntrustId(entrustId);
            query.setSmapingStatus(1);
            PageHelper.orderBy("sampling_time asc");
            List<ZkEntrustSamping> zkEntrustSampings2 = zkEntrustSampingMapper.selectZkEntrustSampingList(query);
            log.info("=======更新生成委托样品批次号===========");
            log.info("=======样品数量:{}===========",zkEntrustSampings2.size());
            //对取样信息进行编号
            int splitIndex = sampleNumber.lastIndexOf("-");
            String pre = sampleNumber.substring(0, splitIndex + 1);
            int order = Integer.parseInt(sampleNumber.substring(splitIndex + 1));

            for (ZkEntrustSamping zkEntrustSamping : zkEntrustSampings2) {
                String formattedNumber = String.format("%05d", order);
                log.info("=======委托样品批次号：{}===========",formattedNumber);
                String batchSampleNumber = pre+formattedNumber;
                zkEntrustSampingMapper.updateZkEntrustSampingNumber(zkEntrustSamping.getId(),batchSampleNumber);
                order = order +1;
            }
        }

        return AjaxResult.success("保存成功");
    }

    /**
     * 委托是否关联批次
     *
     * @param zkEntrustSampings 委托id
     * @return 返回批次信息及下一个样品编号
     */
    @Override
    public AjaxResult hasBatch(BatchEntrustSampingVo zkEntrustSampings) {
        UkEntrustBatch ukEntrustBatch = ukEntrustBatchMapper.selectUkEntrustBatchByEntrustId(zkEntrustSampings.getEntrustId());
        if(ukEntrustBatch!=null){
            // 计算下一个编号
            String sampleNumber = ukEntrustBatch.getSampleNumber();
            String nextSampleNumber = null;
            
            if(sampleNumber != null && sampleNumber.matches("^[SWR]\\d{2}-\\d{5}$")){
                // 查询该委托下已收样的样品数量
                ZkEntrustSamping query = new ZkEntrustSamping();
                query.setEntrustId(zkEntrustSampings.getEntrustId());
                query.setSmapingStatus(1); // 已收样状态
                List<ZkEntrustSamping> receivedList = zkEntrustSampingMapper.selectZkEntrustSampingList(query);
                int receivedCount = receivedList != null ? receivedList.size() : 0;
                
                // 计算下一个编号
                int splitIndex = sampleNumber.lastIndexOf("-");
                String pre = sampleNumber.substring(0, splitIndex + 1);
                int startOrder = Integer.parseInt(sampleNumber.substring(splitIndex + 1));
                int nextOrder = startOrder + receivedCount;
                String formattedNumber = String.format("%05d", nextOrder);
                nextSampleNumber = pre + formattedNumber;
            }
            
            // 返回批次信息和下一个编号
            Map<String, Object> result = new HashMap<>();
            result.put("batch", ukEntrustBatch);
            result.put("nextSampleNumber", nextSampleNumber);
            return AjaxResult.success(result);
        } else {
            return AjaxResult.success("批次信息为空");
        }

    }

    /**
     * 收样
     *
     * @param zkEntrustSamping
     * @return
     */
    @Override
    public AjaxResult receive(ZkEntrustSamping zkEntrustSamping) {
        ZkEntrustSamping query = new ZkEntrustSamping();
        query.setSampingId(zkEntrustSamping.getSampingId());
        List<ZkEntrustSamping> list = zkEntrustSampingMapper.selectZkEntrustSampingList(query);
        if (!list.isEmpty()) {
            ZkEntrustSamping entrustSamping = list.get(0);
            entrustSamping.setReceivingUser(SecurityUtils.getUsername());
            // 创建一个DateTimeFormatter来定义所需的格式
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/M/d HH:mm:ss");
            // 获取当前日期和时间
            LocalDateTime now = LocalDateTime.now();
            entrustSamping.setSmapingStatus(1);
            entrustSamping.setReceivingTime(now.format(formatter));
            entrustSamping.setIsPackagingIntact(zkEntrustSamping.getIsPackagingIntact());
            entrustSamping.setAreLabelsComplete(zkEntrustSamping.getAreLabelsComplete());
            zkEntrustSampingMapper.updateZkEntrustSamping(entrustSamping);
            // 查询委托样品是否关联批次信息
            // 委托id
            String entrustId =  entrustSamping.getEntrustId();
            UkEntrustBatch ukEntrustBatch = ukEntrustBatchMapper.selectUkEntrustBatchByEntrustId(entrustId);
            if(ukEntrustBatch!=null){
                log.info("{}批次信息存在",zkEntrustSamping.getSampingId());
                //更新批次号
                //委托编号
//                String entrustId =  ukEntrustBatch.getEntrustId();
                String sampleNumber =  ukEntrustBatch.getSampleNumber();
                if(!sampleNumber.matches("^[SWR]\\d{2}-\\d{5}$")){
                    log.error("样品起始编号格式不正确，请检查");
                    throw new ServiceException("样品起始编号格式不正确，请检查");
                }
                // 更新委托取样中(已收样)的层号和批次试样编号
                ZkEntrustSamping sampingQuery =  new ZkEntrustSamping();
                sampingQuery.setEntrustId(entrustId);
                sampingQuery.setSmapingStatus(1);
                //根据收样时间排序
                PageHelper.orderBy("receiving_time asc");
                List<ZkEntrustSamping> zkEntrustSampings2 = zkEntrustSampingMapper.selectZkEntrustSampingList(sampingQuery);
                log.info("=======更新生成委托样品批次号===========");
                log.info("=======样品数量:{}===========",zkEntrustSampings2.size());
                //对取样信息进行编号
                int splitIndex = sampleNumber.lastIndexOf("-");
                String pre = sampleNumber.substring(0, splitIndex + 1);
                int order = Integer.parseInt(sampleNumber.substring(splitIndex + 1));

                String currentBatchSampleNumber = null;
                for (ZkEntrustSamping zkEntrustSamping3 : zkEntrustSampings2) {
                    String formattedNumber = String.format("%05d", order);
                    log.info("=======委托样品批次号：{}===========",formattedNumber);
                    String batchSampleNumber = pre+formattedNumber;
                    zkEntrustSampingMapper.updateZkEntrustSampingNumber(zkEntrustSamping3.getId(),batchSampleNumber);
                    // 记录当前收样样品的批次号
                    if (zkEntrustSamping3.getId().equals(entrustSamping.getId())) {
                        currentBatchSampleNumber = batchSampleNumber;
                    }
                    order = order +1;
                }
                return AjaxResult.success("收样成功", currentBatchSampleNumber);
            } else {
                log.info("{}批次信息不存在",zkEntrustSamping.getSampingId());
            }


            return AjaxResult.success("收样成功");
        }
        return AjaxResult.error("样品不存在");
    }

    /**
     * 查询取样占比统计信息
     *
     * @param zkEntrustSampingQuery 条件
     * @return 结果
     */
    @Override
    public AjaxResult getEntrustSampingChart(ZkEntrustSampingQuery zkEntrustSampingQuery) {
        List<ZkEntrustSamping> zkEntrustSampingList = zkEntrustSampingMapper.selectZkEntrustSampingListByProjectId(zkEntrustSampingQuery);

        Map<String, Long> sampingStatus = new HashMap<>();
        sampingStatus.put("收样", 0L);
        sampingStatus.put("委托", 0L);



        Map<String, Integer> sampingType = new HashMap<>();
        sampingType.put("岩样", 0);
        sampingType.put("土样", 0);
        sampingType.put("水样", 0);
        if(zkEntrustSampingList!=null&&!zkEntrustSampingList.isEmpty()){
            log.info("统计委托样品列表：{}",zkEntrustSampingList);
            zkEntrustSampingList.stream()
                    .filter(s -> sampingType.containsKey(s.getSmapingType())) // 筛选需要统计的采样类型
                    .forEach(s -> sampingType.merge(s.getSmapingType(), 1, Integer::sum)); // 对采样类型计数

            long count = zkEntrustSampingList.stream()
                    .filter(zkEntrustSamping -> zkEntrustSamping.getSmapingStatus() == 1)
                    .count();
            long count2 = zkEntrustSampingList.stream()
                    .filter(zkEntrustSamping -> zkEntrustSamping.getSmapingStatus() == 0)
                    .count();
            sampingStatus.put("收样",count);
            sampingStatus.put("委托",count2);
        }

        return AjaxResult.success().put("sampingStatus",sampingStatus).put("sampingType",sampingType);
    }
}
