package com.utum.device.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.common.enums.TimeType;
import com.utum.device.domain.UkDrillingRigGroup;
import com.utum.device.domain.bo.UkDrillingRigGroupBo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 钻机班组Mapper接口
 * 
 * @author huangboran
 * @date 2024-04-26
 */
@Mapper
public interface UkDrillingRigGroupMapper extends BaseMapper<UkDrillingRigGroup>
{
    /**
     * 查询钻机班组
     * 
     * @param id 钻机班组主键
     * @return 钻机班组
     */
    public UkDrillingRigGroup selectUkDrillingRigGroupById(String id);

    /**
     * 查询钻机班组列表
     * 
     * @param ukDrillingRigGroup 钻机班组
     * @return 钻机班组集合
     */
    public List<UkDrillingRigGroup> selectUkDrillingRigGroupList(UkDrillingRigGroup ukDrillingRigGroup);

    /**
     * 新增钻机班组
     * 
     * @param ukDrillingRigGroup 钻机班组
     * @return 结果
     */
    @IncludeTime(type = TimeType.ALL)
    @UUID
    public int insertUkDrillingRigGroup(UkDrillingRigGroupBo ukDrillingRigGroup);

    @IncludeTime(type = TimeType.ALL)
    @UUID
    public int insertUkDrillingRigGroupEntity(UkDrillingRigGroup ukDrillingRigGroup);

    /**
     * 修改钻机班组
     * 
     * @param ukDrillingRigGroup 钻机班组
     * @return 结果
     */
    @IncludeTime(type = TimeType.UPDATETIME)
    public int updateUkDrillingRigGroup(UkDrillingRigGroupBo ukDrillingRigGroup);

    /**
     * 删除钻机班组
     * 
     * @param id 钻机班组主键
     * @return 结果
     */
    public int deleteUkDrillingRigGroupById(String id);

    /**
     * 批量删除钻机班组
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkDrillingRigGroupByIds(String[] ids);
}
