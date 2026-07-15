-- 医疗记录系统 - H2内存数据库初始化脚本（基于真实数据结构）
-- 用途：本地开发环境，完全离线开发
-- 创建时间：2026-04-09
-- 兼容模式：SQL Server
-- 数据来源：基于medical-records-2024-02.json真实数据结构
-- 注意：H2不支持schema名称中含点号，因此使用下划线替代

-- 设置H2兼容模式
SET MODE MSSQLServer;

-- 删除旧的schema(如果存在),确保每次都是全新创建
DROP SCHEMA IF EXISTS "CISDB_dbo" CASCADE;
DROP SCHEMA IF EXISTS "u_medcardV10_dbo" CASCADE;
DROP SCHEMA IF EXISTS "MIIS6_0_dbo" CASCADE;
DROP SCHEMA IF EXISTS "RMIIS50_dbo" CASCADE;
DROP SCHEMA IF EXISTS "CISDB_DATA_dbo" CASCADE;
DROP SCHEMA IF EXISTS dbo CASCADE;

-- 创建所需的schema(H2不支持点号,使用下划线替代)
CREATE SCHEMA "CISDB_dbo";
CREATE SCHEMA "u_medcardV10_dbo";
CREATE SCHEMA "MIIS6_0_dbo";
CREATE SCHEMA "RMIIS50_dbo";
CREATE SCHEMA "CISDB_DATA_dbo";
CREATE SCHEMA dbo;

-- =============================================
-- 创建基础表结构
-- =============================================

-- 1. 患者基本信息表 (CPOE_BRSYK)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".CPOE_BRSYK (
    SYXH NVARCHAR(50) PRIMARY KEY,          -- 住院序号
    BLH NVARCHAR(50),                        -- 病历号
    EMRXH NVARCHAR(50),                      -- 病历序号(用于关联病历记录)
    HZXM NVARCHAR(100),                      -- 患者姓名
    SEX NVARCHAR(10),                        -- 性别
    BIRTH TIMESTAMP,                         -- 出生日期
    XSNL NVARCHAR(20),                       -- 年龄
    RYKSDM NVARCHAR(50),                     -- 入院科室代码
    KSMC NVARCHAR(100),                      -- 科室名称
    BQDM NVARCHAR(50),                       -- 床位号
    RYRQ TIMESTAMP,                          -- 入院日期
    CYRQ TIMESTAMP,                          -- 出院日期
    BRZT NVARCHAR(10),                       -- 患者状态
    GDSJ TIMESTAMP DEFAULT CURRENT_TIMESTAMP -- 归档时间
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_CPOE_BRSYK_RYRQ ON "CISDB_dbo".CPOE_BRSYK(RYRQ);
CREATE INDEX IF NOT EXISTS IDX_CPOE_BRSYK_CYRQ ON "CISDB_dbo".CPOE_BRSYK(CYRQ);

-- 2. 科室信息表 (EMR_SYS_KSBMK)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".EMR_SYS_KSBMK (
    ID NVARCHAR(50) PRIMARY KEY,             -- 科室ID
    NAME NVARCHAR(100),                      -- 科室名称
    CODE NVARCHAR(50),                       -- 科室代码
    TYPE NVARCHAR(50),                       -- 科室类型
    STATUS NVARCHAR(10)                      -- 状态
);

-- 3. 诊断信息表 (vw_icde_yy)
CREATE TABLE IF NOT EXISTS "u_medcardV10_dbo".vw_icde_yy (
    patid NVARCHAR(50),                      -- 患者ID
    PatNo NVARCHAR(50),                      -- 患者编号
    IcdeType INT,                            -- ICD编码类型
    IcdeNumb INT,                            -- ICD编码序号
    IcdeCode NVARCHAR(50),                   -- ICD编码
    IcdeName NVARCHAR(255),                  -- ICD名称
    IsRegist INT                             -- 是否注册
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_vw_icde_yy_patid ON "u_medcardV10_dbo".vw_icde_yy(patid);

-- 4. 医嘱表 (BQ_LSYZK - 临时医嘱)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".BQ_LSYZK (
    syxh NVARCHAR(50),                       -- 患者ID
    ypmc NVARCHAR(255),                      -- 药品名称
    lrrq TIMESTAMP,                          -- 录入日期
    yzzt INT,                                -- 医嘱状态
    yzlb NVARCHAR(10),                       -- 医嘱类别
    yznr NVARCHAR(MAX)                       -- 医嘱内容
);

-- 5. 医嘱表 (VW_LSYZK - 临时医嘱视图)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".VW_LSYZK (
    syxh NVARCHAR(50),
    ypmc NVARCHAR(255),
    lrrq TIMESTAMP,
    yzzt INT,
    yzlb NVARCHAR(10),
    yznr NVARCHAR(MAX)
);

-- 6. 医嘱表 (VW_CQYZK - 长期医嘱视图)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".VW_CQYZK (
    syxh NVARCHAR(50),
    ypmc NVARCHAR(255),
    lrrq TIMESTAMP,
    yzzt INT,
    yzlb NVARCHAR(10),
    yznr NVARCHAR(MAX)
);

