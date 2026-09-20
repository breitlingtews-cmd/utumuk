package com.utum.system.service;

import java.util.List;
import com.utum.system.domain.UkOutsourcingCompanies;

/**
 * 外包公司信息Service接口
 * 
 * @author huangboran
 * @date 2024-05-09
 */
public interface IUkOutsourcingCompaniesService 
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
    public int insertUkOutsourcingCompanies(UkOutsourcingCompanies ukOutsourcingCompanies);

    /**
     * 修改外包公司信息
     * 
     * @param ukOutsourcingCompanies 外包公司信息
     * @return 结果
     */
    public int updateUkOutsourcingCompanies(UkOutsourcingCompanies ukOutsourcingCompanies);

    /**
     * 批量删除外包公司信息
     * 
     * @param ids 需要删除的外包公司信息主键集合
     * @return 结果
     */
    public int deleteUkOutsourcingCompaniesByIds(String[] ids);

    /**
     * 删除外包公司信息信息
     * 
     * @param id 外包公司信息主键
     * @return 结果
     */
    public int deleteUkOutsourcingCompaniesById(String id);
}
