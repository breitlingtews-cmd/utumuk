package com.utum.web.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.utum.borehole.domain.*;
import com.utum.borehole.mapper.ZkInsituTestMapper;
import com.utum.borehole.mapper.ZkRoundTripMapper;
import com.utum.borehole.mapper.ZkSamplingMapper;
import com.utum.borehole.mapper.ZkStratumDescriptionMapper;
import com.utum.borehole.service.*;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.ServiceException;
import com.utum.device.domain.UkDrillingRig;
import com.utum.device.domain.UkDrillingRigGroup;
import com.utum.device.mapper.UkDrillingRigGroupMapper;
import com.utum.device.mapper.UkDrillingRigMapper;
import com.utum.device.service.IUkDrillingRigGroupService;
import com.utum.device.service.IUkDrillingRigService;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.stratum.mapper.UkStandardStratumMapper;
import com.utum.stratum.service.IUkStandardStratumService;
import com.utum.web.domain.OfflineOperationRVO;
import com.utum.web.service.IAppSynchronisationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author : huangboran
 * @date : 2024/5/27-17:51
 * @description : 同步默认实现
 **/
@Service
@RequiredArgsConstructor
public class AppSynchronisationServiceDefaultImpl implements IAppSynchronisationService {
    private final IUkDrillingRigService ukDrillingRigService;
    private final IUkDrillingRigGroupService ukDrillingRigGroupService;
    private final IUkStandardStratumService ukStandardStratumService;
    private final IZkInsituTestService zkInsituTestService;
    private final IZkSamplingService zkSamplingService;
    private final IZkRoundTripService zkRoundTripService;
    private final IZkRoundTripImageService zkRoundTripImageService;
    private final IZkStratumDescriptionService zkStratumDescriptionService;

    private final IZkCorePhotoService zkCorePhotoService;
    @Autowired
    IZkDesignService zkDesignService;

    @Autowired
    IZkMeasureService zkMeasureService;

    @Autowired
    IZkEndingInfoService zkEndingInfoService;

    @Autowired
    IZkOpenHoleService zkOpenHoleService;

    @Autowired
    IZkWaterLevelService zkWaterLevelService;

    /***
     *
     * <p>描述: 离线数据同步默认实现</p>
     * @author huangboran
     * @date 2024-05-27 17:52:43
     * @param   vo 项目id 数据表 数据id 数据 数据状态 操作类型
     * @return com.utum.common.core.domain.AjaxResult
     **/
    @Override
    public AjaxResult single(OfflineOperationRVO vo) {

        String projectId = vo.getProjectId();
        String id = vo.getId();
        String tableName = vo.getTableName();
        Object data = vo.getData();

        String operationType = vo.getOperationType();

        switch (tableName) {
            case "uk_drilling_rig_group":
                handleDrillingRigGroup(projectId, id, data, operationType);
                break;
            case "uk_drilling_rig":
                handleDrillingRig(projectId, id, data, operationType);
                break;
            case "zk_design":
                handleDrillDesign(projectId, id, data, operationType);
                break;
            case "zk_measure":
                handleDrillMeasure(projectId, id, data, operationType);
                break;
            case "uk_standard_stratum":
                handleDrillStandardStratum(projectId, id, data, operationType);
                break;
            case "zk_ending_info":
                handleDrillEndingInfo(projectId, id, data, operationType);
                break;
            case "zk_insitu_test":
                handleDrillInsituTest(projectId, id, data, operationType);
                break;
            case "zk_open_hole":
                handleDrillOpenhole(projectId, id, data, operationType);
                break;
            case "zk_round_trip":
                handleDrillRoundtrip(projectId, id, data, operationType);
                break;
            case "zk_round_trip_image":
                handleDrillRoundtripImage(projectId, id, data, operationType);
                break;
            case "zk_sampling":
                handleDrillSample(projectId, id, data, operationType);
                break;
            case "zk_stratum_description":
                handleDrillStratumDescription(projectId, id, data, operationType);
                break;
            case "zk_water_level":
                handleDrillWaterLevel(projectId, id, data, operationType);
                break;
            case "zk_core_photo":
                handleDrillCorePhoto(projectId, id, data, operationType);
                break;
            default:
                throw new ServiceException("表名不是离线表");
        }

        return AjaxResult.success("同步成功");
    }

