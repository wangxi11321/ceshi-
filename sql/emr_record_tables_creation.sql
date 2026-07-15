-- =====================================================
-- 严格按照EmrRecordMapper.xml中的SQL语句创建表结构
-- 涉及的表：CPOE_BRSYK, EMR_CPOE_BLJLK, EMR_CPOE_BLWJJGNRK
-- 创建时间: 2025-12-11
-- =====================================================

USE emrDb
GO

-- =====================================================
-- 1. 创建CPOE_BRSYK表 (患者基本信息表)
-- 包含字段：SYXH, HZXM, EMRXH
-- =====================================================
IF EXISTS (SELECT * FROM sysobjects WHERE name='CPOE_BRSYK' AND xtype='U')
    DROP TABLE CPOE_BRSYK
GO

CREATE TABLE CPOE_BRSYK (
    SYXH NVARCHAR(50) NOT NULL PRIMARY KEY,     -- 患者流水号(主键)
    HZXM NVARCHAR(100) NOT NULL,                -- 患者姓名
    EMRXH NVARCHAR(50) NOT NULL                 -- 电子病历序号(关联字段)
)
GO

-- =====================================================
-- 2. 创建EMR_CPOE_BLJLK表 (病历记录链接表)
-- 包含字段：EMRXH, XH, MBKMC
-- =====================================================
IF EXISTS (SELECT * FROM sysobjects WHERE name='EMR_CPOE_BLJLK' AND xtype='U')
    DROP TABLE EMR_CPOE_BLJLK
GO

CREATE TABLE EMR_CPOE_BLJLK (
    EMRXH NVARCHAR(50) NOT NULL,               -- 电子病历序号(外键)
    XH NVARCHAR(50) NOT NULL,                   -- 序号(外键)
    MBKMC NVARCHAR(200) NOT NULL,               -- 病历模板名称
    
    -- 主键定义
    CONSTRAINT PK_EMR_CPOE_BLJLK PRIMARY KEY (EMRXH, XH)
)
GO

-- =====================================================
-- 3. 创建EMR_CPOE_BLWJJGNRK表 (病历文件结构内容表)
-- 包含字段：EMRXH, BLXH, WJJGMC, WBNR
-- 注意：此表位于CISDB_DATA数据库中
-- =====================================================

-- 首先检查CISDB_DATA数据库是否存在，不存在则创建
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'CISDB_DATA')
BEGIN
    CREATE DATABASE CISDB_DATA
END
GO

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

-- =====================================================
-- 4. 创建外键约束
-- =====================================================

-- CPOE_BRSYK -> EMR_CPOE_BLJLK
ALTER TABLE EMR_CPOE_BLJLK
ADD CONSTRAINT FK_EMR_CPOE_BLJLK_EMRXH 
    FOREIGN KEY (EMRXH) REFERENCES CPOE_BRSYK(EMRXH)
GO

-- 注意：EMR_CPOE_BLJLK -> EMR_CPOE_BLWJJGNRK 的外键关系
-- 由于这两个表位于不同数据库，无法直接创建外键约束
-- 但在应用逻辑中需要保持数据一致性

-- =====================================================
-- 5. 插入测试数据
-- =====================================================

-- 5.1 插入CPOE_BRSYK测试数据
PRINT '开始插入CPOE_BRSYK测试数据...'
INSERT INTO CPOE_BRSYK (SYXH, HZXM, EMRXH) VALUES 
    ('PAT001', '张三', 'EMR001'),
    ('PAT002', '李四', 'EMR002'),
    ('PAT003', '王五', 'EMR003'),
    ('PAT004', '赵六', 'EMR004'),
    ('PAT005', '钱七', 'EMR005')
PRINT '已插入 ' + CAST(@@ROWCOUNT AS VARCHAR) + ' 条CPOE_BRSYK数据'
GO

