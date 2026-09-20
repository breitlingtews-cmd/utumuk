package com.utum.borehole.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.dto.ZkDesignBatchUpdateDTO;
import com.utum.borehole.domain.vo.Ids;
import com.utum.borehole.domain.vo.ZkDesignAndDescriptionVo;
import com.utum.common.annotation.CustomCoordinate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 钻孔设计Mapper接口
 *
 * @author gjh
 * @date 2024-04-23
 */
@Mapper
public interface ZkDesignMapper extends BaseMapper<ZkDesign> {

    /**
     * @param zkDesign 钻孔设计的查询条件
     * @param orderBy  排序参数
     * @return 返回符合条件的钻孔设计列表
     * @Description 查询所有钻孔设计数据，支持动态条件查询和排序
     * @Author gjh
     * @Date 2024/4/24
     */
    List<ZkDesign> findAll(@Param("zkDesign") ZkDesign zkDesign, @Param("orderBy") String orderBy);

    List<ZkDesign> findAllLikeBoreholeCode(@Param("zkDesign") ZkDesign zkDesign, @Param("orderBy") String orderBy);

    /**
     * @param zkDesign 钻孔设计的查询条件
     * @param orderBy  排序参数
     * @return 返回符合条件的钻孔设计列表（包含终孔时间）
     * @Description 查询所有钻孔设计数据并关联终孔时间，支持动态条件查询和排序
     * @Author system
     * @Date 2025/11/19
     */
    List<ZkDesign> findAllWithEndingTime(@Param("zkDesign") ZkDesign zkDesign, @Param("orderBy") String orderBy);


    /**
     * @param id 钻孔设计的唯一标识
     * @return 若找到相应的钻孔设计则返回其实体，否则返回null
     * @Description 根据钻孔设计ID查询单个钻孔设计实体
     * @Author gjh
     * @Date 2024/4/24
     */
    ZkDesign findById(String id);

    /**
     * @param zkDesign 待插入的钻孔设计实体
     * @return 如果添加成功，则返回1；否则返回0。
     * @Description 插入一条新的钻孔设计记录
     * @Author gjh
     * @Date 2024/4/24
     */

    @CustomCoordinate
    int insert(ZkDesign zkDesign);

    /**
     * @param id 待删除的钻孔设计的唯一标识
     * @return 如果删除成功，则返回1；否则返回0。
     * @Description 根据ID删除钻孔设计记录
     * @Author gjh
     * @Date 2024/4/24
     */
    int deleteById(Long id);

    /**
     * @param zkDesign 钻孔设计的更新信息
     * @return 如果更新成功，则返回1；否则返回0。
     * @Description 更新钻孔设计
     * @Author gjh
     * @Date 2024/4/24
     */
    @CustomCoordinate
    int update(ZkDesign zkDesign);


    void insertMultiple(List<ZkDesign> designList);

    int countByProjectIdAndBoreholeCode(@Param("belongProjectId") String belongProjectId, @Param("boreholeCode") String boreholeCode);

    /**
     * 根据给定的几何位置和半径查询钻孔设计。
     *
     * @param params 包含必要参数的 Map，如 paramForPostGis（几何文本），radius（搜索半径）和可选的 belongProjectId。
     * @return 匹配条件的钻孔设计列表。
     */
    List<ZkDesign> selectBoreholeWithGeometry(Map<String, Object> params);


    /**
     * 根据多边形参数和项目ID查询钻孔设计。
     *
     * @param params 包含 'polygonParam' 和 'belongProjectId' 的 Map 参数。
     * @return 匹配的钻孔设计列表。
     */
    List<ZkDesign> selectDrillHolesWithinPolygon(Map<String, Object> params);

    List<ZkDesign> selectDrillHolesWithGeom(ZkDesign zkDesign);

    List<ZkDesign> selectDrillHolesWithGeom4326(ZkDesign zkDesign);

    List<String> getWorkPoints(String belongProjectId);

    List<ZkDesignAndDescriptionVo> boreHoleAndDescriptionByIds(ArrayList<String> ids);

    List<ZkStratumDescription> selectByBoreholeId(@Param("id") String id);

    int batchUpdate(ZkDesignBatchUpdateDTO batchUpdateDTO);
}