package com.utum.soiltest.service.impl;

import com.utum.common.exception.ServiceException;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.GeoSolutionCalibrationItem;
import com.utum.soiltest.domain.GeoSolutionCalibrationResult;
import com.utum.soiltest.domain.GeoSolutionCalibrationSheet;
import com.utum.soiltest.domain.GeoSolutionCalibrationTrial;
import com.utum.soiltest.domain.GeoSolutionDefinition;
import com.utum.soiltest.domain.GeoSolutionPreparation;
import com.utum.soiltest.mapper.GeoSolutionRecordMapper;
import com.utum.soiltest.service.IGeoSolutionRecordService;
import com.utum.soiltest.util.StandardSolutionCalibrationCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

@Service
public class GeoSolutionRecordServiceImpl implements IGeoSolutionRecordService {
    private static final String DRAFT = "0";
    private static final String COMPLETED = "1";
    private static final String VOIDED = "2";
    private static final String UNIT_MOL_L = "MOL_L";
    private static final String UNIT_G_L = "G_L";
    private static final String UNIT_NONE = "NONE";
    private static final Pattern POSITIVE_DECIMAL_TEXT = Pattern.compile("^\\d+(?:\\.\\d+)?$");

    @Autowired
    private GeoSolutionRecordMapper mapper;

    @Override
    public List<GeoSolutionCalibrationSheet> selectSheetList(GeoSolutionCalibrationSheet query, String projectId) {
        GeoSolutionCalibrationSheet actualQuery = query == null ? new GeoSolutionCalibrationSheet() : query;
        return mapper.selectSheetList(actualQuery);
    }

    @Override
    public List<GeoSolutionCalibrationSheet> selectSheetExportList(GeoSolutionCalibrationSheet query) {
        GeoSolutionCalibrationSheet actualQuery = query == null ? new GeoSolutionCalibrationSheet() : query;
        List<GeoSolutionCalibrationSheet> sheets = mapper.selectSheetExportList(actualQuery);
        for (GeoSolutionCalibrationSheet sheet : sheets) {
            attachItems(sheet);
        }
        return sheets;
    }

    @Override
    public GeoSolutionCalibrationSheet selectSheetById(String id, String projectId) {
        GeoSolutionCalibrationSheet sheet = requireSheet(id);
        attachItems(sheet);
        return sheet;
    }

    @Override
    public GeoSolutionCalibrationSheet selectLatestCompletedSheet(String projectId, Date effectiveDate) {
        List<GeoSolutionCalibrationResult> results = selectLatestCalibrationResults(effectiveDate);
        if (results.isEmpty()) {
            return null;
        }
        GeoSolutionCalibrationSheet summary = new GeoSolutionCalibrationSheet();
        summary.setRecordName("最近有效标定浓度");
        summary.setStatus(COMPLETED);
        summary.setItemCount(results.size());
        summary.setCompletedCount(results.size());
        for (GeoSolutionCalibrationResult result : results) {
            if (summary.getCalibrationDate() == null
                    || result.getCalibrationDate().after(summary.getCalibrationDate())) {
                summary.setCalibrationDate(result.getCalibrationDate());
            }
            applySummaryResult(summary, result);
        }
        return summary;
    }

    @Override
    public List<GeoSolutionCalibrationResult> selectCalibrationResults(String solutionCode, Date effectiveDate) {
        return mapper.selectCalibrationResults(solutionCode, effectiveDate);
    }

