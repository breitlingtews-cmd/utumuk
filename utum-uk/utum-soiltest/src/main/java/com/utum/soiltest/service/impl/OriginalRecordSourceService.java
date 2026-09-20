package com.utum.soiltest.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.utum.common.exception.ServiceException;
import com.utum.soiltest.domain.*;
import com.utum.soiltest.domain.OriginalRecordApproval.*;
import com.utum.soiltest.domain.vo.RockPointLoadGroup;
import com.utum.soiltest.domain.vo.ZkEntrustSampingQuery;
import com.utum.soiltest.mapper.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OriginalRecordSourceService {
    private final GeoWaterCorrosionProcessMapper waterMapper;
    private final GeoSoilSolubleSaltProcessMapper soilMapper;
    private final UkProjectRockPointLoadOriginalMapper rockMapper;
    private final ZkEntrustSampingMapper samplingMapper;
    private final GeoReportHeaderConfigServiceImpl headers;
    private final GeoWaterSoilOriginalRecordExportService waterSoilExport;
    private final RockPointLoadOriginalRecordExportService rockExport;
    private final OriginalRecordApprovalMapper approvals;

    public GeoReportHeaderConfig exportDefaults(String projectId) {
        return headers.resolveRockPointLoadExportConfig(projectId, null, null);
    }

    public void requireType(String type) {
        if (!Arrays.asList("3", "4", "5").contains(type)) throw new ServiceException("仅支持点荷载、水腐蚀性、土易溶盐原始记录");
    }

    public List<Candidate> candidates(Query query) {
        requireType(query.getBusinessType());
        List<Candidate> result = new ArrayList<>();
        Set<String> entrustSamples = null;
        if (hasText(query.getEntrustId()) && !"3".equals(query.getBusinessType())) {
            ZkEntrustSampingQuery filter = new ZkEntrustSampingQuery();
            filter.setProjectId(query.getProjectId()); filter.setEntrustId(query.getEntrustId());
            entrustSamples = samplingMapper.selectZkEntrustSampingListByProjectId(filter).stream()
                    .map(s -> hasText(s.getSampingId()) ? s.getSampingId() : s.getId()).collect(Collectors.toSet());
        }
        if ("3".equals(query.getBusinessType())) {
            for (RockPointLoadGroup group : rockMapper.selectGroupList(query.getProjectId(), null)) {
                Candidate item = new Candidate();
                item.setSampleKey(group.getSampleNo()); item.setSampleNo(group.getSampleNo());
                item.setBoreholeCode(group.getDrillHoleNo()); item.setSampleDepth(group.getSampleDepth());
                item.setFieldName(group.getFieldName()); item.setUpdateTime(group.getUpdateTime());
                result.add(item);
            }
        } else {
            List<Map<String, Object>> rows = "4".equals(query.getBusinessType())
                    ? waterMapper.selectSampleListByProjectId(query.getProjectId())
                    : soilMapper.selectSampleListByProjectId(query.getProjectId());
            Set<String> seen = new HashSet<>();
            for (Map<String, Object> row : rows) {
                String key = Objects.toString(row.get("sample_id"), "");
                if (!seen.add(key) || (entrustSamples != null && !entrustSamples.contains(key))) continue;
                Candidate item = new Candidate(); item.setSampleKey(key);
                ZkEntrustSamping sampling = loadSampling(key);
                item.setSampleNo(sampling == null ? key : sampling.getSampingCode());
                item.setBoreholeCode(sampling == null ? "" : sampling.getZkCode());
                item.setSampleDepth(sampling == null ? "" : sampling.getSampingDepth());
                item.setFieldName(sampling == null ? "" : sampling.getSampingName());
                result.add(item);
            }
        }
        List<Candidate> filtered = new ArrayList<>();
        for (Candidate item : result) {
            String text = String.join(" ", Objects.toString(item.getSampleNo(), ""),
                    Objects.toString(item.getBoreholeCode(), ""), Objects.toString(item.getFieldName(), ""),
                    Objects.toString(item.getSampleDepth(), "")).toLowerCase(Locale.ROOT);
            if (hasText(query.getKeyword()) && !text.contains(query.getKeyword().trim().toLowerCase(Locale.ROOT))) continue;
            try {
                JSONObject snapshot = snapshot(query.getProjectId(), query.getBusinessType(), item.getSampleKey());
                item.setDataHash(hash(snapshot));
                if (!"3".equals(query.getBusinessType())) {
                    JSONObject data = snapshot.getJSONObject("data");
                    item.setUpdateTime(data.getDate("updateTime"));
                }
                applyState(item, query.getProjectId(), query.getBusinessType());
            } catch (ServiceException ex) {
                item.setStatus("INVALID"); item.setSelectable(false); item.setReason(ex.getMessage());
            }
            if (hasText(query.getStatus()) && !query.getStatus().equals(item.getStatus())) continue;
            filtered.add(item);
        }
        return filtered;
    }

    public void applyState(Candidate candidate, String projectId, String type) {
        candidate.setSelectable(true); candidate.setStatus("UNSUBMITTED"); candidate.setReason("");
        List<OriginalRecordApproval> history = approvals.sampleHistory(projectId, type, candidate.getSampleKey());
        for (OriginalRecordApproval record : history) {
            if ("GENERATING".equals(record.getStatus()) || "PENDING".equals(record.getStatus())) {
                candidate.setStatus(record.getStatus()); candidate.setSelectable(false);
                candidate.setReason("该样品已在校核批次中，请先撤回或完成校核"); return;
            }
            if ("APPROVED".equals(record.getStatus())) {
                Item old = approvals.items(record.getId()).stream().filter(i -> i.getSampleKey().equals(candidate.getSampleKey())).findFirst().orElse(null);
                if (old != null && old.getDataHash().equals(candidate.getDataHash())) {
                    candidate.setStatus("APPROVED"); candidate.setSelectable(false); candidate.setReason("当前数据版本已校核通过"); return;
                }
            }
        }
        if (!history.isEmpty()) {
            String latest = history.get(0).getStatus();
            candidate.setStatus("APPROVED".equals(latest) ? "CHANGED" : latest);
        }
    }

    public JSONObject snapshot(String projectId, String type, String key) {
        requireType(type);
        JSONObject snapshot = new JSONObject();
        snapshot.put("type", type); snapshot.put("sampleKey", key);
        if ("3".equals(type)) {
            List<UkProjectRockPointLoadOriginal> points = rockMapper.selectByProjectAndSampleNo(projectId, key);
            if (points == null || points.isEmpty()) throw new ServiceException("未找到点荷载试样：" + key);
            if (points.size() > 9) throw new ServiceException("试样" + key + "超过9个试件，请先检查分组");
            snapshot.put("points", JSON.toJSON(points));
            snapshot.put("header", JSON.toJSON(headers.resolveRockPointLoadExportConfig(projectId, null, null)));
        } else {
            ZkEntrustSamping sampling = loadSampling(key);
            if (sampling == null) throw new ServiceException("样品信息不存在，请补全取样信息：" + key);
            Object data;
            if ("4".equals(type)) {
                GeoWaterCorrosionProcess water = waterMapper.selectBySamplingId(key);
                if (water == null || !projectId.equals(water.getProjectId())) throw new ServiceException("未找到当前项目的水腐蚀过程数据");
                data = water;
            } else {
                GeoSoilSolubleSaltProcess soil = soilMapper.selectBySamplingId(key);
                if (soil == null || !projectId.equals(soil.getProjectId())) throw new ServiceException("未找到当前项目的土易溶盐过程数据");
                data = soil;
            }
            snapshot.put("data", JSON.toJSON(data)); snapshot.put("sampling", JSON.toJSON(sampling));
            snapshot.put("header", JSON.toJSON(headers.selectEffectiveSampleConfig(key, type)));
        }
        return snapshot;
    }

    public void writeSnapshot(JSONObject snapshot, JSONObject options, File target) throws IOException {
        GeoReportHeaderConfig header = snapshot.getObject("header", GeoReportHeaderConfig.class);
        if ("3".equals(snapshot.getString("type"))) {
            // 导出参数只影响本次快照，不回写项目的成果配置。
            if (hasText(options.getString("executionStandard"))) header.setExecutionStandard(options.getString("executionStandard"));
            if (options.containsKey("instrumentChecked")) header.setInstrumentChecked(options.getBoolean("instrumentChecked"));
            rockExport.writeApprovalSnapshot(snapshot.getJSONArray("points").toJavaList(UkProjectRockPointLoadOriginal.class),
                    header, options.getBooleanValue("includeWeatheringDegree"), target);
        } else {
            boolean water = "4".equals(snapshot.getString("type"));
            waterSoilExport.writeApprovalSnapshot(snapshot.getObject("sampling", ZkEntrustSamping.class),
                    water ? snapshot.getObject("data", GeoWaterCorrosionProcess.class) : null,
                    water ? null : snapshot.getObject("data", GeoSoilSolubleSaltProcess.class), header, target);
        }
    }

    public String hash(JSONObject snapshot) {
        return DigestUtils.sha256Hex(JSON.toJSONString(canonical(snapshot)));
    }

    private Object canonical(Object value) {
        if (value instanceof Map) {
            Map<String, Object> result = new TreeMap<>();
            ((Map<?, ?>) value).forEach((key, item) -> {
                String name = String.valueOf(key);
                if (!Arrays.asList("createTime", "updateTime", "createBy", "updateBy", "params", "searchValue",
                        "testerName", "reviewerName", "testerId", "reviewerId").contains(name)) result.put(name, canonical(item));
            });
            return result;
        }
        if (value instanceof List) return ((List<?>) value).stream().map(this::canonical).collect(Collectors.toList());
        return value;
    }

    private ZkEntrustSamping loadSampling(String id) {
        ZkEntrustSamping sampling = samplingMapper.selectSamplingById(id);
        return sampling == null ? samplingMapper.selectTemporarySamplingById(id) : sampling;
    }

    private boolean hasText(String value) { return value != null && !value.trim().isEmpty(); }
}
