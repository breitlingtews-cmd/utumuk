package com.utum.geoscene.service;


import com.utum.geoscene.domain.GeoBoreHole;

import java.util.List;

public interface IGeoBoreHoleService {

    List<GeoBoreHole> boreholeList(String id);
}
