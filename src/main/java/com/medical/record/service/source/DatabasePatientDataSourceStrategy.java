package com.medical.record.service.source;

import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.MedicalRecordDataContainer;
import com.medical.record.entity.Patients;
import com.medical.record.mapper.PatientMapper;
import com.medical.record.processor.converter.PatientDataConverter;
import com.medical.record.processor.dictionary.DataDictionaryBuilder;
import com.medical.record.processor.single.CaseCodingProcessor;
import com.medical.record.service.IMedicalRecordDataService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * 数据库数据源策略实现
 * 负责从数据库中读取患者数据
 * 注意：当前为占位实现，实际数据库访问逻辑需根据项目数据库配置完成
 */
@Component("databaseDataSource")
public class DatabasePatientDataSourceStrategy implements PatientDataSourceStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DatabasePatientDataSourceStrategy.class);

    private static final String SOURCE_TYPE = "database";
    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private IMedicalRecordDataService medicalRecordDataService;

    @Autowired
    private CaseCodingProcessor caseCodingProcessor;

    @Autowired
    private DataDictionaryBuilder dataDictionaryBuilder;

    @Autowired
    private PatientDataConverter patientDataConverter;


    private static final String GENERATE_DISCHARGE_RECORD_PATH = "/generate-discharge-record";
    private static final String CLINICAL_PREDICT_PATH = "/clinical-predict";

    @Override
    public String getSourceType() {
        return SOURCE_TYPE;
    }

    @Override
    public CaseCoding getPatientBySyxh(String syxh) throws IOException {
        logger.info("从数据库获取患者信息，syxh: {}", syxh);

        logger.info("开始获取诊断信息（大模型预测），syxh: {}", syxh);

        try {
            // 1. 先查询患者基本信息（必须先完成）
            List<Patients> patients = patientMapper.selectPatientsByPatIdList(List.of(syxh));
            if (patients == null || patients.isEmpty()) {
                logger.warn("未找到syxh={}的患者信息", syxh);
                return null;
            }
            Patients patient = patients.get(0);

            // 2. 使用统一的数据获取服务并行获取所有医疗数据
            MedicalRecordDataContainer dataContainer = medicalRecordDataService.getMedicalRecordData(syxh);

            // ... existing code ...
            logger.info("并行查询完成，syxh: {}, 电子病历数: {}, 诊断数: {}, 手术数: {}, 医嘱数: {}, 检查报告数: {}, 病理报告数: {}, 检验结果项数: {}, 未分类手术数: {}, 心电结果数: {}",
                    syxh, dataContainer.getEmrRecordsList().size(), dataContainer.getDiagnosisList().size(),
                    dataContainer.getProceduresList().size(), dataContainer.getMedicalOrdersList().size(),
                    dataContainer.getRisReportsList().size(), dataContainer.getPathologyReportsList().size(),
                    dataContainer.getExamResultsList().size(), dataContainer.getUncategorizedSurgeriesList().size(),
                    dataContainer.getEcgResultsList().size());
// ... existing code ...


            // 3. 构建CaseCoding对象
            CaseCoding caseCoding = patientDataConverter.convertPatientToCaseCoding(patient);
            logger.info("构建CaseCoding对象完成，syxh: {}", syxh);

            // 4. 构建数据字典并使用CaseCodingProcessor处理数据
            DataDictionaryBuilder.DictionaryContainer dictionaries = dataDictionaryBuilder.buildAllDictionaries(
                    dataContainer.getEmrRecordsList(), dataContainer.getDiagnosisList(),
                    dataContainer.getProceduresList(), dataContainer.getMedicalOrdersList(),
                    dataContainer.getRisReportsList(), dataContainer.getPathologyReportsList(),
                    dataContainer.getExamResultsList(),dataContainer.getUncategorizedSurgeriesList(),dataContainer.getEcgResultsList(),
                    dataContainer.getUnregisteredProceduresList());
            logger.info("构建数据字典完成，syxh: {}", syxh);

            // 使用CaseCodingProcessor处理CaseCoding对象
            caseCodingProcessor.processCaseItem(caseCoding, dictionaries);
            logger.info("CaseCodingProcessor处理完成，syxh: {}", syxh);

            return caseCoding;

        } catch (Exception e) {
            logger.error("获取诊断信息时发生异常，syxh: {}", syxh, e);
            throw new RuntimeException("获取诊断信息失败: " + e.getMessage(), e);
        }

    }

    @Override
    public List<CaseCoding> searchPatientsByParams(Map<String, String> params) throws IOException {
        return searchPatientsByParams(params, 1, 10);
    }

    /**
     * 多条件搜索患者信息（支持分页）
     *
     * @param params 搜索参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 患者信息列表
     * @throws IOException IO异常
     */
    public List<CaseCoding> searchPatientsByParams(Map<String, String> params, int pageNum, int pageSize) throws IOException {
        logger.info("从数据库多条件搜索患者，参数: {}, 页码: {}, 页大小: {}", params, pageNum, pageSize);
        if (!validatePatient(params)) {
            logger.warn("无效的参数");
            return new ArrayList<>();
        }

        try {
            // 多条件查询患者信息（支持分页）
            List<Patients> patients = patientMapper.selectPatientsByParams(params, pageNum, pageSize);

            if (patients == null || patients.isEmpty()) {
                logger.warn("未找到符合条件的患者记录，参数: {}", params);
                return new ArrayList<>();
            }

            logger.info("查询到 {} 条患者记录", patients.size());

            List<CaseCoding> caseCodingList = new ArrayList<>();
            // 转换为CaseCoding列表
            patients.forEach(patient -> {
                CaseCoding caseCoding = patientDataConverter.convertPatientToCaseCoding(patient);
                caseCodingList.add(caseCoding);
            });
            logger.info("成功转换 {} 条患者记录", caseCodingList.size());
            return caseCodingList;

        } catch (Exception e) {
            logger.error("多条件搜索患者时发生异常，参数: {}", params, e);
            throw new RuntimeException("多条件搜索患者失败: " + e.getMessage(), e);
        }
    }



    /**
     * 验证查询参数
     * 支持的参数：syxh(首页序号)、blh(病案号)、name(姓名)、department(科室)
     * 至少需要提供一个有效的查询条件
     */
    private boolean validatePatient(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            logger.warn("查询参数不能为空");
            return false;
        }

        // 检查是否至少有一个有效的查询条件
        boolean hasValidParam = false;
        for (String key : params.keySet()) {
            String value = params.get(key);
            if (value != null && !value.trim().isEmpty()) {
                hasValidParam = true;
                break;
            }
        }

        if (!hasValidParam) {
            logger.warn("至少需要提供一个有效的查询条件");
            return false;
        }

        // 验证参数名称是否合法
        for (String key : params.keySet()) {
            if (!isValidParamKey(key)) {
                logger.warn("不支持的查询参数: {}", key);
                return false;
            }
        }

        return true;
    }

    /**
     * 验证参数键是否合法
     */
    private boolean isValidParamKey(String key) {
        return "syxh".equals(key) || "blh".equals(key)
                || "name".equals(key) || "department".equals(key);
    }


    @Override
    public CaseCoding searchPatients(String keyword) throws IOException {
        logger.info("从数据库搜索患者，关键字: {}", keyword);

        // TODO: 实现数据库模糊查询逻辑
        // 示例代码：
        // return patientRepository.findByKeyword(keyword);

        logger.warn("数据库数据源暂未实现");
        return null;
    }

    @Override
    public CaseCoding getAllPatients() throws IOException {
        logger.info("从数据库获取所有患者信息");

        // TODO: 实现获取所有患者逻辑
        // 示例代码：
        // return patientRepository.findAll();

        logger.warn("数据库数据源暂未实现");
        return null;
    }

    @Override
    public List<CaseCoding> getAllPatientsList() throws IOException {
        logger.info("从数据库获取所有患者列表");

        try {
            // 查询所有患者基本信息
            List<Patients> patientsList = patientMapper.selectAllPatients();

            if (patientsList == null || patientsList.isEmpty()) {
                logger.warn("未找到任何患者记录");
                return new ArrayList<>();
            }

            // 转换为CaseCoding列表
            List<CaseCoding> caseCodingList = patientDataConverter.convertToCaseCoding(patientsList);

            logger.info("成功获取 {} 条患者记录", caseCodingList.size());
            return caseCodingList;

        } catch (Exception e) {
            logger.error("从数据库获取所有患者列表时发生异常", e);
            return new ArrayList<>();
        }
    }

    @Override
    public int countPatientsByParams(Map<String, String> params) throws IOException {
        logger.info("从数据库统计符合条件的患者总数，参数: {}", params);

        if (!validatePatient(params)) {
            logger.warn("无效的参数");
            return 0;
        }



        try {
            int count = patientMapper.countPatientsByParams(params);
            logger.info("从数据库统计符合条件的患者总数: {}", count);
            return count;
        } catch (Exception e) {
            logger.error("统计患者总数时发生异常，参数: {}", params, e);
            return 0;
        }
    }
}
