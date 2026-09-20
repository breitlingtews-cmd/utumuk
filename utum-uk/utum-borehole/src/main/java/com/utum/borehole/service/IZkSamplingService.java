package com.utum.borehole.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.dto.ZkSamplingQuery;

/**
 * 取样记录Service接口
 *
 * @author cq
 * @date 2024-04-22
 */
public interface IZkSamplingService extends IService<ZkSampling> {

    /**
     * 查询取样记录列表
     *
     * @param zkSamplingQuery 取样记录
     * @return 取样记录集合
     */
    List<ZkSampling> selectZkSamplingList(ZkSamplingQuery zkSamplingQuery);

    int saveSampling(ZkSampling zkSampling);

    /**
     * @param zkSampling 取样记录
     * @return 匹配到的地层
     * @Description: 根据取样的顶深和底深匹配地层描述
     * @author cq
     * @date 2024/4/26
     */
    ZkStratumDescription matchStratum(ZkSampling zkSampling);

    /**
     * @param zkSampling 取样记录
     * @return 修改是否成功
     * @Description: 修改取样记录 校验修改后的值是否重复
     * @author cq
     * @date 2024/4/28
     */
    int updateAndVerify(ZkSampling zkSampling);

    Map<String, Integer> getSamplingWithType(String projectId, String groupBy);

    /**
     * 自动生成对应类型的采样编号
     * @param zkSamplingQuery 条件
     * @return 取样编码
     */
    String getNextSamplingCode(ZkSamplingQuery zkSamplingQuery);
}
