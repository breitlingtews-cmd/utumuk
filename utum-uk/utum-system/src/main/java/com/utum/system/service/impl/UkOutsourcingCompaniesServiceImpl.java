package com.utum.system.service.impl;

import java.util.List;

import com.utum.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.system.mapper.UkOutsourcingCompaniesMapper;
import com.utum.system.domain.UkOutsourcingCompanies;
import com.utum.system.service.IUkOutsourcingCompaniesService;

/**
 * 外包公司信息Service业务层处理
 * 
 * @author huangboran
 * @date 2024-05-09
 */
@Service
@Slf4j
public class UkOutsourcingCompaniesServiceImpl implements IUkOutsourcingCompaniesService 
{
    @Autowired
    private UkOutsourcingCompaniesMapper ukOutsourcingCompaniesMapper;

    /**
     * 查询外包公司信息
     * 
     * @param id 外包公司信息主键
     * @return 外包公司信息
     */
    @Override
    public UkOutsourcingCompanies selectUkOutsourcingCompaniesById(String id)
    {
        return ukOutsourcingCompaniesMapper.selectUkOutsourcingCompaniesById(id);
    }

    /**
     * 查询外包公司信息列表
     * 
     * @param ukOutsourcingCompanies 外包公司信息
     * @return 外包公司信息
     */
    @Override
    public List<UkOutsourcingCompanies> selectUkOutsourcingCompaniesList(UkOutsourcingCompanies ukOutsourcingCompanies)
    {
        return ukOutsourcingCompaniesMapper.selectUkOutsourcingCompaniesList(ukOutsourcingCompanies);
    }

    /**
     * 新增外包公司信息
     * 
     * @param ukOutsourcingCompanies 外包公司信息
     * @return 结果
     */
    @Override
    public int insertUkOutsourcingCompanies(UkOutsourcingCompanies ukOutsourcingCompanies)
    {
        try{
            return ukOutsourcingCompaniesMapper.insertUkOutsourcingCompanies(ukOutsourcingCompanies);
        }catch (Exception e){
            log.error(e.getMessage());
            throw new ServiceException("外包公司信息新增失败");
        }

    }

    /**
     * 修改外包公司信息
     * 
     * @param ukOutsourcingCompanies 外包公司信息
     * @return 结果
     */
    @Override
    public int updateUkOutsourcingCompanies(UkOutsourcingCompanies ukOutsourcingCompanies)
    {
        return ukOutsourcingCompaniesMapper.updateUkOutsourcingCompanies(ukOutsourcingCompanies);
    }

    /**
     * 批量删除外包公司信息
     * 
     * @param ids 需要删除的外包公司信息主键
     * @return 结果
     */
    @Override
    public int deleteUkOutsourcingCompaniesByIds(String[] ids)
    {
        return ukOutsourcingCompaniesMapper.deleteUkOutsourcingCompaniesByIds(ids);
    }

    /**
     * 删除外包公司信息信息
     * 
     * @param id 外包公司信息主键
     * @return 结果
     */
    @Override
    public int deleteUkOutsourcingCompaniesById(String id)
    {
        return ukOutsourcingCompaniesMapper.deleteUkOutsourcingCompaniesById(id);
    }
}
