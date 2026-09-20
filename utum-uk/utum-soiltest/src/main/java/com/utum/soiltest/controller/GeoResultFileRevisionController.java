package com.utum.soiltest.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.model.LoginUser;
import com.utum.common.utils.SecurityUtils;
import com.utum.soiltest.domain.GeoResultFileRevision;
import com.utum.soiltest.service.IGeoResultFileRevisionService;

/**
 * 成果文件修订历史Controller
 * 
 * @author utum
 * @date 2026-03-10
 */
@RestController
@RequestMapping("/soil-test/result-revision")
public class GeoResultFileRevisionController extends BaseController {

    @Autowired
    private IGeoResultFileRevisionService revisionService;

    /**
     * 上传修订文件
     */
    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("approvalId") String approvalId,
                              @RequestParam("businessType") String businessType,
                              @RequestParam(value = "zkCode", required = false) String zkCode,
                              @RequestParam(value = "sampCode", required = false) String sampCode,
                              @RequestParam("file") MultipartFile file,
                              @RequestParam(value = "remark", required = false) String remark) {
        // 校验文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null) {
            String ext = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            boolean curveType = "6".equals(businessType) || "7".equals(businessType);
            boolean allowed = curveType ? "pdf".equals(ext) : ("xls".equals(ext) || "xlsx".equals(ext));
            if (!allowed) {
                if (curveType) {
                    return AjaxResult.error("曲线成果只支持上传PDF文件");
                }
                return AjaxResult.error("只支持上传Excel文件（.xls/.xlsx）");
            }
        }

        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long userId = loginUser.getUserId();
        String userName = loginUser.getUser().getNickName();

        int newVersion = revisionService.uploadRevision(approvalId, businessType,
                zkCode, sampCode, file, remark, userId, userName);

        AjaxResult result = AjaxResult.success("修订上传成功");
        result.put("version", newVersion);
        return result;
    }

    /**
     * 恢复到某个历史版本，并新增一条最新修订记录
     */
    @PostMapping("/restore")
    public AjaxResult restore(@RequestParam("approvalId") String approvalId,
                              @RequestParam("businessType") String businessType,
                              @RequestParam("revisionId") String revisionId,
                              @RequestParam(value = "remark", required = false) String remark) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long userId = loginUser.getUserId();
        String userName = loginUser.getUser().getNickName();

        int newVersion = revisionService.restoreRevision(approvalId, businessType, revisionId, remark, userId, userName);

        AjaxResult result = AjaxResult.success("版本恢复成功");
        result.put("version", newVersion);
        return result;
    }

    /**
     * 查询修订历史列表
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam("approvalId") String approvalId,
                           @RequestParam("businessType") String businessType,
                           @RequestParam(value = "zkCode", required = false) String zkCode,
                           @RequestParam(value = "sampCode", required = false) String sampCode) {
        List<GeoResultFileRevision> list = revisionService.listRevisions(approvalId, businessType, zkCode, sampCode);
        return success(list);
    }

    /**
     * 查询是否有修订记录
     */
    @GetMapping("/hasRevisions")
    public AjaxResult hasRevisions(@RequestParam("approvalId") String approvalId,
                                   @RequestParam("businessType") String businessType,
                                   @RequestParam(value = "zkCode", required = false) String zkCode,
                                   @RequestParam(value = "sampCode", required = false) String sampCode) {
        boolean has = revisionService.hasRevisions(approvalId, businessType, zkCode, sampCode);
        AjaxResult result = AjaxResult.success();
        result.put("hasRevisions", has);
        return result;
    }
}
