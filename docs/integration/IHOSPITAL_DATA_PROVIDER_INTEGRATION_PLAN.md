# IHospitalDataProvider 集成方案

## 文档信息

| 项目 | 内容 |
|-----|------|
| 文档名称 | IHospitalDataProvider 与现有系统集成方案 |
| 版本 | V1.0 |
| 创建日期 | 2026-05-13 |
| 依赖文档 | IHOSPITAL_DATA_PROVIDER_DESIGN.md、TECHNICAL_PROPOSAL_REVIEW.md |
| 状态 | 待评审 |

---

## 1. 集成总览

### 1.1 现有系统数据流

```
PatientController
    │
    ▼
PatientServiceImpl ──► PatientDataSourceStrategyManager
    │                       │
    │              ┌────────┴────────┐
    │              ▼                 ▼
    │     JsonPatientDS      DatabasePatientDS
    │                              │
    │                     PatientMapper (MyBatis)
    │                              │
    │                     Patients (Entity)
    │                              │
    │                     PatientDataConverter
    │                              │
    │                     CaseCoding (DTO)
    │                              │
    │              MedicalRecordDataServiceImpl
    │              (并行查询9张子表)
    │                              │
    │                     MedicalRecordDataContainer
    │                              │
    │                     CaseCodingProcessor
    │                              │
    ▼                              ▼
         CaseCoding (完整数据)
```

### 1.2 集成后数据流

```
PatientController
    │
    ▼
PatientServiceImpl ──► PatientDataSourceStrategyManager (保留)
    │                       │
    │              ┌────────┴────────┐
    │              ▼                 ▼
    │     JsonPatientDS      DatabasePatientDS (保留)
    │
    │  ★ 新增分支 ★
    │
    ├──► HospitalDataProviderManager (新增)
    │        │
    │        ├──► JdbcDataProvider ──► 医院A数据库
    │        ├──► ApiDataProvider  ──► 医院B REST API
    │        └──► FileDataProvider ──► 医院C文件目录
    │        │
    │        ▼
    │   RawPatientData (标准化原始数据)
    │        │
    │        ▼
    │   RawDataToEntityConverter (新增)
    │        │
    │        ├──► Patients (Entity)
    │        ├──► MainCode (Entity)
    │        ├──► Procedures (Entity)
    │        └──► ... (其他实体)
    │        │
    │        ▼
    │   PatientDataConverter (复用)
    │        │
    │        ▼
    │   CaseCodingProcessor (复用)
    │        │
    ▼        ▼
    CaseCoding (完整数据)
```

### 1.3 核心集成原则

| 原则 | 说明 |
|------|------|
| **渐进式迁移** | 现有 `PatientDataSourceStrategy` 体系保持不变，新体系独立运行，通过配置开关控制 |
| **最小侵入** | 仅在 `PatientServiceImpl` 中新增一个分支判断，不修改现有策略实现 |
| **复用优先** | 复用 `PatientDataConverter`、`CaseCodingProcessor`、`DataDictionaryBuilder` 等现有组件 |
| **数据标准化** | 新增 `RawDataToEntityConverter` 作为桥接层，将 `RawPatientData` 转换为现有实体体系 |
| **配置驱动** | 通过 `application.yml` 控制是否启用新体系、启用哪些医院 |

---

## 2. 接口对接方式

### 2.1 配置开关设计

在 `application.yml` 中新增配置段：

```yaml
# =============================================================================
# 医院数据提供者配置（新增）
# =============================================================================
hospital:
  data:
    provider:
      # 是否启用多医院数据提供者体系
      enabled: false
      # 默认提供者类型（当患者未匹配到特定医院时使用）
      default-provider: database
      # 医院列表
      hospitals:
        - code: "hospital_a"
          name: "江西省人民医院"
          provider-type: jdbc
          database-type: sqlserver
          jdbc-url: "jdbc:sqlserver://10.0.0.1:1433;databaseName=HIS_A"
          username: "his_reader"
          password: "${HOSPITAL_A_PASSWORD}"
          driver-class-name: "com.microsoft.sqlserver.jdbc.SQLServerDriver"
          connection-timeout: 30
          query-timeout: 60
          max-retries: 3
          retry-delay-ms: 1000
          # 表映射
          table-mappings:
            - platform-table: "PATIENTS"
              hospital-table: "T_PATIENT_INFO"
              field-mappings:
                - platform-field: "SYXH"
                  hospital-field: "PATIENT_ID"
                  field-type: "string"
                  required: true
                - platform-field: "HZXM"
                  hospital-field: "PATIENT_NAME"
                  field-type: "string"
                  required: true
                - platform-field: "SEX"
                  hospital-field: "GENDER_CODE"
                  field-type: "string"
                  transform-rules:
                    - rule-type: "DICT"
                      dict-mapping: {"1": "男", "2": "女"}
                - platform-field: "RYRQ"
                  hospital-field: "ADMIT_DATE"
                  field-type: "date"
                  transform-rules:
                    - rule-type: "FORMAT"
                      source-pattern: "yyyy-MM-dd HH:mm:ss"
                      target-pattern: "yyyy-MM-dd"
            - platform-table: "DIAGNOSIS"
              hospital-table: "T_DIAG_INFO"
              field-mappings:
                - platform-field: "SYXH"
                  hospital-field: "PATIENT_ID"
                  field-type: "string"
                  required: true
                - platform-field: "DIAGNOSIS_CODE"
                  hospital-field: "ICD_CODE"
                  field-type: "string"
                - platform-field: "DIAGNOSIS_NAME"
                  hospital-field: "DIAG_NAME"
                  field-type: "string"
            # ... 其他表映射

        - code: "hospital_b"
          name: "南昌大学第一附属医院"
          provider-type: rest_api
          api-base-url: "https://his-api.hospital-b.com/v1"
          api-token: "${HOSPITAL_B_TOKEN}"
          api-timeout: 30
          # ... 表映射配置
```