-- 7. 医嘱表 (BQ_CQYZK - 长期医嘱)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".BQ_CQYZK (
    syxh NVARCHAR(50),
    ypmc NVARCHAR(255),
    lrrq TIMESTAMP,
    yzzt INT,
    yzlb NVARCHAR(10),
    yznr NVARCHAR(MAX)
);

-- 8. 检验订单表 (Orders)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".Orders (
    Queryid NVARCHAR(50) PRIMARY KEY,        -- 查询ID
    SpecimenType NVARCHAR(100),              -- 标本类型
    OrderType NVARCHAR(50),                  -- 订单类型
    ExamItemsMem NVARCHAR(255),              -- 检查项目备注
    actionmem NVARCHAR(50),                  -- 操作人(患者ID)
    PatientId NVARCHAR(50)                   -- 患者ID
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_Orders_actionmem ON "CISDB_dbo".Orders(actionmem);

-- 9. 检验结果表 (ExamResult)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".ExamResult (
    Queryid NVARCHAR(50),                    -- 查询ID
    ItemId NVARCHAR(50),                     -- 项目ID
    ItemCName NVARCHAR(255),                 -- 项目中文名
    ItemEName NVARCHAR(255),                 -- 项目英文名
    itemunit NVARCHAR(50),                   -- 单位
    Value_1 NVARCHAR(255),                   -- 结果1
    Value_2 NVARCHAR(255),                   -- 结果2
    Value_3 NVARCHAR(255),                   -- 结果3
    Value_4 NVARCHAR(255),                   -- 结果4
    Value_5 NVARCHAR(255),                   -- 结果5
    Valueflag NVARCHAR(50),                  -- 值标志
    referprint NVARCHAR(255)                 -- 参考值
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_ExamResult_Queryid ON "CISDB_dbo".ExamResult(Queryid);

-- 10. 检验报告表 (ExamReport)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".ExamReport (
    QueryId NVARCHAR(50) PRIMARY KEY,        -- 查询ID
    approveStatues NVARCHAR(10),             -- 审核状态
    isGerm NVARCHAR(10),                     -- 是否细菌
    ExamineResult NVARCHAR(MAX),             -- 检查结果
    positive INT,                            -- 阳性标志
    ExamItem NVARCHAR(255),                  -- 检查项目
    ApproveDate TIMESTAMP                    -- 审核日期
);

-- 11. 检查报告相关表 (在 MIIS6_0_dbo 和 RMIIS50_dbo schema中)

