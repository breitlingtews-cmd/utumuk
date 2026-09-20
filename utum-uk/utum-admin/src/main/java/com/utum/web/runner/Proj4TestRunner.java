package com.utum.web.runner;

import com.utum.common.utils.CoordinateTransformUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;


/**
 * @author : huangboran
 * @date : 2024/5/16-16:34
 * @description : 系统获取扩展表
 **/


@Component
@Slf4j
@RequiredArgsConstructor
public class Proj4TestRunner implements ApplicationRunner {



    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        try {
            CoordinateTransformUtil.init();
        }catch (Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.error("测试 API 失败:{}",e.getMessage());
        }
    }


}


