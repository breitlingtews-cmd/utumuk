package com.utum.inside.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.common.core.domain.AjaxResult;
import com.utum.inside.domain.ZkStratumDescriptionAdjustment;
import com.utum.inside.domain.dto.ZkStratumDescriptionAdjustmentQuery;

import java.util.List;

/**
 * 地层描述Service接口
 *
 * @author cq
 * @date 2024-04-22
 */
public interface ZkStratumDescriptionAdjustmentService extends IService<ZkStratumDescriptionAdjustment> {

    /**
     * 查询地层描述列表
     *
     * @return 地层描述集合
     */
    List<ZkStratumDescriptionAdjustment> selectZkStratumDescriptionAdjustmentList(ZkStratumDescriptionAdjustmentQuery zkStratumDescriptionAdjustmentQuery);

    /**
     * @return 影响行数
     * @Description: 更新地层描述 更新前进行校验 如果地层不是最后一层则不允许更新
     * @author cq
     * @date 2024/4/26
     */
    int updateStratum(ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment);

    boolean pullStratum(String id);

    int mergeStratumDescription(ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment);

    int cancelMergeStratumDescription(List<String> ids);

    int splitStratumDescription(ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment);

    AjaxResult cancelAllOperation(String boreholeId);
}
