package com.medical.record;

import com.medical.record.config.MedicalRecordJsonConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 医疗记录系统应用主类
 * 
 * <p>系统架构：Spring Boot 3.2 + MyBatis-Plus + Dynamic Datasource + React 18</p>
 * <p>主要功能：</p>
 * <ul>
 *   <li>患者信息管理与查询</li>
 *   <li>病历数据聚合与处理</li>
 *   <li>AI辅助诊断建议</li>
 *   <li>数据导出与报告生成</li>
 * </ul>
 * 
 * <p>技术特点：</p>
 * <ul>
 *   <li>多数据源动态切换（主库、AI库、病案库等）</li>
 *   <li>数据处理器链式架构</li>
 *   <li>异步任务调度</li>
 *   <li>统一异常处理</li>
 * </ul>
 * 
 * @author Medical Record Team
 * @version 1.0.0
 * @since 2024
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableScheduling
@MapperScan("com.medical.record.mapper")
@ComponentScan(basePackages = "com.medical.record")
@EnableConfigurationProperties(MedicalRecordJsonConfig.class)
public class MedicalRecordSystemApplication {

    /**
     * 应用入口方法
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(MedicalRecordSystemApplication.class, args);
    }

}
