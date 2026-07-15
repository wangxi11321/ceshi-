import React, { useState } from 'react';
import { useAppStore } from '../../store';
import Button from '../ui/Button';
import Input from '../ui/Input';
import { Edit, Save, X } from 'lucide-react';

const ClinicalInfoInput: React.FC = () => {
  const currentPatient = useAppStore((state) => state.currentPatient);
  const setCurrentPatient = useAppStore((state) => state.setCurrentPatient);
  
  // 编辑状态
  const [isEditing, setIsEditing] = useState(false);
  // 编辑中的患者信息
  const [editedPatient, setEditedPatient] = useState<any>(null);

  // 开始编辑
  const handleStartEdit = () => {
    if (currentPatient) {
      setEditedPatient({ ...currentPatient });
      setIsEditing(true);
    }
  };

  // 保存编辑
  const handleSaveEdit = () => {
    if (editedPatient) {
      setCurrentPatient(editedPatient);
      setIsEditing(false);
    }
  };

  // 取消编辑
  const handleCancelEdit = () => {
    setEditedPatient(null);
    setIsEditing(false);
  };

  // 处理输入变化
  const handleInputChange = (field: string, value: string) => {
    if (editedPatient) {
      setEditedPatient((prev: any) => ({
        ...prev,
        [field]: value
      }));
    }
  };

  // 生成诊疗过程展示内容
  const generateClinicalInfoDisplay = () => {
    if (!currentPatient) {
      return '请先搜索患者';
    }

    let content = '';
    const patient = currentPatient;

    // 基本信息
    content += `【基本信息】\n`;
    content += `患者标识: ${patient.syxh || '未知'}\n`;
    content += `姓名: ${patient.name || '未知'}\n`;
    content += `性别: ${patient.gender || '未知'}\n`;
    content += `年龄: ${patient.age || 0}岁\n`;
    content += `病历号: ${patient.medicalRecordNumber || '未知'}\n`;
    content += `入院科室: ${patient.admissionDepartment || '未知'}\n`;
    content += `出院科室: ${patient.dischargeDepartment || '未知'}\n`;
    content += `入院日期: ${patient.admissionDate || '未知'}\n`;
    content += `出院日期: ${patient.dischargeDate || '未知'}\n`;
    content += `住院天数: ${patient.admissionDays || 0}天\n\n`;

    // 诊断信息
    if (patient.diagnoses) {
      content += `【诊断信息】\n`;
      if (patient.diagnoses.main) {
        content += `主要诊断: ${patient.diagnoses.main.name || '未知'}\n`;
      }
      if (patient.diagnoses.others && patient.diagnoses.others.length > 0) {
        content += `其他诊断:\n`;
        patient.diagnoses.others.forEach((diag: any, index: number) => {
          content += `  ${index + 1}. ${diag.name || '未知'}\n`;
        });
      }
      content += `\n`;
    }

    // 手术操作
    if (patient.procedures && patient.procedures.length > 0) {
      content += `【手术操作】\n`;
      patient.procedures.forEach((proc: any, index: number) => {
        content += `${index + 1}. ${proc.name || '未知'} (${proc.date || '未知'})\n`;
      });
      content += `\n`;
    }

    // 入院记录详情
    if (patient.inHospRecord) {
      content += `【入院记录详情】\n`;
      Object.entries(patient.inHospRecord).forEach(([key, value]) => {
        if (value && typeof value === 'string' && value.trim()) {
          content += `${key}: ${value}\n`;
        }
      });
      content += `\n`;
    }

    // 出院记录详情
    if (patient.outHospRecord) {
      content += `【出院记录详情】\n`;
      Object.entries(patient.outHospRecord).forEach(([key, value]) => {
        if (value && typeof value === 'string' && value.trim()) {
          content += `${key}: ${value}\n`;
        }
      });
      content += `\n`;
    }

    // 手术记录
    if (patient.operationRecords) {
      content += `【手术记录】\n`;
      Object.entries(patient.operationRecords).forEach(([key, value]) => {
        if (value && typeof value === 'string' && value.trim()) {
          content += `${key}: ${value}\n`;
        }
      });
      content += `\n`;
    }

    // 查房记录
    if (patient.wardRoundRecords) {
      content += `【查房记录】\n`;
      Object.entries(patient.wardRoundRecords).forEach(([key, value]) => {
        if (value && typeof value === 'string' && value.trim()) {
          content += `${key}: ${value}\n`;
        }
      });
      content += `\n`;
    }

    // 主任医师查房记录
    if (patient.chiefWardRoundRecord) {
      content += `【主任医师查房记录】\n`;
      if (typeof patient.chiefWardRoundRecord === 'string') {
        content += `${patient.chiefWardRoundRecord}\n`;
      } else if (typeof patient.chiefWardRoundRecord === 'object') {
        Object.entries(patient.chiefWardRoundRecord).forEach(([key, value]) => {
          if (value && typeof value === 'string' && value.trim()) {
            content += `${key}: ${value}\n`;
          }
        });
      }
      content += `\n`;
    }

    // 其他记录
    const otherRecords = [
      { name: '转入记录', data: patient.transferInRecord },
      { name: '转出记录', data: patient.transferOutRecord },
      { name: '有创操作记录', data: patient.invasiveProcedureRecord },
      { name: '会诊申请记录', data: patient.consultationApplicationRecord },
      { name: '副主任医师查房记录', data: patient.associateChiefWardRoundRecord },
      { name: '剖宫产记录', data: patient.cesareanSectionRecord },
      { name: '阴道分娩记录', data: patient.vaginalDeliveryRecord },
      { name: '日间手术24小时记录', data: patient.daySurgery24hRecord },
      { name: '24小时内入院死亡记录', data: patient.deathWithin24hRecord },
      { name: '危急值记录', data: patient.criticalValueRecord },
      { name: '抢救记录', data: patient.rescueRecord },
      { name: '输血记录', data: patient.bloodTransfusionRecord },
    ];

    otherRecords.forEach(({ name, data }) => {
      if (data) {
        content += `【${name}】\n`;
        if (typeof data === 'string') {
          content += `${data}\n`;
        } else if (typeof data === 'object') {
          Object.entries(data).forEach(([key, value]) => {
            if (value && typeof value === 'string' && value.trim()) {
              content += `${key}: ${value}\n`;
            }
          });
        }
        content += `\n`;
      }
    });

    // 临时医嘱
    if (patient.tempMedicalOrders && patient.tempMedicalOrders.length > 0) {
      content += `【临时医嘱】\n`;
      patient.tempMedicalOrders.forEach((order: any, index: number) => {
        content += `${index + 1}. `;
        Object.entries(order).forEach(([key, value]) => {
          if (value && typeof value === 'string' && value.trim()) {
            content += `${key}: ${value}; `;
          }
        });
        content += `\n`;
      });
      content += `\n`;
    }

    // 检查结果
    if (patient.risResults && patient.risResults.length > 0) {
      content += `【检查结果】\n`;
      patient.risResults.forEach((result: any, index: number) => {
        content += `${index + 1}. `;
        Object.entries(result).forEach(([key, value]) => {
          if (value && typeof value === 'string' && value.trim()) {
            content += `${key}: ${value}; `;
          }
        });
        content += `\n`;
      });
      content += `\n`;
    }

    // 病理结果
    if (patient.pathologyResult && patient.pathologyResult.length > 0) {
      content += `【病理结果】\n`;
      patient.pathologyResult.forEach((result: any, index: number) => {
        content += `${index + 1}. `;
        Object.entries(result).forEach(([key, value]) => {
          if (value && typeof value === 'string' && value.trim()) {
            content += `${key}: ${value}; `;
          }
        });
        content += `\n`;
      });
      content += `\n`;
    }

    return content || '暂无诊疗信息';
  };

  const displayContent = generateClinicalInfoDisplay();

  return (
    <div>

      {/* 编辑模式 */}
      {isEditing && editedPatient && (
        <div style={{ marginBottom: '24px' }}>
          <h3 style={{ fontSize: '16px', fontWeight: 'bold', color: '#333', marginBottom: '16px' }}>编辑患者医疗信息</h3>
          
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '16px', marginBottom: '24px' }}>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>姓名</label>
              <Input
                value={editedPatient.name || ''}
                onChange={(e) => handleInputChange('name', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>性别</label>
              <Input
                value={editedPatient.gender || ''}
                onChange={(e) => handleInputChange('gender', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>年龄</label>
              <Input
                type="number"
                value={editedPatient.age || ''}
                onChange={(e) => handleInputChange('age', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>病历号</label>
              <Input
                value={editedPatient.medicalRecordNumber || ''}
                onChange={(e) => handleInputChange('medicalRecordNumber', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>入院科室</label>
              <Input
                value={editedPatient.admissionDepartment || ''}
                onChange={(e) => handleInputChange('admissionDepartment', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>出院科室</label>
              <Input
                value={editedPatient.dischargeDepartment || ''}
                onChange={(e) => handleInputChange('dischargeDepartment', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>入院日期</label>
              <Input
                type="date"
                value={editedPatient.admissionDate || ''}
                onChange={(e) => handleInputChange('admissionDate', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>出院日期</label>
              <Input
                type="date"
                value={editedPatient.dischargeDate || ''}
                onChange={(e) => handleInputChange('dischargeDate', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>住院天数</label>
              <Input
                type="number"
                value={editedPatient.admissionDays || ''}
                onChange={(e) => handleInputChange('admissionDays', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '14px', color: '#666', marginBottom: '4px' }}>床位号</label>
              <Input
                value={editedPatient.bedNumber || ''}
                onChange={(e) => handleInputChange('bedNumber', e.target.value)}
                style={{ width: '100%' }}
              />
            </div>
          </div>
          
          {/* 操作按钮 */}
          <div style={{ display: 'flex', gap: '12px', justifyContent: 'flex-end' }}>
            <Button
              onClick={handleCancelEdit}
              style={{
                border: '1px solid #e5e5e5',
                backgroundColor: 'white',
                color: '#333',
                padding: '8px 16px',
                borderRadius: '6px',
                display: 'flex',
                alignItems: 'center',
                gap: '8px'
              }}
            >
              <X size={16} />
              取消
            </Button>
            <Button
              onClick={handleSaveEdit}
              style={{
                backgroundColor: '#4CAF50',
                color: 'white',
                padding: '8px 16px',
                borderRadius: '6px',
                display: 'flex',
                alignItems: 'center',
                gap: '8px'
              }}
            >
              <Save size={16} />
              保存
            </Button>
          </div>
        </div>
      )}

      {/* 医疗信息展示 */}
      <div>
        <label style={{ display: 'block', fontSize: '14px', fontWeight: '500', color: '#374151', marginBottom: '8px' }}>
          诊疗过程
        </label>
        <div
          style={{
            width: '100%',
            minHeight: '400px',
            maxHeight: '600px',
            overflow: 'auto',
            padding: '12px',
            border: '1px solid #D1D5DB',
            borderRadius: '6px',
            backgroundColor: '#F9FAFB',
            fontFamily: 'monospace',
            fontSize: '13px',
            lineHeight: '1.6',
            whiteSpace: 'pre-wrap',
            wordWrap: 'break-word',
          }}
        >
          {displayContent}
        </div>
        <p style={{ fontSize: '12px', color: '#999999', marginTop: '8px' }}>
          以上信息来自患者病历数据，将用于生成出院记录
        </p>
      </div>
    </div>
  );
};

export default ClinicalInfoInput;
