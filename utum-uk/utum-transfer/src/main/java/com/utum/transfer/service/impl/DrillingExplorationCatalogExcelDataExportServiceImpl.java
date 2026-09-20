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
import com.utum.transfer.domain.dto.drillingExplorationCatalog.WriteExcel;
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
@Service("DrillingExplorationCatalogExcelDataExportServiceImpl")
@Slf4j
public class DrillingExplorationCatalogExcelDataExportServiceImpl implements IDataExportService {

    @Value("${utum.profile}")
    private String urlPreFix;

    @Autowired
    private JasperDataMapper jasperDataMapper;

    @Override
    public void run(DataExportBo dataExportBo, HttpServletResponse response) {
//        exportExcel(dataExportBo, response);
        exportJasperExcle(dataExportBo, response);
    }

    /**
     * 导出jasper模版excle
     * @param dataExportBo 参数
     * @param response 文件返回
     */
    private void exportJasperExcle(DataExportBo dataExportBo, HttpServletResponse response) {
//        ClassLoader classLoader = JasperUtil.class.getClassLoader();
//        String path = classLoader.getResource("jasper/borehole_field_logging.jrxml").getPath();
        List<JasperPrint> l= new ArrayList<>();
        Long userId = dataExportBo.getUserId();
//        String boreholeId = dataExportBo.getBoreholeIds().get(0);
        String projectId = dataExportBo.getProjectId();
        List<String> boreholeIds =  dataExportBo.getBoreholeIds();
        List<String> sheetsNames = new ArrayList<>();
        for (String boreholeId : boreholeIds) {
            String boreHoleCode = jasperDataMapper.getBoreholeCode(boreholeId).getBoreholeCode();
            dataExportBo.getCheckList().forEach(item -> {
                if (item == 1) {
                    // 调整后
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
                        //封装编录表数据数据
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
                    sheetsNames.add(boreHoleCode+"-钻探编录");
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
                    sheetsNames.add(boreHoleCode+"-现场记录");
                }
            });
        }

        try {
//            JasperUtil.exportToPdf(sourceFile, response.getOutputStream(),params,dataSource);
            JasperUtil.exportToExcels(l,response.getOutputStream(),sheetsNames);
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
                .sorted(Comparator.comparing(BoreholeFieldLogBean::getStratumCode, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        mts.setTableData(new JRBeanCollectionDataSource(arrayList));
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
//            params.put("professionalLeader",projectVo.getProfessionalLeader());
//            if(projectVo.getProfessionalLeaderSign()!=null&&!projectVo.getProfessionalLeaderSign().isEmpty()){
//                params.put("professionalLeaderSign",urlPreFix+projectVo.getProfessionalLeaderSign().replace("/profile",""));
//            }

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
        JasperBoreHoleInfo zkWaterLevel = jasperDataMapper.getBoreholeWaterLevel(boreholeId);
        if(zkWaterLevel!=null){
            params.put("firstWaterLevel",zkWaterLevel.getFirstWaterLevel());
            params.put("stableWaterLevel",zkWaterLevel.getStableWaterLevel());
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
        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        mts.setTableData(new JRBeanCollectionDataSource(arrayList));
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
                    .collect(Collectors.toList());;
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
                .sorted(Comparator.comparing(BoreholeFieldLogBean::getStratumBottomDepth, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(BoreholeFieldLogBean::getStratumCode, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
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
//            params.put("professionalLeader",projectVo.getProfessionalLeader());
//            if(projectVo.getProfessionalLeaderSign()!=null&&!projectVo.getProfessionalLeaderSign().isEmpty()){
//                params.put("professionalLeaderSign",urlPreFix+projectVo.getProfessionalLeaderSign().replace("/profile",""));
//            }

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
        JasperBoreHoleInfo zkWaterLevel = jasperDataMapper.getBoreholeWaterLevel(boreholeId);
        if(zkWaterLevel!=null){
            params.put("firstWaterLevel",zkWaterLevel.getFirstWaterLevel());
            params.put("stableWaterLevel",zkWaterLevel.getStableWaterLevel());
        }
        return params;
    }

    public void exportExcel(DataExportBo dataExportBo, HttpServletResponse response) {
        List<Template> templates = new ArrayList<>();
        WriteDoc writeDoc = new WriteExcel(urlPreFix + "/upload/images");
        Long userId = dataExportBo.getUserId();
        String boreholeId = dataExportBo.getBoreholeIds().get(0);
        String projectId = dataExportBo.getProjectId();
        dataExportBo.getCheckList().forEach(item -> {
            if (item == 1) {
                String t1Value = TemplateJson.T1.getValue();
                String t1 = t1Value.replaceAll("UP!!userId!!", userId.toString())
                        .replaceAll("UP!!zkDesignId!!", "'" + boreholeId + "'")
                        .replaceAll("UP!!projectId!!", "'" + projectId + "'");
                Template template1 = JSON.parseObject(t1, Template.class);
                templates.add(template1);
            }
            if (item == 2) {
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
            FileExportUtils.exportExcel(file, response);
        } catch (Exception e) {
            log.error("PDF导出失败", e);
            throw new BaseException("PDF导出失败");
        }

    }

}