    /***
     *
     * <p>描述: 处理钻孔设计离线</p>
     * @author huangboran
     * @date 2024-05-28 10:52:59
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillDesign(String projectId, String id, Object data, String operationType) {
        ZkDesign entity = new ZkDesign();
        BeanUtil.copyProperties(data, entity);
        entity.setBelongProjectId(projectId);

        if ("DELETE".equals(operationType)) {
            zkDesignService.removeById(id);
            return;
        }
        if ("INSERT".equals(operationType)) {
            zkDesignService.add(entity);
            return;
        }
        if ("UPDATE".equals(operationType)) {
            zkDesignService.update(entity);
            return;
        }

        throw new ServiceException("id：" + id + "数据  同步失败!");


    }

    /***
     *
     * <p>描述: 处理钻孔测量离线</p>
     * @author huangboran
     * @date 2024-05-28 10:53:58
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillMeasure(String projectId, String id, Object data, String operationType) {
        try {
            ZkMeasure entity = new ZkMeasure();
            BeanUtil.copyProperties(data, entity);

            if ("DELETE".equals(operationType)) {
                zkMeasureService.removeById(id);
                return;
            }
            if ("INSERT".equals(operationType)) {
                zkMeasureService.saveMeasure(entity);
                return;
            }
            if ("UPDATE".equals(operationType)) {
                zkMeasureService.updateZkMeasure(entity);
                return;
            }

            throw new ServiceException("id：" + id + "数据  同步失败!");
        } catch (Exception e) {

        }
        ;

    }

    /***
     *
     * <p>描述: 处理标准层离线</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillStandardStratum(String projectId, String id, Object data, String operationType) {

        UkStandardStratum ukStandardStratum = new UkStandardStratum();
        BeanUtil.copyProperties(data, ukStandardStratum);
        if ("DELETE".equals(operationType)) {
            ukStandardStratumService.deleteUkStandardStratumById(id);
            return;
        }
        boolean b = ukStandardStratumService.saveOrUpdate(ukStandardStratum);
        if (!b) {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }
    }

    /***
     *
     * <p>描述: 处理终空离线</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillEndingInfo(String projectId, String id, Object data, String operationType) {
        ZkEndingInfo entity = new ZkEndingInfo();
        BeanUtil.copyProperties(data, entity);

        if ("DELETE".equals(operationType)) {
            zkEndingInfoService.delete(id);
            return;
        }
        if ("INSERT".equals(operationType)) {
            zkEndingInfoService.add(entity);
            return;
        }
        if ("UPDATE".equals(operationType)) {
            zkEndingInfoService.update(entity);
            return;
        }

        throw new ServiceException("id：" + id + "数据  同步失败!");

    }

    /***
     *
     * <p>描述: 处理原位测试离线</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillInsituTest(String projectId, String id, Object data, String operationType) {
        ZkInsituTest zkInsituTest = new ZkInsituTest();
        BeanUtil.copyProperties(data, zkInsituTest);
        if ("DELETE".equals(operationType)) {
            zkInsituTestService.removeById(id);
            return;
        }
        boolean b = zkInsituTestService.saveOrUpdate(zkInsituTest);
        if (!b) {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }
    }

    /***
     *
     * <p>描述: 处理开孔离线</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillOpenhole(String projectId, String id, Object data, String operationType) {
        ZkOpenHole entity = new ZkOpenHole();
        BeanUtil.copyProperties(data, entity);

        if ("DELETE".equals(operationType)) {
            zkOpenHoleService.removeById(id);
            return;
        }
        if ("INSERT".equals(operationType)) {
            zkOpenHoleService.saveOpenHole(entity);
            return;
        }
        if ("UPDATE".equals(operationType)) {
            zkOpenHoleService.saveOrUpdate(entity);
            return;
        }
        throw new ServiceException("id：" + id + "数据  同步失败!");

    }

    /***
     *
     * <p>描述: 处理回次记录离线</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillRoundtrip(String projectId, String id, Object data, String operationType) {
        ZkRoundTrip zkRoundTrip = new ZkRoundTrip();
        BeanUtil.copyProperties(data, zkRoundTrip);
        if ("DELETE".equals(operationType)) {
            zkRoundTripService.removeById(id);
            return;
        }
        boolean b = zkRoundTripService.saveOrUpdate(zkRoundTrip);
        if (!b) {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }
    }

    /***
     *
     * <p>描述: 处理回次记录离线图片</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillRoundtripImage(String projectId, String id, Object data, String operationType) {
        ZkRoundTripImage zkRoundTripImage = new ZkRoundTripImage();
        BeanUtil.copyProperties(data, zkRoundTripImage);
        if ("DELETE".equals(operationType)) {
            zkRoundTripImageService.removeById(id);
            return;
        }
        boolean b = zkRoundTripImageService.saveOrUpdate(zkRoundTripImage);
        if (!b) {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }
    }



    /***
     *
     * <p>描述: 处理取样记录离线</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillSample(String projectId, String id, Object data, String operationType) {
        ZkSampling zkSampling = new ZkSampling();
        BeanUtil.copyProperties(data, zkSampling);
        if ("DELETE".equals(operationType)) {
            zkSamplingService.removeById(id);
            return;
        }
        boolean b = zkSamplingService.saveOrUpdate(zkSampling);
        if (!b) {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }
    }

    /***
     *
     * <p>描述: 处理底层描述离线</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillStratumDescription(String projectId, String id, Object data, String operationType) {
        ZkStratumDescription zkStratumDescription = new ZkStratumDescription();
        BeanUtil.copyProperties(data, zkStratumDescription);
        if ("DELETE".equals(operationType)) {
            zkStratumDescriptionService.removeById(id);
            return;
        }
        boolean b = zkStratumDescriptionService.saveOrUpdate(zkStratumDescription);
        if (!b) {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }

    }


    /***
     *
     * <p>描述: 处理地下水离线</p>
     * @author huangboran
     * @date 2024-05-28 10:54:40
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillWaterLevel(String projectId, String id, Object data, String operationType) {
        ZkWaterLevel entity = new ZkWaterLevel();
        BeanUtil.copyProperties(data, entity);

        if ("DELETE".equals(operationType)) {
            zkWaterLevelService.removeById(id);
            return;
        }
        boolean b = zkWaterLevelService.saveOrUpdate(entity);

        if (b) {
            return;
        } else {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }
    }

    /***
     *
     * <p>描述: 处理钻机班组离线</p>
     * @author huangboran
     * @date 2024-05-28 10:53:58
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillingRigGroup(String projectId, String id, Object data, String operationType) {
        UkDrillingRigGroup ukDrillingRigGroup = new UkDrillingRigGroup();
        BeanUtil.copyProperties(data, ukDrillingRigGroup);
        if ("DELETE".equals(operationType)) {
            ukDrillingRigGroupService.removeById(id);
            return;
        }
        boolean b = ukDrillingRigGroupService.saveOrUpdate(ukDrillingRigGroup);
        if (!b) {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }
    }

    /***
     *
     * <p>描述: 处理钻机离线</p>
     * @author huangboran
     * @date 2024-05-28 10:53:58
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillingRig(String projectId, String id, Object data, String operationType) {
        UkDrillingRig ukDrillingRig = new UkDrillingRig();
        BeanUtil.copyProperties(data, ukDrillingRig);
        if ("DELETE".equals(operationType)) {
            ukDrillingRigService.removeById(id);
            return;
        }
        boolean b = ukDrillingRigService.saveOrUpdate(ukDrillingRig);
        if (!b) {
            throw new ServiceException("id：" + id + "数据  同步失败!");
        }
    }

    /***
     *
     * <p>描述: 处理岩心照片离线</p>
     * @author huangboran
     * @date 2024-05-28 10:53:58
     * @param projectId 项目id
     * @param id 数据id
     * @param data 数据
     * @param operationType  操作类型
     * @return void
     **/
    private void handleDrillCorePhoto(String projectId, String id, Object data, String operationType) {
        ZkCorePhoto zkCorePhoto = new ZkCorePhoto();
        BeanUtil.copyProperties(data, zkCorePhoto);
        if ("DELETE".equals(operationType)) {
            zkCorePhotoService.deleteZkCorePhotoById(id);
            return;
        }

        if ("INSERT".equals(operationType)) {
            zkCorePhotoService.insertZkCorePhoto(zkCorePhoto);
            return;
        }
        if ("UPDATE".equals(operationType)) {
            zkCorePhotoService.updateZkCorePhoto(zkCorePhoto);
            return;
        }
            throw new ServiceException("id：" + id + "数据  同步失败!");
    }


}


