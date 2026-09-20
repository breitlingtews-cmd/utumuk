package com.utum.borehole.service;

import com.utum.borehole.domain.ZkStaticExploration;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/26
 */
public interface IZkStaticExplorationImportService {
    void handleData(ZkStaticExploration zkStaticExploration, BufferedReader reader) throws IOException;
}
