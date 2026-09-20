package com.utum.filemanage.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.StringUtils;
import com.utum.filemanage.domain.SoilTestFileDiffRequest;
import com.utum.filemanage.domain.SoilTestFileSyncItem;
import com.utum.filemanage.service.FileManageService;
import com.utum.filemanage.utils.FileHandlerUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson.JSONArray;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/7
 */
@Service
public class FileManageServiceImpl implements FileManageService {

    private static final String PROJECT_ROOT_FOLDER = "项目文件夹";
    private static final String SOIL_TEST_DATA_FOLDER = "土工试验数据";

    @Value("${utum.profile}")
    private  String basePath;

    /**
     * @Description 加载指定路径的文件夹内容。
     * @param path 文件夹路径。
     * @return 返回文件和目录列表的Ajax结果。
     * @Author gjh
     * @Date 2024/5/7
     */
    @Override
    public AjaxResult loadFolder(String path) {
        // 正则表达式检查路径
        String patternString = "^[^/]+/项目文件夹$";
        Pattern pattern = Pattern.compile(patternString);
        Matcher matcher = pattern.matcher(path);

        // 初始化目录和文件列表
        List<Map<String, Object>> directoryList = new ArrayList<>();
        List<Map<String, Object>> fileList = new ArrayList<>();
        // 创建文件对象，结合基础路径和传入的相对路径
        File file = new File(basePath +"/projectFile/"+path);

        // 检查路径是否符合正则表达式且文件或目录不存在
        if (matcher.matches() && !file.exists()) {
            // 进行目录初始化操作
            file.mkdirs(); // 创建目录
            return AjaxResult.success("目录初始化成功")
                    .put("fileList", fileList)
                    .put("directoryList", directoryList);
        }

        // 确保文件或目录存在
        if (file.exists()) {
            // 遍历给定目录下的所有文件和子目录
            for (File childFile : file.listFiles()) {
                // 创建一个映射来保存文件或目录的信息
                Map<String, Object> fileInfo = createFileInfoMap(childFile);
                // 判断是否为目录
                if (childFile.isDirectory()) {
                    fileInfo.put("isDirectory", 1); // 标记为目录
                    directoryList.add(fileInfo); // 添加到目录列表
                } else {
                    fileInfo.put("isDirectory", 0); // 标记为文件
                    fileInfo.put("length", formatFileSize(childFile.length())); // 添加文件大小信息
                    fileList.add(fileInfo); // 添加到文件列表
                }
            }
        }

        // 对目录列表进行按名称排序
        directoryList.sort(this::compareByName);
        // 对文件列表进行按名称排序
        fileList.sort(this::compareByName);

        // 返回结果，包含文件和目录列表
        return AjaxResult.success("操作成功")
                .put("fileList", fileList)
                .put("directoryList", directoryList);
    }

    /**
     * @Description 上传文件到指定路径。
     * @param path 目标路径。
     * @param file 待上传的文件。
     * @return 返回操作结果的Ajax结果。
     * @Author gjh
     * @Date 2024/5/9
     */
    @Override
    public AjaxResult uploadFile(String path, MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return AjaxResult.error("未选择文件");
            }

            String fileName = file.getOriginalFilename();
            String fileUrl = basePath + "/projectFile/" + path + "/" + fileName;

            File dest = new File(fileUrl);
            if (dest.exists()) {
                return AjaxResult.error("文件已存在");
            }

            file.transferTo(dest); // 保存文件
            AjaxResult ajax = AjaxResult.success();
            ajax.put("url", fileUrl);
            ajax.put("fileName", fileName);
            ajax.put("originalFilename", file.getOriginalFilename());
            ajax.put("message", "成功");

