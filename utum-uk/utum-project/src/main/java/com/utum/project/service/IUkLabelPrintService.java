package com.utum.project.service;


import com.utum.project.domain.vo.LabelPrintVo;

import javax.servlet.http.HttpServletResponse;

public interface IUkLabelPrintService {
    void export(HttpServletResponse response, LabelPrintVo labelPrintVo);

}
