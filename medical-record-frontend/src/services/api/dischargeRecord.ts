/**
 * 出院记录相关 API 服务
 */

import { apiRequest } from './client';
import type { ApiResponse } from '../../types';

/**
 * 诊断信息
 */
export interface DiagnosisInfo {
  Code: string;
  Name: string;
}

/**
 * 诊断数据
 */
export interface DiagnosesData {
  Main: DiagnosisInfo | null;
  Others: DiagnosisInfo[];
}

/**
 * 诊断响应
 */
export interface DiagnosisResponse {
  Diagnoses: DiagnosesData;
}

/**
 * 诊断响应（字符串格式，后端可能返回）
 */
export type DiagnosisResponseRaw = DiagnosisResponse | string;

/**
 * 出院记录响应
 */
export interface DischargeRecordResponse {
  briefHistory?: string;
  treatmentProcess?: string;
  dischargeCondition?: string;
  dischargeDiagnosis?: string;
  dischargeAdvice?: string;
  generatedContent?: string;
  admissionDiagnosis?: string;
  auxiliaryExams?: string;
}

/**
 * 辅助检查结果
 */
export interface AuxiliaryExamsResponse {
  [key: string]: string;
}

/**
 * 出院记录 API 路径
 */
const DISCHARGE_RECORD_API = {
  BASE: '/discharge-record',
  GENERATE: '/discharge-record/generate',
  DIAGNOSIS: '/discharge-record/diagnosis',
  ADMISSION_DIAGNOSIS: '/discharge-record/admission-diagnosis',
  AUXILIARY_EXAMS: '/discharge-record/auxiliary-exams',
} as const;

/**
 * 出院记录 API 服务
 */
export const dischargeRecordApi = {
  /**
   * 生成出院记录
   * @param data - 患者医疗信息
   */
  generate: (data: {
    syxh: string;
    name?: string;
    admissionDate?: string;
    dischargeDate?: string;
    admissionDepartment?: string;
    dischargeDepartment?: string;
    admissionDays?: number;
    inHospRecord?: any;
    outHospRecord?: any;
    operationRecords?: any;
    wardRoundRecords?: any;
    diagnoses?: any;
    procedures?: any[];
    auxiliaryExams?: any;
    admissionDiagnosis?: string;
  }) => apiRequest.post<DischargeRecordResponse>(DISCHARGE_RECORD_API.GENERATE, data),

  /**
   * 获取出院诊断
   * @param syxh - 首页序号
   */
  getDischargeDiagnosis: (syxh: string) =>
    apiRequest.post<DiagnosisResponse | string>(DISCHARGE_RECORD_API.DIAGNOSIS, { syxh }),

  /**
   * 获取入院诊断
   * @param syxh - 首页序号
   */
  getAdmissionDiagnosis: (syxh: string) =>
    apiRequest.get<string>(`${DISCHARGE_RECORD_API.ADMISSION_DIAGNOSIS}/${syxh}`),

  /**
   * 获取辅助检查结果
   * @param syxh - 首页序号
   */
  getAuxiliaryExams: (syxh: string) =>
    apiRequest.get<AuxiliaryExamsResponse>(`${DISCHARGE_RECORD_API.AUXILIARY_EXAMS}/${syxh}`),
};

export default dischargeRecordApi;
