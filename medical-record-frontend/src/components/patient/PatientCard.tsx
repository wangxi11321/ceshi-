import React from 'react';
import type { Patient } from '../../types';


interface PatientCardProps {
  patient: Patient | null;
}

const PatientCard: React.FC<PatientCardProps> = ({ patient }) => {
  if (!patient) {
    return null;
  }

  // 兼容处理：优先使用新字段，fallback到旧字段
  const name = patient.name || patient.patId || '-';
  const gender = patient.gender || patient.sex || '-';
  const age = patient.age || (patient.xsnl ? parseInt(patient.xsnl.replace(/\D/g, '')) || 0 : 0);
  const medicalRecordNumber = patient.medicalRecordNumber || patient.blh || patient.medicalNum || '-';
  const admissionDate = patient.admissionDate || patient.ryrq || '-';
  const dischargeDate = patient.dischargeDate || patient.outHospTime || '-';
  const admissionDepartment = patient.admissionDepartment || patient.ryksmc || '-';
  const dischargeDepartment = patient.dischargeDepartment || patient.cyksmc || '-';

  return (
    <div style={{ 
      backgroundColor: '#FFFFFF', 
      borderRadius: '12px', 
      border: '1px solid #E2E8F0', 
      boxShadow: '0 1px 3px rgba(0,0,0,0.05)',
      overflow: 'hidden',
      transition: 'box-shadow 0.2s ease-in-out',
      '&:hover': {
        boxShadow: '0 4px 6px rgba(0,0,0,0.08), 0 2px 4px rgba(0,0,0,0.06)'
      }
    }}>
      {/* 蓝色标题栏 */}
      <div style={{ backgroundColor: '#0EA5E9', color: 'white', padding: '16px 20px' }}>
        <h2 style={{ fontSize: '18px', fontWeight: '600', margin: 0 }}>患者信息</h2>
      </div>

      <div style={{ padding: '20px' }}>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '16px' }}>
          {/* 左侧 - 患者基本信息 */}
          <div>
            <div style={{ backgroundColor: '#F5F7FA', padding: '16px', borderRadius: '8px', textAlign: 'center' }}>
              <div style={{ fontSize: '32px', fontWeight: 'bold', color: '#0EA5E9', marginBottom: '8px' }}>{name}</div>
              <div style={{ color: '#475569' }}>{gender} | {age}岁</div>
              <div style={{ marginTop: '12px', fontSize: '12px', color: '#94A3B8' }}>病案号: {medicalRecordNumber}</div>
            </div>
          </div>

          {/* 右侧 - 详细信息 */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '16px' }}>
            <div>
              <h3 style={{ fontSize: '12px', fontWeight: '500', color: '#94A3B8', marginBottom: '4px' }}>入院日期</h3>
              <p style={{ color: '#475569' }}>{admissionDate}</p>
            </div>
            <div>
              <h3 style={{ fontSize: '12px', fontWeight: '500', color: '#94A3B8', marginBottom: '4px' }}>入院科室</h3>
              <p style={{ color: '#475569' }}>{admissionDepartment}</p>
            </div>
            <div>
              <h3 style={{ fontSize: '12px', fontWeight: '500', color: '#94A3B8', marginBottom: '4px' }}>住院天数</h3>
              <p style={{ color: '#475569' }}>{patient.admissionDays || '-'}天</p>
            </div>
            <div>
              <h3 style={{ fontSize: '12px', fontWeight: '500', color: '#94A3B8', marginBottom: '4px' }}>床位号</h3>
              <p style={{ color: '#475569' }}>{patient.bedNumber || '-'}</p>
            </div>
            {dischargeDepartment && dischargeDepartment !== '-' && (
              <div>
                <h3 style={{ fontSize: '12px', fontWeight: '500', color: '#94A3B8', marginBottom: '4px' }}>出院科室</h3>
                <p style={{ color: '#475569' }}>{dischargeDepartment}</p>
              </div>
            )}
            {dischargeDate && dischargeDate !== '-' && (
              <div>
                <h3 style={{ fontSize: '12px', fontWeight: '500', color: '#94A3B8', marginBottom: '4px' }}>出院日期</h3>
                <p style={{ color: '#475569' }}>{dischargeDate}</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default PatientCard;
