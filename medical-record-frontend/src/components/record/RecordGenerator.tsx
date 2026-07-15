import React, { useState, useCallback } from 'react';
import { patientApi } from '../../services/api';
import { useAppStore } from '../../store';
import Button from '../ui/Button';
import { RefreshCw, Save, Check, Edit } from 'lucide-react';

interface DischargeRecordData {
  syxh: string;
  briefHistory: string;
  treatmentProcess: string;
  dischargeCondition: string;
  dischargeDiagnosis: string;
  dischargeAdvice: string;
  generatedContent: string;
  admissionDiagnosis: string;
  auxiliaryExams: string;
}

const RecordGenerator: React.FC = () => {
  const [isEditing, setIsEditing] = useState(false);
  const [editedContent, setEditedContent] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const currentPatient = useAppStore((state) => state.currentPatient);
  const isGenerating = useAppStore((state) => state.isGenerating);
  const generatedContent = useAppStore((state) => state.generatedContent);
  const setIsGenerating = useAppStore((state) => state.setIsGenerating);
  const setGeneratedContent = useAppStore((state) => state.setGeneratedContent);
  const setKeyInfo = useAppStore((state) => state.setKeyInfo);

  // 生成出院记录
  const handleGenerate = useCallback(async () => {
    if (!currentPatient) {
      alert('请先搜索患者');
      return;
    }

    setIsLoading(true);
    setIsGenerating(true);
    setGeneratedContent('');
    setEditedContent('');

    try {
      // 1. 获取入院诊断
      // @ts-ignore - API 方法待实现
      const admissionDiagnosis = await patientApi.getAdmissionDiagnosis?.(currentPatient.syxh) || '';

      // 2. 获取辅助检查结果
      // @ts-ignore - API 方法待实现
      const auxiliaryExamsData = await patientApi.getAuxiliaryExams?.(currentPatient.syxh);
      const auxiliaryExams = auxiliaryExamsData?.auxiliaryExams || '';

      // 3. 生成出院记录（调用generate-discharge-record接口）
      const generateRequest = {
        syxh: currentPatient.syxh || '',
        name: currentPatient.name || '',
        admissionDate: currentPatient.admissionDate || '',
        dischargeDate: currentPatient.dischargeDate || '',
        admissionDepartment: currentPatient.admissionDepartment || '',
        dischargeDepartment: currentPatient.dischargeDepartment || '',
        admissionDays: currentPatient.admissionDays || 0,
        inHospRecord: currentPatient.inHospRecord || {},
        outHospRecord: currentPatient.outHospRecord || {},
        operationRecords: currentPatient.operationRecords || {},
        wardRoundRecords: currentPatient.wardRoundRecords || {},
        diagnoses: currentPatient.diagnoses || {},
        procedures: currentPatient.procedures || [],
        auxiliaryExams: auxiliaryExamsData || {},
        admissionDiagnosis: admissionDiagnosis || '',
      };

      // @ts-ignore - API 方法待实现
      const dischargeRecordResponse = await patientApi.generateDischargeRecord?.(generateRequest) || {};

      // 4. 获取出院诊断（调用clinical-predict接口）
      // @ts-ignore - API 方法待实现
      const dischargeDiagnosis = await patientApi.getDischargeDiagnosis?.(currentPatient.syxh) || '';

      // 5. 整合数据
      const recordData: DischargeRecordData = {
        syxh: currentPatient.syxh || '',
        briefHistory: dischargeRecordResponse?.briefHistory || extractBriefHistory(currentPatient),
        treatmentProcess: dischargeRecordResponse?.treatmentProcess || extractTreatmentProcess(currentPatient),
        dischargeCondition: dischargeRecordResponse?.dischargeCondition || extractDischargeCondition(currentPatient),
        dischargeDiagnosis: dischargeDiagnosis || dischargeRecordResponse?.dischargeDiagnosis || extractDischargeDiagnosis(currentPatient),
        dischargeAdvice: dischargeRecordResponse?.dischargeAdvice || extractDischargeAdvice(currentPatient),
        generatedContent: dischargeRecordResponse?.generatedContent || '',
        admissionDiagnosis: admissionDiagnosis || extractAdmissionDiagnosis(currentPatient),
        auxiliaryExams: auxiliaryExams,
      };

      // 6. 生成格式化的出院记录内容
      const formattedContent = formatDischargeRecord(recordData, currentPatient);
      setGeneratedContent(formattedContent);
      setEditedContent(formattedContent);

      // 7. 设置关键信息
      setKeyInfo({
        mainDiagnosis: recordData.dischargeDiagnosis,
        medications: ['药物治疗'],
        operations: [],
        admissionDate: currentPatient.admissionDate,
        dischargeDate: currentPatient.dischargeDate || new Date().toISOString().split('T')[0],
      });

    } catch (error) {
      console.error('生成出院记录失败:', error);
      alert('生成出院记录失败，请重试');
    } finally {
      setIsLoading(false);
      setIsGenerating(false);
    }
  }, [currentPatient, setIsGenerating, setGeneratedContent, setKeyInfo]);

  // 格式化出院记录（按照图片格式）
  const formatDischargeRecord = (data: DischargeRecordData, patient: any): string => {
    const today = new Date().toISOString().split('T')[0];

    let content = '';

    // 医疗机构名称（居中）
    content += `[医疗机构名称]\n\n`;

    // 出院记录标题（居中）
    content += `出院记录\n\n`;

    // 第一行：姓名、科室、床位号、住院号
    content += `姓名：${patient.name || ''}\t`;
    content += `科室：${patient.admissionDepartment || ''}\t`;
    content += `床位号：${patient.bedNumber || ''}\t`;
    content += `住院号：${patient.medicalRecordNumber || ''}\n`;

    // 第二行：姓名（左）、入院日期（右）
    content += `姓名：${patient.name || ''}\t`;
    content += `入院日期：${patient.admissionDate || ''}\n`;

    // 第三行：性别（左）、出院日期（右）
    content += `性别：${patient.gender || ''}\t`;
    content += `出院日期：${patient.dischargeDate || today}\n`;

    // 第四行：年龄（左）、住院天数（右）
    content += `年龄：${patient.age || ''}岁\t`;
    content += `住院天数：${patient.admissionDays || 0}天\n\n`;

    // 入院情况
    content += `入院情况：${data.briefHistory || extractAdmissionCondition(patient)}\n\n`;

    // 入院诊断
    content += `入院诊断：${data.admissionDiagnosis || extractAdmissionDiagnosis(patient)}\n\n`;

    // 诊疗经过
    content += `诊疗经过：${data.treatmentProcess || ''}\n\n`;

    // 出院诊断
    content += `出院诊断：${data.dischargeDiagnosis || ''}\n\n`;

    // 出院情况
    content += `出院情况：${data.dischargeCondition || ''}\n\n`;

    // 出院医嘱
    content += `出院医嘱：${data.dischargeAdvice || '1. 注意休息\n2. 定期复查\n3. 遵医嘱服药\n4. 不适随诊'}\n\n`;

    // 签名行
    content += `上级医师：[上级医师签名]\t`;
    content += `医师：[医师签名]\n`;

    // 记录时间
    content += `记录时间：${today}\n`;

    // 页码
    content += `第 页`;

    return content;
  };

  // 从患者数据中提取信息的方法
  const extractBriefHistory = (patient: any): string => {
    if (patient?.inHospRecord?.['现病史：']) {
      return patient.inHospRecord['现病史：'];
    }
    if (patient?.inHospRecord?.['主诉：']) {
      return patient.inHospRecord['主诉：'];
    }
    return '';
  };

  const extractTreatmentProcess = (patient: any): string => {
    if (patient?.outHospRecord?.['诊疗经过：']) {
      return patient.outHospRecord['诊疗经过：'];
    }
    return '';
  };

  const extractDischargeCondition = (patient: any): string => {
    if (patient?.outHospRecord?.['出院情况：']) {
      return patient.outHospRecord['出院情况：'];
    }
    if (patient?.outHospRecord?.['出院时症状与体征：']) {
      return patient.outHospRecord['出院时症状与体征：'];
    }
    return '';
  };

  const extractDischargeDiagnosis = (patient: any): string => {
    if (patient?.outHospRecord?.['出院诊断：']) {
      return patient.outHospRecord['出院诊断：'];
    }
    if (patient?.diagnoses?.main?.name) {
      return patient.diagnoses.main.name;
    }
    return '';
  };

  const extractDischargeAdvice = (patient: any): string => {
    if (patient?.outHospRecord?.['出院医嘱：']) {
      return patient.outHospRecord['出院医嘱：'];
    }
    return '1. 注意休息\n2. 定期复查\n3. 遵医嘱服药\n4. 不适随诊';
  };

  const extractAdmissionCondition = (patient: any): string => {
    if (patient?.inHospRecord?.['现病史：']) {
      return patient.inHospRecord['现病史：'];
    }
    return '';
  };

  const extractAdmissionDiagnosis = (patient: any): string => {
    if (patient?.inHospRecord?.['入院诊断：']) {
      return patient.inHospRecord['入院诊断：'];
    }
    if (patient?.diagnoses?.main?.name) {
      return patient.diagnoses.main.name;
    }
    return '';
  };

  // 保存草稿
  const handleSaveDraft = useCallback(() => {
    if (!currentPatient || !editedContent.trim()) {
      return;
    }

    // @ts-ignore - API 方法待实现
    patientApi.saveDraft?.({
      syxh: currentPatient.syxh,
      recordType: '出院记录',
      content: editedContent,
    }).then(() => {
      alert('草稿保存成功');
    }).catch((error: any) => {
      console.error('保存草稿失败:', error);
      alert('保存草稿失败');
    });
  }, [currentPatient, editedContent]);

  // 提交归档
  const handleSubmit = useCallback(() => {
    if (!currentPatient || !editedContent.trim()) {
      return;
    }

    if (window.confirm('确定要提交归档吗？提交后将无法修改。')) {
      // @ts-ignore - API 方法待实现
      patientApi.submitRecord?.({
        syxh: currentPatient.syxh,
        recordType: '出院记录',
        content: editedContent,
      }).then(() => {
        alert('提交成功');
      }).catch((error: any) => {
        console.error('提交失败:', error);
        alert('提交失败');
      });
    }
  }, [currentPatient, editedContent]);

  return (
    <div>
      {/* 生成按钮 */}
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '12px', marginBottom: '24px' }}>
        <Button
          onClick={handleGenerate}
          isLoading={isLoading || isGenerating}
          disabled={!currentPatient}
          style={{
            backgroundColor: '#1E88E5',
            color: 'white',
            padding: '12px 24px',
            borderRadius: '6px',
            display: 'flex',
            alignItems: 'center',
            gap: '8px'
          }}
        >
          <RefreshCw size={18} />
          生成出院记录
        </Button>

        {generatedContent && (
          <>
            <Button
              onClick={() => setIsEditing(!isEditing)}
              style={{
                backgroundColor: '#64B5F6',
                color: 'white',
                padding: '12px 24px',
                borderRadius: '6px',
                display: 'flex',
                alignItems: 'center',
                gap: '8px'
              }}
            >
              <Edit size={18} />
              {isEditing ? '预览' : '编辑'}
            </Button>
            <Button
              onClick={handleSaveDraft}
              style={{
                border: '1px solid #e5e5e5',
                backgroundColor: 'white',
                color: '#333',
                padding: '12px 24px',
                borderRadius: '6px',
                display: 'flex',
                alignItems: 'center',
                gap: '8px'
              }}
            >
              <Save size={18} />
              保存草稿
            </Button>
            <Button
              onClick={handleSubmit}
              style={{
                border: '1px solid #1E88E5',
                backgroundColor: 'white',
                color: '#1E88E5',
                padding: '12px 24px',
                borderRadius: '6px',
                display: 'flex',
                alignItems: 'center',
                gap: '8px'
              }}
            >
              <Check size={18} />
              提交归档
            </Button>
          </>
        )}
      </div>

      {/* 出院记录展示区域 */}
      {generatedContent && (
        <div style={{
          backgroundColor: 'white',
          border: '1px solid #e5e5e5',
          borderRadius: '8px',
          padding: '24px',
          minHeight: '600px'
        }}>
          {isEditing ? (
            <textarea
              value={editedContent}
              onChange={(e) => setEditedContent(e.target.value)}
              style={{
                width: '100%',
                minHeight: '600px',
                border: '1px solid #ddd',
                borderRadius: '4px',
                padding: '16px',
                fontFamily: 'monospace',
                fontSize: '14px',
                lineHeight: '1.8',
                resize: 'vertical'
              }}
            />
          ) : (
            <div style={{
              fontFamily: 'monospace',
              fontSize: '14px',
              lineHeight: '1.8',
              whiteSpace: 'pre-wrap'
            }}>
              {generatedContent}
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default RecordGenerator;
