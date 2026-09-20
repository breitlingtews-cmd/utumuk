package com.utum.transfer.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.utum.borehole.domain.ZkCorePhoto;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.mapper.ZkCorePhotoMapper;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.common.config.UtumConfig;
import com.utum.common.constant.Constants;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.project.domain.vo.UkProjectVo;
import com.utum.project.mapper.UkProjectMapper;
import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.domain.dto.corePhoto.FullPhotoDto;
import com.utum.transfer.domain.dto.drillingExplorationCatalog.Template2Json;
import com.utum.transfer.domain.dto.drillingExplorationCatalog.WriteDoc;
import com.utum.transfer.domain.dto.drillingExplorationCatalog.WritePdf;
import com.utum.transfer.domain.dto.templateData.Template;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.BoreholeData;
import com.utum.transfer.mapper.JasperDataMapper;
import com.utum.transfer.service.IDataExportService;
import com.utum.transfer.utils.FileExportUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author cq
 * @description 岩土工程钻探目录数据导出服务
 * @date 2024/5/14
 */
@Service("CorePhotoPdfDataExportServiceImpl")
@Slf4j
@RequiredArgsConstructor
public class CorePhotoPdfDataExportServiceImpl implements IDataExportService {

    @Value("${utum.profile}")
    private String urlPreFix;

    @Autowired
    private JasperDataMapper jasperDataMapper;

    private final ZkDesignMapper zkDesignMapper;
    private final ZkCorePhotoMapper zkCorePhotoMapper;
    private final UkProjectMapper ukProjectMapper;

    @Override
    public void run(DataExportBo dataExportBo, HttpServletResponse response) {
        // 查询项目类型 调用不同的数据获取方法
        UkProjectVo ukProjectVo = ukProjectMapper.selectUkProjectById(dataExportBo.getProjectId());
        
        // 获取页面尺寸，默认为A4
        String pageFormat = dataExportBo.getPageFormat() != null ? dataExportBo.getPageFormat() : "A4";

        // 分箱照片
        if ("1".equals(dataExportBo.getExportType())) {
            Map<String, List<FullPhotoDto>> photosMap = fetchJointData(dataExportBo);
            exportJointPdf(ukProjectVo, photosMap, pageFormat, response, dataExportBo.getReturnDownloadLink());
        } else {
            //整孔照片
            List<FullPhotoDto> fullPhotos = fetchData(dataExportBo);
            exportPdf(ukProjectVo, fullPhotos, pageFormat, response, dataExportBo.getReturnDownloadLink());
        }

    }


    /**
     * @param dataExportBo 包含项目id
     * @return 照片url列表
     * @Description: 返回整孔照片url列表
     * @author cq
     * @date 2024/4/29
     */
    List<FullPhotoDto> fetchData(DataExportBo dataExportBo) {
        // 日志记录开始获取照片列表
        log.info("获取照片列表");

        List<String> boreholeIds = dataExportBo.getBoreholeIds();
        List<ZkDesign> zkDesignList;
        if (boreholeIds == null || boreholeIds.isEmpty()) {
            // 查询项目所有钻孔
            LambdaQueryWrapper<ZkDesign> designLambdaQueryWrapper = new LambdaQueryWrapper<>();
            designLambdaQueryWrapper.eq(ZkDesign::getBelongProjectId, dataExportBo.getProjectId());

            zkDesignList = zkDesignMapper.selectList(designLambdaQueryWrapper);
        } else {
            // 查询用户指定钻孔
            zkDesignList = zkDesignMapper.selectBatchIds(boreholeIds);
        }

        // 对设计列表进行流式处理，以获取每个设计关联的整孔照片信息
//        List<FullPhotoDto> fullPhotos = zkDesignList.stream().flatMap(zkDesign -> {
//            // 根据钻孔ID查询关联的岩芯照片
//            String id = zkDesign.getId();
//            ZkCorePhoto zkCorePhotoQuery = new ZkCorePhoto();
//            zkCorePhotoQuery.setBoreholeId(id);
//            zkCorePhotoQuery.setImageType("2");
//            List<ZkCorePhoto> zkCorePhotos = zkCorePhotoMapper.selectZkCorePhotoList(zkCorePhotoQuery);
//
//            // 如果岩芯照片存在，尝试解析并获取第一个照片的URL
//            if (!zkCorePhotos.isEmpty()) {
//                for (ZkCorePhoto zkCorePhoto : zkCorePhotos) {
//                    List<String> urlList = parseImageUrls(zkCorePhoto.getImages());
//                    if (!urlList.isEmpty()) {
//                        // 构造完整照片URL，并创建FullPhotoDto对象
//                        String url = urlPreFix + StringUtils.substringAfter(urlList.get(0), Constants.RESOURCE_PREFIX);
//                        return Stream.of(new FullPhotoDto(url, zkDesign.getBoreholeCode()));
//                    }
//                }
//
//            }
//            // 如果没有获取到有效照片信息，则返回空流
//            return Stream.empty();
//        }).collect(Collectors.toList());

        List<FullPhotoDto> fullPhotos = zkDesignList.stream()
                .flatMap(zkDesign -> {
                    String id = zkDesign.getId();
                    ZkCorePhoto zkCorePhotoQuery = new ZkCorePhoto();
                    zkCorePhotoQuery.setBoreholeId(id);
                    zkCorePhotoQuery.setImageType("2");
                    List<ZkCorePhoto> zkCorePhotos = zkCorePhotoMapper.selectZkCorePhotoList(zkCorePhotoQuery);

                    // 创建用于存储此钻孔下所有有效照片URL的流
                    return zkCorePhotos.stream()
                            .flatMap(zkCorePhoto -> {
                                List<String> urlList = parseImageUrls(zkCorePhoto.getImages());
                                return urlList.stream()
                                        .map(url -> new FullPhotoDto(
                                                urlPreFix + StringUtils.substringAfter(url, Constants.RESOURCE_PREFIX),
                                                zkDesign.getBoreholeCode())
                                        );
                            });
                })
                .sorted(Comparator.comparing(FullPhotoDto::getBoreholeCode, this::compareNaturally))
                .collect(Collectors.toList());

        if (fullPhotos.isEmpty()) {
            throw new BaseException("项目内暂无岩芯照片");
        }
        // 返回包含所有完整照片信息的列表
        return fullPhotos;
    }


