package com.utum.device.service.impl;

import java.util.ArrayList;
import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.device.domain.UkDrillingRigGroup;
import com.utum.device.domain.bo.*;
import com.utum.device.domain.vo.UkDrilingChildrenVO;
import com.utum.device.domain.vo.UkDrillingRigVO;
import com.utum.device.mapper.UkDrillingRigGroupMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.utum.device.mapper.UkDrillingRigMapper;
import com.utum.device.domain.UkDrillingRig;
import com.utum.device.service.IUkDrillingRigService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 钻机Service业务层处理
 *
 * @author huangboran
 * @date 2024-04-26
 */
@Service
@RequiredArgsConstructor
public class UkDrillingRigServiceImpl extends ServiceImpl<UkDrillingRigMapper, UkDrillingRig> implements IUkDrillingRigService {

    private final UkDrillingRigMapper ukDrillingRigMapper;
    private final UkDrillingRigGroupMapper ukDrillingGroupMapper;

    /**
     * 查询钻机
     *
     * @param id 钻机主键
     * @return 钻机
     */
    @Override
    public UkDrillingRig selectUkDrillingRigById(String id) {
        return ukDrillingRigMapper.selectUkDrillingRigById(id);
    }

    /**
     * 查询钻机列表
     *
     * @param ukDrillingRig 钻机
     * @return 钻机
     */
    @Override
    public List<UkDrillingRig> selectUkDrillingRigList(UkDrillingRigQueryBo ukDrillingRig) {
        return ukDrillingRigMapper.selectUkDrillingRigList(ukDrillingRig);
    }

