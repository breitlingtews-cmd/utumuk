package com.utum.borehole.service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import com.utum.borehole.domain.ZkEvaluations;

/**
 * 钻孔评定Service接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
public interface IZkEvaluationsService {
    public ZkEvaluations selectZkEvaluationsByBoreholeId(String boreholeId);
    public boolean insertZkEvaluations(ZkEvaluations zkEvaluations);
    public boolean deleteZkEvaluationsById(String id);
    public boolean updateZkEvaluations(ZkEvaluations zkEvaluations);

    public ByteArrayOutputStream generatePdf(String id) throws Exception;
}
