package com.utum.borehole.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.utum.borehole.domain.ZkStaticExploration;
import com.utum.borehole.service.IZkStaticExplorationImportService;
import com.utum.borehole.service.IZkStaticExplorationService;
import com.utum.common.exception.base.BaseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/26
 */
@Service("singleBridgeService")
public class ZkSingleBridgeServiceImpl implements IZkStaticExplorationImportService {
    @Autowired
    IZkStaticExplorationService iZkStaticExplorationService;

    /**
     * @Description  读取文件内容，将相关数据导入到数据库
     * @param zkStaticExploration 实体
     * @param reader 文件读取流
     * @return void
     * @Author gjh
     * @Date 2024/4/28
     */
    @Override
    public void handleData(ZkStaticExploration zkStaticExploration, BufferedReader reader) throws IOException {
        List<Double> arrayDepth2 = new ArrayList<>();
        List<Double> arrayPs = new ArrayList<>();
        String tempStr;
        while ((tempStr = reader.readLine()) != null) {
            String[] newStr = tempStr.split("\\s+");
            if (newStr.length < 2) { // 检查是否每行都至少有两个元素
                continue; // 如果不是，跳过此行
            }
            try {
                // 试图将字符串转换为double，如果包含无效数据，跳过此行
                Double depth = Double.valueOf(newStr[0]);
                Double ps = Double.valueOf(newStr[1]);
                arrayDepth2.add(depth);
                arrayPs.add(ps);
            } catch (NumberFormatException e) {
                // 如果转换失败，跳过这行数据
                continue;
            }
        }
        if (arrayDepth2.isEmpty() || arrayPs.isEmpty() || arrayDepth2.size() != arrayPs.size()) {
            throw new BaseException("数据错误或长度不一致");
        }
        Map<String, Object> depthPcMap = new HashMap<>();
        depthPcMap.put("Depth", arrayDepth2);
        depthPcMap.put("Ps", arrayPs);

        String Ps = JSONObject.toJSONString(depthPcMap);
        zkStaticExploration.setPenetrationResistance(Ps);
        zkStaticExploration.setFileType("单列");
        iZkStaticExplorationService.saveExplorationData(zkStaticExploration);
    }
}
