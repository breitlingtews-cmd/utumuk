package com.utum.common.utils.file;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.config.UtumConfig;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.io.FilenameUtils;

/**
 * 文件处理工具类
 * 
 * @author utum
 */
@Slf4j
public class FileUtils
{
    public static String FILENAME_PATTERN = "[a-zA-Z0-9_\\-\\|\\.\\u4e00-\\u9fa5]+";

    /**
     * 输出指定文件的byte数组
     * 
     * @param filePath 文件路径
     * @param os 输出流
     * @return
     */
    public static void writeBytes(String filePath, OutputStream os) throws IOException
    {
        FileInputStream fis = null;
        try
        {
            File file = new File(filePath);
            if (!file.exists())
            {
                throw new FileNotFoundException(filePath);
            }
            fis = new FileInputStream(file);
            byte[] b = new byte[1024];
            int length;
            while ((length = fis.read(b)) > 0)
            {
                os.write(b, 0, length);
            }
        }
        catch (IOException e)
        {
            throw e;
        }
        finally
        {
            IOUtils.close(os);
            IOUtils.close(fis);
        }
    }

    /**
     * 写数据到文件中
     *
     * @param data 数据
     * @return 目标文件
     * @throws IOException IO异常
     */
    public static String writeImportBytes(byte[] data) throws IOException
    {
        return writeBytes(data, UtumConfig.getImportPath());
    }

    /**
     * 写数据到文件中
     *
     * @param data 数据
     * @param uploadDir 目标文件
     * @return 目标文件
     * @throws IOException IO异常
     */
    public static String writeBytes(byte[] data, String uploadDir) throws IOException
    {
        FileOutputStream fos = null;
        String pathName = "";
        try
        {
            String extension = getFileExtendName(data);
            pathName = DateUtils.datePath() + "/" + IdUtils.fastUUID() + "." + extension;
            File file = FileUploadUtils.getAbsoluteFile(uploadDir, pathName);
            fos = new FileOutputStream(file);
            fos.write(data);
        }
        finally
        {
            IOUtils.close(fos);
        }
        return FileUploadUtils.getPathFileName(uploadDir, pathName);
    }

    /**
     * 删除文件
     * 
     * @param filePath 文件
     * @return
     */
    public static boolean deleteFile(String filePath)
    {
        boolean flag = false;
        File file = new File(filePath);
        // 路径为文件且不为空则进行删除
        if (file.isFile() && file.exists())
        {
            flag = file.delete();
        }
        return flag;
    }

    /**
     * 文件名称验证
     * 
     * @param filename 文件名称
     * @return true 正常 false 非法
     */
    public static boolean isValidFilename(String filename)
    {
        return filename.matches(FILENAME_PATTERN);
    }

    /**
     * 检查文件是否可下载
     * 
     * @param resource 需要下载的文件
     * @return true 正常 false 非法
     */
    public static boolean checkAllowDownload(String resource)
    {
        // 禁止目录上跳级别
        if (StringUtils.contains(resource, ".."))
        {
            return false;
        }

        // 检查允许下载的文件规则
        if (ArrayUtils.contains(MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION, FileTypeUtils.getFileType(resource)))
        {
            return true;
        }

        // 不在允许下载的文件规则
        return false;
    }

    /**
     * 下载文件名重新编码
     * 
     * @param request 请求对象
     * @param fileName 文件名
     * @return 编码后的文件名
     */
    public static String setFileDownloadHeader(HttpServletRequest request, String fileName) throws UnsupportedEncodingException
    {
        final String agent = request.getHeader("USER-AGENT");
        String filename = fileName;
        if (agent.contains("MSIE"))
        {
            // IE浏览器
            filename = URLEncoder.encode(filename, "utf-8");
            filename = filename.replace("+", " ");
        }
        else if (agent.contains("Firefox"))
        {
            // 火狐浏览器
            filename = new String(fileName.getBytes(), "ISO8859-1");
        }
        else if (agent.contains("Chrome"))
        {
            // google浏览器
            filename = URLEncoder.encode(filename, "utf-8");
        }
        else
        {
            // 其它浏览器
            filename = URLEncoder.encode(filename, "utf-8");
        }
        return filename;
    }

