package com.utum.borehole.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.dto.ZkMeasureQuery;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.common.exception.ServiceException;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.common.utils.uuid.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkMeasureMapper;
import com.utum.borehole.domain.ZkMeasure;
import com.utum.borehole.service.IZkMeasureService;

/**
 * 钻孔测量Service业务层处理
 *
 * @author cq
 * @date 2024-04-22
 */
@Service
@RequiredArgsConstructor
public class ZkMeasureServiceImpl extends ServiceImpl<ZkMeasureMapper, ZkMeasure> implements IZkMeasureService {

    private final ZkMeasureMapper zkMeasureMapper;

    private final ZkDesignMapper zkDesignMapper;

    /**
     * 查询钻孔测量列表
     *
     * @param zkMeasureQuery 钻孔测量
     * @return 钻孔测量
     */
    @Override
    public List<ZkMeasure> selectZkMeasureList(ZkMeasureQuery zkMeasureQuery) {
        return zkMeasureMapper.selectZkMeasureList(zkMeasureQuery);
    }

    /**
     * @param zkMeasuresList 导入的钻孔测量列表
     * @param epsg           epsg编号
     * @param projectId      所属项目id
     * @return 导入报告
     * @Description: 导入钻孔测量数据
     * @author cq
     * @date 2024/4/25
     */
    @Override
    public String importZkMeasure(List<ZkMeasure> zkMeasuresList, String projectId, Integer epsg) {
        if (StringUtils.isNull(zkMeasuresList) || zkMeasuresList.isEmpty()) {
            throw new ServiceException("导入钻孔测量数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;

        for (ZkMeasure zkMeasure : zkMeasuresList) {
            try {
                // 验证钻孔设计表中 该项目下是否存在这个钻孔编号
                LambdaQueryWrapper<ZkDesign> zkDesignLambdaQueryWrapper = new LambdaQueryWrapper<>();
                zkDesignLambdaQueryWrapper.eq(ZkDesign::getBoreholeCode, zkMeasure.getBoreholeCode()).eq(ZkDesign::getBelongProjectId, projectId);
                ZkDesign zkDesign = zkDesignMapper.selectOne(zkDesignLambdaQueryWrapper);
                if (!StringUtils.isNull(zkDesign)) {
                    // 钻孔设计表中存在该钻孔
                    Long count = zkMeasureMapper.selectCount(new LambdaQueryWrapper<ZkMeasure>().eq(ZkMeasure::getBoreholeId, zkDesign.getId()));
                    if (count > 0) {
                        // 该钻孔已经有钻孔测量数据 不插入该条数据
                        failureNum++;
                    } else {
                        // 设置钻孔id和钻孔编号 插入钻孔测量数据
                        zkMeasure.setId(IdUtils.fastSimpleUUID());
                        zkMeasure.setBoreholeId(zkDesign.getId());
                        zkMeasure.setBoreholeCode(zkDesign.getBoreholeCode());
                        zkMeasure.setEpsg(epsg);
                        zkMeasureMapper.insertZkMeasure(zkMeasure);
                        successNum++;
                    }
                } else {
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
        return "恭喜您，数据已全部导入成功！共 " + successNum + " 条";
    }

    /**
     * @param zkMeasure 钻孔测量
     * @return 是否成功
     * @Description: 新增钻孔测量数据
     * @author cq
     * @date 2024/4/26
     */
    @Override
    public int saveMeasure(ZkMeasure zkMeasure) {
        LambdaQueryWrapper<ZkMeasure> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkMeasure::getBoreholeId, zkMeasure.getBoreholeId());
        ZkMeasure exist = zkMeasureMapper.selectOne(queryWrapper);
        if (exist != null) {
            throw new BaseException("该钻孔已存在钻孔测量数据，请勿重复添加");
        }
        ZkDesign zkDesign = zkDesignMapper.selectById(zkMeasure.getBoreholeId());
        if (zkDesign == null) {
            throw new BaseException("钻孔不存在，请先添加钻孔设计");
        }
        zkMeasure.setBoreholeCode(zkDesign.getBoreholeCode());
//        return zkMeasureMapper.insert(zkMeasure);

        zkMeasure.setId(IdUtils.fastSimpleUUID());
        return zkMeasureMapper.insertZkMeasure(zkMeasure);
    }

    @Override
    public int updateZkMeasure(ZkMeasure zkMeasure) {
        return zkMeasureMapper.updateZkMeasure(zkMeasure);
    }

    @Override
    public List<ZkMeasure> searchZkMeasureListByBoreholeCode(ZkMeasureQuery zkMeasureQuery) {
        return zkMeasureMapper.searchZkMeasureListByBoreholeCode(zkMeasureQuery);
    }

    @Override
    public List<ZkMeasure> listWithGeom(ZkMeasureQuery zkMeasureQuery) {
        return zkMeasureMapper.selectZkMeasuresWithGeom(zkMeasureQuery);
    }

}
