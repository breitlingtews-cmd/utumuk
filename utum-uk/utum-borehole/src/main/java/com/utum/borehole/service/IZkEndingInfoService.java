package com.utum.borehole.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkEndingInfo;

/**
 * 终孔记录Service接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
public interface IZkEndingInfoService
{
    public ZkEndingInfo findByBoreholeIdSingle(String boreholeId);
    public boolean add(ZkEndingInfo zkEndingInfo);
    public boolean delete(String id);
    public boolean update(ZkEndingInfo zkEndingInfo);
}
