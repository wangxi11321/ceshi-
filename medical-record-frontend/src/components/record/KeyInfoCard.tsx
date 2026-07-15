import React from 'react';
import { useAppStore } from '../../store';
import { formatDate } from '../../utils';

const KeyInfoCard: React.FC = () => {
  const keyInfo = useAppStore((state) => state.keyInfo);

  if (!keyInfo) {
    return (
      <div style={{ backgroundColor: 'white', borderRadius: '12px', border: '1px solid #e5e5e5', padding: '24px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: '600', color: '#1a1a1a', marginBottom: '16px' }}>关键信息</h3>
        <div style={{ textAlign: 'center', padding: '48px 0', color: '#999999' }}>
          生成病历后将显示关键信息
        </div>
      </div>
    );
  }

  return (
    <div style={{ backgroundColor: 'white', borderRadius: '12px', border: '1px solid #e5e5e5', overflow: 'hidden' }}>
      {/* 蓝色标题栏 */}
      <div style={{ backgroundColor: '#1E88E5', color: 'white', padding: '12px 24px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: '600', margin: 0 }}>关键信息</h3>
      </div>
      <div style={{ padding: '24px' }}>
        <div style={{ marginBottom: '16px' }}>
          <h4 style={{ fontSize: '12px', fontWeight: '500', color: '#999999', marginBottom: '8px' }}>主诊断</h4>
          <p style={{ color: '#333333', fontWeight: '500' }}>{keyInfo.mainDiagnosis}</p>
        </div>
        <div style={{ marginBottom: '16px' }}>
          <h4 style={{ fontSize: '12px', fontWeight: '500', color: '#999999', marginBottom: '8px' }}>主要用药</h4>
          <ul style={{ paddingLeft: '16px', margin: 0 }}>
            {keyInfo.medications.length > 0 ? (
              keyInfo.medications.map((medication: string, index: number) => (
                <li key={index} style={{ color: '#333333', marginBottom: '4px' }}>{medication}</li>
              ))
            ) : (
              <li style={{ color: '#999999' }}>无</li>
            )}
          </ul>
        </div>
        <div style={{ marginBottom: '16px' }}>
          <h4 style={{ fontSize: '12px', fontWeight: '500', color: '#999999', marginBottom: '8px' }}>手术名称</h4>
          <ul style={{ paddingLeft: '16px', margin: 0 }}>
            {keyInfo.operations.length > 0 ? (
              keyInfo.operations.map((operation: string, index: number) => (
                <li key={index} style={{ color: '#333333', marginBottom: '4px' }}>{operation}</li>
              ))
            ) : (
              <li style={{ color: '#999999' }}>无</li>
            )}
          </ul>
        </div>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
          <div>
            <h4 style={{ fontSize: '12px', fontWeight: '500', color: '#999999', marginBottom: '8px' }}>入院时间</h4>
            <p style={{ color: '#333333' }}>{formatDate(keyInfo.admissionDate)}</p>
          </div>
          <div>
            <h4 style={{ fontSize: '12px', fontWeight: '500', color: '#999999', marginBottom: '8px' }}>出院时间</h4>
            <p style={{ color: '#333333' }}>{formatDate(keyInfo.dischargeDate)}</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default KeyInfoCard;
