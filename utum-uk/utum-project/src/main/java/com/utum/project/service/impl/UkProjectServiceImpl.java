package com.utum.project.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;

import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.ExtraAttributeValue;
import com.utum.common.core.domain.TreeSelect;
import com.utum.common.core.domain.entity.SysDept;
import com.utum.common.core.domain.entity.SysRole;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.utils.PageUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.project.domain.bo.UkProjectAddBo;
import com.utum.project.domain.bo.UkProjectMemberAddBo;
import com.utum.project.domain.bo.UkProjectQueryBo;
import com.utum.project.domain.vo.UkProjectVo;
import com.utum.project.mapper.UkProjectUserMapper;
import com.utum.system.mapper.SysDeptMapper;
import com.utum.system.mapper.SysRoleMapper;
import com.utum.system.mapper.SysUserMapper;
import com.utum.common.core.domain.entity.SysRole;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.system.mapper.SysRoleMapper;
import com.utum.system.mapper.SysUserMapper;
import com.utum.system.service.ISysDeptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.utum.project.mapper.UkProjectMapper;
import com.utum.project.service.IUkProjectService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 项目Service业务层处理
 * 
 * @author huangboran
 * @date 2024-04-24
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UkProjectServiceImpl implements IUkProjectService 
{

    private final UkProjectMapper ukProjectMapper;
    private final UkProjectUserMapper ukProjectUserMapper;

    private final SysDeptMapper sysDeptMapper;
    private final ISysDeptService sysDeptService;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserMapper sysUserMapper;


    /**
     * 查询项目
     * 
     * @param id 项目主键
     * @return 项目
     */
    @Override
    public UkProjectVo selectUkProjectById(String id)
    {
        return ukProjectMapper.selectUkProjectById(id);

    }


    @Override
    public HashMap<String,Object> selectUkProjectAndExtById(String id)
    {
        HashMap<String,Object> result = ukProjectMapper.selectUkProjectAndExtById(id);
        
        // 将下划线命名转为驼峰命名
        HashMap<String,Object> camelCaseResult = new HashMap<>();
        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String camelKey = toCamelCase(entry.getKey());
            camelCaseResult.put(camelKey, entry.getValue());
        }
        
        System.out.println(camelCaseResult);
        return camelCaseResult;
    }

    /**
     * 将字符串从下划线格式转为驼峰格式
     * @param underscoreStr 下划线格式的字符串
     * @return 驼峰格式的字符串
     */
    private String toCamelCase(String underscoreStr) {
        if (underscoreStr == null || underscoreStr.isEmpty()) {
            return underscoreStr;
        }
        
        // 如果不包含下划线，直接返回原字符串
        if (!underscoreStr.contains("_")) {
            return underscoreStr;
        }
        
        StringBuilder sb = new StringBuilder();
        boolean nextUpperCase = false;
        
        for (int i = 0; i < underscoreStr.length(); i++) {
            char c = underscoreStr.charAt(i);
            
            if (c == '_') {
                nextUpperCase = true;
            } else {
                if (nextUpperCase) {
                    sb.append(Character.toUpperCase(c));
                    nextUpperCase = false;
                } else {
                    sb.append(c);
                }
            }
        }
        
        return sb.toString();
    }

    /**
     * 查询项目列表
     * 
     * @param ukProject 项目
     *
     * @return 项目
     */
    @Override
    public List<UkProjectVo> selectUkProjectList(UkProjectQueryBo ukProject)
    {
        ukProject.setProjectNameFuzzy(buildOrderedFuzzyPattern(ukProject.getProjectNameFuzzy()));

        // 是否企业项目查询（获取用户所在部门及以下的项目）
        if(ukProject.getCoProjectQuery()!=null&&ukProject.getCoProjectQuery()){
            List<Long> flattenedIds = new ArrayList<>();
//            SysDept sysDept = new SysDept();
//            sysDept.setDeptId(SecurityUtils.getDeptId());
//            List<SysDept> subDepts = sysDeptMapper.selectDeptList(sysDept);
//            List<TreeSelect> treeSelects = sysDeptService.buildDeptTreeSelect(subDepts);
//            handleDept(treeSelects,flattenedIds);

            List<SysDept> subDepts = sysDeptMapper.selectChildrenDeptById(SecurityUtils.getDeptId());
            handleDept(subDepts,flattenedIds);

            flattenedIds.add(SecurityUtils.getDeptId());
            log.info("=====部门数组扁平化：{}=====",flattenedIds);
            //flattenedIds 转Long[]
//            Long[] subDeptIds = flattenedIds.toArray(new Long[0]);

            // flattenedIds转 1，2，3字符串
            String joinedIds = flattenedIds.stream()
                    .map(String::valueOf) // 将 Long 转换为 String
                    .collect(Collectors.joining(",")); // 使用逗号连接所有元素

            ukProject.setSubDeptIds(joinedIds);
            PageUtils.startPage();
            return ukProjectMapper.selectUkCoProjectList(ukProject);
        } else {
            PageUtils.startPage();
            return ukProjectMapper.selectUkProjectList(ukProject);
        }

    }

    private String buildOrderedFuzzyPattern(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }

        StringBuilder pattern = new StringBuilder("%");
        keyword.codePoints()
                .filter(codePoint -> !Character.isWhitespace(codePoint) && !Character.isSpaceChar(codePoint))
                .forEach(codePoint -> {
                    if (codePoint == '%' || codePoint == '_' || codePoint == '\\') {
                        pattern.append('\\');
                    }
                    pattern.appendCodePoint(codePoint).append('%');
                });
        return pattern.length() == 1 ? null : pattern.toString();
    }


    /**
     *
     * <p>描述: 递归扁平化处理</p>
     * @author huangboran
     * @date 2024-05-10 10:30:14
     * @param treeSelects 部门树
     * @param flattenedIds 扁平化数组
     * @return void
     **/
    private void handleDeptTreeSelect(List<TreeSelect> treeSelects, List<Long> flattenedIds) {
                for (TreeSelect subDept : treeSelects) {
            flattenedIds.add(subDept.getId());
            List<TreeSelect> children = subDept.getChildren();
            if (children != null && !children.isEmpty()) {
                handleDeptTreeSelect(children,flattenedIds);
            }
        }
    }

    /**
     *
     * <p>描述: 递归扁平化处理</p>
     * @author huangboran
     * @date 2024-05-10 10:30:14
     * @param treeSelects 部门树
     * @param flattenedIds 扁平化数组
     * @return void
     **/
    private void handleDept(List<SysDept> treeSelects, List<Long> flattenedIds) {
        for (SysDept subDept : treeSelects) {
            flattenedIds.add(subDept.getDeptId());
            List<SysDept> children = subDept.getChildren();
            if (children != null && !children.isEmpty()) {
                handleDept(children,flattenedIds);
            }
        }
    }

    /**
     *
     * <p>描述: 递归扁平化处理</p>
     * @author huangboran
     * @date 2024-05-10 10:15:25
     * @param subDepts 部门列表
     * @param flattenedIds  扁平化数组
     * @return void
     **/
