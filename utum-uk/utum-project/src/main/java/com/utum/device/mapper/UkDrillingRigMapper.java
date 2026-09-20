package com.utum.device.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.common.enums.TimeType;
import com.utum.device.domain.UkDrillingRig;
import com.utum.device.domain.bo.UkDrillingRigBo;
import com.utum.device.domain.bo.UkDrillingRigQueryBo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 钻机Mapper接口
 *
 * @author huangboran
 * @date 2024-04-26
 */
@Mapper
public interface UkDrillingRigMapper extends BaseMapper<UkDrillingRig> {
    /**
     * 查询钻机
     *
     * @param id 钻机主键
     * @return 钻机
     */
    public UkDrillingRig selectUkDrillingRigById(String id);

    /**
     * 查询钻机列表
     *
     * @param ukDrillingRig 钻机
     * @return 钻机集合
     */
    public List<UkDrillingRig> selectUkDrillingRigList(UkDrillingRigQueryBo ukDrillingRig);

    /**
     * 新增钻机
     *
     * @param ukDrillingRig 钻机
     * @return 结果
     */
    @IncludeTime(type = TimeType.ALL)
    @UUID
    public int insertUkDrillingRig(UkDrillingRigBo ukDrillingRig);

    /**
     * 新增钻机
     *
     * @param ukDrillingRig 钻机
     * @return 结果
     */
    @IncludeTime(type = TimeType.ALL)
    public int insertUkDrillingRigEntity(UkDrillingRig ukDrillingRig);


    /**
     * 修改钻机
     *
     * @param ukDrillingRig 钻机
     * @return 结果
     */
    @IncludeTime(type = TimeType.UPDATETIME)
    public int updateUkDrillingRig(UkDrillingRigBo ukDrillingRig);

    /**
     * 删除钻机
     *
     * @param id 钻机主键
     * @return 结果
     */
    public int deleteUkDrillingRigById(String id);

    /**
     * 批量删除钻机
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkDrillingRigByIds(String[] ids);

    public int deleteUkDrillingRigByGroupId(String id);

    List<UkDrillingRig> findAllLikeDrillingRigCode(@Param("ukDrillingRig") UkDrillingRig ukDrillingRig, @Param("orderBy") String orderBy);
}
