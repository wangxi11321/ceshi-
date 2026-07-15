/**
 * 全局类型定义
 */

// 导出标记，确保文件被识别为模块
export const TYPES_VERSION = '1.0.0';

// ============================================
// AI 诊断相关类型
// ============================================

/**
 * 患者基本信息（简化版，用于AI诊断模块）
 */
export interface PatientContext {
  /** 患者姓名 */
  name: string;
  /** 性别 */
  gender: '男' | '女' | '未知';
  /** 年龄 */
  age: number;
  /** 住院号 */
  hospitalId: string;
  /** 病案号 */
  medicalRecordNo: string;
  /** 入院日期 */
  admissionDate: string;
  /** 出院日期 */
  dischargeDate?: string;
  /** 入院科室 */
  department: string;
}

/**
 * 症状严重程度
 */
export type SymptomSeverity = 'mild' | 'moderate' | 'severe' | 'critical';

/**
 * 症状标签
 */
export interface SymptomTag {
  /** 症状ID */
  id: string;
  /** 症状名称 */
  name: string;
  /** 严重程度 */
  severity: SymptomSeverity;
  /** 置信度 (0-1) */
  confidence: number;
}

/**
 * 异常检验指标
 */
export interface AbnormalIndicator {
  /** 指标ID */
  id: string;
  /** 指标名称 */
  name: string;
  /** 指标代码 */
  code: string;
  /** 当前值 */
  value: number;
  /** 单位 */
  unit: string;
  /** 参考范围最小值 */
  refMin?: number;
  /** 参考范围最大值 */
  refMax?: number;
  /** 异常方向：高/低 */
  direction: 'high' | 'low';
  /** 偏离程度 (倍数) */
  deviation: number;
}

/**
 * 影像结论
 */
export interface ImagingConclusion {
  /** 检查类型 */
  type: string;
  /** 检查部位 */
  bodyPart: string;
  /** 核心结论 */
  conclusion: string;
  /** 发现时间 */
  date: string;
}

/**
 * 医疗证据集合
 */
export interface MedicalEvidence {
  /** 症状标签云 */
  symptoms: SymptomTag[];
  /** 异常检验指标 */
  abnormalIndicators: AbnormalIndicator[];
  /** 影像结论摘要 */
  imagingConclusions: ImagingConclusion[];
}

/**
 * 置信度等级
 */
export type ConfidenceLevel = 'high' | 'medium' | 'low';

/**
 * ICD编码信息（多版本）
 */
export interface ICDCodeInfo {
  /** 临床版ICD编码 */
  clinical: string;
  /** 医保版ICD编码 */
  insurance: string;
  /** 国标版ICD编码 */
  national: string;
  /** 诊断名称 */
  diagnosisName: string;
}

/**
 * 诊断依据项
 */
export interface DiagnosisBasis {
  /** 依据类型 */
  type: 'symptom' | 'indicator' | 'imaging' | 'logic';
  /** 依据描述 */
  description: string;
  /** 相关证据ID列表 */
  relatedEvidenceIds: string[];
}

/**
 * AI诊断推荐项
 */
export interface DiagnosisRecommendation {
  /** 推荐ID */
  id: string;
  /** ICD编码信息 */
  icdInfo: ICDCodeInfo;
  /** 置信度 (0-1) */
  confidence: number;
  /** 置信度等级 */
  confidenceLevel: ConfidenceLevel;
  /** 诊断依据列表 */
  basisList: DiagnosisBasis[];
  /** 推理逻辑说明 */
  reasoning: string;
  /** 采纳状态 */
  status: 'pending' | 'accepted' | 'rejected';
  /** 采纳类型 */
  acceptedAs?: 'primary' | 'secondary';
}

/**
 * 已采纳的诊断（用于上报）
 */
export interface AcceptedDiagnosis {
  /** 推荐ID */
  recommendationId: string;
  /** ICD编码信息 */
  icdInfo: ICDCodeInfo;
  /** 采纳类型 */
  type: 'primary' | 'secondary';
  /** 采纳时间 */
  acceptedAt: string;
}

/**
 * 上报预览数据
 */
export interface ReportingPreview {
  /** 主要诊断 */
  primaryDiagnosis: AcceptedDiagnosis | null;
  /** 其他诊断列表 */
  secondaryDiagnoses: AcceptedDiagnosis[];
  /** 手术/操作列表（预留） */
  procedures: string[];
}

// ============================================
// API 响应类型
// ============================================

/**
 * 标准API响应格式
 */
