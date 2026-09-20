package com.utum.transfer.service.impl;

import com.alibaba.fastjson2.JSON;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.JasperUtil;
import com.utum.transfer.domain.BoreholeFieldLogBean;
import com.utum.transfer.domain.BoreholeFieldRecordBean;
import com.utum.common.utils.bean.ModelTableSource;
import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.domain.dto.drillingExplorationCatalog.TemplateJson;
import com.utum.transfer.domain.dto.drillingExplorationCatalog.WriteDoc;
import com.utum.transfer.domain.dto.drillingExplorationCatalog.WritePdf;
import com.utum.transfer.domain.dto.templateData.Template;
import com.utum.transfer.domain.vo.JasperBoreHoleInfo;
import com.utum.transfer.domain.vo.JasperDrillingRigInfo;
import com.utum.transfer.domain.vo.JasperProjectVo;
import com.utum.transfer.domain.vo.JasperUserSign;
import com.utum.transfer.mapper.JasperDataMapper;
import com.utum.transfer.service.IDataExportService;
import com.utum.transfer.utils.FileExportUtils;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author cq
 * @description 岩土工程钻探目录数据导出服务
 * @date 2024/5/14
 */
@Service("DrillingExplorationCatalogPdfDataExportServiceImpl")
@Slf4j
public class DrillingExplorationCatalogPdfDataExportServiceImpl implements IDataExportService {

    @Value("${utum.profile}")
    private String urlPreFix;

    @Autowired
    private JasperDataMapper jasperDataMapper;

    @Override
    public void run(DataExportBo dataExportBo, HttpServletResponse response) {
//        exportPdf(dataExportBo, response);
        exportJasperPdf(dataExportBo, response);
    }

