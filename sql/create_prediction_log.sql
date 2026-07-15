-- 创建预测日志表
-- 用于记录大模型API调用的详细信息，便于排查问题

USE medical_prediction_db;
GO

IF OBJECT_ID('dbo.prediction_log', 'U') IS NOT NULL
    DROP TABLE dbo.prediction_log;
GO

CREATE TABLE dbo.prediction_log (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    
    -- 患者基本信息
    syxh NVARCHAR(50) NOT NULL,
    blh NVARCHAR(50),
    patient_name NVARCHAR(100),
    sex NVARCHAR(10),
    age NVARCHAR(20),
    ryksmc NVARCHAR(100),
    cyksmc NVARCHAR(100),
    ryrq DATETIME,
    cyrq DATETIME,
    
    -- 请求信息
    request_time DATETIME NOT NULL,
    request_params NVARCHAR(MAX),
    request_params_length INT,
    
    -- 响应信息
    response_time DATETIME,
    response_result NVARCHAR(MAX),
    response_length INT,
    duration_ms BIGINT,
    
    -- 状态信息
    status INT NOT NULL,
    error_message NVARCHAR(MAX),
    
    -- 模型信息
    model_version NVARCHAR(50),
    api_version NVARCHAR(50),
    trigger_type INT,
    
    -- 诊断结果摘要
    main_diagnosis_code NVARCHAR(50),
    main_diagnosis_name NVARCHAR(200),
    other_diagnosis_count INT,
    
    -- 诊断详情字段
    code NVARCHAR(50),
    name NVARCHAR(200),
    was_main BIT,
    
    -- 审计字段
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE()
);
GO

-- 创建索引
CREATE INDEX idx_prediction_log_syxh ON dbo.prediction_log(syxh);
CREATE INDEX idx_prediction_log_request_time ON dbo.prediction_log(request_time);
CREATE INDEX idx_prediction_log_status ON dbo.prediction_log(status);
CREATE INDEX idx_prediction_log_cyrq ON dbo.prediction_log(cyrq);
GO

-- 添加表注释
EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'预测日志表，记录大模型API调用的详细信息', 
    @level0type = N'SCHEMA', @level0name = N'dbo', 
    @level1type = N'TABLE', @level1name = N'prediction_log';
GO

-- 添加字段注释
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'主键ID', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'id';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'首页序号', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'syxh';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'病历号', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'blh';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'患者姓名', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'patient_name';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'性别', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'sex';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'年龄', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'age';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'入院科室名称', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'ryksmc';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'出院科室名称', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'cyksmc';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'入院日期', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'ryrq';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'出院日期', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'cyrq';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'请求时间', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'request_time';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'请求参数JSON', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'request_params';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'请求参数长度', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'request_params_length';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'响应时间', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'response_time';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'响应结果JSON', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'response_result';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'响应结果长度', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'response_length';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'请求耗时(毫秒)', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'duration_ms';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'状态(2-成功,3-失败)', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'status';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'错误信息', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'error_message';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'模型版本', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'model_version';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'API版本', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'api_version';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'触发类型(3-API调用)', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'trigger_type';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'主要诊断编码', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'main_diagnosis_code';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'主要诊断名称', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'main_diagnosis_name';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'其他诊断数量', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'other_diagnosis_count';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'编码', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'code';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'名称', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'name';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'是否为主诊断标识', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'was_main';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'创建时间', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'create_time';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = N'更新时间', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'prediction_log', @level2type = N'COLUMN', @level2name = N'update_time';
GO

PRINT '预测日志表创建成功！';
