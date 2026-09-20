package com.utum.borehole.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.domain.dto.ZkInsituTestQuery;

/**
 * 原位实验Service接口
 *
 * @author cq
 * @date 2024-04-22
 */
public interface IZkInsituTestService extends IService<ZkInsituTest> {

    /**
     * 查询原位实验列表
     *
     * @param zkInsituTestQuery 原位实验查询
     * @return 原位实验集合
     */
    List<ZkInsituTest> selectZkInsituTestList(ZkInsituTestQuery zkInsituTestQuery);

    int saveInsituTest(ZkInsituTest zkInsituTest);

    int updateAndVerify(ZkInsituTest zkInsituTest);

    Map<String, Integer> getTestWithType(String projectId, String groupBy);
}
