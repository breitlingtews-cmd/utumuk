package com.utum.borehole.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.alibaba.fastjson2.JSON;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.AcroFields;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.DateUtils;
import com.utum.project.domain.UkProject;
import com.utum.project.domain.vo.UkProjectVo;
import com.utum.project.service.IUkProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkEvaluationsMapper;
import com.utum.borehole.domain.ZkEvaluations;
import com.utum.borehole.service.IZkEvaluationsService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 钻孔评定Service业务层处理
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Service
public class ZkEvaluationsServiceImpl implements IZkEvaluationsService {

    @Value("${utum.profile}")
    String  baseTemplatePath;

    @Autowired
    private ZkEvaluationsMapper zkEvaluationsMapper;

    @Autowired
    private ZkDesignMapper zkDesignMapper;

    @Autowired
    private IUkProjectService iUkProjectService;

    /**
     * @Description  根据钻孔ID获取评定信息
     * @param boreholeId 钻孔ID
     * @return 返回相应的评定信息或错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public ZkEvaluations selectZkEvaluationsByBoreholeId(String boreholeId) {
        return zkEvaluationsMapper.selectZkEvaluationsByBoreholeId(boreholeId);
    }

    /**
     * @Description 添加钻孔评定记录
     * @param zkEvaluations 钻孔评定信息
     * @return 返回添加结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    @Transactional
    public boolean insertZkEvaluations(ZkEvaluations zkEvaluations) {
        ZkDesign zkDesign=zkDesignMapper.findById(zkEvaluations.getBoreholeId());
        ZkEvaluations zkEvaluationsTest=zkEvaluationsMapper.selectZkEvaluationsByBoreholeId(zkEvaluations.getBoreholeId());
        if (zkDesign.getBoreStatus()==1&& zkEvaluationsTest==null){
            return zkEvaluationsMapper.insertZkEvaluations(zkEvaluations) > 0;
        }else {
            return false;
        }
    }

    /**
     * @Description 更新钻孔评定记录
     * @param zkEvaluations 钻孔评定信息
     * @return 返回更新结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    @Transactional
    public boolean updateZkEvaluations(ZkEvaluations zkEvaluations) {
        return zkEvaluationsMapper.updateZkEvaluations(zkEvaluations) > 0;
    }



    /**
     * @Description 删除钻孔评定记录
     * @param id 钻孔评定记录ID
     * @return 返回删除结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    @Transactional
    public boolean deleteZkEvaluationsById(String id) {
        return zkEvaluationsMapper.deleteZkEvaluationsById(id) > 0;
    }


    /**
    * @Description  通过钻孔id生成pdf
    * @param id 钻孔id
    * @return java.io.ByteArrayOutputStream
    * @Author gjh
    * @Date 2024/4/29
    */
    @Override
    public ByteArrayOutputStream generatePdf(String id) throws Exception {
        String pdfTemplatePath = baseTemplatePath + "/template/zkEvaluate.pdf";
        PdfReader reader = null;
        PdfStamper stamper = null;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            reader = new PdfReader(pdfTemplatePath);
            stamper = new PdfStamper(reader, baos);

            AcroFields form = stamper.getAcroFields();
            ZkDesign zkDesign = zkDesignMapper.selectById(id);
            UkProjectVo ukProject = iUkProjectService.selectUkProjectById(zkDesign.getId());
            fillFormFields(form, zkDesign, ukProject);

            ZkEvaluations evaluation = zkEvaluationsMapper.selectZkEvaluationsByBoreholeId(id);
            List<Integer> targetIndices = Arrays.asList(3, 5, 7, 8, 10, 13, 18);
            fillRoleResults(form, JSON.parseArray(evaluation.getRole1Results(), Boolean.class), "c", targetIndices);
            fillRoleResults(form, JSON.parseArray(evaluation.getRole2Results(), Boolean.class), "z", targetIndices);
            fillRoleResults(form, JSON.parseArray(evaluation.getRole3Results(), Boolean.class), "x", targetIndices);

            stamper.setFormFlattening(true);
        } catch (Exception e) {
            throw e;
        } finally {
            if (stamper != null) {
                try {
                    stamper.close();
                } catch (Exception e) {
                    throw new BaseException("未能正确关闭stamper");
                }
            }
            if (reader != null) {
                reader.close();
            }
        }
        return baos;
    }

    private void fillFormFields(AcroFields form, ZkDesign zkDesign, UkProjectVo ukProject) throws IOException, DocumentException {
        form.setField("workName", ukProject.getProjectName());
        form.setField("boreId", zkDesign.getBoreholeCode());
        form.setField("boreDepth", zkDesign.getBoreDepth());
    }

    private void fillRoleResults(AcroFields form, List<Boolean> roles, String rolePrefix, List<Integer> targetIndices) throws IOException, DocumentException {
        int targetNum = 0;
        boolean target = false;
        for (int i = 0; i < roles.size(); i++) {
            String fieldName = rolePrefix + (i + 1);
            if (roles.get(i)) {
                form.setField(fieldName, "√");
            } else {
                if (targetIndices.contains(i + 1)) {
                    target = true;
                }
                targetNum++;
                form.setField(fieldName, "x");
            }
        }
        form.setField(rolePrefix + "Target", targetNum >= 5 || target ? "不合格" : "合格");
    }


}
