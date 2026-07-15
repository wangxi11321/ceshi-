/**
 * 患者数据管理 Hook
 * 封装患者搜索、获取等操作
 */

import { useState, useCallback } from 'react';
import { patientApi } from '../services/api';
import type { Patient, PatientSearchParams, PageResult } from '../types';

interface PaginationInfo {
  pageNum: number;
  pageSize: number;
  total: number;
  pages: number;
}

interface UsePatientReturn {
  /** 患者数据 */
  patient: Patient | null;
  /** 患者列表 */
  patients: Patient[];
  /** 加载状态 */
  loading: boolean;
  /** 错误信息 */
  error: string | null;
  /** 分页信息 */
  pagination: PaginationInfo;
  /** 搜索患者 */
  searchPatient: (params: PatientSearchParams, pageNum?: number, pageSize?: number) => Promise<void>;
  /** 根据首页序号获取患者 */
  getPatientBySyxh: (syxh: string) => Promise<void>;
  /** 根据病案号获取患者 */
  getPatientByBlh: (blh: string) => Promise<void>;
  /** 清空患者数据 */
  clearPatient: () => void;
  /** 清空错误 */
  clearError: () => void;
}

/**
 * 患者数据管理 Hook
 */
export const usePatient = (): UsePatientReturn => {
  const [patient, setPatient] = useState<Patient | null>(null);
  const [patients, setPatients] = useState<Patient[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [pagination, setPagination] = useState<PaginationInfo>({
    pageNum: 1,
    pageSize: 10,
    total: 0,
    pages: 0
  });

  /**
   * 搜索患者（分页）
   */
  const searchPatient = useCallback(async (params: PatientSearchParams, pageNum = 1, pageSize = 10) => {
    // 验证至少有一个搜索条件
    const hasParams = Object.values(params).some(
      (value) => value !== undefined && value !== '' && value !== null
    );

    if (!hasParams) {
      setError('请至少填写一个搜索条件');
      return;
    }

    setLoading(true);
    setError(null);
    setPatient(null);
    setPatients([]);

    try {
      const request = {
        pageNum,
        pageSize,
        params
      };
      const response = await patientApi.searchByParams(request);

      if (response.code === 200 && response.data) {
        const pageResult = response.data as PageResult<Patient>;
        setPatients(pageResult.list);
        setPagination({
          pageNum: pageResult.pageNum,
          pageSize: pageResult.pageSize,
          total: pageResult.total,
          pages: pageResult.pages
        });

        // 如果只有一条记录，同时也设置到 patient 单个字段，保持向后兼容
        if (pageResult.list.length === 1) {
          setPatient(pageResult.list[0]);
        } else if (pageResult.list.length === 0) {
          setError('未找到符合条件的患者档案');
        }
      } else if (response.code === 404) {
        setError(response.message || '未找到符合条件的患者档案');
      } else {
        setError(response.message || '搜索失败，请稍后重试');
      }
    } catch (err: any) {
      console.error('搜索患者失败:', err);
      setError(err.message || '网络错误，请检查网络连接');
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * 根据首页序号获取患者
   */
  const getPatientBySyxh = useCallback(async (syxh: string) => {
    if (!syxh.trim()) {
      setError('请输入首页序号');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const response = await patientApi.getBySyxh(syxh);

      if (response.code === 200 && response.data) {
        setPatient(response.data);
      } else {
        setError(response.message || '未找到患者信息');
      }
    } catch (err: any) {
      console.error('获取患者信息失败:', err);
      setError(err.message || '获取患者信息失败');
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * 根据病案号获取患者
   */
  const getPatientByBlh = useCallback(async (blh: string) => {
    if (!blh.trim()) {
      setError('请输入病案号');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const response = await patientApi.getByBlh(blh);

      if (response.code === 200 && response.data) {
        setPatient(response.data);
      } else {
        setError(response.message || '未找到患者信息');
      }
    } catch (err: any) {
      console.error('获取患者信息失败:', err);
      setError(err.message || '获取患者信息失败');
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * 清空患者数据
   */
  const clearPatient = useCallback(() => {
    setPatient(null);
    setPatients([]);
    setError(null);
  }, []);

  /**
   * 清空错误
   */
  const clearError = useCallback(() => {
    setError(null);
  }, []);

  return {
    patient,
    patients,
    loading,
    error,
    pagination,
    searchPatient,
    getPatientBySyxh,
    getPatientByBlh,
    clearPatient,
    clearError,
  };
};

export default usePatient;