-- 11.1 MIIS6.0 检查报告列表
CREATE TABLE IF NOT EXISTS "MIIS6_0_dbo".ris_list (
    cureNo NVARCHAR(50),                     -- 治疗号
    ApplyNo NVARCHAR(50) PRIMARY KEY,        -- 申请号
    ReportID NVARCHAR(50),                   -- 报告ID
    ReportTime TIMESTAMP,                    -- 报告时间
    DeleteFlag NVARCHAR(10),                 -- 删除标志
    Status NVARCHAR(10)                      -- 状态
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_MIIS6_ris_list_cureNo ON "MIIS6_0_dbo".ris_list(cureNo);

-- 11.2 MIIS6.0 检查设备表
CREATE TABLE IF NOT EXISTS "MIIS6_0_dbo".Instrument (
    InstID NVARCHAR(50) PRIMARY KEY,         -- 设备ID
    InstName NVARCHAR(255)                   -- 设备名称
);

-- 11.3 MIIS6.0 检查结果表
CREATE TABLE IF NOT EXISTS "MIIS6_0_dbo".RIS_Result (
    ApplyNo NVARCHAR(50),                    -- 申请号
    ItemCode NVARCHAR(50),                   -- 项目代码
    ItemResult NVARCHAR(MAX)                 -- 项目结果
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_MIIS6_RIS_Result_ApplyNo ON "MIIS6_0_dbo".RIS_Result(ApplyNo);

-- 11.4 RMIIS50 检查报告列表
CREATE TABLE IF NOT EXISTS "RMIIS50_dbo".ris_list (
    cureNo NVARCHAR(50),                     -- 治疗号
    ApplyNo NVARCHAR(50) PRIMARY KEY,        -- 申请号
    ReportID NVARCHAR(50),                   -- 报告ID
    ReportTime TIMESTAMP,                    -- 报告时间
    DeleteFlag NVARCHAR(10),                 -- 删除标志
    Status NVARCHAR(10)                      -- 状态
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_RMIIS50_ris_list_cureNo ON "RMIIS50_dbo".ris_list(cureNo);

-- 11.5 RMIIS50 检查设备表
CREATE TABLE IF NOT EXISTS "RMIIS50_dbo".Instrument (
    InstID NVARCHAR(50) PRIMARY KEY,         -- 设备ID
    InstName NVARCHAR(255)                   -- 设备名称
);

-- 11.6 RMIIS50 检查结果表
CREATE TABLE IF NOT EXISTS "RMIIS50_dbo".RIS_Result (
    ApplyNo NVARCHAR(50),                    -- 申请号
    ItemCode NVARCHAR(50),                   -- 项目代码
    ItemResult NVARCHAR(MAX)                 -- 项目结果
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_RMIIS50_RIS_Result_ApplyNo ON "RMIIS50_dbo".RIS_Result(ApplyNo);

-- 14. 病历卡片基础表 (t_dmr_card_base)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".t_dmr_card_base (
    PatId NVARCHAR(50) PRIMARY KEY,          -- 患者ID
    ExtNo NVARCHAR(50)                       -- 外部编号
);

-- 14. 手术操作表 (SS_SSDJK - 手术登记)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".SS_SSDJK (
    syxh NVARCHAR(50),                       -- 患者ID
    blh NVARCHAR(50),                        -- 病历号
    ssdm NVARCHAR(50),                       -- 手术代码
    ssmc NVARCHAR(255),                      -- 手术名称
    djrq TIMESTAMP,                          -- 登记日期
    mzmc NVARCHAR(100)                       -- 门诊名称
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_SS_SSDJK_syxh ON "CISDB_dbo".SS_SSDJK(syxh);

-- 15. 病历卡片基础表 (T_dmr_card_base)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".T_dmr_card_base (
    PatId NVARCHAR(50) PRIMARY KEY,          -- 患者ID
    ExtNo NVARCHAR(50),                      -- 扩展号
    Hzxm NVARCHAR(100),                      -- 患者姓名
    Ryrq TIMESTAMP,                          -- 入院日期
    Cyrq TIMESTAMP                           -- 出院日期
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_T_dmr_card_base_PatId ON "CISDB_dbo".T_dmr_card_base(PatId);

-- 16. 病历卡片ICPM表 (T_dmr_card_icpm)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".T_dmr_card_icpm (
    patid NVARCHAR(50),                      -- 患者ID
    OperNumb INT,                            -- 手术序号
    OperIcpm NVARCHAR(50),                   -- 手术ICPM编码
    OperName NVARCHAR(255),                  -- 手术名称
    OperDate TIMESTAMP                       -- 手术日期
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_T_dmr_card_icpm_patid ON "CISDB_dbo".T_dmr_card_icpm(patid);

-- 16. 手术名称库表 (SS_SSMZK)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".SS_SSMZK (
    id NVARCHAR(50) PRIMARY KEY,             -- ID
    djdm NVARCHAR(50),                       -- 等级代码
    djmc NVARCHAR(100),                      -- 等级名称
    memo NVARCHAR(MAX),                      -- 备注
    OperType NVARCHAR(50)                    -- 手术类型
);

-- 16.5 手术登记表 (SS_SSDJK)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".SS_SSDJK (
    syxh NVARCHAR(50),                       -- 患者ID
    blh NVARCHAR(50),                        -- 病历号
    ssdm NVARCHAR(50),                       -- 手术代码
    ssmc NVARCHAR(255),                      -- 手术名称
    djrq TIMESTAMP,                          -- 登记日期
    mzmc NVARCHAR(100)                       -- 门诊名称
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_SS_SSDJK_syxh ON "CISDB_dbo".SS_SSDJK(syxh);

-- 17. 患者视图 (VW_BRSYK)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".VW_BRSYK (
    syxh NVARCHAR(50) PRIMARY KEY,           -- 患者ID
    blh NVARCHAR(50),                        -- 病历号
    hzxm NVARCHAR(100),                      -- 患者姓名
    ryrq TIMESTAMP,                          -- 入院日期
    cyrq TIMESTAMP,                          -- 出院日期
    brzt NVARCHAR(10)                        -- 患者状态
);

-- 18. 患者诊断视图 (VW_BRZDQK)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".VW_BRZDQK (
    syxh NVARCHAR(50),                       -- 患者ID
    zdlb INT,                                -- 诊断类别
    zdlx NVARCHAR(50),                       -- 诊断类型
    zddm NVARCHAR(50),                       -- 诊断代码
    zdmc NVARCHAR(255)                       -- 诊断名称
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_VW_BRZDQK_syxh ON "CISDB_dbo".VW_BRZDQK(syxh);

-- 19. 病历记录相关表 (EMR_CPOE_BLJLK)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".EMR_CPOE_BLJLK (
    EMRXH NVARCHAR(50),
    XH NVARCHAR(50)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_EMR_CPOE_BLJLK_EMRXH ON "CISDB_dbo".EMR_CPOE_BLJLK(EMRXH);

-- 20. 病历记录相关表 (EMR_CPOE_BLWJJGNRK)
CREATE TABLE IF NOT EXISTS "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (
    EMRXH NVARCHAR(50),
    BLXH NVARCHAR(50),
    WJJGMC NVARCHAR(255),
    WBNR NVARCHAR(MAX),
    MBKMC NVARCHAR(255)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_EMR_CPOE_BLWJJGNRK_EMRXH ON "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK(EMRXH);

-- 21. 病历记录相关表 (EMR_CPOE_BLBCJLK)
CREATE TABLE IF NOT EXISTS "CISDB_dbo".EMR_CPOE_BLBCJLK (
    EMRXH NVARCHAR(50),
    XH NVARCHAR(50)
);

-- 22. 检查报告表 (RIS_List) - 用于PathologyReportMapper
CREATE TABLE IF NOT EXISTS dbo.RIS_List (
    cureNo NVARCHAR(50),
    ApplyNo NVARCHAR(50) PRIMARY KEY,
    ReportID NVARCHAR(50),
    ReportTime TIMESTAMP,
    DeleteFlag NVARCHAR(10),
    Status NVARCHAR(10)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS IDX_RIS_List_cureNo ON dbo.RIS_List(cureNo);

-- =============================================
-- 插入测试数据（基于真实数据结构）
-- =============================================

-- 插入科室数据
INSERT INTO "CISDB_dbo".EMR_SYS_KSBMK (ID, NAME, CODE, TYPE, STATUS) VALUES
('KS001', '二部心血管内科', 'XBNK', 'CLINICAL', '1'),
('KS002', '消化内科', 'XHNK', 'CLINICAL', '1'),
('KS003', '神经内科', 'SJK', 'CLINICAL', '1'),
('KS004', '呼吸内科', 'HXNK', 'CLINICAL', '1'),
('KS005', '外科', 'WK', 'CLINICAL', '1');

-- 插入患者数据（基于真实数据格式）
INSERT INTO "CISDB_dbo".CPOE_BRSYK (SYXH, BLH, EMRXH, HZXM, SEX, BIRTH, XSNL, RYKSDM, KSMC, BQDM, RYRQ, CYRQ, BRZT) VALUES
('901635', '1179141', '901635', '王朔02', '男', '1925-01-01', '97岁', 'KS001', '二部心血管内科', 'A101', '2022-10-09', '2022-10-24', '3'),
('901636', '1179142', '901636', '张三', '女', '1998-05-15', '28岁', 'KS002', '消化内科', 'B202', '2025-12-20', '2025-12-25', '3'),
('901637', '1179143', '901637', '李四', '男', '1981-10-20', '45岁', 'KS003', '神经内科', 'C303', '2026-04-03', '2026-04-07', '3'),
('901638', '1179144', '901638', '王五', '女', '1975-03-10', '51岁', 'KS004', '呼吸内科', 'D404', '2026-03-28', '2026-04-01', '2'),
('901639', '1179145', '901639', '赵六', '男', '1988-07-25', '38岁', 'KS005', '外科', 'E505', '2026-04-04', '2026-04-08', '8');

-- 插入患者视图数据
INSERT INTO "CISDB_dbo".VW_BRSYK (syxh, blh, hzxm, ryrq, cyrq, brzt) VALUES
('901635', '1179141', '王朔02', '2022-10-09', '2022-10-24', '3'),
('901636', '1179142', '张三', '2025-12-20', '2025-12-25', '3'),
('901637', '1179143', '李四', '2026-04-03', '2026-04-07', '3'),
('901638', '1179144', '王五', '2026-03-28', '2026-04-01', '2'),
('901639', '1179145', '赵六', '2026-04-04', '2026-04-08', '8');

-- 插入诊断数据（基于真实数据格式）
INSERT INTO "u_medcardV10_dbo".vw_icde_yy (patid, PatNo, IcdeType, IcdeNumb, IcdeCode, IcdeName, IsRegist) VALUES
-- 王朔02的诊断数据
('901635', '1179141', 31, 1, 'F03.x01', '老年性痴呆', 1),
('901635', '1179141', 32, 1, 'I63.905', '多发性脑梗死', 1),
('901635', '1179141', 32, 2, 'R40.100x003', '浅昏迷', 1),
('901635', '1179141', 32, 3, 'I50.9', '心力衰竭', 1),
('901635', '1179141', 32, 4, 'J18.9', '肺炎', 1),
-- 张三的诊断数据
('901636', '1179142', 31, 1, 'K63.5', '结肠息肉', 1),
('901636', '1179142', 32, 1, 'K29.5', '糜烂性胃炎', 1),
('901636', '1179142', 32, 2, 'K63.8', '结肠炎', 1),
-- 李四的诊断数据
('901637', '1179143', 31, 1, 'G93.1', '脑震荡', 1),
-- 王五的诊断数据
('901638', '1179144', 31, 1, 'J06.9', '上呼吸道感染', 1),
-- 赵六的诊断数据
('901639', '1179145', 31, 1, 'S72.0', '股骨颈骨折', 1);

-- 插入患者诊断视图数据
INSERT INTO "CISDB_dbo".VW_BRZDQK (syxh, zdlb, zdlx, zddm, zdmc) VALUES
('901635', 2, '出院诊断', 'F03.x01', '老年性痴呆'),
('901635', 2, '出院诊断', 'I63.905', '多发性脑梗死'),
('901635', 2, '出院诊断', 'R40.100x003', '浅昏迷'),
('901635', 2, '出院诊断', 'I50.9', '心力衰竭'),
('901635', 2, '出院诊断', 'J18.9', '肺炎'),
('901636', 2, '出院诊断', 'K63.5', '结肠息肉'),
('901636', 2, '出院诊断', 'K29.5', '糜烂性胃炎'),
('901636', 2, '出院诊断', 'K63.8', '结肠炎'),
('901637', 2, '出院诊断', 'G93.1', '脑震荡'),
('901638', 2, '出院诊断', 'J06.9', '上呼吸道感染'),
('901639', 2, '出院诊断', 'S72.0', '股骨颈骨折');

-- 插入医嘱数据
INSERT INTO "CISDB_dbo".BQ_LSYZK (syxh, ypmc, lrrq, yzzt, yzlb, yznr) VALUES
('901635', '阿司匹林肠溶片', '2022-10-09', 2, '0', '阿司匹林肠溶片 100mg 口服 每日一次'),
('901635', '血常规', '2022-10-09', 2, '2', '血常规检查'),
('901636', '裸花紫珠胶囊', '2025-12-20', 2, '0', '裸花紫珠胶囊 0.5g 口服 每日三次'),
('901636', '双歧杆菌四联活菌片', '2025-12-20', 2, '0', '双歧杆菌四联活菌片 1.5g 口服 每日三次'),
('901636', '康复新液', '2025-12-20', 2, '0', '康复新液 10ml 口服 每日三次'),
('901637', '甘露醇注射液', '2026-04-03', 2, '0', '甘露醇注射液 250ml 静脉滴注 每日两次'),
('901638', '阿莫西林胶囊', '2026-03-28', 2, '0', '阿莫西林胶囊 0.5g 口服 每日三次'),
('901639', '布洛芬缓释胶囊', '2026-04-04', 2, '0', '布洛芬缓释胶囊 0.3g 口服 每日两次');

-- 插入临时医嘱视图数据
INSERT INTO "CISDB_dbo".VW_LSYZK (syxh, ypmc, lrrq, yzzt, yzlb, yznr) VALUES
('901635', '心电图', '2022-10-09', 2, '2', '心电图检查'),
('901635', '头颅CT', '2022-10-09', 2, '2', '头颅CT检查'),
('901636', '凝血检验', '2025-12-20', 2, '2', '凝血检验'),
('901636', '生化检验', '2025-12-20', 2, '2', '生化检验'),
('901636', '尿常规', '2025-12-21', 2, '2', '尿常规检验'),
('901637', '核医学检验', '2026-04-03', 2, '2', '核医学检验'),
('901638', '胸部X光', '2026-03-28', 2, '2', '胸部X光检查'),
('901639', '患肢X光', '2026-04-04', 2, '2', '患肢X光检查');

-- 插入长期医嘱视图数据
INSERT INTO "CISDB_dbo".VW_CQYZK (syxh, ypmc, lrrq, yzzt, yzlb, yznr) VALUES
('901635', '硝苯地平控释片', '2022-10-09', 4, '0', '硝苯地平控释片 30mg 口服 每日一次'),
('901635', '美托洛尔片', '2022-10-09', 4, '0', '美托洛尔片 25mg 口服 每日两次'),
('901636', '奥美拉唑肠溶胶囊', '2025-12-20', 4, '0', '奥美拉唑肠溶胶囊 20mg 口服 每日一次'),
('901637', '胞磷胆碱钠胶囊', '2026-04-03', 4, '0', '胞磷胆碱钠胶囊 0.2g 口服 每日三次'),
('901638', '盐酸氨溴索口服溶液', '2026-03-28', 4, '0', '盐酸氨溴索口服溶液 10ml 口服 每日三次'),
('901639', '接骨七厘片', '2026-04-04', 4, '0', '接骨七厘片 1.5g 口服 每日三次');

-- 插入长期医嘱数据
INSERT INTO "CISDB_dbo".BQ_CQYZK (syxh, ypmc, lrrq, yzzt, yzlb, yznr) VALUES
('901635', '尼莫地平片', '2022-10-09', 4, '0', '尼莫地平片 30mg 口服 每日三次'),
('901636', '多潘立酮片', '2025-12-20', 4, '0', '多潘立酮片 10mg 口服 每日三次'),
('901636', '铝碳酸镁片', '2025-12-20', 4, '0', '铝碳酸镁片 1g 咀嚼 每日三次'),
('901637', '尼莫地平片', '2026-04-03', 4, '0', '尼莫地平片 30mg 口服 每日三次'),
('901638', '复方甘草口服溶液', '2026-03-28', 4, '0', '复方甘草口服溶液 10ml 口服 每日三次'),
('901639', '云南白药胶囊', '2026-04-04', 4, '0', '云南白药胶囊 0.5g 口服 每日四次');

-- 插入检验订单数据
INSERT INTO "CISDB_dbo".Orders (Queryid, SpecimenType, OrderType, ExamItemsMem, actionmem, PatientId) VALUES
('Q001', '血液', '住院', '血常规检查', '901635', '901635'),
('Q002', '血液', '住院', '生化检查', '901635', '901635'),
('Q003', '血液', '住院', '凝血检验', '901636', '901636'),
('Q004', '血液', '住院', '生化检验', '901636', '901636'),
('Q005', '尿液', '住院', '尿常规检验', '901636', '901636'),
('Q006', '血液', '住院', '核医学检验', '901637', '901637'),
('Q007', '血液', '住院', '血常规检查', '901638', '901638'),
('Q008', '血液', '住院', '血常规检查', '901639', '901639');

-- 插入检验结果数据
INSERT INTO "CISDB_dbo".ExamResult (Queryid, ItemId, ItemCName, ItemEName, itemunit, Value_1, Value_2, Value_3, Value_4, Value_5, Valueflag, referprint) VALUES
('Q001', '001', '白细胞计数', 'WBC', '10^9/L', '6.5', '', '', '', '', '↑', '4.0-10.0'),
('Q001', '002', '红细胞计数', 'RBC', '10^12/L', '4.5', '', '', '', '', '', '4.0-5.5'),
('Q001', '003', '血红蛋白', 'HGB', 'g/L', '135', '', '', '', '', '', '120-160'),
('Q002', '004', '空腹血糖', 'FPG', 'mmol/L', '5.8', '', '', '', '', '', '3.9-6.1'),
('Q002', '005', '总胆固醇', 'TC', 'mmol/L', '4.2', '', '', '', '', '', '2.8-5.2'),
('Q003', '006', '凝血酶原时间', 'PT', '秒', '12.5', '', '', '', '', '', '11-13.5'),
('Q004', '007', '谷丙转氨酶', 'ALT', 'U/L', '35', '', '', '', '', '', '0-40'),
('Q004', '008', '谷草转氨酶', 'AST', 'U/L', '30', '', '', '', '', '', '0-40'),
('Q005', '009', '尿蛋白', 'PRO', '', '阳性', '', '', '', '', '阳性', '阴性'),
('Q005', '010', '尿糖', 'GLU', '', '阴性', '', '', '', '', '', '阴性'),
('Q006', '011', '肿瘤标志物', 'CEA', 'ng/mL', '6.5', '', '', '', '', '↑', '0-5.0'),
('Q007', '001', '白细胞计数', 'WBC', '10^9/L', '7.2', '', '', '', '', '', '4.0-10.0'),
('Q007', '002', '红细胞计数', 'RBC', '10^12/L', '4.8', '', '', '', '', '', '4.0-5.5'),
('Q008', '001', '白细胞计数', 'WBC', '10^9/L', '8.1', '', '', '', '', '', '4.0-10.0');

-- 插入检验报告数据
INSERT INTO "CISDB_dbo".ExamReport (QueryId, approveStatues, isGerm, ExamineResult, positive, ExamItem, ApproveDate) VALUES
('Q001', '1', '0', '血常规检查结果正常', 0, '血常规', '2022-10-09'),
('Q002', '1', '0', '生化检查结果正常', 0, '生化', '2022-10-09'),
('Q003', '1', '0', '凝血功能正常', 0, '凝血检验', '2025-12-20'),
('Q004', '1', '0', '肝功能正常', 0, '生化检验', '2025-12-20'),
('Q005', '1', '0', '尿常规检查结果正常', 0, '尿常规', '2025-12-21'),
('Q006', '1', '0', '肿瘤标志物在正常范围内', 0, '核医学检验', '2026-04-03'),
('Q007', '1', '0', '血常规检查结果正常', 0, '血常规', '2026-03-28'),
('Q008', '1', '0', '血常规检查结果正常', 0, '血常规', '2026-04-04');

-- 插入检查报告数据 (MIIS6.0)
INSERT INTO "MIIS6_0_dbo".ris_list (cureNo, ApplyNo, ReportID, ReportTime, DeleteFlag, Status) VALUES
('901635', 'A001', 'R001', '2022-10-09', '0', '已报告'),
('901635', 'A002', 'R002', '2022-10-09', '0', '已报告'),
('901636', 'A003', 'R003', '2025-12-20', '0', '已报告'),
('901636', 'A004', 'R004', '2025-12-20', '0', '已报告'),
('901637', 'A006', 'R006', '2026-04-03', '0', '已报告');

-- 插入检查设备数据 (MIIS6.0)
INSERT INTO "MIIS6_0_dbo".Instrument (InstID, InstName) VALUES
('R001', 'CT机'),
('R002', 'X光机'),
('R003', '超声仪'),
('R004', '心电图机'),
('R006', '核磁共振');

-- 插入检查结果数据 (MIIS6.0)
INSERT INTO "MIIS6_0_dbo".RIS_Result (ApplyNo, ItemCode, ItemResult) VALUES
('A001', 'JCXM', '颅脑CT平扫'),
('A001', 'bw', '头部'),
('A001', 'jcjl', '颅内见多发低密度灶，考虑陈旧性脑梗死'),
('A001', 'jcsj', 'CT影像'),
('A002', 'JCXM', '胸部X光'),
('A002', 'bw', '胸部'),
('A002', 'jcjl', '双肺纹理增多，心影大小正常'),
('A002', 'jcsj', 'X光影像'),
('A003', 'JCXM', '腹部超声'),
('A003', 'bw', '腹部'),
('A003', 'jcjl', '双肾、膀胱、子宫、双侧附件区未见明显异常回声'),
('A003', 'jcsj', '超声影像'),
('A004', 'JCXM', '心电图'),
('A004', 'bw', '心脏'),
('A004', 'jcjl', '窦性心律，正常心电图'),
('A004', 'jcsj', '心电图数据'),
('A006', 'JCXM', '胸部X光'),
('A006', 'bw', '胸部'),
('A006', 'jcjl', '双肺纹理增多，心影大小正常'),
('A006', 'jcsj', 'X光影像');

-- 插入RMIIS50检查报告数据
INSERT INTO "RMIIS50_dbo".ris_list (cureNo, ApplyNo, ReportID, ReportTime, DeleteFlag, Status) VALUES
('901638', 'A007', 'R007', '2026-03-28', '0', '已报告'),
('901639', 'A008', 'R008', '2026-04-04', '0', '已报告');

-- 插入RMIIS50检查设备数据
INSERT INTO "RMIIS50_dbo".Instrument (InstID, InstName) VALUES
('R007', 'X光机'),
('R008', '超声仪');

-- 插入RMIIS50检查结果数据
INSERT INTO "RMIIS50_dbo".RIS_Result (ApplyNo, ItemCode, ItemResult) VALUES
('A007', 'JCXM', '右股骨X光'),
('A007', 'bw', '右下肢'),
('A007', 'jcjl', '右股骨颈骨折，断端对位良好'),
('A007', 'jcsj', 'X光影像'),
('A008', 'JCXM', '腹部超声'),
('A008', 'bw', '腹部'),
('A008', 'jcjl', '腹部未见明显异常'),
('A008', 'jcsj', '超声影像');

-- 插入病历卡片基础数据
INSERT INTO "CISDB_dbo".t_dmr_card_base (PatId, ExtNo) VALUES
('901635', '1179141'),
('901636', '1179142'),
('901637', '1179143'),
('901638', '1179144'),
('901639', '1179145');

-- 插入病历卡片ICPM数据
INSERT INTO "CISDB_dbo".T_dmr_card_icpm (patid, OperNumb, OperIcpm, OperName, OperDate) VALUES
('901639', 1, '47.0', '髋关节置换术', '2026-04-05');

-- =============================================
-- 插入电子病历记录测试数据
-- =============================================

-- 901637 (李四) - 神经内科 2026-04-03 入院
-- EMRXH: 901637

-- 入院记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901637', '1');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901637', '1', '入院记录文档', 
'入院记录
患者姓名:李四
性别:男
年龄:45岁
主诉:头晕、头痛3天
现病史:患者3天前无明显诱因出现头晕、头痛,呈持续性胀痛,伴恶心,无呕吐,无视物旋转,无肢体麻木。
既往史:高血压病史5年,最高血压180/100mmHg,规律服用降压药物。
体格检查:T 36.5℃,P 78次/分,R 18次/分,BP 150/95mmHg。神志清楚,言语流利。
初步诊断:1.高血压病3级(极高危) 2.脑梗塞?
医师:张医生
日期:2026-04-03',
'入院记录');

-- 出院记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901637', '2');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901637', '2', '出院记录文档',
'出院记录
患者姓名:李四
住院号:901637
入院日期:2026-04-03
出院日期:2026-04-07
住院天数:4天
入院诊断:1.高血压病3级(极高危) 2.脑梗塞?
出院诊断:1.高血压病3级(极高危) 2.脑梗死
诊疗经过:入院后完善相关检查,头颅CT提示左侧基底节区腔隙性脑梗死,给予降压、抗血小板聚集、改善脑循环等治疗。
出院情况:患者头晕、头痛症状明显缓解,血压控制在130-140/80-90mmHg。
出院医嘱:1.继续规律服用降压药物 2.低盐低脂饮食 3.定期复查
医师:张医生
日期:2026-04-07',
'出院记录');

