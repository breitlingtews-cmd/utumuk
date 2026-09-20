package com.utum.transfer.factory;

import com.utum.borehole.service.IZkDesignFileImportService;
import com.utum.transfer.service.IDataImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@Component
public class DataImportFactory {
    // 存储不同类型导入策略的Bean名称
    private static final Map<String, String> strategyBeans = new HashMap<>();
    private static final Map<String, Charset> encodingMap = new HashMap<>();

    @Autowired
    private ApplicationContext applicationContext;

    // 静态初始化块，用于初始化支持的数据导入策略
    static {
        // 向映射中添加不同文件类型与对应策略Bean名称的映射关系
        strategyBeans.put("lzv90", "LZV90DataImportServiceImpl");
        strategyBeans.put("lzv85", "LZV85DataImportServiceImpl");
        strategyBeans.put("ukb", "UKBimDataImportServiceImpl");
        // 可以根据需要添加更多文件类型和对应的策略Bean名称
        encodingMap.put("lzv90", null);
        encodingMap.put("lzv85", Charset.forName("GBK"));
        encodingMap.put("ukb", StandardCharsets.UTF_8);
    }

    /**
     * @Description 根据提供的策略键（通常是文件类型）获取相应的数据导入服务实现。
     * @param key 文件类型或其他标识符，用来获取相应的导入服务实现
     * @return 返回匹配的数据导入服务实现，如果找不到对应的实现则返回 null
     * @Author gjh
     * @Date 2024/4/24
     */
    public IDataImportService getStrategy(String key) {
        // 转换为小写保证无视大小写的比较
        String beanName = strategyBeans.get(key.toLowerCase());
        if (beanName != null) {
            // 如果找到了对应的Bean名称，从应用上下文中获取该Bean实例
            return applicationContext.getBean(beanName, IDataImportService.class);
        }
        // 如果没有找到匹配的Bean名称，返回 null
        return null;
    }

    /**
     * 根据提供的策略键（通常是文件类型）获取相应的字符编码。
     * @param key 文件类型或其他标识符，用来获取相应的编码
     * @return 返回匹配的编码，如果找不到对应的编码则返回默认编码
     */
    public Charset getEncoding(String key) {
        return encodingMap.getOrDefault(key.toLowerCase(), Charset.defaultCharset());
    }
}
