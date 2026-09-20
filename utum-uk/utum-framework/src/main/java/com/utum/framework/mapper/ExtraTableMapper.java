package com.utum.framework.mapper;

import com.utum.common.core.domain.ExtraAttribute;
import com.utum.common.core.domain.ExtraAttributeValue;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.HashMap;
import java.util.List;

/**
 * @创建时间 : 2024/4/25-11:33
 * @作者 : huangboran
 * @类描述 : 扩展表操作
 **/
@Mapper
public interface ExtraTableMapper {

    @Select("${sql}")
    List<ExtraAttribute> selectExtraTableAttrbutes(String sql);

    @Insert("${sql}")
    void insertExtraTableAttrbuteValues(String sql);

    @Insert("${sql}")
    void updateExtraTableAttrbuteValues(String sql);

    @Delete("${sql}")
    void deleteExtraTableAttrbuteValues(String deletesql);

    @Select("${sql}")
    List<ExtraAttributeValue> selectExtraAttributeValues(String sql);

    @Select("${sql}")
    int selectExtraAttributeValueCount(String sqlQuery);
}
