package com.utum.stratum.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.common.core.domain.AjaxResult;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.stratum.domain.bo.CopyStandardStratumBo;
import com.utum.stratum.domain.bo.InsertUkStandardStratumBo;

/**
 * 标准地层Service接口
 * 
 * @author huangboran
 * @date 2024-04-28
 */
public interface IUkStandardStratumService extends IService<UkStandardStratum>
{
    /**
     * 查询标准地层
     * 
     * @param id 标准地层主键
     * @return 标准地层
     */
    public UkStandardStratum selectUkStandardStratumById(String id);

    /**
     * 查询标准地层列表
     * 
     * @param ukStandardStratum 标准地层
     * @return 标准地层集合
     */
    public List<UkStandardStratum> selectUkStandardStratumList(UkStandardStratum ukStandardStratum);

    /**
     * 新增标准地层
     * 
     * @param ukStandardStratum 标准地层
     * @return 结果
     */
    public int insertUkStandardStratum(UkStandardStratum ukStandardStratum);

    /**
     * 修改标准地层
     * 
     * @param ukStandardStratum 标准地层
     * @return 结果
     */
    public int updateUkStandardStratum(UkStandardStratum ukStandardStratum);

    /**
     * 批量删除标准地层
     * 
     * @param ids 需要删除的标准地层主键集合
     * @return 结果
     */
    public int deleteUkStandardStratumByIds(String[] ids);

    /**
     * 删除标准地层信息
     * 
     * @param id 标准地层主键
     * @return 结果
     */
    public int deleteUkStandardStratumById(String id);

    /**
     *
     * <p>描述: 导入标准地层数据</p>
     * @author huangboran
     * @date 2024-04-28 19:31:40
     * @param ukStandardStrata
      updateSupport
      operName
     * @param belongProjectId
     * @return java.lang.String
     **/
    public String importStandardstratum(List<UkStandardStratum> ukStandardStrata, boolean updateSupport, String belongProjectId, String operName);

    /**
     *
     * <p>描述: 迁移标准地层数据</p>
     * @author huangboran
     * @date 2024-04-28 19:31:40
     * @param copyDrillingRigBo
     * @return int
     **/
    public AjaxResult copyStandardStratum(CopyStandardStratumBo copyDrillingRigBo);

    List<UkStandardStratum> listAllLikeLayerCode(UkStandardStratum ukStandardStratum, String orderBy);

    int insertStandardStratum(InsertUkStandardStratumBo insertUkStandardStratumBo);
}
