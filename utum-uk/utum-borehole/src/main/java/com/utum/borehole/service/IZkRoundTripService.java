package com.utum.borehole.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkRoundTrip;
import com.utum.borehole.domain.ZkRoundTripImage;
import com.utum.borehole.domain.dto.ZkRoundTripQuery;

/**
 * 回次记录Service接口
 *
 * @author cq
 * @date 2024-04-22
 */
public interface IZkRoundTripService extends IService<ZkRoundTrip> {

    /**
     * 查询回次记录列表
     *
     * @param zkRoundTripQuery 回次记录
     * @return 回次记录集合
     */
    List<ZkRoundTrip> selectZkRoundTripList(ZkRoundTripQuery zkRoundTripQuery);

    /**
     * @param zkRoundTrip 回次记录
     * @return 是否成功
     * @Description: 新增回次记录
     * @author cq
     * @date 2024/4/25
     */
    int saveRoundTrip(ZkRoundTrip zkRoundTrip);

    /**
     * 查询钻孔最后一次回次记录的深度
     *
     * @param zkRoundTripQuery 回次记录
     * @return 深度
     */
    Double getEndDepth(ZkRoundTripQuery zkRoundTripQuery);

    ZkRoundTrip getLatestRoundTrip(String boreholeId);

    /**
     * @param boreholeId 钻孔id
     * @return 机台高度
     * @Description: 获取钻孔开孔所使用的钻机的机台高度
     * @author cq
     * @date 2024/4/25
     */
    Double getDrillingRigHeight(String boreholeId);

    /**
     * @param zkRoundTrip 回次记录
     * @return 修改结果
     * @Description: 修改回次记录 修改前需要进行校验
     * @author cq
     * @date 2024/4/28
     */
    int updateAndVerify(ZkRoundTrip zkRoundTrip);

    /**
     * 查询回次图片集合
     * @param zkRoundTripQuery 钻孔id
     * @return 回次记录图片
     */
    List<ZkRoundTripImage> selectZkRoundTripImageList(ZkRoundTripQuery zkRoundTripQuery);

    /**
     * 增加回次图片集合
     * @param zkRoundTripImage 回次图片集合
     * @return 结果
     */
    int saveRoundTripImage(ZkRoundTripImage zkRoundTripImage);
    /**
     * 修改回次图片集合
     * @param zkRoundTripImage 回次图片集合
     * @return 结果
     */
    int updateZkRoundTripImage(ZkRoundTripImage zkRoundTripImage);

    /**
     * 删除回次图片集合
     * @param ids 删除id
     * @return 删除结果
     */
    int removeZkRoundTripImageByIds(List<String> ids);

    ZkRoundTripImage getZkRoundTripImageById(String id);
}
