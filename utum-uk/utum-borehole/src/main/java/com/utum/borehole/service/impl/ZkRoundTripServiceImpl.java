package com.utum.borehole.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkOpenHole;
import com.utum.borehole.domain.ZkRoundTripImage;
import com.utum.borehole.domain.dto.ZkRoundTripQuery;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.borehole.mapper.ZkOpenHoleMapper;
import com.utum.borehole.mapper.ZkRoundTripImageMapper;
import com.utum.common.exception.base.BaseException;
import com.utum.device.domain.UkDrillingRig;
import com.utum.device.mapper.UkDrillingRigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkRoundTripMapper;
import com.utum.borehole.domain.ZkRoundTrip;
import com.utum.borehole.service.IZkRoundTripService;

/**
 * 回次记录Service业务层处理
 *
 * @author cq
 * @date 2024-04-22
 */
@Service
@RequiredArgsConstructor
public class ZkRoundTripServiceImpl extends ServiceImpl<ZkRoundTripMapper, ZkRoundTrip> implements IZkRoundTripService {

    private final ZkRoundTripMapper zkRoundTripMapper;

    private final ZkDesignMapper zkDesignMapper;

    private final ZkOpenHoleMapper zkOpenHoleMapper;

    private final UkDrillingRigMapper ukDrillingRigMapper;

    private final ZkRoundTripImageMapper zkRoundTripImageMapper;

    /**
     * 查询回次记录列表
     *
     * @param zkRoundTripQuery 回次记录
     * @return 回次记录
     */
    @Override
    public List<ZkRoundTrip> selectZkRoundTripList(ZkRoundTripQuery zkRoundTripQuery) {
        return zkRoundTripMapper.selectZkRoundTripList(zkRoundTripQuery);
    }

    /**
     * @param zkRoundTrip 回次记录
     * @return 影响条数
     * @Description: 新增回次记录 自动设置新增记录的起始深度
     * @author cq
     * @date 2024/4/25
     */
    @Override
    public int saveRoundTrip(ZkRoundTrip zkRoundTrip) {
        // 新增前的校验
        verifySave(zkRoundTrip);
        return zkRoundTripMapper.insert(zkRoundTrip);
    }

    @Override
    public Double getEndDepth(ZkRoundTripQuery zkRoundTripQuery) {
        return getEndDepth(zkRoundTripQuery.getBoreholeId());
    }

