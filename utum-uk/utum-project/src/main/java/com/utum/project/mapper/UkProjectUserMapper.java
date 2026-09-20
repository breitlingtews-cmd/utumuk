package com.utum.project.mapper;

import java.util.List;

import com.utum.common.annotation.ExtraField;
import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.common.enums.ExtraType;
import com.utum.common.enums.TimeType;
import com.utum.project.domain.UkProjectUser;
import com.utum.project.domain.bo.UkProjectMemberAddBo;
import com.utum.project.domain.bo.UkProjectMemberBo;
import com.utum.project.domain.bo.UserSearchBo;
import com.utum.project.domain.vo.UkProjectMemberVo;
import org.apache.ibatis.annotations.Param;

/**
 * 项目成员Mapper接口
 * 
 * @author huangboran
 * @date 2024-04-24
 */
public interface UkProjectUserMapper 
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
     * @param ukProjectUser 项目成员
     * @return 项目成员集合
     */
    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.QUERY)
    public List<UkProjectMemberVo> selectUkProjectUserList(UkProjectMemberBo ukProjectUser);

    /**
     * 新增项目成员
     * 
     * @param ukProjectUser 项目成员
     * @return 结果
     */
    @IncludeTime(type = TimeType.ALL)
    @UUID
    public int insertUkProjectUser(UkProjectMemberAddBo ukProjectUser);

    /**
     * 修改项目成员
     * 
     * @param ukProjectUser 项目成员
     * @return 结果
     */
    @IncludeTime(type = TimeType.UPDATETIME)
    public int updateUkProjectUser(UkProjectMemberAddBo ukProjectUser);

    /**
     * 删除项目成员
     * 
     * @param id 项目成员主键
     * @return 结果
     */
    public int deleteUkProjectUserById(String id);

    /**
     * 批量删除项目成员
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkProjectUserByIds(String[] ids);

    /**
     * 查询项目部门及以下成员
     * @param userSearchBo
     * @return
     */
    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.QUERY)
    public List<UkProjectMemberVo> selectUkProjectDeptMemberList(UserSearchBo userSearchBo);


    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.QUERY)
    public List<UkProjectMemberVo> selectAllUserList(UserSearchBo userSearchBo);

    /**
     * 检查用户是否已是项目成员
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return 数量(0表示不存在，>0表示存在)
     */
    public int checkUserInProject(@Param("projectId") String projectId, @Param("userId") Long userId);
}
