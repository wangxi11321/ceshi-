/**
 * AI辅助诊断与ICD编码生成模块类型定义
 */

// ============================================
// 患者上下文类型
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

// ============================================
// 医疗证据类型
// ============================================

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

// ============================================
// AI诊断推荐类型
// ============================================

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

// ============================================
// 上报预览类型
// ============================================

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
// 组件Props类型
// ============================================

/**
 * 患者上下文组件Props
 */
export interface PatientContextProps {
  patient: PatientContext;
}

/**
 * 证据溯源面板组件Props
 */
export interface EvidencePanelProps {
  evidence: MedicalEvidence;
  /** 当前高亮的证据ID */
  highlightedEvidenceId?: string | null;
  /** 点击证据项回调 */
  onEvidenceClick?: (evidenceId: string, evidenceType: 'symptom' | 'indicator' | 'imaging') => void;
}

/**
 * 智能诊断推荐列表组件Props
 */
export interface DiagnosisRecommendationListProps {
  recommendations: DiagnosisRecommendation[];
  /** 高亮显示的证据ID（用于关联显示） */
  highlightedEvidenceId?: string | null;
  /** 采纳诊断回调 */
  onAccept: (id: string, type: 'primary' | 'secondary') => void;
  /** 忽略诊断回调 */
  onReject: (id: string) => void;
  /** 手动修正回调 */
  onEdit: (id: string) => void;
  /** 获取依赖该证据的诊断ID列表 */
  getDiagnosesByEvidence?: (evidenceId: string) => string[];
}

/**
 * 上报预览组件Props
 */
export interface ReportingPreviewProps {
  preview: ReportingPreview;
  /** 复制编码列表回调 */
  onCopyCodes: () => void;
  /** 导出文件回调 */
  onExport: () => void;
  /** 发送至病案系统回调 */
  onSendToSystem: () => void;
}
