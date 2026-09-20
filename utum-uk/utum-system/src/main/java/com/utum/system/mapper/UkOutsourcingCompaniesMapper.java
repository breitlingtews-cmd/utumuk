package com.utum.system.mapper;

import java.util.List;

import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.system.domain.UkOutsourcingCompanies;

/**
 * 外包公司信息Mapper接口
 * 
 * @author huangboran
 * @date 2024-05-09
 */
public interface UkOutsourcingCompaniesMapper 
{
    /**
     * 查询外包公司信息
     * 
     * @param id 外包公司信息主键
     * @return 外包公司信息
     */
    public UkOutsourcingCompanies selectUkOutsourcingCompaniesById(String id);

    /**
     * 查询外包公司信息列表
     * 
     * @param ukOutsourcingCompanies 外包公司信息
     * @return 外包公司信息集合
     */
    public List<UkOutsourcingCompanies> selectUkOutsourcingCompaniesList(UkOutsourcingCompanies ukOutsourcingCompanies);

    /**
     * 新增外包公司信息
     * 
     * @param ukOutsourcingCompanies 外包公司信息
     * @return 结果
     */
    @IncludeTime
    @UUID
    public int insertUkOutsourcingCompanies(UkOutsourcingCompanies ukOutsourcingCompanies);

    /**
     * 修改外包公司信息
     * 
     * @param ukOutsourcingCompanies 外包公司信息
     * @return 结果
     */
    public int updateUkOutsourcingCompanies(UkOutsourcingCompanies ukOutsourcingCompanies);

    /**
     * 删除外包公司信息
     * 
     * @param id 外包公司信息主键
     * @return 结果
     */
    public int deleteUkOutsourcingCompaniesById(String id);

    /**
     * 批量删除外包公司信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkOutsourcingCompaniesByIds(String[] ids);
}
