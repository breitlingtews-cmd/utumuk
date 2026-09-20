package com.utum.borehole.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.*;
import com.utum.borehole.domain.dto.*;
import com.utum.borehole.service.*;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.constant.Constants;
import com.utum.common.core.domain.ExcelExp;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.poi.ExcelUtilManySheet;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 钻孔设计Controller
 *
 * @author gjh
 * @date 2024-04-23
 */
@RestController
@RequestMapping("/borehole-design")
public class ZkDesignController extends BaseController {
    @Autowired
    private IZkDesignService zkDesignService;
    @Autowired
    private IZkMeasureService zkMeasureService;
    @Autowired
    private IZkOpenHoleService zkOpenHoleService;
    @Autowired
    private IZkEndingInfoService zkEndingInfoService;
    @Autowired
    private IZkSamplingService zkSamplingService;
    @Autowired
    private IZkRoundTripService zkRoundTripService;
    @Autowired
    private IZkStratumDescriptionService zkStratumDescriptionService;
    @Autowired
    private IZkInsituTestService zkInsituTestService;
    @Autowired
    private IZkWaterLevelService zkWaterLevelService;
    @Autowired
    private IZkCorePhotoService zkCorePhotoService;
    @Autowired
    private IZkMeasureRetestService zkMeasureRetestService ;

    /**
     * @param zkDesign 钻孔设计查询参数
     * @param orderBy  排序参数
     * @return 返回分页的钻孔设计列表数据
     * @Description 查询钻孔设计列表
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkDesign zkDesign, @RequestParam(required = false) String orderBy) {
        startPage();
        List<ZkDesign> list = zkDesignService.listAll(zkDesign, orderBy);
        return getDataTable(list);
    }

    /**
     * @Description: 根据钻孔编号模糊查询
     * @author cq
     * @date 2024/5/14
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:list')")
    @GetMapping("/listAllLikeBoreholeCode")
    public TableDataInfo listAllLikeBoreholeCode(ZkDesign zkDesign, @RequestParam(required = false) String orderBy) {
        startPage();
        List<ZkDesign> list = zkDesignService.listAllLikeBoreholeCode(zkDesign, orderBy);
        return getDataTable(list);
    }


    /**
     * @param id 钻孔设计的唯一标识ID
     * @return 返回钻孔设计详情或错误信息
     * @Description 通过ID获取单条钻孔设计数据
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:get')")
    @GetMapping("/{id}")
    public AjaxResult get(@PathVariable String id) {
        ZkDesign zkDesign = zkDesignService.findById(id);
        return zkDesign != null ? AjaxResult.success(zkDesign) : AjaxResult.error("未找到对应的钻孔设计数据");
    }

    /**
     * @param zkDesign 钻孔设计详细信息
     * @return 返回添加操作的结果
     * @Description 添加钻孔设计
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:add')")
    @Log(title = "钻孔设计", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/add")
    public AjaxResult add(@Valid @RequestBody ZkDesign zkDesign) {
        boolean saved = zkDesignService.add(zkDesign);
        return saved ? AjaxResult.success() : AjaxResult.error("添加失败");
    }

    /**
     * @param ids 钻孔设计的唯一标识ID
     * @return 返回删除操作的结果
     * @Description 删除钻孔设计
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:remove')")
    @Log(title = "钻孔设计", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult delete(@Valid @RequestParam List<String> ids) {
        Map<String, Integer> result = zkDesignService.delete(ids);
        if (result.get("failed") > 0) {
            return AjaxResult.error("部分删除失败", result);
        }
        return AjaxResult.success("全部删除成功", result);
    }

    /**
     * @param zkDesign 钻孔设计的更新信息
     * @return 返回更新操作的结果
     * @Description 更新钻孔设计
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:update')")
    @Log(title = "钻孔设计", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult update(@Valid @RequestBody ZkDesign zkDesign) {
        boolean updated = zkDesignService.update(zkDesign);
        return updated ? AjaxResult.success() : AjaxResult.error("更新失败，请检查你的钻孔编号");
    }

    /**
     * @param file            上传的Excel文件
     * @param belongProjectId 所属项目ID
     * @param epsg            EPSG坐标代码
     * @return 返回导入excel的结果
     * @Description
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:add')")
    @Log(title = "钻孔设计", businessType = BusinessType.IMPORT)
    @ProjectDataWriteAuthScope
    @PostMapping("/import/excel")
    public AjaxResult uploadStratum(@RequestParam("file") MultipartFile file, @RequestParam("belongProjectId") String belongProjectId,
                                    @RequestParam("epsg") Integer epsg, @RequestParam("boreCreator") String boreCreator) throws IOException {
        ExcelUtil<ZkDesign> util = new ExcelUtil<>(ZkDesign.class);
        List<ZkDesign> zkDesignsList = util.importExcel(file.getInputStream());
        String message = zkDesignService.uploadZKDesign(zkDesignsList, belongProjectId, epsg, boreCreator);
        return success(message);
    }

    /**
     * @return 返回生成Excel模板的字节数组和用于文件下载的HTTP响应头。
     * @Description 生成基于ZkDesignImportDTO类结构的Excel模板。此方法创建一个Excel文件模板，用于客户端下载并填写数据。生成的文件格式为XLSX。
     * @Author gjh
     * @Date 2024/4/24
     */
    @PostMapping("/template")
    public void importTemplate(HttpServletResponse response, @RequestParam("projectType") String projectType) {
        //线路项目或非单工点项目
        if((projectType!=null&& "铁路,地铁,公路,水运".contains(projectType))){
            ExcelUtil<ZkDesignImportMultiPointDTO> util = new ExcelUtil<>(ZkDesignImportMultiPointDTO.class);
            util.importTemplateExcel(response, "钻孔设计数据");
        } else {
            ExcelUtil<ZkDesignImportDTO> util = new ExcelUtil<>(ZkDesignImportDTO.class);
            util.importTemplateExcel(response, "钻孔设计数据");
        }

    }