//    private void handleDept(List<SysDept> subDepts, List<Long> flattenedIds) {
//        for (SysDept subDept : subDepts) {
//            flattenedIds.add(subDept.getDeptId());
//            List<SysDept> children = subDept.getChildren();
//            if (children != null && !children.isEmpty()) {
//                handleDept(children,flattenedIds);
//            }
//        }
//    }

    /**
     * 新增项目
     * 
     * @param ukProject 项目
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public long insertUkProject(UkProjectAddBo ukProject)
    {
        validateSpecialtyOrSiteLeader(ukProject);
        //项目部门及项目负责人信息
        ukProject.setProjectLeader(SecurityUtils.getUserId());
        ukProject.setBelongDeptId(SecurityUtils.getDeptId());
        ukProject.setProjectConfig(ukProject.getProjectConfig()!=null?ukProject.getProjectConfig():"{\"singlePointMultiPoint\": true, \"isIterationRecordingRequired\": true, \"isStandardLayerStronglyAssociated\": false}");
        //项目
        long l = ukProjectMapper.insertUkProject(ukProject);

        // 当前用户ID
        Long currentUserId = SecurityUtils.getUserId();

        //负责人相关用户补充为项目成员
        addProjectMemberIfAbsent(ukProject.getId(), currentUserId);
        addProjectMemberIfAbsent(ukProject.getId(), ukProject.getFirstLeader());
        addProjectMemberIfAbsent(ukProject.getId(), ukProject.getSecondLeader());
        addProjectMemberIfAbsent(ukProject.getId(), ukProject.getChecker());
        addProjectMemberIfAbsent(ukProject.getId(), ukProject.getSpecialtyLeader());
        addProjectMemberIfAbsent(ukProject.getId(), ukProject.getSiteLeader());


        // 查询defaultMembers角色的用户并添加为项目成员（排除当前用户、第一负责人、第二负责人、检查人）
        try {
            SysRole defaultRole = sysRoleMapper.checkRoleKeyUnique("defaultMembers");
            if (defaultRole != null) {
                // 创建查询条件
                SysUser queryUser = new SysUser();
                queryUser.setRoleId(defaultRole.getRoleId());
                // 查询该角色下的所有用户
                List<SysUser> defaultMembers = sysUserMapper.selectAllocatedListForInnerUser(queryUser);
                if (defaultMembers != null && !defaultMembers.isEmpty()) {
                    for (SysUser member : defaultMembers) {
                        addProjectMemberIfAbsent(ukProject.getId(), member.getUserId());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("添加默认项目成员失败: {}", e.getMessage());
        }



        return l;
    }

    /**
     * 修改项目
     * 
     * @param ukProjectAddBo 项目
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult updateUkProject(UkProjectAddBo ukProjectAddBo)
    {
        if (ukProjectAddBo.isSpecialtyLeaderPresent() || ukProjectAddBo.isSiteLeaderPresent()) {
            validateSpecialtyOrSiteLeader(ukProjectAddBo);
        }
        ukProjectAddBo.setProjectConfig(ukProjectAddBo.getProjectConfig()!=null?ukProjectAddBo.getProjectConfig():"{\"singlePointMultiPoint\": true, \"isIterationRecordingRequired\": true, \"isStandardLayerStronglyAssociated\": false}");

        //分项名称
        if(ukProjectAddBo.getExtraParams()!=null&&ukProjectAddBo.getExtraParams().containsKey("contractItem")&&ukProjectAddBo.getExtraParams().get("contractItem")!=null){
            //检测分项名称是否重复
            // 查询是否包含多个合同编号
            UkProjectQueryBo queryBo = new UkProjectQueryBo();
            queryBo.setProjectCode(ukProjectAddBo.getProjectCode());
            List<UkProjectVo> ukProjectVos = ukProjectMapper.selectUkProjectListNoExtraField(queryBo);
            String contractItem = ukProjectAddBo.getExtraParams().get("contractItem").toString();
            int duplicateCount = 0;
            if(!ukProjectVos.isEmpty()){
                for (UkProjectVo ukProjectVo : ukProjectVos) {
                    String dataId = ukProjectVo.getId();
                    String sql = "select a.*,b.name as attributeName  from uk_project_extra_value a left join uk_project_extra_attribute b on a.attribute_id = b.id  where a.data_id =  '"+dataId+"'";
                    List<ExtraAttributeValue> values = ukProjectMapper.selectExtraAttributeValues(sql);
                    for (ExtraAttributeValue value : values) {
                        if(value.getAttributeName().equals("contractItem")){
                            if(value.getDataValue().equals(contractItem)){
                                duplicateCount++;
                            }
                        }
                    }
                }
                if(duplicateCount > 1){
                    return AjaxResult.error("合同分项名称重复");
                }
            }
        }
        long update = ukProjectMapper.updateUkProject(ukProjectAddBo);
        addProjectMemberIfAbsent(ukProjectAddBo.getId(), ukProjectAddBo.getFirstLeader());
        addProjectMemberIfAbsent(ukProjectAddBo.getId(), ukProjectAddBo.getSecondLeader());
        addProjectMemberIfAbsent(ukProjectAddBo.getId(), ukProjectAddBo.getChecker());
        addProjectMemberIfAbsent(ukProjectAddBo.getId(), ukProjectAddBo.getSpecialtyLeader());
        addProjectMemberIfAbsent(ukProjectAddBo.getId(), ukProjectAddBo.getSiteLeader());
        return AjaxResult.success();

    }

    private void validateSpecialtyOrSiteLeader(UkProjectAddBo ukProjectAddBo) {
        if (ukProjectAddBo.getSpecialtyLeader() == null && ukProjectAddBo.getSiteLeader() == null) {
            throw new RuntimeException("专业负责人和现场负责人不能同时为空");
        }
    }

    private void addProjectMemberIfAbsent(String projectId, Long userId) {
        if (projectId == null || userId == null) {
            return;
        }
        if (ukProjectUserMapper.checkUserInProject(projectId, userId) > 0) {
            return;
        }
        UkProjectMemberAddBo memberBo = new UkProjectMemberAddBo();
        memberBo.setProjectId(projectId);
        memberBo.setUserId(userId);
        ukProjectUserMapper.insertUkProjectUser(memberBo);
    }

    /**
     * 批量删除项目
     * 
     * @param ids 需要删除的项目主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUkProjectByIds(String[] ids) {
        // 如果是超级管理员(拥有admin角色),直接允许删除
        if (SecurityUtils.hasRole("admin")) {
            return ukProjectMapper.deleteUkProjectByIds(ids);
        }
        
        // 非超级管理员需要检查是否为项目创建人
        for (String id : ids) {
            UkProjectVo project = ukProjectMapper.selectUkProjectById(id);
            if (project == null) {
                throw new RuntimeException("项目不存在");
            }
            // 判断当前用户是否为项目创建人
            if (!project.getProjectLeader().equals(SecurityUtils.getUserId())) {
                throw new RuntimeException("您不是项目创建人，无权删除该项目");
            }
        }
        return ukProjectMapper.deleteUkProjectByIds(ids);
    }

    /**
     * 删除项目信息
     * 
     * @param id 项目主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUkProjectById(String id) {
        // 如果是超级管理员(拥有admin角色),直接允许删除
        if (SecurityUtils.hasRole("admin")) {
            return ukProjectMapper.deleteUkProjectById(id);
        }
        
        UkProjectVo project = ukProjectMapper.selectUkProjectById(id);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        // 判断当前用户是否为项目创建人
        if (!project.getProjectLeader().equals(SecurityUtils.getUserId())) {
            throw new RuntimeException("您不是项目创建人，无权删除该项目");
        }
        return ukProjectMapper.deleteUkProjectById(id);
    }



    /**
     *
     * <p>描述: 部门树树扁平化</p>
     * @author huangboran
     * @date 2024-04-25 17:59:37
     * @param sysDept
       flattenedIds
     * @return void
     **/
    private static void flattenDeptIds(SysDept sysDept, List<Long> flattenedIds) {
        flattenedIds.add(sysDept.getDeptId()); // 添加当前节点的 id
        for (SysDept child : sysDept.getChildren()) {
            flattenDeptIds(child, flattenedIds); // 递归处理子节点
        }
    }

    /**@Description: 查询我的项目以及部门内的项目
     * @author cq
     * @date 2024/6/28
     */
    @Override
    public List<UkProjectVo> listMyAndCoProject(UkProjectQueryBo ukProjectQueryBo) {
        List<Long> flattenedIds = new ArrayList<>();

        List<SysDept> subDepts = sysDeptMapper.selectChildrenDeptById(SecurityUtils.getDeptId());
        handleDept(subDepts,flattenedIds);

        flattenedIds.add(SecurityUtils.getDeptId());
        log.info("=====部门数组扁平化：{}=====",flattenedIds);
        //flattenedIds 转Long[]
//            Long[] subDeptIds = flattenedIds.toArray(new Long[0]);

        // flattenedIds转 1，2，3字符串
        String joinedIds = flattenedIds.stream()
                .map(String::valueOf) // 将 Long 转换为 String
                .collect(Collectors.joining(",")); // 使用逗号连接所有元素

        ukProjectQueryBo.setSubDeptIds(joinedIds);
        PageUtils.startPage();
        return ukProjectMapper.selectCombinedUkProjectList(ukProjectQueryBo);
    }
}
