package com.utum.stratum.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.common.enums.TimeType;
import com.utum.stratum.domain.UkStandardStratum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 标准地层Mapper接口
 *
 * @author huangboran
 * @date 2024-04-28
 */
@Mapper
public interface UkStandardStratumMapper extends BaseMapper<UkStandardStratum> {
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
    @IncludeTime
    @UUID
    public int insertUkStandardStratum(UkStandardStratum ukStandardStratum);

    /**
     * 修改标准地层
     *
     * @param ukStandardStratum 标准地层
     * @return 结果
     */
    @IncludeTime(type = TimeType.UPDATETIME)
    public int updateUkStandardStratum(UkStandardStratum ukStandardStratum);

    /**
     * 删除标准地层
     *
     * @param id 标准地层主键
     * @return 结果
     */
    public int deleteUkStandardStratumById(String id);

    /**
     * 批量删除标准地层
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkStandardStratumByIds(String[] ids);

    /**
     * <p>描述: 根据地层编号查询地层</p>
     *
     * @param standardStratum
     * @return com.utum.stratum.domain.UkStandardStratum
     * @author huangboran
     * @date 2024-04-28 19:41:49
     **/
    public UkStandardStratum selectUkStandardStratumByCode(UkStandardStratum standardStratum);

    List<UkStandardStratum> findAllLikeLayerCode(@Param("ukStandardStratum") UkStandardStratum ukStandardStratum, @Param("orderBy") String orderBy);
}