### 2.2 PatientServiceImpl 集成改造

在现有 `PatientServiceImpl` 中新增 `HospitalDataProvider` 分支，核心改动点：

```java
@Service
public class PatientServiceImpl implements IPatientService {

    // ========== 现有字段（保持不变） ==========
    private final PatientDataSourceStrategyManager strategyManager;
    private final PatientDataSourceConfig patientDataSourceConfig;
    private final Map<String, CaseCoding> patientCache;
    private String currentSource;

    // ========== 新增字段 ==========
    private final HospitalDataProviderManager hospitalProviderManager;
    private final RawDataToEntityConverter rawDataConverter;
    private final HospitalDataProviderConfig hospitalConfig;

    @Autowired
    public PatientServiceImpl(
            PatientDataSourceStrategyManager strategyManager,
            PatientDataSourceConfig patientDataSourceConfig,
            // 新增依赖（required = false 确保未启用时不报错）
            @Autowired(required = false) HospitalDataProviderManager hospitalProviderManager,
            @Autowired(required = false) RawDataToEntityConverter rawDataConverter,
            HospitalDataProviderConfig hospitalConfig) {
        this.strategyManager = strategyManager;
        this.patientDataSourceConfig = patientDataSourceConfig;
        this.hospitalProviderManager = hospitalProviderManager;
        this.rawDataConverter = rawDataConverter;
        this.hospitalConfig = hospitalConfig;
        this.patientCache = new ConcurrentHashMap<>();
        this.currentSource = this.patientDataSourceConfig.getDataSource();
    }

    @Override
    public CaseCoding getPatientBySyxh(String syxh) {
        validateSyxh(syxh);

        // ★ 新增：优先尝试多医院数据提供者体系
        if (hospitalConfig.isEnabled() && hospitalProviderManager != null) {
            CaseCoding result = tryGetFromHospitalProvider(syxh);
            if (result != null) {
                return result;
            }
        }

        // 降级到现有策略模式
        return executeWithStrategy(
                strategy -> {
                    try {
                        return strategy.getPatientBySyxh(syxh);
                    } catch (IOException e) {
                        throw new DataAccessException("获取患者信息失败", e);
                    }
                },
                result -> {
                    if (result != null) {
                        cachePatient(result);
                    }
                },
                "获取患者信息"
        );
    }

    /**
     * 尝试从医院数据提供者体系获取患者数据
     *
     * @return 成功返回 CaseCoding，失败或未匹配返回 null
     */
    private CaseCoding tryGetFromHospitalProvider(String syxh) {
        try {
            // 1. 根据 syxh 前缀或配置规则确定所属医院
            String hospitalCode = hospitalProviderManager.resolveHospitalCode(syxh);
            if (hospitalCode == null) {
                logger.debug("无法确定 syxh={} 所属医院，降级到默认策略", syxh);
                return null;
            }

            // 2. 获取对应医院的数据提供者
            IHospitalDataProvider provider = hospitalProviderManager.getProvider(hospitalCode);
            if (provider == null || !provider.isReady()) {
                logger.warn("医院 {} 的数据提供者不可用，降级到默认策略", hospitalCode);
                return null;
            }

            // 3. 提取标准化原始数据
            RawPatientData rawData = provider.extractPatientData(syxh);
            if (rawData == null || rawData.isEmpty()) {
                logger.warn("医院 {} 未找到 syxh={} 的患者数据", hospitalCode, syxh);
                return null;
            }

            // 4. 数据校验
            ValidationReport report = provider.validateData(rawData);
            if (report.hasErrors()) {
                logger.warn("数据校验发现问题，syxh={}, 问题数={}", syxh, report.getErrorCount());
                // 根据配置决定：仅告警继续 / 拒绝返回
                if (hospitalConfig.isStrictValidation()) {
                    return null;
                }
            }

            // 5. 转换为现有实体体系
            Patients patient = rawDataConverter.convertToPatient(rawData);
            List<MainCode> diagnoses = rawDataConverter.convertToDiagnoses(rawData);
            List<Procedures> procedures = rawDataConverter.convertToProcedures(rawData);
            // ... 其他实体转换

            // 6. 复用现有转换和处理流程
            CaseCoding caseCoding = patientDataConverter.convertPatientToCaseCoding(patient);

            DataDictionaryBuilder.DictionaryContainer dictionaries =
                    rawDataConverter.buildDictionaries(rawData);

            caseCodingProcessor.processCaseItem(caseCoding, dictionaries);

            return caseCoding;

        } catch (DataProviderException e) {
            logger.error("医院数据提供者提取失败，syxh={}, errorCode={}", syxh, e.getErrorCode(), e);
            return null; // 降级到现有策略
        }
    }

    // ... 其余现有方法保持不变
}
```

### 2.3 HospitalDataProviderManager 设计

