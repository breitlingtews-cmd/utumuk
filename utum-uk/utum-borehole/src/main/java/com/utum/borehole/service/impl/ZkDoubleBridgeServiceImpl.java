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
@Service("doubleBridgeService")
public class ZkDoubleBridgeServiceImpl implements IZkStaticExplorationImportService {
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
        List<Double> arrayDepth3 = new ArrayList<>();
        List<Double> arrayQc = new ArrayList<>();
        List<Double> arrayFs = new ArrayList<>();
        String tempStr;
        while ((tempStr = reader.readLine()) != null) {
            String[] newStr = tempStr.split("\\s+");
            if (newStr.length < 3) { // 检查是否每行都至少有三个元素
                continue; // 如果不是，跳过此行
            }
            try {
                // 试图将字符串转换为double，如果包含无效数据，跳过此行
                Double depth = Double.valueOf(newStr[0]);
                Double qc = Double.valueOf(newStr[1]);
                Double fs = Double.valueOf(newStr[2]);
                arrayDepth3.add(depth);
                arrayQc.add(qc);
                arrayFs.add(fs);
            } catch (NumberFormatException e) {
                // 如果转换失败，跳过这行数据
                continue;
            }
        }
        if (arrayDepth3.isEmpty() || arrayQc.isEmpty() || arrayFs.isEmpty() ||
                arrayDepth3.size() != arrayQc.size() || arrayDepth3.size() != arrayFs.size()) {
            throw new BaseException("数据错误或长度不一致");
        }
        // 组合 arrayDepth3 和 arrayQc，以及 arrayDepth3 和 arrayFs
        Map<String, Object> depthQcMap = new HashMap<>();
        depthQcMap.put("Depth", arrayDepth3);
        depthQcMap.put("Qc", arrayQc);

        Map<String, Object> depthFsMap = new HashMap<>();
        depthFsMap.put("Depth", arrayDepth3);
        depthFsMap.put("Fs", arrayFs);

        String Qc = JSONObject.toJSONString(depthQcMap);
        String Fs = JSONObject.toJSONString(depthFsMap);

        zkStaticExploration.setPusherResistance(Qc);
        zkStaticExploration.setSidewallFriction(Fs);
        zkStaticExploration.setFileType("单列");
        iZkStaticExplorationService.saveExplorationData(zkStaticExploration);
    }
}