export interface ApiResponse<T = unknown> {
  code: number;
  message: string;
  data: T;
  timestamp?: number;
}

/**
 * 分页响应格式
 */
export interface PaginatedResponse<T> {
  list: T[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}

// ============================================
// 患者相关类型
// ============================================

/**
 * 前端患者信息类型 - 用于UI组件
 */
export interface Patient {
  /** 患者ID */
  id?: string;
  /** 患者姓名 */
  name: string;
  /** 性别 */
  gender: string;
  /** 年龄 */
  age: number;
  /** 病案号 */
  blh: string;
  /** 首页序号 */
  syxh: string;
  /** 科室 */
  department: string;
  /** 床位号 */
  bedNumber?: string;
  /** 入院日期 */
  admissionDate: string;
  /** 出院日期 */
  dischargeDate?: string;
  /** 主要诊断 */
  primaryDiagnosis?: string;
  /** AI任务状态 */
  aiTasks?: {
    diagnosis: 'completed' | 'pending' | 'not_started';
    record: 'generated' | 'available' | 'unavailable';
    coding: 'coded' | 'pending' | 'needs_diagnosis';
  };
  // 以下字段用于兼容旧组件
  patId?: string;
  sex?: string;
  xsnl?: string;
  medicalNum?: string;
  ryrq?: string;
  outHospTime?: string;
  ryksmc?: string;
  cyksmc?: string;
  admissionDays?: number;
  medicalRecordNumber?: string;
  admissionDepartment?: string;
  dischargeDepartment?: string;
  // 兼容 ClinicalInfoInput 等组件的字段
  diagnoses?: any;
  procedures?: any;
  inHospRecord?: any;
  outHospRecord?: any;
  operationRecords?: any;
  wardRoundRecords?: any;
  chiefWardRoundRecord?: any;
  associateChiefWardRoundRecord?: any;
  transferInRecord?: any;
  transferOutRecord?: any;
  invasiveProcedureRecord?: any;
  consultationApplicationRecord?: any;
  cesareanSectionRecord?: any;
  vaginalDeliveryRecord?: any;
  daySurgery24hRecord?: any;
  deathWithin24hRecord?: any;
  criticalValueRecord?: any;
  rescueRecord?: any;
  bloodTransfusionRecord?: any;
  tempMedicalOrders?: any;
  risResults?: any;
  pathologyResult?: any;
}

/**
 * 后端患者信息类型 - 匹配后端实际返回格式
 */
export interface BackendPatient {
  /** 首页序号 (PatId) */
  PatId: string;
  /** 病案号 (Blh) */
  Blh: string;
  /** 患者姓名 (Hzxm) */
  Hzxm?: string;
  /** 医疗卡号 */
  MedicalNum: string | null;
  /** 显示年龄 (Xsnl) */
  Xsnl: string | null;
  /** 性别 (Sex) */
  Sex: string | null;
  /** 入院日期 (Ryrq) */
  Ryrq: string | null;
  /** 出院日期 (OutHospTime) */
  OutHospTime: string | null;
  /** 入院科室 (Ryksmc) */
  Ryksmc: string | null;
  /** 出院科室 (Cyksmc) */
  Cyksmc: string | null;
  /** 诊断信息 (Diagnoses) - 包含主要诊断和其他诊断 */
  Diagnoses: {
    main: Diagnosis | null;
    others: Diagnosis[] | null;
  } | null;
  /** 手术信息 (Procedures) */
  Procedures: Procedure[] | null;
  /** 入院记录 (InHospRecord) */
  InHospRecord: string | null;
  /** 出院记录 (OutHospRecord) */
  OutHospRecord: string | null;
  /** 手术记录 (OperationRecords) */
  OperationRecords: string | null;
  /** 转入记录 (TransferInRecord) */
  TransferInRecord: string | null;
  /** 转出记录 (TransferOutRecord) */
  TransferOutRecord: string | null;
  /** 有创操作记录 (InvasiveProcedureRecord) */
  InvasiveProcedureRecord: string | null;
  /** 主任医师查房记录 (ChiefWardRoundRecord) */
  ChiefWardRoundRecord: string | null;
  /** 副主任医师查房记录 (AssociateChiefWardRoundRecord) */
  AssociateChiefWardRoundRecord: string | null;
  /** 剖宫产记录 (CesareanSectionRecord) */
  CesareanSectionRecord: string | null;
  /** 阴道分娩记录 (VaginalDeliveryRecord) */
  VaginalDeliveryRecord: string | null;
  /** 日间手术24小时记录 (DaySurgery24hRecord) */
  DaySurgery24hRecord: string | null;
  /** 24小时内死亡记录 (DeathWithin24hRecord) */
  DeathWithin24hRecord: string | null;
  /** 危急值记录 (CriticalValueRecord) */
  CriticalValueRecord: string | null;
  /** 抢救记录 (RescueRecord) */
  RescueRecord: string | null;
  /** 输血记录 (BloodTransfusionRecord) */
  BloodTransfusionRecord: string | null;
  /** 临时医嘱 (TempMedicalOrders) */
  TempMedicalOrders: string | null;
  /** RIS检查结果 (RisResults) */
  RisResults: string | null;
  /** 病理结果 (PathologyResult) */
  PathologyResult: string | null;
}

/**
 * 诊断信息 - 匹配后端实际返回格式
 */
export interface Diagnosis {
  /** 首页序号 */
  syxh: string;
  /** 病案号 */
  bah: string;
  /** 诊断标志 */
  flag: number;
  /** 诊断代码 */
  code: string;
  /** 诊断名称 */
  name: string;
  /** 排序 */
  ord: number;
  /** 代码类型 */
  codeType: number;
  /** 类型名称 */
  typeName: string;
  /** 代码名称 */
  codeName: string;
}

/**
 * 手术信息
 */
export interface Procedure {
  /** 手术代码 */
  code: string;
  /** 手术名称 */
  name: string;
  /** 手术日期 */
  date?: string;
}

/**
 * 患者搜索参数
 */
export interface PatientSearchParams {
  /** 首页序号 (PatId) */
  syxh?: string;
  /** 病案号 (Blh) */
  blh?: string;
  /** 出院日期 */
  dischargeDate?: string;
  /** 出院开始日期 */
  dischargeDateStart?: string;
  /** 出院结束日期 */
  dischargeDateEnd?: string;
  /** 姓名 */
  name?: string;
  /** 科室 */
  department?: string;
}

/**
 * 分页搜索请求参数
 */
export interface PatientSearchPageRequest {
  /** 页码（从1开始） */
  pageNum?: number;
  /** 每页大小 */
  pageSize?: number;
  /** 搜索参数 */
  params: PatientSearchParams;
}

/**
 * 分页结果
 */
export interface PageResult<T> {
  /** 当前页码 */
  pageNum: number;
  /** 每页大小 */
  pageSize: number;
  /** 总记录数 */
  total: number;
  /** 总页数 */
  pages: number;
  /** 数据列表 */
  list: T[];
  /** 是否有下一页 */
  hasNextPage: boolean;
  /** 是否有上一页 */
  hasPreviousPage: boolean;
  /** 是否为第一页 */
  isFirstPage: boolean;
  /** 是否为最后一页 */
  isLastPage: boolean;
}

// ============================================
// 病历记录类型 - 匹配后端实际返回格式
// ============================================

/**
 * AI生成的出院记录 - 匹配后端实际返回格式
 */
export interface DischargeRecord {
  /** 是否成功 */
  success: boolean;
  /** 简要病史 */
  brief_history: string;
  /** 诊疗经过 */
  treatment_course: string;
  /** 出院情况 */
  discharge_condition: string;
  /** 出院医嘱 */
  discharge_instructions: string | null;
  /** 错误信息 */
  error: string | null;
  /** 耗时（秒） */
  time_cost: number;
}

/**
 * 诊断信息（简化版）
 */
export interface DiagnosisInfo {
  /** 主诊断 */
  mainDiagnosis: string;
  /** 次要诊断 */
  secondaryDiagnoses: string[];
  /** 诊断编码（ICD-10） */
  icdCodes?: string[];
}

// ============================================
// UI 状态类型
// ============================================

/**
 * 加载状态
 */
export type LoadingState = 'idle' | 'loading' | 'success' | 'error';

/**
 * 通知类型
 */
export interface Notification {
  id: string;
  type: 'success' | 'error' | 'warning' | 'info';
  message: string;
  duration?: number;
}

/**
 * 表单字段错误
 */
export interface FieldError {
  field: string;
  message: string;
}

// ============================================
// 工具类型
// ============================================

/**
 * 可空类型
 */
export type Nullable<T> = T | null;

/**
 * 可选类型
 */
export type Optional<T> = T | undefined;

/**
 * 异步数据类型
 */
export interface AsyncData<T> {
  data: Nullable<T>;
  loading: boolean;
  error: Nullable<Error>;
}

/**
 * 字典项
 */
export interface DictionaryItem {
  value: string | number;
  label: string;
  disabled?: boolean;
}
