# 医疗记录系统 - 目录组织结构说明

## 项目概述

医疗记录系统是一个基于 Spring Boot + React 的全栈医疗信息管理系统，提供患者管理、AI 诊断、病历生成等功能。

## 目录结构总览

```
medical-record-java/
├── src/                          # 后端源代码
├── medical-record-frontend/         # 前端源代码
├── docs/                          # 文档资源
├── docker/                        # Docker 配置
├── offline-package/               # 离线部署包
├── 配置文件                       # 项目配置
└── 文档文件                       # 项目文档
```

## 核心目录详解

### 1. 后端源代码 (src/)

#### 1.1 Java 源代码 (src/main/java/com/medical/record/)

```
com/medical/record/
├── aspect/                        # AOP 切面
│   └── PerformanceMonitorAspect.java    # 性能监控切面
├── client/                        # 外部 API 客户端
│   ├── PredictionRequestBuilder.java     # 预测请求构建器
│   ├── PythonApiClient.java            # Python API 客户端
│   └── RetryExecutor.java              # 重试执行器
├── common/                        # 通用类
│   ├── GlobalExceptionHandler.java       # 全局异常处理
│   ├── PageResult.java                # 分页结果
│   └── Result.java                   # 统一返回结果
├── config/                        # 配置类
│   ├── ApiVersionConfig.java          # API 版本配置
│   ├── DataSourceInfoPrinter.java      # 数据源信息打印
│   ├── MedicalRecordJsonConfig.java    # 医疗记录 JSON 配置
│   ├── MyBatisPlusConfig.java        # MyBatis Plus 配置
│   ├── OpenApiConfig.java            # OpenAPI 配置
│   ├── PatientDataSourceConfig.java    # 患者数据源配置
│   ├── PythonApiConfig.java          # Python API 配置
│   ├── ScheduleConfig.java            # 定时任务配置
│   ├── ThreadPoolConfig.java          # 线程池配置
│   ├── ThreadPoolManager.java         # 线程池管理器
│   └── WebMvcConfig.java            # Web MVC 配置
├── controller/                    # 控制器层
│   ├── v2/                            # v2 版本 API
│   │   ├── AiDiagnosisController.java        # AI 诊断控制器
│   │   ├── DataExportController.java        # 数据导出控制器
│   │   └── PatientManagementController.java  # 患者管理控制器
│   ├── CodingCompareController.java       # 编码对比控制器
│   ├── DiagnosisController.java           # 诊断控制器
│   ├── DischargeRecordController.java    # 出院记录控制器
│   ├── MedicalRecordController.java      # 医疗记录控制器
│   ├── MedicalRecordExportController.java # 医疗记录导出控制器
│   └── PatientController.java           # 患者控制器
├── convert/                      # 数据转换器
│   └── DiagnosesConverter.java         # 诊断数据转换器
├── dto/                          # 数据传输对象
│   ├── ai/                             # AI 相关 DTO
│   │   ├── AiServiceRequest.java          # AI 服务请求
│   │   └── AiServiceResponse.java       # AI 服务响应
│   ├── CaseCoding.java                  # 病例编码
│   ├── DiagnosisInfo.java               # 诊断信息
│   ├── DiagnosisRequest.java            # 诊断请求
│   ├── DiagnosisResponse.java           # 诊断响应
│   ├── DischargeRecordResponse.java     # 出院记录响应
│   ├── ExamResultStructure.java        # 检查结果结构
│   ├── MedicalRecordDataContainer.java # 医疗记录数据容器
│   ├── MedicalRecordExportResponse.java # 医疗记录导出响应
│   ├── PatientInfoResponse.java        # 患者信息响应
│   ├── PatientQueryRequest.java        # 患者查询请求
│   ├── PredictRequest.java            # 预测请求
│   ├── PredictionResponse.java         # 预测响应
│   ├── ScoredPredictionResponse.java   # 评分预测响应
│   └── SearchPatientPageRequest.java # 患者分页搜索请求
├── entity/                       # 实体类
│   ├── AiCoding.java                   # AI 编码
│   ├── BaId.java                      # BA ID
│   ├── ClinicalCoding.java             # 临床编码
│   ├── CodingCompareResult.java        # 编码对比结果
│   ├── Diagnoses.java                 # 诊断
│   ├── EmrRecord.java                # 电子病历记录
│   ├── ExamReport.java               # 检查报告
│   ├── ExamResult.java               # 检查结果
│   ├── MainCode.java                 # 主编码
│   ├── MedicalRecordPrediction.java   # 医疗记录预测
│   ├── MedicalRecordSummary.java      # 医疗记录摘要
│   ├── MedicationRecord.java         # 用药记录
│   ├── Patients.java                 # 患者
│   ├── PredictionLog.java           # 预测日志
│   ├── Procedures.java               # 手术/操作
│   ├── RisOrPathologyResult.java    # RIS 或病理结果
│   ├── RisResults.java              # RIS 结果
│   ├── TempMedicalOrders.java       # 临时医嘱
│   └── TripleCodingCompareResult.java # 三重编码对比结果
├── enums/                        # 枚举类
│   └── RecordType.java                # 记录类型枚举
├── exception/                    # 异常类
│   ├── PythonApiCallException.java      # Python API 调用异常
│   ├── PythonResponseParseException.java # Python 响应解析异常
│   └── PythonServiceException.java    # Python 服务异常
├── filter/                       # 过滤器
│   ├── impl/                           # 过滤器实现
│   │   └── DefaultRecordFilter.java     # 默认记录过滤器
│   ├── RecordFilter.java               # 记录过滤器接口
│   └── RecordFilterFactory.java        # 记录过滤器工厂
├── interceptor/                  # 拦截器
│   └── TokenAuthInterceptor.java       # Token 认证拦截器
├── mapper/                       # MyBatis Mapper 接口
│   ├── AiCodingMapper.java            # AI 编码 Mapper
│   ├── BaIdMapper.java               # BA ID Mapper
│   ├── ClinicalCodingMapper.java      # 临床编码 Mapper
│   ├── DiagnosisMapper.java           # 诊断 Mapper
│   ├── EmrRecordMapper.java          # 电子病历记录 Mapper
│   ├── ExamResultMapper.java          # 检查结果 Mapper
│   ├── MedicalOrderMapper.java        # 医嘱 Mapper
│   ├── MedicalRecordPredictionMapper.java # 医疗记录预测 Mapper
│   ├── PathologyReportMapper.java     # 病理报告 Mapper
│   ├── PatientMapper.java             # 患者 Mapper
│   ├── PredictionLogMapper.java       # 预测日志 Mapper
│   ├── ProcedureMapper.java           # 手术/操作 Mapper
│   └── RisReportMapper.java          # RIS 报告 Mapper
├── processor/                    # 数据处理器
│   ├── batch/                          # 批处理
│   │   ├── config/                        # 批处理配置
│   │   │   └── BatchThreadPoolConfig.java # 批处理线程池配置
│   │   └── BatchProcessingManager.java    # 批处理管理器
│   ├── converter/                     # 数据转换器
│   │   └── PatientDataConverter.java      # 患者数据转换器
│   ├── dictionary/                    # 数据字典
│   │   └── DataDictionaryBuilder.java     # 数据字典构建器
│   └── medical/                       # 医疗数据处理
│       ├── impl/                           # 策略实现
│       │   ├── AbstractEmrRecordStrategy.java    # 电子病历记录策略抽象类
│       │   ├── AssociateChiefWardRoundStrategy.java # 主任医师查房策略
│       │   ├── BloodTransfusionStrategy.java      # 输血策略
│       │   └── CesareanSectionStrategy.java     # 剖宫产策略
│       ├── AbstractDataProcessor.java         # 数据处理器抽象类
│       ├── DataProcessor.java                # 数据处理器接口
│       ├── DiagnosisDataProcessor.java        # 诊断数据处理器
│       ├── EmrRecordDataProcessor.java       # 电子病历记录数据处理器
│       ├── EmrRecordProcessorStrategy.java   # 电子病历记录处理器策略
│       ├── EmrRecordStrategyFactory.java     # 电子病历记录策略工厂
│       ├── ExamResultDataProcessor.java       # 检查结果数据处理器
│       ├── MedicalDataProcessorFactory.java    # 医疗数据处理器工厂
│       ├── MedicalOrderDataProcessor.java     # 医嘱数据处理器
│       ├── PathologyResultDataProcessor.java  # 病理结果数据处理器
│       ├── ProcedureDataProcessor.java       # 手术/操作数据处理器
│       ├── ProcessorContext.java             # 处理器上下文
│       ├── ProcessorType.java               # 处理器类型
│       └── RisResultDataProcessor.java      # RIS 结果数据处理器
├── service/                      # 服务层
│   ├── impl/                          # 服务实现
│   │   ├── DiagnosisServiceImpl.java         # 诊断服务实现
│   │   ├── DischargeRecordServiceImpl.java  # 出院记录服务实现
│   │   ├── MedicalRecordExportServiceImpl.java # 医疗记录导出服务实现
│   │   └── PatientServiceImpl.java         # 患者服务实现
│   ├── source/                        # 数据源策略
│   │   ├── DatabasePatientDataSourceStrategy.java  # 数据库数据源策略
│   │   ├── JsonPatientDataSourceStrategy.java      # JSON 数据源策略
│   │   ├── PatientDataSourceStrategy.java          # 患者数据源策略接口
│   │   └── PatientDataSourceStrategyManager.java   # 患者数据源策略管理器
│   ├── IDiagnosisService.java              # 诊断服务接口
│   ├── IDischargeRecordService.java       # 出院记录服务接口
│   ├── IMedicalRecordDataService.java    # 医疗记录数据服务接口
│   ├── IMedicalRecordExportService.java # 医疗记录导出服务接口
│   ├── IPatientService.java              # 患者服务接口
│   ├── IPredictionLogService.java        # 预测日志服务接口
│   └── LlmApiService.java              # LLM API 服务
└── MedicalRecordSystemApplication.java   # 主应用入口
```