-- 5.2 插入EMR_CPOE_BLJLK测试数据
PRINT '开始插入EMR_CPOE_BLJLK测试数据...'
INSERT INTO EMR_CPOE_BLJLK (EMRXH, XH, MBKMC) VALUES 
    ('EMR001', 'XH001', '入院记录'),
    ('EMR001', 'XH002', '出院记录'),
    ('EMR002', 'XH003', '入院记录'),
    ('EMR002', 'XH004', '手术记录'),
    ('EMR003', 'XH005', '入院记录'),
    ('EMR003', 'XH006', '出院记录'),
    ('EMR003', 'XH007', '死亡记录'),
    ('EMR004', 'XH008', '入院记录'),
    ('EMR004', 'XH009', '手术记录'),
    ('EMR005', 'XH010', '入院记录')
PRINT '已插入 ' + CAST(@@ROWCOUNT AS VARCHAR) + ' 条EMR_CPOE_BLJLK数据'
GO

-- 5.3 插入EMR_CPOE_BLWJJGNRK测试数据
PRINT '开始插入EMR_CPOE_BLWJJGNRK测试数据...'
USE CISDB_DATA
GO

INSERT INTO EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR) VALUES 
    ('EMR001', 'XH001', '入院记录', '患者张三，男，45岁，因胸闷入院...'),
    ('EMR001', 'XH002', '出院记录', '患者张三经治疗好转，今日出院...'),
    ('EMR002', 'XH003', '入院记录', '患者李四，女，32岁，因腹痛入院...'),
    ('EMR002', 'XH004', '手术记录', '患者李四行腹腔镜下阑尾切除术...'),
    ('EMR003', 'XH005', '入院记录', '患者王五，男，67岁，因呼吸困难入院...'),
    ('EMR003', 'XH006', '出院记录', '患者王五经治疗无效，家属要求出院...'),
    ('EMR003', 'XH007', '死亡记录', '患者王五于2023-06-15 10:30宣告临床死亡...'),
    ('EMR004', 'XH008', '入院记录', '患者赵六，女，28岁，因外伤入院...'),
    ('EMR004', 'XH009', '手术记录', '患者赵六行清创缝合术...'),
    ('EMR005', 'XH010', '入院记录', '患者钱七，男，55岁，因头晕入院...')
PRINT '已插入 ' + CAST(@@ROWCOUNT AS VARCHAR) + ' 条EMR_CPOE_BLWJJGNRK数据'
GO

-- 切换回emrDb数据库
USE emrDb
GO

-- =====================================================
-- 6. 数据验证
-- =====================================================
PRINT '数据验证结果：'
PRINT '====================================='

-- 统计各表数据量
SELECT 'CPOE_BRSYK' AS 表名, COUNT(*) AS 记录数 FROM CPOE_BRSYK
UNION ALL
SELECT 'EMR_CPOE_BLJLK' AS 表名, COUNT(*) AS 记录数 FROM EMR_CPOE_BLJLK
GO

-- 跨数据库查询EMR_CPOE_BLWJJGNRK数据量
DECLARE @sql NVARCHAR(MAX)
SET @sql = N'SELECT ''EMR_CPOE_BLWJJGNRK'' AS 表名, COUNT(*) AS 记录数 FROM CISDB_DATA.dbo.EMR_CPOE_BLWJJGNRK'
EXEC sp_executesql @sql
GO

-- =====================================================
-- 7. 查询测试用例 - 严格按照提供的SQL结构
-- =====================================================
PRINT '查询测试用例：'
PRINT '====================================='

-- 测试用例: 根据患者ID列表查询电子病历记录
PRINT '测试用例: 根据患者ID列表查询电子病历记录 (PAT001, PAT003, PAT005)'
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
WHERE (a.MBKMC LIKE ''%入院记录%'' OR a.MBKMC LIKE ''%出院记录%'' OR a.MBKMC LIKE ''%手术记录%'' OR a.MBKMC LIKE ''%死亡记录%'')
AND sy.SYXH IN (''PAT001'', ''PAT003'', ''PAT005'')
ORDER BY sy.SYXH, a.MBKMC'

EXEC sp_executesql @sql
GO

PRINT CHAR(13) + '====================================='
PRINT '所有测试完成！数据库已准备就绪。'