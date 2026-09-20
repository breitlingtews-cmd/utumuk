package com.utum.system.service.impl;

import java.util.List;

import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.system.mapper.UkFeedbackMapper;
import com.utum.system.domain.UkFeedback;
import com.utum.system.service.IUkFeedbackService;

/**
 * 反馈Service业务层处理
 * 
 * @author huangboran
 * @date 2024-04-28
 */
@Service
@Slf4j
public class UkFeedbackServiceImpl implements IUkFeedbackService 
{
    @Autowired
    private UkFeedbackMapper ukFeedbackMapper;

    /**
     * 查询反馈
     * 
     * @param id 反馈主键
     * @return 反馈
     */
    @Override
    public UkFeedback selectUkFeedbackById(String id)
    {
        return ukFeedbackMapper.selectUkFeedbackById(id);
    }

    /**
     * 查询反馈列表
     * 
     * @param ukFeedback 反馈
     * @return 反馈
     */
    @Override
    public List<UkFeedback> selectUkFeedbackList(UkFeedback ukFeedback)
    {
        return ukFeedbackMapper.selectUkFeedbackList(ukFeedback);
    }

    /**
     * 新增反馈
     * 
     * @param ukFeedback 反馈
     * @return 结果
     */
    @Override
    public int insertUkFeedback(UkFeedback ukFeedback)
    {
        try{
            if(ukFeedback.getUserId()==null){
                ukFeedback.setUserId(SecurityUtils.getUserId());
                ukFeedback.setUsername(SecurityUtils.getLoginUser().getUser().getNickName());
            }
            return ukFeedbackMapper.insertUkFeedback(ukFeedback);
        }catch (Exception e){
            log.error(e.getMessage());
            throw new ServiceException("外包公司信息新增失败");
        }

    }

    /**
     * 修改反馈
     * 
     * @param ukFeedback 反馈
     * @return 结果
     */
    @Override
    public int updateUkFeedback(UkFeedback ukFeedback)
    {
        ukFeedback.setUpdateTime(DateUtils.getnowDate());
        return ukFeedbackMapper.updateUkFeedback(ukFeedback);
    }

    /**
     * 批量删除反馈
     * 
     * @param ids 需要删除的反馈主键
     * @return 结果
     */
    @Override
    public int deleteUkFeedbackByIds(String[] ids)
    {
        return ukFeedbackMapper.deleteUkFeedbackByIds(ids);
    }

    /**
     * 删除反馈信息
     * 
     * @param id 反馈主键
     * @return 结果
     */
    @Override
    public int deleteUkFeedbackById(String id)
    {
        return ukFeedbackMapper.deleteUkFeedbackById(id);
    }
}