```java
package com.medical.record.platform.provider;

import com.medical.record.platform.model.HospitalDataSourceConfig;
import com.medical.record.platform.exception.DataProviderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 医院数据提供者管理器
 *
 * <p>负责管理多家医院的数据提供者实例，每医院一个 Provider 实例。
 * 与现有 PatientDataSourceStrategyManager 的区别：
 * <ul>
 *   <li>StrategyManager：管理接入方式（JSON/DB），单例模式</li>
 *   <li>ProviderManager：管理医院实例（医院A/医院B），多实例模式</li>
 * </ul>
 */
@Component
public class HospitalDataProviderManager {

    private static final Logger logger = LoggerFactory.getLogger(HospitalDataProviderManager.class);

    /** 医院编码 → 数据提供者实例 */
    private final Map<String, IHospitalDataProvider> providerMap = new ConcurrentHashMap<>();

    /** 医院编码 → 配置 */
    private final Map<String, HospitalDataSourceConfig> configMap = new ConcurrentHashMap<>();

    @Autowired
    private HospitalDataProviderConfig hospitalConfig;

    @Autowired
    private List<IHospitalDataProvider> availableProviders;

    @PostConstruct
    public void init() {
        if (!hospitalConfig.isEnabled()) {
            logger.info("多医院数据提供者体系未启用");
            return;
        }

        List<HospitalDataSourceConfig> configs = hospitalConfig.getHospitals();
        if (configs == null || configs.isEmpty()) {
            logger.warn("未配置任何医院数据源");
            return;
        }

        for (HospitalDataSourceConfig config : configs) {
            try {
                IHospitalDataProvider provider = createProvider(config);
                provider.initialize(config);
                providerMap.put(config.getHospitalCode(), provider);
                configMap.put(config.getHospitalCode(), config);
                logger.info("医院 {} 数据提供者初始化成功，类型={}", config.getHospitalCode(), config.getProviderType());
            } catch (Exception e) {
                logger.error("医院 {} 数据提供者初始化失败", config.getHospitalCode(), e);
            }
        }
    }

    @PreDestroy
    public void destroy() {
        providerMap.values().forEach(IHospitalDataProvider::close);
        providerMap.clear();
        configMap.clear();
    }

    /**
     * 获取指定医院的数据提供者
     */
    public IHospitalDataProvider getProvider(String hospitalCode) {
        return providerMap.get(hospitalCode);
    }

    /**
     * 根据首页序号确定所属医院编码
     *
     * <p>解析策略（按优先级）：
     * <ol>
     *   <li>前缀匹配：如 "A-202401150001" → hospital_a</li>
     *   <li>配置的 syxh 范围规则</li>
     *   <li>尝试所有 Provider 查询（性能开销大，仅作兜底）</li>
     * </ol>
     */
    public String resolveHospitalCode(String syxh) {
        // 策略1：前缀匹配
        for (Map.Entry<String, HospitalDataSourceConfig> entry : configMap.entrySet()) {
            String prefix = entry.getValue().getSyxhPrefix();
            if (prefix != null && syxh.startsWith(prefix)) {
                return entry.getKey();
            }
        }

        // 策略2：仅有一家医院时直接返回
        if (configMap.size() == 1) {
            return configMap.keySet().iterator().next();
        }

        return null;
    }

    /**
     * 获取所有已就绪的医院编码
     */
    public List<String> getReadyHospitalCodes() {
        return providerMap.entrySet().stream()
                .filter(e -> e.getValue().isReady())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private IHospitalDataProvider createProvider(HospitalDataSourceConfig config) {
        String providerType = config.getProviderType();
        for (IHospitalDataProvider provider : availableProviders) {
            if (provider.getProviderType().equals(providerType)) {
                return provider;
            }
        }
        throw new ConfigurationException("未找到类型为 " + providerType + " 的数据提供者");
    }
}
```

### 2.4 与现有 PatientDataSourceStrategy 的共存策略

```
请求进入 PatientServiceImpl.getPatientBySyxh(syxh)
    │
    ├── hospital.provider.enabled = true?
    │       │
    │       YES ──► resolveHospitalCode(syxh)
    │                   │
    │              有匹配医院? ──YES──► provider.extractPatientData(syxh)
    │                   │                    │
    │                   │               成功? ──YES──► 转换 → CaseCoding → 返回
    │                   │                    │
    │                   │                   NO ──► 降级 ↓
    │                   │
    │                   NO ──► 降级 ↓
    │
    └── 降级到现有策略模式
            │
            ▼
    strategyManager.getStrategy(currentSource)
            │
            ▼
    strategy.getPatientBySyxh(syxh)
            │
            ▼
    CaseCoding → 返回
```

---

## 3. 数据格式转换规则

### 3.1 转换层次架构

```
医院原始数据（异构字段名、异构格式）
    │
    ▼  [字段映射引擎 FieldMappingEngine]
    │    hospitalField → platformField
    │    转换规则：FORMAT / DICT / EXPRESSION
    │
RawPatientData（平台标准字段名，值仍为 String）
    │
    ▼  [RawDataToEntityConverter] ★ 新增桥接层 ★
    │    Map<String, String> → Entity
    │    类型转换、默认值填充
    │
现有实体体系（Patients, MainCode, Procedures, ...）
    │
    ▼  [PatientDataConverter] ★ 复用 ★
    │
CaseCoding
    │
    ▼  [CaseCodingProcessor] ★ 复用 ★
    │
CaseCoding（完整数据）
```

### 3.2 RawDataToEntityConverter（核心桥接层）

