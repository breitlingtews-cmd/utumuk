package com.utum.transfer.service;

import org.springframework.beans.BeansException;

/**
 * @author cq
 * @description 根据类名获取数据导出实现类
 * @date 2024/4/28
 */
public interface BeanService {
    IDataExportService getBeanByName(String beanName) throws BeansException;
}