    /**
     * @param dataExportBo 包含项目id
     * @return 照片url列表
     * @Description: 返回岩芯拼接照片url列表
     * @author cq
     * @date 2024/4/29
     */
    Map<String, List<FullPhotoDto>> fetchJointData(DataExportBo dataExportBo) {
        // 日志记录开始获取照片列表
        log.info("获取岩芯照片列表");
        List<String> boreholeIds = dataExportBo.getBoreholeIds();
        List<ZkDesign> zkDesignList;
        if (boreholeIds == null || boreholeIds.isEmpty()) {
            // 查询项目所有钻孔
            LambdaQueryWrapper<ZkDesign> designLambdaQueryWrapper = new LambdaQueryWrapper<>();
            designLambdaQueryWrapper.eq(ZkDesign::getBelongProjectId, dataExportBo.getProjectId());

            zkDesignList = zkDesignMapper.selectList(designLambdaQueryWrapper);
        } else {
            // 查询用户指定钻孔
            zkDesignList = zkDesignMapper.selectBatchIds(boreholeIds);
        }

        Map<String, List<FullPhotoDto>> map = new HashMap<>();
        zkDesignList.forEach(zkDesign -> {
            // 根据钻孔ID查询关联的岩芯照片
            String id = zkDesign.getId();
            ZkCorePhoto zkCorePhotoQuery = new ZkCorePhoto();
            zkCorePhotoQuery.setBoreholeId(id);
            zkCorePhotoQuery.setImageType("1");
            List<ZkCorePhoto> zkCorePhotos = zkCorePhotoMapper.selectZkCorePhotoList(zkCorePhotoQuery);

            // 对设计列表进行流式处理，以获取每个设计关联的整孔照片信息
            List<FullPhotoDto> fullPhotos = zkCorePhotos.stream().flatMap(zkCorePhoto -> {

                // 如果岩芯照片存在，尝试解析并获取照片的URL
                List<String> urlList = parseImageUrls(zkCorePhoto.getImages());
                if (!urlList.isEmpty()) {
                    return urlList.stream().map(u -> {
                        // 构造完整照片URL，并创建FullPhotoDto对象
                        String url = urlPreFix + StringUtils.substringAfter(u, Constants.RESOURCE_PREFIX);
                        return new FullPhotoDto(url, zkDesign.getBoreholeCode());
                    });

                }

                // 如果没有获取到有效照片信息，则返回空流
                return Stream.empty();
            }).collect(Collectors.toList());
            if (!fullPhotos.isEmpty()) {
                map.put(zkDesign.getBoreholeCode(), fullPhotos);
            }
        });

        if (map.isEmpty()) {
            throw new BaseException("所选钻孔暂无岩芯照片，导出失败");
        }
        // 返回包含所有完整照片信息的列表
        return map;
    }


    /**
     * @Description: 导出整孔照片pdf
     * @author cq
     * @date 2024/6/18
     */
    public void exportPdf(UkProjectVo ukProjectVo, List<FullPhotoDto> fullPhotos, String pageFormat, HttpServletResponse response, Boolean returnDownloadLink) {

        try {
            String path = jasperDataMapper.getSysConfig("core.photo.logo");
            String [] arr = path.split(",");
            String filePath = null;
            if(arr.length>0){
                filePath = urlPreFix+ arr[0].replace("/profile","");
                log.info("===============公司logo:{}==============",filePath);
            }
            File file = FileExportUtils.createFullHolePhotographPdf(ukProjectVo.getProjectName(), "广东省建筑设计研究院集团股份有限公司",filePath, fullPhotos, pageFormat);
            if (Boolean.TRUE.equals(returnDownloadLink)) {
                writeDownloadLink(file, response);
            } else {
                FileExportUtils.exportPdf(file, response);
            }
        } catch (Exception e) {
            log.error("PDF导出失败", e);
            throw new BaseException("PDF导出失败");
        }

    }