```java
package com.medical.record.platform.converter;

import com.medical.record.entity.*;
import com.medical.record.platform.model.RawPatientData;
import com.medical.record.platform.model.DataTableType;
import com.medical.record.processor.dictionary.DataDictionaryBuilder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 原始标准化数据 → 现有实体体系 转换器
 *
 * <p>核心职责：将 RawPatientData（Map<String, String>）转换为现有 JPA 实体对象。
 * 这是新旧体系之间的关键桥接层。
 *
 * <p>设计原则：
 * <ul>
 *   <li>字段名已标准化（与现有实体字段名一致），直接按名取值</li>
 *   <li>所有值均为 String，需进行类型适配（如日期截断）</li>
 *   <li>NULL 安全：Map 中不存在的 key 返回 null，由实体接受</li>
 * </ul>
 */
@Component
public class RawDataToEntityConverter {

    /**
     * 将 RawPatientData 中的患者基本信息转换为 Patients 实体
     */
    public Patients convertToPatient(RawPatientData rawData) {
        if (rawData == null || rawData.getPatientInfo() == null) {
            return null;
        }
        Map<String, String> info = rawData.getPatientInfo();
        Patients patient = new Patients();
        patient.setSyxh(info.get("SYXH"));
        patient.setBlh(info.get("BLH"));
        patient.setHzxm(info.get("HZXM"));
        patient.setSex(info.get("SEX"));
        patient.setBirth(info.get("BIRTH"));
        patient.setXsnl(info.get("XSNL"));
        patient.setKadm(info.get("KSDM"));
        patient.setBqdm(info.get("BQDM"));
        patient.setRyksmc(info.get("RYKSMC"));
        patient.setCyksmc(info.get("CYKSMC"));
        patient.setBqmc(info.get("BQMC"));
        patient.setRyrq(info.get("RYRQ"));
        patient.setRqrq(info.get("RQRQ"));
        patient.setCqrq(info.get("CQRQ"));
        patient.setCyrq(info.get("CYRQ"));
        patient.setYsdm(info.get("YSDM"));
        return patient;
    }

    /**
     * 将 RawPatientData 中的诊断信息转换为 MainCode 列表
     */
    public List<MainCode> convertToDiagnoses(RawPatientData rawData) {
        return convertListField(rawData.getDiagnosisList(), this::mapToMainCode);
    }

    /**
     * 将 RawPatientData 中的手术操作转换为 Procedures 列表
     */
    public List<Procedures> convertToProcedures(RawPatientData rawData) {
        return convertListField(rawData.getProceduresList(), this::mapToProcedure);
    }

    /**
     * 将 RawPatientData 中的电子病历转换为 EmrRecord 列表
     */
    public List<EmrRecord> convertToEmrRecords(RawPatientData rawData) {
        return convertListField(rawData.getEmrRecordsList(), this::mapToEmrRecord);
    }

    /**
     * 将 RawPatientData 中的医嘱转换为 TempMedicalOrders 列表
     */
    public List<TempMedicalOrders> convertToMedicalOrders(RawPatientData rawData) {
        return convertListField(rawData.getMedicalOrdersList(), this::mapToMedicalOrder);
    }

    /**
     * 将 RawPatientData 中的检查报告转换为 RisResults 列表
     */
    public List<RisResults> convertToRisReports(RawPatientData rawData) {
        return convertListField(rawData.getRisReportsList(), this::mapToRisResult);
    }

    /**
     * 将 RawPatientData 中的病理报告转换为 RisResults 列表
     */
    public List<RisResults> convertToPathologyReports(RawPatientData rawData) {
        return convertListField(rawData.getPathologyReportsList(), this::mapToRisResult);
    }

    /**
     * 将 RawPatientData 中的检验结果转换为 ExamResult 列表
     */
    public List<ExamResult> convertToExamResults(RawPatientData rawData) {
        return convertListField(rawData.getExamResultsList(), this::mapToExamResult);
    }

    /**
     * 将 RawPatientData 中的心电图转换为 EcgResult 列表
     */
    public List<EcgResult> convertToEcgResults(RawPatientData rawData) {
        return convertListField(rawData.getEcgResultsList(), this::mapToEcgResult);
    }

    /**
     * 将 RawPatientData 中的未归档手术转换为 UncategorizedSurgeries 列表
     */
    public List<UncategorizedSurgeries> convertToUncategorizedSurgeries(RawPatientData rawData) {
        return convertListField(rawData.getUncategorizedSurgeriesList(), this::mapToUncategorizedSurgery);
    }

    /**
     * 构建数据字典（复用 DataDictionaryBuilder 的构建逻辑）
     */
    public DataDictionaryBuilder.DictionaryContainer buildDictionaries(RawPatientData rawData) {
        // 先转换为实体列表，再委托给 DataDictionaryBuilder
        // 此处需要注入 DataDictionaryBuilder
        return null; // 实际实现需注入 DataDictionaryBuilder
    }

    // ==================== 内部映射方法 ====================

    private MainCode mapToMainCode(Map<String, String> row) {
        MainCode code = new MainCode();
        code.setCode(row.get("DIAGNOSIS_CODE"));
        code.setName(row.get("DIAGNOSIS_NAME"));
        return code;
    }

    private Procedures mapToProcedure(Map<String, String> row) {
        Procedures p = new Procedures();
        p.setSyxh(row.get("SYXH"));
        p.setOperationCode(row.get("OPERATION_CODE"));
        p.setOperationName(row.get("OPERATION_NAME"));
        p.setOperationDate(row.get("OPERATION_DATE"));
        return p;
    }

    private EmrRecord mapToEmrRecord(Map<String, String> row) {
        EmrRecord record = new EmrRecord();
        record.setSyxh(row.get("SYXH"));
        record.setWjjgmc(row.get("WJJGMC"));
        record.setWbnr(row.get("WBNR"));
        record.setWjlx(row.get("WJLX"));
        return record;
    }

    private TempMedicalOrders mapToMedicalOrder(Map<String, String> row) {
        TempMedicalOrders order = new TempMedicalOrders();
        order.setSyxh(row.get("SYXH"));
        order.setYzmc(row.get("YZMC"));
        order.setYznr(row.get("YZNR"));
        order.setKssj(row.get("KSSJ"));
        order.setTzsj(row.get("TZSJ"));
        return order;
    }

    private RisResults mapToRisResult(Map<String, String> row) {
        RisResults result = new RisResults();
        result.setSyxh(row.get("SYXH"));
        result.setJclx(row.get("JCLX"));
        result.setJcjg(row.get("JCJG"));
        result.setJcrq(row.get("JCRQ"));
        return result;
    }

    private ExamResult mapToExamResult(Map<String, String> row) {
        ExamResult result = new ExamResult();
        result.setSyxh(row.get("SYXH"));
        result.setJyxm(row.get("JYXM"));
        result.setJyjg(row.get("JYJG"));
        result.setJyrq(row.get("JYRQ"));
        return result;
    }

    private EcgResult mapToEcgResult(Map<String, String> row) {
        EcgResult result = new EcgResult();
        result.setSyxh(row.get("SYXH"));
        result.setEcgResult(row.get("ECG_RESULT"));
        result.setEcgDate(row.get("ECG_DATE"));
        return result;
    }

    private UncategorizedSurgeries mapToUncategorizedSurgery(Map<String, String> row) {
        UncategorizedSurgeries surgery = new UncategorizedSurgeries();
        surgery.setSyxh(row.get("SYXH"));
        surgery.setOperationName(row.get("OPERATION_NAME"));
        surgery.setOperationDate(row.get("OPERATION_DATE"));
        return surgery;
    }

    /**
     * 通用列表转换方法
     */
    private <T> List<T> convertListField(List<Map<String, String>> rows,
                                          java.util.function.Function<Map<String, String>, T> mapper) {
        if (rows == null || rows.isEmpty()) {
            return new ArrayList<>();
        }
        return rows.stream()
                .map(mapper)
                .collect(Collectors.toList());
    }
}
```

