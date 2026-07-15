-- =============================================
-- 数据库迁移脚本：添加出院日期字段
-- 表名：medical_record_prediction
-- 字段名：cyrq (出院日期)
-- 创建时间：2026-01-07
-- =============================================

-- 检查表是否存在
IF OBJECT_ID('medical_record_prediction', 'U') IS NOT NULL
BEGIN
    -- 检查字段是否已存在
    IF NOT EXISTS (
        SELECT * FROM sys.columns 
        WHERE object_id = OBJECT_ID('medical_record_prediction') 
        AND name = 'cyrq'
    )
    BEGIN
        -- 添加出院日期字段
        ALTER TABLE medical_record_prediction
        ADD cyrq DATETIME NULL;
        
        PRINT '字段 [cyrq] 添加成功到表 [medical_record_prediction]';
        
        -- 添加注释（SQL Server 使用扩展属性）
        EXEC sp_addextendedproperty 
            @name = N'MS_Description', 
            @value = N'出院日期', 
            @level0type = N'SCHEMA', @level0name = N'dbo',
            @level1type = N'TABLE', @level1name = N'medical_record_prediction',
            @level2type = N'COLUMN', @level2name = N'cyrq';
            
        PRINT '字段 [cyrq] 注释添加成功';
    END
    ELSE
    BEGIN
        PRINT '字段 [cyrq] 已存在于表 [medical_record_prediction]，跳过添加';
    END
END
ELSE
BEGIN
    PRINT '表 [medical_record_prediction] 不存在，跳过迁移';
END

-- =============================================
-- 可选：创建索引以提高查询性能
-- 如果经常按出院日期查询，可以取消下面的注释
-- =============================================
-- IF NOT EXISTS (
--     SELECT * FROM sys.indexes 
--     WHERE name = 'IX_medical_record_prediction_cyrq' 
--     AND object_id = OBJECT_ID('medical_record_prediction')
-- )
-- BEGIN
--     CREATE INDEX IX_medical_record_prediction_cyrq 
--     ON medical_record_prediction(cyrq);
--     
--     PRINT '索引 [IX_medical_record_prediction_cyrq] 创建成功';
-- END
-- ELSE
-- BEGIN
--     PRINT '索引 [IX_medical_record_prediction_cyrq] 已存在，跳过创建';
-- END

PRINT '数据库迁移脚本执行完成';
