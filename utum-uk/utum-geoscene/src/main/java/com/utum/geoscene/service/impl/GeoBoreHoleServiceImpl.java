package com.utum.geoscene.service.impl;

import com.utum.geoscene.domain.GeoBoreHole;
import com.utum.geoscene.mapper.GeoBoreHoleMapper;
import com.utum.geoscene.service.IGeoBoreHoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GeoBoreHoleServiceImpl implements IGeoBoreHoleService {



    @Autowired
    GeoBoreHoleMapper geoBoreHoleMapper;



    /**
     *
     * @author pxp
     * @date 2024/6/21 11:06
     * * @param id
     * * @return List<GeoBoreHole>
     * TODO  获取坐标 及对应的地层
     */
    @Override
    public List<GeoBoreHole> boreholeList(String projectId) {

        List<GeoBoreHole> geoBoreHoles = geoBoreHoleMapper.boreholeList(projectId);

        return geoBoreHoles;
    }
}
