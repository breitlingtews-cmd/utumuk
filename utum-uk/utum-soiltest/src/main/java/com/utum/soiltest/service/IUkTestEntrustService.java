package com.utum.soiltest.service;

import com.utum.soiltest.domain.UkTestEntrust;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * 【请填写功能名称】Service接口
 * 
 * @author huangboran
 * @date 2024-06-13
 */
public interface IUkTestEntrustService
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
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键集合
     * @return 结果
     */
    public int deleteUkTestEntrustByIds(ArrayList<String> ids);

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteUkTestEntrustById(String id);

    HashMap<String, Object> getSampingByEntrustId(String entrustId, String projectId, String type);

    void downEntrustExcel(UkTestEntrust ukTestEntrust, HttpServletResponse response) throws IOException;

    /**
     * 根据委托计算获取取样和送样时间
     * @param entrustId 委托id
     * @return 取样和送样时间
     */
    public HashMap<String, Object> getSampingEntrustDateInfo(String entrustId);

    /**
     * 下载土工试验项目表
     * @param ukTestEntrust 委托信息
     * @param response excel
     */
    void downEntrustTestExcel(UkTestEntrust ukTestEntrust, HttpServletResponse response);


    /**
     * 导出岩样原始记录表
     * @param ukTestEntrust
     * @param response
     */
    void downRockRecordExcel(UkTestEntrust ukTestEntrust, HttpServletResponse response) throws IOException;
}
