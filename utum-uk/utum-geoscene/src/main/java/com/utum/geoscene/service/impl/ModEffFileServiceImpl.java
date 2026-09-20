package com.utum.geoscene.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import cn.utum.model.EffData;
import cn.utum.model.eff.NodeDataDef;
import cn.utum.parse.EffParse;
import cn.utum.parse.LayerData;
import cn.utum.parse.LayerData2glbAndB3dm;
import cn.utum.parse.tiles.Tileset;
import com.alibaba.fastjson.JSONArray;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.geoscene.domain.vo.LayerDataVo;
import com.utum.geoscene.domain.ModEffFile;
import com.utum.geoscene.domain.vo.ModEffFileVo;
import com.utum.geoscene.mapper.ModEffFileMapper;
import com.utum.geoscene.service.IModEffFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author huangboran
 * @date 2024-06-24
 */
@Service
public class ModEffFileServiceImpl implements IModEffFileService {
    @Autowired
    private ModEffFileMapper modEffFileMapper;

    /**
     * 查询【请填写功能名称】
     *
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    @Override
    public ModEffFile selectModEffFileById(String id) {
        return modEffFileMapper.selectModEffFileById(id);
    }

    /**
     * 查询【请填写功能名称】列表
     *
     * @param modEffFile 【请填写功能名称】
     * @return 【请填写功能名称】
     */
    @Override
    public List<ModEffFile> selectModEffFileList(ModEffFile modEffFile) {
        return modEffFileMapper.selectModEffFileList(modEffFile);
    }

