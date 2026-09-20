package com.utum.transfer.service;

import com.utum.transfer.domain.bo.DataExportBo;

import javax.servlet.http.HttpServletResponse;

/**
 * @author cq
 * @Description: 数据导出通用接口
 * @date 2024/4/28
 */
public interface IDataExportService {
    void run(DataExportBo dataExportBo, HttpServletResponse response);
}
