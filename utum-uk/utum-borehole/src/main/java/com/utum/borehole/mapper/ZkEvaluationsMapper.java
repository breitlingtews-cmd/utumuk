package com.utum.borehole.mapper;

import java.util.List;
import com.utum.borehole.domain.ZkEvaluations;
import org.apache.ibatis.annotations.Mapper;

/**
 * 钻孔评定Mapper接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Mapper
public interface ZkEvaluationsMapper {
    /**
     * @Description  根据钻孔ID获取评定信息
     * @param boreholeId 钻孔ID
     * @return 返回相应的评定信息或错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    public ZkEvaluations selectZkEvaluationsByBoreholeId(String boreholeId);

    /**
     * @Description 添加钻孔评定记录
     * @param zkEvaluations 钻孔评定信息
     * @return 返回添加结果
     * @Author gjh
     * @Date 2024/4/24
     */
    public int insertZkEvaluations(ZkEvaluations zkEvaluations);

    /**
     * @Description 更新钻孔评定记录
     * @param zkEvaluations 钻孔评定信息
     * @return 返回更新结果
     * @Author gjh
     * @Date 2024/4/24
     */
    public int updateZkEvaluations(ZkEvaluations zkEvaluations);

    /**
     * @Description 删除钻孔评定记录
     * @param id 钻孔评定记录ID
     * @return 返回删除结果
     * @Author gjh
     * @Date 2024/4/24
     */
    public int deleteZkEvaluationsById(String id);


}
