/**
 * 入院诊断管理 Hook
 * 封装入院诊断信息的获取、状态管理等操作
 */

import { useState, useCallback } from 'react';
import { recordApi } from '../services/api';

interface UseAdmissionDiagnosisReturn {
  /** 入院诊断信息 */
  diagnosis: string;
  /** 诊断列表（按行分割） */
  diagnosisList: string[];
  /** 加载状态 */
  loading: boolean;
  /** 错误信息 */
  error: string | null;
  /** 获取入院诊断 */
  fetchDiagnosis: (syxh: string) => Promise<void>;
  /** 清空数据 */
  clearDiagnosis: () => void;
  /** 重试 */
  retry: (syxh: string) => Promise<void>;
}

/**
 * 入院诊断管理 Hook
 */
export const useAdmissionDiagnosis = (): UseAdmissionDiagnosisReturn => {
  const [diagnosis, setDiagnosis] = useState<string>('');
  const [diagnosisList, setDiagnosisList] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  /**
   * 解析诊断文本为列表
   */
  const parseDiagnosis = (text: string): string[] => {
    if (!text) return [];
    // 按换行符分割，并过滤空行
    return text
      .split('\n')
      .map((line) => line.trim())
      .filter((line) => line.length > 0);
  };

  /**
   * 获取入院诊断
   */
  const fetchDiagnosis = useCallback(async (syxh: string) => {
    if (!syxh.trim()) {
      setError('首页序号不能为空');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const response = await recordApi.getAdmissionDiagnosis(syxh);

      if (response.code === 200 && response.data) {
        const diagnosisText = response.data;
        setDiagnosis(diagnosisText);
        setDiagnosisList(parseDiagnosis(diagnosisText));
      } else if (response.code === 404) {
        // 404 表示没有找到入院诊断，这是正常情况
        setDiagnosis('');
        setDiagnosisList([]);
      } else {
        setError(response.message || '获取入院诊断失败');
        setDiagnosis('');
        setDiagnosisList([]);
      }
    } catch (err: any) {
      console.error('获取入院诊断失败:', err);
      setError(err.message || '网络错误，请检查网络连接');
      setDiagnosis('');
      setDiagnosisList([]);
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * 清空数据
   */
  const clearDiagnosis = useCallback(() => {
    setDiagnosis('');
    setDiagnosisList([]);
    setError(null);
  }, []);

  /**
   * 重试
   */
  const retry = useCallback(
    async (syxh: string) => {
      await fetchDiagnosis(syxh);
    },
    [fetchDiagnosis]
  );

  return {
    diagnosis,
    diagnosisList,
    loading,
    error,
    fetchDiagnosis,
    clearDiagnosis,
    retry,
  };
};

export default useAdmissionDiagnosis;