    /**
     * 导出jasper模版pdf
     * @param dataExportBo 参数
     * @param response 文件返回
     */
    private void exportJasperPdf(DataExportBo dataExportBo, HttpServletResponse response) {
//        ClassLoader classLoader = JasperUtil.class.getClassLoader();
//        String path = classLoader.getResource("jasper/borehole_field_logging.jrxml").getPath();
        //定义需要打印的报表
        List<JasperPrint> l= new ArrayList<>();
        Long userId = dataExportBo.getUserId();
        String projectId = dataExportBo.getProjectId();
//        String boreholeId = dataExportBo.getBoreholeIds().get(0);
        // 遍历钻孔
        List<String> boreholeIds =  dataExportBo.getBoreholeIds();
        for (String boreholeId : boreholeIds) {
            dataExportBo.getCheckList().forEach(item -> {
                if (item == 1) {
                    File sourceFile = null;
                    Map<String, Object> params ;
                    List<ModelTableSource> mlist;
                    if(dataExportBo.getAdjustment()){
                        //编录表 外业数据
                        try {
//                            sourceFile = ResourceUtils.getFile("classpath:jasper/borehole_field_logging_adjustment.jrxml");
                            String path = jasperDataMapper.getSysConfig("report.log.adjustment");
                            String [] arr = path.split(",");
                            if(arr.length>0){
                                String filePath = urlPreFix+ arr[0].replace("/profile","");
                                log.info("===============调整后编录文件路径:{}==============",filePath);
                                sourceFile = new File(filePath);
                                log.info("===============调整后编录文件绝对路径:{}==============",sourceFile.getAbsolutePath());
                            }

                        } catch (Exception e) {
                            log.error("找不到调整后编录模版文件");
                            e.printStackTrace();
                        }
                        // 查询是否有调整后的地层数据
                        Integer count  = jasperDataMapper.hasAdjustMentStratumDescription(boreholeId);
                        //封装编录表数据数据
                        if(count>0){
                            params  = getBoreholeFieldLoggingAdjustmentParams(userId,boreholeId,projectId);
                            mlist  = getBoreholeFieldLoggingAdjustmentDataListSource(userId,boreholeId,projectId);
                        } else {
                            //查询原地层记录
                            params = getBoreholeFieldLoggingParams(userId,boreholeId,projectId);
                            mlist = getBoreholeFieldLoggingDataListSource(userId,boreholeId,projectId);
                        }

                    } else {
                        // 内业数据
                        try {
//                            sourceFile = ResourceUtils.getFile("classpath:jasper/borehole_field_logging.jrxml");
                            String path = jasperDataMapper.getSysConfig("report.log");
                            String [] arr = path.split(",");
                            if(arr.length>0){
                                String filePath = urlPreFix+ arr[0].replace("/profile","");
                                log.info("===============编录文件路径:{}==============",filePath);
                                sourceFile = new File(filePath);
                                log.info("===============编录文件绝对路径:{}==============",sourceFile.getAbsolutePath());
                            }
                        } catch (Exception e) {
                            log.error("找不到编录模版文件");
                            e.printStackTrace();
                        }
                        //封装编录表数据数据
                        params = getBoreholeFieldLoggingParams(userId,boreholeId,projectId);
                        mlist = getBoreholeFieldLoggingDataListSource(userId,boreholeId,projectId);
                    }
                    // 是否进行分页，否则连续打印
                    params.put(JRParameter.IS_IGNORE_PAGINATION, Boolean.FALSE);
                    // 这里使用一个bean集合作为数据源
                    JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(mlist);
                    JasperPrint c = null;
                    try {
                        c = JasperUtil.getJasperPrint(sourceFile,params,dataSource);
                        l.add(c);
                    } catch (FileNotFoundException e) {
                        log.error("调整后编录打印失败");
                        e.printStackTrace();
                    }
                }
                if (item == 2) {
                    File sourceFile = null;
                    try {
//                        sourceFile = ResourceUtils.getFile("classpath:jasper/borehole_field_record.jrxml");
                        String path = jasperDataMapper.getSysConfig("report.record");
                        String [] arr = path.split(",");
                        if(arr.length>0){
                            String filePath = urlPreFix+ arr[0].replace("/profile","");
                            log.info("===============现场记录文件路径:{}==============",filePath);
                            sourceFile = new File(filePath);
                            log.info("===============现场记录文件绝对路径:{}==============",sourceFile.getAbsolutePath());
                        }

                    } catch (Exception e) {
                        log.error("找不到钻探记录模版文件");
                        e.printStackTrace();
                    }
                    //封装钻探现场记录表数据数据
                    Map<String, Object> params = getBoreholeFieldRecordParams(userId,boreholeId,projectId);
                    List<ModelTableSource> mlist = getBoreholeFieldRecordDataListSource(userId,boreholeId,projectId);
                    // 是否进行分页，否则连续打印
                    params.put(JRParameter.IS_IGNORE_PAGINATION, Boolean.FALSE);
                    // 这里使用一个bean集合作为数据源
                    JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(mlist);
                    // 现场钻探记录表
                    JasperPrint b = null;
                    try {
                        b = JasperUtil.getJasperPrint(sourceFile,params,dataSource);
                        l.add(b);
                    } catch (FileNotFoundException e) {
                        log.error("钻探记录打印失败");
                        e.printStackTrace();
                    }
                }
            });
        }

        try {
//            JasperUtil.exportToPdf(sourceFile, response.getOutputStream(),params,dataSource);
            JasperUtil.exportToPdfs(l,response.getOutputStream());
        } catch (IOException e) {
            log.error("导出PDF异常");
            e.printStackTrace();
        }

    }

