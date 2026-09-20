package com.utum.framework.mapper;

import com.utum.common.core.domain.ExtraAttribute;
import com.utum.common.core.domain.ExtraAttributeValue;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @创建时间 : 2024/4/25-11:33
 * @作者 : huangboran
 * @类描述 : 扩展表操作
 **/
@Mapper
public interface ProjectDataScopeMapper {


    /**
     * 查询项目是否有成员
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return
     */
    @Select("select count(*) from uk_project_user where project_id = #{projectId} and user_id = #{userId}")
    int projectHasMember(@Param("projectId") String projectId,@Param("userId") Long userId);
}