            return ajax;
        } catch (Exception e) {
            throw new BaseException("上传失败");
        }
    }

    /**
     * @Description 桌面端同步土工试验数据文件到：项目ID/项目文件夹/土工试验数据。
     * @param projectId 项目ID。
     * @param relativePath 本地同步目录内的相对路径。
     * @param fileName 文件名。
     * @param file 待同步文件。
     * @return 返回同步结果。
     */
    @Override
    public AjaxResult syncSoilTestDataFile(String projectId, String relativePath, String fileName, MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return AjaxResult.error("未选择文件");
            }

            String safeProjectId = sanitizePathSegment(projectId, "项目ID");
            String normalizedRelativePath = normalizeRelativePath(relativePath);
            String finalFileName = sanitizeFileName(firstNotBlank(fileName, file.getOriginalFilename()));
            String relativeDirectory = getRelativeDirectory(normalizedRelativePath);

            File projectFileRoot = new File(basePath + "/projectFile").getCanonicalFile();
            File targetDirectory = buildSoilTestTargetDirectory(projectFileRoot, safeProjectId, relativeDirectory);
            if (!targetDirectory.exists() && !targetDirectory.mkdirs()) {
                return AjaxResult.error("创建同步目录失败");
            }

            File targetFile = new File(targetDirectory, finalFileName).getCanonicalFile();
            ensureInsideRoot(projectFileRoot, targetFile);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            String archivePath = buildArchivePath(safeProjectId, relativeDirectory, finalFileName);
            return AjaxResult.success("同步成功")
                    .put("path", archivePath)
                    .put("fileName", finalFileName)
                    .put("originalFilename", file.getOriginalFilename());
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BaseException("同步土工试验数据文件失败");
        }
    }

    /**
     * @Description 比对桌面端本地清单与项目资料归档中的土工试验数据文件。
     * @param request 本地文件清单。
     * @return 返回远端缺失或内容不同的文件列表。
     */
    @Override
    public AjaxResult diffSoilTestDataFiles(SoilTestFileDiffRequest request) {
        try {
            if (request == null) {
                return AjaxResult.error("同步清单不能为空");
            }

            String safeProjectId = sanitizePathSegment(request.getProjectId(), "项目ID");
            List<SoilTestFileSyncItem> localFiles = request.getFiles() == null
                    ? Collections.emptyList()
                    : request.getFiles();

            File projectFileRoot = new File(basePath + "/projectFile").getCanonicalFile();
            List<Map<String, Object>> needUploadFiles = new ArrayList<>();
            List<Map<String, Object>> missingFiles = new ArrayList<>();
            List<Map<String, Object>> changedFiles = new ArrayList<>();
            List<Map<String, Object>> unchangedFiles = new ArrayList<>();

            for (SoilTestFileSyncItem item : localFiles) {
                Map<String, Object> diffItem = compareSoilTestFile(projectFileRoot, safeProjectId, item);
                boolean needUpload = Boolean.TRUE.equals(diffItem.get("needUpload"));
                String reason = String.valueOf(diffItem.get("reason"));

                if (needUpload) {
                    needUploadFiles.add(diffItem);
                    if ("missing".equals(reason)) {
                        missingFiles.add(diffItem);
                    } else {
                        changedFiles.add(diffItem);
                    }
                } else {
                    unchangedFiles.add(diffItem);
                }
            }

            return AjaxResult.success("差异比对完成")
                    .put("needUploadFiles", needUploadFiles)
                    .put("missingFiles", missingFiles)
                    .put("changedFiles", changedFiles)
                    .put("unchangedFiles", unchangedFiles)
                    .put("total", localFiles.size())
                    .put("needUploadCount", needUploadFiles.size());
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BaseException("比对土工试验数据文件失败");
        }
    }

    /**
     * @Description 在指定路径下添加新文件夹。
     * @param path 目标路径。
     * @param folderName 新文件夹的名称。
     * @return 返回操作结果的Ajax结果。
     * @Author gjh
     * @Date 2024/5/9
     */
    @Override
    public AjaxResult addFolder(String path, String folderName) {
        File file = new File(basePath + "/projectFile/" + path + "/"+folderName);
        if (!file.exists()){
            file.mkdirs();
        }
        return AjaxResult.success("创建成功");
    }

    /**
     * @Description 删除指定路径下的选定文件或文件夹。
     * @param path 文件路径。
     * @param selection 要删除的文件或文件夹列表。
     * @return 返回操作结果的Ajax结果。
     * @Author gjh
     * @Date 2024/5/9
     */
    @Override
    public AjaxResult deleteFiles(String path, List<Map<String, Object>> selection) {
        try {
            // 解析 JSON 字符串为 List<Map<String, Object>>
            for (Map<String, Object> object : selection) {
                // 构建文件路径
                File file = new File(basePath + "/projectFile/" + path + "/" + object.get("name"));

                // 判断是否为文件
                if (file.isFile()) {  // 为文件时调用删除文件方法
                    FileHandlerUtils.deleteFile(file.getAbsolutePath());
                } else {  // 为目录时调用删除目录方法
                    FileHandlerUtils.deleteDirectory(file.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error();
        }

        return AjaxResult.success("删除成功");
    }

    /**
     * @Description 复制文件或文件夹到新位置。
     * @param jsonData 包含源路径、目标路径和选定文件的JSON字符串。
     * @return 返回操作结果的Ajax结果。
     * @Author gjh
     * @Date 2024/5/9
     */
    @Override
    public AjaxResult copyFile(String jsonData) {
        JSONObject json = JSON.parseObject(jsonData);
        Map<String, Object> usermap = json.getInnerMap();
        String sourcePath = String.valueOf(usermap.get("sroucePath"));
        String targetPath = String.valueOf(usermap.get("targetPath"));
        List<Map<String, Object>> selection = (List<Map<String, Object>>) usermap.get("files");

        int successNum = 0;
        int failNum = 0;

        try {
            for (Map<String, Object> object : selection) {
                boolean success = processFile(object, sourcePath, targetPath);
                if (success) {
                    successNum++;
                } else {
                    failNum++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.success("成功 " + successNum + "项，失败" + failNum + "项");
        }
        return AjaxResult.success("成功 " + successNum + "项，失败" + failNum + "项");
    }

    /**
     * @Description 移动文件或文件夹到新位置。
     * @param jsonData 包含源路径、目标路径和选定文件的JSON字符串。
     * @return 返回操作结果的Ajax结果。
     * @Author gjh
     * @Date 2024/5/9
     */
    @Override
    public AjaxResult moveFile(String jsonData) {
        JSONObject json = JSON.parseObject(jsonData);
        Map<String, Object> usermap = json.getInnerMap();
        String sourcePath = String.valueOf(usermap.get("sroucePath"));
        String targetPath = String.valueOf(usermap.get("targetPath"));
        List<Map<String, Object>> selection = (List<Map<String, Object>>) usermap.get("files");

        int successNum = 0;
        int failNum = 0;

        try {
            for (Map<String, Object> object : selection) {
                boolean success = processMoveFile(object, sourcePath, targetPath);
                if (success) {
                    successNum++;
                } else {
                    failNum++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.success("移动文件过程中发生异常，成功 " + successNum + "项，失败 " + failNum + "项");
        }
        return AjaxResult.success("成功 " + successNum + "项，失败 " + failNum + "项");
    }

    /**
     * @Description 重命名指定路径下的文件或文件夹。
     * @param jsonData 包含文件路径、原文件名和新文件名的JSON字符串。
     * @return 返回操作结果的Ajax结果。
     * @Author gjh
     * @Date 2024/5/9
     */
    @Override
    public AjaxResult renameFile(String jsonData) {
        try {
            JSONObject json = JSONObject.parseObject(jsonData);
            Map<String, Object> usermap = json.getInnerMap();

            String path = String.valueOf(usermap.get("path"));
            String fileName = String.valueOf(usermap.get("fileName"));
            String rename = String.valueOf(usermap.get("rename"));

            File file = new File(basePath + "/projectFile/" + path + "/" + fileName);

            if (file.isFile()) {
                return renameFile(file, path, rename, true);
            } else {
                return renameFile(file, path, rename, false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error();
        }
    }

    @Override
    public void downloadFile(HttpServletResponse res, String fileName, String filePath) throws IOException {
        String fullFilePath = basePath + "/projectFile/" + filePath + "/" + fileName;

        File file = new File(fullFilePath);
        if (!file.exists() || !file.isFile()) {
            throw new RuntimeException("File not found.");
        }

        // Set response headers
        res.setContentType("application/octet-stream");
        String encodedFileName = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8.toString());
        res.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);

        // Stream the file contents to the response output stream
        try (FileInputStream in = new FileInputStream(file);
             OutputStream out = res.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        } catch (IOException e) {
            throw new IOException("Error writing file to output stream.", e);
        }
    }

    // 创建文件信息映射
    private Map<String, Object> createFileInfoMap(File file) {
        Map<String, Object> fileInfo = new HashMap<>();
        fileInfo.put("name", file.getName()); // 存储文件或目录名
        fileInfo.put("lastTime", formatDate(file.lastModified())); // 存储最后修改时间
        return fileInfo;
    }

    // 格式化日期
    private String formatDate(long milliSeconds) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm"); // 设置日期格式
        Date date = new Date(milliSeconds); // 创建日期对象
        return sdf.format(date); // 返回格式化的日期字符串
    }

    // 格式化文件大小为MB
    private double formatFileSize(long size) {
        return Math.round(size / 1024.0 / 1024.0 * 100) / 100.0; // 转换为MB并四舍五入到两位小数
    }

    // 按名称比较两个文件或目录
    private int compareByName(Map<String, Object> file1, Map<String, Object> file2) {
        // 使用字符串比较方法比较名称
        return ((String) file1.get("name")).compareTo((String) file2.get("name"));
    }

    private boolean processFile(Map<String, Object> fileData, String sourcePath, String targetPath) throws IOException {
        File file = new File(basePath + "/projectFile/" + sourcePath + "/" + fileData.get("name"));
        File targetFile = new File(basePath + "/projectFile/" +  targetPath + "/" + fileData.get("name"));

        if (file.isFile()) {
            return handleFile(file, targetFile);
        } else {
            return handleDirectory(file.getPath(), targetFile.getPath());
        }
    }

    private boolean handleFile(File source, File target) throws IOException {
        if (target.exists()) {
            return false;
        }
        return FileHandlerUtils.copyFile(source, target);
    }

    private boolean handleDirectory(String sourceDir, String targetDir) {
        if (new File(targetDir).exists()) {
            return false;
        }
        return FileHandlerUtils.copyDirectiory(sourceDir, targetDir);
    }

    private boolean processMoveFile(Map<String, Object> fileData, String sourcePath, String targetPath) throws IOException {
        File sourceFile = new File(basePath + "/projectFile/" + sourcePath + "/" + fileData.get("name"));
        File targetFile = new File(basePath + "/projectFile/" + targetPath + "/" + fileData.get("name"));

        if (sourceFile.isFile()) {
            return moveFile(sourceFile, targetFile);
        } else {
            return moveDirectory(sourceFile.getPath(), targetFile.getPath());
        }
    }

    private boolean moveFile(File source, File target) throws IOException {
        if (target.exists()) {
            return false;
        }
        boolean moved = source.renameTo(target);
        if (!moved && FileHandlerUtils.copyFile(source, target)) {
            return source.delete();
        }
        return moved;
    }

    private boolean moveDirectory(String sourceDir, String targetDir) throws IOException {
        File target = new File(targetDir);
        if (target.exists()) {
            return false;
        }
        File source = new File(sourceDir);
        boolean moved = source.renameTo(target);
        if (!moved && FileHandlerUtils.copyDirectiory(sourceDir, targetDir)) {
            return deleteDirectory(source);
        }
        return moved;
    }

    private boolean deleteDirectory(File directory) {
        File[] allContents = directory.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectory(file);
            }
        }
        return directory.delete();
    }

    private AjaxResult renameFile(File file, String path, String newName, boolean isFile) {
        String newFileName = isFile ? newName + "." + getExtension(file.getName()) : newName;
        File newFile = new File(basePath + "/projectFile/" + path + "/" + newFileName);
        boolean success = file.renameTo(newFile);
        return success ? AjaxResult.success() : AjaxResult.error();
    }

    private String getExtension(String fileName) {
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    private Map<String, Object> compareSoilTestFile(File projectFileRoot, String projectId, SoilTestFileSyncItem item) throws Exception {
        if (item == null) {
            throw new BaseException("同步清单项不能为空");
        }

        String normalizedRelativePath = normalizeRelativePath(item.getRelativePath());
        String itemFileName = firstNotBlank(item.getFileName(), getFileNameFromRelativePath(normalizedRelativePath));
        String finalFileName = sanitizeFileName(itemFileName);
        String relativeDirectory = getRelativeDirectory(normalizedRelativePath);

        File targetDirectory = buildSoilTestTargetDirectory(projectFileRoot, projectId, relativeDirectory);
        File targetFile = new File(targetDirectory, finalFileName).getCanonicalFile();
        ensureInsideRoot(projectFileRoot, targetFile);

        boolean exists = targetFile.exists() && targetFile.isFile();
        boolean needUpload = false;
        String reason = "same";
        Long remoteSize = null;
        String remoteSha256 = null;

        if (!exists) {
            needUpload = true;
            reason = "missing";
        } else {
            remoteSize = targetFile.length();
            if (item.getSize() != null && !item.getSize().equals(remoteSize)) {
                needUpload = true;
                reason = "size";
            } else if (!isBlank(item.getSha256())) {
                remoteSha256 = calculateSha256(targetFile);
                if (!item.getSha256().equalsIgnoreCase(remoteSha256)) {
                    needUpload = true;
                    reason = "hash";
                }
            }
        }

        String archivePath = buildArchivePath(projectId, relativeDirectory, finalFileName);
        Map<String, Object> diffItem = new HashMap<>();
        diffItem.put("relativePath", isBlank(normalizedRelativePath) ? finalFileName : normalizedRelativePath);
        diffItem.put("fileName", finalFileName);
        diffItem.put("archivePath", archivePath);
        diffItem.put("needUpload", needUpload);
        diffItem.put("reason", reason);
        diffItem.put("remoteExists", exists);
        diffItem.put("localSize", item.getSize());
        diffItem.put("remoteSize", remoteSize);
        diffItem.put("localSha256", item.getSha256());
        diffItem.put("remoteSha256", remoteSha256);
        diffItem.put("lastModified", item.getLastModified());
        return diffItem;
    }

    private File buildSoilTestTargetDirectory(File projectFileRoot, String projectId, String relativeDirectory) throws IOException {
        File targetDirectory = new File(projectFileRoot,
                projectId + File.separator + PROJECT_ROOT_FOLDER + File.separator + SOIL_TEST_DATA_FOLDER);
        if (!isBlank(relativeDirectory)) {
            targetDirectory = new File(targetDirectory, relativeDirectory.replace("/", File.separator));
        }

        File canonicalDirectory = targetDirectory.getCanonicalFile();
        ensureInsideRoot(projectFileRoot, canonicalDirectory);
        return canonicalDirectory;
    }

    private String buildArchivePath(String projectId, String relativeDirectory, String fileName) {
        StringBuilder pathBuilder = new StringBuilder();
        pathBuilder.append(projectId)
                .append("/")
                .append(PROJECT_ROOT_FOLDER)
                .append("/")
                .append(SOIL_TEST_DATA_FOLDER);
        if (!isBlank(relativeDirectory)) {
            pathBuilder.append("/").append(relativeDirectory);
        }
        pathBuilder.append("/").append(fileName);
        return pathBuilder.toString();
    }

    private String getRelativeDirectory(String relativePath) {
        if (isBlank(relativePath)) {
            return "";
        }
        int lastSeparatorIndex = relativePath.lastIndexOf("/");
        if (lastSeparatorIndex < 0) {
            return "";
        }
        return relativePath.substring(0, lastSeparatorIndex);
    }

    private String getFileNameFromRelativePath(String relativePath) {
        if (isBlank(relativePath)) {
            return "";
        }
        int lastSeparatorIndex = relativePath.lastIndexOf("/");
        if (lastSeparatorIndex < 0) {
            return relativePath;
        }
        return relativePath.substring(lastSeparatorIndex + 1);
    }

    private String normalizeRelativePath(String relativePath) {
        if (isBlank(relativePath)) {
            return "";
        }

        String normalized = relativePath.trim().replace("\\", "/");
        if (normalized.startsWith("/") || normalized.matches("^[A-Za-z]:.*")) {
            throw new BaseException("非法相对路径");
        }

        List<String> safeSegments = new ArrayList<>();
        for (String segment : normalized.split("/")) {
            if (isBlank(segment) || ".".equals(segment)) {
                continue;
            }
            safeSegments.add(sanitizePathSegment(segment, "相对路径"));
        }
        return String.join("/", safeSegments);
    }

    private String sanitizeFileName(String fileName) {
        String normalized = firstNotBlank(fileName, "未命名文件").replace("\\", "/");
        int lastSeparatorIndex = normalized.lastIndexOf("/");
        if (lastSeparatorIndex >= 0) {
            normalized = normalized.substring(lastSeparatorIndex + 1);
        }
        return sanitizePathSegment(normalized, "文件名");
    }

    private String sanitizePathSegment(String value, String fieldName) {
        if (isBlank(value)) {
            throw new BaseException(fieldName + "不能为空");
        }

        String segment = value.trim();
        if (".".equals(segment) || "..".equals(segment)
                || segment.contains("/") || segment.contains("\\")
                || segment.matches(".*[<>:\"|?*].*")) {
            throw new BaseException("非法" + fieldName);
        }
        return segment;
    }

    private void ensureInsideRoot(File root, File file) throws IOException {
        String rootPath = root.getCanonicalPath();
        String filePath = file.getCanonicalPath();
        if (!filePath.equals(rootPath) && !filePath.startsWith(rootPath + File.separator)) {
            throw new BaseException("非法文件路径");
        }
    }

    private String calculateSha256(File file) throws Exception {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        try (InputStream inputStream = new FileInputStream(file);
             DigestInputStream digestInputStream = new DigestInputStream(inputStream, messageDigest)) {
            byte[] buffer = new byte[8192];
            while (digestInputStream.read(buffer) != -1) {
                // DigestInputStream updates digest while reading.
            }
        }
        return bytesToHex(messageDigest.digest());
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            builder.append(String.format("%02x", value));
        }
        return builder.toString();
    }

    private String firstNotBlank(String first, String fallback) {
        return isBlank(first) ? fallback : first;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
