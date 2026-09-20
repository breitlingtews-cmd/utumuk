package com.utum.geoscene.service;

import com.utum.geoscene.domain.ModEffFile;
import com.utum.geoscene.domain.vo.LayerDataVo;
import com.utum.geoscene.domain.vo.ModEffFileVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * 【请填写功能名称】Service接口
 * 
 * @author huangboran
 * @date 2024-06-24
 */
public interface IModEffFileService 
{
    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    public ModEffFile selectModEffFileById(String id);

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param modEffFile 【请填写功能名称】
     * @return 【请填写功能名称】集合
     */
    public List<ModEffFile> selectModEffFileList(ModEffFile modEffFile);

    /**
     * 新增【请填写功能名称】
     * 
     * @param modEffFile 【请填写功能名称】
     * @return 结果
     */
    public int insertModEffFile(ModEffFileVo modEffFile) throws IOException;

    /**
     * 修改【请填写功能名称】
     * 
     * @param modEffFile 【请填写功能名称】
     * @return 结果
     */
    public int updateModEffFile(ModEffFile modEffFile);

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键集合
     * @return 结果
     */
    public int deleteModEffFileByIds(ArrayList<String> ids);

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteModEffFileById(String id);

    String saveFileInfo(MultipartFile file);

    List<String> initTexture();

    List<LayerDataVo> modelInfo(String filePath) throws IOException;
}
