package com.utum.device.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.device.domain.UkDrillingRig;
import com.utum.device.domain.bo.CopyDrillingRigBo;
import com.utum.device.domain.bo.UkDrillingRigBo;
import com.utum.device.domain.bo.UkDrillingRigQueryBo;
import com.utum.device.domain.bo.UkDrillingRigTreeQueryBo;
import com.utum.device.domain.vo.UkDrillingRigVO;

/**
 * 钻机Service接口
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public interface IUkDrillingRigService extends IService<UkDrillingRig>
{
    /**
     * 查询钻机
     * 
     * @param id 钻机主键
     * @return 钻机
     */
    public UkDrillingRig selectUkDrillingRigById(String id);

    /**
     * 查询钻机列表
     * 
     * @param ukDrillingRig 钻机
     * @return 钻机集合
     */
    public List<UkDrillingRig> selectUkDrillingRigList(UkDrillingRigQueryBo ukDrillingRig);

    /**
     * 新增钻机
     * 
     * @param ukDrillingRig 钻机
     * @return 结果
     */
    public int insertUkDrillingRig(UkDrillingRigBo ukDrillingRig);

    /**
     * 修改钻机
     * 
     * @param ukDrillingRig 钻机
     * @return 结果
     */
    public int updateUkDrillingRig(UkDrillingRigBo ukDrillingRig);

    /**
     * 批量删除钻机
     * 
     * @param ids 需要删除的钻机主键集合
     * @return 结果
     */
    public int deleteUkDrillingRigByIds(String[] ids);

    /**
     * 删除钻机信息
     * 
     * @param id 钻机主键
     * @return 结果
     */
    public int deleteUkDrillingRigById(String id);


    /**
     *
     * <p>描述: 项目钻机迁移复制</p>
     * @author huangboran
     * @date 2024-04-26 14:14:01
     * @param copyDrillingRigBo 钻机及钻机树迁移参数
     * @return int
     **/
    public int copyDrillingRig(CopyDrillingRigBo copyDrillingRigBo);

    /**
     *
     * <p>描述: 钻机树查询</p>
     * @author huangboran
     * @date 2024-04-26 14:14:01
     * @param ukDrillingRigTreeQueryBo 钻机树查询参数
     * @return java.util.List<com.utum.device.domain.UkDrillingRig>
     **/
    public  List<UkDrillingRigVO> selectUkDrillingRigTreeList(UkDrillingRigTreeQueryBo ukDrillingRigTreeQueryBo);

    List<UkDrillingRig> listAllLikeDrillingRigCode(UkDrillingRig ukDrillingRig, String orderBy);

    int insertUkDrillingRigAndRigGroup(UkDrillingRigBo ukDrillingRig);
}
