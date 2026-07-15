/**
 * 病历记录管理 Hook
 * 封装出院记录生成、获取等操作
 */

import { useState, useCallback } from 'react';
import { recordApi } from '../services/api';
import type { DischargeRecord, DiagnosisInfo } from '../types';

interface UseRecordReturn {
  /** 出院记录 */
  record: DischargeRecord | null;
  /** 诊断信息 */
  diagnosis: DiagnosisInfo | null;
  /** 生成中 */
  isGenerating: boolean;
  /** 当前步骤 */
  currentStep: number;
  /** 错误信息 */
  error: string | null;
  /** 生成出院记录 */
  generateRecord: (syxh: string) => Promise<void>;
  /** 获取诊断信息 */
  getDiagnosis: (syxh: string) => Promise<void>;
  /** 重置状态 */
  reset: () => void;
}

// 生成步骤提示
const GENERATION_STEPS = [
  '正在分析数据结构...',
  '正在提取关键信息...',
  '正在生成诊断报告...',
  '正在优化语言表达...',
  '即将完成...',
];

/**
 * 病历记录管理 Hook
 */
export const useRecord = (): UseRecordReturn => {
  const [record, setRecord] = useState<DischargeRecord | null>(null);
  const [diagnosis, setDiagnosis] = useState<DiagnosisInfo | null>(null);
  const [isGenerating, setIsGenerating] = useState(false);
  const [currentStep, setCurrentStep] = useState(0);
  const [error, setError] = useState<string | null>(null);

  /**
   * 生成出院记录（模拟AI生成过程）
   */
  const generateRecord = useCallback(async (syxh: string) => {
    if (!syxh.trim()) {
      setError('请先选择患者');
      return;
    }

    setIsGenerating(true);
    setCurrentStep(0);
    setError(null);
    setRecord(null);

    try {
      // 模拟步骤进度
      const stepInterval = setInterval(() => {
        setCurrentStep((prev) => {
          if (prev >= GENERATION_STEPS.length - 1) {
            clearInterval(stepInterval);
            return prev;
          }
          return prev + 1;
        });
      }, 800);

      // 实际API调用
      const response = await recordApi.generateDischargeRecord(syxh);

      // 等待动画完成
      await new Promise((resolve) => setTimeout(resolve, GENERATION_STEPS.length * 800));

      clearInterval(stepInterval);

      if (response.code === 200 && response.data) {
        setRecord(response.data);
      } else {
        setError(response.message || '生成失败，请稍后重试');
      }
    } catch (err: any) {
      console.error('生成出院记录失败:', err);
      setError(err.message || '生成失败，请检查网络连接');
    } finally {
      setIsGenerating(false);
      setCurrentStep(0);
    }
  }, []);

  /**
   * 获取诊断信息
   */
  const getDiagnosis = useCallback(async (syxh: string) => {
    if (!syxh.trim()) return;

    try {
      const response = await recordApi.getDischargeDiagnosis(syxh);

      if (response.code === 200 && response.data) {
        setDiagnosis(response.data);
      }
    } catch (err: any) {
      console.error('获取诊断信息失败:', err);
    }
  }, []);

  /**
   * 重置状态
   */
  const reset = useCallback(() => {
    setRecord(null);
    setDiagnosis(null);
    setIsGenerating(false);
    setCurrentStep(0);
    setError(null);
  }, []);

  return {
    record,
    diagnosis,
    isGenerating,
    currentStep,
    error,
    generateRecord,
    getDiagnosis,
    reset,
  };
};

export default useRecord;