    /**
     * 下载文件名重新编码
     *
     * @param response 响应对象
     * @param realFileName 真实文件名
     */
    public static void setAttachmentResponseHeader(HttpServletResponse response, String realFileName) throws UnsupportedEncodingException
    {
        String percentEncodedFileName = percentEncode(realFileName);

        StringBuilder contentDispositionValue = new StringBuilder();
        contentDispositionValue.append("attachment; filename=")
                .append(percentEncodedFileName)
                .append(";")
                .append("filename*=")
                .append("utf-8''")
                .append(percentEncodedFileName);

        response.addHeader("Access-Control-Expose-Headers", "Content-Disposition,download-filename");
        response.setHeader("Content-disposition", contentDispositionValue.toString());
        response.setHeader("download-filename", percentEncodedFileName);
    }

    /**
     * 百分号编码工具方法
     *
     * @param s 需要百分号编码的字符串
     * @return 百分号编码后的字符串
     */
    public static String percentEncode(String s) throws UnsupportedEncodingException
    {
        String encode = URLEncoder.encode(s, StandardCharsets.UTF_8.toString());
        return encode.replaceAll("\\+", "%20");
    }

    /**
     * 获取图像后缀
     * 
     * @param photoByte 图像数据
     * @return 后缀名
     */
    public static String getFileExtendName(byte[] photoByte)
    {
        String strFileExtendName = "jpg";
        if ((photoByte[0] == 71) && (photoByte[1] == 73) && (photoByte[2] == 70) && (photoByte[3] == 56)
                && ((photoByte[4] == 55) || (photoByte[4] == 57)) && (photoByte[5] == 97))
        {
            strFileExtendName = "gif";
        }
        else if ((photoByte[6] == 74) && (photoByte[7] == 70) && (photoByte[8] == 73) && (photoByte[9] == 70))
        {
            strFileExtendName = "jpg";
        }
        else if ((photoByte[0] == 66) && (photoByte[1] == 77))
        {
            strFileExtendName = "bmp";
        }
        else if ((photoByte[1] == 80) && (photoByte[2] == 78) && (photoByte[3] == 71))
        {
            strFileExtendName = "png";
        }
        return strFileExtendName;
    }

    /**
     * 获取文件名称 /profile/upload/2022/04/16/utum.png -- utum.png
     * 
     * @param fileName 路径名称
     * @return 没有文件路径的名称
     */
    public static String getName(String fileName)
    {
        if (fileName == null)
        {
            return null;
        }
        int lastUnixPos = fileName.lastIndexOf('/');
        int lastWindowsPos = fileName.lastIndexOf('\\');
        int index = Math.max(lastUnixPos, lastWindowsPos);
        return fileName.substring(index + 1);
    }

    /**
     * 获取不带后缀文件名称 /profile/upload/2022/04/16/utum.png -- utum
     * 
     * @param fileName 路径名称
     * @return 没有文件路径和后缀的名称
     */
    public static String getNameNotSuffix(String fileName)
    {
        if (fileName == null)
        {
            return null;
        }
        String baseName = FilenameUtils.getBaseName(fileName);
        return baseName;
    }


    /**
     *
     * <p>描述: 遍历创建文件夹</p>
     * @author huangboran
     * @date 2024-04-29 16:38:23
     * @param path
     * @return void
     **/
    public static boolean createDirectory(String path) {
        File directory = new File(path);
        // 检查给定路径是否已经存在
        if (directory.exists()) {
            log.info("目录已存在，无需创建：" + path);
            return true;
        }
        // 获取父目录路径
        String parentPath = directory.getParent();
        if (parentPath != null) {
            // 递归创建父目录
            createDirectory(parentPath);
        }
        // 创建当前目录
        boolean created = directory.mkdir();
        if (created) {
            log.info("成功创建目录：" + path);

        } else {
            log.info("创建目录失败：" + path);
        }
        return created;
    }

    //根据路径删除文件或文件夹
//    public static void deleteFileOrDir(String filePath) {
//        File file = new File(filePath);
//        if (!file.exists()) {
//            return;
//        }
//        if (file.isFile()) {
//            file.delete();
//            return;
//        }
//        if (file.isDirectory()) {
//            File[] files = file.listFiles();
//            for (File f : files) {
//                deleteFileOrDir(f.getAbsolutePath());
//            }
//        }
//        file.delete();
//    }

