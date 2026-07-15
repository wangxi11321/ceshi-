package com.medical.record.task;

import com.medical.record.service.impl.ScheduledTaskExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 医疗记录定时任务类
 * 负责定时获取医疗记录，调用大模型API获取预测编码，并存储到数据库
 * 重构后作为调度层，主要负责定时任务的触发和委托执行
 */
@Component
public class MedicalRecordScheduledTask {

    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordScheduledTask.class);

    @Autowired
    private ScheduledTaskExecutor taskExecutor;

    /**
     * 手动触发指定日期范围的医疗记录处理
     * 
     * @param startTime 开始时间，格式为yyyyMMdd
     * @param endTime 结束时间，格式为yyyyMMdd
     */
    public void fetchAndProcess(String startTime, String endTime) {
        logger.info("手动触发医疗记录处理任务，时间范围: {} 至 {}", startTime, endTime);
        taskExecutor.executeTask(startTime, endTime);
    }

    /**
     * 定时获取医疗记录并处理
     * 每天凌晨2:30执行
     */
    //@Scheduled(cron = "${schedule.medical-record.cron}")
    public void fetchAndProcessMedicalRecords() {
        logger.info("定时触发医疗记录处理任务");
        taskExecutor.executeTask();
    }
}
