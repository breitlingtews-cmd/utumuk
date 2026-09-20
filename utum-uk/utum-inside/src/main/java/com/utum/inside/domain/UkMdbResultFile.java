package com.utum.inside.domain;

import com.utum.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 成果数据同步批次记录。
 *
 * <p>保留类名是为了兼容原成果数据页面的列表返回结构。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UkMdbResultFile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String id;

    private String projectId;

    private String originalFileName;

    private String filePath;

    private Long fileSize;

    private Integer boreholeCount;

    private Integer isLatest;
}
