package com.utum.borehole.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkEndingInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 终孔记录Mapper接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Mapper
public interface ZkEndingInfoMapper  {
    /**
     * @Description 根据钻孔ID查询单条终孔记录。
     * @param boreholeId 钻孔的唯一标识ID。
     * @return 如果找到对应ID的终孔记录，则返回ZkEndingInfo实体，否则返回null。
     * @Author gjh
     * @Date 2024/4/23
     */
    ZkEndingInfo findByBoreholeIdSingle(String boreholeId);

    /**
     * @Description 添加新的终孔记录。
     * @param zkEndingInfo 待添加的终孔记录实体。
     * @return 如果添加成功，则返回1；否则返回0。
     * @Author gjh
     * @Date 2024/4/23
     */
    int insert(ZkEndingInfo zkEndingInfo);

    /**
     * @Description 根据ID删除终孔记录。
     * @param id 终孔记录的唯一标识ID。
     * @return 如果删除成功，则返回1；否则返回0。
     * @Author gjh
     * @Date 2024/4/23
     */
    int deleteById(String id);

    /**
     * @Description 更新终孔记录。
     * @param zkEndingInfo 待更新的终孔记录实体。
     * @return 如果更新成功，则返回1；否则返回0。
     * @Author gjh
     * @Date 2024/4/23
     */
    int update(ZkEndingInfo zkEndingInfo);
}
