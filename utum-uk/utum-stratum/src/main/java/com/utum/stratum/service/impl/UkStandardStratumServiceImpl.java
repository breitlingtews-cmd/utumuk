package com.utum.stratum.service.impl;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.mapper.ZkStratumDescriptionMapper;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.exception.ServiceException;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.ListUtils;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.bean.BeanValidators;
import com.utum.project.domain.vo.UkProjectVo;
import com.utum.project.mapper.UkProjectMapper;
import com.utum.stratum.domain.bo.CopyStandardStratumBo;
import com.utum.stratum.domain.bo.InsertUkStandardStratumBo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.utum.stratum.mapper.UkStandardStratumMapper;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.stratum.service.IUkStandardStratumService;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Validator;

/**
 * 标准地层Service业务层处理
 *
 * @author huangboran
 * @date 2024-04-28
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UkStandardStratumServiceImpl extends ServiceImpl<UkStandardStratumMapper, UkStandardStratum> implements IUkStandardStratumService {

    private final UkStandardStratumMapper ukStandardStratumMapper;
    private final ZkStratumDescriptionMapper zkStratumDescriptionMapper;
    private final UkProjectMapper ukProjectMapper;
    private final Validator validator;

    /**
     * 查询标准地层
     *
     * @param id 标准地层主键
     * @return 标准地层
     */
    @Override
    public UkStandardStratum selectUkStandardStratumById(String id) {
        return ukStandardStratumMapper.selectUkStandardStratumById(id);
    }

    /**
     * 查询标准地层列表
     *
     * @param ukStandardStratum 标准地层
     * @return 标准地层
     */
    @Override
    public List<UkStandardStratum> selectUkStandardStratumList(UkStandardStratum ukStandardStratum) {
        return ukStandardStratumMapper.selectUkStandardStratumList(ukStandardStratum);
    }

    /**
     * 新增标准地层
     *
     * @param ukStandardStratum 标准地层
     * @return 结果
     */
    @Override
    public int insertUkStandardStratum(UkStandardStratum ukStandardStratum) {
        return ukStandardStratumMapper.insertUkStandardStratum(ukStandardStratum);
    }

    /**
     * 修改标准地层
     *
     * @param ukStandardStratum 标准地层
     * @return 结果
     */
    @Override
    public int updateUkStandardStratum(UkStandardStratum ukStandardStratum) {
        ukStandardStratum.setUpdateTime(DateUtils.getnowDate());
        // 更新标准层时 判断该项目是否强关联，如果强关联则同步更新地层描述
        UkProjectVo ukProjectVo = ukProjectMapper.selectUkProjectById(ukStandardStratum.getBelongProjectId());
        String projectConfig = ukProjectVo.getProjectConfig();
        boolean stronglyAssociated = isStronglyAssociated(projectConfig);
        if (stronglyAssociated) {
            // 强关联的情况，执行更新地层描述操作
//            // 获取原始编号和名称
//            UkStandardStratum originalStandardStratum = ukStandardStratumMapper.selectUkStandardStratumById(ukStandardStratum.getId());
//            // 获取该项目下所有地层编号为该编号的地层描述
//            ZkStratumDescriptionQuery zkStratumDescriptionQuery = new ZkStratumDescriptionQuery();
//            zkStratumDescriptionQuery.setProjectId(originalStandardStratum.getBelongProjectId());
//            zkStratumDescriptionQuery.setStratumCode(originalStandardStratum.getLayerCode());
//            List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectProjectStratumDescriptionListByStratumCode(zkStratumDescriptionQuery);
            LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ZkStratumDescription::getStandardStratumId, ukStandardStratum.getId());
            List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectList(queryWrapper);
            handleUpdateStratumDescription(ukStandardStratum, zkStratumDescriptions);
        }

        return ukStandardStratumMapper.updateUkStandardStratum(ukStandardStratum);
    }

    /**
     * 批量删除标准地层
     *
     * @param ids 需要删除的标准地层主键
     * @return 结果
     */
    @Override
    public int deleteUkStandardStratumByIds(String[] ids) {
        for (String id : ids) {
            UkStandardStratum ukStandardStratum = ukStandardStratumMapper.selectUkStandardStratumById(id);

            // 删除标准层时 判断该项目是否强关联，如果强关联则同步更新地层描述
            UkProjectVo ukProjectVo = ukProjectMapper.selectUkProjectById(ukStandardStratum.getBelongProjectId());
            String projectConfig = ukProjectVo.getProjectConfig();
            boolean stronglyAssociated = isStronglyAssociated(projectConfig);
            if (stronglyAssociated) {
                // 获取该项目下所有地层编号为该编号的地层描述
//                ZkStratumDescriptionQuery zkStratumDescriptionQuery = new ZkStratumDescriptionQuery();
//                zkStratumDescriptionQuery.setProjectId(ukStandardStratum.getBelongProjectId());
//                zkStratumDescriptionQuery.setStratumCode(ukStandardStratum.getLayerCode());
//                List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectProjectStratumDescriptionListByStratumCode(zkStratumDescriptionQuery);

                // 判断是否有关联
                LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(ZkStratumDescription::getStandardStratumId, ukStandardStratum.getId());
                List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectList(queryWrapper);
                if (!zkStratumDescriptions.isEmpty()) {
                    throw new BaseException("要删除的标准层与地层描述强关联，禁止删除");
                }
            }

        }
        return ukStandardStratumMapper.deleteUkStandardStratumByIds(ids);
    }

    /**
     * 删除标准地层信息
     *
     * @param id 标准地层主键
     * @return 结果
     */
    @Override
    public int deleteUkStandardStratumById(String id) {
        UkStandardStratum ukStandardStratum = ukStandardStratumMapper.selectUkStandardStratumById(id);

        // 删除标准层时 判断该项目是否强关联，如果强关联则同步更新地层描述
        UkProjectVo ukProjectVo = ukProjectMapper.selectUkProjectById(ukStandardStratum.getBelongProjectId());
        String projectConfig = ukProjectVo.getProjectConfig();
        boolean stronglyAssociated = isStronglyAssociated(projectConfig);
        if (stronglyAssociated) {
            // 获取该项目下所有地层编号为该编号的地层描述
//            ZkStratumDescriptionQuery zkStratumDescriptionQuery = new ZkStratumDescriptionQuery();
//            zkStratumDescriptionQuery.setProjectId(ukStandardStratum.getBelongProjectId());
//            zkStratumDescriptionQuery.setStratumCode(ukStandardStratum.getLayerCode());
//            List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectZkStratumDescriptionList(zkStratumDescriptionQuery);
            // 判断是否有关联
            LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ZkStratumDescription::getStandardStratumId, ukStandardStratum.getId());
            List<ZkStratumDescription> zkStratumDescriptions = zkStratumDescriptionMapper.selectList(queryWrapper);
            if (!zkStratumDescriptions.isEmpty()) {
                throw new BaseException("要删除的标准层与地层描述强关联，禁止删除");
            }
        }
        return ukStandardStratumMapper.deleteUkStandardStratumById(id);
    }

    /**
     * <p>描述: 导入标准地层数据</p>
     *
     * @param ukStandardStrata updateSupport
     * @param updateSupport
     * @param belongProjectId
     * @param operName
     * @return java.lang.String
     * @author huangboran
     * @date 2024-04-28 19:31:40
     **/
    @Override
    public String importStandardstratum(List<UkStandardStratum> ukStandardStrata, boolean updateSupport, String belongProjectId, String operName) {
        if (StringUtils.isNull(ukStandardStrata) || ukStandardStrata.size() == 0) {
            throw new ServiceException("导入标准地层数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (UkStandardStratum stratum : ukStandardStrata) {
            try {
                // 验证是否存在这个用户
                stratum.setBelongProjectId(belongProjectId);
                UkStandardStratum u = ukStandardStratumMapper.selectUkStandardStratumByCode(stratum);

                if (stratum.getLayerCode() == null || stratum.getLayerCode().isEmpty()) {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、地层 " + stratum.getLayerCode() + " 编号为空");
                    break;
                }
//                boolean isNumeric = true;

//                String[] parts = stratum.getLayerCode().split("-");

//                for (String part : parts) {
//                    try {
//                        Integer.parseInt(part);
//                    } catch (NumberFormatException e) {
//                        // 如果不是数字，则不导入这个
//                        isNumeric = false;
//                        break;
//                    }
//                }
//
//                if (!isNumeric) {
//                    failureNum++;
//                    failureMsg.append("<br/>" + failureNum + "、地层 " + stratum.getLayerCode() + " 编号格式错误");
//                    break;
//                }


                if (StringUtils.isNull(u)) {
                    BeanValidators.validateWithException(validator, stratum);
                    //  插入地层
                    ukStandardStratumMapper.insertUkStandardStratum(stratum);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、地层 " + stratum.getLayerCode() + " 导入成功");
                } else if (updateSupport) {
                    BeanValidators.validateWithException(validator, stratum);
                    stratum.setId(u.getId());
                    ukStandardStratumMapper.updateUkStandardStratum(stratum);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、地层 " + stratum.getLayerCode() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、地层 " + stratum.getLayerCode() + " 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、地层 " + stratum.getLayerCode() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }


    /**
     * <p>描述: 迁移标准地层数据</p>
     *
     * @param copyDrillingRigBo
     * @return int
     * @author huangboran
     * @date 2024-04-28 19:31:40
     **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult copyStandardStratum(CopyStandardStratumBo copyDrillingRigBo) {
        int total = 0;
        try {
            // 查询来源
            UkStandardStratum ukStandardStratum = new UkStandardStratum();
            ukStandardStratum.setBelongProjectId(copyDrillingRigBo.getFromProjectId());
            List<UkStandardStratum> fromUkStandardStrata = ukStandardStratumMapper.selectUkStandardStratumList(ukStandardStratum);
            total = fromUkStandardStrata.size();
            if (!ListUtils.isEmpty(fromUkStandardStrata)) {
                int i = 0;
                for (UkStandardStratum fromUkStandardStratum : fromUkStandardStrata) {
                    fromUkStandardStratum.setBelongProjectId(copyDrillingRigBo.getToProjectId());
                    UkStandardStratum u = ukStandardStratumMapper.selectUkStandardStratumByCode(fromUkStandardStratum);
                    // 若目标存在此标准地层
                    if (u != null) {
                        // 更新
                        fromUkStandardStratum.setId(u.getId());
                        ukStandardStratumMapper.updateUkStandardStratum(fromUkStandardStratum);
                    } else {
                        // 插入新数据
                        fromUkStandardStratum.setId("");
                        ukStandardStratumMapper.insertUkStandardStratum(fromUkStandardStratum);
                        i++;
                    }
                }
                if (i > 0) {
                    return AjaxResult.success("标准地层迁移成功,迁移数量" + i + "条");
                } else {
                    return AjaxResult.success("标准层编号已存在，更新成功");
                }

            }
            return AjaxResult.error("来源项目不存在标准层");
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("迁移标准地层失败,失败" + total + "条");
        }

    }

    @Override
    public List<UkStandardStratum> listAllLikeLayerCode(UkStandardStratum ukStandardStratum, String orderBy) {
        return ukStandardStratumMapper.findAllLikeLayerCode(ukStandardStratum, orderBy);
    }

    /**
     * @Description: 插入标准层 标准层后面的编号同步更新  强关联时还需同步更新标准地层
     * @author cq
     * @date 2024/6/4
     */
    @Override
    public int insertStandardStratum(InsertUkStandardStratumBo insertUkStandardStratumBo) {
        // 创建 UkStandardStratum 实例
        UkStandardStratum ukStandardStratum = new UkStandardStratum();

        // 获取 InsertUkStandardStratumBo 类的所有字段，包括父类中的字段
        Field[] fields = InsertUkStandardStratumBo.class.getSuperclass().getDeclaredFields();

        // 遍历这些字段
        for (Field field : fields) {
            field.setAccessible(true); // 设置字段可访问，忽略 private 修饰符

            try {
                // 获取 insertUkStandardStratumBo 实例中当前字段的值
                Object value = field.get(insertUkStandardStratumBo);
                // 将值设置到 ukStandardStratum 实例的同名字段
                field.set(ukStandardStratum, value);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        Integer level = insertUkStandardStratumBo.getLevel();
        //数字正则表达式
        String regex = "^[0-9]+$"; // 或者使用 "^\\d+$"
        String mainLayerCode = insertUkStandardStratumBo.getMainLayerCode();
        String subLayerCode = insertUkStandardStratumBo.getSubLayerCode();
        String tertiaryLayerCode = insertUkStandardStratumBo.getTertiaryLayerCode();
        if(!mainLayerCode.matches(regex)||!subLayerCode.matches(regex)||!tertiaryLayerCode.matches(regex)){
            throw new ServiceException("插入标准层地层编号必须为数字(便于层号重新排序)");
        }

        switch (level) {
            // 地层编号补全 前端输入的不全 如插入主层 则只有主层编号0
            case 1:
                ukStandardStratum.setLayerCode(mainLayerCode + "-0-0");
                handleInsertMainLayer(insertUkStandardStratumBo, ukStandardStratum);
                break;
            case 2:
                ukStandardStratum.setLayerCode(mainLayerCode + "-" + subLayerCode + "-0");
                handleInsertSubLayer(insertUkStandardStratumBo, ukStandardStratum);
                break;
            case 3:
                ukStandardStratum.setLayerCode(mainLayerCode + "-" + subLayerCode + "-" + tertiaryLayerCode);
                handleTertiarySubLayer(insertUkStandardStratumBo, ukStandardStratum);
                break;
        }
        return ukStandardStratumMapper.insertUkStandardStratum(ukStandardStratum);
    }

    /**
     * @Description: 处理插入主层时的逻辑
     * @author cq
     * @date 2024/6/4
     */
    public void handleInsertMainLayer(InsertUkStandardStratumBo insertUkStandardStratumBo, UkStandardStratum ukStandardStratum) {
        LambdaQueryWrapper<UkStandardStratum> ukStandardStratumLambdaQueryWrapper = new LambdaQueryWrapper<>();
        ukStandardStratumLambdaQueryWrapper.eq(UkStandardStratum::getBelongProjectId, insertUkStandardStratumBo.getBelongProjectId());
        List<UkStandardStratum> ukStandardStratumList = ukStandardStratumMapper.selectList(ukStandardStratumLambdaQueryWrapper);

        // 先要判断要插入的地层 是否存在相等的 如果不存在 则不用执行后续任何操作，直接新增地层即可

        boolean exists = ukStandardStratumList.stream()
                .anyMatch(stratum -> {
                    if (stratum.getLayerCode() != null && !stratum.getLayerCode().isEmpty()) {
                        String[] parts = stratum.getLayerCode().split("-");
                        if (parts.length > 0) {
                            try {
                                int number = Integer.parseInt(parts[0]);
                                return number == Integer.parseInt(insertUkStandardStratumBo.getMainLayerCode());
                            } catch (NumberFormatException e) {
                                // 如果第一部分不是数字，忽略这个元素
                                return false;
                            }
                        }
                    }
                    return false;
                });

        // 不存在 则不用执行后续任何操作
        if (!exists) return;

        List<UkStandardStratum> filteredList = ukStandardStratumList.stream()
                .filter(stratum -> {
                    if (stratum.getLayerCode() != null && !stratum.getLayerCode().isEmpty()) {
                        String[] parts = stratum.getLayerCode().split("-");
                        if (parts.length > 0) {
                            try {
                                int number = Integer.parseInt(parts[0]);
                                return number >= Integer.parseInt(insertUkStandardStratumBo.getMainLayerCode());
                            } catch (NumberFormatException e) {
                                // 如果第一部分不是数字，则忽略这个元素
                                return false;
                            }
                        }
                    }
                    return false; // 如果 layerCode 是 null 或空字符串，则忽略这个元素
                })
                .collect(Collectors.toList());
        filteredList.forEach(stratum -> {
            String[] parts = stratum.getLayerCode().split("-");
            // 将第一部分转换为整数并加 1
            int firstPart = Integer.parseInt(parts[0]) + 1;

            // 将新的第一部分设置回 parts 数组
            parts[0] = String.valueOf(firstPart);

            // 重新组合 layerCode
            String newLayerCode = String.join("-", parts);

            // 更新 layerCode
            stratum.setLayerCode(newLayerCode);
            this.updateUkStandardStratum(stratum);
        });
    }


    /**
     * @Description: 处理插入次层时的逻辑
     * @author cq
     * @date 2024/6/4
     */
    public void handleInsertSubLayer(InsertUkStandardStratumBo insertUkStandardStratumBo, UkStandardStratum ukStandardStratum) {
        LambdaQueryWrapper<UkStandardStratum> ukStandardStratumLambdaQueryWrapper = new LambdaQueryWrapper<>();
        ukStandardStratumLambdaQueryWrapper.eq(UkStandardStratum::getBelongProjectId, insertUkStandardStratumBo.getBelongProjectId());
        List<UkStandardStratum> ukStandardStratumList = ukStandardStratumMapper.selectList(ukStandardStratumLambdaQueryWrapper);

        // 先要判断要插入的地层 是否存在相等的 如果不存在 则不用执行后续任何操作，直接新增地层即可

        boolean exists = ukStandardStratumList.stream()
                .anyMatch(stratum -> {
                    if (stratum.getLayerCode() != null && !stratum.getLayerCode().isEmpty()) {
                        String[] parts = stratum.getLayerCode().split("-");
                        if (parts.length > 1) {
                            try {
                                int number = Integer.parseInt(parts[0]);
                                return number == Integer.parseInt(insertUkStandardStratumBo.getMainLayerCode()) && Integer.parseInt(parts[1]) == Integer.parseInt(insertUkStandardStratumBo.getSubLayerCode());
                            } catch (NumberFormatException e) {
                                // 如果第一部分或者第二部分不是数字，忽略这个元素
                                return false;
                            }
                        }
                    }
                    return false;
                });

        // 不存在 则不用执行后续任何操作
        if (!exists) return;

        List<UkStandardStratum> filteredList = ukStandardStratumList.stream()
                .filter(stratum -> {
                    if (stratum.getLayerCode() != null && !stratum.getLayerCode().isEmpty()) {
                        String[] parts = stratum.getLayerCode().split("-");
                        if (parts.length > 1) {
                            try {
                                int mainCode = Integer.parseInt(parts[0]);
                                int subCode = Integer.parseInt(parts[1]);
                                return mainCode == Integer.parseInt(insertUkStandardStratumBo.getMainLayerCode()) && subCode >= Integer.parseInt(insertUkStandardStratumBo.getSubLayerCode());
                            } catch (NumberFormatException e) {
                                // 如果第一部分或第二部分不是数字，则忽略这个元素
                                return false;
                            }
                        }
                    }
                    return false; // 如果 layerCode 是 null 或空字符串，则忽略这个元素
                })
                .collect(Collectors.toList());
        filteredList.forEach(stratum -> {
            String[] parts = stratum.getLayerCode().split("-");
            // 将第二部分转换为整数并加 1
            int firstPart = Integer.parseInt(parts[1]) + 1;

            // 将新的第一部分设置回 parts 数组
            parts[1] = String.valueOf(firstPart);

            // 重新组合 layerCode
            String newLayerCode = String.join("-", parts);

            // 更新 layerCode
            stratum.setLayerCode(newLayerCode);
            this.updateUkStandardStratum(stratum);
        });
    }


    /**
     * @Description: 处理插入次层时的逻辑
     * @author cq
     * @date 2024/6/4
     */
    public void handleTertiarySubLayer(InsertUkStandardStratumBo insertUkStandardStratumBo, UkStandardStratum ukStandardStratum) {
        LambdaQueryWrapper<UkStandardStratum> ukStandardStratumLambdaQueryWrapper = new LambdaQueryWrapper<>();
        ukStandardStratumLambdaQueryWrapper.eq(UkStandardStratum::getBelongProjectId, insertUkStandardStratumBo.getBelongProjectId());
        List<UkStandardStratum> ukStandardStratumList = ukStandardStratumMapper.selectList(ukStandardStratumLambdaQueryWrapper);

        // 先要判断要插入的地层 是否存在相等的 如果不存在 则不用执行后续任何操作，直接新增地层即可

        boolean exists = ukStandardStratumList.stream()
                .anyMatch(stratum -> {
                    if (stratum.getLayerCode() != null && !stratum.getLayerCode().isEmpty()) {
                        String[] parts = stratum.getLayerCode().split("-");
                        if (parts.length > 2) {
                            try {
                                int mainCode = Integer.parseInt(parts[0]);
                                int subCode = Integer.parseInt(parts[1]);
                                int tertiaryCode = Integer.parseInt(parts[2]);
                                return mainCode == Integer.parseInt(insertUkStandardStratumBo.getMainLayerCode()) && subCode == Integer.parseInt(insertUkStandardStratumBo.getSubLayerCode()) && tertiaryCode >= Integer.parseInt(insertUkStandardStratumBo.getTertiaryLayerCode());
                            } catch (NumberFormatException e) {
                                // 如果任意三个部分不是数字，忽略这个元素
                                return false;
                            }
                        }
                    }
                    return false;
                });

        // 不存在 则不用执行后续任何操作
        if (!exists) return;

        List<UkStandardStratum> filteredList = ukStandardStratumList.stream()
                .filter(stratum -> {
                    if (stratum.getLayerCode() != null && !stratum.getLayerCode().isEmpty()) {
                        String[] parts = stratum.getLayerCode().split("-");
                        if (parts.length > 2) {
                            try {
                                int mainCode = Integer.parseInt(parts[0]);
                                int subCode = Integer.parseInt(parts[1]);
                                int tertiaryCode = Integer.parseInt(parts[2]);
                                return mainCode == Integer.parseInt(insertUkStandardStratumBo.getMainLayerCode()) && subCode == Integer.parseInt(insertUkStandardStratumBo.getSubLayerCode()) && tertiaryCode >= Integer.parseInt(insertUkStandardStratumBo.getTertiaryLayerCode());
                            } catch (NumberFormatException e) {
                                // 如果第一部分或第二部分不是数字，则忽略这个元素
                                return false;
                            }
                        }
                    }
                    return false; // 如果 layerCode 是 null 或空字符串，则忽略这个元素
                })
                .collect(Collectors.toList());
        filteredList.forEach(stratum -> {
            String[] parts = stratum.getLayerCode().split("-");
            // 将第二部分转换为整数并加 1
            int firstPart = Integer.parseInt(parts[2]) + 1;

            // 将新的第一部分设置回 parts 数组
            parts[2] = String.valueOf(firstPart);

            // 重新组合 layerCode
            String newLayerCode = String.join("-", parts);

            // 更新 layerCode
            stratum.setLayerCode(newLayerCode);
            this.updateUkStandardStratum(stratum);
        });
    }

    /**
     * 同步更新地层描述
     */
    public void handleUpdateStratumDescription(UkStandardStratum ukStandardStratum, List<ZkStratumDescription> zkStratumDescriptions) {
        if (zkStratumDescriptions != null && !zkStratumDescriptions.isEmpty()) {
            for (ZkStratumDescription zkStratumDescription : zkStratumDescriptions) {
                zkStratumDescription.setStratumCode(ukStandardStratum.getLayerCode());
                zkStratumDescription.setStratumName(ukStandardStratum.getLayerName());
                zkStratumDescriptionMapper.updateById(zkStratumDescription);
            }
        }


    }

    /**
     * 解析 JSON 字符串并检查 'isStandardLayerStronglyAssociated' 属性是否为 true。
     *
     * @param jsonStr 要解析的 JSON 字符串
     * @return 如果属性存在且为 true，则返回 true；否则返回 false。
     */
    public boolean isStronglyAssociated(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            return false; // 空或无效的 JSON 字符串直接返回 false
        }

        try {
            JSONObject jsonObject = JSON.parseObject(jsonStr);
            if (jsonObject != null) {
                Boolean isStandardLayerStronglyAssociated = jsonObject.getBoolean("isStandardLayerStronglyAssociated");
                return Boolean.TRUE.equals(isStandardLayerStronglyAssociated); // 安全检查并返回结果
            }
        } catch (JSONException e) {
            // JSON 解析失败，打印错误消息
            System.err.println("Error parsing JSON: " + e.getMessage());
        }

        return false; // 如果解析失败或者条件不满足，则返回 false
    }
}


