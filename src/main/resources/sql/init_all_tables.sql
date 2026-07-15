-- 医疗记录系统 - 完整数据库初始化脚本
-- 兼容SQL Server数据库
-- 创建所有mapper对应的数据库表
-- 创建时间：2025-12-03

-- =============================================
-- 1. 患者信息表 (patients)
-- 对应mapper: PatientsMapper.java
-- 对应实体: Patients.java
-- =============================================
IF OBJECT_ID('patients', 'U') IS NULL
BEGIN
    CREATE TABLE patients (
        -- 患者唯一标识
        syxh NVARCHAR(50) PRIMARY KEY,
        -- 病历号
        blh NVARCHAR(50),
        -- 患者姓名
        hzxm NVARCHAR(100),
        -- 性别
        sex NVARCHAR(10),
        -- 出生日期
        birth DATETIME,
        -- 新生儿龄
        xsnl INT,
        -- 入院科室名称
        ryksmc NVARCHAR(100),
        -- 出院科室名称
        cyksmc NVARCHAR(100),
        -- 床位代码
        bqdm NVARCHAR(20),
        -- 入院日期
        ryrq DATETIME,
        -- 出院日期
        cyrq DATETIME,
        -- 归档时间
        gdsj DATETIME
    );
    
    PRINT '表 [patients] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_patients_blh ON patients(blh);
    CREATE INDEX IX_patients_hzxm ON patients(hzxm);
    CREATE INDEX IX_patients_gdsj ON patients(gdsj);
    PRINT '表 [patients] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [patients] 已存在，跳过创建';
END

-- =============================================
-- 2. 诊断信息表 (diagnosis)
-- 对应mapper: DiagnosisMapper.java
-- 对应实体: Diagnosis.java
-- =============================================
IF OBJECT_ID('diagnosis', 'U') IS NULL
BEGIN
    CREATE TABLE diagnosis (
        -- 首次流水号
        syxh NVARCHAR(50),
        -- 病案号
        blh NVARCHAR(50),
        -- 诊断类别
        code_type NVARCHAR(50),
        -- 诊断类别名称
        type_name NVARCHAR(100),
        -- 诊断类型名称
        code_name NVARCHAR(100),
        -- 诊断类型
        flag NVARCHAR(10),
        -- 诊断序号
        ord INT,
        -- 诊断代码
        code NVARCHAR(50),
        -- 诊断名称
        name NVARCHAR(200),
        
        -- 复合主键
        CONSTRAINT PK_diagnosis PRIMARY KEY (syxh, ord)
    );
    
    PRINT '表 [diagnosis] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_diagnosis_blh ON diagnosis(blh);
    CREATE INDEX IX_diagnosis_code ON diagnosis(code);
    PRINT '表 [diagnosis] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [diagnosis] 已存在，跳过创建';
END

-- =============================================
-- 3. 手术操作表 (procedures)
-- 对应mapper: ProceduresMapper.java
-- 对应实体: Procedures.java
-- =============================================
IF OBJECT_ID('procedures', 'U') IS NULL
BEGIN
    CREATE TABLE procedures (
        -- 首次流水号
        syxh NVARCHAR(50),
        -- 病案号
        blh NVARCHAR(50),
        -- 手术序号
        ord INT,
        -- 手术操作代码
        code NVARCHAR(50),
        -- 手术操作名称
        name NVARCHAR(200),
        -- 手术日期
        date DATETIME,
        -- 手术等级名称
        level NVARCHAR(50),
        
        -- 复合主键
        CONSTRAINT PK_procedures PRIMARY KEY (syxh, ord)
    );
    
    PRINT '表 [procedures] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_procedures_blh ON procedures(blh);
    CREATE INDEX IX_procedures_code ON procedures(code);
    CREATE INDEX IX_procedures_date ON procedures(date);
    PRINT '表 [procedures] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [procedures] 已存在，跳过创建';
END

-- =============================================
-- 4. 医嘱信息表 (medical_order)
-- 对应mapper: MedicalOrderMapper.java
-- 对应实体: MedicalOrder.java
-- =============================================
IF OBJECT_ID('medical_order', 'U') IS NULL
BEGIN
    CREATE TABLE medical_order (
        -- 自增主键
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        -- 患者ID
        pat_id NVARCHAR(50),
        -- 手术医嘱时间
        operation_order_time DATETIME,
        -- 手术医嘱内容
        operation_order_content NVARCHAR(MAX)
    );
    
    PRINT '表 [medical_order] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_medical_order_pat_id ON medical_order(pat_id);
    CREATE INDEX IX_medical_order_time ON medical_order(operation_order_time);
    PRINT '表 [medical_order] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [medical_order] 已存在，跳过创建';
END

