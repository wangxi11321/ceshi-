package com.medical.record.controller;

import com.medical.record.dto.CaseCoding;
import com.medical.record.entity.*;
import com.medical.record.mapper.*;
import com.medical.record.task.MedicalRecordScheduledTask;
import com.medical.record.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 医疗记录控制器
 * 处理医疗记录相关的HTTP请求
 * <p>
 * 设计原则：
 * 1. 提供RESTful API接口
 * 2. 使用异步处理提高并发性能
 * 3. 实现适当的错误处理和响应
 * 4. 支持参数验证和过滤
 */
@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordController.class);


    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private EmrRecordMapper emrRecordMapper;

    @Autowired
    private BaIdMapper baIdMapper;

    @Autowired
    private DiagnosisMapper diagnosisMapper;

    @Autowired
    private ProcedureMapper procedureMapper;

    @Autowired
    private MedicalOrderMapper orderMapper;

    @Autowired
    private PathologyReportMapper pathologyReportMapper;

    @Autowired
    private RisReportMapper risReportMapper;

    @Autowired
    private MedicalRecordPredictionMapper predictionMapper;

    @Autowired
    private MedicalRecordScheduledTask recordScheduledTask;

    /**
     * 根据日期范围获取医疗记录
     *
     * @param startDate 开始日期 (格式: yyyy-MM-dd)
     * @param endDate   结束日期 (格式: yyyy-MM-dd)
     * @return 医疗记录列表
     */
    @GetMapping("/by-date-range")
    public CompletableFuture<ResponseEntity<List<CaseCoding>>> getMedicalRecordsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {

        logger.info("接收到获取医疗记录请求，日期范围: {} - {}", startDate, endDate);

        try {
            recordScheduledTask.fetchAndProcess(startDate, endDate);
            List<CaseCoding> caseCodingList = new ArrayList<>();
            return CompletableFuture.completedFuture(ResponseEntity.ok(caseCodingList));

        } catch (Exception e) {
            logger.error("获取医疗记录时发生异常", e);
            return CompletableFuture.completedFuture(ResponseEntity.internalServerError().build());
        }
    }

    @GetMapping("/by-date")
    public CompletableFuture<ResponseEntity<List<CaseCoding>>> getMedicalRecords(
            @RequestParam String startDate,
            @RequestParam String endDate) {

        logger.info("接收到获取医疗记录请求，日期范围: {} - {}", startDate, endDate);

        String start = DateUtils.convertToIsoDate(startDate);
        String end = DateUtils.convertToIsoDate(endDate);

        List<BaId> baIds = baIdMapper.selectBaIdByTimeRange(start, end);

        logger.info("chaxun{}====", baIds.size());

        List<String> list01 =
                baIds.stream().map(BaId::getSyxh).collect(java.util.stream.Collectors.toList());
        recordScheduledTask.fetchAndProcessMedicalRecords();


        try {
            // 查询指定日期范围内的患者
            List<Patients> patients = patientMapper.selectPatientsByPatIdList(list01);

            logger.info("查询到{}个患者记录", list01.size());
//            List<TempMedicalOrders> tempMedicalOrders = orderMapper.selectMedicalOrdersBySyxhList(list01);
//
//            logger.info("查询到{}个患者记录", tempMedicalOrders.size());

//            List<RisResults> risResults = pathologyReportMapper.selectPathologyReportsByPatIdList(list01);
//            logger.info("查询到{}个患者记录", risResults.size());


//            List<RisResults> risResults = risReportMapper.selectRisReportsByPatIdList(list01);
//            logger.info("查询到{}个患者记录", risResults.size());

            MedicalRecordPrediction medicalRecordPrediction = predictionMapper.selectBySyxh(list01.get(0));
            logger.info("查询到{}个患者记录", medicalRecordPrediction);

            // 查询指定日期范围内的医疗记录
//            List<EmrRecord> emrRecords = emrRecordMapper.selectEmrRecordsByPatIdList(
//                    list01);
//
//            logger.info("查询到{}个医疗记录", emrRecords.size());

            return null;

        } catch (Exception e) {
            logger.error("获取医疗记录时发生异常", e);
            return CompletableFuture.completedFuture(ResponseEntity.internalServerError().build());
        }
    }

}