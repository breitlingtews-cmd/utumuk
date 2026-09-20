package com.utum.soiltest.service;

import com.utum.soiltest.domain.GeoSolutionCalibrationSheet;
import com.utum.soiltest.domain.GeoSolutionCalibrationResult;
import com.utum.soiltest.domain.GeoSolutionDefinition;
import com.utum.soiltest.domain.GeoSolutionPreparation;

import java.util.List;
import java.util.Date;

public interface IGeoSolutionRecordService {
    List<GeoSolutionCalibrationSheet> selectSheetList(GeoSolutionCalibrationSheet query, String projectId);

    List<GeoSolutionCalibrationSheet> selectSheetExportList(GeoSolutionCalibrationSheet query);

    GeoSolutionCalibrationSheet selectSheetById(String id, String projectId);

    GeoSolutionCalibrationSheet selectLatestCompletedSheet(String projectId, Date effectiveDate);

    List<GeoSolutionCalibrationResult> selectCalibrationResults(String solutionCode, Date effectiveDate);

    List<GeoSolutionCalibrationResult> selectLatestCalibrationResults(Date effectiveDate);

    GeoSolutionCalibrationSheet createSheet(GeoSolutionCalibrationSheet sheet, String projectId,
                                            Long operatorId, String operatorName, String username);

    GeoSolutionCalibrationSheet updateSheet(GeoSolutionCalibrationSheet sheet, String projectId, String username);

    GeoSolutionCalibrationSheet completeSheet(String id, String projectId, String username);

    GeoSolutionCalibrationSheet reopenSheet(String id, String projectId, String username);

    GeoSolutionCalibrationSheet restoreSheet(String id, String projectId, String username);

    int voidSheet(String id, String projectId, String username);

    int deleteSheet(String id, String projectId, String username);

    List<GeoSolutionDefinition> selectDefinitions(String projectId);

    int deleteCustomDefinition(String id, String username);

    int deleteCustomItem(String sheetId, String itemId, String projectId);

    List<GeoSolutionPreparation> selectPreparationList(GeoSolutionPreparation query, String projectId);

    List<GeoSolutionPreparation> selectPreparationExportList(GeoSolutionPreparation query);

    GeoSolutionPreparation selectPreparationById(String id, String projectId);

    GeoSolutionPreparation createPreparation(GeoSolutionPreparation preparation, String projectId,
                                             Long operatorId, String operatorName, String username);

    GeoSolutionPreparation updatePreparation(GeoSolutionPreparation preparation, String projectId, String username);

    int deletePreparation(String id, String projectId, String username);
}
