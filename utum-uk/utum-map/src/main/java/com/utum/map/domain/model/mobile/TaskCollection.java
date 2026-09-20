package com.utum.map.domain.model.mobile;

import lombok.Data;

/**
 * @创建时间 : 2023/7/4
 * @作者 : huangboran
 * @类描述 : 移动端采集任务
 **/
@Data
public class TaskCollection {
    private long taskId;  // 任务id
    private String taskIdstr;
    private long projectId; // 项目id
    private String projectIdstr; // 项目id
    private String taskName;  //任务名称
    private String taskDesc;  // 任务描述
    private String taskCollector;  // 采集员
    private String taskWorktime; // 作业时间区间
    private String taskCrs; //坐标系
}
