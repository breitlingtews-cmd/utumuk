package com.utum.project.service;

import java.util.List;

import com.utum.common.annotation.ExtraField;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.ExtraType;
import com.utum.project.domain.UkProjectUser;
import com.utum.project.domain.bo.UkProjectMemberAddBo;
import com.utum.project.domain.bo.UkProjectMemberBatchAddBo;
import com.utum.project.domain.bo.UkProjectMemberBo;
import com.utum.project.domain.bo.UserSearchBo;
import com.utum.project.domain.vo.UkProjectMemberVo;

/**
 * 项目成员Service接口
 * 
 * @author huangboran
 * @date 2024-04-24
 */
public interface IUkProjectUserService 
{
    /**
     * 查询项目成员
     * 
     * @param id 项目成员主键
     * @return 项目成员
     */
    public UkProjectMemberVo selectUkProjectUserById(String id);

    /**
     * 查询项目成员列表
     * 
     * @param ukProjectMemberBo 项目成员
     * @return 项目成员集合
     */
    public List<UkProjectMemberVo> selectUkProjectUserList(UkProjectMemberBo ukProjectMemberBo);

    /**
     * 新增项目成员
     * 
     * @param ukProjectUser 项目成员
     * @return 结果
     */
    public int insertUkProjectUser(UkProjectMemberAddBo ukProjectUser);

    /**
     * 修改项目成员
     * 
     * @param ukProjectUser 项目成员
     * @return 结果
     */
    public int updateUkProjectUser(UkProjectMemberAddBo ukProjectUser);

    /**
     * 批量删除项目成员
     * 
     * @param ids 需要删除的项目成员主键集合
     * @return 结果
     */
    public int deleteUkProjectUserByIds(String[] ids);

    /**
     * 删除项目成员信息
     * 
     * @param id 项目成员主键
     * @return 结果
     */
    public int deleteUkProjectUserById(String id);

    /**
     *
     * <p>描述: 查询项目所在部门及以下的人员</p>
     * @author huangboran
     * @date 2024-04-26 16:29:26
     * @param userSearchBo
     * @return java.util.List<com.utum.project.domain.vo.UkProjectMemberVo>
     **/
    public List<UkProjectMemberVo> selectUkProjectDeptMemberList(UserSearchBo userSearchBo);


    /**
     *
     * <p>描述: 查询系统使用用户</p>
     * @author huangboran
     * @date 2024-08-30 16:29:26
     * @param userSearchBo
     * @return java.util.List<com.utum.project.domain.vo.UkProjectMemberVo>
     **/
    public List<UkProjectMemberVo> selectAllUserList(UserSearchBo userSearchBo);


    /***
     *
     * <p>描述: 批量增加项目成员</p>
     * @author huangboran
     * @date 2024-05-13 13:46:11
     * @param ukProjectMemberAddBo  参数
     * @return int 是否成功
     **/
    public AjaxResult insertUkProjectUserBatch(UkProjectMemberBatchAddBo ukProjectMemberAddBo);
}
