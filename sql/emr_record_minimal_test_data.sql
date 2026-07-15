-- =====================================================
-- 最小化的EMR记录表结构和测试数据
-- 严格按照SQL语句中的字段，仅包含必要数据
-- =====================================================

USE emrDb
GO

-- 删除已存在的表
IF EXISTS (SELECT * FROM sysobjects WHERE name='CPOE_BRSYK' AND xtype='U')
    DROP TABLE CPOE_BRSYK
GO

IF EXISTS (SELECT * FROM sysobjects WHERE name='EMR_CPOE_BLJLK' AND xtype='U')
    DROP TABLE EMR_CPOE_BLJLK
GO

-- 创建CPOE_BRSYK表（仅包含SQL中使用的字段）
CREATE TABLE CPOE_BRSYK (
    SYXH NVARCHAR(50) NOT NULL PRIMARY KEY,     -- 患者流水号(主键)
    HZXM NVARCHAR(100) NOT NULL,                -- 患者姓名
    EMRXH NVARCHAR(50) NOT NULL                 -- 电子病历序号(关联字段)
)
GO

-- 创建EMR_CPOE_BLJLK表（仅包含SQL中使用的字段）
CREATE TABLE EMR_CPOE_BLJLK (
    EMRXH NVARCHAR(50) NOT NULL,               -- 电子病历序号(外键)
    XH NVARCHAR(50) NOT NULL,                   -- 序号(外键)
    MBKMC NVARCHAR(200) NOT NULL,               -- 病历模板名称
    
    -- 主键定义
    CONSTRAINT PK_EMR_CPOE_BLJLK PRIMARY KEY (EMRXH, XH)
)
GO

-- 添加外键约束
ALTER TABLE EMR_CPOE_BLJLK
ADD CONSTRAINT FK_EMR_CPOE_BLJLK_EMRXH 
    FOREIGN KEY (EMRXH) REFERENCES CPOE_BRSYK(EMRXH)
GO

-- 确保CISDB_DATA数据库存在
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'CISDB_DATA')
BEGIN
    CREATE DATABASE CISDB_DATA
END
GO

-- 在CISDB_DATA中创建EMR_CPOE_BLWJJGNRK表
USE CISDB_DATA
GO

IF EXISTS (SELECT * FROM sysobjects WHERE name='EMR_CPOE_BLWJJGNRK' AND xtype='U')
    DROP TABLE EMR_CPOE_BLWJJGNRK
GO

CREATE TABLE EMR_CPOE_BLWJJGNRK (
    EMRXH NVARCHAR(50) NOT NULL,               -- 电子病历序号(外键)
    BLXH NVARCHAR(50) NOT NULL,                -- 病历序号(外键)
    WJJGMC NVARCHAR(200) NOT NULL,            -- 文件结构名称
    WBNR NVARCHAR(MAX) NULL,                   -- 文本内容
    
    -- 主键定义
    CONSTRAINT PK_EMR_CPOE_BLWJJGNRK PRIMARY KEY (EMRXH, BLXH)
)
GO

-- 切换回emrDb数据库
USE emrDb
GO

-- 插入最小化CPOE_BRSYK数据
INSERT INTO CPOE_BRSYK (SYXH, HZXM, EMRXH) VALUES 
    (N'PAT001', N'张三', N'EMR001'),
    (N'PAT002', N'李四', N'EMR002'),
    (N'PAT003', N'王五', N'EMR003')
GO

-- 插入最小化EMR_CPOE_BLJLK数据
INSERT INTO EMR_CPOE_BLJLK (EMRXH, XH, MBKMC) VALUES 
    (N'EMR001', N'XH001', N'入院记录'),
    (N'EMR001', N'XH002', N'出院记录'),
    (N'EMR002', N'XH003', N'入院记录'),
    (N'EMR002', N'XH004', N'手术记录'),
    (N'EMR003', N'XH005', N'入院记录'),
    (N'EMR003', N'XH006', N'死亡记录')
GO

-- 插入最小化EMR_CPOE_BLWJJGNRK数据
USE CISDB_DATA
GO

INSERT INTO EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR) VALUES 
    (N'EMR001', N'XH001', N'入院记录', N'患者张三，男，45岁，因胸闷入院...'),
    (N'EMR001', N'XH002', N'出院记录', N'患者张三经治疗好转，今日出院...'),
    (N'EMR002', N'XH003', N'入院记录', N'患者李四，女，32岁，因腹痛入院...'),
    (N'EMR002', N'XH004', N'手术记录', N'患者李四行腹腔镜下阑尾切除术...'),
    (N'EMR003', N'XH005', N'入院记录', N'患者王五，男，67岁，因呼吸困难入院...'),
    (N'EMR003', N'XH006', N'死亡记录', N'患者王五于2023-06-15 10:30宣告临床死亡...')
GO

-- 切换回emrDb数据库
USE emrDb
GO

-- 验证查询测试
PRINT '数据验证：'
SELECT 'CPOE_BRSYK' AS 表名, COUNT(*) AS 记录数 FROM CPOE_BRSYK
UNION ALL
SELECT 'EMR_CPOE_BLJLK' AS 表名, COUNT(*) AS 记录数 FROM EMR_CPOE_BLJLK
GO

-- 执行原始SQL语句测试
PRINT '执行原始SQL语句测试：'
DECLARE @sql NVARCHAR(MAX)
SET @sql = N'
SELECT DISTINCT
    sy.SYXH, 
    sy.HZXM, 
    a.MBKMC, 
    b.WJJGMC, 
    b.WBNR 
FROM CPOE_BRSYK sy (NOLOCK)
INNER JOIN EMR_CPOE_BLJLK a (NOLOCK) ON sy.EMRXH = a.EMRXH
INNER JOIN CISDB_DATA.dbo.EMR_CPOE_BLWJJGNRK b (NOLOCK) ON a.EMRXH = b.EMRXH AND a.XH = b.BLXH
WHERE (a.MBKMC LIKE N''%入院记录%'' OR a.MBKMC LIKE N''%出院记录%'' OR a.MBKMC LIKE N''%手术记录%'' OR a.MBKMC LIKE N''%死亡记录%'')
AND sy.SYXH IN (N''PAT001'', N''PAT003'')
ORDER BY sy.SYXH, a.MBKMC'

EXEC sp_executesql @sql
GO