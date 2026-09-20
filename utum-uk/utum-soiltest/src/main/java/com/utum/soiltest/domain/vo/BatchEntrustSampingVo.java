package com.utum.soiltest.domain.vo;

import com.utum.soiltest.domain.ZkEntrustSamping;
import lombok.Data;

import java.util.List;

@Data
public class BatchEntrustSampingVo {

    List<ZkEntrustSamping> zkEntrustSampings ;

    String entrustId;

}