    /**
     * 新增钻机
     *
     * @param ukDrillingRig 钻机
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUkDrillingRig(UkDrillingRigBo ukDrillingRig) {
        return ukDrillingRigMapper.insertUkDrillingRig(ukDrillingRig);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUkDrillingRigAndRigGroup(UkDrillingRigBo ukDrillingRig) {
        UkDrillingRigGroup ukDrillingRigGroup = new UkDrillingRigGroup();
        ukDrillingRigGroup.setBelongProjectId(ukDrillingRig.getBelongProjectId());
        ukDrillingRigGroup.setTeamName(ukDrillingRig.getBelongDrillingGroupId());
        List<UkDrillingRigGroup> ukDrillingRigGroups = ukDrillingGroupMapper.selectUkDrillingRigGroupList(ukDrillingRigGroup);
        if (ukDrillingRigGroups.isEmpty()) {
            UkDrillingRigGroupBo ukDrillingRigGroupBo = new UkDrillingRigGroupBo();
            ukDrillingRigGroupBo.setBelongProjectId(ukDrillingRig.getBelongProjectId());
            ukDrillingRigGroupBo.setTeamName(ukDrillingRig.getBelongDrillingGroupId());
            ukDrillingRigGroupBo.setCaptain(ukDrillingRig.getDrillingRigCaptain());
            ukDrillingGroupMapper.insertUkDrillingRigGroup(ukDrillingRigGroupBo);
            ukDrillingRig.setBelongDrillingGroupId(ukDrillingRigGroupBo.getId());
        } else {
            ukDrillingRig.setBelongDrillingGroupId(ukDrillingRigGroups.get(0).getId());
        }
        return ukDrillingRigMapper.insertUkDrillingRig(ukDrillingRig);
    }

    /**
     * 修改钻机
     *
     * @param ukDrillingRig 钻机
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUkDrillingRig(UkDrillingRigBo ukDrillingRig) {
        ukDrillingRig.setUpdateTime(DateUtils.getnowDate());
        return ukDrillingRigMapper.updateUkDrillingRig(ukDrillingRig);
    }

    /**
     * 批量删除钻机
     *
     * @param ids 需要删除的钻机主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUkDrillingRigByIds(String[] ids) {
        return ukDrillingRigMapper.deleteUkDrillingRigByIds(ids);
    }

    /**
     * 删除钻机信息
     *
     * @param id 钻机主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUkDrillingRigById(String id) {
        return ukDrillingRigMapper.deleteUkDrillingRigById(id);
    }

    /**
     * <p>描述: 项目钻机迁移复制</p>
     *
     * @param copyDrillingRigBo
     * @return int
     * @author huangboran
     * @date 2024-04-26 14:14:01
     **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int copyDrillingRig(CopyDrillingRigBo copyDrillingRigBo) {

        //来源项目是否含有钻机组
        UkDrillingRigGroup ukDrillingRigGroup = new UkDrillingRigGroup();
        ukDrillingRigGroup.setBelongProjectId(copyDrillingRigBo.getFromProjectId());
        List<UkDrillingRigGroup> ukDrillingRigGroups = ukDrillingGroupMapper.selectUkDrillingRigGroupList(ukDrillingRigGroup);
        if (ukDrillingRigGroups.size() > 0) {
            // 遍历每个转机
            for (UkDrillingRigGroup drillingRigGroup : ukDrillingRigGroups) {
                // 原钻机组ID
                String orginalDrillingRigGroupId = drillingRigGroup.getId();

                drillingRigGroup.setBelongProjectId(copyDrillingRigBo.getToProjectId());
                drillingRigGroup.setId("");
                //插入钻机组到目标项目
                ukDrillingGroupMapper.insertUkDrillingRigGroupEntity(drillingRigGroup);

                //遍历钻机组下的钻机
                UkDrillingRigQueryBo ukDrillingRigQueryBo = new UkDrillingRigQueryBo();
                ukDrillingRigQueryBo.setBelongDrillingGroupId(orginalDrillingRigGroupId);
                List<UkDrillingRig> ukDrillingRigs = ukDrillingRigMapper.selectUkDrillingRigList(ukDrillingRigQueryBo);
                if (ukDrillingRigs.size() > 0) {
                    for (UkDrillingRig ukDrillingRig : ukDrillingRigs) {
                        ukDrillingRig.setId("");
                        ukDrillingRig.setBelongProjectId(copyDrillingRigBo.getToProjectId());
                        ukDrillingRig.setBelongDrillingGroupId(drillingRigGroup.getId());
                        ukDrillingRigMapper.insertUkDrillingRigEntity(ukDrillingRig);
                    }
                }
            }
        }
//        ukDrillingRigMapper.insertUkDrillingRig()
        else {
            throw new ServiceException("原项目无钻机");
        }
        return 1;
    }

    /**
     * <p>描述: 钻机树查询</p>
     *
     * @param ukDrillingRigTreeQueryBo
     * @return java.util.List<com.utum.device.domain.UkDrillingRig>
     * @author huangboran
     * @date 2024-04-26 14:14:01
     **/
    @Override
    public List<UkDrillingRigVO> selectUkDrillingRigTreeList(UkDrillingRigTreeQueryBo ukDrillingRigTreeQueryBo) {
        List<UkDrillingRigVO> ukDrillingRigVOS = new ArrayList<>();
        UkDrillingRigQueryBo ukDrillingRigQueryBo = new UkDrillingRigQueryBo();
        UkDrillingRigGroup ukDrillingRigGroup = new UkDrillingRigGroup();
        ukDrillingRigGroup.setBelongProjectId(ukDrillingRigTreeQueryBo.getBelongProjectId());

        List<UkDrillingRigGroup> ukDrillingRigGroups = ukDrillingGroupMapper.selectUkDrillingRigGroupList(ukDrillingRigGroup);
        if (ukDrillingRigGroups != null) {
            for (UkDrillingRigGroup drillingRigGroup : ukDrillingRigGroups) {
                //添加组
                UkDrillingRigVO a = new UkDrillingRigVO();
                a.setLabel(drillingRigGroup.getTeamName());
                a.setValue(drillingRigGroup.getId());

                ukDrillingRigQueryBo.setBelongDrillingGroupId(drillingRigGroup.getId());
                List<UkDrillingRig> ukDrillingRigs = ukDrillingRigMapper.selectUkDrillingRigList(ukDrillingRigQueryBo);
                // 添加钻机
                if (ukDrillingRigs != null) {
                    for (UkDrillingRig ukDrillingRig : ukDrillingRigs) {
                        UkDrilingChildrenVO b = new UkDrilingChildrenVO();
                        b.setLabel(ukDrillingRig.getDrillingRigCode());
                        b.setValue(ukDrillingRig.getId());
                        a.getChildren().add(b);
                    }
                }

                ukDrillingRigVOS.add(a);
            }
        }

        return ukDrillingRigVOS;
    }

    @Override
    public List<UkDrillingRig> listAllLikeDrillingRigCode(UkDrillingRig ukDrillingRig, String orderBy) {
        return ukDrillingRigMapper.findAllLikeDrillingRigCode(ukDrillingRig, orderBy);
    }


}
