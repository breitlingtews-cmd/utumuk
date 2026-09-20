package com.utum.system.domain.bo;

import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024/4/29-15:51
 * @description : 项目文件移动
 **/
@Data
public class ProjectFileMove {
    private String belongProjectId;
    private String fromFileFullPath;
    private String toFileFullPath;
}
