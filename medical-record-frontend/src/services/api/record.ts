/**
 * 病历记录相关 API 服务
 */

import { apiRequest } from './client';
import type { DischargeRecord, DiagnosisInfo, ApiResponse } from '../../types';

/**
 * 病历 API 路径
 * 注意：baseURL 已设置为 /api，所以路径不需要再包含 /api 前缀
 */
const RECORD_API = {
  BASE: '/discharge-record',
  GENERATE: '/discharge-record/generate',
  DIAGNOSIS: '/discharge-record/diagnosis',
  ADMISSION_DIAGNOSIS: '/discharge-record/admission-diagnosis',
  AUXILIARY_EXAMS: '/discharge-record/auxiliary-exams',
} as const;

/**
 * 病历记录 API 服务
 */
export const recordApi = {
  /**
   * 生成出院记录
   * @param syxh - 首页序号
   */
  generateDischargeRecord: (syxh: string) =>
    apiRequest.post<DischargeRecord>(RECORD_API.GENERATE, { syxh }),

  /**
   * 获取出院诊断
   * @param syxh - 首页序号
   */
  getDischargeDiagnosis: (syxh: string) =>
    apiRequest.post<DiagnosisInfo>(RECORD_API.DIAGNOSIS, { syxh }),

  /**
   * 获取入院诊断
   * @param syxh - 首页序号
   */
  getAdmissionDiagnosis: (syxh: string) =>
    apiRequest.get<string>(`${RECORD_API.ADMISSION_DIAGNOSIS}/${syxh}`),

  /**
   * 获取辅助检查结果
   * @param syxh - 首页序号
   */
  getAuxiliaryExams: (syxh: string) =>
    apiRequest.get<Record<string, string>>(`${RECORD_API.AUXILIARY_EXAMS}/${syxh}`),
};

export default recordApi;
