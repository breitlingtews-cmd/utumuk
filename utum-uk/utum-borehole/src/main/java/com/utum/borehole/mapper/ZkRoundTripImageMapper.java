package com.utum.borehole.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.ZkRoundTrip;
import com.utum.borehole.domain.ZkRoundTripImage;
import com.utum.borehole.domain.dto.ZkRoundTripQuery;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @author : huangboran
 * @date : 2024-12-13-14:32
 * @description : 钻孔回次图片
 **/
@Mapper
public interface ZkRoundTripImageMapper extends BaseMapper<ZkRoundTripImage> {

    @Select("select * from zk_round_trip_image where borehole_id = #{boreholeId} order by id asc")
    List<ZkRoundTripImage> selectZkRoundTripImageList(ZkRoundTripQuery zkRoundTripQuery);

    @Insert("insert into zk_round_trip_image values(#{id},#{boreholeId},#{imageUrl},#{createTime})")
    int saveRoundTripImage(ZkRoundTripImage zkRoundTripImage);

    @Update("update zk_round_trip_image set image_url = #{imageUrl}  where id = #{id}")
    int updateZkRoundTripImage(ZkRoundTripImage zkRoundTripImage);

    @Delete("delete from  zk_round_trip_image where id = #{id}")
    int deleteById(@Param("id") String id);

    @Select("select * from zk_round_trip_image where id = #{id}")
    ZkRoundTripImage getZkRoundTripImageById(@Param("id") String id);
}