    //调整后
    private List<ModelTableSource> getBoreholeFieldLoggingAdjustmentDataListSource(Long userId, String boreholeId, String projectId) {
        List<BoreholeFieldLogBean> list1 =  jasperDataMapper.selectAdjustmentSampling(userId,boreholeId,projectId);
        List<BoreholeFieldLogBean> list2 =  jasperDataMapper.selectAdjustmentInitTest(userId,boreholeId,projectId);
        List<BoreholeFieldLogBean> arrayList = mergeLists(list1,list2).stream()
                .sorted(Comparator.comparing(BoreholeFieldLogBean::getStratumBottomDepth, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        // 合并具有相同地层信息的记录
        List<BoreholeFieldLogBean> mergedList = mergeRecordsByStratumInfo(arrayList);
        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        mts.setTableData(new JRBeanCollectionDataSource(mergedList));
        List<ModelTableSource> mlist = new ArrayList<ModelTableSource>();
        mlist.add(mts);
        return mlist;
    }

    private Map<String, Object> getBoreholeFieldLoggingAdjustmentParams(Long userId, String boreholeId, String projectId) {
        Map<String, Object> params = new HashMap<>();
        //项目基本信息
        JasperProjectVo projectVo = jasperDataMapper.getProjectInfo(projectId);
        if(projectVo!=null){
            params.put("projectName",projectVo.getProjectName());
            params.put("projectCode",projectVo.getProjectCode());
//            params.put("professionalLeader",projectVo.getProfessionalLeader());
//            if(projectVo.getProfessionalLeaderSign()!=null&&!projectVo.getProfessionalLeaderSign().isEmpty()){
//                params.put("professionalLeaderSign",urlPreFix+projectVo.getProfessionalLeaderSign().replace("/profile",""));
//            }

        }
        //编录人是当前用户
        JasperUserSign sign = jasperDataMapper.getUserSign(userId);
        if(sign!=null){
            params.put("recordUser",sign.getNickName());
            if(sign.getSign()!=null && !sign.getSign().isEmpty()){
                String signImagePath = urlPreFix+sign.getSign().replace("/profile","");
                // 验证签名图片是否存在
                File signFile = new File(signImagePath);
                if(signFile.exists()) {
                    params.put("recordUserSign", signImagePath);
                }
            }
        }
        //检查人取项目检查人
        if(projectVo!=null){
            params.put("checkUser",projectVo.getChecker()==null?"":projectVo.getChecker());
            if(projectVo.getCheckerSign()!=null && !projectVo.getCheckerSign().isEmpty()){
                String signImagePath = urlPreFix+projectVo.getCheckerSign().replace("/profile","");
                // 验证签名图片是否存在
                File signFile = new File(signImagePath);
                if(signFile.exists()) {
                    params.put("checkUserSign", signImagePath);
                }
            }
        }
        //钻孔基本信息
        JasperBoreHoleInfo boreholeCode = jasperDataMapper.getBoreholeCode(boreholeId);
        if(boreholeCode!=null){
            //钻孔设计标高（有测量信息则使用测量的）
            params.put("altitude",boreholeCode.getOrificeElevation());
            params.put("boreholeCode",boreholeCode.getBoreholeCode());
            params.put("coordinateN",boreholeCode.getCoordinateN());
            params.put("coordinateE",boreholeCode.getCoordinateE());
            params.put("holeDiameter",boreholeCode.getHoleDiameter());
            params.put("boreDepth",boreholeCode.getBoreDepth());

        }

        //查询钻孔测量和复测信息，以复测信息为准
        JasperBoreHoleInfo boreholeMeasure = jasperDataMapper.getBoreholeMeasure(boreholeId);
        JasperBoreHoleInfo boreholeMeasureRetest = jasperDataMapper.getBoreholeMeasureRetest(boreholeId);

        //测量信息
        if(boreholeMeasureRetest!=null){
            params.put("altitude",boreholeMeasureRetest.getAltitude());
            params.put("mileage",boreholeMeasureRetest.getMileage());
            params.put("coordinateN",boreholeMeasureRetest.getCoordinateN());
            params.put("coordinateE",boreholeMeasureRetest.getCoordinateE());
        } else {
            if(boreholeMeasure!=null){
                params.put("altitude",boreholeMeasure.getAltitude());
                params.put("mileage",boreholeMeasure.getMileage());
                params.put("coordinateN",boreholeMeasure.getCoordinateN());
                params.put("coordinateE",boreholeMeasure.getCoordinateE());

            }
        }

        JasperBoreHoleInfo openHoleTime = jasperDataMapper.getopenHoleTime(boreholeId);
        if(openHoleTime!=null){
            params.put("openHoleTime",openHoleTime.getOpenHoleTime());
            params.put("drillCaptain",openHoleTime.getDrillCaptain());
        }
        JasperBoreHoleInfo endHoleTime = jasperDataMapper.getEndHoleTime(boreholeId);
        if(endHoleTime!=null){
            params.put("endHoleTime",endHoleTime.getEndHoleTime());
        }
        JasperBoreHoleInfo zkWaterLevel = jasperDataMapper.getBoreholeWaterLevel(boreholeId);
        if(zkWaterLevel!=null){
            params.put("firstWaterLevel",zkWaterLevel.getFirstWaterLevel());
            params.put("stableWaterLevel",zkWaterLevel.getStableWaterLevel());
            params.put("stableWaterTime",zkWaterLevel.getStableWaterTime());
        }
        return params;
    }



    /**
     * 现场钻探记录数据集合
     * @param userId
     * @param boreholeId
     * @param projectId
     * @return
     */
    private List<ModelTableSource> getBoreholeFieldRecordDataListSource(Long userId, String boreholeId, String projectId) {
        List<BoreholeFieldRecordBean> arrayList = jasperDataMapper.selectRoundTrip(boreholeId);
        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        mts.setTableData(new JRBeanCollectionDataSource(arrayList));
        List<ModelTableSource> mlist = new ArrayList<ModelTableSource>();
        mlist.add(mts);
        return mlist;
    }

    /**
     * 现场钻探记录报表参数
     * @param userId
     * @param boreholeId
     * @param projectId
     * @return
     */
    private Map<String, Object> getBoreholeFieldRecordParams(Long userId, String boreholeId, String projectId) {
        Map<String, Object> params = new HashMap<>();
        //项目基本信息
        JasperProjectVo projectVo = jasperDataMapper.getProjectInfo(projectId);
        if(projectVo!=null){
            params.put("projectName",projectVo.getProjectName());
            params.put("professionalLeader",projectVo.getProfessionalLeader());
            if(projectVo.getProfessionalLeaderSign()!=null&&!projectVo.getProfessionalLeaderSign().isEmpty()){
                params.put("professionalLeaderSign",urlPreFix+projectVo.getProfessionalLeaderSign().replace("/profile",""));
            }

        }
        //记录员
        JasperUserSign sign = jasperDataMapper.getUserSign(userId);
        if(sign!=null){
            params.put("recordUser",sign.getNickName());
            if(sign.getSign()!=null && !sign.getSign().isEmpty()){
                String signImagePath = urlPreFix+sign.getSign().replace("/profile","");
                // 验证签名图片是否存在
                File signFile = new File(signImagePath);
                if(signFile.exists()) {
                    params.put("recordUserSign", signImagePath);
                }
            }

        }
        //钻孔基本信息
        JasperBoreHoleInfo boreholeCode = jasperDataMapper.getBoreholeCode(boreholeId);
        if(boreholeCode!=null){
            params.put("boreholeCode",boreholeCode.getBoreholeCode());
        }
        JasperBoreHoleInfo openHoleTime = jasperDataMapper.getopenHoleTime(boreholeId);
        if(openHoleTime!=null){
            params.put("openHoleTime",openHoleTime.getOpenHoleTime());
            params.put("drillCaptain",openHoleTime.getDrillCaptain());
        }
        JasperBoreHoleInfo endHoleTime = jasperDataMapper.getEndHoleTime(boreholeId);
        if(endHoleTime!=null){
            params.put("endHoleTime",endHoleTime.getEndHoleTime());
        }
        JasperDrillingRigInfo jasperBoreHoleInfo = jasperDataMapper.getDrillingRigInfo(boreholeId);
        if(jasperBoreHoleInfo!=null){
            params.put("drillingRigHeight",jasperBoreHoleInfo.getDrillingRigHeight());
            params.put("drillingRigType",jasperBoreHoleInfo.getDrillingRigType());
        }
        return params;
    }

    /**
     * 获取编录数据集合
     * @param userId 用户id
     * @param boreholeId 钻孔编号
     * @param projectId 项目编号
     * @return
     */
    private List<ModelTableSource> getBoreholeFieldLoggingDataListSource(Long userId, String boreholeId, String projectId) {
        List<BoreholeFieldLogBean> list1 =  jasperDataMapper.selectSampling(userId,boreholeId,projectId);
        List<BoreholeFieldLogBean> list2 =  jasperDataMapper.selectInitTest(userId,boreholeId,projectId);
        List<BoreholeFieldLogBean> arrayList = mergeLists(list1,list2).stream()
                .sorted(Comparator.comparing(BoreholeFieldLogBean::getStratumBottomDepth, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());

        // 合并具有相同地层信息的记录
        List<BoreholeFieldLogBean> mergedList = mergeRecordsByStratumInfo(arrayList);

        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        mts.setTableData(new JRBeanCollectionDataSource(mergedList));
        List<ModelTableSource> mlist = new ArrayList<ModelTableSource>();
        mlist.add(mts);
        return mlist;
    }

    private List<BoreholeFieldLogBean> mergeLists(List<BoreholeFieldLogBean> list1, List<BoreholeFieldLogBean> list2) {
        // 将两个 List 合并到同一个 Map 中
        return mergeToList(list1, list2);
    }

    /**
     *
     * @param list1 样品
     * @param list2 标贯
     * @return
     */
    private  List<BoreholeFieldLogBean> mergeToList(List<BoreholeFieldLogBean> list1, List<BoreholeFieldLogBean> list2) {
        List<BoreholeFieldLogBean> arr = new ArrayList<>();
        // 合并 list1
        Map<String, List<BoreholeFieldLogBean>> prodMaps = list1.stream().collect(Collectors.groupingBy(item -> item.getStratumCode() + "_" + item.getStratumTopDepth()+ "_" +item.getStratumBottomDepth()));
        Map<String, List<BoreholeFieldLogBean>> prodMap2 = list2.stream().collect(Collectors.groupingBy(item -> item.getStratumCode() + "_" + item.getStratumTopDepth()+ "_" +item.getStratumBottomDepth()));
        // 获取以上map中的所有keys
        List<BoreholeFieldLogBean> newRecords = new ArrayList<>();
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(prodMaps.keySet());
        allKeys.addAll(prodMap2.keySet());
        for (String allKey : allKeys) {
            System.out.println("keys:"+allKey);
            //哪个地层的数据多就以那个为基准
            //以深度排序
            List<BoreholeFieldLogBean> records1 = prodMaps.getOrDefault(allKey,new ArrayList<>()).stream()
                    .sorted(Comparator.comparing(BoreholeFieldLogBean::getSamplingDepth, Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList());
            List<BoreholeFieldLogBean> records2 = prodMap2.getOrDefault(allKey,new ArrayList<>()).stream()
                    .sorted(Comparator.comparing(BoreholeFieldLogBean::getTestDepth, Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList());
            if(records1.isEmpty()){
                newRecords.addAll(records2);
            }
            if(records2.isEmpty()){
                newRecords.addAll(records1);
            }
            //都包含数据
            if(!records1.isEmpty()&&!records2.isEmpty()){
                //取样数据多
                if(records1.size()>records2.size()){
                    for (int i = 0; i < records2.size(); i++) {
                        BoreholeFieldLogBean s = records2.get(i);
                        records1.get(i).setTestDepth(s.getTestDepth());
                        records1.get(i).setTotalBlowCount(s.getTotalBlowCount());
                    }
                    newRecords.addAll(records1);
                } else {
                    // 标贯数据多
                    for (int i = 0; i < records1.size(); i++) {
                        BoreholeFieldLogBean s = records1.get(i);
                        records2.get(i).setSamplingCode(s.getSamplingCode());
                        records2.get(i).setSamplingDepth(s.getSamplingDepth());
                    }
                    newRecords.addAll(records2);
                }
            }
        }
        return newRecords.stream()
                .sorted(Comparator.comparing(BoreholeFieldLogBean::getStratumBottomDepth, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    /**
     * 合并具有相同地层信息的记录
     * 相同地层信息字段：stratumCode, stratumTopDepth, stratumBottomDepth, geologicalAge,
     * geologicalOrigin, recoveryRatio, stratumName, fullDescription
     * 需要拼接的字段：samplingCode, samplingDepth, testDepth, totalBlowCount
     * 
     * @param arrayList 待合并的记录列表
     * @return 合并后的记录列表
     */
    private List<BoreholeFieldLogBean> mergeRecordsByStratumInfo(List<BoreholeFieldLogBean> arrayList) {
        if (arrayList == null || arrayList.isEmpty()) {
            return arrayList;
        }

        // 使用 LinkedHashMap 保持顺序
        Map<String, List<BoreholeFieldLogBean>> groupedRecords = new LinkedHashMap<>();
        
        // 按地层信息分组
        for (BoreholeFieldLogBean record : arrayList) {
            String key = buildStratumKey(record);
            groupedRecords.computeIfAbsent(key, k -> new ArrayList<>()).add(record);
        }

        List<BoreholeFieldLogBean> mergedList = new ArrayList<>();
        
        // 对每组记录进行合并
        for (List<BoreholeFieldLogBean> group : groupedRecords.values()) {
            if (group.size() == 1) {
                // 只有一条记录，直接添加
                mergedList.add(group.get(0));
            } else {
                // 多条记录，需要合并
                BoreholeFieldLogBean mergedRecord = mergeGroup(group);
                mergedList.add(mergedRecord);
            }
        }
        
        return mergedList;
    }

    /**
     * 构建地层信息的唯一标识key
     */
    private String buildStratumKey(BoreholeFieldLogBean record) {
        return String.valueOf(record.getStratumCode()) + "_" +
               String.valueOf(record.getStratumTopDepth()) + "_" +
               String.valueOf(record.getStratumBottomDepth()) + "_" +
               String.valueOf(record.getGeologicalAge()) + "_" +
               String.valueOf(record.getGeologicalOrigin()) + "_" +
               String.valueOf(record.getRecoveryRatio()) + "_" +
               String.valueOf(record.getStratumName()) + "_" +
               String.valueOf(record.getFullDescription());
    }

    /**
     * 合并同一组的多条记录
     */
    private BoreholeFieldLogBean mergeGroup(List<BoreholeFieldLogBean> group) {
        BoreholeFieldLogBean merged = new BoreholeFieldLogBean();
        BoreholeFieldLogBean first = group.get(0);
        
        // 设置相同的地层信息字段
        merged.setStratumCode(first.getStratumCode());
        merged.setStratumTopDepth(first.getStratumTopDepth());
        merged.setStratumBottomDepth(first.getStratumBottomDepth());
        merged.setGeologicalAge(first.getGeologicalAge());
        merged.setGeologicalOrigin(first.getGeologicalOrigin());
        merged.setRecoveryRatio(first.getRecoveryRatio());
        merged.setStratumName(first.getStratumName());
        merged.setFullDescription(first.getFullDescription());
        
        // 拼接需要合并的字段（使用换行符）
        List<String> samplingCodes = new ArrayList<>();
        List<String> samplingDepths = new ArrayList<>();
        List<String> testDepths = new ArrayList<>();
        List<String> totalBlowCounts = new ArrayList<>();
        
        for (BoreholeFieldLogBean record : group) {
            if (record.getSamplingCode() != null && !record.getSamplingCode().isEmpty()) {
                samplingCodes.add(record.getSamplingCode());
            }
            if (record.getSamplingDepth() != null && !record.getSamplingDepth().isEmpty()) {
                samplingDepths.add(record.getSamplingDepth());
            }
            if (record.getTestDepth() != null && !record.getTestDepth().isEmpty()) {
                testDepths.add(record.getTestDepth());
            }
            if (record.getTotalBlowCount() != null && !record.getTotalBlowCount().isEmpty()) {
                totalBlowCounts.add(record.getTotalBlowCount());
            }
        }
        
        merged.setSamplingCode(String.join("\n", samplingCodes));
        merged.setSamplingDepth(String.join("\n", samplingDepths));
        merged.setTestDepth(String.join("\n", testDepths));
        merged.setTotalBlowCount(String.join("\n", totalBlowCounts));
        
        return merged;
    }

    /**
     * 获取编录报表参数
     * @param userId 用户id
     * @param boreholeId 钻孔编号
     * @param projectId 项目编号
     * @return
     */
    private Map<String, Object> getBoreholeFieldLoggingParams(Long userId, String boreholeId, String projectId) {
        Map<String, Object> params = new HashMap<>();
        //项目基本信息
        JasperProjectVo projectVo = jasperDataMapper.getProjectInfo(projectId);
        if(projectVo!=null){
            params.put("projectName",projectVo.getProjectName());
            params.put("projectCode",projectVo.getProjectCode());
//            params.put("professionalLeader",projectVo.getProfessionalLeader());
//            if(projectVo.getProfessionalLeaderSign()!=null&&!projectVo.getProfessionalLeaderSign().isEmpty()){
//                params.put("professionalLeaderSign",urlPreFix+projectVo.getProfessionalLeaderSign());
//            }

        }
        //编录人是当前用户
        JasperUserSign sign = jasperDataMapper.getUserSign(userId);
        if(sign!=null){
            params.put("recordUser",sign.getNickName());
            if(sign.getSign()!=null && !sign.getSign().isEmpty()){
                String signImagePath = urlPreFix+sign.getSign().replace("/profile","");
                // 验证签名图片是否存在
                File signFile = new File(signImagePath);
                if(signFile.exists()) {
                    params.put("recordUserSign", signImagePath);
                }
            }
        }
        //检查人取项目检查人
        if(projectVo!=null){
            params.put("checkUser",projectVo.getChecker()==null?"":projectVo.getChecker());
            if(projectVo.getCheckerSign()!=null && !projectVo.getCheckerSign().isEmpty()){
                String signImagePath = urlPreFix+projectVo.getCheckerSign().replace("/profile","");
                // 验证签名图片是否存在
                File signFile = new File(signImagePath);
                if(signFile.exists()) {
                    params.put("checkUserSign", signImagePath);
                }
            }
        }
        //钻孔基本信息
        JasperBoreHoleInfo boreholeCode = jasperDataMapper.getBoreholeCode(boreholeId);
        if(boreholeCode!=null){
            //钻孔设计标高（有测量信息则使用测量的）
            params.put("altitude",boreholeCode.getOrificeElevation());
            params.put("boreholeCode",boreholeCode.getBoreholeCode());
            params.put("coordinateN",boreholeCode.getCoordinateN());
            params.put("coordinateE",boreholeCode.getCoordinateE());
            params.put("holeDiameter",boreholeCode.getHoleDiameter());
            params.put("boreDepth",boreholeCode.getBoreDepth());

        }

        //查询钻孔测量和复测信息，以复测信息为准
        JasperBoreHoleInfo boreholeMeasure = jasperDataMapper.getBoreholeMeasure(boreholeId);
        JasperBoreHoleInfo boreholeMeasureRetest = jasperDataMapper.getBoreholeMeasureRetest(boreholeId);

        //测量信息
        if(boreholeMeasureRetest!=null){
             params.put("altitude",boreholeMeasureRetest.getAltitude());
             params.put("mileage",boreholeMeasureRetest.getMileage());
            params.put("coordinateN",boreholeMeasureRetest.getCoordinateN());
            params.put("coordinateE",boreholeMeasureRetest.getCoordinateE());
        } else {
            if(boreholeMeasure!=null){
                params.put("altitude",boreholeMeasure.getAltitude());
                params.put("mileage",boreholeMeasure.getMileage());
                params.put("coordinateN",boreholeMeasure.getCoordinateN());
                params.put("coordinateE",boreholeMeasure.getCoordinateE());

            }
        }

        JasperBoreHoleInfo openHoleTime = jasperDataMapper.getopenHoleTime(boreholeId);
        if(openHoleTime!=null){
            params.put("openHoleTime",openHoleTime.getOpenHoleTime());
            params.put("drillCaptain",openHoleTime.getDrillCaptain());
        }
        JasperBoreHoleInfo endHoleTime = jasperDataMapper.getEndHoleTime(boreholeId);
        if(endHoleTime!=null){
            params.put("endHoleTime",endHoleTime.getEndHoleTime());
        }
        JasperBoreHoleInfo zkWaterLevel = jasperDataMapper.getBoreholeWaterLevel(boreholeId);
        if(zkWaterLevel!=null){
            params.put("firstWaterLevel",zkWaterLevel.getFirstWaterLevel());
            params.put("stableWaterLevel",zkWaterLevel.getStableWaterLevel());
            params.put("stableWaterTime",zkWaterLevel.getStableWaterTime());
        }



        return params;
    }


    public void exportPdf(DataExportBo dataExportBo, HttpServletResponse response) {
        List<Template> templates = new ArrayList<>();
        WriteDoc writeDoc = new WritePdf(urlPreFix);
        Long userId = dataExportBo.getUserId();
        String boreholeId = dataExportBo.getBoreholeIds().get(0);
        String projectId = dataExportBo.getProjectId();
        dataExportBo.getCheckList().forEach(item -> {
            if (item == 1) {
//                String t1Value = TemplateJson.T1.getValue();
                String t1Value = TemplateJson.T1.getValue();
                String t1 = t1Value.replaceAll("UP!!userId!!", userId.toString())
                        .replaceAll("UP!!zkDesignId!!", "'" + boreholeId + "'")
                        .replaceAll("UP!!projectId!!", "'" + projectId + "'");
                Template template1 = JSON.parseObject(t1, Template.class);
                templates.add(template1);
            }
            if (item == 2) {
//                String t2Value = TemplateJson.T2.getValue();
                String t2Value = TemplateJson.T2.getValue();
                String t2 = t2Value.replaceAll("UP!!userId!!", userId.toString())
                        .replaceAll("UP!!zkDesignId!!", "'" + boreholeId + "'")
                        .replaceAll("UP!!projectId!!", "'" + projectId + "'");
                Template template2 = JSON.parseObject(t2, Template.class);
                templates.add(template2);
            }
        });

        try {
            File file = writeDoc.entrance(templates);
            FileExportUtils.exportPdf(file, response);
        } catch (Exception e) {
            log.error("PDF导出失败", e);
            throw new BaseException("PDF导出失败");
        }

    }

}