    /**
     * @Description: 导出岩芯拼接pdf
     * @author cq
     * @date 2024/6/18
     */
    public void exportJointPdf(UkProjectVo ukProjectVo, Map<String, List<FullPhotoDto>> map, String pageFormat, HttpServletResponse response, Boolean returnDownloadLink) {
        try {
            String path = jasperDataMapper.getSysConfig("core.photo.logo");
            String [] arr = path.split(",");
            String filePath = null;
            if(arr.length>0){
                 filePath = urlPreFix+ arr[0].replace("/profile","");
                log.info("===============调整后编录文件路径:{}==============",filePath);
            }
            File file = FileExportUtils.createCoreJointPhotographPdf(ukProjectVo.getProjectName(), "广东省建筑设计研究院集团股份有限公司",filePath, map, pageFormat);
            if (Boolean.TRUE.equals(returnDownloadLink)) {
                writeDownloadLink(file, response);
            } else {
                FileExportUtils.exportPdf(file, response);
            }
        } catch (Exception e) {
            log.error("PDF导出失败", e);
            throw new BaseException("PDF导出失败");
        }
    }

    private void writeDownloadLink(File file, HttpServletResponse response) throws IOException {
        String filePath = saveExportFile(file);
        AjaxResult result = AjaxResult.success("导出成功", filePath)
                .put("size", file.length());

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new ObjectMapper().writeValueAsString(result));
    }

    private String saveExportFile(File sourceFile) throws IOException {
        String relativePath = "export/" + DateUtils.datePath() + "/" + IdUtils.fastSimpleUUID() + ".pdf";
        File targetFile = new File(UtumConfig.getUploadPath(), relativePath);
        File parent = targetFile.getParentFile();
        if (!parent.exists() && !parent.mkdirs()) {
            throw new IOException("创建导出目录失败");
        }
        Files.copy(sourceFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return Constants.RESOURCE_PREFIX + "/upload/" + relativePath.replace(File.separatorChar, '/');
    }

    public List<String> parseImageUrls(String json) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyList();  // 返回一个空列表
        }
        try {
            return JSON.parseArray(json, String.class);
        } catch (JSONException e) {
            System.err.println("解析错误，输入的JSON格式不正确: " + e.getMessage());
            return Collections.emptyList();  // 返回一个空列表以避免进一步的错误
        }
    }

    /**
     * 自然排序比较方法，将字符串中的数字部分按数值大小比较
     * 例如：XZK37 < XZK232 < XZK233
     */
    private int compareNaturally(String s1, String s2) {
        int i1 = 0, i2 = 0;
        int len1 = s1.length(), len2 = s2.length();

        while (i1 < len1 && i2 < len2) {
            // 检查当前字符是否为数字
            boolean isDigit1 = Character.isDigit(s1.charAt(i1));
            boolean isDigit2 = Character.isDigit(s2.charAt(i2));

            if (isDigit1 && isDigit2) {
                // 两个都是数字，提取完整的数字部分进行比较
                int num1Start = i1;
                int num2Start = i2;

                // 提取s1中的数字
                while (i1 < len1 && Character.isDigit(s1.charAt(i1))) {
                    i1++;
                }

                // 提取s2中的数字
                while (i2 < len2 && Character.isDigit(s2.charAt(i2))) {
                    i2++;
                }

                // 将提取的数字字符串转换为整数进行比较
                String numStr1 = s1.substring(num1Start, i1);
                String numStr2 = s2.substring(num2Start, i2);

                try {
                    long n1 = Long.parseLong(numStr1);
                    long n2 = Long.parseLong(numStr2);
                    if (n1 != n2) {
                        return Long.compare(n1, n2);
                    }
                } catch (NumberFormatException e) {
                    // 如果数字太大无法解析，则按字符串比较
                    int cmp = numStr1.compareTo(numStr2);
                    if (cmp != 0) {
                        return cmp;
                    }
                }
            } else if (isDigit1) {
                // s1是数字，s2不是，数字排在前面
                return -1;
            } else if (isDigit2) {
                // s2是数字，s1不是，数字排在前面
                return 1;
            } else {
                // 两个都不是数字，按字符比较
                char c1 = s1.charAt(i1);
                char c2 = s2.charAt(i2);
                if (c1 != c2) {
                    return Character.compare(c1, c2);
                }
                i1++;
                i2++;
            }
        }

        // 如果一个字符串是另一个的前缀，则较短的排在前面
        return Integer.compare(len1, len2);
    }

}
