package com.utum.borehole.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkMeasure;
import com.utum.borehole.domain.dto.ZkMeasureQuery;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.ServiceException;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkMeasureRetestMapper;
import com.utum.borehole.domain.ZkMeasureRetest;
import com.utum.borehole.service.IZkMeasureRetestService;

/**
 * 钻孔复测Service业务层处理
 * 
 * @author huangboran
 * @date 2024-12-16
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ZkMeasureRetestServiceImpl implements IZkMeasureRetestService 
{

    private final ZkMeasureRetestMapper zkMeasureRetestMapper;

    private final ZkDesignMapper zkDesignMapper;

    /**
     * 查询钻孔复测
     * 
     * @param id 钻孔复测主键
     * @return 钻孔复测
     */
    @Override
    public ZkMeasureRetest selectZkMeasureRetestById(String id)
    {
        return zkMeasureRetestMapper.selectZkMeasureRetestById(id);
    }

    /**
     * 查询钻孔复测列表
     * 
     * @param zkMeasureQuery 钻孔复测
     * @return 钻孔复测
     */
    @Override
    public List<ZkMeasureRetest> selectZkMeasureRetestList(ZkMeasureQuery zkMeasureQuery)
    {
        return zkMeasureRetestMapper.selectZkMeasureRetestList(zkMeasureQuery);
    }

    /**
     * 新增钻孔复测
     * 
     * @param zkMeasureRetest 钻孔复测
     * @return 结果
     */
    @Override
    public int insertZkMeasureRetest(ZkMeasureRetest zkMeasureRetest)
    {
        zkMeasureRetest.setCreateTime(DateUtils.getnowDate());

        ZkDesign zkDesign = zkDesignMapper.selectById(zkMeasureRetest.getBoreholeId());
        if (zkDesign == null) {
            throw new BaseException("钻孔不存在，请先添加钻孔设计");
        }
        zkMeasureRetest.setBoreholeCode(zkDesign.getBoreholeCode());

        return zkMeasureRetestMapper.insertZkMeasureRetest(zkMeasureRetest);
    }

    /**
     * 修改钻孔复测
     * 
     * @param zkMeasureRetest 钻孔复测
     * @return 结果
     */
    @Override
    public int updateZkMeasureRetest(ZkMeasureRetest zkMeasureRetest)
    {
        zkMeasureRetest.setUpdateTime(DateUtils.getnowDate());
        return zkMeasureRetestMapper.updateZkMeasureRetest(zkMeasureRetest);
    }

    /**
     * 批量删除钻孔复测
     * 
     * @param ids 需要删除的钻孔复测主键
     * @return 结果
     */
    @Override
    public int deleteZkMeasureRetestByIds(String[] ids)
    {
        return zkMeasureRetestMapper.deleteZkMeasureRetestByIds(ids);
    }

    /**
     * 删除钻孔复测信息
     * 
     * @param id 钻孔复测主键
     * @return 结果
     */
    @Override
    public int deleteZkMeasureRetestById(String id)
    {
        return zkMeasureRetestMapper.deleteZkMeasureRetestById(id);
    }

    /**
     * 查询是否存在
     *
     * @param zkMeasureQuery 钻孔id
     * @return
     */
    @Override
    public long selectCount(ZkMeasureQuery zkMeasureQuery) {
        return zkMeasureRetestMapper.selectCount(zkMeasureQuery);
    }


    /**
     * 导入钻孔复测信息
     *
     * @param zkMeasuresList 钻孔复测数据
     * @param projectId      项目id
     * @param epsg           坐标系
     * @return 结果
     */
    @Override
    public String importZkMeasureRetest(List<ZkMeasureRetest> zkMeasuresList, String projectId, Integer epsg) {
        if (StringUtils.isNull(zkMeasuresList) || zkMeasuresList.isEmpty()) {
            throw new ServiceException("导入钻孔测量数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        int exists = 0;

        for (ZkMeasureRetest zkMeasure : zkMeasuresList) {
            try {
                // 验证钻孔设计表中 该项目下是否存在这个钻孔编号
                LambdaQueryWrapper<ZkDesign> zkDesignLambdaQueryWrapper = new LambdaQueryWrapper<>();
                zkDesignLambdaQueryWrapper.eq(ZkDesign::getBoreholeCode, zkMeasure.getBoreholeCode()).eq(ZkDesign::getBelongProjectId, projectId);
                ZkDesign zkDesign = zkDesignMapper.selectOne(zkDesignLambdaQueryWrapper);
                if (!StringUtils.isNull(zkDesign)) {
                    // 钻孔设计表中存在该钻孔
                    ZkMeasureQuery zkMeasureQuery = new ZkMeasureQuery();
                    zkMeasureQuery.setBoreholeId(zkDesign.getId());
                    long count = zkMeasureRetestMapper.selectCount(zkMeasureQuery);
                    if (count > 0) {
                        // 该钻孔已经有钻孔测量数据 不插入该条数据
                        exists++;
                    } else {
                        // 设置钻孔id和钻孔编号 插入钻孔测量数据
//                        zkMeasure.setId(IdUtils.fastSimpleUUID());
                        zkMeasure.setBoreholeId(zkDesign.getId());
                        zkMeasure.setBoreholeCode(zkDesign.getBoreholeCode());
                        zkMeasure.setEpsg(epsg);
                        zkMeasureRetestMapper.insertZkMeasureRetest(zkMeasure);
                        successNum++;
                    }
                }
                else {
                    // 钻孔设计表中不存在该钻孔 失败条数加一
                    failureNum++;
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、钻孔 " + zkMeasure.getBoreholeCode() + " 导入失败：";
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            return "导入成功数据共 " + successNum + " 条" + "<br/>" + "导入失败数据共 " + failureNum + " 条，钻孔不存在或数据格式错误";
        }
        return "恭喜您，数据已全部导入成功！共 " + successNum + " 条，"+"已存在"+exists+"条数据";
    }

    /**
     * 根据钻孔编号查询
     *
     * @param boreholeId 钻孔编号
     * @return
     */
    @Override
    public ZkMeasureRetest selectZkMeasureRetestByBoreholeId(String boreholeId) {
        ZkMeasureQuery query =    new ZkMeasureQuery();
        query.setBoreholeId(boreholeId);
       List<ZkMeasureRetest> list =  zkMeasureRetestMapper.selectZkMeasureRetestList(query);
       if(list!=null&&!list.isEmpty()){
           return list.get(0);
       } else {
           return null;
       }
    }
}
