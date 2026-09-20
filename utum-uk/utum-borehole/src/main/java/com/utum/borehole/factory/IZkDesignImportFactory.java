package com.utum.borehole.factory;

import com.utum.borehole.service.IZkDesignFileImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@Component
public class IZkDesignImportFactory {
    private static final Map<String, String> strategyBeans = new HashMap<>();

    @Autowired
    private ApplicationContext applicationContext;

    static {
        strategyBeans.put("xlsx", "IZkDesignExcelImportServiceImpl");
        strategyBeans.put("xls", "IZkDesignExcelImportServiceImpl");
        // 可以添加更多文件类型和相应策略的 Bean 名称
    }

    public IZkDesignFileImportService getStrategy(String fileExtension) {
        String beanName = strategyBeans.get(fileExtension.toLowerCase());
        if (beanName != null) {
            return applicationContext.getBean(beanName, IZkDesignFileImportService.class);
        }
        return null;
    }
}
