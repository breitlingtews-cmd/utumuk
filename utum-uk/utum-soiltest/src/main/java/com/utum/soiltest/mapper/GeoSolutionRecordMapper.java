package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.GeoSolutionCalibrationItem;
import com.utum.soiltest.domain.GeoSolutionCalibrationResult;
import com.utum.soiltest.domain.GeoSolutionCalibrationSheet;
import com.utum.soiltest.domain.GeoSolutionCalibrationTrial;
import com.utum.soiltest.domain.GeoSolutionDefinition;
import com.utum.soiltest.domain.GeoSolutionPreparation;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Date;

public interface GeoSolutionRecordMapper {
    List<GeoSolutionDefinition> selectActiveDefinitions();

    GeoSolutionDefinition selectDefinitionById(String id);

    GeoSolutionDefinition selectDefinitionByName(String solutionName);

    int insertDefinition(GeoSolutionDefinition definition);

    int updateCustomDefinition(GeoSolutionDefinition definition);

    int deleteCustomDefinition(@Param("id") String id, @Param("updateBy") String updateBy);

    List<GeoSolutionCalibrationSheet> selectSheetList(GeoSolutionCalibrationSheet query);

    List<GeoSolutionCalibrationSheet> selectSheetExportList(GeoSolutionCalibrationSheet query);

    GeoSolutionCalibrationSheet selectSheetById(String id);

    List<GeoSolutionCalibrationResult> selectCalibrationResults(
            @Param("solutionCode") String solutionCode, @Param("effectiveDate") Date effectiveDate);

    List<GeoSolutionCalibrationResult> selectLatestCalibrationResults(@Param("effectiveDate") Date effectiveDate);

    GeoSolutionCalibrationResult selectLatestCalibrationResultByCode(
            @Param("solutionCode") String solutionCode, @Param("effectiveDate") Date effectiveDate);

    int insertSheet(GeoSolutionCalibrationSheet sheet);

    int updateSheet(GeoSolutionCalibrationSheet sheet);

    int updateSheetProgress(@Param("id") String id, @Param("completedCount") int completedCount,
                            @Param("itemCount") int itemCount);

    int updateSheetStatus(@Param("id") String id, @Param("status") String status,
                          @Param("updateBy") String updateBy);

    int deleteSheet(@Param("id") String id, @Param("updateBy") String updateBy);

    List<GeoSolutionCalibrationItem> selectItemsBySheetId(String sheetId);

    GeoSolutionCalibrationItem selectItemById(String id);

    int insertItem(GeoSolutionCalibrationItem item);

    int updateItem(GeoSolutionCalibrationItem item);

    int deleteItem(String id);

    List<GeoSolutionCalibrationTrial> selectTrialsByItemId(String itemId);

    int insertTrial(GeoSolutionCalibrationTrial trial);

    int updateTrial(GeoSolutionCalibrationTrial trial);

    List<GeoSolutionPreparation> selectPreparationList(GeoSolutionPreparation query);

    List<GeoSolutionPreparation> selectPreparationExportList(GeoSolutionPreparation query);

    GeoSolutionPreparation selectPreparationById(String id);

    int insertPreparation(GeoSolutionPreparation preparation);

    int updatePreparation(GeoSolutionPreparation preparation);

    int deletePreparation(@Param("id") String id, @Param("updateBy") String updateBy);
}
