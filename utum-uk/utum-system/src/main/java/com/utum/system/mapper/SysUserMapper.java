package com.utum.system.mapper;

import java.util.List;

import com.utum.common.annotation.ExtraField;
import com.utum.common.enums.ExtraType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.utum.common.core.domain.entity.SysUser;
import org.apache.ibatis.annotations.Update;

/**
 * 用户表 数据层
 * 
 * @author utum
 */
@Mapper
public interface SysUserMapper
{
    /**
     * 根据条件分页查询用户列表
     * 
     * @param sysUser 用户信息
     * @return 用户信息集合信息
     */
    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.QUERY)
    public List<SysUser> selectUserList(SysUser sysUser);

    /**
     * 根据条件分页查询已配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.QUERY)
    public List<SysUser> selectAllocatedList(SysUser user);


    /**
     * 获取已分配角色的用户选项（内部使用 带@ExtraField注解的为直接返回前端）
     * @param user 获取已分配角色的用户选项
     * @return
     */
    public List<SysUser> selectAllocatedListForInnerUser(SysUser user);


    /**
     * 根据条件分页查询未分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.QUERY)
    public List<SysUser> selectUnallocatedList(SysUser user);

    /**
     * 通过用户名查询用户
     * 
     * @param userName 用户名
     * @return 用户对象信息
     */
//    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.QUERY)
    public SysUser selectUserByUserName(String userName);

    public SysUser selectUserByPhone(String phonenumber);

    /**
     * 通过用户ID查询用户
     * 
     * @param userId 用户ID
     * @return 用户对象信息
     */
//    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.QUERY)
    public SysUser selectUserById(Long userId);

    /**
     * 新增用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.INSERT)
    public int insertUser(SysUser user);

    /**
     * 修改用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @ExtraField(table = "sys_user",primaryKey = "userId",extraType = ExtraType.UPDATE)
    public int updateUser(SysUser user);

    /**
     * 修改用户头像
     * 
     * @param userName 用户名
     * @param avatar 头像地址
     * @return 结果
     */
    public int updateUserAvatar(@Param("userName") String userName, @Param("avatar") String avatar);

    /**
     * 重置用户密码
     * 
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    public int resetUserPwd(@Param("userName") String userName, @Param("password") String password);

    /**
     * 通过用户ID删除用户
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteUserById(Long userId);

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    public int deleteUserByIds(Long[] userIds);

    /**
     * 校验用户名称是否唯一
     * 
     * @param userName 用户名称
     * @return 结果
     */
    public SysUser checkUserNameUnique(String userName);

    /**
     * 校验手机号码是否唯一
     *
     * @param phonenumber 手机号码
     * @return 结果
     */
    public SysUser checkPhoneUnique(String phonenumber);

    /**
     * 校验email是否唯一
     *
     * @param email 用户邮箱
     * @return 结果
     */
    public SysUser checkEmailUnique(String email);

    /***
     *
     * <p>描述:  根据用户名或者用户名查询用户信息</p>
     * @author huangboran
     * @date 2024-06-02 16:57:22
     * @param username
     * @return com.utum.common.core.domain.entity.SysUser
     **/
    public SysUser selectUserByPhoneOrUserName(String username);

    /**
     * <p> 根据企业微信用户名查询系统用户</p>
     *
     * @param userId 微信企业用户id
     * @return SysUser
     */
    public SysUser selectUserByCropWeixnUserId(String userId);

    /**
     * 按角色键查询所有已绑定企业微信的用户 cropUserId 列表
     * @param roleKey 角色键，如 tester/verification/checker/authorize/approve
     */
    public List<String> selectCropUserIdsByRoleKey(@Param("roleKey") String roleKey);

    /**
     * 解除微信绑定
     * @param userId 系统用户id
     */
    @Update("update sys_user set crop_user_id = null where user_id = #{userId} and del_flag = '0'")
    public void unbindCropWechat(@Param("userId") Long userId);

    /**
     * 绑定企业微信
     * @param bind
     */
    @Update("update sys_user set crop_user_id = #{cropUserId} where user_id = #{userId} and del_flag = '0'")
    public void bindCropWechat(SysUser bind);

    /**
     * 根据手机号和昵称查询用户
     * @param phonenumber 手机号
     * @param nickName 昵称
     * @return 用户对象
     */
    public SysUser selectUserByPhoneAndNickName(@Param("phonenumber") String phonenumber, @Param("nickName") String nickName);

    /**
     * 更新用户电子签名
     * @param userId 用户ID
     * @param userSign 电子签名路径
     * @return 结果
     */
    @Update("update sys_user set user_sign = #{userSign} where user_id = #{userId} and del_flag = '0'")
    public int updateUserSign(@Param("userId") Long userId, @Param("userSign") String userSign);
}