-- 手术记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901637', '3');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901637', '3', '手术记录文档',
'手术记录
患者姓名:李四
手术日期:2026-04-05
手术名称:脑血管造影术
术前诊断:脑梗死
术后诊断:脑梗死
手术者:王主任
助手:李医生
麻醉方式:局部麻醉
手术经过:患者取仰卧位,常规消毒铺巾,采用Seldinger技术穿刺右侧股动脉,置入导管鞘,在导丝引导下将导管送至双侧颈内动脉及椎动脉,注入造影剂,行全脑血管造影术。手术顺利,术后患者安返病房。
医师签名:王主任
日期:2026-04-05',
'手术记录');

-- 901638 (王五) - 骨科 2026-03-28 入院
-- EMRXH: 901638

-- 入院记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901638', '4');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901638', '4', '入院记录文档',
'入院记录
患者姓名:王五
性别:男
年龄:65岁
主诉:右髋部疼痛、活动受限2小时
现病史:患者2小时前不慎跌倒,右髋部着地,当即感右髋部疼痛,活动受限,不能站立行走。
既往史:糖尿病史10年,胰岛素治疗。
体格检查:T 36.8℃,P 82次/分,R 19次/分,BP 145/90mmHg。右髋部肿胀、压痛,右下肢外旋畸形,纵轴叩击痛阳性。
辅助检查:X线示右股骨颈骨折。
初步诊断:右股骨颈骨折
医师:刘医生
日期:2026-03-28',
'入院记录');

