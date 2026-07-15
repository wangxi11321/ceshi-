-- 为 prediction_log 表新增诊断详情字段
-- 用于记录更详细的诊断信息

USE medical_prediction_db;
GO

-- ==================== 第一部分：添加字段 ====================

-- 检查字段是否存在，如果不存在则添加
IF COL_LENGTH('dbo.prediction_log', 'code') IS NULL
BEGIN
    ALTER TABLE dbo.prediction_log ADD code NVARCHAR(50);
    PRINT '已添加字段: code';
END
ELSE
BEGIN
    PRINT '字段 code 已存在，跳过';
END
GO

IF COL_LENGTH('dbo.prediction_log', 'name') IS NULL
BEGIN
    ALTER TABLE dbo.prediction_log ADD name NVARCHAR(200);
    PRINT '已添加字段: name';
END
ELSE
BEGIN
    PRINT '字段 name 已存在，跳过';
END
GO

IF COL_LENGTH('dbo.prediction_log', 'was_main') IS NULL
BEGIN
    ALTER TABLE dbo.prediction_log ADD was_main BIT;
    PRINT '已添加字段: was_main';
END
ELSE
BEGIN
    PRINT '字段 was_main 已存在，跳过';
END
GO

-- ==================== 第二部分：添加字段注释（带错误处理）====================

-- 删除可能存在的旧注释（如果存在）
IF EXISTS (
    SELECT 1
    FROM sys.extended_properties ep
    INNER JOIN sys.columns c ON ep.major_id = c.object_id AND ep.minor_id = c.column_id
    WHERE c.object_id = OBJECT_ID('dbo.prediction_log')
    AND c.name = 'code'
    AND ep.name = 'MS_Description'
)
BEGIN
    EXEC sp_dropextendedproperty
        @name = N'MS_Description',
        @level0type = N'SCHEMA', @level0name = N'dbo',
        @level1type = N'TABLE', @level1name = N'prediction_log',
        @level2type = N'COLUMN', @level2name = N'code';
    PRINT '已删除字段 code 的旧注释';
END
GO

IF EXISTS (
    SELECT 1
    FROM sys.extended_properties ep
    INNER JOIN sys.columns c ON ep.major_id = c.object_id AND ep.minor_id = c.column_id
    WHERE c.object_id = OBJECT_ID('dbo.prediction_log')
    AND c.name = 'name'
    AND ep.name = 'MS_Description'
)
BEGIN
    EXEC sp_dropextendedproperty
        @name = N'MS_Description',
        @level0type = N'SCHEMA', @level0name = N'dbo',
        @level1type = N'TABLE', @level1name = N'prediction_log',
        @level2type = N'COLUMN', @level2name = N'name';
    PRINT '已删除字段 name 的旧注释';
END
GO

IF EXISTS (
    SELECT 1
    FROM sys.extended_properties ep
    INNER JOIN sys.columns c ON ep.major_id = c.object_id AND ep.minor_id = c.column_id
    WHERE c.object_id = OBJECT_ID('dbo.prediction_log')
    AND c.name = 'was_main'
    AND ep.name = 'MS_Description'
)
BEGIN
    EXEC sp_dropextendedproperty
        @name = N'MS_Description',
        @level0type = N'SCHEMA', @level0name = N'dbo',
        @level1type = N'TABLE', @level1name = N'prediction_log',
        @level2type = N'COLUMN', @level2name = N'was_main';
    PRINT '已删除字段 was_main 的旧注释';
END
GO

-- 等待一下，确保元数据更新
WAITFOR DELAY '00:00:01';
GO

-- 添加新的注释（使用 TRY-CATCH 处理可能的错误）
BEGIN TRY
    IF COL_LENGTH('dbo.prediction_log', 'code') IS NOT NULL
    BEGIN
        EXEC sp_addextendedproperty
            @name = N'MS_Description',
            @value = N'编码',
            @level0type = N'SCHEMA', @level0name = N'dbo',
            @level1type = N'TABLE', @level1name = N'prediction_log',
            @level2type = N'COLUMN', @level2name = N'code';
        PRINT '✓ 已添加字段注释: code';
    END
END TRY
BEGIN CATCH
    PRINT '⚠ 添加 code 字段注释失败: ' + ERROR_MESSAGE();
END CATCH
GO

BEGIN TRY
    IF COL_LENGTH('dbo.prediction_log', 'name') IS NOT NULL
    BEGIN
        EXEC sp_addextendedproperty
            @name = N'MS_Description',
            @value = N'名称',
            @level0type = N'SCHEMA', @level0name = N'dbo',
            @level1type = N'TABLE', @level1name = N'prediction_log',
            @level2type = N'COLUMN', @level2name = N'name';
        PRINT '✓ 已添加字段注释: name';
    END
END TRY
BEGIN CATCH
    PRINT '⚠ 添加 name 字段注释失败: ' + ERROR_MESSAGE();
END CATCH
GO

BEGIN TRY
    IF COL_LENGTH('dbo.prediction_log', 'was_main') IS NOT NULL
    BEGIN
        EXEC sp_addextendedproperty
            @name = N'MS_Description',
            @value = N'是否为主诊断标识',
            @level0type = N'SCHEMA', @level0name = N'dbo',
            @level1type = N'TABLE', @level1name = N'prediction_log',
            @level2type = N'COLUMN', @level2name = N'was_main';
        PRINT '✓ 已添加字段注释: was_main';
    END
END TRY
BEGIN CATCH
    PRINT '⚠ 添加 was_main 字段注释失败: ' + ERROR_MESSAGE();
END CATCH
GO

PRINT '';
PRINT '========================================';
PRINT '预测日志表字段新增完成！';
PRINT '========================================';

-- 验证字段是否添加成功
SELECT
    COLUMN_NAME AS '字段名',
    DATA_TYPE AS '数据类型',
    CHARACTER_MAXIMUM_LENGTH AS '最大长度',
    IS_NULLABLE AS '允许空值'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'prediction_log'
AND COLUMN_NAME IN ('code', 'name', 'was_main')
ORDER BY ORDINAL_POSITION;
GO