    /**
     * @param boreholeId 钻孔id
     * @return 回次记录
     * @Description: 获取钻孔最后一条回次记录数据
     * @author cq
     * @date 2024/4/25
     */
    @Override
    public ZkRoundTrip getLatestRoundTrip(String boreholeId) {
        LambdaQueryWrapper<ZkRoundTrip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkRoundTrip::getBoreholeId, boreholeId).orderByDesc(ZkRoundTrip::getEndingDepth).last("limit 1");
        return zkRoundTripMapper.selectOne(queryWrapper);
    }

    /**
     * @param boreholeId 钻孔id
     * @return 机台高度
     * @Description: 获取钻孔开孔所使用的钻机的机台高度
     * @author cq
     * @date 2024/4/25
     */
    @Override
    public Double getDrillingRigHeight(String boreholeId) {
        // 获取钻孔所使用的钻机id
        LambdaQueryWrapper<ZkOpenHole> zkOpenHoleLambdaQueryWrapper = new LambdaQueryWrapper<>();
        zkOpenHoleLambdaQueryWrapper.eq(ZkOpenHole::getBoreholeId, boreholeId);
        ZkOpenHole zkOpenHole = zkOpenHoleMapper.selectOne(zkOpenHoleLambdaQueryWrapper);
        String rigId = zkOpenHole.getRigId();
        // 通过钻机id查询钻机信息 返回机台高度
        UkDrillingRig ukDrillingRig = ukDrillingRigMapper.selectUkDrillingRigById(rigId);
        return ukDrillingRig.getDrillingRigHeight();
    }

    /**
     * @param zkRoundTrip 回次记录
     * @return 修改结果
     * @Description: 修改回次记录 修改前需要进行校验
     * @author cq
     * @date 2024/4/28
     */
    @Override
    public int updateAndVerify(ZkRoundTrip zkRoundTrip) {
        verifyUpdate(zkRoundTrip);
        return zkRoundTripMapper.updateById(zkRoundTrip);
    }

    /**
     * @param boreholeId 钻孔id
     * @return 深度
     * @Description: 查询钻孔最后一次回次记录的深度
     * @author cq
     * @date 2024/4/25
     */
    public Double getEndDepth(String boreholeId) {
        // 查询该钻孔下的底深最大回次记录
        LambdaQueryWrapper<ZkRoundTrip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkRoundTrip::getBoreholeId, boreholeId).orderByDesc(ZkRoundTrip::getEndingDepth).last("limit 1");
        // 如果未查询到记录 则设置新增记录的起始深度为0 否则设置新增记录的起始深度为上一次的底深
        ZkRoundTrip lastZkRoundTrip = zkRoundTripMapper.selectOne(queryWrapper);
        return lastZkRoundTrip == null ? 0D : lastZkRoundTrip.getEndingDepth();
    }

    /**
     * @param zkRoundTrip 回次记录
     * @Description: 新增回次记录的校验
     * @author cq
     * @date 2024/4/28
     */
    void verifySave(ZkRoundTrip zkRoundTrip) {
        // 查询钻孔是否处于运行中 未在运行中则抛出异常
        ZkDesign zkDesign = zkDesignMapper.selectById(zkRoundTrip.getBoreholeId());
        if (zkDesign.getBoreStatus() != 1) {
            throw new BaseException("钻孔未在运行中，添加失败");
        }
        Double topDepth = zkRoundTrip.getStartDepth();
        Double bottomDepth = zkRoundTrip.getEndingDepth();
        if (topDepth < 0 || bottomDepth < 0) {
            throw new BaseException("起始深度或终止深度小于零，添加失败");
        }
        if (topDepth >= bottomDepth) {
            throw new BaseException("终止深度未大于起始深度，添加失败");
        }
        LambdaQueryWrapper<ZkRoundTrip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkRoundTrip::getBoreholeId, zkRoundTrip.getBoreholeId());
        List<ZkRoundTrip> zkRoundTrips = zkRoundTripMapper.selectList(queryWrapper);
        zkRoundTrips.forEach(insituTest -> {
            Double topDepthOld = insituTest.getStartDepth();
            Double bottomDepthOld = insituTest.getEndingDepth();
            // 当前顶深在某个已有回次记录的顶深和底深之间
            if (topDepth > topDepthOld && topDepth < bottomDepthOld) {
                throw new BaseException("起始深度出错，回次记录不可重复，添加失败");
            }
            // 当前底深在某个已有测试的顶深和底深之间
            if (bottomDepth > topDepthOld && bottomDepth < bottomDepthOld) {
                throw new BaseException("终止深度出错，回次记录不可重复，添加失败");
            }
            //当前测试的顶深和底深完全包含某个已有测试的范围
            if (topDepth <= topDepthOld && bottomDepth >= bottomDepthOld) {
                throw new BaseException("本次回次记录范围内已有其他回次记录，添加失败");
            }
        });
    }

    /**
     * @param zkRoundTrip 回次记录
     * @Description: 新增回次记录的校验
     * @author cq
     * @date 2024/4/28
     */
    void verifyUpdate(ZkRoundTrip zkRoundTrip) {
        // 查询钻孔是否处于运行中 未在运行中则抛出异常
        ZkDesign zkDesign = zkDesignMapper.selectById(zkRoundTrip.getBoreholeId());
        if (zkDesign.getBoreStatus() != 1) {
            throw new BaseException("钻孔未在运行中，修改失败");
        }
        Double topDepth = zkRoundTrip.getStartDepth();
        Double bottomDepth = zkRoundTrip.getEndingDepth();
        if (topDepth < 0 || bottomDepth < 0) {
            throw new BaseException("起始深度或终止深度小于零，修改失败");
        }
        if (topDepth >= bottomDepth) {
            throw new BaseException("终止深度未大于起始深度，修改失败");
        }
        LambdaQueryWrapper<ZkRoundTrip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkRoundTrip::getBoreholeId, zkRoundTrip.getBoreholeId()).ne(ZkRoundTrip::getId, zkRoundTrip.getId());
        List<ZkRoundTrip> zkRoundTrips = zkRoundTripMapper.selectList(queryWrapper);
        zkRoundTrips.forEach(insituTest -> {
            Double topDepthOld = insituTest.getStartDepth();
            Double bottomDepthOld = insituTest.getEndingDepth();
            // 当前顶深在某个已有回次记录的顶深和底深之间
            if (topDepth > topDepthOld && topDepth < bottomDepthOld) {
                throw new BaseException("起始深度出错，回次记录不可重复，修改失败");
            }
            // 当前底深在某个已有测试的顶深和底深之间
            if (bottomDepth > topDepthOld && bottomDepth < bottomDepthOld) {
                throw new BaseException("终止深度出错，回次记录不可重复，修改失败");
            }
            //当前测试的顶深和底深完全包含某个已有测试的范围
            if (topDepth <= topDepthOld && bottomDepth >= bottomDepthOld) {
                throw new BaseException("本次回次记录范围内已有其他回次记录，修改失败");
            }
        });
    }

    /**
     * 查询回次图片集合
     *
     * @param zkRoundTripQuery 钻孔id
     * @return 回次记录图片
     */
    @Override
    public List<ZkRoundTripImage> selectZkRoundTripImageList(ZkRoundTripQuery zkRoundTripQuery) {

        return zkRoundTripImageMapper.selectZkRoundTripImageList(zkRoundTripQuery);
    }

    /**
     * 增加回次图片集合
     *
     * @param zkRoundTripImage 回次图片集合
     * @return 结果
     */
    @Override
    public int saveRoundTripImage(ZkRoundTripImage zkRoundTripImage) {

        zkRoundTripImage.setCreateTime(LocalDateTime.now());
        return zkRoundTripImageMapper.saveRoundTripImage(zkRoundTripImage);
    }

    /**
     * 修改回次图片集合
     *
     * @param zkRoundTripImage 回次图片集合
     * @return 结果
     */
    @Override
    public int updateZkRoundTripImage(ZkRoundTripImage zkRoundTripImage) {
        return zkRoundTripImageMapper.updateZkRoundTripImage(zkRoundTripImage);
    }

    /**
     * 删除回次图片集合
     *
     * @param ids 删除id
     * @return 删除结果
     */
    @Override
    public int removeZkRoundTripImageByIds(List<String> ids) {
        if(ids!=null){
            for (String id : ids) {
                zkRoundTripImageMapper.deleteById(id);
            }
        }
        return 1;
    }

    @Override
    public ZkRoundTripImage getZkRoundTripImageById(String id) {
        return zkRoundTripImageMapper.getZkRoundTripImageById(id);
    }
}
