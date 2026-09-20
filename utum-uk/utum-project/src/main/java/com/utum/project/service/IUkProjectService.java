package com.utum.project.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.utum.common.core.domain.AjaxResult;
import com.utum.project.domain.UkProject;
import com.utum.project.domain.bo.UkProjectAddBo;
import com.utum.project.domain.bo.UkProjectQueryBo;
import com.utum.project.domain.vo.UkProjectVo;

/**
 * 项目Service接口
 * 
 * @author huangboran
 * @date 2024-04-24
 */
public interface IUkProjectService 
{
    /**
     * 查询项目
     * 
     * @param id 项目主键
     * @return 项目
     */
    public UkProjectVo selectUkProjectById(String id);

    HashMap<String,Object> selectUkProjectAndExtById(String id);

    /**
     * 查询项目列表
     * 
     * @param ukProjectQueryBo 项目
     * @return 项目集合
     */
    public List<UkProjectVo> selectUkProjectList(UkProjectQueryBo ukProjectQueryBo);

    /**
     * 新增项目
     * 
     * @param ukProject 项目
     * @return 结果
     */
    public long insertUkProject(UkProjectAddBo ukProject);

    /**
     * 修改项目
     * 
     * @param ukProjectAddBo 项目
     * @return 结果
     */
    public AjaxResult updateUkProject(UkProjectAddBo ukProjectAddBo);

    /**
     * 批量删除项目
     * 
     * @param ids 需要删除的项目主键集合
     * @return 结果
     */
    public int deleteUkProjectByIds(String[] ids);

    /**
     * 删除项目信息
     * 
     * @param id 项目主键
     * @return 结果
     */
    public int deleteUkProjectById(String id);


    List<UkProjectVo> listMyAndCoProject(UkProjectQueryBo ukProjectQueryBo);
}
