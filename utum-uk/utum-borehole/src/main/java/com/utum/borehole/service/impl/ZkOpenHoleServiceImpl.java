package com.utum.borehole.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.dto.ZkOpenHoleQuery;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.device.domain.UkDrillingRig;
import com.utum.device.mapper.UkDrillingRigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkOpenHoleMapper;
import com.utum.borehole.domain.ZkOpenHole;
import com.utum.borehole.service.IZkOpenHoleService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 钻孔开孔Service业务层处理
 *
 * @author cq
 * @date 2024-04-22
 */
@Service
@RequiredArgsConstructor
public class ZkOpenHoleServiceImpl extends ServiceImpl<ZkOpenHoleMapper, ZkOpenHole> implements IZkOpenHoleService {

    private final ZkOpenHoleMapper zkOpenHoleMapper;

    private final UkDrillingRigMapper ukDrillingRigMapper;

    private final ZkDesignMapper zkDesignMapper;

    /**
     * 查询钻孔开孔列表
     *
     * @param zkOpenHoleQuery 钻孔开孔
     * @return 钻孔开孔
     */
    @Override
    public List<ZkOpenHole> selectZkOpenHoleList(ZkOpenHoleQuery zkOpenHoleQuery) {
        return zkOpenHoleMapper.selectZkOpenHoleList(zkOpenHoleQuery);
    }

    /**
     * @param zkOpenHole 开孔信息
     * @return 影响行数
     * @Description: 新增开孔信息 查询钻机相关信息填入进去
     * @author cq
     * @date 2024/4/26
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveOpenHole(ZkOpenHole zkOpenHole) {
        UkDrillingRig ukDrillingRig = ukDrillingRigMapper.selectUkDrillingRigById(zkOpenHole.getRigId());
        zkOpenHole.setRigCode(ukDrillingRig.getDrillingRigCode());
        zkOpenHole.setRigCaptain(ukDrillingRig.getDrillingRigCaptain());
        if(zkOpenHole.getCreateTime() == null){
            zkOpenHole.setCreateTime(LocalDateTime.now());
        }
        int insert = zkOpenHoleMapper.insert(zkOpenHole);
        // 设置钻孔状态为1 进行中
        ZkDesign zkDesign = zkDesignMapper.selectById(zkOpenHole.getBoreholeId());
        zkDesign.setBoreStatus(1);
//        int update = zkDesignMapper.updateById(zkDesign);
        int update = zkDesignMapper.update(zkDesign);
        return (insert > 0 && update > 0) ? insert : 0;
    }

}
