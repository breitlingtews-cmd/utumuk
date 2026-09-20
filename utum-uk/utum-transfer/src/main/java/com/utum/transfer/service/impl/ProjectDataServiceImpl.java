package com.utum.transfer.service.impl;

import com.utum.borehole.domain.*;
import com.utum.borehole.mapper.*;
import com.utum.common.exception.base.BaseException;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.stratum.mapper.UkStandardStratumMapper;
import com.utum.transfer.domain.dto.DataImportEntitysDTO;
import com.utum.transfer.domain.dto.SaveResult;
import com.utum.transfer.service.IProjectDataService;
import com.utum.transfer.utils.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static com.utum.transfer.utils.EntityCheckUtils.allAttributesNull;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/29
 */
@Slf4j
@Service
public class ProjectDataServiceImpl implements IProjectDataService {
    @Autowired
    private ZkDesignMapper zkDesignMapper;
    @Autowired
    private ZkMeasureMapper zkMeasureMapper;
    @Autowired
    private ZkOpenHoleMapper zkOpenHoleMapper;
    @Autowired
    private ZkWaterLevelMapper zkWaterLevelMapper;
    @Autowired
    private ZkStratumDescriptionMapper zkStratumDescriptionMapper;
    @Autowired
    private ZkSamplingMapper zkSamplingMapper;
    @Autowired
    private ZkRoundTripMapper zkRoundTripMapper;
    @Autowired
    private ZkInsituTestMapper zkInsituTestMapper;
    @Autowired
    private ZkEndingInfoMapper zkEndingInfoMapper;
    @Autowired
    private UkStandardStratumMapper ukStandardStratumMapper;


