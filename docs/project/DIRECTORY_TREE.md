# 医疗记录系统 - 完整目录树结构

## 目录树结构图

```
medical-record-java/
│
├── 📁 src/                                    # 后端源代码
│   ├── 📁 assembly/                           # Maven Assembly 配置
│   │   └── 📄 dependencies.xml
│   │
│   ├── 📁 main/                               # 主代码目录
│   │   ├── 📁 java/                           # Java 源代码
│   │   │   └── 📁 com/medical/record/        # 主包
│   │   │       ├── 📁 aspect/                  # AOP 切面
│   │   │       │   └── 📄 PerformanceMonitorAspect.java
│   │   │       │
│   │   │       ├── 📁 client/                  # 外部 API 客户端
│   │   │       │   ├── 📄 PredictionRequestBuilder.java
│   │   │       │   ├── 📄 PythonApiClient.java
│   │   │       │   └── 📄 RetryExecutor.java
│   │   │       │
│   │   │       ├── 📁 common/                  # 通用类
│   │   │       │   ├── 📄 GlobalExceptionHandler.java
│   │   │       │   ├── 📄 PageResult.java
│   │   │       │   └── 📄 Result.java
│   │   │       │
│   │   │       ├── 📁 config/                  # 配置类
│   │   │       │   ├── 📄 ApiVersionConfig.java
│   │   │       │   ├── 📄 DataSourceInfoPrinter.java
│   │   │       │   ├── 📄 MedicalRecordJsonConfig.java
│   │   │       │   ├── 📄 MyBatisPlusConfig.java
│   │   │       │   ├── 📄 OpenApiConfig.java
│   │   │       │   ├── 📄 PatientDataSourceConfig.java
│   │   │       │   ├── 📄 PythonApiConfig.java
│   │   │       │   ├── 📄 ScheduleConfig.java
│   │   │       │   ├── 📄 ThreadPoolConfig.java
│   │   │       │   ├── 📄 ThreadPoolManager.java
│   │   │       │   └── 📄 WebMvcConfig.java
│   │   │       │
│   │   │       ├── 📁 controller/              # 控制器层
│   │   │       │   ├── 📁 v2/                     # v2 版本 API
│   │   │       │   │   ├── 📄 AiDiagnosisController.java
│   │   │       │   │   ├── 📄 DataExportController.java
│   │   │       │   │   └── 📄 PatientManagementController.java
│   │   │       │   ├── 📄 CodingCompareController.java
│   │   │       │   ├── 📄 DiagnosisController.java
│   │   │       │   ├── 📄 DischargeRecordController.java
│   │   │       │   ├── 📄 MedicalRecordController.java
│   │   │       │   ├── 📄 MedicalRecordExportController.java
│   │   │       │   └── 📄 PatientController.java
│   │   │       │
│   │   │       ├── 📁 convert/                 # 数据转换器
│   │   │       │   └── 📄 DiagnosesConverter.java
│   │   │       │
│   │   │       ├── 📁 dto/                     # 数据传输对象
│   │   │       │   ├── 📁 ai/                        # AI 相关 DTO
│   │   │       │   │   ├── 📄 AiServiceRequest.java
│   │   │       │   │   └── 📄 AiServiceResponse.java
│   │   │       │   ├── 📄 CaseCoding.java
│   │   │       │   ├── 📄 DiagnosisInfo.java
│   │   │       │   ├── 📄 DiagnosisRequest.java
│   │   │       │   ├── 📄 DiagnosisResponse.java
│   │   │       │   ├── 📄 DischargeRecordResponse.java
│   │   │       │   ├── 📄 ExamResultStructure.java
│   │   │       │   ├── 📄 MedicalRecordDataContainer.java
│   │   │       │   ├── 📄 MedicalRecordExportResponse.java
│   │   │       │   ├── 📄 PatientInfoResponse.java
│   │   │       │   ├── 📄 PatientQueryRequest.java
│   │   │       │   ├── 📄 PredictRequest.java
│   │   │       │   ├── 📄 PredictionResponse.java
│   │   │       │   ├── 📄 ScoredPredictionResponse.java
│   │   │       │   └── 📄 SearchPatientPageRequest.java
│   │   │       │
│   │   │       ├── 📁 entity/                  # 实体类
│   │   │       │   ├── 📄 AiCoding.java
│   │   │       │   ├── 📄 BaId.java
│   │   │       │   ├── 📄 ClinicalCoding.java
│   │   │       │   ├── 📄 CodingCompareResult.java
│   │   │       │   ├── 📄 Diagnoses.java
│   │   │       │   ├── 📄 EmrRecord.java
│   │   │       │   ├── 📄 ExamReport.java
│   │   │       │   ├── 📄 ExamResult.java
│   │   │       │   ├── 📄 MainCode.java
│   │   │       │   ├── 📄 MedicalRecordPrediction.java
│   │   │       │   ├── 📄 MedicalRecordSummary.java
│   │   │       │   ├── 📄 MedicationRecord.java
│   │   │       │   ├── 📄 Patients.java
│   │   │       │   ├── 📄 PredictionLog.java
│   │   │       │   ├── 📄 Procedures.java
│   │   │       │   ├── 📄 RisOrPathologyResult.java
│   │   │       │   ├── 📄 RisResults.java
│   │   │       │   ├── 📄 TempMedicalOrders.java
│   │   │       │   └── 📄 TripleCodingCompareResult.java
│   │   │       │
│   │   │       ├── 📁 enums/                   # 枚举类
│   │   │       │   └── 📄 RecordType.java
│   │   │       │
│   │   │       ├── 📁 exception/                # 异常类
│   │   │       │   ├── 📄 PythonApiCallException.java
│   │   │       │   ├── 📄 PythonResponseParseException.java
│   │   │       │   └── 📄 PythonServiceException.java
│   │   │       │
│   │   │       ├── 📁 filter/                  # 过滤器
│   │   │       │   ├── 📁 impl/                     # 过滤器实现
│   │   │       │   │   └── 📄 DefaultRecordFilter.java
│   │   │       │   ├── 📄 RecordFilter.java
│   │   │       │   └── 📄 RecordFilterFactory.java
│   │   │       │
│   │   │       ├── 📁 interceptor/              # 拦截器
│   │   │       │   └── 📄 TokenAuthInterceptor.java
│   │   │       │
│   │   │       ├── 📁 mapper/                  # MyBatis Mapper 接口
│   │   │       │   ├── 📄 AiCodingMapper.java
│   │   │       │   ├── 📄 BaIdMapper.java
│   │   │       │   ├── 📄 ClinicalCodingMapper.java
│   │   │       │   ├── 📄 DiagnosisMapper.java
│   │   │       │   ├── 📄 EmrRecordMapper.java
│   │   │       │   ├── 📄 ExamResultMapper.java
│   │   │       │   ├── 📄 MedicalOrderMapper.java
│   │   │       │   ├── 📄 MedicalRecordPredictionMapper.java
│   │   │       │   ├── 📄 PathologyReportMapper.java
│   │   │       │   ├── 📄 PatientMapper.java
│   │   │       │   ├── 📄 PredictionLogMapper.java
│   │   │       │   ├── 📄 ProcedureMapper.java
│   │   │       │   └── 📄 RisReportMapper.java
│   │   │       │
│   │   │       ├── 📁 processor/                # 数据处理器
│   │   │       │   ├── 📁 batch/                     # 批处理
│   │   │       │   │   ├── 📁 config/                        # 批处理配置
│   │   │       │   │   │   └── 📄 BatchThreadPoolConfig.java
│   │   │       │   │   └── 📄 BatchProcessingManager.java
│   │   │       │   ├── 📁 converter/                     # 数据转换器
│   │   │       │   │   └── 📄 PatientDataConverter.java
│   │   │       │   ├── 📁 dictionary/                    # 数据字典
│   │   │       │   │   └── 📄 DataDictionaryBuilder.java
│   │   │       │   └── 📁 medical/                       # 医疗数据处理
│   │   │       │       ├── 📁 impl/                           # 策略实现
│   │   │       │       │   ├── 📄 AbstractEmrRecordStrategy.java
│   │   │       │       │   ├── 📄 AssociateChiefWardRoundStrategy.java
│   │   │       │       │   ├── 📄 BloodTransfusionStrategy.java
│   │   │       │       │   └── 📄 CesareanSectionStrategy.java
│   │   │       │       ├── 📄 AbstractDataProcessor.java
│   │   │       │       ├── 📄 DataProcessor.java
│   │   │       │       ├── 📄 DiagnosisDataProcessor.java
│   │   │       │       ├── 📄 EmrRecordDataProcessor.java
│   │   │       │       ├── 📄 EmrRecordProcessorStrategy.java
│   │   │       │       ├── 📄 EmrRecordStrategyFactory.java
│   │   │       │       ├── 📄 ExamResultDataProcessor.java
│   │   │       │       ├── 📄 MedicalDataProcessorFactory.java
│   │   │       │       ├── 📄 MedicalOrderDataProcessor.java
│   │   │       │       ├── 📄 PathologyResultDataProcessor.java
│   │   │       │       ├── 📄 ProcedureDataProcessor.java
│   │   │       │       ├── 📄 ProcessorContext.java
│   │   │       │       ├── 📄 ProcessorType.java
│   │   │       │       └── 📄 RisResultDataProcessor.java
│   │   │       │
│   │   │       ├── 📁 service/                 # 服务层
│   │   │       │   ├── 📁 impl/                          # 服务实现
│   │   │       │   │   ├── 📄 DiagnosisServiceImpl.java
│   │   │       │   │   ├── 📄 DischargeRecordServiceImpl.java
│   │   │       │   │   ├── 📄 MedicalRecordExportServiceImpl.java
│   │   │       │   │   └── 📄 PatientServiceImpl.java
│   │   │       │   ├── 📁 source/                        # 数据源策略
│   │   │       │   │   ├── 📄 DatabasePatientDataSourceStrategy.java
│   │   │       │   │   ├── 📄 JsonPatientDataSourceStrategy.java
│   │   │       │   │   ├── 📄 PatientDataSourceStrategy.java
│   │   │       │   │   └── 📄 PatientDataSourceStrategyManager.java
│   │   │       │   ├── 📄 IDiagnosisService.java
│   │   │       │   ├── 📄 IDischargeRecordService.java
│   │   │       │   ├── 📄 IMedicalRecordDataService.java
│   │   │       │   ├── 📄 IMedicalRecordExportService.java
│   │   │       │   ├── 📄 IPatientService.java
│   │   │       │   ├── 📄 IPredictionLogService.java
│   │   │       │   └── 📄 LlmApiService.java
│   │   │       │
│   │   │       └── 📄 MedicalRecordSystemApplication.java  # 主应用入口
│   │   │
│   │   └── 📁 resources/                        # 资源文件
│   │       ├── 📁 META-INF/spring/              # Spring 自动配置
│   │       │   └── 📄 org.springframework.boot.autoconfigure.AutoConfiguration.imports
│   │       ├── 📁 mapper/                      # MyBatis Mapper XML
│   │       │   ├── 📄 AiCodingMapper.xml
│   │       │   ├── 📄 BaIdMapper.xml
│   │       │   ├── 📄 ClinicalCodingMapper.xml
│   │       │   ├── 📄 DiagnosisMapper.xml
│   │       │   ├── 📄 EmrRecordMapper.xml
│   │       │   ├── 📄 ExamResultMapper.xml
│   │       │   ├── 📄 MedicalOrderMapper.xml
│   │       │   ├── 📄 MedicalRecordPredictionMapper.xml
│   │       │   ├── 📄 PathologyReportMapper.xml
│   │       │   ├── 📄 PatientMapper.xml
│   │       │   ├── 📄 PredictionLogMapper.xml
│   │       │   ├── 📄 ProcedureMapper.xml
│   │       │   └── 📄 RisReportMapper.xml
│   │       ├── 📁 sql/                         # SQL 脚本
│   │       │   ├── 📄 README.md
│   │       │   ├── 📄 init_all_tables.sql
│   │       │   └── 📄 init_database.sql
│   │       ├── 📄 application-dev.yml           # 开发环境配置
│   │       ├── 📄 application-local.yml         # 本地环境配置
│   │       ├── 📄 application-prod.yml          # 生产环境配置
│   │       ├── 📄 application-test.yml          # 测试环境配置
│   │       ├── 📄 application.yml              # 主配置文件
│   │       └── 📄 logback-spring.xml          # 日志配置
│   │
│   └── 📁 test/                                # 测试代码
│       └── 📁 java/
│
├── 📁 medical-record-frontend/                 # 前端源代码
│   ├── 📁 .storybook/                        # Storybook 配置
│   │   ├── 📄 main.ts
│   │   └── 📄 preview.tsx
│   ├── 📁 public/                            # 静态资源
│   │   ├── 📄 favicon.svg
│   │   └── 📄 icons.svg
│   ├── 📁 src/                               # 源代码
│   │   ├── 📁 assets/                           # 资源文件
│   │   │   ├── 📄 hero.png
│   │   │   ├── 📄 react.svg
│   │   │   └── 📄 vite.svg
│   │   ├── 📁 components/                      # 组件
│   │   │   ├── 📁 admin/                          # 管理组件
│   │   │   │   └── 📄 DataClearButton.tsx
│   │   │   ├── 📁 ai-diagnosis/                   # AI 诊断组件
│   │   │   │   ├── 📄 ConfidenceRing.tsx
│   │   │   │   ├── 📄 DiagnosisRecommendationList.tsx
│   │   │   │   ├── 📄 EvidencePanel.tsx
│   │   │   │   ├── 📄 PatientContextBar.tsx
│   │   │   │   ├── 📄 ReportingPreview.tsx
│   │   │   │   └── 📄 index.ts
│   │   │   ├── 📁 diagnosis/                      # 诊断组件
│   │   │   │   └── 📄 AdmissionDiagnosisCard.tsx
│   │   │   ├── 📁 exam/                           # 检查组件
│   │   │   │   └── 📄 AuxiliaryExamCard.tsx
│   │   │   ├── 📁 layout/                         # 布局组件
│   │   │   │   └── 📄 Header.tsx
│   │   │   ├── 📁 patient/                        # 患者组件
│   │   │   │   ├── 📄 AIDiagnosisPanel.tsx
│   │   │   │   ├── 📄 PatientCard.tsx
│   │   │   │   ├── 📄 PatientSearch.test.tsx
│   │   │   │   └── 📄 PatientSearch.tsx
│   │   │   ├── 📁 record/                         # 记录组件
│   │   │   │   ├── 📄 ClinicalInfoInput.tsx
│   │   │   │   ├── 📄 KeyInfoCard.tsx
│   │   │   │   └── 📄 RecordGenerator.tsx
│   │   │   └── 📁 ui/                             # UI 基础组件
│   │   │       ├── 📄 Button.tsx
│   │   │       ├── 📄 Input.tsx
│   │   │       ├── 📄 Select.tsx
│   │   │       └── 📄 Textarea.tsx
│   │   ├── 📁 design-system/                    # 设计系统
│   │   │   ├── 📁 tokens/                         # 设计令牌
│   │   │   │   ├── 📄 Colors.stories.tsx
│   │   │   │   ├── 📄 colors.ts
│   │   │   │   ├── 📄 index.ts
│   │   │   │   ├── 📄 spacing.ts
│   │   │   │   └── 📄 typography.ts
│   │   │   ├── 📄 index.ts
│   │   │   └── 📄 theme.ts
│   │   ├── 📁 hooks/                           # 自定义 Hooks
│   │   │   ├── 📄 index.ts
│   │   │   ├── 📄 useAdmissionDiagnosis.ts
│   │   │   ├── 📄 useAuxiliaryExams.ts
│   │   │   ├── 📄 usePatient.test.ts
│   │   │   ├── 📄 usePatient.ts
│   │   │   └── 📄 useRecord.ts
│   │   ├── 📁 pages/                           # 页面
│   │   │   ├── 📁 AIDiagnosisPage/
│   │   │   │   └── 📄 index.tsx
│   │   │   ├── 📁 PatientManagementPage/
│   │   │   │   └── 📄 index.tsx
│   │   │   ├── 📁 RecordGeneration/
│   │   │   │   └── 📄 index.tsx
│   │   │   └── 📄 RecordGenerationPage.tsx
│   │   ├── 📁 services/                        # 服务
│   │   │   └── 📁 api/                           # API 服务
│   │   │       ├── 📄 client.ts
│   │   │       ├── 📄 dischargeRecord.ts
│   │   │       ├── 📄 index.ts
│   │   │       ├── 📄 patient.ts
│   │   │       └── 📄 record.ts
│   │   ├── 📁 store/                           # 状态管理
│   │   │   └── 📄 index.ts
│   │   ├── 📁 test/                            # 测试
│   │   │   └── 📄 setup.ts
│   │   ├── 📁 types/                           # 类型定义
│   │   │   ├── 📄 aiDiagnosis.ts
│   │   │   └── 📄 index.ts
│   │   ├── 📁 utils/                           # 工具函数
│   │   │   ├── 📄 index.ts
│   │   │   └── 📄 pdfExport.ts
│   │   ├── 📄 App.css
│   │   ├── 📄 App.tsx
│   │   ├── 📄 index.css
│   │   └── 📄 main.tsx
│   ├── 📄 .eslintrc.cjs                      # ESLint 配置
│   ├── 📄 .gitignore                         # Git 忽略文件
│   ├── 📄 .prettierignore                    # Prettier 忽略文件
│   ├── 📄 .prettierrc                        # Prettier 配置
│   ├── 📄 DEVELOPMENT.md                     # 开发指南
│   ├── 📄 README.md                          # 项目说明
│   ├── 📄 eslint.config.js                    # ESLint 配置
│   ├── 📄 index.html                         # HTML 入口
│   ├── 📄 package.json                       # 依赖配置
│   ├── 📄 pnpm-lock.yaml                    # 依赖锁定
│   ├── 📄 postcss.config.js                  # PostCSS 配置
│   ├── 📄 tailwind.config.js                 # Tailwind CSS 配置
│   ├── 📄 tsconfig.json                      # TypeScript 配置
│   ├── 📄 tsconfig.node.json                 # Node TypeScript 配置
│   ├── 📄 vite.config.ts                     # Vite 配置
│   └── 📄 vitest.config.ts                   # Vitest 配置
│
├── 📁 docs/                                 # 文档资源
│   ├── 📄 CaseCoding.cs
│   ├── 📄 DataAccessService.cs
│   ├── 📄 DataProcessingService.cs
│   ├── 📄 DataUtils.cs
│   ├── 📄 filter-configuration.md
│   ├── 📄 ICD10诊断编码库.xlsx
│   ├── 📄 MedicalRecordConfig.cs
│   ├── 📄 MedicalRecordQueryService.cs
│   ├── 📄 optimization-report.md
│   ├── 📄 test01.json
│   └── 📄 test02.json
│
├── 📁 docker/                               # Docker 配置
│   ├── 📄 default.conf
│   ├── 📄 nginx.conf
│   └── 📄 start.sh
│
├── 📁 offline-package/                      # 离线部署包
│   ├── 📁 medical-record-offline-1.0.0/
│   │   ├── 📁 docker/
│   │   │   ├── 📄 default.conf
│   │   │   ├── 📄 nginx.conf
│   │   │   └── 📄 start.sh
│   │   ├── 📄 DEPLOY_OFFLINE.md
│   │   ├── 📄 Dockerfile.offline
│   │   ├── 📄 README.txt
│   │   ├── 📄 deploy-offline.sh
│   │   ├── 📄 docker-compose.fullstack.yml
│   │   ├── 📄 medical-record-offline_1.0.0.tar
│   │   ├── 📄 medical-record-offline_1.0.0.tar.md5
│   │   └── 📁 medical-record-frontend/
│   ├── 📄 medical-record-offline-1.0.0.tar.gz
│   └── 📄 medical-record-offline-1.0.0.tar.gz.md5
│
├── 📁 scripts/                              # 脚本目录
│   ├── 📄 build-fullstack.sh
│   ├── 📄 deploy-offline.sh
│   └── 📄 prepare-offline-package.sh
│
├── 📁 scirpt/                              # 脚本目录（命名不规范，建议改为 scripts）
│   ├── 📄 convert_cases_to_json.py
│   ├── 📄 patient_record_to_markdown.py
│   └── 📄 process_with_vllm.py
│
├── 📁 sql/                                 # SQL 脚本
│   ├── 📄 create_prediction_log.sql
│   ├── 📄 emr_record_minimal_test_data.sql
│   ├── 📄 emr_record_tables_creation.sql
│   ├── 📄 migration_add_cyrq_field.sql
│   └── 📄 README_EMR_RECORD_TABLES.md
│
├── 📁 logs/                                # 日志目录
│   ├── 📄 app.log
│   ├── 📄 backend.log
│   ├── 📄 medical-record-system_business.2026-03-20.log
│   ├── 📄 medical-record-system_business.2026-03-21.log
│   ├── 📄 medical-record-system_business.2026-03-23.log
│   ├── 📄 medical-record-system_business.2026-03-24.log
│   ├── 📄 medical-record-system_business.log
│   ├── 📄 medical-record-system_error.2026-03-20.log
│   ├── 📄 medical-record-system_error.2026-03-21.log
│   ├── 📄 medical-record-system_error.2026-03-23.log
│   ├── 📄 medical-record-system_error.2026-03-24.log
│   ├── 📄 medical-record-system_error.log
│   ├── 📄 medical-record-system_sql.2026-03-23.log
│   ├── 📄 medical-record-system_sql.log
│   ├── 📄 medical-record-system.2026-03-11.log
│   ├── 📄 medical-record-system.2026-03-20.log
│   ├── 📄 medical-record-system.2026-03-21.log
│   ├── 📄 medical-record-system.2026-03-23.log
│   ├── 📄 medical-record-system.2026-03-24.log
│   └── 📄 medical-record-system.log
│
├── 📄 .gitignore                           # Git 忽略文件
├── 📄 API_DOCS.md                          # API 文档
├── 📄 ARCHITECTURE.md                      # 架构文档
├── 📄 DEPLOY_OFFLINE.md                    # 离线部署文档
├── 📄 Dockerfile                           # Dockerfile
├── 📄 Dockerfile copy                      # Dockerfile 副本（临时文件）
├── 📄 Dockerfile.fullstack                 # 全栈 Dockerfile
├── 📄 Dockerfile.offline                  # 离线 Dockerfile
├── 📄 ENVIRONMENT_CONFIG_QUICK_REF.md       # 环境配置快速参考
├── 📄 OPTIMIZATION_REPORT.md               # 优化报告
├── 📄 PATIENT_DATA_SOURCE_CONFIG.md        # 患者数据源配置
├── 📄 PATIENT_SEARCH_GUIDE.md             # 患者搜索指南
├── 📄 PROJECT_STRUCTURE.md                 # 目录组织结构说明
├── 📄 README.md                           # 项目说明
├── 📄 REFACTORING_REPORT.md               # 重构报告
├── 📄 REFACTORING_SUMMARY.md             # 重构摘要
├── 📄 REFACTORING_SUMMARY_DISCHARGE.md    # 出院记录重构摘要
├── 📄 TEST_REPORT_GETAUXILIARYEXAMS.md    # 获取辅助检查测试报告
├── 📄 TEST_REPORT_JSON_SOURCE.md          # JSON 数据源测试报告
├── 📄 deploy.sh                           # 部署脚本
├── 📄 docker-compose.fullstack.yml          # 全栈 Docker Compose
├── 📄 docker-compose.yml                   # Docker Compose
├── 📄 pom.xml                             # Maven 配置
├── 📄 067981fb300577ac3b1b8048444884c1.jpg  # 图片文件（临时文件）
├── 📄 medical-records-2024-02.json        # 医疗记录 JSON 文件
├── 📄 medical-records-2024-02v2.json       # 医疗记录 JSON 文件 v2
├── 📄 归档.zip                            # 归档文件
├── 📄 技术架构图.svg                      # 技术架构图
└── 📄 检验报告.md                          # 检验报告
```

