# MedicalRecordDataContainer 复用评估分析

## 文档信息

| 项目 | 内容 |
|-----|------|
| 文档名称 | MedicalRecordDataContainer 复用 vs RawPatientData 新建方案对比评估 |
| 版本 | V1.0 |
| 创建日期 | 2026-05-13 |
| 评估范围 | IHospitalDataProvider 集成方案中数据容器的选型决策 |
| 状态 | 待决策 |

---

## 1. 评估背景

### 1.1 问题起源

当前集成方案中，`IHospitalDataProvider` 的数据提取方法返回 `RawPatientData`（基于 `Map<String, String>` 的原始数据容器），再通过新增的 `RawDataToEntityConverter` 桥接层转换为现有实体体系。有观点认为，可以直接让 Provider 返回现有的 `MedicalRecordDataContainer`（强类型实体容器），从而消除 `RawPatientData` 和 `RawDataToEntityConverter` 两个组件。

### 1.2 下游处理链的关键约束

从 [DatabasePatientDataSourceStrategy.java:L98-99](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/src/main/java/com/medical/record/service/source/DatabasePatientDataSourceStrategy.java#L98-L99) 可以看到，后续处理链的最终消费端是：

```java
caseCodingProcessor.processCaseItem(caseCoding, dictionaries);
```

其中 `dictionaries` 是 `DataDictionaryBuilder.DictionaryContainer`，它内部持有的是**强类型 Map**：

| 字典字段 | 类型 |
|---------|------|
| `diagCodeDict` | `Map<String, List<MainCode>>` |
| `procedureDict` | `Map<String, List<Procedures>>` |
| `emrRecordDict` | `Map<String, List<EmrRecord>>` |
| `medicalOrderDict` | `Map<String, List<TempMedicalOrders>>` |
| `risResultDict` | `Map<String, List<RisResults>>` |
| `pathologyResultDict` | `Map<String, List<RisResults>>` |
| `examResultDict` | `Map<String, List<ExamResult>>` |
| `uncategorizedSurgeriesDict` | `Map<String, List<UncategorizedSurgeries>>` |
| `ecgResultDict` | `Map<String, List<EcgResult>>` |

而 `CaseCodingProcessor.processCaseItem()` 内部通过 `ProcessorContext` 将这些字典分发给各子处理器（如 `DiagnosisDataProcessor`、`ProcedureDataProcessor`），子处理器内部做强制类型转换：

```java
// DiagnosisDataProcessor.java
Map<String, List<MainCode>> diagCodeDict = (Map<String, List<MainCode>>) dataMap;
```

**结论：无论哪种方案，最终都必须产出强类型实体列表，才能对接 `DataDictionaryBuilder` → `CaseCodingProcessor` 这条处理链。**

### 1.3 两种方案对比

```
方案A（当前设计）：RawPatientData + RawDataToEntityConverter
─────────────────────────────────────────────────────────
Provider.extractPatientData()
    │
    ▼
RawPatientData (Map<String, String>)
    │
    ▼  RawDataToEntityConverter（新增）
    │   Map<String, String> → Patients, MainCode, Procedures, ...
    │
    ▼
实体列表 → DataDictionaryBuilder → DictionaryContainer
    │
    ▼
CaseCodingProcessor.processCaseItem(caseCoding, dictionaries)


方案B（直接复用）：MedicalRecordDataContainer
──────────────────────────────────────────
Provider.extractPatientData()
    │
    ▼
MedicalRecordDataContainer (List<MainCode>, List<Procedures>, ...)
    │
    ▼
实体列表 → DataDictionaryBuilder → DictionaryContainer
    │
    ▼
CaseCodingProcessor.processCaseItem(caseCoding, dictionaries)
```

---

## 2. 方案B：直接复用 MedicalRecordDataContainer

### 2.1 改造后的 IHospitalDataProvider 接口

```java
public interface IHospitalDataProvider {

    /**
     * 提取单个患者的全部医疗数据
     *
     * @return MedicalRecordDataContainer（包含已构造好的实体列表）
     */
    MedicalRecordDataContainer extractPatientData(String syxh) throws DataProviderException;

    /**
     * 提取患者基本信息
     *
     * @return Patients 实体
     */
    Patients extractPatientInfo(String syxh) throws DataProviderException;

    // ... 其他方法保持不变
}
```

### 2.2 改造后的 PatientServiceImpl 集成代码

```java
private CaseCoding tryGetFromHospitalProvider(String syxh) {
    try {
        IHospitalDataProvider provider = hospitalProviderManager.getProvider(hospitalCode);
        if (provider == null || !provider.isReady()) {
            return null;
        }

        // 1. 提取患者基本信息
        Patients patient = provider.extractPatientInfo(syxh);
        if (patient == null) {
            return null;
        }

        // 2. 提取全部医疗数据（直接得到 MedicalRecordDataContainer）
        MedicalRecordDataContainer dataContainer = provider.extractPatientData(syxh);

        // 3. 构建 CaseCoding（复用现有逻辑，与 DatabasePatientDataSourceStrategy 完全一致）
        CaseCoding caseCoding = patientDataConverter.convertPatientToCaseCoding(patient);

        // 4. 构建数据字典（直接使用 dataContainer 的实体列表）
        DataDictionaryBuilder.DictionaryContainer dictionaries =
                dataDictionaryBuilder.buildAllDictionaries(
                        dataContainer.getEmrRecordsList(),
                        dataContainer.getDiagnosisList(),
                        dataContainer.getProceduresList(),
                        dataContainer.getMedicalOrdersList(),
                        dataContainer.getRisReportsList(),
                        dataContainer.getPathologyReportsList(),
                        dataContainer.getExamResultsList(),
                        dataContainer.getUncategorizedSurgeriesList(),
                        dataContainer.getEcgResultsList());

        // 5. 处理 CaseCoding（与 DatabasePatientDataSourceStrategy:L98-99 完全一致）
        caseCodingProcessor.processCaseItem(caseCoding, dictionaries);

        return caseCoding;

    } catch (DataProviderException e) {
        logger.error("医院数据提供者提取失败", e);
        return null;
    }
}
```

### 2.3 方案B的优势

| 优势 | 详细说明 |
|------|---------|
| **消除桥接层** | 不再需要 `RawPatientData` 和 `RawDataToEntityConverter`，减少 2 个类 |
| **代码一致性** | `PatientServiceImpl` 中新分支的代码与 [DatabasePatientDataSourceStrategy:L68-L99](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/src/main/java/com/medical/record/service/source/DatabasePatientDataSourceStrategy.java#L68-L99) 几乎完全相同，降低理解成本 |
| **零转换损耗** | 数据从 Provider 到 `CaseCodingProcessor` 全程无 `Map→Entity` 二次转换，性能更优 |
| **类型安全** | `MedicalRecordDataContainer` 是强类型容器，编译期即可发现字段不匹配问题 |
| **复用现有组件** | `DataDictionaryBuilder`、`CaseCodingProcessor`、`PatientDataConverter` 全部直接复用，无需适配 |
| **减少测试点** | 不需要单独测试 `RawDataToEntityConverter` 的 9 种实体映射逻辑 |

### 2.4 方案B的风险

| 风险 | 严重程度 | 详细说明 |
|------|---------|---------|
| **Provider 职责过重** | 中 | Provider 需要同时完成：①连接医院数据源 ②字段名映射 ③类型转换 ④实体构造。四项职责耦合在一个类中 |
| **实体构造逻辑重复** | 高 | `JdbcDataProvider`、`ApiDataProvider`、`FileDataProvider` 三个实现类都需要各自实现「Map→Entity」的转换逻辑，造成代码重复 |
| **Provider 与 Entity 强耦合** | 中 | Provider 层（`com.medical.record.platform.provider`）直接依赖 Entity 层（`com.medical.record.entity`），违反分层架构原则 |
| **Entity 变更影响面大** | 中 | 当 `Patients`、`MainCode` 等实体类新增字段时，所有 Provider 实现类都需要同步修改 |
| **REST API Provider 适配困难** | 中 | REST API 返回的是 JSON，天然是 `Map<String, Object>` 结构，强制转换为实体需要额外反序列化逻辑 |
| **MedicalRecordDataContainer 缺少 Patients** | 低 | 当前 `MedicalRecordDataContainer` 不包含 `Patients` 字段，需要额外方法 `extractPatientInfo()` 单独获取 |

### 2.5 方案B中 Provider 的实现示例（展示重复问题）

```java
// JdbcDataProvider.java —— 需要实现实体构造逻辑
@Component
public class JdbcDataProvider implements IHospitalDataProvider {

    @Override
    public MedicalRecordDataContainer extractPatientData(String syxh) {
        MedicalRecordDataContainer container = new MedicalRecordDataContainer();

        // 查询诊断 → 字段映射 → 构造 MainCode 实体
        List<Map<String, String>> rawDiagRows = queryTable(syxh, "DIAGNOSIS");
        List<MainCode> diagnoses = rawDiagRows.stream()
                .map(row -> {
                    MainCode code = new MainCode();
                    code.setSyxh(row.get("SYXH"));
                    code.setCode(row.get("DIAGNOSIS_CODE"));
                    code.setName(row.get("DIAGNOSIS_NAME"));
                    code.setFlag(row.get("DIAGNOSIS_FLAG"));
                    code.setOrd(Integer.parseInt(row.getOrDefault("ORD", "0")));
                    return code;
                })
                .collect(Collectors.toList());
        container.setDiagnosisList(diagnoses);

        // 查询手术 → 字段映射 → 构造 Procedures 实体
        // ... 重复类似的模式 ...

        // 查询电子病历 → 字段映射 → 构造 EmrRecord 实体
        // ... 重复类似的模式 ...

        // ... 共 9 张表，每张表都需要重复「查询→映射→构造实体」三步 ...
        return container;
    }
}

// ApiDataProvider.java —— 同样需要实现实体构造逻辑（重复！）
@Component
public class ApiDataProvider implements IHospitalDataProvider {

    @Override
    public MedicalRecordDataContainer extractPatientData(String syxh) {
        // 调用 REST API 获取 JSON
        JsonNode response = callApi(syxh);

        MedicalRecordDataContainer container = new MedicalRecordDataContainer();

        // 解析诊断 JSON → 字段映射 → 构造 MainCode 实体（与 JdbcDataProvider 逻辑重复！）
        List<MainCode> diagnoses = parseJsonArray(response, "diagnoses").stream()
                .map(node -> {
                    MainCode code = new MainCode();
                    code.setSyxh(node.get("SYXH").asText());
                    code.setCode(node.get("DIAGNOSIS_CODE").asText());
                    code.setName(node.get("DIAGNOSIS_NAME").asText());
                    // ... 与 JdbcDataProvider 完全相同的实体构造逻辑 ...
                    return code;
                })
                .collect(Collectors.toList());
        container.setDiagnosisList(diagnoses);

        // ... 其余 8 张表的实体构造逻辑再次重复 ...
        return container;
    }
}
```

---

## 3. 方案A：RawPatientData + RawDataToEntityConverter（当前设计）

### 3.1 方案A的优势

| 优势 | 详细说明 |
|------|---------|
| **职责单一** | Provider 只负责「连接 + 提取 + 字段名映射」，实体构造由 `RawDataToEntityConverter` 统一完成 |
| **消除重复** | 实体构造逻辑集中在 `RawDataToEntityConverter` 一处，JDBC/API/File 三种 Provider 共享 |
| **分层清晰** | Provider 层不依赖 Entity 层，只依赖 `RawPatientData`（纯数据模型），符合分层架构 |
| **易于测试** | 字段映射和实体构造可独立单元测试，Provider 只需测试到 `RawPatientData` 产出 |
| **扩展友好** | 新增 Provider 类型（如 Kafka Provider）只需实现数据提取，实体构造自动复用 |
| **中间格式可复用** | `RawPatientData` 可作为数据校验、数据导出、数据对比等场景的统一中间格式 |

### 3.2 方案A的劣势

| 劣势 | 详细说明 |
|------|---------|
| **多一层转换** | 数据流经 `Map<String, String>` → `Entity` 的中间态，增加一次全量数据遍历 |
| **代码量更多** | 需要额外维护 `RawPatientData`、`RawDataToEntityConverter` 两个类（约 200 行） |
| **类型不安全** | `RawPatientData` 内部是 `Map<String, String>`，字段名拼写错误只能在运行时发现 |
| **与现有模式不一致** | `DatabasePatientDataSourceStrategy` 直接产出实体，新体系却多一层中间格式 |

### 3.3 性能分析

```
方案A 数据流：
  医院DB → JDBC查询(1次网络IO) → Map<String,String>(内存) → Entity(内存遍历1次) → Dictionary(内存遍历1次)
  总内存遍历次数：2次（Map→Entity + Entity→Dictionary）

方案B 数据流：
  医院DB → JDBC查询(1次网络IO) → Entity(内存) → Dictionary(内存遍历1次)
  总内存遍历次数：1次（Entity→Dictionary）
```

对于单患者数据（通常 < 1000 条记录），一次额外的内存遍历开销在微秒级别，**性能差异可忽略不计**。批量场景下差异才会显现。

---

## 4. 关键维度对比

| 维度 | 方案A（RawPatientData） | 方案B（MedicalRecordDataContainer） | 胜出 |
|------|------------------------|----------------------------------|------|
| **代码量** | 多 ~200 行（RawPatientData + Converter） | 少 ~200 行 | B |
| **Provider 代码重复** | 无重复（Converter 统一处理） | 3 个 Provider 各重复实体构造逻辑 | A |
| **分层架构** | Provider 不依赖 Entity | Provider 强依赖 Entity | A |
| **新增 Provider 成本** | 低（只需实现数据提取） | 高（需重复实现实体构造） | A |
| **与现有代码一致性** | 不一致（多一层中间格式） | 一致（与 DatabasePatientDS 模式相同） | B |
| **类型安全** | 弱（Map<String, String>） | 强（编译期类型检查） | B |
| **性能** | 多一次内存遍历（微秒级） | 少一次内存遍历 | B |
| **可测试性** | 高（映射和构造可独立测试） | 中（Provider 测试需覆盖实体构造） | A |
| **字段映射引擎独立性** | 高（引擎可独立使用） | 低（引擎嵌入 Provider 内部） | A |

---

## 5. 推荐方案：折中设计

### 5.1 核心思路

保留方案A的**分层优势**（Provider 不构造实体），同时吸收方案B的**代码一致性优势**（让上层调用代码与现有模式一致）。

具体做法：**保留 `RawPatientData` 作为 Provider 的返回类型，但将 `RawDataToEntityConverter` 的职责上移到 `PatientServiceImpl` 中，使其产出 `MedicalRecordDataContainer`**，从而让后续处理链与 [DatabasePatientDataSourceStrategy:L68-L99](file:///Users/dingsx/Documents/outdoc/05人工智能/江西省人民/04技术设计/02dataproject/medical-record-java/src/main/java/com/medical/record/service/source/DatabasePatientDataSourceStrategy.java#L68-L99) 完全一致。

### 5.2 折中方案架构

```
Provider.extractPatientData()
    │
    ▼
RawPatientData (Map<String, String>)  ← Provider 只负责到这里
    │
    ▼  RawDataToEntityConverter.toMedicalRecordDataContainer()
    │   一次性将 RawPatientData 转换为 MedicalRecordDataContainer
    │
    ▼
MedicalRecordDataContainer (List<MainCode>, List<Procedures>, ...)
    │
    ▼  ← 从这里开始，与 DatabasePatientDataSourceStrategy 完全一致
    │
DataDictionaryBuilder.buildAllDictionaries(...)
    │
    ▼
CaseCodingProcessor.processCaseItem(caseCoding, dictionaries)
```

### 5.3 关键改造：RawDataToEntityConverter 增加容器方法

```java
@Component
public class RawDataToEntityConverter {

    /**
     * 将 RawPatientData 一次性转换为 MedicalRecordDataContainer
     *
     * <p>这是推荐的外部调用入口。转换后即可无缝对接现有的
     * DataDictionaryBuilder → CaseCodingProcessor 处理链。
     */
    public MedicalRecordDataContainer toMedicalRecordDataContainer(RawPatientData rawData) {
        MedicalRecordDataContainer container = new MedicalRecordDataContainer();

        container.setDiagnosisList(convertToDiagnoses(rawData));
        container.setProceduresList(convertToProcedures(rawData));
        container.setEmrRecordsList(convertToEmrRecords(rawData));
        container.setMedicalOrdersList(convertToMedicalOrders(rawData));
        container.setRisReportsList(convertToRisReports(rawData));
        container.setPathologyReportsList(convertToPathologyReports(rawData));
        container.setExamResultsList(convertToExamResults(rawData));
        container.setUncategorizedSurgeriesList(convertToUncategorizedSurgeries(rawData));
        container.setEcgResultsList(convertToEcgResults(rawData));

        return container;
    }

    // ... 各独立转换方法保持不变（convertToDiagnoses, convertToProcedures 等）
}
```

### 5.4 改造后的 PatientServiceImpl 集成代码

```java
private CaseCoding tryGetFromHospitalProvider(String syxh) {
    try {
        IHospitalDataProvider provider = hospitalProviderManager.getProvider(hospitalCode);
        if (provider == null || !provider.isReady()) {
            return null;
        }

        // 1. Provider 产出 RawPatientData（职责边界清晰）
        RawPatientData rawData = provider.extractPatientData(syxh);
        if (rawData == null || rawData.isEmpty()) {
            return null;
        }

        // 2. 数据校验
        ValidationReport report = provider.validateData(rawData);
        if (report.hasErrors() && hospitalConfig.isStrictValidation()) {
            return null;
        }

        // 3. 一次性转换为 MedicalRecordDataContainer
        MedicalRecordDataContainer dataContainer =
                rawDataConverter.toMedicalRecordDataContainer(rawData);

        // 4. 提取患者基本信息
        Patients patient = rawDataConverter.convertToPatient(rawData);

        // ★ 以下代码与 DatabasePatientDataSourceStrategy:L85-L99 完全一致 ★
        CaseCoding caseCoding = patientDataConverter.convertPatientToCaseCoding(patient);

        DataDictionaryBuilder.DictionaryContainer dictionaries =
                dataDictionaryBuilder.buildAllDictionaries(
                        dataContainer.getEmrRecordsList(),
                        dataContainer.getDiagnosisList(),
                        dataContainer.getProceduresList(),
                        dataContainer.getMedicalOrdersList(),
                        dataContainer.getRisReportsList(),
                        dataContainer.getPathologyReportsList(),
                        dataContainer.getExamResultsList(),
                        dataContainer.getUncategorizedSurgeriesList(),
                        dataContainer.getEcgResultsList());

        caseCodingProcessor.processCaseItem(caseCoding, dictionaries);

        return caseCoding;

    } catch (DataProviderException e) {
        logger.error("医院数据提供者提取失败", e);
        return null;
    }
}
```

### 5.5 折中方案的优势总结

| 优势 | 来源 |
|------|------|
| Provider 职责单一（只做提取+映射） | 继承方案A |
| 实体构造逻辑集中（RawDataToEntityConverter） | 继承方案A |
| 新增 Provider 成本低 | 继承方案A |
| 上层调用代码与现有模式一致 | 吸收方案B |
| 后续处理链完全复用（DataDictionaryBuilder → CaseCodingProcessor） | 吸收方案B |
| 字段映射引擎可独立使用和测试 | 继承方案A |

---

## 6. 最终建议

### 6.1 推荐：折中方案

**保留 `RawPatientData` 作为 Provider 层的返回类型**，但在 `RawDataToEntityConverter` 中增加 `toMedicalRecordDataContainer()` 方法，使上层调用代码产出的数据容器与现有 `DatabasePatientDataSourceStrategy` 完全一致。

### 6.2 不推荐：纯方案B（直接复用 MedicalRecordDataContainer）

主要原因：
1. **实体构造逻辑在三处重复**（JdbcDataProvider、ApiDataProvider、FileDataProvider），未来新增 Provider 类型时重复会继续扩大
2. **Provider 层与 Entity 层强耦合**，违反当前项目 `service/source/` → `entity/` 的分层惯例
3. **REST API / File 类型的 Provider 适配成本高**，这些数据源天然产出 `Map` 结构而非实体

### 6.3 不推荐：纯方案A（完全不涉及 MedicalRecordDataContainer）

主要原因：
1. 上层调用代码与现有 `DatabasePatientDataSourceStrategy` 模式不一致，增加理解成本
2. 需要在 `PatientServiceImpl` 中额外编写字典构建逻辑，无法直接复用现有的 9 参数 `buildAllDictionaries()` 调用

### 6.4 需要修改的文档

| 文档 | 修改内容 |
|------|---------|
| `IHOSPITAL_DATA_PROVIDER_INTEGRATION_PLAN.md` | 第 3.2 节 `RawDataToEntityConverter` 增加 `toMedicalRecordDataContainer()` 方法；第 2.2 节 `PatientServiceImpl` 集成代码更新为使用 `MedicalRecordDataContainer` 对接后续处理链 |
| `IHOSPITAL_DATA_PROVIDER_DESIGN.md` | 无需修改（`RawPatientData` 作为 Provider 返回类型的设计不变） |

---

## 7. 附录：数据流完整对比图

### 现有 DatabasePatientDataSourceStrategy 数据流

```
PatientMapper.selectPatientsByPatIdList()
    │
    ▼
Patients (Entity)
    │
    ▼  PatientDataConverter.convertPatientToCaseCoding()
CaseCoding
    │
    ▼  medicalRecordDataService.getMedicalRecordData()
MedicalRecordDataContainer (9个实体列表)
    │
    ▼  dataDictionaryBuilder.buildAllDictionaries(9个实体列表)
DictionaryContainer
    │
    ▼  caseCodingProcessor.processCaseItem(caseCoding, dictionaries)
CaseCoding (完整)
```

### 折中方案数据流

```
IHospitalDataProvider.extractPatientData()
    │  [字段映射引擎：hospitalField → platformField]
    ▼
RawPatientData (Map<String, String>)
    │
    ▼  RawDataToEntityConverter.toMedicalRecordDataContainer()
MedicalRecordDataContainer (9个实体列表)  ← 从这里开始与现有流程完全一致
    │
    ▼  dataDictionaryBuilder.buildAllDictionaries(9个实体列表)
DictionaryContainer
    │
    ▼  caseCodingProcessor.processCaseItem(caseCoding, dictionaries)
CaseCoding (完整)
```