#### 1.2 资源文件 (src/main/resources/)

```
resources/
├── META-INF/spring/              # Spring 自动配置
│   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
├── mapper/                      # MyBatis Mapper XML
│   ├── AiCodingMapper.xml
│   ├── BaIdMapper.xml
│   ├── ClinicalCodingMapper.xml
│   ├── DiagnosisMapper.xml
│   ├── EmrRecordMapper.xml
│   ├── ExamResultMapper.xml
│   ├── MedicalOrderMapper.xml
│   ├── MedicalRecordPredictionMapper.xml
│   ├── PathologyReportMapper.xml
│   ├── PatientMapper.xml
│   ├── PredictionLogMapper.xml
│   ├── ProcedureMapper.xml
│   └── RisReportMapper.xml
├── sql/                         # SQL 脚本
│   ├── README.md
│   ├── init_all_tables.sql
│   └── init_database.sql
├── application-dev.yml           # 开发环境配置
├── application-local.yml         # 本地环境配置
├── application-prod.yml          # 生产环境配置
├── application-test.yml          # 测试环境配置
├── application.yml              # 主配置文件
└── logback-spring.xml          # 日志配置
```

### 2. 前端源代码 (medical-record-frontend/)

```
medical-record-frontend/
├── .storybook/                   # Storybook 配置
│   ├── main.ts
│   └── preview.tsx
├── public/                      # 静态资源
│   ├── favicon.svg
│   └── icons.svg
├── src/                         # 源代码
│   ├── assets/                       # 资源文件
│   │   ├── hero.png
│   │   ├── react.svg
│   │   └── vite.svg
│   ├── components/                  # 组件
│   │   ├── admin/                      # 管理组件
│   │   │   └── DataClearButton.tsx
│   │   ├── ai-diagnosis/               # AI 诊断组件
│   │   │   ├── ConfidenceRing.tsx
│   │   │   ├── DiagnosisRecommendationList.tsx
│   │   │   ├── EvidencePanel.tsx
│   │   │   ├── PatientContextBar.tsx
│   │   │   ├── ReportingPreview.tsx
│   │   │   └── index.ts
│   │   ├── diagnosis/                  # 诊断组件
│   │   │   └── AdmissionDiagnosisCard.tsx
│   │   ├── exam/                       # 检查组件
│   │   │   └── AuxiliaryExamCard.tsx
│   │   ├── layout/                     # 布局组件
│   │   │   └── Header.tsx
│   │   ├── patient/                    # 患者组件
│   │   │   ├── AIDiagnosisPanel.tsx
│   │   │   ├── PatientCard.tsx
│   │   │   ├── PatientSearch.test.tsx
│   │   │   └── PatientSearch.tsx
│   │   ├── record/                     # 记录组件
│   │   │   ├── ClinicalInfoInput.tsx
│   │   │   ├── KeyInfoCard.tsx
│   │   │   └── RecordGenerator.tsx
│   │   └── ui/                         # UI 基础组件
│   │       ├── Button.tsx
│   │       ├── Input.tsx
│   │       ├── Select.tsx
│   │       └── Textarea.tsx
│   ├── design-system/               # 设计系统
│   │   ├── tokens/                      # 设计令牌
│   │   │   ├── Colors.stories.tsx
│   │   │   ├── colors.ts
│   │   │   ├── index.ts
│   │   │   ├── spacing.ts
│   │   │   └── typography.ts
│   │   ├── index.ts
│   │   └── theme.ts
│   ├── hooks/                       # 自定义 Hooks
│   │   ├── index.ts
│   │   ├── useAdmissionDiagnosis.ts
│   │   ├── useAuxiliaryExams.ts
│   │   ├── usePatient.test.ts
│   │   ├── usePatient.ts
│   │   └── useRecord.ts
│   ├── pages/                       # 页面
│   │   ├── AIDiagnosisPage/
│   │   │   └── index.tsx
│   │   ├── PatientManagementPage/
│   │   │   └── index.tsx
│   │   ├── RecordGeneration/
│   │   │   └── index.tsx
│   │   └── RecordGenerationPage.tsx
│   ├── services/                    # 服务
│   │   └── api/                        # API 服务
│   │       ├── client.ts
│   │       ├── dischargeRecord.ts
│   │       ├── index.ts
│   │       ├── patient.ts
│   │       └── record.ts
│   ├── store/                       # 状态管理
│   │   └── index.ts
│   ├── test/                        # 测试
│   │   └── setup.ts
│   ├── types/                       # 类型定义
│   │   ├── aiDiagnosis.ts
│   │   └── index.ts
│   ├── utils/                       # 工具函数
│   │   ├── index.ts
│   │   └── pdfExport.ts
│   ├── App.css
│   ├── App.tsx
│   ├── index.css
│   └── main.tsx
├── .eslintrc.cjs                # ESLint 配置
├── .gitignore                   # Git 忽略文件
├── .prettierignore              # Prettier 忽略文件
├── .prettierrc                 # Prettier 配置
├── DEVELOPMENT.md               # 开发指南
├── README.md                   # 项目说明
├── eslint.config.js             # ESLint 配置
├── index.html                  # HTML 入口
├── package.json                # 依赖配置
├── pnpm-lock.yaml             # 依赖锁定
├── postcss.config.js           # PostCSS 配置
├── tailwind.config.js          # Tailwind CSS 配置
├── tsconfig.json               # TypeScript 配置
├── tsconfig.node.json          # Node TypeScript 配置
├── vite.config.ts              # Vite 配置
└── vitest.config.ts            # Vitest 配置
```

