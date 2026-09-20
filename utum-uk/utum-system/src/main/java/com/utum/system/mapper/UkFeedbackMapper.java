package com.utum.system.mapper;

import java.util.List;

import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.common.enums.TimeType;
import com.utum.system.domain.UkFeedback;

/**
 * 反馈Mapper接口
 * 
 * @author huangboran
 * @date 2024-04-28
 */
public interface UkFeedbackMapper 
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
    @IncludeTime(type = TimeType.ALL)
    @UUID
    public int insertUkFeedback(UkFeedback ukFeedback);

    /**
     * 修改反馈
     * 
     * @param ukFeedback 反馈
     * @return 结果
     */
    public int updateUkFeedback(UkFeedback ukFeedback);

    /**
     * 删除反馈
     * 
     * @param id 反馈主键
     * @return 结果
     */
    public int deleteUkFeedbackById(String id);

    /**
     * 批量删除反馈
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkFeedbackByIds(String[] ids);
}
