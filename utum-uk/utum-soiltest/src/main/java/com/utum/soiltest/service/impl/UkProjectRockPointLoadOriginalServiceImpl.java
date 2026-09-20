package com.utum.soiltest.service.impl;

import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.common.exception.ServiceException;
import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.vo.RockPointLoadGroup;
import com.utum.soiltest.domain.vo.RockPointLoadOriginalExcelData;
import com.utum.soiltest.domain.vo.RockPointLoadSampleOption;
import com.utum.soiltest.listener.RockPointLoadOriginalListener;
import com.utum.soiltest.mapper.UkProjectRockPointLoadOriginalMapper;
import com.utum.soiltest.service.IGeoReportHeaderConfigService;
import com.utum.soiltest.service.IUkProjectRockPointLoadOriginalService;
import com.utum.soiltest.util.RockPointLoadCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 岩石点载荷试验数据表-原始记录Service业务层处理
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Service
public class UkProjectRockPointLoadOriginalServiceImpl implements IUkProjectRockPointLoadOriginalService 
{
    @Autowired
    private UkProjectRockPointLoadOriginalMapper ukProjectRockPointLoadOriginalMapper;

    @Autowired
    private IGeoReportHeaderConfigService headerConfigService;

    @Override
    public UkProjectRockPointLoadOriginal selectUkProjectRockPointLoadOriginalById(String id)
    {
        return ukProjectRockPointLoadOriginalMapper.selectUkProjectRockPointLoadOriginalById(id);
    }

    @Override
    public List<UkProjectRockPointLoadOriginal> selectUkProjectRockPointLoadOriginalList(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal)
    {
        return ukProjectRockPointLoadOriginalMapper.selectUkProjectRockPointLoadOriginalList(ukProjectRockPointLoadOriginal);
    }

    @Override
    public int insertUkProjectRockPointLoadOriginal(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal)
    {
        ukProjectRockPointLoadOriginal.setCreateTime(DateUtils.getnowDate());
        if (ukProjectRockPointLoadOriginal.getId() == null) {
            ukProjectRockPointLoadOriginal.setId(IdUtils.fastSimpleUUID());
        }
        RockPointLoadCalculator.apply(ukProjectRockPointLoadOriginal);
        return ukProjectRockPointLoadOriginalMapper.insertUkProjectRockPointLoadOriginal(ukProjectRockPointLoadOriginal);
    }

    @Override
    public int updateUkProjectRockPointLoadOriginal(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal)
    {
        ukProjectRockPointLoadOriginal.setUpdateTime(DateUtils.getnowDate());
        RockPointLoadCalculator.apply(ukProjectRockPointLoadOriginal);
        return ukProjectRockPointLoadOriginalMapper.updateUkProjectRockPointLoadOriginal(ukProjectRockPointLoadOriginal);
    }

    @Override
    public int deleteUkProjectRockPointLoadOriginalByIds(String[] ids)
    {
        return ukProjectRockPointLoadOriginalMapper.deleteUkProjectRockPointLoadOriginalByIds(ids);
    }

    @Override
    public int deleteUkProjectRockPointLoadOriginalById(String id)
    {
        return ukProjectRockPointLoadOriginalMapper.deleteUkProjectRockPointLoadOriginalById(id);
    }

