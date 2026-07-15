/**
 * 患者相关 API 服务
 */

import { apiRequest } from './client';
import type { Patient, PatientSearchParams, PatientSearchPageRequest, PageResult, ApiResponse, BackendPatient } from '../../types';

/**
 * 患者 API 路径
 * 注意：baseURL 已设置为 /api，所以路径不需要再包含 /api 前缀
 */
const PATIENT_API = {
  BASE: '/patient',
  SEARCH: '/patient/search',
  SEARCH_PARAMS: '/patient/search/params',
  LIST: '/patient/list',
  SOURCE: '/patient/source',
} as const;

/**
 * 患者 API 服务
 */
export const patientApi = {
  /**
   * 根据首页序号获取患者信息
   * @param syxh - 首页序号
   */
  getBySyxh: (syxh: string) =>
    apiRequest.get<Patient>(`${PATIENT_API.BASE}/${syxh}`),

  /**
   * 根据病案号获取患者信息
   * @param blh - 病案号
   */
  getByBlh: (blh: string) =>
    apiRequest.get<Patient>(`${PATIENT_API.BASE}/blh/${blh}`),

  /**
   * 多条件搜索患者（分页）
   * @param request - 分页搜索请求参数
   * @returns 分页患者结果
   */
  searchByParams: (request: PatientSearchPageRequest) =>
    apiRequest.post<PageResult<Patient>>(PATIENT_API.SEARCH_PARAMS, request),

  /**
   * 关键字搜索患者
   * @param keyword - 搜索关键字
   */
  search: (keyword: string) =>
    apiRequest.get<Patient[]>(PATIENT_API.SEARCH, { params: { keyword } }),

  /**
   * 获取所有患者列表
   * 返回后端原始格式的患者数据
   */
  getAll: () =>
    apiRequest.get<BackendPatient[]>(PATIENT_API.LIST),

  /**
   * 获取当前数据源
   */
  getDataSource: () =>
    apiRequest.get<'json' | 'database'>(PATIENT_API.SOURCE),

  /**
   * 设置数据源
   * @param source - 数据源类型
   */
  setDataSource: (source: 'json' | 'database') =>
    apiRequest.post<void>(PATIENT_API.SOURCE, { source }),
};

export default patientApi;
