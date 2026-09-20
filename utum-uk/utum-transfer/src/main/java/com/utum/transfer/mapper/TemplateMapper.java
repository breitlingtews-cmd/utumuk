package com.utum.transfer.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;


/**
 * @author: lu
 * @date: 2022/7/12 17:04
 * @description:
 */
@Mapper
@Repository
public interface TemplateMapper {

    String selectSingle(@Param("table")String table,@Param("field")String field,@Param("condition")String condition);

    List<Map<String,Object>> selectMap(@Param("pre") String pre,@Param("fieldList") List<String> fieldList, @Param("conditionF") String conditionF, @Param("conditionW") String conditionW);

//    String selectSingle(@Param("table")List<sss> table,@Param("field")String field,@Param("condition")String condition);


}