    /**
     * 新增【请填写功能名称】
     *
     * @param modEffFile 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int insertModEffFile(ModEffFileVo modEffFileVo) throws IOException {
//        modEffFile.setCreateTime(DateUtils.getnowDate());
//        return modEffFileMapper.insertModEffFile(modEffFile);
        List<LayerDataVo> layerList = modEffFileVo.getLayerList();
        String epsg = modEffFileVo.getEpsg();
        String projectId = modEffFileVo.getProjectId();
        String filePath = modEffFileVo.getFilePath();
        // 获取模型文件的文件夹路径
        String modelFileDir = Paths.get(urlPreFix + filePath).toFile().getParent();


        EffData effData = new EffData(Paths.get(urlPreFix + filePath).toString());
        EffParse effParse = new EffParse(effData, epsg);
        // 生成一个随机的文件夹名
        String randomDirName = IdUtils.fastSimpleUUID();
        // 拼接出完整的输出路径
        String output = modelFileDir + File.separator + randomDirName;
        // 创建输出目录
        File outputDir = new File(output);
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        Tileset tileset = new Tileset(effParse);

        int i = 0;
        for (LayerData layerDatum : effParse.layerData) {
            // 使用流在 layerList 中查找 ID 相同的层
            Optional<LayerDataVo> matchingLayer = layerList.stream()
                    .filter(layerDataVo -> layerDataVo.getId().equals(layerDatum.getLayerId()))
                    .findFirst();
            // 如果找到匹配的层，处理 texturePath
            matchingLayer.ifPresent(layerDataVo -> {
                String texturePath = layerDataVo.getTexturePath();
                if (texturePath != null && texturePath.startsWith("/profile")) {
                    texturePath = texturePath.substring("/profile".length());
                }

                // 拼接 urlPreFix
                File textureFile = Paths.get(urlPreFix + texturePath).toFile();
                // 判断文件是否存在
                if (textureFile.exists()) {
                    // 设置纹理
                    layerDatum.setTextureImage(textureFile);
                } else {
                    layerDatum.setTextureImage(null);
                }


            });
            //计算分层模型的边界
            layerDatum.calculateBounds();
            //生成模型
            LayerData2glbAndB3dm layerData = new LayerData2glbAndB3dm(layerDatum, effParse.transformMatrix, effParse.box, 15,i,effData.getNodeDataDefs());
            String uri = layerData.exportGltfAndGlb(output + "/");
            Tileset.Node node = new Tileset.Node();
            node.setBoundingVolume(new Tileset.BoundingVolume());
            node.getBoundingVolume().setBox(layerDatum.getBox());
            node.setRefine("ADD");
            node.setGeometricError(layerDatum.getMaxValue() / 2);
            node.setContent(new Tileset.Content());
            node.getContent().setUri(uri + ".b3dm");
            tileset.getRoot().getChildren().add(node);
            i++;
        }
        tileset.exportTileset(tileset, Paths.get(output, "/tileset.json").toString());

        ModEffFile modEffFile = new ModEffFile();
        modEffFile.setId(IdUtils.simpleUUID());
        modEffFile.setCreateTime(DateUtils.getnowDate());
        modEffFile.setFileUrl(filePath);
        modEffFile.setFileName(filePath.substring(filePath.lastIndexOf("/") + 1));
        modEffFile.setTargetUrl(   "/profile"+filePath.substring(0,filePath.lastIndexOf("/") + 1)+randomDirName+"/tileset.json");
        modEffFile.setStatus("未转换");
        modEffFile.setEpsg(epsg);
        modEffFile.setProjectId(projectId);
        List<NodeDataDef> nodeDataDefs = effData.getNodeDataDefs();

        modEffFile.setOptions(JSONArray.toJSONString(nodeDataDefs));


        modEffFile.setCreateBy(SecurityUtils.getUsername());
        return modEffFileMapper.insertModEffFile(modEffFile);
    }

    /**
     * 修改【请填写功能名称】
     *
     * @param modEffFile 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int updateModEffFile(ModEffFile modEffFile) {
        modEffFile.setUpdateTime(DateUtils.getnowDate());
        return modEffFileMapper.updateModEffFile(modEffFile);
    }

    /**
     * 批量删除【请填写功能名称】
     *
     * @param ids 需要删除的【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteModEffFileByIds(ArrayList<String> ids) {
        return modEffFileMapper.deleteModEffFileByIds(ids);
    }

    /**
     * 删除【请填写功能名称】信息
     *
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteModEffFileById(String id) {
        return modEffFileMapper.deleteModEffFileById(id);
    }


    @Value("${utum.profile}")
    private String urlPreFix;

    /**
     * @author pxp
     * @date 2024/6/25 14:10
     * * @param file
     * * @return String
     * TODO  上传eff模型
     */
    @Override
    public String saveFileInfo(MultipartFile file) {

        try {

            // 获取文件名
            String fileName = file.getOriginalFilename();
            // 获取文件的字节流
            byte[] bytes = file.getBytes();
            // 按年月日生成文件夹
            String date = DateUtils.getDate(); // 假设 DateUtils.getDate() 返回格式为 "2024-06-25"
            String folder = date.substring(0, 4) + "/" + date.substring(5, 7) + "/" + date.substring(8, 10) + "/";
            String filePath = "/model/" + folder + fileName;

            // 保存文件到指定路径 (这里假设路径为 /uploads)
            Path path = Paths.get(urlPreFix + filePath);

            // 创建目录
            Path directory = path.getParent();
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
            }

            // 写入文件
            Files.write(path, bytes);
            return filePath;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }

    }

    /**
     * @author pxp
     * @date 2024/6/25 15:27
     * <p>
     * * @return List<String>
     * TODO   加载纹理图片
     */
    @Override
    public List<String> initTexture() {
        String texturePath = urlPreFix + "/texture";

        // 创建File对象表示纹理文件夹路径
        File directory = new File(texturePath);

        // 检查目录是否存在且是一个目录
        if (!directory.exists() || !directory.isDirectory()) {
            System.err.println("The directory " + texturePath + " does not exist or is not a directory.");
            return new ArrayList<>();
        }

        // 使用流处理列出文件夹下的所有文件，并筛选出.png和.jpg文件
        try {
            List<String> textureFiles = Files.list(directory.toPath())
                    .filter(path -> path.toString().endsWith(".png") || path.toString().endsWith(".jpg"))
                    .map(path -> "/profile/texture/" + path.getFileName().toString())
                    .collect(Collectors.toList());
            return textureFiles;
        } catch (IOException e) {
            System.err.println("An error occurred while listing files: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * @author pxp
     * @date 2024/6/25 15:58
     * * @param filePath
     * * @return List<LayerData>
     * TODO  获取模型数据
     */
    @Override
    public List<LayerDataVo> modelInfo(String filePath) throws IOException {
        EffData effData = new EffData(urlPreFix + filePath);
        EffParse effParse = new EffParse(effData);
        List<LayerData> layerData = effParse.layerData;
        List<LayerDataVo> list = new ArrayList<>();
        for (LayerData layerDatum : layerData) {
            LayerDataVo layerDataVo = new LayerDataVo();
            layerDataVo.setLayerName(layerDatum.getLayerName());
            layerDataVo.setId(layerDatum.getLayerId());
            list.add(layerDataVo);
        }

        return list;
    }
}