    /**
     *
     * <p>描述: 根据传入类型为文件或文件夹递归删除</p>
     * @author huangboran
     * @date 2024-04-29 17:14:11
     * @param directory
     * @return void
     **/
    public static void deleteFilesInDirectory(File directory) {
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        file.delete();
                    } else if (file.isDirectory()) {
                        deleteFilesInDirectory(file);
                        file.delete();
                    }
                }
                //最后删除自己
                directory.delete();
            }
        } else if (directory.exists()){
            // 删除文件
             directory.delete();
        }
    }

    /**
     *
     * <p>描述: 文件(夹)复制</p>
     * @author huangboran
     * @date 2024-04-29 19:20:54
     * @param originalFilePath
     * @param targetFilePath
     * @return void
     **/
    public static void copyFile(String originalFilePath, String targetFilePath) throws IOException {
        File originalFile = new File(originalFilePath);
        File targetFile = new File(targetFilePath);

        // 如果目标路径是一个文件夹，则在目标文件夹下创建同名文件或文件夹
        if (targetFile.isDirectory()) {
            if (originalFile.isDirectory()) {
                // 复制目录到目标文件夹下
                copyDirectory(originalFile, new File(targetFile, originalFile.getName()));
            } else {
                // 复制文件到目标文件夹下
                copyFileToDirectory(originalFile, targetFile);
            }
        } else {
            // 如果目标路径是一个文件，则复制文件到目标文件
            copyFile(originalFile, targetFile);
        }
    }

    /**
     *
     * <p>描述: 移动文件</p>
     * @author huangboran
     * @date 2024-04-29 19:48:04
     * @param originalFile
     * @param targetDir
     * @return void
     **/
    public static void moveFile(String originalFile, String targetDir) throws IOException {
        File source = new File(originalFile);
        File target = new File(targetDir);

        // 确保目标目录存在
        if (!target.exists()) {
            target.mkdirs();
        }
        // 如果原始文件是一个文件，则移动文件到目标目录
        if (source.isFile()) {
            File dest = new File(target, source.getName());
            moveSingleFile(source, dest);
        }
        // 如果原始文件是一个目录，则移动整个目录到目标目录下
        else if (source.isDirectory()) {
            File dest = new File(target, source.getName());
            moveDirectory(source, dest);
        }
    }


    /**
     *
     * <p>描述: 文件（夹）重命名</p>
     * @author huangboran
     * @date 2024-04-29 19:56:30
     * @param originalFilePath
     * @param name
     * @return void
     **/
    public static void rename(String originalFilePath, String name) {
        // 文件重命名为name
        File file = new File(originalFilePath);
        File parent = file.getParentFile();
        File newFile = new File(parent, name);

        // 检查新文件是否存在，如果存在则抛出异常
        if (newFile.exists()) {
            throw new IllegalArgumentException("文件或文件夹已存在: " + newFile.getAbsolutePath());
        }
        // 重命名文件或文件夹
        if (!file.renameTo(newFile)) {
            throw new RuntimeException("重命名文件或文件夹失败: " + file.getAbsolutePath());
        }

    }







    // 移动单个文件
    private static void moveSingleFile(File source, File dest) throws IOException {
        if (dest.exists()) {
            throw new IOException("目标文件已存在: " + dest.getAbsolutePath());
        }
        if (!source.renameTo(dest)) {
            throw new IOException("无法移动文件: " + source.getAbsolutePath());
        }
    }

    // 移动整个目录
    private static void moveDirectory(File source, File dest) throws IOException {
        if (!dest.exists()) {
            dest.mkdirs();
        }
        File[] files = source.listFiles();
        if (files != null) {
            for (File file : files) {
                moveFile(file.getAbsolutePath(), dest.getAbsolutePath());
            }
        }
        source.delete(); // 删除原始目录
    }

    // 复制文件夹
    private static void copyDirectory(File sourceDir, File destDir) throws IOException {
        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        String[] children = sourceDir.list();
        for (String child : children) {
            copyFile(new File(sourceDir, child), new File(destDir, child));
        }
    }

    // 复制文件到文件夹
    private static void copyFileToDirectory(File sourceFile, File destDir) throws IOException {
        File destFile = new File(destDir, sourceFile.getName());
        copyFile(sourceFile, destFile);
    }

    //复制文件
    private static void copyFile(File sourceFile, File destFile) throws IOException {
        try (FileInputStream fis = new FileInputStream(sourceFile);
             FileOutputStream fos = new FileOutputStream(destFile);
             FileChannel inChannel = fis.getChannel();
             FileChannel outChannel = fos.getChannel()) {
            inChannel.transferTo(0, inChannel.size(), outChannel);
        }
    }



}
