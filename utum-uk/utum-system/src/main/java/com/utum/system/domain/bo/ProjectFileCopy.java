package com.utum.system.domain.bo;

import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024/4/29-15:51
 * @description : 项目文件复制
 **/
@Data
public class ProjectFileCopy {
    private String belongProjectId;
    private String fromFileFullPath;
    private String toFileFullPath;
}