-- 出院记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901638', '5');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901638', '5', '出院记录文档',
'出院记录
患者姓名:王五
住院号:901638
入院日期:2026-03-28
出院日期:2026-04-06
住院天数:9天
入院诊断:右股骨颈骨折
出院诊断:右股骨颈骨折
诊疗经过:入院后完善术前准备,于2026-03-30在腰麻下行右髋关节置换术,手术顺利,术后给予抗感染、止痛、康复训练等治疗。
出院情况:患者一般情况可,切口愈合良好,右下肢活动可,扶拐可部分负重行走。
出院医嘱:1.继续康复训练 2.定期复查X线 3.3个月内避免剧烈活动
医师:刘医生
日期:2026-04-06',
'出院记录');

-- 手术记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901638', '6');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901638', '6', '手术记录文档',
'手术记录
患者姓名:王五
手术日期:2026-03-30
手术名称:右髋关节置换术
术前诊断:右股骨颈骨折
术后诊断:右股骨颈骨折
手术者:赵主任
助手:陈医生
麻醉方式:腰硬联合麻醉
手术经过:患者取左侧卧位,常规消毒铺巾,取右髋外侧切口,长约15cm,逐层切开,显露髋关节,切除股骨头,置入人工髋关节假体,复位后活动良好。冲洗切口,逐层缝合。手术顺利,出血约200ml,术后患者安返病房。
医师签名:赵主任
日期:2026-03-30',
'手术记录');

