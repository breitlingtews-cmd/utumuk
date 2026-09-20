package com.utum.project.service.impl;

import java.util.ArrayList;
import java.util.List;

import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.project.domain.bo.UkProjectMemberAddBo;
import com.utum.project.domain.bo.UkProjectMemberBatchAddBo;
import com.utum.project.domain.bo.UkProjectMemberBo;
import com.utum.project.domain.bo.UserSearchBo;
import com.utum.project.domain.vo.UkProjectMemberVo;
import com.utum.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.project.mapper.UkProjectUserMapper;
import com.utum.project.domain.UkProjectUser;
import com.utum.project.service.IUkProjectUserService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 项目成员Service业务层处理
 * 
 * @author huangboran
 * @date 2024-04-24
 */
@Service
@RequiredArgsConstructor
public class UkProjectUserServiceImpl implements IUkProjectUserService 
{

    private final UkProjectUserMapper ukProjectUserMapper;
    private final SysUserMapper sysUserMapper;

    /**
     * 查询项目成员
     * 
     * @param id 项目成员主键
     * @return 项目成员
     */
    @Override
    public UkProjectMemberVo selectUkProjectUserById(String id)
    {
        return ukProjectUserMapper.selectUkProjectUserById(id);
    }

    /**
     * 查询项目成员列表
     * 
     * @param ukProjectUser 项目成员
     * @return 项目成员
     */
    @Override
    public List<UkProjectMemberVo> selectUkProjectUserList(UkProjectMemberBo ukProjectUser)
    {
        return ukProjectUserMapper.selectUkProjectUserList(ukProjectUser);
    }

    /**
     * 新增项目成员
     * 
     * @param ukProjectUser 项目成员
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUkProjectUser(UkProjectMemberAddBo ukProjectUser)
    {

        UkProjectMemberBo ukProjectMemberBo = new UkProjectMemberBo();
        ukProjectMemberBo.setProjectId(ukProjectUser.getProjectId());
        ukProjectMemberBo.setUserId(ukProjectUser.getUserId());


        List<UkProjectMemberVo> ukProjectMemberVos = ukProjectUserMapper.selectUkProjectUserList(ukProjectMemberBo);
        if(ukProjectMemberVos!=null&&ukProjectMemberVos.size()>0){
            throw new ServiceException("用户已在项目中");
        }

        return ukProjectUserMapper.insertUkProjectUser(ukProjectUser);
    }

    /**
     * 修改项目成员
     * 
     * @param ukProjectUser 项目成员
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUkProjectUser(UkProjectMemberAddBo ukProjectUser)
    {
        return ukProjectUserMapper.updateUkProjectUser(ukProjectUser);
    }

    /**
     * 批量删除项目成员
     * 
     * @param ids 需要删除的项目成员主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUkProjectUserByIds(String[] ids)
    {
        for (String id : ids) {
            UkProjectMemberVo ukProjectUser = ukProjectUserMapper.selectUkProjectUserById(id);
            // 如何删除的当前项目用户
            if(!ukProjectUser.getUserId().equals(SecurityUtils.getUserId())){
                ukProjectUserMapper.deleteUkProjectUserById(id);
            }
        }
        return 1;
    }

    /**
     * 删除项目成员信息
     * 
     * @param id 项目成员主键
     * @return 结果
     */
    @Override
    public int deleteUkProjectUserById(String id)
    {
        return ukProjectUserMapper.deleteUkProjectUserById(id);
    }


    /**
     * <p>描述: 查询项目所在部门及以下的人员</p>
     * @return java.util.List<com.utum.project.domain.vo.UkProjectMemberVo>
     * @author huangboran
     * @date 2024-04-26 16:29:26
     **/
    @Override
    public List<UkProjectMemberVo> selectUkProjectDeptMemberList(UserSearchBo userSearchBo) {
        // 查询所有用户
//        Long deptID= SecurityUtils.getDeptId();
//        userSearchBo.setDeptId(deptID);
        if(userSearchBo.getSearchText()==null){
            return new ArrayList<>() ;
        }
        return ukProjectUserMapper.selectUkProjectDeptMemberList(userSearchBo);
    }


    /**
     * <p>描述: 查询系统使用用户</p>
     * @param userSearchBo
     * @return java.util.List<com.utum.project.domain.vo.UkProjectMemberVo>
     * @author huangboran
     * @date 2024-08-30 16:29:26
     **/
    @Override
    public List<UkProjectMemberVo> selectAllUserList(UserSearchBo userSearchBo) {
        return ukProjectUserMapper.selectAllUserList(userSearchBo);
    }

    /***
     *
     * <p>描述: 批量增加项目成员</p>
     * @author huangboran
     * @date 2024-05-13 13:46:11
     * @param ukProjectMemberAddBo  参数
     * @return int 是否成功
     **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult insertUkProjectUserBatch(UkProjectMemberBatchAddBo ukProjectMemberAddBo) {

       String userIds = ukProjectMemberAddBo.getUserIds();
       int length = 0;
       int olen = 0;

        if(userIds!=null){
            String [] userIdsArray = userIds.split(",");
            length = userIdsArray.length;
            olen = length;
            for (String userId : userIdsArray) {
                UkProjectMemberBo ukProjectMemberBo = new UkProjectMemberBo();
                ukProjectMemberBo.setProjectId(ukProjectMemberAddBo.getProjectId());
                ukProjectMemberBo.setUserId(Long.valueOf(userId));
                List<UkProjectMemberVo> ukProjectMemberVos = ukProjectUserMapper.selectUkProjectUserList(ukProjectMemberBo);
                if(ukProjectMemberVos!=null&&ukProjectMemberVos.size()>0){
                    length--;
                    continue;
                }
                UkProjectMemberAddBo add = new UkProjectMemberAddBo();
                add.setUserId(Long.valueOf(userId));
                add.setProjectId(ukProjectMemberAddBo.getProjectId());
                ukProjectUserMapper.insertUkProjectUser(add);
            }
        }
        return AjaxResult.success("成功添加"+length+"个成员,当前选择的"+(olen-length)+"个成员已在项目中");
    }
}