## 目录统计信息

### 文件类型统计

| 类型 | 数量 | 说明 |
|------|------|------|
| Java 源文件 | 170+ | 后端业务逻辑 |
| TypeScript/TSX 文件 | 50+ | 前端组件和页面 |
| XML 配置文件 | 14 | MyBatis Mapper |
| YAML 配置文件 | 5 | 环境配置 |
| Markdown 文档 | 15 | 项目文档 |
| SQL 脚本 | 5 | 数据库脚本 |
| Python 脚本 | 3 | 数据处理脚本 |
| Docker 相关文件 | 8 | 容器化配置 |

### 目录层级统计

| 层级 | 深度 | 说明 |
|------|------|------|
| 根目录 | 1 | 项目根目录 |
| 主模块 | 2 | src, medical-record-frontend, docs 等 |
| 功能模块 | 3 | java, resources, components 等 |
| 具体实现 | 4 | controller, service, pages 等 |
| 详细分类 | 5 | v2, impl, ai-diagnosis 等 |

## 关键目录说明

### 🎯 核心业务目录

| 目录路径 | 功能描述 | 关键文件 |
|----------|----------|----------|
| `src/main/java/com/medical/record/controller/` | REST API 控制器 | PatientController.java, DiagnosisController.java |
| `src/main/java/com/medical/record/service/` | 业务逻辑层 | PatientServiceImpl.java, DiagnosisServiceImpl.java |
| `src/main/java/com/medical/record/processor/` | 数据处理器 | PatientDataConverter.java, DataDictionaryBuilder.java |
| `medical-record-frontend/src/pages/` | 前端页面 | PatientManagementPage/index.tsx |
| `medical-record-frontend/src/components/` | React 组件 | PatientCard.tsx, AIDiagnosisPanel.tsx |

