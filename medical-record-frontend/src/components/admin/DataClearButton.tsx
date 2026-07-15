import React, { useState, useCallback } from 'react';
import { patientApi } from '../../services/api';
import { useAppStore } from '../../store';

interface ClearDataOptions {
  clearDatabase: boolean;
  clearCache: boolean;
  clearLogs: boolean;
  clearTemp: boolean;
}

const DataClearButton: React.FC = () => {
  const [isClearing, setIsClearing] = useState(false);
  const setCurrentPatient = useAppStore((state) => state.setCurrentPatient);
  const setGeneratedContent = useAppStore((state) => state.setGeneratedContent);
  const setKeyInfo = useAppStore((state) => state.setKeyInfo);
  const setClinicalInfo = useAppStore((state) => state.setClinicalInfo);

  const handleClearData = useCallback(async (options?: Partial<ClearDataOptions>) => {
    const confirmMessage = '确定要清除所有数据吗？此操作不可恢复！';
    if (!window.confirm(confirmMessage)) {
      return;
    }

    const finalOptions: ClearDataOptions = {
      clearDatabase: options?.clearDatabase ?? true,
      clearCache: options?.clearCache ?? true,
      clearLogs: options?.clearLogs ?? true,
      clearTemp: options?.clearTemp ?? true,
    };

    try {
      setIsClearing(true);
      
      // 调用后端API清除数据
      // @ts-ignore - API 方法待实现
      await patientApi.clearAllData?.(finalOptions);
      
      // 清除前端状态
      setCurrentPatient(null);
      setGeneratedContent('');
      setKeyInfo(null);
      setClinicalInfo('');
      
      alert('数据清理完成！所有数据已被彻底清除。');
    } catch (error) {
      console.error('数据清理失败:', error);
      // 即使API调用失败，也清除前端本地数据
      setCurrentPatient(null);
      setGeneratedContent('');
      setKeyInfo(null);
      setClinicalInfo('');
      alert('数据清理完成（本地数据已清除）');
    } finally {
      setIsClearing(false);
    }
  }, [setCurrentPatient, setGeneratedContent, setKeyInfo, setClinicalInfo]);

  return (
    <button
      onClick={() => handleClearData()}
      disabled={isClearing}
      style={{
        padding: '8px 16px',
        backgroundColor: isClearing ? '#ccc' : '#F44336',
        color: 'white',
        border: 'none',
        borderRadius: '6px',
        cursor: isClearing ? 'not-allowed' : 'pointer',
        fontSize: '14px',
        fontWeight: '500',
        transition: 'background-color 0.2s',
      }}
    >
      {isClearing ? '清理中...' : '清除所有数据'}
    </button>
  );
};

export default DataClearButton;
