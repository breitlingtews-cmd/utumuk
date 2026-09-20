package com.utum.transfer.mapper;

import com.utum.transfer.domain.BoreholeFieldLogBean;
import com.utum.transfer.domain.BoreholeFieldRecordBean;
import com.utum.transfer.domain.vo.JasperBoreHoleInfo;
import com.utum.transfer.domain.vo.JasperDrillingRigInfo;
import com.utum.transfer.domain.vo.JasperProjectVo;
import com.utum.transfer.domain.vo.JasperUserSign;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author : huangboran
 * @date : 2024-11-08-10:19
 * @description : 自定义报表数据源
 **/
@Mapper
@Repository
public interface JasperDataMapper {

    @Select("select a.project_name as projectName,a.project_code as projectCode,b.nick_name as professionalLeader,b.user_sign as professionalLeaderSign,c.nick_name as checker,c.user_sign as checkerSign from uk_project a left join sys_user b on a.project_leader = b.user_id left join sys_user c on a.checker = c.user_id where a.id=#{projectId}")
    JasperProjectVo getProjectInfo(@Param("projectId") String projectId);

    @Select("select nick_name as nickName,user_sign as sign from sys_user where user_id = #{userId}")
    JasperUserSign getUserSign(@Param("userId") Long userId);

    @Select("select borehole_code as boreholeCode,orifice_elevation as orificeElevation,hole_diameter as holeDiameter,bore_depth as boreDepth,coordinate_e as coordinateE,coordinate_n as coordinateN from zk_design where id = #{boreholeId}")
    JasperBoreHoleInfo getBoreholeCode(@Param("boreholeId") String boreholeId);

    @Select("select to_char(create_time, 'YYYY.MM.DD') as openHoleTime,rig_captain as drillCaptain from zk_open_hole where borehole_id = #{boreholeId}")
    JasperBoreHoleInfo getopenHoleTime(@Param("boreholeId") String boreholeId);

    @Select("select to_char(zk_ending_info.ending_time, 'YYYY.MM.DD') as endHoleTime from zk_ending_info where borehole_id = #{boreholeId}")
    JasperBoreHoleInfo getEndHoleTime(@Param("boreholeId") String boreholeId);

    @Select("select first_water_level as firstWaterLevel, stable_water_level as stableWaterLevel, to_char(stable_water_time, 'YYYY.MM.DD') as stableWaterTime " +
            "from zk_water_level " +
            "where borehole_id = #{boreholeId} " +
            "order by coalesce(update_time, create_time) desc nulls last, stable_water_time desc nulls last, first_water_time desc nulls last " +
            "limit 1")
    JasperBoreHoleInfo getBoreholeWaterLevel(@Param("boreholeId") String boreholeId);

    @Select("select zk_stratum_description.stratum_code AS stratumCode,\n" +
            "            zk_stratum_description.stratum_top_depth AS stratumTopDepth, zk_stratum_description.stratum_bottom_depth AS stratumBottomDepth,\n" +
            "            zk_stratum_description.geological_origin AS geologicalOrigin,\n" +
            "        zk_stratum_description.geological_era AS geologicalAge,\n" +
            "            zk_stratum_description.recovery_ratio AS recoveryRatio,\n" +
            "            zk_stratum_description.stratum_name AS stratumName,\n" +
            "            CONCAT_WS(',', NULLIF(TRIM(zk_stratum_description.stratum_color), ''), NULLIF(TRIM(zk_stratum_description.stratum_status), ''), NULLIF(TRIM(zk_stratum_description.stratum_humidity), ''), NULLIF(TRIM(zk_stratum_description.description), '')) AS fullDescription,\n" +
            "            zk_sampling.sampling_code AS samplingCode,\n" +
            "            CASE\n" +
            "                WHEN zk_sampling.top_depth IS NOT NULL\n" +
            "                    AND zk_sampling.bottom_depth IS NOT NULL THEN\n" +
            "                    CONCAT ( zk_sampling.top_depth, '-', zk_sampling.bottom_depth ) ELSE NULL \n" +
            "                END AS samplingDepth\n" +
            "        FROM zk_stratum_description\n" +
            "        LEFT JOIN zk_sampling ON zk_sampling.bottom_depth > zk_stratum_description.stratum_top_depth \n" +
            "        AND zk_sampling.bottom_depth < zk_stratum_description.stratum_bottom_depth \n" +
            "        AND zk_sampling.borehole_id = zk_stratum_description.borehole_id\n" +
            "        WHERE zk_stratum_description.borehole_id = #{boreholeId}")
    List<BoreholeFieldLogBean> selectSampling(@Param("userId") Long userId, @Param("boreholeId") String boreholeId, @Param("projectId") String projectId);

