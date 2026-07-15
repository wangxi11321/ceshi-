/**
 * 辅助检查结果管理 Hook
 * 封装辅助检查结果的获取、状态管理等操作
 */

import { useState, useCallback } from 'react';
import { recordApi } from '../services/api';

interface AuxiliaryExamItem {
  name: string;
  result: string;
}

interface UseAuxiliaryExamsReturn {
  /** 辅助检查结果 */
  exams: AuxiliaryExamItem[];
  /** 加载状态 */
  loading: boolean;
  /** 错误信息 */
  error: string | null;
  /** 获取辅助检查结果 */
  fetchExams: (syxh: string) => Promise<void>;
  /** 清空数据 */
  clearExams: () => void;
  /** 重试 */
  retry: (syxh: string) => Promise<void>;
}

/**
 * 辅助检查结果管理 Hook
 */
export const useAuxiliaryExams = (): UseAuxiliaryExamsReturn => {
  const [exams, setExams] = useState<AuxiliaryExamItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  /**
   * 获取辅助检查结果
   */
  const fetchExams = useCallback(async (syxh: string) => {
    if (!syxh.trim()) {
      setError('首页序号不能为空');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const response = await recordApi.getAuxiliaryExams(syxh);

      if (response.code === 200 && response.data) {
        // 将对象转换为数组格式
        const examList: AuxiliaryExamItem[] = Object.entries(response.data).map(
          ([name, result]) => ({
            name,
            result: result as string,
          })
        );
        setExams(examList);
      } else if (response.code === 404) {
        // 404 表示没有找到辅助检查结果，这是正常情况
        setExams([]);
      } else {
        setError(response.message || '获取辅助检查结果失败');
        setExams([]);
      }
    } catch (err: any) {
      console.error('获取辅助检查结果失败:', err);
      setError(err.message || '网络错误，请检查网络连接');
      setExams([]);
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * 清空数据
   */
  const clearExams = useCallback(() => {
    setExams([]);
    setError(null);
  }, []);

  /**
   * 重试
   */
  const retry = useCallback(
    async (syxh: string) => {
      await fetchExams(syxh);
    },
    [fetchExams]
  );

  return {
    exams,
    loading,
    error,
    fetchExams,
    clearExams,
    retry,
  };
};

export default useAuxiliaryExams;
