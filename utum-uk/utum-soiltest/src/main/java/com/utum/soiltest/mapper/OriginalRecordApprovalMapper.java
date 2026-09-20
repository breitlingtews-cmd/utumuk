package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.OriginalRecordApproval;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface OriginalRecordApprovalMapper {
    List<OriginalRecordApproval> list(@Param("q") OriginalRecordApproval.Query query, @Param("userId") Long userId,
                                      @Param("allProjects") boolean allProjects,
                                      @Param("reviewerAccess") boolean reviewerAccess);
    OriginalRecordApproval find(String id);
    OriginalRecordApproval lock(String id);
    OriginalRecordApproval findRequest(@Param("userId") Long userId, @Param("requestKey") String requestKey);
    List<OriginalRecordApproval.Item> items(String id);
    List<OriginalRecordApproval.Action> actions(String id);
    List<OriginalRecordApproval> sampleHistory(@Param("projectId") String projectId,
            @Param("businessType") String businessType, @Param("sampleKey") String sampleKey);
    int insert(OriginalRecordApproval value);
    int update(OriginalRecordApproval value);
    int insertItem(OriginalRecordApproval.Item item);
    int insertAction(OriginalRecordApproval.Action action);
    int deleteActions(String id);
    int deleteItems(String id);
    int delete(String id);
    @Select("select id from uk_project where id = #{id} for update")
    String lockProject(String id);
    @Select("select project_name from uk_project where id = #{id}")
    String projectName(String id);
    @Select("select count(*) from uk_project_user where project_id = #{projectId} and user_id = #{userId}")
    int isMember(@Param("projectId") String projectId, @Param("userId") Long userId);
    int isReviewer(@Param("userId") Long userId);
    List<OriginalRecordApproval.Reviewer> reviewerCandidates(@Param("excludeUserId") Long excludeUserId);
    int pendingCount(@Param("projectId") String projectId, @Param("userId") Long userId);
}
