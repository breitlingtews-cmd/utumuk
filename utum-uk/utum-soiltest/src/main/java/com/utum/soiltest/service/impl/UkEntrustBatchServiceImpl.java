package com.utum.soiltest.service.impl;

import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import com.github.pagehelper.PageHelper;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.UkEntrustBatchVo;
import com.utum.soiltest.mapper.ZkEntrustSampingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.service.IUkEntrustBatchService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 委托批次管理Service业务层处理
 * 
 * @author huangboran
 * @date 2024-08-22
 */
@Service
@Slf4j
public class UkEntrustBatchServiceImpl implements IUkEntrustBatchService 
{
    private static final Pattern SAMPLE_NUMBER_PATTERN = Pattern.compile("^[SWR]\\d{2}-\\d{5}$");

    @Autowired
    private UkEntrustBatchMapper ukEntrustBatchMapper;

    @Autowired
    private ZkEntrustSampingMapper zkEntrustSampingMapper;

    /**
     * 查询委托批次管理
     * 
     * @param id 委托批次管理主键
     * @return 委托批次管理
     */
    @Override
    public UkEntrustBatchVo selectUkEntrustBatchById(String id)
    {
        return ukEntrustBatchMapper.selectUkEntrustBatchById(id);
    }

    /**
     * 查询委托批次管理列表
     * 
     * @param ukEntrustBatch 委托批次管理
     * @return 委托批次管理
     */
    @Override
    public List<UkEntrustBatchVo> selectUkEntrustBatchList(UkEntrustBatch ukEntrustBatch)
    {
        return ukEntrustBatchMapper.selectUkEntrustBatchList(ukEntrustBatch);
    }

    /**
     * 新增委托批次管理
     * 
     * @param ukEntrustBatch 委托批次管理
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult insertUkEntrustBatch(UkEntrustBatch ukEntrustBatch)
    {

        //校验委托批次号是否存在
        int  k = ukEntrustBatchMapper.hasTestBatchNumber(ukEntrustBatch.getTestBatchNumber());

        if(k>0){
            log.error("试样批号已存在");
            throw new ServiceException("试样批号已存在");
        }

        //1.插入批次表信息
        int i = ukEntrustBatchMapper.insertUkEntrustBatch(ukEntrustBatch);
        if(i>0){
            //委托编号
          String entrustId =  ukEntrustBatch.getEntrustId();
          String sampleNumber =  ukEntrustBatch.getSampleNumber();
          if(!SAMPLE_NUMBER_PATTERN.matcher(sampleNumber).matches()){
              log.error("样品起始编号格式不正确，请检查");
              throw new ServiceException("样品起始编号格式不正确，请检查");
          }
          // 更新委托取样中的层号和批次试样编号
            ZkEntrustSamping query =  new ZkEntrustSamping();
            query.setEntrustId(entrustId);
            query.setSmapingStatus(1);
            PageHelper.orderBy("sampling_time asc");
            List<ZkEntrustSamping> zkEntrustSampings = zkEntrustSampingMapper.selectZkEntrustSampingList(query);
            log.info("=======更新生成委托样品批次号===========");
            log.info("=======样品数量:{}===========",zkEntrustSampings.size());
            //对取样信息进行编号
           int splitIndex = sampleNumber.lastIndexOf("-");
           String pre = sampleNumber.substring(0, splitIndex + 1);
           int order = Integer.parseInt(sampleNumber.substring(splitIndex + 1));

            for (ZkEntrustSamping zkEntrustSamping : zkEntrustSampings) {
                String formattedNumber = String.format("%05d", order);
                log.info("=======委托样品批次号：{}===========",formattedNumber);
                String batchSampleNumber = pre+formattedNumber;
                zkEntrustSampingMapper.updateZkEntrustSampingNumber(zkEntrustSamping.getId(),batchSampleNumber);
                order = order +1;
            }
        }
        return AjaxResult.success("批次生成成功");
    }

    /**
     * 修改委托批次管理
     * 
     * @param ukEntrustBatch 委托批次管理
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult updateUkEntrustBatch(UkEntrustBatch ukEntrustBatch)
    {
        //校验委托批次号是否存在
        int  k = ukEntrustBatchMapper.hasOtherTestBatchNumber(ukEntrustBatch.getId(),ukEntrustBatch.getTestBatchNumber());
        if(k>0){
            log.error("试样批号已存在");
            throw new ServiceException("试样批号已存在");
        }
        int i = ukEntrustBatchMapper.updateUkEntrustBatch(ukEntrustBatch);
        if(i>0){
            //委托编号
            String entrustId =  ukEntrustBatch.getEntrustId();
            String sampleNumber =  ukEntrustBatch.getSampleNumber();
            if(!SAMPLE_NUMBER_PATTERN.matcher(sampleNumber).matches()){
                log.error("样品起始编号格式不正确，请检查");
                throw new ServiceException("样品起始编号格式不正确，请检查");
            }
            // 更新委托取样中的层号和批次试样编号
            ZkEntrustSamping query =  new ZkEntrustSamping();
            query.setEntrustId(entrustId);
            query.setSmapingStatus(1);
            PageHelper.orderBy("sampling_time asc");
            List<ZkEntrustSamping> zkEntrustSampings = zkEntrustSampingMapper.selectZkEntrustSampingList(query);
            log.info("=======更新生成委托样品批次号===========");
            log.info("=======样品数量:{}===========",zkEntrustSampings.size());
            //对取样信息进行编号
            int splitIndex = sampleNumber.lastIndexOf("-");
            String pre = sampleNumber.substring(0, splitIndex + 1);
            int order = Integer.parseInt(sampleNumber.substring(splitIndex + 1));

            for (ZkEntrustSamping zkEntrustSamping : zkEntrustSampings) {
                String formattedNumber = String.format("%05d", order);
                log.info("=======委托样品批次号：{}===========",formattedNumber);
                String batchSampleNumber = pre+formattedNumber;
                zkEntrustSampingMapper.updateZkEntrustSampingNumber(zkEntrustSamping.getId(),batchSampleNumber);
                order = order +1;
            }
        }
        return AjaxResult.success("批次修改成功");
    }

    /**
     * 批量删除委托批次管理
     * 
     * @param ids 需要删除的委托批次管理主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult deleteUkEntrustBatchByIds(String[] ids)
    {
        //先重置委托样本中的试样批号
        for (String id : ids) {
            UkEntrustBatchVo entrustBatchVo =  ukEntrustBatchMapper.selectUkEntrustBatchById(id);
            String entrustId = entrustBatchVo.getEntrustId();
            zkEntrustSampingMapper.updateZkEntrustSampingNumberByEntrustId(entrustId,"");
        }
        ukEntrustBatchMapper.deleteUkEntrustBatchByIds(ids);
        return  AjaxResult.success("删除批次信息成功");
    }

    /**
     * 删除委托批次管理信息
     * 
     * @param id 委托批次管理主键
     * @return 结果
     */
    @Override
    public int deleteUkEntrustBatchById(String id)
    {
        return ukEntrustBatchMapper.deleteUkEntrustBatchById(id);
    }

