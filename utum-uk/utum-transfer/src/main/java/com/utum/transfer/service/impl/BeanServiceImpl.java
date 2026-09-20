package com.utum.transfer.service.impl;

import com.utum.transfer.service.BeanService;
import com.utum.transfer.service.IDataExportService;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

/**
 * @author cq
 * @description 根据类名获取数据导出实现类
 * @date 2024/4/28
 */
@Service
public class BeanServiceImpl implements BeanService {
    private final ApplicationContext context;

    public BeanServiceImpl(ApplicationContext context) {
        this.context = context;
    }

    /**
     * 根据提供的 bean 名称获取并转换为 IDataExportService 类型的 bean
     *
     * @param beanName 名称的 bean
     * @return IDataExportService 类型的 bean
     * @throws BeansException 如果无法找到 bean 或 bean 不能转换为 IDataExportService
     */
    public IDataExportService getBeanByName(String beanName) throws BeansException {
        return context.getBean(beanName, IDataExportService.class);
    }
}
