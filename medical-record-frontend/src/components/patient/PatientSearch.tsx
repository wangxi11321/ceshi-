import React, { useState, useCallback } from 'react';
import { useMutation } from '@tanstack/react-query';
import { patientApi } from '../../services/api';
import type { Patient, PageResult } from '../../types';
import { useAppStore } from '../../store';
import Input from '../ui/Input';
import Button from '../ui/Button';
import { Search, RefreshCw, ChevronLeft, ChevronRight } from 'lucide-react';

const PatientSearch: React.FC = () => {
  // 搜索条件状态
  const [searchParams, setSearchParams] = useState({
    syxh: '', // 首页序号
    blh: '', // 病案号
    name: '', // 姓名
    dischargeDate: '', // 出院日期（精确匹配）
  });

  // 分页状态
  const [pagination, setPagination] = useState({
    pageNum: 1,
    pageSize: 10,
    total: 0,
    pages: 0
  });

  // 搜索结果（支持多条记录）
  const [searchResults, setSearchResults] = useState<Patient[]>([]);
  const [selectedPatient, setSelectedPatient] = useState<Patient | null>(null);

  const setCurrentPatient = useAppStore((state) => state.setCurrentPatient);
  const setClinicalInfo = useAppStore((state) => state.setClinicalInfo);
  const currentPatient = useAppStore((state) => state.currentPatient);
  const isGenerating = useAppStore((state) => state.isGenerating);
  const setIsGenerating = useAppStore((state) => state.setIsGenerating);
  const setGeneratedContent = useAppStore((state) => state.setGeneratedContent);
  const setKeyInfo = useAppStore((state) => state.setKeyInfo);
  const [isLoadingGenerate, setIsLoadingGenerate] = useState(false);

  const searchPatientMutation = useMutation({
    mutationFn: async ({ params, pageNum, pageSize }: { params: any; pageNum: number; pageSize: number }) => {
      // 构建查询参数，只传非空值
      const queryParams: any = {};
      if (params.syxh?.trim()) queryParams.syxh = params.syxh.trim();
      if (params.blh?.trim()) queryParams.blh = params.blh.trim();
      if (params.name?.trim()) queryParams.name = params.name.trim();
      if (params.dischargeDate?.trim()) queryParams.dischargeDate = params.dischargeDate.trim();

      // 调用后端搜索接口（分页）
      const request = {
        pageNum,
        pageSize,
        params: queryParams
      };
      const response = await patientApi.searchByParams(request);
      return response.data as PageResult<Patient>;
    },
    onSuccess: (data: PageResult<Patient>) => {
      setSearchResults(data.list);
      setPagination({
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        total: data.total,
        pages: data.pages
      });
      // 如果只有一条结果，自动选中并设置到 store
      if (data.list.length === 1) {
        setSelectedPatient(data.list[0]);
        setCurrentPatient(data.list[0]);
        const clinicalInfo = generateClinicalInfo(data.list[0]);
        setClinicalInfo(clinicalInfo);
      } else if (data.list.length > 1) {
        // 多条结果时，清空当前选中，等待用户选择
        setSelectedPatient(null);
        setCurrentPatient(null);
        setClinicalInfo('');
      }
    },
    onError: (error) => {
      console.error('搜索患者失败:', error);
      setSearchResults([]);
      setSelectedPatient(null);
    },
  });

  const generateClinicalInfo = (patient: Patient): string => {
    let info = '';
    
    // 基本信息
    info += `患者${patient.name}，${patient.gender}，${patient.age}岁，因`;
    
    // 诊断信息
    if (patient.diagnoses?.main) {
      info += `${patient.diagnoses.main.name}于${patient.admissionDate}入院`;
    } else if (patient.primaryDiagnosis) {
      info += `${patient.primaryDiagnosis}于${patient.admissionDate}入院`;
    } else {
      info += `不适于${patient.admissionDate}入院`;
    }
    
    // 入院科室
    info += `，入院科室为${patient.admissionDepartment}。\n\n`;
    
    // 手术操作信息
    if (patient.procedures && patient.procedures.length > 0) {
      info += '入院后行以下手术操作：\n';
      patient.procedures.forEach((proc: any, index: number) => {
        info += `${index + 1}. ${proc.name}（${proc.date}）\n`;
      });
      info += '\n';
    }
    
    // 诊断信息
    if (patient.diagnoses) {
      if (patient.diagnoses.main) {
        info += `主要诊断：${patient.diagnoses.main.name}\n`;
      }
      if (patient.diagnoses.others && patient.diagnoses.others.length > 0) {
        info += '其他诊断：\n';
        patient.diagnoses.others.forEach((diag: any, index: number) => {
          info += `${index + 1}. ${diag.name}\n`;
        });
      }
      info += '\n';
    }
    
    // 住院天数
    info += `患者住院${patient.admissionDays}天，于${patient.dischargeDate}出院。`;
    
    return info;
  };

  const handleSearch = useCallback(() => {
    // 验证至少有一个搜索条件
    const hasSearchParam = Object.values(searchParams).some(value => value.trim() !== '');
    if (hasSearchParam) {
      setSearchResults([]); // 清空之前的搜索结果
      setSelectedPatient(null); // 清空之前的选择
      setPagination(prev => ({ ...prev, pageNum: 1 })); // 重置到第一页
      searchPatientMutation.mutate({ params: searchParams, pageNum: 1, pageSize: pagination.pageSize });
    }
  }, [searchParams, searchPatientMutation, pagination.pageSize]);

  // 处理分页切换
  const handlePageChange = useCallback((newPage: number) => {
    if (newPage < 1 || newPage > pagination.pages) return;
    setPagination(prev => ({ ...prev, pageNum: newPage }));
    searchPatientMutation.mutate({ params: searchParams, pageNum: newPage, pageSize: pagination.pageSize });
  }, [searchParams, pagination.pages, pagination.pageSize, searchPatientMutation]);

  // 选择患者（从多条结果中）
  const handleSelectPatient = useCallback((patient: Patient) => {
    setSelectedPatient(patient);
    setCurrentPatient(patient);
    const clinicalInfo = generateClinicalInfo(patient);
    setClinicalInfo(clinicalInfo);
  }, [setCurrentPatient, setClinicalInfo]);

  const handleKeyPress = useCallback((e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleSearch();
    }
  }, [handleSearch]);

  const handleGenerate = useCallback(async () => {
    // 优先使用选中的患者，如果没有则使用 store 中的当前患者
    const targetPatient = selectedPatient || currentPatient;
    if (!targetPatient) {
      alert('请先搜索并选择患者');
      return;
    }
    setIsLoadingGenerate(true);
    setIsGenerating(true);
    setGeneratedContent('');
    try {
      // @ts-ignore - API 方法待实现
      const admissionDiagnosis = await patientApi.getAdmissionDiagnosis?.(targetPatient.syxh) || '';
      // @ts-ignore - API 方法待实现
      const auxiliaryExamsData = await patientApi.getAuxiliaryExams?.(targetPatient.syxh);
      const auxiliaryExams = (auxiliaryExamsData as any)?.auxiliaryExams || '';

      // 构建与CaseCoding字段一致的请求参数
      const patientData = targetPatient as any;
      const generateRequest = {
        // 基本信息（CaseCoding字段）
        patId: patientData.patId || patientData.syxh || '',
        blh: patientData.blh || patientData.medicalRecordNumber || '',
        medicalNum: patientData.medicalNum || '',
        xsnl: patientData.xsnl || '',
        sex: patientData.sex || patientData.gender || '',
        ryrq: patientData.ryrq || patientData.admissionDate || '',
        outHospTime: patientData.outHospTime || patientData.dischargeDate || '',
        ryksmc: patientData.ryksmc || patientData.admissionDepartment || '',
        cyksmc: patientData.cyksmc || patientData.dischargeDepartment || '',

        // 兼容旧字段
        syxh: patientData.syxh || patientData.patId || '',
        name: patientData.name || '',
        admissionDate: patientData.admissionDate || patientData.ryrq || '',
        dischargeDate: patientData.dischargeDate || patientData.outHospTime || '',
        admissionDepartment: patientData.admissionDepartment || patientData.ryksmc || '',
        dischargeDepartment: patientData.dischargeDepartment || patientData.cyksmc || '',
        admissionDays: patientData.admissionDays || 0,

        // 医疗记录（CaseCoding Map类型字段）
        inHospRecord: patientData.inHospRecord || {},
        outHospRecord: patientData.outHospRecord || {},
        operationRecords: patientData.operationRecords || {},
        transferInRecord: patientData.transferInRecord || {},
        transferOutRecord: patientData.transferOutRecord || {},
        invasiveProcedureRecord: patientData.invasiveProcedureRecord || {},
        chiefWardRoundRecord: patientData.chiefWardRoundRecord || {},
        associateChiefWardRoundRecord: patientData.associateChiefWardRoundRecord || {},
        cesareanSectionRecord: patientData.cesareanSectionRecord || {},
        vaginalDeliveryRecord: patientData.vaginalDeliveryRecord || {},
        daySurgery24hRecord: patientData.daySurgery24hRecord || {},
        deathWithin24hRecord: patientData.deathWithin24hRecord || {},
        criticalValueRecord: patientData.criticalValueRecord || {},
        rescueRecord: patientData.rescueRecord || {},
        bloodTransfusionRecord: patientData.bloodTransfusionRecord || {},

        // 兼容旧字段
        wardRoundRecords: patientData.wardRoundRecords || {},

        // 诊断与手术
        diagnoses: patientData.diagnoses || patientData.diagnoses || [],
        procedures: patientData.procedures || [],

        // 医嘱与检查
        tempMedicalOrders: patientData.tempMedicalOrders || [],
        risResults: patientData.risResults || [],
        pathologyResult: patientData.pathologyResult || [],
        examResults: patientData.examResults || null,

        // 其他参数
        auxiliaryExams: auxiliaryExams,
        admissionDiagnosis: admissionDiagnosis || '',
      };
      // @ts-ignore - API 方法待实现
      const recordData = await patientApi.generateDischargeRecord?.(generateRequest) as any;

      // 处理后端返回的数据
      // 后端可能返回字符串（直接是出院记录内容）或者对象
      let formatted = '';
      if (typeof recordData === 'string') {
        // 如果后端直接返回字符串，直接使用
        formatted = recordData;
      } else if (recordData) {
        // 如果后端返回对象，格式化输出
        const today = new Date().toISOString().split('T')[0];
        formatted = `出院记录

患者姓名：${targetPatient.name || ''}
住院号：${targetPatient.syxh || ''}
入院日期：${targetPatient.admissionDate || ''}
出院日期：${targetPatient.dischargeDate || today}
住院天数：${targetPatient.admissionDays || 0}天

入院诊断：
${recordData.admissionDiagnosis || admissionDiagnosis || ''}

出院诊断：
${recordData.dischargeDiagnosis || ''}

病情摘要：
${recordData.briefHistory || ''}

诊疗经过：
${recordData.treatmentProcess || ''}

出院时情况：
${recordData.dischargeCondition || ''}

出院医嘱：
${recordData.dischargeAdvice || ''}`;
      } else {
        // 如果后端返回null，使用默认模板
        const today = new Date().toISOString().split('T')[0];
        formatted = `出院记录

患者姓名：${targetPatient.name || ''}
住院号：${targetPatient.syxh || ''}
入院日期：${targetPatient.admissionDate || ''}
出院日期：${targetPatient.dischargeDate || today}
住院天数：${targetPatient.admissionDays || 0}天

入院诊断：
${admissionDiagnosis || ''}

出院诊断：

病情摘要：

诊疗经过：

出院时情况：

出院医嘱：
`;
      }
      setGeneratedContent(formatted);
      setKeyInfo({
        mainDiagnosis: recordData.dischargeDiagnosis,
        medications: ['药物治疗'],
        operations: [],
        admissionDate: targetPatient.admissionDate,
        dischargeDate: targetPatient.dischargeDate || new Date().toISOString().split('T')[0],
      });
    } catch (error) {
      console.error('生成出院记录失败:', error);
      alert('生成出院记录失败，请重试');
    } finally {
      setIsLoadingGenerate(false);
      setIsGenerating(false);
    }
  }, [selectedPatient, currentPatient, setIsGenerating, setGeneratedContent, setKeyInfo]);

  const handleInputChange = (field: string, value: string) => {
    setSearchParams(prev => ({
      ...prev,
      [field]: value
    }));
  };

  return (
    <div className="bg-white rounded-xl p-5 shadow-sm border border-gray-100">
      {/* 搜索条件标题 */}
      <div className="flex items-center gap-2 mb-4">
        <div className="w-1 h-5 bg-primary rounded-full"></div>
        <h3 className="text-base font-semibold text-gray-800">患者搜索</h3>
      </div>

      {/* 搜索条件输入区 */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '20px' }}>
        <div>
          <label style={{ display: 'block', fontSize: '13px', color: '#6b7280', marginBottom: '6px', fontWeight: 500 }}>首页序号</label>
          <Input
            placeholder="请输入首页序号"
            value={searchParams.syxh}
            onChange={(e) => handleInputChange('syxh', e.target.value)}
            onKeyPress={handleKeyPress}
          />
        </div>
        <div>
          <label style={{ display: 'block', fontSize: '13px', color: '#6b7280', marginBottom: '6px', fontWeight: 500 }}>病案号</label>
          <Input
            placeholder="请输入病案号"
            value={searchParams.blh}
            onChange={(e) => handleInputChange('blh', e.target.value)}
            onKeyPress={handleKeyPress}
          />
        </div>
        <div>
          <label style={{ display: 'block', fontSize: '13px', color: '#6b7280', marginBottom: '6px', fontWeight: 500 }}>姓名</label>
          <Input
            placeholder="请输入姓名"
            value={searchParams.name}
            onChange={(e) => handleInputChange('name', e.target.value)}
            onKeyPress={handleKeyPress}
          />
        </div>
        <div>
          <label style={{ display: 'block', fontSize: '13px', color: '#6b7280', marginBottom: '6px', fontWeight: 500 }}>出院日期</label>
          <Input
            type="date"
            value={searchParams.dischargeDate}
            onChange={(e) => handleInputChange('dischargeDate', e.target.value)}
            onKeyPress={handleKeyPress}
          />
        </div>
      </div>

      {/* 搜索按钮 + 生成出院记录按钮 */}
      <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px' }}>
        <Button
          onClick={handleSearch}
          isLoading={searchPatientMutation.isPending}
          style={{
            backgroundColor: '#1E88E5',
            color: 'white',
            padding: '10px 28px',
            borderRadius: '8px',
            fontWeight: 500,
            boxShadow: '0 2px 4px rgba(30, 136, 229, 0.25)'
          }}
        >
          <Search size={16} style={{ marginRight: '8px' }} />
          搜索患者
        </Button>
        <Button
          onClick={handleGenerate}
          isLoading={isLoadingGenerate || isGenerating}
          disabled={!selectedPatient && !currentPatient}
          style={{
            backgroundColor: (selectedPatient || currentPatient) ? '#10B981' : '#E5E7EB',
            color: (selectedPatient || currentPatient) ? 'white' : '#9CA3AF',
            padding: '10px 28px',
            borderRadius: '8px',
            fontWeight: 500,
            boxShadow: (selectedPatient || currentPatient) ? '0 2px 4px rgba(16, 185, 129, 0.25)' : 'none',
            display: 'flex',
            alignItems: 'center',
            gap: '8px'
          }}
        >
          <RefreshCw size={16} />
          生成出院记录
        </Button>
      </div>

      {/* 搜索结果列表（多条记录） */}
      {searchResults.length > 0 && (
        <div style={{ marginTop: '20px', borderTop: '1px solid #E5E7EB', paddingTop: '20px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
            <div className="w-1 h-5 bg-primary rounded-full"></div>
            <h4 className="text-sm font-semibold text-gray-800">
              搜索结果（共{pagination.total}条记录）
            </h4>
            <span style={{ fontSize: '12px', color: '#6B7280' }}>
              第{pagination.pageNum}/{pagination.pages}页
            </span>
          </div>
          <div style={{ maxHeight: '400px', overflowY: 'auto', display: 'flex', flexDirection: 'column', gap: '8px' }}>
            {searchResults.map((p, index) => {
              const isSelected = selectedPatient?.syxh === p.syxh || selectedPatient?.patId === p.patId;
              return (
                <div
                  key={p.syxh || p.patId || index}
                  onClick={() => handleSelectPatient(p)}
                  style={{
                    padding: '12px 16px',
                    borderRadius: '8px',
                    border: `2px solid ${isSelected ? '#1E88E5' : '#E5E7EB'}`,
                    backgroundColor: isSelected ? '#E3F2FD' : '#F9FAFB',
                    cursor: 'pointer',
                    transition: 'all 0.2s ease',
                    display: 'grid',
                    gridTemplateColumns: 'repeat(4, 1fr)',
                    gap: '12px'
                  }}
                  onMouseEnter={(e) => {
                    if (!isSelected) {
                      e.currentTarget.style.borderColor = '#90CAF9';
                      e.currentTarget.style.backgroundColor = '#F0F9FF';
                    }
                  }}
                  onMouseLeave={(e) => {
                    if (!isSelected) {
                      e.currentTarget.style.borderColor = '#E5E7EB';
                      e.currentTarget.style.backgroundColor = '#F9FAFB';
                    }
                  }}
                >
                  <div>
                    <div style={{ fontSize: '11px', color: '#6B7280', marginBottom: '4px', fontWeight: 500 }}>首页序号</div>
                    <div style={{ fontSize: '13px', fontWeight: 500, color: '#1F2937' }}>{p.patId || p.syxh || '-'}</div>
                  </div>
                  <div>
                    <div style={{ fontSize: '11px', color: '#6B7280', marginBottom: '4px', fontWeight: 500 }}>病案号</div>
                    <div style={{ fontSize: '13px', color: '#4B5563' }}>{p.blh || p.medicalRecordNumber || '-'}</div>
                  </div>
                  <div>
                    <div style={{ fontSize: '11px', color: '#6B7280', marginBottom: '4px', fontWeight: 500 }}>性别/年龄</div>
                    <div style={{ fontSize: '13px', color: '#4B5563' }}>{p.sex || p.gender || '未知'} / {p.xsnl || p.age || '-'}岁</div>
                  </div>
                  <div>
                    <div style={{ fontSize: '11px', color: '#6B7280', marginBottom: '4px', fontWeight: 500 }}>出院日期</div>
                    <div style={{ fontSize: '13px', color: '#4B5563' }}>{p.dischargeDate || p.outHospTime || '-'}</div>
                  </div>
                </div>
              );
            })}
          </div>

          {/* 分页控件 */}
          {pagination.pages > 1 && (
            <div style={{ 
              display: 'flex', 
              justifyContent: 'center', 
              alignItems: 'center', 
              gap: '16px', 
              marginTop: '16px',
              paddingTop: '16px',
              borderTop: '1px solid #E5E7EB'
            }}>
              <button
                onClick={() => handlePageChange(pagination.pageNum - 1)}
                disabled={pagination.pageNum <= 1 || searchPatientMutation.isPending}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '4px',
                  padding: '8px 16px',
                  borderRadius: '6px',
                  border: '1px solid #E5E7EB',
                  backgroundColor: pagination.pageNum <= 1 ? '#F3F4F6' : 'white',
                  color: pagination.pageNum <= 1 ? '#9CA3AF' : '#374151',
                  cursor: pagination.pageNum <= 1 ? 'not-allowed' : 'pointer',
                  fontSize: '14px',
                  fontWeight: 500
                }}
              >
                <ChevronLeft size={16} />
                上一页
              </button>
              
              <span style={{ fontSize: '14px', color: '#6B7280' }}>
                第 {pagination.pageNum} / {pagination.pages} 页
              </span>
              
              <button
                onClick={() => handlePageChange(pagination.pageNum + 1)}
                disabled={pagination.pageNum >= pagination.pages || searchPatientMutation.isPending}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '4px',
                  padding: '8px 16px',
                  borderRadius: '6px',
                  border: '1px solid #E5E7EB',
                  backgroundColor: pagination.pageNum >= pagination.pages ? '#F3F4F6' : 'white',
                  color: pagination.pageNum >= pagination.pages ? '#9CA3AF' : '#374151',
                  cursor: pagination.pageNum >= pagination.pages ? 'not-allowed' : 'pointer',
                  fontSize: '14px',
                  fontWeight: 500
                }}
              >
                下一页
                <ChevronRight size={16} />
              </button>
            </div>
          )}
        </div>
      )}

      {/* 错误提示 */}
      {searchPatientMutation.isError && (
        <div style={{ color: '#F44336', fontSize: '14px', marginTop: '8px' }}>
          搜索失败，请检查搜索条件是否正确
        </div>
      )}
    </div>
  );
};

export default PatientSearch;
