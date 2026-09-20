package com.utum.project.mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.utum.common.annotation.ExtraField;
import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.common.core.domain.ExtraAttributeValue;
import com.utum.common.enums.ExtraType;
import com.utum.common.enums.TimeType;
import com.utum.project.domain.UkProject;
import com.utum.project.domain.bo.UkProjectAddBo;
import com.utum.project.domain.bo.UkProjectQueryBo;
import com.utum.project.domain.vo.UkProjectVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 项目Mapper接口
 * 
 * @author huangboran
 * @date 2024-04-24
 */
@Mapper
public interface UkProjectMapper 
{
    /**
     * 查询项目
     * 
     * @param id 项目主键
     * @return 项目
     */
    public UkProjectVo selectUkProjectById(String id);

    @ExtraField(table = "uk_project",extraType = ExtraType.QUERY)
    HashMap<String, Object> selectUkProjectAndExtById(String id);
    /**
     * 查询项目列表
     * 
     * @param ukProject 项目
     * @return 项目集合
     */
    @ExtraField(table = "uk_project",extraType = ExtraType.QUERY)
    public List<UkProjectVo> selectUkProjectList(UkProjectQueryBo ukProject);


    /**
     * 查询项目列表
     *
     * @param ukProject 项目
     * @return 项目集合
     */
    public List<UkProjectVo> selectUkProjectListNoExtraField(UkProjectQueryBo ukProject);

    /**
     * 新增项目
     * 
     * @param ukProject 项目
     * @return 结果
     */
    @ExtraField(table = "uk_project",extraType = ExtraType.INSERT)
    @IncludeTime(type = TimeType.ALL)
    @UUID
    public long insertUkProject(UkProjectAddBo ukProject);

    /**
     * 修改项目
     * 
     * @param ukProject 项目
     * @return 结果
     */
    @ExtraField(table = "uk_project",extraType = ExtraType.UPDATE)
    @IncludeTime(type = TimeType.UPDATETIME)
    public long updateUkProject(UkProjectAddBo ukProject);

    /**
     * 删除项目
     * 
     * @param id 项目主键
     * @return 结果
     */
    public int deleteUkProjectById(String id);

    /**
     * 批量删除项目
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    @ExtraField(table = "uk_project",extraType = ExtraType.DELETE)
    public int deleteUkProjectByIds(String[] ids);

    /**
     *
     * <p>描述: 查询部门及下属项目</p>
     * @author huangboran
     * @date 2024-04-26 10:09:30
     * @param ukProject
     * @return java.util.List<com.utum.project.domain.UkProject>
     **/
    @ExtraField(table = "uk_project",extraType = ExtraType.QUERY)
    public List<UkProjectVo> selectUkCoProjectList(UkProjectQueryBo ukProject);

    @ExtraField(table = "uk_project",extraType = ExtraType.QUERY)
    public List<UkProjectVo> selectCombinedUkProjectList(UkProjectQueryBo ukProject);

    @Select("${sql}")
    List<ExtraAttributeValue> selectExtraAttributeValues(String sql);


}
