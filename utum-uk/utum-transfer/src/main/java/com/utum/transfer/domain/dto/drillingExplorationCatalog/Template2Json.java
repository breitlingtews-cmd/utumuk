package com.utum.transfer.domain.dto.drillingExplorationCatalog;

import lombok.Getter;

/**
 * @author: lu
 * @date: 2022/7/15 11:57
 *
 * @description: 临时存几个已有的json
 */
@Getter
public enum Template2Json {
    T1("岩土工程地质钻探编录","{\n" +
            "  \"endRow\": [\n" +
            "    {\n" +
            "      \"childNode\": [\n" +
//            "        {\n" +
//            "          \"dataLength\": 0.1,\n" +
//            "          \"label\": \"钻探机长\",\n" +
//            "          \"labelLength\": 0.1,\n" +
//            "          \"sqlCondition\": \"zk_open_hole.borehole_id = UP!!zkDesignId!!\",\n" +
//            "          \"sqlField\": \"rig_captain\",\n" +
//            "          \"sqlTable\": \"zk_open_hole\"\n" +
//            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"label\": \"编录人\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"sys_user.user_id = UP!!userId!!\",\n" +
            "          \"sqlField\": \"nick_name\",\n" +
            "          \"sqlTable\": \"sys_user\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"dataType\": \"IMAGE\",\n" +
            "          \"label\": \"\",\n" +
            "          \"labelLength\": 0,\n" +
            "          \"sqlCondition\": \"sys_user.user_id = UP!!userId!!\",\n" +
            "          \"sqlField\": \"user_sign\",\n" +
            "          \"sqlTable\": \"sys_user\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"label\": \"检查人\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"sys_user.user_id = UP!!userId!!\",\n" +
            "          \"sqlField\": \"nick_name\",\n" +
            "          \"sqlTable\": \"sys_user\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"dataType\": \"IMAGE\",\n" +
            "          \"label\": \"\",\n" +
            "          \"labelLength\": 0,\n" +
            "          \"sqlCondition\": \"sys_user.user_id = UP!!userId!!\",\n" +
            "          \"sqlField\": \"user_sign\",\n" +
            "          \"sqlTable\": \"sys_user\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"size\": 4\n" +
            "    }\n" +
            "  ],\n" +
            "  \"startRow\": [\n" +
            "    {\n" +
            "      \"childNode\": [\n" +
            "        {\n" +
            "          \"dataLength\": 0.3,\n" +
            "          \"label\": \"工程名称:\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"uk_project.id = UP!!projectId!!\",\n" +
            "          \"sqlField\": \"project_name\",\n" +
            "          \"sqlTable\": \"uk_project\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.2,\n" +
            "          \"label\": \"开孔时间:\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_open_hole.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"to_char(zk_open_hole.create_time, 'YYYY年MM月DD日')\",\n" +
            "          \"sqlTable\": \"zk_open_hole\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.2,\n" +
            "          \"label\": \"初见水位:\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_water_level.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"CONCAT(first_water_level, ' m')\",\n" +
            "          \"sqlTable\": \"zk_water_level\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"size\": 3\n" +
            "    },\n" +
            "    {\n" +
            "      \"childNode\": [\n" +
            "        {\n" +
            "          \"dataLength\": 0.3,\n" +
            "          \"label\": \"钻孔编号:\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_design.id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"borehole_code\",\n" +
            "          \"sqlTable\": \"zk_design\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.2,\n" +
            "          \"label\": \"终孔时间：\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_ending_info.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"to_char(zk_ending_info.ending_time, 'YYYY年MM月DD日')\",\n" +
            "          \"sqlTable\": \"zk_ending_info\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.2,\n" +
            "          \"label\": \"稳定水位:\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_water_level.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"CONCAT(stable_water_level, ' m')\",\n" +
            "          \"sqlTable\": \"zk_water_level\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"size\": 3\n" +
            "    }\n" +
            "  ],\n" +
            "  \"table\": {\n" +
            "    \"conditionF\": \"zk_stratum_description LEFT JOIN zk_insitu_test ON zk_insitu_test.bottom_depth > zk_stratum_description.stratum_top_depth AND zk_insitu_test.bottom_depth < zk_stratum_description.stratum_bottom_depth AND zk_insitu_test.borehole_id = zk_stratum_description.borehole_id LEFT JOIN zk_sampling ON zk_sampling.bottom_depth > zk_stratum_description.stratum_top_depth AND zk_sampling.bottom_depth < zk_stratum_description.stratum_bottom_depth AND zk_sampling.borehole_id = zk_stratum_description.borehole_id\",\n" +
            "    \"conditionW\": \"zk_stratum_description.borehole_id = UP!!zkDesignId!!\",\n" +
            "    \"leafCount\": 17,\n" +
            "    \"pre\": \"\",\n" +
            "    \"tableElList\": [\n" +
//            "      {\n" +
//            "        \"colspan\": 1,\n" +
//            "        \"index\": 1,\n" +
//            "        \"isLeafNode\": true,\n" +
//            "        \"label\": \"回次编号\",\n" +
//            "        \"length\": 0.05,\n" +
//            "        \"rowspan\": 2,\n" +
//            "        \"sqlField\": \"row_number() OVER ()\"\n" +
//            "      },\n" +
//            "      {\n" +
//            "        \"colspan\": 1,\n" +
//            "        \"index\": 2,\n" +
//            "        \"isLeafNode\": true,\n" +
//            "        \"label\": \"起止深度\\nm-m\",\n" +
//            "        \"length\": 0.1,\n" +
//            "        \"rowspan\": 2,\n" +
//            "        \"sqlField\": \"CONCAT(zk_stratum_description.stratum_top_depth, '-', zk_stratum_description.stratum_bottom_depth)\"\n" +
//            "      },\n" +
            "      {\n" +
            "        \"childEls\": [\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 1,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"地层编号\",\n" +
            "        \"length\": 0.05,\n" +
            "        \"rowspan\": 1,\n" +
            "        \"sqlField\": \"zk_stratum_description.stratum_code\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 2,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"起止深度\\nm-m\",\n" +
            "        \"length\": 0.1,\n" +
            "        \"rowspan\": 1,\n" +
            "        \"sqlField\": \"CONCAT(zk_stratum_description.stratum_top_depth, '-', zk_stratum_description.stratum_bottom_depth)\"\n" +
            "      },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 3,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"成因\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_stratum_description.geological_origin\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 4,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"采取率\\n%\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_stratum_description.recovery_ratio\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 5,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"岩土名称\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_stratum_description.stratum_name\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 6,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"颜色\",\n" +
            "            \"length\": 0.1,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_stratum_description.stratum_color\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 7,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"状态\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_stratum_description.stratum_status\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 8,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"湿度\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_stratum_description.stratum_humidity\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 9,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"现场描述\",\n" +
            "            \"length\": 0.25,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_stratum_description.description\"\n" +
            "          }\n" +
            "        ],\n" +
            "        \"colspan\": 9,\n" +
            "        \"index\": 1,\n" +
            "        \"isLeafNode\": false,\n" +
            "        \"label\": \"地层描述\",\n" +
            "        \"length\": 0.5,\n" +
            "        \"rowspan\": 1\n" +
            "      },\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 10,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"是否变层\",\n" +
            "        \"length\": 0.05,\n" +
            "        \"rowspan\": 2,\n" +
            "        \"sqlField\": \"(CASE zk_stratum_description.stratum_is_change WHEN 0 THEN '否' WHEN 1 THEN '是' END)\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"childEls\": [\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 11,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"编号\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_sampling.sampling_code\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 12,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"类型\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_sampling.sampling_type\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 13,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"采样深度\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"CASE \n" +
            "    WHEN zk_sampling.top_depth IS NOT NULL AND zk_sampling.bottom_depth IS NOT NULL THEN \n" +
            "        CONCAT(zk_sampling.top_depth, '-', zk_sampling.bottom_depth)\n" +
            "    ELSE \n" +
            "        NULL\n" +
            "END\"\n" +
//            "            \"sqlField\": \"CONCAT(zk_sampling.top_depth, '-', zk_sampling.bottom_depth)\"\n" +
            "          }\n" +
            "        ],\n" +
            "        \"colspan\": 3,\n" +
            "        \"index\": 11,\n" +
            "        \"isLeafNode\": false,\n" +
            "        \"label\": \"采样\",\n" +
            "        \"length\": 0.1,\n" +
            "        \"rowspan\": 1\n" +
            "      },\n" +
            "      {\n" +
            "        \"childEls\": [\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 14,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"类型\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_insitu_test.test_type\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 15,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"试验深度\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \" CASE \n" +
            "    WHEN zk_insitu_test.bottom_depth IS NOT NULL AND zk_insitu_test.top_depth IS NOT NULL AND zk_insitu_test.test_type LIKE '%标贯%' THEN \n" +
            "        CASE \n" +
            "            WHEN zk_insitu_test.bottom_depth - zk_insitu_test.top_depth > 0.3 THEN \n" +
            "                CONCAT(\n" +
            "                    ROUND(zk_insitu_test.bottom_depth - 0.3, 2), \n" +
            "                    '-', \n" +
            "                    zk_insitu_test.bottom_depth\n" +
            "                )\n" +
            "            ELSE \n" +
            "                CONCAT(\n" +
            "                    zk_insitu_test.top_depth, \n" +
            "                    '-', \n" +
            "                    zk_insitu_test.bottom_depth\n" +
            "                )\n" +
            "        END\n" +
            "    ELSE \n" +
            "        NULL\n" +
            "END\"\n" +
//            "            \"sqlField\": \" CONCAT(zk_insitu_test.top_depth, '-', zk_insitu_test.bottom_depth)\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 16,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"击数\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_insitu_test.blow_count\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 17,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"总击数\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_insitu_test.total_blow_count\"\n" +
            "          }\n" +
            "        ],\n" +
            "        \"colspan\": 4,\n" +
            "        \"index\": 14,\n" +
            "        \"isLeafNode\": false,\n" +
            "        \"label\": \"原位实验\",\n" +
            "        \"length\": 0.2,\n" +
            "        \"rowspan\": 1\n" +
            "      }\n" +
            "    ]\n" +
            "  },\n" +
            "  \"templateType\": \"pdf-A4-90\",\n" +
            "  \"title\": \"岩土工程地质钻探编录表（土）\",\n" +
            "  \"titleFontSize\": 20\n" +
            "}\n")
    ,
    T2("岩土工程钻探现场记录","{\n" +
            "  \"endRow\": [\n" +
            "    {\n" +
            "      \"childNode\": [\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"label\": \"钻探机长\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_open_hole.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"rig_captain\",\n" +
            "          \"sqlTable\": \"zk_open_hole\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"label\": \"记录员\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"sys_user.user_id = UP!!userId!!\",\n" +
            "          \"sqlField\": \"nick_name\",\n" +
            "          \"sqlTable\": \"sys_user\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"dataType\": \"IMAGE\",\n" +
            "          \"label\": \"\",\n" +
            "          \"labelLength\": 0.0,\n" +
            "          \"sqlCondition\": \"sys_user.user_id = UP!!userId!!\",\n" +
            "          \"sqlField\": \"user_sign\",\n" +
            "          \"sqlTable\": \"sys_user\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"label\": \"项目负责人\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"sys_user.user_id = UP!!userId!!\",\n" +
            "          \"sqlField\": \"nick_name\",\n" +
            "          \"sqlTable\": \"sys_user\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.1,\n" +
            "          \"dataType\": \"IMAGE\",\n" +
            "          \"label\": \"\",\n" +
            "          \"labelLength\": 0.0,\n" +
            "          \"sqlCondition\": \"sys_user.user_id = UP!!userId!!\",\n" +
            "          \"sqlField\": \"user_sign\",\n" +
            "          \"sqlTable\": \"sys_user\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"size\": 5\n" +
            "    }\n" +
            "  ],\n" +
            "  \"startRow\": [\n" +
            "    {\n" +
            "      \"childNode\": [\n" +
            "        {\n" +
            "          \"dataLength\": 0.3,\n" +
            "          \"label\": \"工程名称：\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"uk_project.id = UP!!projectId!!\",\n" +
            "          \"sqlField\": \"project_name\",\n" +
            "          \"sqlTable\": \"uk_project\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.2,\n" +
            "          \"label\": \"开孔时间：\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_open_hole.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"to_char(zk_open_hole.create_time, 'YYYY年MM月DD日')\",\n" +
            "          \"sqlTable\": \"zk_open_hole\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.2,\n" +
            "          \"label\": \"钻机型号：\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"uk_drilling_rig.id = zk_open_hole.rig_id AND zk_open_hole.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"uk_drilling_rig.drilling_rig_type\",\n" +
            "          \"sqlTable\": \"uk_drilling_rig, zk_open_hole\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"size\": 3\n" +
            "    },\n" +
            "    {\n" +
            "      \"childNode\": [\n" +
            "        {\n" +
            "          \"dataLength\": 0.3,\n" +
            "          \"label\": \"钻孔编号：\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_design.id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"borehole_code\",\n" +
            "          \"sqlTable\": \"zk_design\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.2,\n" +
            "          \"label\": \"终孔时间：\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"zk_ending_info.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"to_char(zk_ending_info.ending_time, 'YYYY年MM月DD日')\",\n" +
            "          \"sqlTable\": \"zk_ending_info\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"dataLength\": 0.2,\n" +
            "          \"label\": \"机台高：\",\n" +
            "          \"labelLength\": 0.1,\n" +
            "          \"sqlCondition\": \"uk_drilling_rig.id = zk_open_hole.rig_id AND zk_open_hole.borehole_id = UP!!zkDesignId!!\",\n" +
            "          \"sqlField\": \"CONCAT(uk_drilling_rig.drilling_rig_height, ' m')\",\n" +
            "          \"sqlTable\": \"uk_drilling_rig, zk_open_hole\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"size\": 3\n" +
            "    }\n" +
            "  ],\n" +
            "  \"table\": {\n" +
            "    \"conditionF\": \"zk_round_trip, (SELECT 0) r\",\n" +
            "    \"conditionW\": \"zk_round_trip.borehole_id = UP!!zkDesignId!!\",\n" +
            "    \"leafCount\": 10,\n" +
            "    \"pre\": \"\",\n" +
            "    \"tableElList\": [\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 1,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"回次\\n编号\",\n" +
            "        \"length\": 0.05,\n" +
            "        \"rowspan\": 2,\n" +
            "        \"sqlField\": \"row_number() OVER ()\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 2,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"工作内容\",\n" +
            "        \"length\": 0.1,\n" +
            "        \"rowspan\": 2,\n" +
            "        \"sqlField\": \"zk_round_trip.round_trip_type\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 3,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"起止深度\\nm-m\",\n" +
            "        \"length\": 0.1,\n" +
            "        \"rowspan\": 2,\n" +
            "        \"sqlField\": \"CONCAT(zk_round_trip.start_depth, '-', zk_round_trip.ending_depth)\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"childEls\": [\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 4,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"类型\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_round_trip.drilling_tool_type\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 5,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"直径/mm\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_round_trip.drilling_tool_diameter\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"colspan\": 1,\n" +
            "            \"index\": 6,\n" +
            "            \"isLeafNode\": true,\n" +
            "            \"label\": \"长度/m\",\n" +
            "            \"length\": 0.05,\n" +
            "            \"rowspan\": 1,\n" +
            "            \"sqlField\": \"zk_round_trip.drilling_tool_length\"\n" +
            "          }\n" +
            "        ],\n" +
            "        \"colspan\": 3,\n" +
            "        \"index\": 4,\n" +
            "        \"isLeafNode\": false,\n" +
            "        \"label\": \"钻头\",\n" +
            "        \"length\": 0.15,\n" +
            "        \"rowspan\": 1\n" +
            "      },\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 7,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"钻杆长度\\nm\",\n" +
            "        \"length\": 0.1,\n" +
            "        \"rowspan\": 2,\n" +
            "        \"sqlField\": \"zk_round_trip.drill_pipe_length\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 8,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"机上余尺\\nm\",\n" +
            "        \"length\": 0.1,\n" +
            "        \"rowspan\": 2,\n" +
            "        \"sqlField\": \"zk_round_trip.drill_piper_remain_length\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 9,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"进尺\\nm\",\n" +
            "        \"length\": 0.1,\n" +
            "        \"rowspan\": 2,\n" +
            "        \"sqlField\": \"(zk_round_trip.ending_depth - zk_round_trip.start_depth)\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"colspan\": 1,\n" +
            "        \"index\": 10,\n" +
            "        \"isLeafNode\": true,\n" +
            "        \"label\": \"钻进情况记录\",\n" +
            "        \"length\": 0.3,\n" +
            "        \"rowspan\": 2,\n" +
            "        \"sqlField\": \"zk_round_trip.drilling_description\"\n" +
            "      }\n" +
            "    ]\n" +
            "  },\n" +
            "  \"templateType\": \"pdf-A4-90\",\n" +
            "  \"title\": \"岩土工程地质钻探现场记录\",\n" +
            "  \"titleFontSize\": 20\n" +
            "}\n")
    ;

    Template2Json(String name, String value) {
        this.name = name;
        this.value = value;
    }

    private String name;
    private String value;
}
