package com.utum.project.domain.bo;

import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024/5/13-12:10
 * @description : 用户查询
 **/
@Data
public class UserSearchBo {
    private String searchText;
    private Long deptId;
}