### 3.3 字段映射引擎集成

```java
package com.medical.record.platform.mapping;

import com.medical.record.platform.model.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 字段映射引擎
 *
 * <p>核心职责：将医院异构字段名和值转换为平台标准格式。
 * 执行顺序：字段名映射 → 转换规则执行 → 默认值填充
 */
@Component
public class FieldMappingEngine {

    /**
     * 对单行数据执行字段映射
     *
     * @param hospitalRow   医院原始数据行（Map<医院字段名, 原始值>）
     * @param fieldMappings 字段映射配置列表
     * @return 标准化数据行（Map<平台标准字段名, 转换后值>）
     */
    public Map<String, String> mapRow(Map<String, String> hospitalRow,
                                       List<FieldMappingConfig> fieldMappings) {
        Map<String, String> result = new LinkedHashMap<>();

        for (FieldMappingConfig mapping : fieldMappings) {
            String rawValue = hospitalRow.get(mapping.getHospitalField());

            // 空值处理：使用默认值
            if (rawValue == null || rawValue.isEmpty()) {
                if (mapping.isRequired() && mapping.getDefaultValue() == null) {
                    // 必填字段无默认值，记录为空
                    result.put(mapping.getPlatformField(), null);
                } else {
                    result.put(mapping.getPlatformField(), mapping.getDefaultValue());
                }
                continue;
            }

            // 执行转换规则链
            String transformedValue = applyTransformRules(rawValue, mapping.getTransformRules());
            result.put(mapping.getPlatformField(), transformedValue);
        }

        return result;
    }

    /**
     * 执行转换规则链
     */
    private String applyTransformRules(String value, List<TransformRule> rules) {
        if (rules == null || rules.isEmpty()) {
            return value;
        }

        String current = value;
        for (TransformRule rule : rules) {
            current = applyRule(current, rule);
        }
        return current;
    }

    private String applyRule(String value, TransformRule rule) {
        switch (rule.getRuleType()) {
            case "FORMAT":
                return applyFormatRule(value, rule);
            case "DICT":
                return applyDictRule(value, rule);
            case "EXPRESSION":
                return applyExpressionRule(value, rule);
            default:
                return value;
        }
    }

    private String applyFormatRule(String value, TransformRule rule) {
        // 日期格式转换：yyyyMMdd → yyyy-MM-dd
        try {
            java.time.format.DateTimeFormatter sourceFormatter =
                    java.time.format.DateTimeFormatter.ofPattern(rule.getSourcePattern());
            java.time.format.DateTimeFormatter targetFormatter =
                    java.time.format.DateTimeFormatter.ofPattern(rule.getTargetPattern());
            java.time.LocalDate date = java.time.LocalDate.parse(value, sourceFormatter);
            return date.format(targetFormatter);
        } catch (Exception e) {
            return value; // 转换失败返回原值
        }
    }

    private String applyDictRule(String value, TransformRule rule) {
        Map<String, String> dict = rule.getDictMapping();
        return dict.getOrDefault(value, value);
    }

    private String applyExpressionRule(String value, TransformRule rule) {
        // 简单表达式求值（可扩展为 SpEL 或 Aviator）
        return value;
    }
}
```

### 3.4 转换规则汇总

| 转换类型 | 示例 | 说明 |
|---------|------|------|
| **字段名映射** | `PATIENT_ID` → `SYXH` | 医院字段名 → 平台标准字段名 |
| **日期格式转换** | `2024-01-15 08:30:00` → `2024-01-15` | FORMAT 规则 |
| **字典映射** | `1` → `男`, `2` → `女` | DICT 规则 |
| **默认值填充** | 医院未提供 `KSDM` → 填 `"UNKNOWN"` | 配置的 defaultValue |
| **表达式计算** | 年龄 = 当前年份 - 出生年份 | EXPRESSION 规则 |

---

## 4. 错误处理集成机制

### 4.1 异常层次结构

```
RuntimeException
    └── DataProviderException (新增基类)
            ├── ConnectionTimeoutException    → 可重试，自动重试3次
            ├── AuthenticationException       → 不可重试，告警通知
            ├── PatientNotFoundException      → 不可重试，降级到现有策略
            ├── TableNotFoundException        → 不可重试，配置错误告警
            ├── FieldMappingException         → 不可重试，记录原始数据
            └── ConfigurationException        → 不可重试，启动时即报错
```

### 4.2 PatientServiceImpl 中的错误处理流程