-- =============================================
-- 5. 电子病历记录表 (emr_record)
-- 对应mapper: EmrRecordMapper.java
-- 对应实体: EmrRecord.java
-- =============================================
IF OBJECT_ID('emr_record', 'U') IS NULL
BEGIN
    CREATE TABLE emr_record (
        -- 自增主键
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        -- 患者序号
        syxh NVARCHAR(50),
        -- 患者姓名
        hzxm NVARCHAR(100),
        -- 病历模板名称
        mbkmc NVARCHAR(200),
        -- 文件结构名称
        wjjgmc NVARCHAR(200),
        -- 文本内容
        wbnr NVARCHAR(MAX),
        -- 创建时间
        create_time DATETIME,
        -- 更新时间
        update_time DATETIME
    );
    
    PRINT '表 [emr_record] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_emr_record_syxh ON emr_record(syxh);
    CREATE INDEX IX_emr_record_mbkmc ON emr_record(mbkmc);
    CREATE INDEX IX_emr_record_create_time ON emr_record(create_time);
    PRINT '表 [emr_record] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [emr_record] 已存在，跳过创建';
END

-- =============================================
-- 6. 检查结果表 (examination_result)
-- 对应mapper: ExaminationResultMapper.java
-- 对应实体: RisResult.java
-- =============================================
IF OBJECT_ID('examination_result', 'U') IS NULL
BEGIN
    CREATE TABLE examination_result (
        -- 自增主键
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        -- 患者ID
        pat_id NVARCHAR(50),
        -- 项目名称
        item_name NVARCHAR(200),
        -- 项目结果
        item_result NVARCHAR(MAX)
    );
    
    PRINT '表 [examination_result] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_examination_result_pat_id ON examination_result(pat_id);
    CREATE INDEX IX_examination_result_item_name ON examination_result(item_name);
    PRINT '表 [examination_result] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [examination_result] 已存在，跳过创建';
END

-- =============================================
-- 7. 病理报告表 (pathology_report)
-- 对应mapper: PathologyReportMapper.java
-- 对应实体: PathologyReport.java
-- =============================================
IF OBJECT_ID('pathology_report', 'U') IS NULL
BEGIN
    CREATE TABLE pathology_report (
        -- 自增主键
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        -- 患者ID
        pat_id NVARCHAR(50),
        -- 病理报告号
        report_no NVARCHAR(50),
        -- 病理诊断
        diagnosis NVARCHAR(MAX),
        -- 病理类型
        pathology_type NVARCHAR(100),
        -- 样本类型
        sample_type NVARCHAR(100),
        -- 报告日期
        report_date DATETIME
    );
    
    PRINT '表 [pathology_report] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_pathology_report_pat_id ON pathology_report(pat_id);
    CREATE INDEX IX_pathology_report_report_no ON pathology_report(report_no);
    CREATE INDEX IX_pathology_report_report_date ON pathology_report(report_date);
    PRINT '表 [pathology_report] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [pathology_report] 已存在，跳过创建';
END

-- =============================================
-- 8. 兼容原有系统的表结构
-- 用于支持原有SQL查询
-- =============================================

-- 8.1 患者信息视图 (CPOE_BRSYK)
-- 兼容原有系统的患者信息表查询
IF OBJECT_ID('CPOE_BRSYK', 'V') IS NULL
BEGIN
    CREATE VIEW CPOE_BRSYK AS
    SELECT 
        syxh,
        blh,
        hzxm,
        sex,
        xsnl,
        birth,
        ryrq,
        cyrq,
        ryksmc,
        cyksmc,
        bqdm,
        gdsj
    FROM patients;
    
    PRINT '视图 [CPOE_BRSYK] 创建成功';
END
ELSE
BEGIN
    PRINT '视图 [CPOE_BRSYK] 已存在，跳过创建';
END

-- 8.2 科室编码表 (EMR_SYS_KSBMK)
-- 兼容原有系统的科室信息查询
IF OBJECT_ID('EMR_SYS_KSBMK', 'U') IS NULL
BEGIN
    CREATE TABLE EMR_SYS_KSBMK (
        -- 科室ID
        id NVARCHAR(50) PRIMARY KEY,
        -- 科室名称
        name NVARCHAR(100) NOT NULL,
        -- 科室代码
        code NVARCHAR(50) NOT NULL,
        -- 父科室ID
        parent_id NVARCHAR(50)
    );
    
    PRINT '表 [EMR_SYS_KSBMK] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_EMR_SYS_KSBMK_name ON EMR_SYS_KSBMK(name);
    CREATE INDEX IX_EMR_SYS_KSBMK_code ON EMR_SYS_KSBMK(code);
    PRINT '表 [EMR_SYS_KSBMK] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [EMR_SYS_KSBMK] 已存在，跳过创建';
END

PRINT '=============================================';
PRINT '医疗记录系统 - 所有mapper对应表初始化完成';
PRINT '=============================================';