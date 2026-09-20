package com.utum.transfer.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author cq
 * @description 数据导出时前端传递的参数
 * @date 2024/4/28
 */
@Data
public class DataExportBo {
    /**
     * 导出类型 如理正8.5 理正9.0
     */
    @NotNull(message = "导出类型必填")
    private String type;

    /**
     * 项目id
     */
    private String projectId;

    /**
     * 钻孔id
     */
    private List<String> boreholeIds;

    /**
     * 选择导出 自定义导出时 可勾选岩土工程地质钻探编录 岩土工程钻探现场记录
     */
    private List<Integer> checkList;

    private Long userId;

    /**
     * 是否x,y坐标反转
     */
    private Boolean isCoordinateReversed;

    /**
     * 钻孔柱状图是否导出调整后数据 TRUE 是 FALSE 否
     */
    private Boolean adjustment;

   // 岩芯拍照导出类型
    private String exportType;

    /**
     * 页面尺寸 A3或A4
     */
    private String pageFormat;

    /**
     * 理正导出内容
     */
    private String lizhengContent;

    /**
     * 理正导出数据类型：standard-普通标准接口，chemical-化学试验数据
     */
    private String lizhengExportType;

    /**
     * 钻孔柱状图是否返回下载链接
     */
    private Boolean returnDownloadLink;

}
