package com.utum.system.runner;

import com.utum.system.domain.SysTableExtra;
import com.utum.system.mapper.SysTableExtraMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author : huangboran
 * @date : 2024/5/16-16:34
 * @description : 系统获取扩展表
 **/


@Component
@Slf4j
@RequiredArgsConstructor
public class ExtraTableRunner implements ApplicationRunner {

    private final SysTableExtraMapper sysTableExtraMapper;


    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        try {
            List<SysTableExtra> sysTableExtras = sysTableExtraMapper.selectExtraTables();

            for (SysTableExtra sysTableExtra : sysTableExtras) {
                SysTableExtra query = new SysTableExtra();
                query.setName(sysTableExtra.getName());
                List<SysTableExtra> sysTableExtras1 = sysTableExtraMapper.selectSysTableExtraList(query);
                if(sysTableExtras1==null||sysTableExtras1.size()==0){
                    sysTableExtraMapper.insertSysTableExtra(sysTableExtra);
                }
            }
        }catch (Exception e){
            e.printStackTrace();
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.error("获取扩展表失败");
        }

    }
}


