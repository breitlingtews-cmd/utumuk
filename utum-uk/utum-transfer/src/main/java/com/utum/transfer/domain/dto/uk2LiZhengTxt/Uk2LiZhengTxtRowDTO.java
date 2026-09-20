package com.utum.transfer.domain.dto.uk2LiZhengTxt;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author cq
 * @description 理正行数据
 * @date 2024/4/29
 */
@Data
public class Uk2LiZhengTxtRowDTO {

    //类别
    private String category;

    // 行前缀，理正标准支持 #类别# 和 %类别%
    private String rowPrefix = "#";

    //行信息
    private Map<Integer, String> map = new HashMap<>();

    //子信息
    private List<Uk2LiZhengTxtRowDTO> children = new ArrayList<>();
}
