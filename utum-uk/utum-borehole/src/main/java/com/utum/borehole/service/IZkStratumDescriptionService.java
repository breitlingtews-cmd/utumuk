package com.utum.borehole.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.dto.ZkStratumDescriptionQuery;
import com.utum.borehole.domain.vo.ZkStratumDescriptionSpilt;
import com.utum.common.core.domain.AjaxResult;

import javax.validation.Valid;

/**
 * 地层描述Service接口
 *
 * @author cq
 * @date 2024-04-22
 */
public interface IZkStratumDescriptionService extends IService<ZkStratumDescription> {

    /**
     * 查询地层描述列表
     *
     * @param zkStratumDescriptionQuery 地层描述
     * @return 地层描述集合
     */
    List<ZkStratumDescription> selectZkStratumDescriptionList(ZkStratumDescriptionQuery zkStratumDescriptionQuery);

    /**
     * @param boreholeId 钻孔id
     * @return 深度
     * @Description: 查询钻孔最后一层地层描述的深度
     * @author cq
     * @date 2024/4/25
     */
    Double getLatestBottomDepth(String boreholeId);

    /**
     * @param zkStratumDescription 地层描述
     * @return 是否插入成功
     * @Description: 插入底层描述，需要修改上一层和下一层的地层数据
     * @author cq
     * @date 2024/4/25
     */
    boolean insert(ZkStratumDescription zkStratumDescription);

    /**
     * @param zkStratumDescription 地层描述
     * @return 是否新增成功
     * @Description: 新增地层描述 需要进行校验
     * @author cq
     * @date 2024/4/26
     */
    int saveStratumDescription(ZkStratumDescription zkStratumDescription);

    /**
     * @param zkStratumDescription 地层描述
     * @return 影响行数
     * @Description: 更新地层描述 更新前进行校验 如果地层不是最后一层则不允许更新
     * @author cq
     * @date 2024/4/26
     */
    int updateStratum(ZkStratumDescription zkStratumDescription);

    /**
     *  删除地层，判断是否有下一层，有则将下一层合并删除的层深（即下一层顶深改为删除层的顶深）
     * @param id
     * @return
     */
     AjaxResult removeWithMerge(String id);


    /**
     *  拆分地层 其中
     * @param zkStratumDescription originalId为原地层id
     * @return
     */
    AjaxResult spilt(@Valid ZkStratumDescriptionSpilt zkStratumDescription);
}
