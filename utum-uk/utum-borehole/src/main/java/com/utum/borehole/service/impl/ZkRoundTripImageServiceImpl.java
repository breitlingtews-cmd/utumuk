package com.utum.borehole.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkOpenHole;
import com.utum.borehole.domain.ZkRoundTrip;
import com.utum.borehole.domain.ZkRoundTripImage;
import com.utum.borehole.domain.dto.ZkRoundTripQuery;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.borehole.mapper.ZkOpenHoleMapper;
import com.utum.borehole.mapper.ZkRoundTripImageMapper;
import com.utum.borehole.mapper.ZkRoundTripMapper;
import com.utum.borehole.service.IZkRoundTripImageService;
import com.utum.borehole.service.IZkRoundTripService;
import com.utum.common.exception.base.BaseException;
import com.utum.device.domain.UkDrillingRig;
import com.utum.device.mapper.UkDrillingRigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 回次记录Service业务层处理
 *
 * @author cq
 * @date 2024-04-22
 */
@Service
@RequiredArgsConstructor
public class ZkRoundTripImageServiceImpl extends ServiceImpl<ZkRoundTripImageMapper, ZkRoundTripImage> implements IZkRoundTripImageService {

    private final ZkRoundTripImageMapper zkRoundTripImageMapper;

}