    /**
     * @Description 保存钻孔设计信息到数据库。
     * @param zkDesign 钻孔设计对象
     * @return ZkDesign 保存后的钻孔设计对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkDesign saveZkDesign(ZkDesign zkDesign) {
        int count = zkDesignMapper.countByProjectIdAndBoreholeCode(zkDesign.getBelongProjectId(), zkDesign.getBoreholeCode());
        if (count > 0) {
            // 如果存在重复记录，则返回false，不进行添加操作
            return zkDesign;
        }
        zkDesignMapper.insert(zkDesign);
        return zkDesign;
    }

    /**
     * @Description 保存测量信息到数据库。
     * @param measure 测量对象
     * @return ZkMeasure 保存后的测量对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkMeasure saveZkMeasure(ZkMeasure measure) {
        zkMeasureMapper.insertZkMeasure(measure);
        return measure;
    }

    /**
     * @Description 保存开孔信息到数据库。
     * @param openHole 开孔对象
     * @return ZkOpenHole 保存后的开孔对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkOpenHole saveZkOpenHole(ZkOpenHole openHole) {
        zkOpenHoleMapper.insert(openHole);
        return openHole;
    }

    /**
     * @Description 保存水位信息到数据库。
     * @param waterLevel 水位对象
     * @return ZkWaterLevel 保存后的水位对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkWaterLevel saveZkWaterLevel(ZkWaterLevel waterLevel) {
        zkWaterLevelMapper.insertZkWaterLevel(waterLevel);
        return waterLevel;
    }

    /**
     * @Description 保存地层描述信息到数据库。
     * @param stratumDescription 地层描述对象
     * @return ZkStratumDescription 保存后的地层描述对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkStratumDescription saveZkStratumDescription(ZkStratumDescription stratumDescription) {
        //匹配地层描述
        verifyIfStandardStratum(stratumDescription);
        zkStratumDescriptionMapper.insert(stratumDescription);
        return stratumDescription;
    }

    /**
     * @Description 保存标准地层信息到数据库。
     * @param standardStratum 标准地层对象
     * @return UkStandardStratum 保存后的标准地层对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public UkStandardStratum saveUkStandardStratum(UkStandardStratum standardStratum) {
        System.out.println(standardStratum);
        ukStandardStratumMapper.insertUkStandardStratum(standardStratum);
        return standardStratum;
    }

    /**
     * @Description 保存采样信息到数据库。
     * @param sampling 采样对象，包含采样相关的所有信息
     * @return ZkSampling 保存后的采样对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkSampling saveZkSampling(ZkSampling sampling) {
        zkSamplingMapper.insert(sampling);
        return sampling;
    }

    /**
     * @Description 保存往返信息到数据库。往返信息包括钻探往返操作的详细记录。
     * @param roundTrip 往返对象
     * @return ZkRoundTrip 保存后的往返对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkRoundTrip saveZkRoundTrip(ZkRoundTrip roundTrip) {
        zkRoundTripMapper.insert(roundTrip);
        return roundTrip;
    }

    /**
     * @Description 保存原位测试信息到数据库。原位测试通常涉及土壤或岩石的力学和物理属性测试。
     * @param insituTest 原位测试对象
     * @return ZkInsituTest 保存后的原位测试对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkInsituTest saveZkInsituTest(ZkInsituTest insituTest) {
        zkInsituTestMapper.insert(insituTest);
        return insituTest;
    }

    /**
     * @Description 保存终孔信息到数据库。终孔信息包括钻孔完工后的详细记录和后续处理信息。
     * @param endingInfo 终孔信息对象
     * @return ZkEndingInfo 保存后的终孔信息对象
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public ZkEndingInfo saveZkEndingInfo(ZkEndingInfo endingInfo) {
        zkEndingInfoMapper.insert(endingInfo);
        return endingInfo;
    }

    /**
     * @Description 保存所有传入的数据实体到数据库，对每个实体的属性进行空值和有效性检查。
     * @param dataImportEntitysDTO 包含所有数据实体的传输对象
     * @return boolean 返回保存是否成功
     * @Author gjh
     * @Date 2024/4/29
     */
    @Override
    public SaveResult saveAll(DataImportEntitysDTO dataImportEntitysDTO) {
        SaveResult result = new SaveResult();

        if (dataImportEntitysDTO != null) {

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getUkStandardStratum()) && dataImportEntitysDTO.getUkStandardStratum().getBelongProjectId() != null) {
                    dataImportEntitysDTO.setUkStandardStratum((UkStandardStratum) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getUkStandardStratum()));
                    saveUkStandardStratum(dataImportEntitysDTO.getUkStandardStratum());
                    result.setUkStandardStratumSuccess(result.getUkStandardStratumSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setUkStandardStratumFailure(result.getUkStandardStratumFailure() + 1);
                throw new BaseException("地层数据添加失败");
            }


            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkDesign()) && dataImportEntitysDTO.getZkDesign().getId() != null) {
                    dataImportEntitysDTO.setZkDesign((ZkDesign) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkDesign()));
                    saveZkDesign(dataImportEntitysDTO.getZkDesign());
                    result.setZkDesignSuccess(result.getZkDesignSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkDesignFailure(result.getZkDesignFailure() + 1);
                throw new BaseException("钻孔设计添加失败");
            }

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkMeasure()) && dataImportEntitysDTO.getZkMeasure().getBoreholeId() != null) {
                    dataImportEntitysDTO.setZkMeasure((ZkMeasure) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkMeasure()));
                    saveZkMeasure(dataImportEntitysDTO.getZkMeasure());
                    result.setZkMeasureSuccess(result.getZkMeasureSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkMeasureFailure(result.getZkMeasureFailure() + 1);
                throw new BaseException("钻孔测量添加失败");
            }

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkOpenHole()) && dataImportEntitysDTO.getZkOpenHole().getBoreholeId() != null) {
                    dataImportEntitysDTO.setZkOpenHole((ZkOpenHole) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkOpenHole()));
                    saveZkOpenHole(dataImportEntitysDTO.getZkOpenHole());
                    result.setZkOpenHoleSuccess(result.getZkOpenHoleSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkOpenHoleFailure(result.getZkOpenHoleFailure() + 1);
                throw new BaseException("开孔数据添加失败");
            }

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkWaterLevel()) && dataImportEntitysDTO.getZkWaterLevel().getBoreholeId() != null) {
                    dataImportEntitysDTO.setZkWaterLevel((ZkWaterLevel) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkWaterLevel()));
                    saveZkWaterLevel(dataImportEntitysDTO.getZkWaterLevel());
                    result.setZkWaterLevelSuccess(result.getZkWaterLevelSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkWaterLevelFailure(result.getZkWaterLevelFailure() + 1);
                throw new BaseException("地下水数据添加失败");
            }

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkStratumDescription()) && dataImportEntitysDTO.getZkStratumDescription().getBoreholeId() != null&& dataImportEntitysDTO.getZkStratumDescription().getStratumTopDepth()!=null) {
                    dataImportEntitysDTO.setZkStratumDescription((ZkStratumDescription) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkStratumDescription()));
                    System.out.println(dataImportEntitysDTO.getZkStratumDescription());
                    saveZkStratumDescription(dataImportEntitysDTO.getZkStratumDescription());
                    result.setZkStratumDescriptionSuccess(result.getZkStratumDescriptionSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkStratumDescriptionFailure(result.getZkStratumDescriptionFailure() + 1);
                throw new BaseException("地层描述数据添加失败");
            }

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkSampling()) && dataImportEntitysDTO.getZkSampling().getBoreholeId() != null) {
                    dataImportEntitysDTO.setZkSampling((ZkSampling) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkSampling()));
                    saveZkSampling(dataImportEntitysDTO.getZkSampling());
                    result.setZkSamplingSuccess(result.getZkSamplingSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkSamplingFailure(result.getZkSamplingFailure() + 1);
                throw new BaseException("取样数据添加失败");
            }

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkRoundTrip()) && dataImportEntitysDTO.getZkRoundTrip().getBoreholeId() != null) {
                    dataImportEntitysDTO.setZkRoundTrip((ZkRoundTrip) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkRoundTrip()));
                    saveZkRoundTrip(dataImportEntitysDTO.getZkRoundTrip());
                    result.setZkRoundTripSuccess(result.getZkRoundTripSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkRoundTripFailure(result.getZkRoundTripFailure() + 1);
                throw new BaseException("回次数据添加失败");
            }

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkInsituTest()) && dataImportEntitysDTO.getZkInsituTest().getBoreholeId() != null) {
                    dataImportEntitysDTO.setZkInsituTest((ZkInsituTest) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkInsituTest()));
                    saveZkInsituTest(dataImportEntitysDTO.getZkInsituTest());
                    result.setZkInsituTestSuccess(result.getZkInsituTestSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkInsituTestFailure(result.getZkInsituTestFailure() + 1);
                throw new BaseException("原位试验数据添加失败");
            }

            try {
                if (!allAttributesNull(dataImportEntitysDTO.getZkEndingInfo()) && dataImportEntitysDTO.getZkEndingInfo().getBoreholeId() != null) {
                    dataImportEntitysDTO.setZkEndingInfo((ZkEndingInfo) ValidationUtils.areNotNullFieldsValid(dataImportEntitysDTO.getZkEndingInfo()));
                    saveZkEndingInfo(dataImportEntitysDTO.getZkEndingInfo());
                    result.setZkEndingInfoSuccess(result.getZkEndingInfoSuccess() + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setZkEndingInfoFailure(result.getZkEndingInfoFailure() + 1);
                throw new BaseException("终孔数据添加失败");
            }


            // Set total success and failure counts
            result.setTotalSuccess(
                    result.getZkDesignSuccess() +
                            result.getZkMeasureSuccess() +
                            result.getZkOpenHoleSuccess() +
                            result.getZkWaterLevelSuccess() +
                            result.getZkStratumDescriptionSuccess() +
                            result.getZkSamplingSuccess() +
                            result.getZkRoundTripSuccess() +
                            result.getZkInsituTestSuccess() +
                            result.getZkEndingInfoSuccess() +
                            result.getUkStandardStratumSuccess()
            );

            result.setTotalFailure(
                    result.getZkDesignFailure() +
                            result.getZkMeasureFailure() +
                            result.getZkOpenHoleFailure() +
                            result.getZkWaterLevelFailure() +
                            result.getZkStratumDescriptionFailure() +
                            result.getZkSamplingFailure() +
                            result.getZkRoundTripFailure() +
                            result.getZkInsituTestFailure() +
                            result.getZkEndingInfoFailure() +
                            result.getUkStandardStratumFailure()
            );
        }

        return result;
    }


    /**
     * 验证是否匹配标准层
     * @param zkStratumDescription 地层描述信息
     */
    private void verifyIfStandardStratum(ZkStratumDescription zkStratumDescription) {
        // 钻孔编号
        String boreholeId = zkStratumDescription.getBoreholeId();
        // 根据钻孔编号查询钻孔信息中的项目id
        ZkDesign zkDesign = zkDesignMapper.findById(boreholeId);
        if (zkDesign != null) {
            // 查询标准层信息
            String projectId = zkDesign.getBelongProjectId();
            String stratumCode = zkStratumDescription.getStratumCode();
            UkStandardStratumQuery query = new UkStandardStratumQuery();
            query.setBelongProjectId(projectId);
            query.setLayerCode(stratumCode);
            UkStandardStratumQuery re = zkStratumDescriptionMapper.getStandardStratumByLayerCodeAndProjectId(query);
            if(re!=null){
                log.info("地层匹配标准地层成功：{}",zkStratumDescription.getStratumCode());
                log.info("地层匹配标准地层信息：{}",re);
                zkStratumDescription.setGeologicalEra(re.getLayerAge()!=null?re.getLayerAge().replaceAll("[\\s\\p{IsHan}]", ""):"");
                zkStratumDescription.setGeologicalOrigin(re.getLayerOrigin()!=null?re.getLayerOrigin().replaceAll("[\\s\\p{IsHan}]", ""):"");
            }
        }

    }




}
