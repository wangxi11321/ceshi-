-- 医疗记录系统 - 病例编码模块数据库初始化脚本
-- 兼容SQL Server数据库
-- 创建时间：2025-12-03

-- =============================================
-- 1. 创建病例编码基础信息表 (case_coding_base)
-- 存储病例编码的基础信息，如患者基本信息、就诊信息等
-- =============================================
IF OBJECT_ID('case_coding_base', 'U') IS NULL
BEGIN
    CREATE TABLE case_coding_base (
        -- 主键ID，自增
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        
        -- 患者基本信息
        pat_id NVARCHAR(50) NOT NULL,           -- 患者ID
        pat_name NVARCHAR(100) NOT NULL,         -- 患者姓名
        gender NVARCHAR(10),                     -- 性别
        pat_sex NVARCHAR(10),                    -- 患者性别（兼容测试用例）
        age INT,                                 -- 年龄
        pat_age INT,                             -- 患者年龄（兼容测试用例）
        id_no NVARCHAR(20),                      -- 身份证号
        pat_phone NVARCHAR(20),                  -- 患者电话
        birth_date DATETIME,                     -- 出生日期
        visit_type NVARCHAR(50),                 -- 就诊类型
        
        -- 就诊信息
        admission_date DATETIME,                 -- 入院日期
        discharge_date DATETIME,                 -- 出院日期
        blh NVARCHAR(50),                        -- 病历号
        medical_num NVARCHAR(50),                -- 医疗编号
        xsnl NVARCHAR(20),                       -- 新生儿龄
        
        -- 科室信息
        ryksmc NVARCHAR(100),                    -- 入院科室名称
        cyksmc NVARCHAR(100),                    -- 出院科室名称
        ryksdm NVARCHAR(50),                     -- 入院科室代码
        cyksdm NVARCHAR(50),                     -- 出院科室代码
        
        -- 时间相关字符串字段
        ryrq NVARCHAR(20),                       -- 入院日期字符串
        out_hosp_time NVARCHAR(20),              -- 出院时间字符串
        
        -- 生成信息
        status NVARCHAR(50),                     -- CaseCoding生成状态
        generate_time DATETIME,                  -- 生成时间
        update_time DATETIME,                    -- 更新时间
        create_time DATETIME,                    -- 创建时间
        error_message NVARCHAR(MAX),             -- 错误信息
        
        -- 审计字段
        create_by NVARCHAR(50),                  -- 创建人
        update_by NVARCHAR(50),                  -- 更新人
        remark NVARCHAR(MAX)                     -- 备注
    );
    
    PRINT '表 [case_coding_base] 创建成功';
    
    -- 创建索引
    CREATE INDEX IX_case_coding_base_pat_id ON case_coding_base(pat_id);
    CREATE INDEX IX_case_coding_base_status ON case_coding_base(status);
    PRINT '表 [case_coding_base] 索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [case_coding_base] 已存在，跳过创建';
END

-- =============================================
-- 2. 创建病例编码记录表 (case_coding_records)
-- 存储病例编码的详细记录信息，如诊断信息、手术操作、医嘱等
-- =============================================
IF OBJECT_ID('case_coding_records', 'U') IS NULL
BEGIN
    CREATE TABLE case_coding_records (
        -- 主键ID，自增
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        
        -- 关联字段
        case_coding_id BIGINT NOT NULL,          -- 关联基础表ID
        pat_id NVARCHAR(50) NOT NULL,           -- 患者ID
        
        -- 记录信息
        record_type NVARCHAR(50) NOT NULL,       -- 记录类型
        record_data NVARCHAR(MAX) NOT NULL,      -- 记录数据（JSON格式）
        record_order INT NOT NULL,               -- 记录数据顺序
        
        -- 时间字段
        create_time DATETIME DEFAULT GETDATE(),  -- 创建时间
        update_time DATETIME DEFAULT GETDATE()   -- 更新时间
    );
    
    PRINT '表 [case_coding_records] 创建成功';
    
    -- 创建外键约束
    ALTER TABLE case_coding_records 
    ADD CONSTRAINT FK_case_coding_records_base 
    FOREIGN KEY (case_coding_id) 
    REFERENCES case_coding_base(id) 
    ON DELETE CASCADE;
    
    -- 创建索引
    CREATE INDEX IX_case_coding_records_case_id ON case_coding_records(case_coding_id);
    CREATE INDEX IX_case_coding_records_pat_id ON case_coding_records(pat_id);
    CREATE INDEX IX_case_coding_records_type ON case_coding_records(record_type);
    PRINT '表 [case_coding_records] 外键和索引创建成功';
END
ELSE
BEGIN
    PRINT '表 [case_coding_records] 已存在，跳过创建';
END

-- =============================================
-- 3. 创建患者视图 (v_patients)
-- 用于查询患者信息，兼容原有系统的表结构
-- =============================================
IF OBJECT_ID('v_patients', 'V') IS NULL
BEGIN
    CREATE VIEW v_patients AS
    SELECT 
        SYXH AS patId,
        BLH AS hospitalizationNumber,
        HZXM AS patName,
        SEX AS gender,
        XSNL AS age,
        BIRTH AS birthDate,
        RYRQ AS admissionDate,
        CYRQ AS dischargeDate,
        BQDM AS bedNumber,
        RYRQ AS admissionTime,
        CYRQ AS dischargeTime,
        GDSJ AS createTime
    FROM CPOE_BRSYK;
    
    PRINT '视图 [v_patients] 创建成功';
END
ELSE
BEGIN
    PRINT '视图 [v_patients] 已存在，跳过创建';
END

PRINT '=============================================';
PRINT '医疗记录系统 - 病例编码模块数据库初始化完成';
PRINT '=============================================';