### ⚙️ 配置目录

| 目录路径 | 功能描述 | 关键文件 |
|----------|----------|----------|
| `src/main/resources/` | 后端配置 | application.yml, logback-spring.xml |
| `src/main/resources/mapper/` | MyBatis SQL 映射 | PatientMapper.xml |
| `medical-record-frontend/` | 前端配置 | package.json, vite.config.ts |
| `docker/` | Docker 配置 | Dockerfile, docker-compose.yml |

### 📚 文档目录

| 目录路径 | 功能描述 | 关键文件 |
|----------|----------|----------|
| `docs/` | 项目文档和资源 | ICD10诊断编码库.xlsx |
| 项目根目录 | 项目文档 | README.md, ARCHITECTURE.md |

### 🔧 工具目录

| 目录路径 | 功能描述 | 关键文件 |
|----------|----------|----------|
| `scripts/` | 部署和构建脚本 | build-fullstack.sh |
| `sql/` | 数据库脚本 | init_database.sql |
| `logs/` | 应用日志 | medical-record-system.log |

## 命名规范说明

### ✅ 符合规范的命名

| 类型 | 示例 | 说明 |
|------|------|------|
| Java 类 | `PatientServiceImpl.java` | 大驼峰命名法 |
| TypeScript 文件 | `PatientSearch.tsx` | 大驼峰命名法 |
| 配置文件 | `application-dev.yml` | 小写加连字符 |
| 文档文件 | `API_DOCS.md` | 大写加下划线 |
| 目录 | `ai-diagnosis` | 小写加连字符 |