    /**
     * @param ukEntrustBatch 试样类型
     * @return 下一次批量编号信息()
     */
    @Override
    public UkEntrustBatch getNextTestBatchInfo(UkEntrustBatch ukEntrustBatch) {
        UkEntrustBatch returnBatch = new UkEntrustBatch();
        UkEntrustBatch nextBatch = ukEntrustBatchMapper.getNextTestBatchNumber(ukEntrustBatch);

        String typeCode = resolveTypeCode(ukEntrustBatch.getOrderType());
        String currentYY = DateUtils.parseDateToStr("yy", new Date());
        int nextOrder = 1;

        if (nextBatch != null) {
            String lastTestBatchNumber = nextBatch.getTestBatchNumber();
            if (lastTestBatchNumber != null && lastTestBatchNumber.matches("^[SWR]\\d{2}-\\d{3}$")) {
                String lastYY = lastTestBatchNumber.substring(1, 3);
                String lastTypeCode = lastTestBatchNumber.substring(0, 1);
                if (typeCode.equals(lastTypeCode) && currentYY.equals(lastYY)) {
                    nextOrder = Integer.parseInt(lastTestBatchNumber.substring(4)) + 1;
                }
            }
        }

        String formattedOrder = String.format("%03d", nextOrder);
        String testNo = typeCode + currentYY + "-" + formattedOrder;
        returnBatch.setTestBatchNumber(testNo);
        returnBatch.setTestNumber(testNo);
        returnBatch.setSampleNumber(typeCode + currentYY + "-00001");
        return returnBatch;
    }

    private String resolveTypeCode(String orderType) {
        if ("土样".equals(orderType)) {
            return "S";
        }
        if ("岩样".equals(orderType)) {
            return "R";
        }
        return "W";
    }

    @Override
    public List<UkEntrustBatchVo> selectListBySamplingId(String samplingId) {
        return ukEntrustBatchMapper.selectListBySamplingId(samplingId);
    }
}
