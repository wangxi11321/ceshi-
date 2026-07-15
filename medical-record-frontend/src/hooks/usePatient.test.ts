/**
 * usePatient Hook 单元测试
 */

import { describe, it, expect, vi, beforeEach } from 'vitest';
import { renderHook, act, waitFor } from '@testing-library/react';
import { usePatient } from './usePatient';
import { patientApi } from '../services/api';
import { createMockPatient, createMockApiResponse, createMockPageResult } from '../test/setup';

// 模拟 API 模块
vi.mock('../services/api', () => ({
  patientApi: {
    searchByParams: vi.fn(),
    getBySyxh: vi.fn(),
    getByBlh: vi.fn(),
  },
}));

describe('usePatient Hook', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('初始状态', () => {
    it('应该返回正确的初始状态', () => {
      const { result } = renderHook(() => usePatient());

      expect(result.current.patient).toBeNull();
      expect(result.current.patients).toEqual([]);
      expect(result.current.loading).toBe(false);
      expect(result.current.error).toBeNull();
    });
  });

  describe('searchPatient', () => {
    it('搜索成功时应该更新患者数据', async () => {
      const mockPatient = createMockPatient();
      const mockPageResult = createMockPageResult([mockPatient], 1, 10, 1);
      const mockResponse = createMockApiResponse(mockPageResult);

      vi.mocked(patientApi.searchByParams).mockResolvedValueOnce(mockResponse);

      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.searchPatient({ syxh: 'SYXH001' });
      });

      expect(result.current.patient).toEqual(mockPatient);
      expect(result.current.patients).toEqual([mockPatient]);
      expect(result.current.pagination.total).toBe(1);
      expect(result.current.loading).toBe(false);
      expect(result.current.error).toBeNull();
    });

    it('搜索参数为空时应该设置错误', async () => {
      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.searchPatient({});
      });

      expect(result.current.error).toBe('请至少填写一个搜索条件');
      expect(result.current.patient).toBeNull();
    });

    it('搜索失败时应该设置错误信息', async () => {
      const mockPageResult = createMockPageResult([], 1, 10, 0);
      const mockResponse = createMockApiResponse(mockPageResult, 500, '服务器错误');
      vi.mocked(patientApi.searchByParams).mockResolvedValueOnce(mockResponse);

      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.searchPatient({ syxh: 'SYXH001' });
      });

      expect(result.current.error).toBe('服务器错误');
      expect(result.current.patient).toBeNull();
    });

    it('网络错误时应该设置错误信息', async () => {
      vi.mocked(patientApi.searchByParams).mockRejectedValueOnce(
        new Error('网络错误')
      );

      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.searchPatient({ syxh: 'SYXH001' });
      });

      expect(result.current.error).toBe('网络错误');
      expect(result.current.loading).toBe(false);
    });

    it('404 错误时应该显示友好提示', async () => {
      const mockPageResult = createMockPageResult([], 1, 10, 0);
      const mockResponse = createMockApiResponse(mockPageResult, 404, '未找到患者');
      vi.mocked(patientApi.searchByParams).mockResolvedValueOnce(mockResponse);

      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.searchPatient({ syxh: 'SYXH001' });
      });

      expect(result.current.error).toBe('未找到患者');
    });
  });

  describe('getPatientBySyxh', () => {
    it('根据首页序号获取患者成功', async () => {
      const mockPatient = createMockPatient();
      const mockResponse = createMockApiResponse(mockPatient);

      vi.mocked(patientApi.getBySyxh).mockResolvedValueOnce(mockResponse);

      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.getPatientBySyxh('SYXH001');
      });

      expect(result.current.patient).toEqual(mockPatient);
      expect(patientApi.getBySyxh).toHaveBeenCalledWith('SYXH001');
    });

    it('首页序号为空时应该设置错误', async () => {
      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.getPatientBySyxh('');
      });

      expect(result.current.error).toBe('请输入首页序号');
    });
  });

  describe('getPatientByBlh', () => {
    it('根据病案号获取患者成功', async () => {
      const mockPatient = createMockPatient();
      const mockResponse = createMockApiResponse(mockPatient);

      vi.mocked(patientApi.getByBlh).mockResolvedValueOnce(mockResponse);

      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.getPatientByBlh('BLH001');
      });

      expect(result.current.patient).toEqual(mockPatient);
      expect(patientApi.getByBlh).toHaveBeenCalledWith('BLH001');
    });

    it('病案号为空时应该设置错误', async () => {
      const { result } = renderHook(() => usePatient());

      await act(async () => {
        await result.current.getPatientByBlh('');
      });

      expect(result.current.error).toBe('请输入病案号');
    });
  });

  describe('clearPatient', () => {
    it('应该清空患者数据和错误', async () => {
      const mockPatient = createMockPatient();
      const mockPageResult = createMockPageResult([mockPatient], 1, 10, 1);
      const mockResponse = createMockApiResponse(mockPageResult);

      vi.mocked(patientApi.searchByParams).mockResolvedValueOnce(mockResponse);

      const { result } = renderHook(() => usePatient());

      // 先设置患者数据
      await act(async () => {
        await result.current.searchPatient({ syxh: 'SYXH001' });
      });

      expect(result.current.patient).toEqual(mockPatient);

      // 清空数据
      act(() => {
        result.current.clearPatient();
      });

      expect(result.current.patient).toBeNull();
      expect(result.current.patients).toEqual([]);
      expect(result.current.error).toBeNull();
    });
  });

  describe('clearError', () => {
    it('应该清空错误信息', async () => {
      const { result } = renderHook(() => usePatient());

      // 先设置错误
      await act(async () => {
        await result.current.searchPatient({});
      });

      expect(result.current.error).toBe('请至少填写一个搜索条件');

      // 清空错误
      act(() => {
        result.current.clearError();
      });

      expect(result.current.error).toBeNull();
    });
  });

  describe('加载状态', () => {
    it('搜索时应该设置加载状态', async () => {
      const mockPatient = createMockPatient();
      const mockPageResult = createMockPageResult([mockPatient], 1, 10, 1);
      const mockResponse = createMockApiResponse(mockPageResult);

      vi.mocked(patientApi.searchByParams).mockImplementation(
        () =>
          new Promise((resolve) => {
            setTimeout(() => resolve(mockResponse), 100);
          })
      );

      const { result } = renderHook(() => usePatient());

      // 开始搜索
      act(() => {
        result.current.searchPatient({ syxh: 'SYXH001' });
      });

      // 验证加载状态
      expect(result.current.loading).toBe(true);

      // 等待完成
      await waitFor(() => {
        expect(result.current.loading).toBe(false);
      });
    });
  });
});