### 3. 文档目录 (docs/)

```
docs/
├── CaseCoding.cs                    # 病例编码 C# 类
├── DataAccessService.cs             # 数据访问服务 C# 类
├── DataProcessingService.cs         # 数据处理服务 C# 类
├── DataUtils.cs                   # 数据工具 C# 类
├── ICD10诊断编码库.xlsx          # ICD-10 诊断编码库
├── MedicalRecordConfig.cs          # 医疗记录配置 C# 类
├── MedicalRecordQueryService.cs    # 医疗记录查询服务 C# 类
├── filter-configuration.md        # 过滤配置说明
└── optimization-report.md         # 优化报告
```

### 4. Docker 配置 (docker/)

```
docker/
├── default.conf                  # Nginx 默认配置
├── nginx.conf                   # Nginx 主配置
└── start.sh                    # 启动脚本
```

### 5. 离线部署包 (offline-package/)

```
offline-package/
└── medical-record-offline-1.0.0/
    ├── docker/                       # Docker 配置
    │   ├── default.conf
    │   ├── nginx.conf
    │   └── start.sh
    ├── DEPLOY_OFFLINE.md             # 离线部署说明
    ├── Dockerfile.offline            # 离线 Dockerfile
    ├── README.txt                   # 说明文件
    ├── deploy-offline.sh            # 离线部署脚本
    ├── docker-compose.fullstack.yml  # 全栈 Docker Compose
    ├── medical-record-offline_1.0.0.tar      # 离线包
    └── medical-record-offline_1.0.0.tar.md5 # 离线包 MD5
```

