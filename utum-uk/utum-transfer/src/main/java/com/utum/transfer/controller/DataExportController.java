package com.utum.transfer.controller;

import com.utum.common.annotation.Log;
import com.utum.common.config.UtumConfig;
import com.utum.common.constant.Constants;
import com.utum.common.enums.BusinessType;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.DictUtils;
import com.utum.common.utils.StringUtils;
import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.service.BeanService;
import com.utum.transfer.service.IDataExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 数据导出Controller
 *
 * @author cq
 * @date 2024/4/28
 */
@RestController
@RequestMapping("/transfer/export")
@RequiredArgsConstructor
public class DataExportController {

    private final BeanService beanService;

    @PreAuthorize("@ss.hasPermi('transfer:export:export')")
    @Log(title = "数据导出", businessType = BusinessType.EXPORT)
    @PostMapping
    public void export(@RequestBody DataExportBo dataExportBo, HttpServletResponse response) {
        String className = DictUtils.getDictValue("data_export_type", dataExportBo.getType());
        if (StringUtils.isEmpty(className)) {
            throw new BaseException("传入的导出类型有误");
        }
        IDataExportService dataExportService = beanService.getBeanByName(className);
        dataExportService.run(dataExportBo, response);
    }

    /**
     * 下载已生成的导出文件，支持HTTP Range断点续传。
     */
    @GetMapping("/download")
    public void download(@RequestParam("path") String path,
                         @RequestParam(value = "filename", required = false) String filename,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        File file = resolveProfileFile(path);
        if (!file.exists() || !file.isFile()) {
            throw new BaseException("下载文件不存在");
        }

        String downloadName = StringUtils.isEmpty(filename) ? file.getName() : filename;
        long fileLength = file.length();
        long start = 0;
        long end = fileLength - 1;
        boolean partial = false;

        String rangeHeader = request.getHeader("Range");
        if (StringUtils.isNotEmpty(rangeHeader) && rangeHeader.startsWith("bytes=")) {
            long[] range = parseRange(rangeHeader, fileLength);
            start = range[0];
            end = range[1];
            partial = true;
        }

        long contentLength = end - start + 1;
        try {
            setDownloadHeaders(response, downloadName, fileLength, start, end, contentLength, partial);
            writeFileRange(file, response.getOutputStream(), start, contentLength);
        } catch (IOException e) {
            throw new BaseException("下载文件失败");
        }
    }

    private File resolveProfileFile(String path) {
        if (StringUtils.isEmpty(path) || path.contains("..")) {
            throw new BaseException("下载路径非法");
        }

        String relativePath = path;
        if (relativePath.startsWith(Constants.RESOURCE_PREFIX)) {
            relativePath = StringUtils.substringAfter(relativePath, Constants.RESOURCE_PREFIX);
        }
        while (relativePath.startsWith("/") || relativePath.startsWith("\\")) {
            relativePath = relativePath.substring(1);
        }

        try {
            File profileRoot = new File(UtumConfig.getProfile()).getCanonicalFile();
            File file = new File(profileRoot, relativePath).getCanonicalFile();
            String rootPath = profileRoot.getPath();
            String filePath = file.getPath();
            if (!filePath.equals(rootPath) && !filePath.startsWith(rootPath + File.separator)) {
                throw new BaseException("下载路径非法");
            }
            return file;
        } catch (IOException e) {
            throw new BaseException("下载路径非法");
        }
    }

    private long[] parseRange(String rangeHeader, long fileLength) {
        String rangeValue = rangeHeader.substring("bytes=".length()).trim();
        int commaIndex = rangeValue.indexOf(',');
        if (commaIndex >= 0) {
            rangeValue = rangeValue.substring(0, commaIndex);
        }

        long start;
        long end;
        int dashIndex = rangeValue.indexOf('-');
        if (dashIndex < 0) {
            throw new BaseException("Range请求头非法");
        }

        String startText = rangeValue.substring(0, dashIndex).trim();
        String endText = rangeValue.substring(dashIndex + 1).trim();
        try {
            if (StringUtils.isEmpty(startText)) {
                long suffixLength = Long.parseLong(endText);
                start = Math.max(fileLength - suffixLength, 0);
                end = fileLength - 1;
            } else {
                start = Long.parseLong(startText);
                end = StringUtils.isEmpty(endText) ? fileLength - 1 : Long.parseLong(endText);
            }
        } catch (NumberFormatException e) {
            throw new BaseException("Range请求头非法");
        }

        if (start < 0 || end < start || start >= fileLength) {
            throw new BaseException("Range请求范围非法");
        }
        return new long[]{start, Math.min(end, fileLength - 1)};
    }

    private void setDownloadHeaders(HttpServletResponse response,
                                    String filename,
                                    long fileLength,
                                    long start,
                                    long end,
                                    long contentLength,
                                    boolean partial) throws IOException {
        String encodedFileName = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString()).replace("+", "%20");
        response.setContentType("application/pdf");
        response.setHeader("Accept-Ranges", "bytes");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName);
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition, Content-Length, Content-Range, Accept-Ranges");
        response.setHeader("Content-Length", String.valueOf(contentLength));
        if (partial) {
            response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
            response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);
        }
    }

    private void writeFileRange(File file, OutputStream outputStream, long start, long contentLength) throws IOException {
        byte[] buffer = new byte[64 * 1024];
        long remaining = contentLength;

        try (RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r")) {
            randomAccessFile.seek(start);
            while (remaining > 0) {
                int len = randomAccessFile.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                if (len == -1) {
                    break;
                }
                outputStream.write(buffer, 0, len);
                remaining -= len;
            }
            outputStream.flush();
        }
    }
}
