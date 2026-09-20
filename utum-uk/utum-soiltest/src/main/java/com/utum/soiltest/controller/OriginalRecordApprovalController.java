package com.utum.soiltest.controller;

import com.utum.common.annotation.Log;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.soiltest.domain.OriginalRecordApproval.*;
import com.utum.soiltest.service.impl.OriginalRecordApprovalService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.Collections;

@RestController
@RequiredArgsConstructor
@RequestMapping("/soil-test/original-approval")
public class OriginalRecordApprovalController extends BaseController {
    private final OriginalRecordApprovalService service;
    @GetMapping("/metadata") public AjaxResult metadata(@RequestParam String projectId) { return success(service.metadata(projectId)); }
    @GetMapping("/candidates") public AjaxResult candidates(Query query) { return success(service.candidates(query)); }
    @GetMapping("/list") public AjaxResult list(Query query) { return success(service.list(query)); }
    @GetMapping("/pending-count") public AjaxResult count(@RequestParam(required = false) String projectId) {
        return success(Collections.singletonMap("total", service.pendingCount(projectId)));
    }
    @GetMapping("/{id}") public AjaxResult detail(@PathVariable String id) { return success(service.detail(id)); }
    @PostMapping("/preflight") public AjaxResult preflight(@RequestBody Submit input) {
        String existingId = service.existingSubmission(input);
        if (existingId != null) return success(Collections.emptyList()).put("existingId", existingId);
        return success(service.preflight(input));
    }
    @Log(title = "原始记录校核提交", businessType = BusinessType.INSERT)
    @PostMapping public AjaxResult submit(@RequestBody Submit input) { return success(Collections.singletonMap("id", service.submit(input))); }
    @Log(title = "原始记录校核操作", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/{operation}") public AjaxResult operate(@PathVariable String id, @PathVariable String operation,
                                                                @RequestBody Operation input) {
        service.operate(id, operation, input.getVersion(), input.getOpinion()); return success();
    }
    @PostMapping("/{id}/notify") public AjaxResult notifyAgain(@PathVariable String id) { service.notifyAgain(id); return success(); }
    @Log(title = "原始记录校核删除", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}") public AjaxResult delete(@PathVariable String id) { service.delete(id); return success(); }
    @GetMapping("/{id}/file") public void file(@PathVariable String id,
            @RequestParam(defaultValue = "final") String kind, HttpServletResponse response) throws IOException {
        File file = service.document(id, kind);
        response.setContentType("application/pdf"); response.setHeader("Cache-Control", "private, no-store");
        response.setHeader("Content-Disposition", "inline; filename=original-record-" + id + ".pdf");
        response.setContentLengthLong(file.length());
        try (InputStream input = new FileInputStream(file)) { StreamUtils.copy(input, response.getOutputStream()); }
    }
    @GetMapping("/{id}/items/{itemId}/file") public void sourceFile(@PathVariable String id,
            @PathVariable String itemId, HttpServletResponse response) throws IOException {
        File file = service.sourceDocument(id, itemId);
        response.setContentType("application/vnd.ms-excel"); response.setHeader("Cache-Control", "private, no-store");
        response.setHeader("Content-Disposition", "attachment; filename=" + file.getName());
        response.setContentLengthLong(file.length());
        try (InputStream input = new FileInputStream(file)) { StreamUtils.copy(input, response.getOutputStream()); }
    }
    @Data public static class Operation { private Integer version; private String opinion; }
}