    @Select("        SELECT\n" +
            "        zk_stratum_description.stratum_code AS stratumCode,\n" +
            "        zk_stratum_description.stratum_top_depth AS stratumTopDepth, zk_stratum_description.stratum_bottom_depth AS stratumBottomDepth,\n" +
            "        zk_stratum_description.geological_origin AS geologicalOrigin,\n" +
            "        zk_stratum_description.geological_era AS geologicalAge,\n" +
            "        zk_stratum_description.recovery_ratio AS recoveryRatio,\n" +
            "        zk_stratum_description.stratum_name AS stratumName,\n" +
            "        CONCAT_WS(',', NULLIF(TRIM(zk_stratum_description.stratum_color), ''), NULLIF(TRIM(zk_stratum_description.stratum_status), ''), NULLIF(TRIM(zk_stratum_description.stratum_humidity), ''), NULLIF(TRIM(zk_stratum_description.description), '')) AS fullDescription,\n" +
            "        zk_insitu_test.test_type AS c14,\n" +
            "        CASE\n" +
            "        WHEN zk_insitu_test.bottom_depth IS NOT NULL\n" +
            "        AND zk_insitu_test.top_depth IS NOT NULL\n" +
            "        AND zk_insitu_test.test_type LIKE'%标贯%' THEN\n" +
            "        CASE\n" +
            "        WHEN zk_insitu_test.bottom_depth - zk_insitu_test.top_depth > 0.3 THEN\n" +
            "        CONCAT ( ROUND( zk_insitu_test.bottom_depth - 0.3, 2 ), '-', zk_insitu_test.bottom_depth ) ELSE CONCAT ( zk_insitu_test.top_depth, '-', zk_insitu_test.bottom_depth )\n" +
            "        END ELSE NULL\n" +
            "        END AS testDepth,\n" +
            "        zk_insitu_test.total_blow_count AS totalBlowCount\n" +
            "        FROM\n" +
            "        zk_stratum_description\n" +
            "        LEFT JOIN zk_insitu_test ON zk_insitu_test.bottom_depth > zk_stratum_description.stratum_top_depth\n" +
            "        AND zk_insitu_test.bottom_depth < zk_stratum_description.stratum_bottom_depth\n" +
            "        AND zk_insitu_test.borehole_id = zk_stratum_description.borehole_id\n" +
            "        AND zk_insitu_test.test_type LIKE'%标贯%' \n" +
            "        WHERE zk_stratum_description.borehole_id = #{boreholeId}")
    List<BoreholeFieldLogBean> selectInitTest(@Param("userId") Long userId, @Param("boreholeId") String boreholeId, @Param("projectId") String projectId);

    @Select("select a.drilling_rig_type as drillingRigType,CONCAT(a.drilling_rig_height, ' m') as drillingRigHeight  from uk_drilling_rig a inner join zk_open_hole b on a.id = b.rig_id and b.borehole_id = #{boreholeId} ")
    JasperDrillingRigInfo getDrillingRigInfo(@Param("boreholeId") String boreholeId);


    @Select("SELECT row_number() OVER () as roundTripNumber,\n" +
            "        round_trip_type as roundTripType,\n" +
            "\t\t\t\tCONCAT(zk_round_trip.start_depth, '-', zk_round_trip.ending_depth) as roundTripDepth,\n" +
            "\t\t\t\tdrilling_tool_type as drillingToolType ,\n" +
            "\t\t\t\tdrilling_tool_diameter as drillingToolDiameter,\n" +
            "\t\t\t\tdrilling_tool_length as drillingToolLength,\n" +
            "\t\t\t\tdrill_pipe_length as drillPipeLength,\n" +
            "\t\t\t\tdrill_piper_remain_length as drillPiperRemainLength,\n" +
            "\t\t\t\t(zk_round_trip.ending_depth - zk_round_trip.start_depth) as startEndingDepth,\n" +
            "\t\t\t\tdrilling_description AS drillingDescription\n" +
            "from  zk_round_trip where borehole_id = #{boreholeId}")
    List<BoreholeFieldRecordBean> selectRoundTrip(@Param("boreholeId") String boreholeId);


    @Select("select zk_stratum_description_adjustment.stratum_code AS stratumCode,\n" +
            "            zk_stratum_description_adjustment.stratum_top_depth AS stratumTopDepth, zk_stratum_description_adjustment.stratum_bottom_depth AS stratumBottomDepth,\n" +
            "            zk_stratum_description_adjustment.geological_origin AS geologicalOrigin,\n" +
            "        zk_stratum_description_adjustment.geological_era AS geologicalAge,\n" +
            "            zk_stratum_description_adjustment.recovery_ratio AS recoveryRatio,\n" +
            "            zk_stratum_description_adjustment.stratum_name AS stratumName,\n" +
            "            CONCAT_WS(',', NULLIF(TRIM(zk_stratum_description_adjustment.stratum_color), ''), NULLIF(TRIM(zk_stratum_description_adjustment.stratum_status), ''), NULLIF(TRIM(zk_stratum_description_adjustment.stratum_humidity), ''), NULLIF(TRIM(zk_stratum_description_adjustment.description), '')) AS fullDescription,\n" +
            "            zk_sampling.sampling_code AS samplingCode,\n" +
            "            CASE\n" +
            "                WHEN zk_sampling.top_depth IS NOT NULL\n" +
            "                    AND zk_sampling.bottom_depth IS NOT NULL THEN\n" +
            "                    CONCAT ( zk_sampling.top_depth, '-', zk_sampling.bottom_depth ) ELSE NULL \n" +
            "                END AS samplingDepth\n" +
            "        FROM zk_stratum_description_adjustment\n" +
            "        LEFT JOIN zk_sampling ON zk_sampling.bottom_depth > zk_stratum_description_adjustment.stratum_top_depth \n" +
            "        AND zk_sampling.bottom_depth < zk_stratum_description_adjustment.stratum_bottom_depth \n" +
            "        AND zk_sampling.borehole_id = zk_stratum_description_adjustment.borehole_id\n" +
            "        WHERE zk_stratum_description_adjustment.borehole_id = #{boreholeId} and (zk_stratum_description_adjustment.is_merged is null or zk_stratum_description_adjustment.is_merged = 0 )")
    List<BoreholeFieldLogBean> selectAdjustmentSampling(@Param("userId") Long userId, @Param("boreholeId") String boreholeId, @Param("projectId") String projectId);