```java
private CaseCoding tryGetFromHospitalProvider(String syxh) {
    try {
        // ... 正常流程 ...
        return caseCoding;

    } catch (ConnectionTimeoutException e) {
        // 连接超时：记录告警，降级到现有策略
        logger.error("医院数据源连接超时，syxh={}, hospitalCode={}, 已重试{}次",
                syxh, e.getHospitalCode(), e.getRetryCount());
        alertService.sendAlert("医院数据源连接超时", e.getHospitalCode());
        return null;

    } catch (AuthenticationException e) {
        // 认证失败：记录严重告警，降级
        logger.error("医院数据源认证失败，hospitalCode={}", e.getHospitalCode());
        alertService.sendCriticalAlert("医院数据源认证失败", e.getHospitalCode());
        return null;

    } catch (PatientNotFoundException e) {
        // 患者不存在：正常情况，降级
        logger.debug("医院 {} 未找到 syxh={} 的患者", e.getHospitalCode(), syxh);
        return null;

    } catch (TableNotFoundException | FieldMappingException e) {
        // 配置错误：记录告警，降级
        logger.error("医院数据源配置错误，hospitalCode={}, detail={}",
                e.getHospitalCode(), e.getMessage());
        alertService.sendAlert("医院数据源配置错误", e.getHospitalCode());
        return null;

    } catch (DataProviderException e) {
        // 其他已知异常
        logger.error("医院数据提供者异常，syxh={}, errorCode={}, retryable={}",
                syxh, e.getErrorCode(), e.isRetryable());
        return null;

    } catch (Exception e) {
        // 未知异常：记录详细日志，降级
        logger.error("医院数据提供者未知异常，syxh={}", syxh, e);
        return null;
    }
}
```

### 4.3 降级策略矩阵

| 异常类型 | 降级行为 | 告警级别 | 是否影响现有功能 |
|---------|---------|---------|----------------|
| `ConnectionTimeoutException` | 降级到现有策略 | WARN | 否 |
| `AuthenticationException` | 降级到现有策略 | CRITICAL | 否 |
| `PatientNotFoundException` | 降级到现有策略 | DEBUG | 否 |
| `TableNotFoundException` | 降级到现有策略 | ERROR | 否 |
| `FieldMappingException` | 降级到现有策略 | ERROR | 否 |
| `ConfigurationException` | 启动失败 | CRITICAL | 是（仅当 enabled=true 时） |
| 未知 `RuntimeException` | 降级到现有策略 | ERROR | 否 |

### 4.4 全局异常处理器集成

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理医院数据提供者异常
     * 返回统一错误响应，不暴露内部细节
     */
    @ExceptionHandler(DataProviderException.class)
    public ResponseEntity<Result<Void>> handleDataProviderException(DataProviderException e) {
        logger.error("数据提供者异常: errorCode={}, hospitalCode={}", e.getErrorCode(), e.getHospitalCode());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error("数据服务暂时不可用，请稍后重试"));
    }
}
```

---

## 5. 集成测试策略

### 5.1 测试层次

```
┌─────────────────────────────────────────────┐
│               E2E 端到端测试                  │
│   (完整链路：Controller → Provider → DB)      │
├─────────────────────────────────────────────┤
│            集成测试 (Spring Boot Test)         │
│   (Provider + Manager + Converter 协作)       │
├─────────────────────────────────────────────┤
│              单元测试 (JUnit 5 + Mockito)      │
│   (每个组件独立测试)                           │
└─────────────────────────────────────────────┘
```

### 5.2 单元测试用例

| 测试对象 | 测试用例 | 验证点 |
|---------|---------|--------|
| `RawDataToEntityConverter` | 完整 RawPatientData → 各实体列表 | 字段一一对应、空列表处理 |
| `RawDataToEntityConverter` | 空 RawPatientData | 返回空列表，不抛 NPE |
| `RawDataToEntityConverter` | 部分字段缺失 | 缺失字段为 null，不抛异常 |
| `FieldMappingEngine` | 正常映射（含 FORMAT 规则） | 字段名转换、日期格式转换 |
| `FieldMappingEngine` | 字典映射（DICT 规则） | `1`→`男`、未知值保持原值 |
| `FieldMappingEngine` | 必填字段缺失 + 有默认值 | 使用默认值 |
| `FieldMappingEngine` | 必填字段缺失 + 无默认值 | 值为 null |
| `HospitalDataProviderManager` | 单医院初始化 | Provider 就绪 |
| `HospitalDataProviderManager` | 多医院初始化 | 所有 Provider 独立就绪 |
| `HospitalDataProviderManager` | 某医院初始化失败 | 不影响其他医院 |
| `HospitalDataProviderManager.resolveHospitalCode` | 前缀匹配 | 正确返回医院编码 |
| `HospitalDataProviderManager.resolveHospitalCode` | 无匹配 | 返回 null |

### 5.3 集成测试用例

| 测试场景 | 前置条件 | 验证点 |
|---------|---------|--------|
| **新体系启用 + 医院匹配成功** | `enabled=true`，配置医院A | `PatientServiceImpl` 走新体系，返回正确 CaseCoding |
| **新体系启用 + 医院未匹配** | `enabled=true`，syxh 无前缀 | 降级到现有策略，功能正常 |
| **新体系启用 + Provider 异常** | `enabled=true`，模拟连接超时 | 降级到现有策略，告警触发 |
| **新体系未启用** | `enabled=false` | 完全走现有策略，行为不变 |
| **新体系 + 现有策略共存** | `enabled=true`，部分 syxh 走新体系 | 两种体系互不干扰 |
| **配置热更新** | 运行时修改医院配置 | Provider 重新初始化（需实现 refresh 机制） |

### 5.4 回归测试检查点

| 检查点 | 验证内容 |
|--------|---------|
| `PatientController.getPatientBySyxh` | 返回格式不变（`Result<CaseCoding>`） |
| `PatientController.searchPatientsByParams` | 分页搜索功能正常 |
| `PatientController.getAllPatients` | 全量查询功能正常 |
| `PatientController.setQuerySource` | 数据源切换功能正常 |
| `MedicalRecordController.getMedicalRecords` | 日期范围查询功能正常 |
| `CaseCoding` 字段完整性 | 所有字段值正确，无遗漏 |
| 敏感信息过滤 | `filterSensitiveInfo` 仍生效 |

### 5.5 测试数据准备

```java
@SpringBootTest
class PatientServiceIntegrationTest {