### 6. 项目根目录文件

```
medical-record-java/
├── .gitignore                      # Git 忽略文件
├── API_DOCS.md                     # API 文档
├── ARCHITECTURE.md                 # 架构文档
├── DEPLOY_OFFLINE.md               # 离线部署文档
├── Dockerfile                      # Dockerfile
├── Dockerfile.fullstack             # 全栈 Dockerfile
├── Dockerfile.offline              # 离线 Dockerfile
├── ENVIRONMENT_CONFIG_QUICK_REF.md # 环境配置快速参考
├── OPTIMIZATION_REPORT.md          # 优化报告
├── PATIENT_DATA_SOURCE_CONFIG.md   # 患者数据源配置
├── PATIENT_SEARCH_GUIDE.md        # 患者搜索指南
├── README.md                      # 项目说明
├── REFACTORING_REPORT.md          # 重构报告
├── REFACTORING_SUMMARY.md         # 重构摘要
├── REFACTORING_SUMMARY_DISCHARGE.md # 出院记录重构摘要
├── TEST_REPORT_GETAUXILIARYEXAMS.md # 获取辅助检查测试报告
├── TEST_REPORT_JSON_SOURCE.md      # JSON 数据源测试报告
├── deploy.sh                      # 部署脚本
├── docker-compose.fullstack.yml    # 全栈 Docker Compose
├── docker-compose.yml             # Docker Compose
└── pom.xml                       # Maven 配置
```