    @Select("        SELECT\n" +
            "        zk_stratum_description_adjustment.stratum_code AS stratumCode,\n" +
            "        zk_stratum_description_adjustment.stratum_top_depth AS stratumTopDepth, zk_stratum_description_adjustment.stratum_bottom_depth AS stratumBottomDepth,\n" +
            "        zk_stratum_description_adjustment.geological_origin AS geologicalOrigin,\n" +
            "        zk_stratum_description_adjustment.geological_era AS geologicalAge,\n" +
            "        zk_stratum_description_adjustment.recovery_ratio AS recoveryRatio,\n" +
            "        zk_stratum_description_adjustment.stratum_name AS stratumName,\n" +
            "        CONCAT_WS(',', NULLIF(TRIM(zk_stratum_description_adjustment.stratum_color), ''), NULLIF(TRIM(zk_stratum_description_adjustment.stratum_status), ''), NULLIF(TRIM(zk_stratum_description_adjustment.stratum_humidity), ''), NULLIF(TRIM(zk_stratum_description_adjustment.description), '')) AS fullDescription,\n" +
            "        zk_insitu_test.test_type AS c14,\n" +
            "        CASE\n" +
            "        WHEN zk_insitu_test.bottom_depth IS NOT NULL\n" +
            "        AND zk_insitu_test.top_depth IS NOT NULL\n" +
            "        AND zk_insitu_test.test_type LIKE'%标贯%' THEN\n" +
            "        CASE\n" +
            "        WHEN zk_insitu_test.bottom_depth - zk_insitu_test.top_depth > 0.3 THEN\n" +
            "        CONCAT ( ROUND( zk_insitu_test.bottom_depth - 0.3, 2 ), '-', zk_insitu_test.bottom_depth ) ELSE CONCAT ( zk_insitu_test.top_depth, '-', zk_insitu_test.bottom_depth )\n" +
            "        END ELSE NULL\n" +
            "        END AS testDepth,\n" +
            "        zk_insitu_test.total_blow_count AS totalBlowCount\n" +
            "        FROM\n" +
            "        zk_stratum_description_adjustment\n" +
            "        LEFT JOIN zk_insitu_test ON zk_insitu_test.bottom_depth > zk_stratum_description_adjustment.stratum_top_depth\n" +
            "        AND zk_insitu_test.bottom_depth < zk_stratum_description_adjustment.stratum_bottom_depth\n" +
            "        AND zk_insitu_test.borehole_id = zk_stratum_description_adjustment.borehole_id\n" +
            "        AND zk_insitu_test.test_type LIKE'%标贯%' \n" +
            "        WHERE zk_stratum_description_adjustment.borehole_id = #{boreholeId} and (zk_stratum_description_adjustment.is_merged is null or zk_stratum_description_adjustment.is_merged = 0 )")
    List<BoreholeFieldLogBean> selectAdjustmentInitTest(@Param("userId") Long userId, @Param("boreholeId") String boreholeId, @Param("projectId") String projectId);


    @Select("select count(*) from zk_stratum_description_adjustment where  borehole_id = #{boreholeId} and (is_merged is null or is_merged = 0 )")
    Integer hasAdjustMentStratumDescription(@Param("boreholeId") String boreholeId);

    @Select("select max(config_resource) from sys_config where config_key = #{key}")
    String getSysConfig(@Param("key") String key);

    @Select("select to_char(create_time, 'YYYY.MM.DD') as measureTime, altitude,mileage,coordinate_e as coordinateE,coordinate_n as coordinateN from zk_measure where borehole_id = #{boreholeId}")
    JasperBoreHoleInfo getBoreholeMeasure(@Param("boreholeId")String boreholeId);

    @Select("select to_char(create_time, 'YYYY.MM.DD') as measureTime, altitude,mileage,coordinate_e as coordinateE,coordinate_n as coordinateN from zk_measure_retest where borehole_id = #{boreholeId}")
    JasperBoreHoleInfo getBoreholeMeasureRetest(@Param("boreholeId")String boreholeId);


}
