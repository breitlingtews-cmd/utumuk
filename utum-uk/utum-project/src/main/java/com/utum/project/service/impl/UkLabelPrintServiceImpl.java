package com.utum.project.service.impl;

import com.utum.project.domain.vo.LabelPrintVo;
import com.utum.project.domain.vo.UkProjectVo;
import com.utum.project.service.IUkLabelPrintService;
import com.utum.utils.RandomCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;

@Service
@RequiredArgsConstructor
public class UkLabelPrintServiceImpl implements IUkLabelPrintService {

    @Autowired
    UkProjectServiceImpl ukProjectService;


    @Autowired
    PDFGenerate pdfGenerate;

    /**
     *
     * @author pxp
     * @date 2024/6/11 16:23
     * * @param response
     * @param labelPrintVo
     *
     * TODO  根据模板下载指定的标签
     */
    @Override
    public void export(HttpServletResponse response, LabelPrintVo labelPrintVo) {

//        response.setContentType("application/pdf");
//        response.setHeader("Expires", "0");
//        response.setHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
//        response.setHeader("Pragma", "public");
        UkProjectVo ukProjectVo = ukProjectService.selectUkProjectById(labelPrintVo.getBelongProjectId());

        String projectName = ukProjectVo.getProjectName();
        String projectCode = ukProjectVo.getProjectCode();
        String leaderName = ukProjectVo.getProfessionalLeaderName();
        // 土样标签(templateNum=1)使用项目外业负责人(secondLeader)作为负责人取值
        if (labelPrintVo.getTemplateNum() == 1) {
            leaderName = ukProjectVo.getSecondLeaderName();
        }

        // 获取belongProjectId的后4位，不足4位后面补0，转大写
        String belongProjectId = String.valueOf(labelPrintVo.getBelongProjectId());
        String lastFourDigits = belongProjectId.length() >= 4 ? 
            belongProjectId.substring(belongProjectId.length() - 4) : 
            String.format("%4s", belongProjectId).replace(' ', '0');
        String randomSampleCode = lastFourDigits.toUpperCase();


        try {
            // 传递codeType参数给PDF生成方法，默认为QR（二维码）
            String codeType = labelPrintVo.getCodeType();
            if (codeType == null || (!"QR".equals(codeType) && !"BARCODE".equals(codeType))) {
                codeType = "QR"; // 默认使用二维码
            }
            
            pdfGenerate.fillTemplate(
                labelPrintVo.getPageStartNum(),
                labelPrintVo.getPageEndNum(), 
                labelPrintVo.getTemplateNum(), 
                projectName,
                projectCode,
                leaderName,
                randomSampleCode,
                codeType, // 传递码类型参数
                response
            );
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }

    }
}