## 关键目录功能说明

### 后端核心目录

| 目录 | 功能说明 |
|------|----------|
| `src/main/java/com/medical/record/controller/` | REST API 控制器，处理 HTTP 请求 |
| `src/main/java/com/medical/record/service/` | 业务逻辑层，实现核心业务功能 |
| `src/main/java/com/medical/record/mapper/` | 数据访问层，MyBatis Mapper 接口 |
| `src/main/java/com/medical/record/entity/` | 数据库实体类 |
| `src/main/java/com/medical/record/dto/` | 数据传输对象，用于 API 交互 |
| `src/main/java/com/medical/record/processor/` | 数据处理器，处理医疗记录数据 |
| `src/main/resources/mapper/` | MyBatis SQL 映射文件 |
| `src/main/resources/sql/` | 数据库初始化脚本 |

### 前端核心目录

| 目录 | 功能说明 |
|------|----------|
| `medical-record-frontend/src/components/` | React 组件库 |
| `medical-record-frontend/src/pages/` | 页面组件 |
| `medical-record-frontend/src/services/` | API 服务层 |
| `medical-record-frontend/src/hooks/` | 自定义 React Hooks |
| `medical-record-frontend/src/types/` | TypeScript 类型定义 |
| `medical-record-frontend/src/utils/` | 工具函数 |
| `medical-record-frontend/src/design-system/` | 设计系统配置 |

### 配置目录

| 目录 | 功能说明 |
|------|----------|
| `src/main/resources/` | 后端配置文件 |
| `medical-record-frontend/` | 前端配置文件 |
| `docker/` | Docker 相关配置 |
| `docs/` | 项目文档和资源 |

## 命名规范

### 文件命名规范

- **Java 类文件**: 大驼峰命名法，如 `PatientServiceImpl.java`
- **TypeScript 文件**: 大驼峰命名法，如 `PatientSearch.tsx`
- **配置文件**: 小写加连字符，如 `application-dev.yml`
- **文档文件**: 大写加下划线，如 `API_DOCS.md`

### 目录命名规范

- **Java 包**: 小写点分隔，如 `com.medical.record.service`
- **前端目录**: 小写加连字符，如 `ai-diagnosis`
- **资源目录**: 小写，如 `mapper`, `sql`

## 开发建议

1. **后端开发**: 遵循分层架构，Controller → Service → Mapper
2. **前端开发**: 组件化开发，使用 TypeScript 类型检查
3. **代码规范**: 遵循项目现有的命名和结构规范
4. **文档维护**: 及时更新相关文档，保持文档与代码同步

## 总结

本项目的目录结构清晰，职责分明，便于团队协作和代码维护。后端采用标准的 Spring Boot 分层架构，前端采用现代化的 React + TypeScript 技术栈，整体结构符合企业级应用的最佳实践。
