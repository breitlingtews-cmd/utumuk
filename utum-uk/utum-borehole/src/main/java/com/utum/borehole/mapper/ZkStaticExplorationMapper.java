package com.utum.borehole.mapper;

import java.util.List;
import com.utum.borehole.domain.ZkStaticExploration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 静探数据Mapper接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Mapper
public interface ZkStaticExplorationMapper{

    /**
     * @Description 插入一个新的探测记录
     * 描述：将一个新的静探探测记录插入到数据库中。这个记录包含必要的钻探数据，如钻孔ID、测试类型等。
     * @param zkStaticExploration 包含要插入数据的探测对象，不应为null。
     * @return 无返回值，但可能会抛出数据库异常。
     * @author gjh
     * @date 2024/4/24
     */
    void insert(ZkStaticExploration zkStaticExploration);

    /**
     * @Description 根据 ID 更新探测记录
     * 描述：根据提供的探测记录ID，更新数据库中对应的记录。此操作将覆盖所有相关字段，除了ID。
     * @param zkStaticExploration 包含更新数据的探测对象，包括应更新的字段及其新值。
     * @return 无返回值，但操作可能会抛出数据库异常，尤其是当指定的ID不存在时。
     * @author gjh
     * @date 2024/4/24
     */
    void update(ZkStaticExploration zkStaticExploration);

    /**
     * @Description  根据钻孔ID获取静探钻孔数据
     * @param boreholeId 钻孔ID
     * @return 返回相应的评定信息或错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    public List<ZkStaticExploration> selectZkStaticExplorationByBoreholeId(String boreholeId);

    /**
     * @Description 删除静探钻孔数据
     * @param id 静探钻孔数据ID
     * @return 返回删除结果
     * @Author gjh
     * @Date 2024/4/24
     */
    public int deleteZkStaticExplorationById(String id);

    boolean existsByTestTypeAndBoreholeId(@Param("testType") String testType, @Param("boreholeId") String boreholeId);
}
