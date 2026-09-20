package com.utum.borehole.service.impl;

import java.util.List;
import com.utum.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkExamineMapper;
import com.utum.borehole.domain.ZkExamine;
import com.utum.borehole.service.IZkExamineService;

/**
 * 钻孔审查Service业务层处理
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Service
public class ZkExamineServiceImpl implements IZkExamineService 
{
    @Autowired
    private ZkExamineMapper zkExamineMapper;


}
