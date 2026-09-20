package com.utum.geoscene.mapper;

import com.utum.geoscene.domain.GeoBoreHole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoBoreHoleMapper {
    List<GeoBoreHole> boreholeList(String projectId);

}
