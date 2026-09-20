package com.utum.borehole.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkEndingInfoMapper;
import com.utum.borehole.domain.ZkEndingInfo;
import com.utum.borehole.service.IZkEndingInfoService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 终孔记录Service业务层处理
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Service
public class ZkEndingInfoServiceImpl implements IZkEndingInfoService
{
    @Autowired
    private ZkEndingInfoMapper zkEndingInfoMapper;

    @Autowired
    private ZkDesignMapper zkDesignMapper;

    /**
     * @Description 根据钻孔ID查询单条终孔记录。
     * @param boreholeId 钻孔的唯一标识ID。
     * @return 如果找到对应ID的终孔记录，则返回ZkEndingInfo实体，否则返回null。
     * @Author gjh
     * @Date 2024/4/23
     */
    @Override
    public ZkEndingInfo findByBoreholeIdSingle(String boreholeId) {
        return zkEndingInfoMapper.findByBoreholeIdSingle(boreholeId);
    }

    /**
     * @Description 添加一条新的终孔记录。
     * @param zkEndingInfo 需要添加到数据库的终孔记录实体。
     * @return 若添加成功，则返回true，否则返回false。
     * @Author gjh
     * @Date 2024/4/23
     */
    @Override
    @Transactional
    public boolean add(ZkEndingInfo zkEndingInfo) {
        ZkDesign zkDesign=zkDesignMapper.findById(zkEndingInfo.getBoreholeId());
        ZkEndingInfo zkEndingInfoTest=zkEndingInfoMapper.findByBoreholeIdSingle(zkEndingInfo.getBoreholeId());
        if (zkEndingInfoTest==null){
            zkDesign.setBoreStatus(3);
            zkDesignMapper.update(zkDesign);
            if (zkEndingInfo.getId()==null){
                zkEndingInfo.setId(IdUtils.fastSimpleUUID());
            }
            return zkEndingInfoMapper.insert(zkEndingInfo) > 0;
        }else {
            return false;
        }
    }

    /**
     * @Description 根据ID删除终孔记录。
     * @param id 终孔记录的唯一标识ID。
     * @return 若删除成功，则返回true，否则返回false。
     * @Author gjh
     * @Date 2024/4/23
     */
    @Override
    @Transactional
    public boolean delete(String id) {
        return zkEndingInfoMapper.deleteById(id) > 0;
    }

    /**
     * @Description 更新终孔记录。
     * @param zkEndingInfo 需要更新的终孔记录实体。
     * @return 若更新成功，则返回true，否则返回false。
     * @Author gjh
     * @Date 2024/4/23
     */
    @Override
    @Transactional
    public boolean update(ZkEndingInfo zkEndingInfo) {
        return zkEndingInfoMapper.update(zkEndingInfo) > 0;
    }
}
