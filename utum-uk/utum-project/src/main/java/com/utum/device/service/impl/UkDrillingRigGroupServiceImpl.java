package com.utum.device.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.device.domain.bo.UkDrillingRigGroupBo;
import com.utum.device.mapper.UkDrillingRigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.device.mapper.UkDrillingRigGroupMapper;
import com.utum.device.domain.UkDrillingRigGroup;
import com.utum.device.service.IUkDrillingRigGroupService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 钻机班组Service业务层处理
 *
 * @author huangboran
 * @date 2024-04-26
 */
@Service
@RequiredArgsConstructor
public class UkDrillingRigGroupServiceImpl extends ServiceImpl<UkDrillingRigGroupMapper, UkDrillingRigGroup> implements IUkDrillingRigGroupService {

    private final UkDrillingRigGroupMapper ukDrillingRigGroupMapper;

    private final UkDrillingRigMapper ukDrillingRigMapper;

    /**
     * 查询钻机班组
     *
     * @param id 钻机班组主键
     * @return 钻机班组
     */
    @Override
    public UkDrillingRigGroup selectUkDrillingRigGroupById(String id) {
        return ukDrillingRigGroupMapper.selectUkDrillingRigGroupById(id);
    }

    /**
     * 查询钻机班组列表
     *
     * @param ukDrillingRigGroup 钻机班组
     * @return 钻机班组
     */
    @Override
    public List<UkDrillingRigGroup> selectUkDrillingRigGroupList(UkDrillingRigGroup ukDrillingRigGroup) {
        return ukDrillingRigGroupMapper.selectUkDrillingRigGroupList(ukDrillingRigGroup);
    }

    /**
     * 新增钻机班组
     *
     * @param ukDrillingRigGroup 钻机班组
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUkDrillingRigGroup(UkDrillingRigGroupBo ukDrillingRigGroup) {
        return ukDrillingRigGroupMapper.insertUkDrillingRigGroup(ukDrillingRigGroup);
    }

    /**
     * 修改钻机班组
     *
     * @param ukDrillingRigGroup 钻机班组
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUkDrillingRigGroup(UkDrillingRigGroupBo ukDrillingRigGroup) {
        return ukDrillingRigGroupMapper.updateUkDrillingRigGroup(ukDrillingRigGroup);
    }

    /**
     * 批量删除钻机班组
     *
     * @param ids 需要删除的钻机班组主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUkDrillingRigGroupByIds(String[] ids) {
        int i = ukDrillingRigGroupMapper.deleteUkDrillingRigGroupByIds(ids);
        for (String id : ids) {
            ukDrillingRigMapper.deleteUkDrillingRigByGroupId(id);
        }
        return i;
    }

    /**
     * 删除钻机班组信息
     *
     * @param id 钻机班组主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUkDrillingRigGroupById(String id) {
        return ukDrillingRigGroupMapper.deleteUkDrillingRigGroupById(id);
    }
}