### ⚠️ 需要改进的命名

| 当前命名 | 建议命名 | 原因 |
|----------|----------|------|
| `scirpt/` | `scripts/` | 拼写错误 |
| `Dockerfile copy` | 删除或重命名 | 包含空格，临时文件 |
| `067981fb300577ac3b1b8048444884c1.jpg` | 有意义的文件名 | 无意义的哈希文件名 |

## 目录组织原则

### 1. 分层架构
- **Controller 层**: 处理 HTTP 请求
- **Service 层**: 实现业务逻辑
- **Mapper 层**: 数据访问操作
- **Entity 层**: 数据库实体映射

### 2. 模块化设计
- **按功能模块划分**: controller, service, mapper 等
- **按业务领域划分**: patient, diagnosis, record 等
- **按技术类型划分**: components, hooks, utils 等

### 3. 配置分离
- **环境配置**: dev, test, prod 分离
- **资源文件**: mapper, sql, static 分离
- **构建配置**: Maven, Vite, Docker 分离

### 4. 文档集中
- **项目文档**: 根目录集中管理
- **技术文档**: docs 目录存放
- **API 文档**: API_DOCS.md 单独维护

## 总结

医疗记录系统的目录结构清晰，职责分明，符合企业级应用的最佳实践。后端采用标准的 Spring Boot 分层架构，前端采用现代化的 React + TypeScript 技术栈。整体结构便于团队协作、代码维护和功能扩展。

建议：
1. 统一命名规范，修正拼写错误
2. 清理临时文件和冗余文件
3. 完善文档说明，保持文档与代码同步
4. 考虑添加更多单元测试和集成测试