    /**
     * 获取项目内每种状态的钻孔的数量
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:get')")
    @GetMapping(value = "/getDesignWithStatus")
    public AjaxResult getDesignWithStatus(@RequestParam String projectId, @RequestParam(required = false) String groupBy) {
        return success(zkDesignService.getDesignWithStatus(projectId, groupBy));
    }

    /**
     * 根据传递的月份获取项目的钻孔相关信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:get')")
    @GetMapping(value = "/getBoreInfoByMonth")
    public AjaxResult getBoreInfoByMonth(@RequestParam String projectId, @RequestParam String month) {
        return success(zkDesignService.getBoreInfoByMonth(projectId, month));
    }

    /**
     * 导出钻孔设计列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:export')")
    @Log(title = "钻孔设计", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkDesign zkDesign) {
        List<ZkDesign> list = zkDesignService.listAll(zkDesign, null);
        ExcelUtil<ZkDesign> util = new ExcelUtil<>(ZkDesign.class);
        util.exportExcel(response, list, "钻孔设计数据");
    }

    @PreAuthorize("@ss.hasPermi('borehole:design:list')")
    @GetMapping("/listWithGeom")
    public AjaxResult listWithGeom(ZkDesign zkDesign) {
        List<ZkDesign> list;
        try {
            list = zkDesignService.listWithGeom(zkDesign);
        } catch (Exception e) {
            logger.error("坐标转换异常", e);
            throw new BaseException("经纬度超出了有效范围，坐标转换失败");
        }
        list.forEach(item -> {
            if ("POINT(inf inf)".equals(item.getGeom())) {
                throw new BaseException("坐标系统不匹配,坐标转换失败，请检查原始数据的坐标系");
            }
        });
        return success(list);
    }

    /**
     * 获取项目内工点信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:query')")
    @GetMapping(value = "/workpoints")
    public AjaxResult getWorkPoints(@RequestParam String belongProjectId) {
        return success(zkDesignService.getWorkPoints(belongProjectId));
    }


    @PreAuthorize("@ss.hasPermi('borehole:design:list')")
    @GetMapping("/listWithGeom4326")
    public TableDataInfo listWithGeom4326(ZkDesign zkDesign) {
        startPage();
        List<ZkDesign> list;
        try {
            list = zkDesignService.listWithGeom4326(zkDesign);
        } catch (Exception e) {
            logger.error("坐标转换异常", e);
            throw new BaseException("经纬度超出了有效范围，坐标转换失败");
        }
        list.forEach(item -> {
            if ("POINT(inf inf)".equals(item.getGeom())) {
                throw new BaseException("坐标系统不匹配,坐标转换失败，请检查原始数据的坐标系");
            }
        });
        return getDataTable(list);
    }


    /**
     * 导出钻孔设计列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:export')")
    @Log(title = "钻孔设计", businessType = BusinessType.EXPORT)
    @PostMapping("/export/allBoreData")
    public void exportAllBoreData(HttpServletResponse response, ZkDesign zkDesign) {
        List<ZkDesign> designs = zkDesignService.listAll(zkDesign, null);

        ZkOpenHoleQuery zkOpenHoleQuery = new ZkOpenHoleQuery();
        zkOpenHoleQuery.setBoreholeId(zkDesign.getId());
        List<ZkOpenHole> zkOpenHoles = zkOpenHoleService.selectZkOpenHoleList(zkOpenHoleQuery);

        ZkEndingInfo zkEndingInfo = zkEndingInfoService.findByBoreholeIdSingle(zkDesign.getId());
        ArrayList<ZkEndingInfo> zkEndingInfos = new ArrayList<>();
        zkEndingInfos.add(zkEndingInfo);

        ZkRoundTripQuery zkRoundTripQuery = new ZkRoundTripQuery();
        zkRoundTripQuery.setBoreholeId(zkDesign.getId());
        List<ZkRoundTrip> zkRoundTrips = zkRoundTripService.selectZkRoundTripList(zkRoundTripQuery);

        ZkStratumDescriptionQuery zkStratumDescriptionQuery = new ZkStratumDescriptionQuery();
        zkStratumDescriptionQuery.setBoreholeId(zkDesign.getId());
        List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionService.selectZkStratumDescriptionList(zkStratumDescriptionQuery);

        ZkSamplingQuery zkSamplingQuery = new ZkSamplingQuery();
        zkSamplingQuery.setBoreholeId(zkDesign.getId());
        List<ZkSampling> zkSamplings = zkSamplingService.selectZkSamplingList(zkSamplingQuery);

        ZkInsituTestQuery zkInsituTestQuery = new ZkInsituTestQuery();
        zkInsituTestQuery.setBoreholeId(zkDesign.getId());
        List<ZkInsituTest> zkInsituTests = zkInsituTestService.selectZkInsituTestList(zkInsituTestQuery);

        List<ZkWaterLevel> zkWaterLevels = zkWaterLevelService.selectZkWaterLevelByBoreholeId(zkDesign.getId());

        ExcelExp e1 = new ExcelExp("钻孔设计", designs, ZkDesign.class);
        ExcelExp e2 = new ExcelExp("开孔记录", zkOpenHoles, ZkOpenHole.class);
        ExcelExp e3 = new ExcelExp("终孔记录", zkEndingInfos, ZkEndingInfo.class);
        ExcelExp e4 = new ExcelExp("回次记录", zkRoundTrips, ZkRoundTrip.class);
        ExcelExp e5 = new ExcelExp("地层描述记录", zkStratumDescriptions, ZkStratumDescription.class);
        ExcelExp e6 = new ExcelExp("取样记录", zkSamplings, ZkSampling.class);
        ExcelExp e7 = new ExcelExp("地下水记录", zkWaterLevels, ZkWaterLevel.class);
        ExcelExp e8 = new ExcelExp("原位试验记录", zkInsituTests, ZkInsituTest.class);

        List<ExcelExp> mySheet = new ArrayList<>();
        mySheet.add(e1);
        mySheet.add(e2);
        mySheet.add(e3);
        mySheet.add(e4);
        mySheet.add(e5);
        mySheet.add(e6);
        mySheet.add(e7);
        mySheet.add(e8);

        ExcelUtilManySheet<List<ExcelExp>> util2 = new ExcelUtilManySheet<>(mySheet);
        try {
            util2.exportExcelManySheet(response, mySheet);
        } catch (IOException e) {
            throw new BaseException("导出失败");
        }

    }

    /**
     * @Description: 查询钻孔设计列表 过滤掉已经有测量数据的钻孔
     * @author cq
     * @date 2024/5/31
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:list')")
    @GetMapping("/listFilterAlreadyMeasure")
    public TableDataInfo listFilterAlreadyMeasure(ZkDesign zkDesign, @RequestParam(required = false) String orderBy) {
        startPage();
        List<ZkDesign> list = zkDesignService.listAll(zkDesign, orderBy);
        List<ZkDesign> filterList = list.stream().filter(item -> {
            ZkMeasureQuery zkMeasureQuery = new ZkMeasureQuery();
            zkMeasureQuery.setBoreholeId(item.getId());
            LambdaQueryWrapper<ZkMeasure> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ZkMeasure::getBoreholeId, item.getId());
            long count = zkMeasureService.count(queryWrapper);
            return count == 0;
        }).collect(Collectors.toList());
        return getDataTable(filterList);
    }

    /**
     * @Description: 查询有岩芯照片的钻孔列表
     * @author cq
     * @date 2024/6/18
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:list')")
    @GetMapping("/listFilterCorePhoto")
    public TableDataInfo listFilterCorePhoto(ZkDesign zkDesign, @RequestParam(required = false) String orderBy) {
        startPage();
        List<ZkDesign> list = zkDesignService.listAll(zkDesign, orderBy);
        List<ZkDesign> filterList = list.stream().filter(design -> {
            // 根据钻孔ID查询关联的岩芯照片
            String id = design.getId();
            ZkCorePhoto zkCorePhotoQuery = new ZkCorePhoto();
            zkCorePhotoQuery.setBoreholeId(id);
            List<ZkCorePhoto> zkCorePhotos = zkCorePhotoService.selectZkCorePhotoList(zkCorePhotoQuery);

            // 如果岩芯照片存在
            if (!zkCorePhotos.isEmpty()) {
                for (ZkCorePhoto zkCorePhoto : zkCorePhotos) {
                    if (zkCorePhoto.getImages() != null) {
                        return true;
                    }
                }
            }
            return false;
        }).collect(Collectors.toList());
        return getDataTable(filterList);
    }

    /**
     * @Description: 查询钻孔设计列表 过滤掉已经有测量数据的钻孔
     * @author cq
     * @date 2024/5/31
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:list')")
    @GetMapping("/listFilterAlreadyMeasureRetest")
    public TableDataInfo listFilterAlreadyMeasureRetest(ZkDesign zkDesign, @RequestParam(required = false) String orderBy) {
        startPage();
        List<ZkDesign> list = zkDesignService.listAll(zkDesign, orderBy);
        List<ZkDesign> filterList = list.stream().filter(item -> {
            ZkMeasureQuery zkMeasureQuery = new ZkMeasureQuery();
            zkMeasureQuery.setBoreholeId(item.getId());
            long count = zkMeasureRetestService.selectCount(zkMeasureQuery);
            return count == 0;
        }).collect(Collectors.toList());
        return getDataTable(filterList);
    }

    /**
     * @param zkDesign 钻孔设计查询参数
     * @param orderBy  排序参数
     * @return 返回分页的钻孔设计列表数据（包含终孔时间）
     * @Description 查询钻孔设计列表并关联终孔时间信息（使用SQL关联查询）
     * @Author system
     * @Date 2025/11/19
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:list')")
    @GetMapping("/listWithEndingTime")
    public TableDataInfo listWithEndingTime(ZkDesign zkDesign, @RequestParam(required = false) String orderBy) {
        startPage();
        List<ZkDesign> list = zkDesignService.listAllWithEndingTime(zkDesign, orderBy);
        return getDataTable(list);
    }

    /**
     * @param batchUpdateDTO 钻孔设计的更新信息
     * @return 返回更新操作的结果
     * @Description 钻孔设计批量更新部分字段
     * @Author hbr
     * @Date 2025/9/16
     */
    @PreAuthorize("@ss.hasPermi('borehole:design:update')")
    @Log(title = "钻孔设计", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/batchUpdate")
    public AjaxResult batchUpdate(@Valid @RequestBody ZkDesignBatchUpdateDTO batchUpdateDTO) {
     return zkDesignService.batchUpdate(batchUpdateDTO);
    }

}
