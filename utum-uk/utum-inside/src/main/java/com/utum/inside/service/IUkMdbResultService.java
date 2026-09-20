package com.utum.inside.service;

import com.utum.common.core.page.TableDataInfo;
import com.utum.inside.domain.UkMdbResultFile;
import com.utum.inside.domain.dto.MdbBoreholeContent;
import com.utum.inside.domain.dto.MdbResultSyncRequest;
import com.utum.inside.domain.dto.MdbResultTableViewDTO;
import com.utum.inside.domain.dto.MdbResultViewerDTO;

/**
 * MDB成果文件服务
 */
public interface IUkMdbResultService {

    TableDataInfo selectUkMdbResultFileList(UkMdbResultFile ukMdbResultFile, Integer pageNum, Integer pageSize);

    UkMdbResultFile syncUpload(MdbResultSyncRequest request) throws Exception;

    int deleteSyncBatch(String id, String requestProjectId) throws Exception;

    MdbResultSyncRequest exportSyncData(String id) throws Exception;

    MdbResultViewerDTO getViewer(String id) throws Exception;

    TableDataInfo getBoreholePage(String id, String keyword, Integer pageNum, Integer pageSize) throws Exception;

    MdbBoreholeContent getBoreholeDetail(String id, String boreholeCode) throws Exception;

    MdbResultTableViewDTO getStandardLayers(String id, String keyword, Integer pageNum, Integer pageSize) throws Exception;

    MdbResultTableViewDTO getBoreholeTable(String id, String boreholeCode, String tableType, String testType,
                                           Integer pageNum, Integer pageSize) throws Exception;
}
