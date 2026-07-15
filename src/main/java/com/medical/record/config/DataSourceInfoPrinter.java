package com.medical.record.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

/**
 * 数据源信息打印配置类
 */
@Component
@ConditionalOnBean(DataSource.class)
public class DataSourceInfoPrinter implements CommandLineRunner {

    @Autowired(required = false)
    private DataSource dataSource;
    
    @Autowired(required = false)
    private DynamicDataSourceProperties properties;

    @Override
    public void run(String... args) throws Exception {
        if (dataSource == null) {
            System.out.println("=== 数据源信息 ===");
            System.out.println("未找到数据源配置");
            System.out.println("==================");
            return;
        }
        
        System.out.println("=== 数据源信息 ===");
        System.out.println("数据源类型: " + dataSource.getClass().getName());
        
        if (dataSource instanceof DynamicRoutingDataSource) {
            DynamicRoutingDataSource dynamicDataSource = (DynamicRoutingDataSource) dataSource;
            Map<String, DataSource> dataSources = dynamicDataSource.getDataSources();
            
            System.out.println("可用数据源数量: " + dataSources.size());
            
            for (Map.Entry<String, DataSource> entry : dataSources.entrySet()) {
                String dsName = entry.getKey();
                DataSource ds = entry.getValue();
                
                try (Connection connection = ds.getConnection()) {
                    String catalog = connection.getCatalog();
                    System.out.println("数据源名称: " + dsName + ", 数据库: " + catalog);
                } catch (SQLException e) {
                    System.out.println("数据源名称: " + dsName + ", 获取连接失败: " + e.getMessage());
                }
            }
            
            if (properties != null) {
                System.out.println("主数据源: " + properties.getPrimary());
            }
        } else {
            System.out.println("非动态路由数据源，尝试直接获取连接");
            try (Connection connection = dataSource.getConnection()) {
                String catalog = connection.getCatalog();
                System.out.println("当前数据库: " + catalog);
            } catch (SQLException e) {
                System.out.println("获取连接失败: " + e.getMessage());
            }
        }
        
        System.out.println("==================");
    }
}