    @Override
    public String importData(org.springframework.web.multipart.MultipartFile file, String projectId, String entrustId)
    {
        try {
            // 如果指定了委托ID，先删除该委托下的已有数据（实现覆盖）
            if (entrustId != null && !entrustId.isEmpty()) {
                ukProjectRockPointLoadOriginalMapper.deleteByEntrustId(entrustId);
            }
            
            String userId = String.valueOf(SecurityUtils.getUserId());
            RockPointLoadOriginalListener listener = new RockPointLoadOriginalListener(ukProjectRockPointLoadOriginalMapper, projectId, userId, entrustId);
            
            com.alibaba.excel.EasyExcel.read(file.getInputStream(), RockPointLoadOriginalExcelData.class, listener)
                    .sheet()
                    .headRowNumber(5)
                    .doRead();
            
            int successCount = listener.getSuccessCount();
            int failCount = listener.getFailCount();
            
            if (failCount > 0) {
                return String.format("导入完成，成功导入 %d 条，失败 %d 条", successCount, failCount);
            } else {
                return String.format("导入成功，共导入 %d 条数据", successCount);
            }
        } catch (java.io.IOException e) {
            throw new RuntimeException("文件读取失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据项目ID删除岩石点载荷试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    @Override
    public int deleteByProjectId(String projectId)
    {
        return ukProjectRockPointLoadOriginalMapper.deleteByProjectId(projectId);
    }

    @Override
    public int deleteByEntrustId(String entrustId)
    {
        return ukProjectRockPointLoadOriginalMapper.deleteByEntrustId(entrustId);
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> selectDistinctEntrustByProjectId(String projectId)
    {
        return ukProjectRockPointLoadOriginalMapper.selectDistinctEntrustByProjectId(projectId);
    }

    @Override
    public List<RockPointLoadGroup> selectGroupList(String projectId, String keyword) {
        requireProjectId(projectId);
        return ukProjectRockPointLoadOriginalMapper.selectGroupList(projectId, keyword);
    }

    @Override
    public RockPointLoadGroup selectGroup(String projectId, String sampleNo) {
        requireProjectId(projectId);
        String normalizedSampleNo = requireSampleNo(sampleNo);
        List<UkProjectRockPointLoadOriginal> points = ukProjectRockPointLoadOriginalMapper
                .selectByProjectAndSampleNo(projectId, normalizedSampleNo);
        if (points == null || points.isEmpty()) {
            return null;
        }
        if (points.size() > 9) {
            points = new ArrayList<>(points.subList(0, 9));
        }
        return buildGroup(points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RockPointLoadGroup saveGroup(String projectId, RockPointLoadGroup group) {
        requireProjectId(projectId);
        if (group == null) {
            throw new ServiceException("点荷载记录不能为空");
        }

        String sampleNo = requireSampleNo(group.getSampleNo());
        String originalSampleNo = hasText(group.getOriginalSampleNo())
                ? group.getOriginalSampleNo().trim() : null;
        List<UkProjectRockPointLoadOriginal> existing = originalSampleNo == null
                ? new ArrayList<>()
                : ukProjectRockPointLoadOriginalMapper.selectByProjectAndSampleNo(projectId, originalSampleNo);
        if (originalSampleNo != null && (existing == null || existing.isEmpty())) {
            throw new ServiceException("原点荷载记录不存在，请刷新后重试");
        }

        if (originalSampleNo == null || !originalSampleNo.equals(sampleNo)) {
            List<UkProjectRockPointLoadOriginal> sameSampleRows = ukProjectRockPointLoadOriginalMapper
                    .selectByProjectAndSampleNo(projectId, sampleNo);
            if (sameSampleRows != null && !sameSampleRows.isEmpty()) {
                throw new ServiceException("试样编号已存在: " + sampleNo);
            }
        }

        Integer baseSortOrder = originalSampleNo == null ? null
                : ukProjectRockPointLoadOriginalMapper
                .selectMinSortOrderBySampleNo(projectId, originalSampleNo);
        if (baseSortOrder == null) {
            Integer maxSortOrder = ukProjectRockPointLoadOriginalMapper.selectMaxSortOrder(projectId);
            baseSortOrder = maxSortOrder == null ? 1 : maxSortOrder + 1;
        }

        Map<Integer, UkProjectRockPointLoadOriginal> submitted = new HashMap<>();
        if (group.getPoints() != null) {
            for (UkProjectRockPointLoadOriginal point : group.getPoints()) {
                if (point == null || point.getPointNo() == null
                        || point.getPointNo() < 1 || point.getPointNo() > 9) {
                    throw new ServiceException("试件序号必须在1到9之间");
                }
                if (submitted.put(point.getPointNo(), point) != null) {
                    throw new ServiceException("试件序号不能重复: " + point.getPointNo());
                }
            }
        }

        String creator = existing != null && !existing.isEmpty()
                ? existing.get(0).getCreator() : currentUserId();
        Date createTime = existing != null && !existing.isEmpty()
                ? existing.get(0).getCreateTime() : DateUtils.getnowDate();
        Date now = DateUtils.getnowDate();
        List<UkProjectRockPointLoadOriginal> rows = new ArrayList<>(9);
        for (int pointNo = 1; pointNo <= 9; pointNo++) {
            UkProjectRockPointLoadOriginal source = submitted.get(pointNo);
            UkProjectRockPointLoadOriginal row = new UkProjectRockPointLoadOriginal();
            row.setId(IdUtils.fastSimpleUUID());
            row.setProjectId(projectId);
            row.setEntrustId(group.getEntrustId());
            row.setPointNo(pointNo);
            row.setSampleNo(sampleNo);
            row.setDrillHoleNo(group.getDrillHoleNo());
            row.setSampleDepth(group.getSampleDepth());
            row.setFieldName(group.getFieldName());
            row.setRockColor(group.getRockColor());
            row.setWeatheringDegree(group.getWeatheringDegree());
            row.setTestType(group.getTestType());
            row.setTestState(group.getTestState());
            if (source != null) {
                row.setLoadingPointHeight(source.getLoadingPointHeight());
                row.setSampleLength(source.getSampleLength());
                row.setSampleWidth(source.getSampleWidth());
                row.setFailureHeight(source.getFailureHeight());
                row.setFailureWidth(source.getFailureWidth());
                row.setFailureLoad(source.getFailureLoad());
                row.setMass(source.getMass());
                row.setAnisotropyIndex(source.getAnisotropyIndex());
                row.setRemark(source.getRemark());
            }
            RockPointLoadCalculator.apply(row);
            row.setSortOrder(baseSortOrder + pointNo - 1);
            row.setCreator(creator);
            row.setCreateTime(createTime);
            row.setUpdateTime(now);
            rows.add(row);
        }

        if (originalSampleNo != null) {
            ukProjectRockPointLoadOriginalMapper.deleteByProjectAndSampleNo(projectId, originalSampleNo);
        }
        ukProjectRockPointLoadOriginalMapper.batchInsert(rows);
        if (group.getExecutionStandard() != null || group.getInstrumentChecked() != null) {
            headerConfigService.saveRockPointLoadExportOptions(
                    projectId, group.getExecutionStandard(), group.getInstrumentChecked(), SecurityUtils.getUsername());
        }
        return selectGroup(projectId, sampleNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteGroup(String projectId, String sampleNo) {
        requireProjectId(projectId);
        return ukProjectRockPointLoadOriginalMapper.deleteByProjectAndSampleNo(
                projectId, requireSampleNo(sampleNo));
    }

    @Override
    public List<RockPointLoadSampleOption> selectSampleOptions(String projectId, String keyword) {
        requireProjectId(projectId);
        return ukProjectRockPointLoadOriginalMapper.selectSampleOptions(projectId, keyword);
    }

    private RockPointLoadGroup buildGroup(List<UkProjectRockPointLoadOriginal> points) {
        UkProjectRockPointLoadOriginal first = points.get(0);
        for (int index = 0; index < points.size(); index++) {
            points.get(index).setPointNo(index + 1);
        }
        RockPointLoadGroup group = new RockPointLoadGroup();
        group.setProjectId(first.getProjectId());
        group.setEntrustId(first.getEntrustId());
        group.setOriginalSampleNo(first.getSampleNo());
        group.setSampleNo(first.getSampleNo());
        group.setDrillHoleNo(first.getDrillHoleNo());
        group.setSampleDepth(first.getSampleDepth());
        group.setFieldName(first.getFieldName());
        group.setRockColor(first.getRockColor());
        group.setWeatheringDegree(first.getWeatheringDegree());
        group.setTestType(first.getTestType());
        group.setTestState(first.getTestState());
        group.setSortOrder(first.getSortOrder());
        group.setCreateTime(first.getCreateTime());
        group.setUpdateTime(points.stream().map(UkProjectRockPointLoadOriginal::getUpdateTime)
                .filter(value -> value != null).max(Date::compareTo).orElse(first.getCreateTime()));
        group.setCompletedCount((int) points.stream().filter(this::isCompletedPoint).count());
        group.setPoints(points);
        return group;
    }

    private boolean isCompletedPoint(UkProjectRockPointLoadOriginal point) {
        return positive(point.getFailureHeight()) && positive(point.getFailureWidth())
                && positive(point.getFailureLoad());
    }

    private boolean positive(java.math.BigDecimal value) {
        return value != null && value.compareTo(java.math.BigDecimal.ZERO) > 0;
    }

    private void requireProjectId(String projectId) {
        if (!hasText(projectId)) {
            throw new ServiceException("项目ID不能为空");
        }
    }

    private String requireSampleNo(String sampleNo) {
        if (!hasText(sampleNo)) {
            throw new ServiceException("试样编号不能为空");
        }
        return sampleNo.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String currentUserId() {
        try {
            return String.valueOf(SecurityUtils.getUserId());
        } catch (Exception ignored) {
            return null;
        }
    }
}
