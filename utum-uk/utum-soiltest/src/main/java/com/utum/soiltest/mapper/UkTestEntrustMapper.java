package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.UkTestEntrust;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.ArrayList;
import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 * 
 * @author huangboran
 * @date 2024-06-13
 */
@Mapper
public interface UkTestEntrustMapper 
{
    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    public UkTestEntrust selectUkTestEntrustById(String id);

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param ukTestEntrust 【请填写功能名称】
     * @return 【请填写功能名称】集合
     */
    public List<UkTestEntrust> selectUkTestEntrustList(UkTestEntrust ukTestEntrust);

    /**
     * 新增【请填写功能名称】
     * 
     * @param ukTestEntrust 【请填写功能名称】
     * @return 结果
     */
    public int insertUkTestEntrust(UkTestEntrust ukTestEntrust);

    /**
     * 修改【请填写功能名称】
     * 
     * @param ukTestEntrust 【请填写功能名称】
     * @return 结果
     */
    public int updateUkTestEntrust(UkTestEntrust ukTestEntrust);

    /**
     * 删除【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteUkTestEntrustById(String id);

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkTestEntrustByIds(ArrayList<String> ids);

    @Select("select max(config_resource) from sys_config where config_key = #{key}")
    String getSysConfig(@Param("key") String key);
}