    @Autowired
    private IPatientService patientService;

    /**
     * 准备测试用的医院配置
     */
    @BeforeEach
    void setUp() {
        // 使用 H2 内存数据库模拟医院数据源
        // 配置字段映射：T_PATIENT_INFO.PATIENT_ID → PATIENTS.SYXH
    }

    @Test
    void shouldGetPatientFromHospitalProviderWhenEnabled() {
        // given: 新体系启用，syxh 前缀匹配医院A
        // when: 调用 getPatientBySyxh("A-202401150001")
        // then: 返回正确的 CaseCoding，字段值来自医院A数据库
    }

    @Test
    void shouldFallbackToExistingStrategyWhenHospitalNotMatched() {
        // given: 新体系启用，syxh 无前缀匹配
        // when: 调用 getPatientBySyxh("202401150001")
        // then: 降级到现有策略，返回正确结果
    }

    @Test
    void shouldFallbackToExistingStrategyWhenProviderThrowsException() {
        // given: 新体系启用，模拟 Provider 抛出 ConnectionTimeoutException
        // when: 调用 getPatientBySyxh("A-202401150001")
        // then: 降级到现有策略，告警触发，返回正确结果
    }

    @Test
    void shouldUseExistingStrategyWhenNewSystemDisabled() {
        // given: enabled=false
        // when: 调用 getPatientBySyxh("A-202401150001")
        // then: 走现有策略，行为与集成前完全一致
    }
}
```

---

## 6. 性能优化建议

### 6.1 连接池管理

```yaml
# 每家医院独立连接池配置
hospital:
  data:
    provider:
      pool:
        # 每医院最大连接数
        max-connections-per-hospital: 10
        # 连接最大空闲时间（秒）
        max-idle-time: 300
        # 连接获取超时（毫秒）
        connection-acquisition-timeout: 5000
```

```java
@Component
public class HospitalConnectionPoolManager {

    /** 医院编码 → HikariCP 连接池 */
    private final Map<String, HikariDataSource> poolMap = new ConcurrentHashMap<>();

    public HikariDataSource getOrCreatePool(HospitalDataSourceConfig config) {
        return poolMap.computeIfAbsent(config.getHospitalCode(), code -> {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(config.getJdbcUrl());
            hikariConfig.setUsername(config.getUsername());
            hikariConfig.setPassword(config.getPassword());
            hikariConfig.setDriverClassName(config.getDriverClassName());
            hikariConfig.setMaximumPoolSize(10);
            hikariConfig.setMinimumIdle(2);
            hikariConfig.setConnectionTimeout(5000);
            hikariConfig.setIdleTimeout(300000);
            hikariConfig.setMaxLifetime(600000);
            return new HikariDataSource(hikariConfig);
        });
    }
}
```

### 6.2 批量查询优化

```java
@Override
public List<RawPatientData> extractBatchPatientData(List<String> syxhList)
        throws DataProviderException {
    if (syxhList == null || syxhList.isEmpty()) {
        return Collections.emptyList();
    }

    // 分批处理：每批最多 50 个 syxh
    List<List<String>> batches = Lists.partition(syxhList, 50);
    List<RawPatientData> allResults = new ArrayList<>();

    for (List<String> batch : batches) {
        // 1. 批量查询患者基本信息（IN 查询）
        List<Map<String, String>> patientRows = batchQueryPatients(batch);

        // 2. 批量查询所有子表数据
        Map<String, List<Map<String, String>>> diagnosisMap = batchQueryDiagnoses(batch);
        Map<String, List<Map<String, String>>> procedureMap = batchQueryProcedures(batch);
        // ... 其他子表

        // 3. 组装 RawPatientData
        for (String syxh : batch) {
            RawPatientData data = new RawPatientData();
            data.setSyxh(syxh);
            data.setPatientInfo(findPatientRow(patientRows, syxh));
            data.setDiagnosisList(diagnosisMap.getOrDefault(syxh, Collections.emptyList()));
            data.setProceduresList(procedureMap.getOrDefault(syxh, Collections.emptyList()));
            // ...
            allResults.add(data);
        }
    }

    return allResults;
}
```

### 6.3 缓存策略

| 缓存对象 | 缓存策略 | TTL | 说明 |
|---------|---------|-----|------|
| `HospitalDataSourceConfig` | 本地缓存 | 永久（重启更新） | 配置变更频率极低 |
| `TableInfo` / `FieldInfo` | 本地缓存 | 1小时 | 表结构变更频率低 |
| `ConnectionTestResult` | 不缓存 | - | 每次实时检测 |
| `RawPatientData` | 可选 Redis | 5分钟 | 减少重复查询，需考虑数据一致性 |

### 6.4 并行提取优化

```java
/**
 * 并行提取患者全量数据（10张表并行查询）
 */
