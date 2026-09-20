package com.utum.system.service;

import java.util.List;
import com.utum.system.domain.UkFeedback;

/**
 * 反馈Service接口
 * 
 * @author huangboran
 * @date 2024-04-28
 */
public interface IUkFeedbackService 
{
    /**
     * 查询反馈
     * 
     * @param id 反馈主键
     * @return 反馈
     */
    public UkFeedback selectUkFeedbackById(String id);

    /**
     * 查询反馈列表
     * 
     * @param ukFeedback 反馈
     * @return 反馈集合
     */
    public List<UkFeedback> selectUkFeedbackList(UkFeedback ukFeedback);

    /**
     * 新增反馈
     * 
     * @param ukFeedback 反馈
     * @return 结果
     */
    public int insertUkFeedback(UkFeedback ukFeedback);

    /**
     * 修改反馈
     * 
     * @param ukFeedback 反馈
     * @return 结果
     */
    public int updateUkFeedback(UkFeedback ukFeedback);

    /**
     * 批量删除反馈
     * 
     * @param ids 需要删除的反馈主键集合
     * @return 结果
     */
    public int deleteUkFeedbackByIds(String[] ids);

    /**
     * 删除反馈信息
     * 
     * @param id 反馈主键
     * @return 结果
     */
    public int deleteUkFeedbackById(String id);
}