-- 901639 (赵六) - 骨科 2026-04-04 入院
-- EMRXH: 901639

-- 入院记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901639', '7');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901639', '7', '入院记录文档',
'入院记录
患者姓名:赵六
性别:男
年龄:55岁
主诉:右下肢疼痛、不能活动1小时
现病史:患者1小时前骑摩托车时摔倒,右下肢着地,当即感右大腿疼痛,不能活动。
既往史:体健,无特殊病史。
体格检查:T 37.0℃,P 88次/分,R 20次/分,BP 135/85mmHg。右大腿肿胀、畸形,压痛明显,可及骨擦感,右下肢活动受限。
辅助检查:X线示右股骨干骨折。
初步诊断:右股骨干骨折
医师:孙医生
日期:2026-04-04',
'入院记录');

-- 手术记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901639', '8');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901639', '8', '手术记录文档',
'手术记录
患者姓名:赵六
手术日期:2026-04-05
手术名称:右股骨干骨折切开复位内固定术
术前诊断:右股骨干骨折
术后诊断:右股骨干骨折
手术者:周主任
助手:吴医生
麻醉方式:全身麻醉
手术经过:患者取仰卧位,常规消毒铺巾,取右大腿外侧切口,长约20cm,逐层切开,显露骨折端,清除血肿及嵌插软组织,手法牵引复位,放置钢板螺钉固定,C臂机透视见骨折复位良好,内固定位置满意。冲洗切口,逐层缝合。手术顺利,出血约300ml。
医师签名:周主任
日期:2026-04-05',
'手术记录');

-- 主任医师查房记录
INSERT INTO "CISDB_dbo".EMR_CPOE_BLJLK (EMRXH, XH) VALUES ('901639', '9');
INSERT INTO "CISDB_DATA_dbo".EMR_CPOE_BLWJJGNRK (EMRXH, BLXH, WJJGMC, WBNR, MBKMC) VALUES 
('901639', '9', '查房记录文档',
'主任医师查房记录
患者姓名:赵六
查房日期:2026-04-06
查房医师:郑主任
查房记录:患者术后第1天,一般情况可,切口敷料干燥,右下肢感觉运动正常,足背动脉搏动可。今日复查血常规示WBC 8.5x10^9/L,Hb 115g/L。继续给予抗感染、止痛、抗凝等治疗,指导患者进行早期康复训练。
医师签名:郑主任
日期:2026-04-06',
'主任医师查房记录');

-- 插入手术名称库数据
INSERT INTO "CISDB_dbo".SS_SSMZK (id, djdm, djmc, memo, OperType) VALUES
('47.0', '3', '三级手术', '髋关节置换术', 'ORTHO');

-- 初始化完成