private RawPatientData extractPatientDataParallel(String syxh,
                                                    TableMappingConfig[] tableConfigs) {
    ExecutorService executor = Executors.newFixedThreadPool(
            Math.min(tableConfigs.length, 10)
    );

    try {
        // 10张表并行查询
        List<CompletableFuture<RawTableData>> futures = Arrays.stream(tableConfigs)
                .map(config -> CompletableFuture.supplyAsync(
                        () -> extractSingleTable(syxh, config), executor))
                .collect(Collectors.toList());

        // 等待全部完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // 组装结果
        RawPatientData result = new RawPatientData();
        result.setSyxh(syxh);
        for (CompletableFuture<RawTableData> future : futures) {
            RawTableData tableData = future.get();
            assignToContainer(result, tableData);
        }
        return result;

    } finally {
        executor.shutdown();
    }
}
```

### 6.5 性能监控指标

| 指标 | 说明 | 告警阈值 |
|------|------|---------|
| `provider_extract_duration_ms` | 单次提取耗时 | > 5000ms |
| `provider_connection_pool_active` | 活跃连接数 | > 80% 池大小 |
| `provider_error_rate` | 错误率 | > 5% |
| `provider_fallback_rate` | 降级率（降级到现有策略的比例） | > 10% |
| `field_mapping_duration_ms` | 字段映射耗时 | > 1000ms |

### 6.6 启动优化

```java
@PostConstruct
public void init() {
    if (!hospitalConfig.isEnabled()) {
        return; // 未启用时零开销
    }

    List<HospitalDataSourceConfig> configs = hospitalConfig.getHospitals();
    if (configs.isEmpty()) {
        return;
    }

    // 并行初始化所有医院 Provider
    ExecutorService initExecutor = Executors.newFixedThreadPool(
            Math.min(configs.size(), 5)
    );

    List<CompletableFuture<Void>> futures = configs.stream()
            .map(config -> CompletableFuture.runAsync(() -> {
                try {
                    IHospitalDataProvider provider = createProvider(config);
                    provider.initialize(config);
                    providerMap.put(config.getHospitalCode(), provider);
                    logger.info("医院 {} 初始化成功", config.getHospitalCode());
                } catch (Exception e) {
                    logger.error("医院 {} 初始化失败", config.getHospitalCode(), e);
                }
            }, initExecutor))
            .collect(Collectors.toList());

    // 等待所有初始化完成（最长等待30秒）
    try {
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .get(30, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
        logger.error("医院 Provider 初始化超时");
    } finally {
        initExecutor.shutdownNow();
    }
}
```

---

## 7. 实施步骤

### 7.1 分阶段实施计划

```
第一阶段：基础设施（1-2天）
├── 创建 platform 包结构
├── 实现数据模型类（HospitalDataSourceConfig 等）
├── 实现异常体系（DataProviderException 等）
└── 添加 application.yml 配置段

第二阶段：核心组件（2-3天）
├── 实现 IHospitalDataProvider 接口
├── 实现 JdbcDataProvider
├── 实现 FieldMappingEngine
├── 实现 RawDataToEntityConverter
└── 实现 HospitalDataProviderManager

第三阶段：集成改造（1-2天）
├── 改造 PatientServiceImpl（新增分支）
├── 添加配置开关
├── 添加降级逻辑
└── 添加全局异常处理

第四阶段：测试验证（2-3天）
├── 单元测试
├── 集成测试
├── 回归测试
└── 性能测试

第五阶段：上线观察（1周）
├── 灰度发布（先启用1家医院）
├── 监控指标观察
├── 逐步接入更多医院
└── 性能调优
```

### 7.2 风险控制

| 风险 | 控制措施 |
|------|---------|
| 新体系异常影响现有功能 | `enabled=false` 默认关闭，异常全部降级 |
| 字段映射错误导致数据错乱 | 严格校验 + 数据对比 + 灰度验证 |
| 多医院连接池耗尽资源 | 每医院独立连接池 + 最大连接数限制 |
| 配置错误导致启动失败 | `required=false` 依赖注入 + 启动时配置校验 |

---

## 8. 附录

### 8.1 新增文件清单

```
src/main/java/com/medical/record/platform/
├── config/
│   └── HospitalDataProviderConfig.java          # 配置类
├── exception/
│   ├── DataProviderException.java               # 异常基类
│   ├── ConnectionTimeoutException.java
│   ├── AuthenticationException.java
│   ├── PatientNotFoundException.java
│   ├── TableNotFoundException.java
│   ├── FieldMappingException.java
│   └── ConfigurationException.java
├── model/
│   ├── HospitalDataSourceConfig.java
│   ├── TableMappingConfig.java
│   ├── FieldMappingConfig.java
│   ├── TransformRule.java
│   ├── RawPatientData.java
│   ├── RawTableData.java
│   ├── DataTableType.java
│   ├── ConnectionTestResult.java
│   ├── ValidationReport.java
│   ├── ProviderStatistics.java
│   ├── TableInfo.java
│   └── FieldInfo.java
├── provider/
│   ├── IHospitalDataProvider.java               # 核心接口
│   ├── HospitalDataProviderManager.java         # 管理器
│   └── impl/
│       ├── JdbcDataProvider.java
│       ├── ApiDataProvider.java
│       └── FileDataProvider.java
├── mapping/
│   └── FieldMappingEngine.java                  # 字段映射引擎
├── converter/
│   └── RawDataToEntityConverter.java            # 桥接转换器
└── validation/
    └── DataQualityValidator.java                # 数据校验器
```

### 8.2 修改文件清单

| 文件 | 改动类型 | 改动说明 |
|------|---------|---------|
| `PatientServiceImpl.java` | 修改 | 新增 `tryGetFromHospitalProvider` 分支 |
| `application.yml` | 修改 | 新增 `hospital.data.provider` 配置段 |
| `GlobalExceptionHandler.java` | 修改 | 新增 `DataProviderException` 处理 |

### 8.3 配置开关对照表

| 配置项 | 默认值 | 说明 |
|--------|-------|------|
| `hospital.data.provider.enabled` | `false` | 总开关，控制是否启用新体系 |
| `hospital.data.provider.default-provider` | `database` | 降级时使用的默认策略 |
| `hospital.data.provider.strict-validation` | `false` | 是否启用严格校验模式 |
| `hospital.data.provider.hospitals[].code` | - | 医院唯一编码 |
| `hospital.data.provider.hospitals[].provider-type` | - | 接入方式：jdbc/rest_api/file |