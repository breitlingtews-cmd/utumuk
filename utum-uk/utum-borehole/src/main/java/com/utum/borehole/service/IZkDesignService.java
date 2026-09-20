package com.utum.borehole.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkMeasure;
import com.utum.borehole.domain.dto.ZkDesignBatchUpdateDTO;
import com.utum.borehole.domain.vo.Ids;
import com.utum.borehole.domain.vo.ZkDesignAndDescriptionVo;
import com.utum.common.core.domain.AjaxResult;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

/**
 * 钻孔设计Service接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
public interface IZkDesignService extends IService<ZkDesign>
{
    public List<ZkDesign> listAll(ZkDesign zkDesign, String orderBy);

    public List<ZkDesign> listAllLikeBoreholeCode(ZkDesign zkDesign, String orderBy);

    /**
     * @param zkDesign 钻孔设计的查询条件
     * @param orderBy  排序字段和方向
     * @return 返回符合条件的钻孔设计列表（包含终孔时间）
     * @Description 查询所有钻孔设计数据并关联终孔时间，包括条件筛选和排序功能
     * @Author system
     * @Date 2025/11/19
     */
    public List<ZkDesign> listAllWithEndingTime(ZkDesign zkDesign, String orderBy);


    public ZkDesign findById(String id);

    public boolean add(ZkDesign zkDesign);

    public Map<String, Integer> delete(List<String> ids);

    public boolean update(ZkDesign zkDesign);

    public String uploadZKDesign(List<ZkDesign> zkDesignsList, String belongProjectId, Integer epsg,String boreCreator);

    Map<String, Integer> getDesignWithStatus(String projectId, String groupBy);

    Map<String, List<Integer>> getBoreInfoByMonth(String projectId, String month);

    List<ZkDesign> listWithGeom(ZkDesign zkDesign);

    List<ZkDesign> listWithGeom4326(ZkDesign zkDesign);

    List<String> getWorkPoints(String belongProjectId);

    List<ZkDesignAndDescriptionVo> boreHoleAndDescriptionByIds(Ids ids);

    AjaxResult batchUpdate(@Valid ZkDesignBatchUpdateDTO batchUpdateDTO);
}
