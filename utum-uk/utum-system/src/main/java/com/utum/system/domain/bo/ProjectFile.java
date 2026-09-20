package com.utum.system.domain.bo;

import lombok.Data;

/**
 * @创建时间 : 2024/4/29-15:34
 * @作者 : huangboran
 * @类描述 : 项目文件
 **/
@Data
public class ProjectFile {
    private String belongProjectId;
    private String filePath;
    private String fileName;
}