    @Override
    public List<GeoSolutionCalibrationResult> selectLatestCalibrationResults(Date effectiveDate) {
        return mapper.selectLatestCalibrationResults(effectiveDate == null ? new Date() : effectiveDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoSolutionCalibrationSheet createSheet(GeoSolutionCalibrationSheet sheet, String projectId,
                                                   Long operatorId, String operatorName, String username) {
        if (sheet == null || sheet.getCalibrationDate() == null) {
            throw new ServiceException("标定日期不能为空");
        }

        GeoSolutionDefinition definition;
        if (StringUtils.isNotBlank(sheet.getSolutionDefinitionId())) {
            definition = mapper.selectDefinitionById(sheet.getSolutionDefinitionId());
            if (definition == null) {
                throw new ServiceException("未找到选择的标定溶液");
            }
        } else {
            String customName = StringUtils.trim(sheet.getCustomSolutionName());
            if (StringUtils.isBlank(customName)) {
                throw new ServiceException("请选择标定溶液或填写自定义溶液名称");
            }
            if (mapper.selectDefinitionByName(customName) != null) {
                throw new ServiceException("该溶液已存在，请直接从列表中选择");
            }
            definition = customDefinition(customName);
        }

        sheet.setId(IdUtils.simpleUUID());
        sheet.setProjectId(null);
        sheet.setRecordName(definition.getSolutionName());
        sheet.setOperatorId(operatorId);
        sheet.setOperatorName(operatorName);
        sheet.setStatus(DRAFT);
        sheet.setCompletedCount(0);
        sheet.setItemCount(1);
        sheet.setVersion(1);
        sheet.setCreateBy(username);
        sheet.setUpdateBy(username);
        mapper.insertSheet(sheet);

        GeoSolutionCalibrationItem item = insertItemFromDefinition(sheet.getId(), definition);
        if ("NAOH".equals(item.getSolutionCode())) {
            GeoSolutionCalibrationResult hcl = mapper.selectLatestCalibrationResultByCode(
                    "HCL", sheet.getCalibrationDate());
            BigDecimal hclResult = hcl == null ? null : hcl.getAverageResult();
            item.setReferenceConcentrationAuto(hclResult);
            item.setReferenceConcentration(hclResult);
            mapper.updateItem(item);
        }
        return selectSheetById(sheet.getId(), projectId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoSolutionCalibrationSheet updateSheet(GeoSolutionCalibrationSheet input, String projectId, String username) {
        if (input == null || StringUtils.isBlank(input.getId())) {
            throw new ServiceException("标定记录ID不能为空");
        }
        GeoSolutionCalibrationSheet stored = requireSheet(input.getId());
        requireDraft(stored);
        if (input.getCalibrationDate() == null) {
            throw new ServiceException("标定日期不能为空");
        }

        boolean calibrationDateChanged = !Objects.equals(stored.getCalibrationDate(), input.getCalibrationDate());
        stored.setCalibrationDate(input.getCalibrationDate());
        stored.setRemark(input.getRemark());
        stored.setUpdateBy(username);
        stored.setVersion(input.getVersion() == null ? stored.getVersion() : input.getVersion());

        List<GeoSolutionCalibrationItem> storedItems = mapper.selectItemsBySheetId(stored.getId());
        Map<String, GeoSolutionCalibrationItem> inputById = new HashMap<>();
        Map<String, GeoSolutionCalibrationItem> inputByCode = new HashMap<>();
        if (input.getItems() != null) {
            for (GeoSolutionCalibrationItem item : input.getItems()) {
                if (StringUtils.isNotBlank(item.getId())) {
                    inputById.put(item.getId(), item);
                }
                if (StringUtils.isNotBlank(item.getSolutionCode())) {
                    inputByCode.put(item.getSolutionCode(), item);
                }
            }
        }

        storedItems.sort(Comparator.comparingInt(item -> "HCL".equals(item.getSolutionCode()) ? 0 : 1));
        BigDecimal hclAverage = null;
        boolean legacyCombinedRecord = storedItems.size() > 1;
        for (GeoSolutionCalibrationItem storedItem : storedItems) {
            GeoSolutionCalibrationItem itemInput = inputById.get(storedItem.getId());
            if (itemInput == null) {
                itemInput = inputByCode.get(storedItem.getSolutionCode());
            }
            applyEditableValues(storedItem, itemInput);

            if ("NAOH".equals(storedItem.getSolutionCode())) {
                if (!"1".equals(storedItem.getReferenceConcentrationOverridden())) {
                    BigDecimal automaticReference = hclAverage;
                    if (!legacyCombinedRecord) {
                        automaticReference = storedItem.getReferenceConcentrationAuto();
                        if (calibrationDateChanged || automaticReference == null) {
                            GeoSolutionCalibrationResult latestHcl = mapper.selectLatestCalibrationResultByCode(
                                    "HCL", stored.getCalibrationDate());
                            automaticReference = latestHcl == null ? null : latestHcl.getAverageResult();
                        }
                    }
                    storedItem.setReferenceConcentrationAuto(automaticReference);
                    storedItem.setReferenceConcentration(automaticReference);
                }
            }

            StandardSolutionCalibrationCalculator.calculate(storedItem);
            if ("HCL".equals(storedItem.getSolutionCode())) {
                hclAverage = storedItem.getAverageResult();
            }
        }

        if (storedItems.size() == 1) {
            stored.setRecordName(storedItems.get(0).getSolutionName());
        } else if (StringUtils.isNotBlank(input.getRecordName())) {
            stored.setRecordName(input.getRecordName());
        }
        if (StringUtils.isBlank(stored.getRecordName())) {
            throw new ServiceException("标定溶液名称不能为空");
        }
        if (mapper.updateSheet(stored) == 0) {
            throw new ServiceException("记录已被其他用户修改，请刷新后重试");
        }
        for (GeoSolutionCalibrationItem storedItem : storedItems) {
            persistItem(storedItem);
        }
        updateProgress(stored.getId());
        return selectSheetById(stored.getId(), projectId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoSolutionCalibrationSheet completeSheet(String id, String projectId, String username) {
        GeoSolutionCalibrationSheet sheet = requireSheet(id);
        requireDraft(sheet);
        attachItems(sheet);
        if (sheet.getItems() == null || sheet.getItems().isEmpty()) {
            throw new ServiceException("标定记录没有溶液数据");
        }
        for (GeoSolutionCalibrationItem item : sheet.getItems()) {
            validateRecordConcentrations(item);
            if (!COMPLETED.equals(item.getStatus()) || item.getAverageResult() == null) {
                throw new ServiceException(item.getSolutionName() + "尚未录入完整的3个平行样");
            }
            if (!"1".equals(item.getBuiltIn())) {
                validateCustomItem(item);
                persistCustomDefinition(item, username);
            }
        }
        mapper.updateSheetProgress(id, sheet.getItems().size(), sheet.getItems().size());
        mapper.updateSheetStatus(id, COMPLETED, username);
        return selectSheetById(id, projectId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoSolutionCalibrationSheet reopenSheet(String id, String projectId, String username) {
        GeoSolutionCalibrationSheet sheet = requireSheet(id);
        if (VOIDED.equals(sheet.getStatus())) {
            throw new ServiceException("已作废的标定记录请先恢复有效状态");
        }
        if (!DRAFT.equals(sheet.getStatus())) {
            mapper.updateSheetStatus(id, DRAFT, username);
        }
        return selectSheetById(id, projectId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoSolutionCalibrationSheet restoreSheet(String id, String projectId, String username) {
        GeoSolutionCalibrationSheet sheet = requireSheet(id);
        if (!VOIDED.equals(sheet.getStatus())) {
            throw new ServiceException("只有已作废的标定记录可以恢复");
        }
        mapper.updateSheetStatus(id, DRAFT, username);
        return selectSheetById(id, projectId);
    }

    @Override
    public int voidSheet(String id, String projectId, String username) {
        GeoSolutionCalibrationSheet sheet = requireSheet(id);
        if (VOIDED.equals(sheet.getStatus())) {
            return 1;
        }
        return mapper.updateSheetStatus(id, VOIDED, username);
    }

    @Override
    public int deleteSheet(String id, String projectId, String username) {
        GeoSolutionCalibrationSheet sheet = requireSheet(id);
        if (COMPLETED.equals(sheet.getStatus())) {
            throw new ServiceException("已完成的标定记录不能删除，可先作废");
        }
        return mapper.deleteSheet(id, username);
    }

    @Override
    public List<GeoSolutionDefinition> selectDefinitions(String projectId) {
        return mapper.selectActiveDefinitions();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteCustomDefinition(String id, String username) {
        GeoSolutionDefinition definition = mapper.selectDefinitionById(id);
        if (definition == null) {
            throw new ServiceException("未找到要删除的自定义溶液");
        }
        if ("1".equals(definition.getBuiltIn())) {
            throw new ServiceException("系统预置溶液不能删除");
        }
        int rows = mapper.deleteCustomDefinition(id, username);
        if (rows == 0) {
            throw new ServiceException("自定义溶液删除失败，请刷新后重试");
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteCustomItem(String sheetId, String itemId, String projectId) {
        GeoSolutionCalibrationSheet sheet = requireSheet(sheetId);
        requireDraft(sheet);
        GeoSolutionCalibrationItem item = mapper.selectItemById(itemId);
        if (item == null || !sheetId.equals(item.getSheetId())) {
            throw new ServiceException("未找到要删除的溶液");
        }
        if ("1".equals(item.getBuiltIn())) {
            throw new ServiceException("系统预置溶液不能删除");
        }
        int rows = mapper.deleteItem(itemId);
        updateProgress(sheetId);
        return rows;
    }

    @Override
    public List<GeoSolutionPreparation> selectPreparationList(GeoSolutionPreparation query, String projectId) {
        GeoSolutionPreparation actualQuery = query == null ? new GeoSolutionPreparation() : query;
        return mapper.selectPreparationList(actualQuery);
    }

    @Override
    public List<GeoSolutionPreparation> selectPreparationExportList(GeoSolutionPreparation query) {
        GeoSolutionPreparation actualQuery = query == null ? new GeoSolutionPreparation() : query;
        return mapper.selectPreparationExportList(actualQuery);
    }

    @Override
    public GeoSolutionPreparation selectPreparationById(String id, String projectId) {
        GeoSolutionPreparation preparation = mapper.selectPreparationById(id);
        if (preparation == null) {
            throw new ServiceException("未找到溶液配制记录");
        }
        return preparation;
    }

    @Override
    public GeoSolutionPreparation createPreparation(GeoSolutionPreparation preparation, String projectId,
                                                    Long operatorId, String operatorName, String username) {
        normalizePreparation(preparation);
        validatePreparation(preparation);
        preparation.setId(IdUtils.simpleUUID());
        preparation.setProjectId(null);
        preparation.setOperatorId(operatorId);
        preparation.setOperatorName(operatorName);
        preparation.setCreateBy(username);
        preparation.setUpdateBy(username);
        mapper.insertPreparation(preparation);
        return mapper.selectPreparationById(preparation.getId());
    }

    @Override
    public GeoSolutionPreparation updatePreparation(GeoSolutionPreparation input, String projectId, String username) {
        if (input == null || StringUtils.isBlank(input.getId())) {
            throw new ServiceException("溶液配制记录ID不能为空");
        }
        GeoSolutionPreparation stored = selectPreparationById(input.getId(), projectId);
        normalizePreparation(input);
        validatePreparation(input);
        stored.setPreparationDate(input.getPreparationDate());
        stored.setSolutionName(input.getSolutionName());
        stored.setPreparedConcentration(input.getPreparedConcentration());
        stored.setConcentrationUnit(input.getConcentrationUnit());
        stored.setStandardized(input.getStandardized());
        stored.setStandardizedConcentration(input.getStandardizedConcentration());
        stored.setRemark(input.getRemark());
        stored.setUpdateBy(username);
        mapper.updatePreparation(stored);
        return mapper.selectPreparationById(stored.getId());
    }

    @Override
    public int deletePreparation(String id, String projectId, String username) {
        selectPreparationById(id, projectId);
        return mapper.deletePreparation(id, username);
    }

    private void attachItems(GeoSolutionCalibrationSheet sheet) {
        List<GeoSolutionCalibrationItem> items = mapper.selectItemsBySheetId(sheet.getId());
        for (GeoSolutionCalibrationItem item : items) {
            item.setTrials(mapper.selectTrialsByItemId(item.getId()));
        }
        sheet.setItems(items);
    }

    private GeoSolutionCalibrationItem insertItemFromDefinition(String sheetId, GeoSolutionDefinition definition) {
        GeoSolutionCalibrationItem item = new GeoSolutionCalibrationItem();
        item.setId(IdUtils.simpleUUID());
        item.setSheetId(sheetId);
        item.setSolutionDefinitionId(definition.getId());
        item.setSolutionCode(definition.getSolutionCode());
        item.setSolutionName(definition.getSolutionName());
        item.setNominalConcentration(definition.getNominalConcentration());
        item.setReferenceSolutionName(definition.getReferenceSolutionName());
        item.setReferenceSourceCode(definition.getReferenceSourceCode());
        item.setReferenceConcentration(definition.getReferenceConcentration());
        item.setReferenceConcentrationOverridden("0");
        item.setReferenceVolume(definition.getReferenceVolume());
        item.setFormulaFactor(definition.getFormulaFactor());
        item.setBuiltIn(definition.getBuiltIn());
        item.setStatus(DRAFT);
        item.setSortOrder(definition.getSortOrder());
        item.setRemark(definition.getRemark());
        mapper.insertItem(item);

        List<GeoSolutionCalibrationTrial> trials = new ArrayList<>();
        for (int trialNo = 1; trialNo <= 3; trialNo++) {
            GeoSolutionCalibrationTrial trial = new GeoSolutionCalibrationTrial();
            trial.setId(IdUtils.simpleUUID());
            trial.setItemId(item.getId());
            trial.setTrialNo(trialNo);
            mapper.insertTrial(trial);
            trials.add(trial);
        }
        item.setTrials(trials);
        return item;
    }

    private void applyEditableValues(GeoSolutionCalibrationItem stored, GeoSolutionCalibrationItem input) {
        List<GeoSolutionCalibrationTrial> storedTrials = mapper.selectTrialsByItemId(stored.getId());
        Map<Integer, GeoSolutionCalibrationTrial> inputTrials = new HashMap<>();
        if (input != null && input.getTrials() != null) {
            for (GeoSolutionCalibrationTrial trial : input.getTrials()) {
                if (trial.getTrialNo() != null) {
                    inputTrials.put(trial.getTrialNo(), trial);
                }
            }
        }
        if (input != null) {
            for (GeoSolutionCalibrationTrial trial : storedTrials) {
                GeoSolutionCalibrationTrial trialInput = inputTrials.get(trial.getTrialNo());
                trial.setStandardVolume(trialInput == null ? null : trialInput.getStandardVolume());
            }
        }
        stored.setTrials(storedTrials);
        stored.setRemark(input == null ? stored.getRemark() : input.getRemark());

        if (input != null) {
            stored.setNominalConcentration(input.getNominalConcentration());
            stored.setReferenceVolume(input.getReferenceVolume());
            if (!"NAOH".equals(stored.getSolutionCode())) {
                stored.setReferenceConcentration(input.getReferenceConcentration());
            }
            if (!"1".equals(stored.getBuiltIn())) {
                stored.setSolutionName(StringUtils.trim(input.getSolutionName()));
                stored.setReferenceSolutionName(StringUtils.trim(input.getReferenceSolutionName()));
                stored.setFormulaFactor(input.getFormulaFactor());
            }
        }

        if ("NAOH".equals(stored.getSolutionCode()) && input != null
                && "1".equals(input.getReferenceConcentrationOverridden())) {
            if (input.getReferenceConcentration() == null
                    || input.getReferenceConcentration().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ServiceException("NaOH手工覆盖的基准浓度必须大于0");
            }
            stored.setReferenceConcentrationOverridden("1");
            stored.setReferenceConcentration(input.getReferenceConcentration());
        } else if ("NAOH".equals(stored.getSolutionCode())) {
            stored.setReferenceConcentrationOverridden("0");
        }
    }

    private void persistItem(GeoSolutionCalibrationItem item) {
        mapper.updateItem(item);
        for (GeoSolutionCalibrationTrial trial : item.getTrials()) {
            mapper.updateTrial(trial);
        }
    }

    private void updateProgress(String sheetId) {
        List<GeoSolutionCalibrationItem> items = mapper.selectItemsBySheetId(sheetId);
        int completed = 0;
        for (GeoSolutionCalibrationItem item : items) {
            if (COMPLETED.equals(item.getStatus())) {
                completed++;
            }
        }
        mapper.updateSheetProgress(sheetId, completed, items.size());
    }

    private GeoSolutionCalibrationSheet requireSheet(String id) {
        GeoSolutionCalibrationSheet sheet = mapper.selectSheetById(id);
        if (sheet == null) {
            throw new ServiceException("未找到标准溶液标定记录");
        }
        return sheet;
    }

    private GeoSolutionDefinition customDefinition(String solutionName) {
        GeoSolutionDefinition definition = new GeoSolutionDefinition();
        definition.setSolutionCode("CUSTOM_" + IdUtils.simpleUUID());
        definition.setSolutionName(solutionName);
        definition.setReferenceVolume(BigDecimal.TEN);
        definition.setFormulaFactor(BigDecimal.ONE);
        definition.setAllowReferenceOverride("0");
        definition.setBuiltIn("0");
        definition.setSortOrder(1000);
        return definition;
    }

    private void validateCustomItem(GeoSolutionCalibrationItem item) {
        if (StringUtils.isBlank(item.getSolutionName()) || StringUtils.isBlank(item.getReferenceSolutionName())) {
            throw new ServiceException("自定义溶液的标准溶液名称和基准溶液名称不能为空");
        }
        requirePositive(item.getReferenceVolume(), "自定义溶液V基");
        requirePositive(item.getFormulaFactor(), "自定义溶液计算系数");
    }

    private void validateRecordConcentrations(GeoSolutionCalibrationItem item) {
        String solutionName = StringUtils.isBlank(item.getSolutionName()) ? "标定溶液" : item.getSolutionName();
        requirePositive(item.getNominalConcentration(), solutionName + "的C标");
        requirePositive(item.getReferenceConcentration(), solutionName + "的C基");
        requirePositive(item.getReferenceVolume(), solutionName + "的V基");
    }

    private void persistCustomDefinition(GeoSolutionCalibrationItem item, String username) {
        GeoSolutionDefinition duplicate = mapper.selectDefinitionByName(item.getSolutionName());
        if (duplicate != null && !duplicate.getId().equals(item.getSolutionDefinitionId())) {
            throw new ServiceException("已存在同名标定溶液，请修改自定义溶液名称");
        }

        GeoSolutionDefinition definition = new GeoSolutionDefinition();
        definition.setId(item.getSolutionDefinitionId());
        definition.setSolutionCode(item.getSolutionCode());
        definition.setSolutionName(item.getSolutionName());
        definition.setNominalConcentration(item.getNominalConcentration());
        definition.setReferenceSolutionName(item.getReferenceSolutionName());
        definition.setReferenceConcentration(item.getReferenceConcentration());
        definition.setReferenceVolume(item.getReferenceVolume());
        definition.setFormulaFactor(item.getFormulaFactor());
        definition.setAllowReferenceOverride("0");
        definition.setBuiltIn("0");
        definition.setStatus("0");
        definition.setSortOrder(item.getSortOrder() == null ? 1000 : item.getSortOrder());
        definition.setCreateBy(username);
        definition.setUpdateBy(username);
        definition.setRemark(item.getRemark());

        if (StringUtils.isBlank(definition.getId())) {
            definition.setId(IdUtils.simpleUUID());
            mapper.insertDefinition(definition);
            item.setSolutionDefinitionId(definition.getId());
            mapper.updateItem(item);
        } else {
            mapper.updateCustomDefinition(definition);
        }
    }

    private void applySummaryResult(GeoSolutionCalibrationSheet summary, GeoSolutionCalibrationResult result) {
        if ("HCL".equals(result.getSolutionCode())) {
            summary.setHclResult(result.getAverageResult());
        } else if ("NAOH".equals(result.getSolutionCode())) {
            summary.setNaohResult(result.getAverageResult());
        } else if ("EDTA_2NA".equals(result.getSolutionCode())) {
            summary.setEdtaResult(result.getAverageResult());
        } else if ("AGNO3".equals(result.getSolutionCode())) {
            summary.setAgno3Result(result.getAverageResult());
        }
    }

    private void requireDraft(GeoSolutionCalibrationSheet sheet) {
        if (!DRAFT.equals(sheet.getStatus())) {
            throw new ServiceException("只有草稿状态的标定记录可以编辑");
        }
    }

    private void validatePreparation(GeoSolutionPreparation preparation) {
        if (preparation == null || preparation.getPreparationDate() == null
                || StringUtils.isBlank(preparation.getSolutionName())) {
            throw new ServiceException("配制日期和溶液名称不能为空");
        }
        if (!UNIT_MOL_L.equals(preparation.getConcentrationUnit())
                && !UNIT_G_L.equals(preparation.getConcentrationUnit())
                && !UNIT_NONE.equals(preparation.getConcentrationUnit())) {
            throw new ServiceException("请选择有效的浓度单位");
        }
        validateConcentrationText(preparation.getPreparedConcentration(), "配制浓度", false);
        if ("1".equals(preparation.getStandardized())) {
            validateConcentrationText(preparation.getStandardizedConcentration(), "标定浓度", true);
        }
    }

    private void normalizePreparation(GeoSolutionPreparation preparation) {
        if (preparation == null) {
            return;
        }
        preparation.setPreparedConcentration(trimToNull(preparation.getPreparedConcentration()));
        preparation.setStandardizedConcentration(trimToNull(preparation.getStandardizedConcentration()));
        if (StringUtils.isBlank(preparation.getConcentrationUnit())) {
            preparation.setConcentrationUnit(UNIT_MOL_L);
        }
        if (UNIT_NONE.equals(preparation.getConcentrationUnit())) {
            preparation.setPreparedConcentration(null);
            preparation.setStandardized("0");
            preparation.setStandardizedConcentration(null);
            return;
        }
        if (!"1".equals(preparation.getStandardized())) {
            preparation.setStandardized("0");
            preparation.setStandardizedConcentration(null);
        }
    }

    private String trimToNull(String value) {
        return StringUtils.isBlank(value) ? null : value.trim();
    }

    private void validateConcentrationText(String value, String label, boolean required) {
        if (StringUtils.isBlank(value)) {
            if (required) {
                throw new ServiceException(label + "不能为空");
            }
            return;
        }
        if (value.length() > 50 || !POSITIVE_DECIMAL_TEXT.matcher(value).matches()) {
            throw new ServiceException(label + "必须是有效的正数");
        }
        try {
            if (new BigDecimal(value).compareTo(BigDecimal.ZERO) <= 0) {
                throw new ServiceException(label + "必须大于0");
            }
        } catch (NumberFormatException e) {
            throw new ServiceException(label + "必须是有效的正数");
        }
    }

    private void requirePositive(BigDecimal value, String label) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException(label + "必须大于0");
        }
    }

}
