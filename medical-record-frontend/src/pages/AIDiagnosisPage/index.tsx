/**
 * AI辅助诊断与ICD编码生成模块 - 主页面
 * 功能：整合所有子组件，实现完整的AI诊断推荐工作流
 */

import React, { useState, useCallback, useMemo } from 'react';
import { Box, Snackbar, Alert, useMediaQuery, useTheme, Drawer, IconButton } from '@mui/material';
import { Menu as MenuIcon } from '@mui/icons-material';

import {
  PatientContextBar,
  EvidencePanel,
  DiagnosisRecommendationList,
  ReportingPreview,
} from '../../components/ai-diagnosis';

// ============================================
// 类型定义直接内联在页面文件中
// ============================================

interface PatientContext {
  name: string;
  gender: '男' | '女' | '未知';
  age: number;
  hospitalId: string;
  medicalRecordNo: string;
  admissionDate: string;
  dischargeDate?: string;
  department: string;
}

type SymptomSeverity = 'mild' | 'moderate' | 'severe' | 'critical';

interface SymptomTag {
  id: string;
  name: string;
  severity: SymptomSeverity;
  confidence: number;
}

interface AbnormalIndicator {
  id: string;
  name: string;
  code: string;
  value: number;
  unit: string;
  refMin?: number;
  refMax?: number;
  direction: 'high' | 'low';
  deviation: number;
}

interface ImagingConclusion {
  type: string;
  bodyPart: string;
  conclusion: string;
  date: string;
}

interface MedicalEvidence {
  symptoms: SymptomTag[];
  abnormalIndicators: AbnormalIndicator[];
  imagingConclusions: ImagingConclusion[];
}

type ConfidenceLevel = 'high' | 'medium' | 'low';

interface ICDCodeInfo {
  clinical: string;
  insurance: string;
  national: string;
  diagnosisName: string;
}

interface DiagnosisBasis {
  type: 'symptom' | 'indicator' | 'imaging' | 'logic';
  description: string;
  relatedEvidenceIds: string[];
}

interface DiagnosisRecommendation {
  id: string;
  icdInfo: ICDCodeInfo;
  confidence: number;
  confidenceLevel: ConfidenceLevel;
  basisList: DiagnosisBasis[];
  reasoning: string;
  status: 'pending' | 'accepted' | 'rejected';
  acceptedAs?: 'primary' | 'secondary';
}

interface AcceptedDiagnosis {
  recommendationId: string;
  icdInfo: ICDCodeInfo;
  type: 'primary' | 'secondary';
  acceptedAt: string;
}

interface ReportingPreviewData {
  primaryDiagnosis: AcceptedDiagnosis | null;
  secondaryDiagnoses: AcceptedDiagnosis[];
  procedures: string[];
}

// ============================================
// 模拟数据
// ============================================

const mockPatient: PatientContext = {
  name: '张三',
  gender: '男',
  age: 58,
  hospitalId: '20240321001',
  medicalRecordNo: 'BA20240321001',
  admissionDate: '2024-03-15',
  dischargeDate: '2024-03-21',
  department: '呼吸内科',
};

const mockEvidence: MedicalEvidence = {
  symptoms: [
    { id: 'sym-1', name: '发热', severity: 'moderate', confidence: 0.95 },
    { id: 'sym-2', name: '咳嗽', severity: 'severe', confidence: 0.92 },
    { id: 'sym-3', name: '咳痰', severity: 'moderate', confidence: 0.88 },
    { id: 'sym-4', name: '胸痛', severity: 'mild', confidence: 0.75 },
    { id: 'sym-5', name: '呼吸困难', severity: 'moderate', confidence: 0.82 },
    { id: 'sym-6', name: '乏力', severity: 'mild', confidence: 0.70 },
  ],
  abnormalIndicators: [
    {
      id: 'ind-1',
      name: '白细胞计数',
      code: 'WBC',
      value: 12.5,
      unit: '×10⁹/L',
      refMin: 4.0,
      refMax: 10.0,
      direction: 'high',
      deviation: 1.25,
    },
    {
      id: 'ind-2',
      name: 'C反应蛋白',
      code: 'CRP',
      value: 85.6,
      unit: 'mg/L',
      refMin: 0,
      refMax: 10,
      direction: 'high',
      deviation: 8.56,
    },
    {
      id: 'ind-3',
      name: '中性粒细胞百分比',
      code: 'NEUT%',
      value: 82.3,
      unit: '%',
      refMin: 50,
      refMax: 70,
      direction: 'high',
      deviation: 1.18,
    },
  ],
  imagingConclusions: [
    {
      type: '胸部CT',
      bodyPart: '肺部',
      conclusion: '右肺下叶可见斑片状高密度影，边界模糊，考虑炎症性病变。双侧胸腔未见明显积液。',
      date: '2024-03-16',
    },
    {
      type: '胸部X线',
      bodyPart: '胸部',
      conclusion: '右肺中下野可见片状阴影，心影大小正常，双侧膈面光滑。',
      date: '2024-03-15',
    },
  ],
};

const mockRecommendations: DiagnosisRecommendation[] = [
  {
    id: 'rec-1',
    icdInfo: {
      clinical: 'J18.1',
      insurance: 'J18.1',
      national: 'J18.100',
      diagnosisName: '细菌性肺炎',
    },
    confidence: 0.92,
    confidenceLevel: 'high',
    basisList: [
      { type: 'symptom', description: '匹配症状: 发热, 咳嗽, 咳痰', relatedEvidenceIds: ['sym-1', 'sym-2', 'sym-3'] },
      { type: 'indicator', description: '匹配检验: 白细胞 12.5↑, CRP 85.6↑, 中性粒细胞 82.3%', relatedEvidenceIds: ['ind-1', 'ind-2', 'ind-3'] },
      { type: 'imaging', description: '匹配影像: 右肺下叶斑片状高密度影', relatedEvidenceIds: ['imaging-0'] },
      { type: 'logic', description: '患者出现发热、咳嗽、咳痰等典型呼吸道感染症状，结合白细胞及炎症指标明显升高，影像学显示肺部炎性病变，符合细菌性肺炎诊断标准。', relatedEvidenceIds: [] },
    ],
    reasoning: '患者表现为典型呼吸道感染症状，实验室检查提示细菌感染，影像学证实肺部炎症，综合判断为细菌性肺炎。',
    status: 'pending',
  },
  {
    id: 'rec-2',
    icdInfo: {
      clinical: 'R50.9',
      insurance: 'R50.9',
      national: 'R50.900',
      diagnosisName: '发热，未特指',
    },
    confidence: 0.85,
    confidenceLevel: 'high',
    basisList: [
      { type: 'symptom', description: '匹配症状: 发热', relatedEvidenceIds: ['sym-1'] },
      { type: 'indicator', description: '支持检验: 炎症指标升高', relatedEvidenceIds: ['ind-2'] },
      { type: 'logic', description: '患者体温持续升高，炎症指标异常，提示存在感染性发热。', relatedEvidenceIds: [] },
    ],
    reasoning: '患者入院时体温38.5℃，炎症指标升高，符合发热诊断。',
    status: 'pending',
  },
  {
    id: 'rec-3',
    icdInfo: {
      clinical: 'J44.9',
      insurance: 'J44.9',
      national: 'J44.900',
      diagnosisName: '慢性阻塞性肺疾病，未特指',
    },
    confidence: 0.65,
    confidenceLevel: 'medium',
    basisList: [
      { type: 'symptom', description: '匹配症状: 呼吸困难', relatedEvidenceIds: ['sym-5'] },
      { type: 'logic', description: '患者有长期吸烟史，本次出现呼吸困难，需考虑COPD可能，建议进一步行肺功能检查明确。', relatedEvidenceIds: [] },
    ],
    reasoning: '患者有呼吸困难表现，结合吸烟史，需考虑慢性阻塞性肺疾病，建议完善肺功能检查。',
    status: 'pending',
  },
  {
    id: 'rec-4',
    icdInfo: {
      clinical: 'I10',
      insurance: 'I10',
      national: 'I10.000',
      diagnosisName: '原发性高血压',
    },
    confidence: 0.45,
    confidenceLevel: 'low',
    basisList: [
      { type: 'logic', description: '患者既往有高血压病史，但本次入院血压控制良好，不作为主要诊断考虑。', relatedEvidenceIds: [] },
    ],
    reasoning: '患者既往高血压病史，本次血压控制可，作为伴随疾病记录。',
    status: 'pending',
  },
];

// ============================================
// 主页面组件
// ============================================

const AIDiagnosisPage: React.FC = () => {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('md'));
  const isTablet = useMediaQuery(theme.breakpoints.down('lg'));

  const [recommendations, setRecommendations] = useState<DiagnosisRecommendation[]>(mockRecommendations);
  const [highlightedEvidenceId, setHighlightedEvidenceId] = useState<string | null>(null);
  const [evidenceDrawerOpen, setEvidenceDrawerOpen] = useState(false);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'info' | 'warning' | 'error' }>({
    open: false,
    message: '',
    severity: 'info',
  });

  const reportingPreview: ReportingPreviewData = useMemo(() => {
    const accepted = recommendations.filter((r) => r.status === 'accepted');
    const primary = accepted.find((r) => r.acceptedAs === 'primary');
    const secondary = accepted.filter((r) => r.acceptedAs === 'secondary');

    return {
      primaryDiagnosis: primary
        ? {
            recommendationId: primary.id,
            icdInfo: primary.icdInfo,
            type: 'primary',
            acceptedAt: new Date().toISOString(),
          }
        : null,
      secondaryDiagnoses: secondary.map((r) => ({
        recommendationId: r.id,
        icdInfo: r.icdInfo,
        type: 'secondary',
        acceptedAt: new Date().toISOString(),
      })),
      procedures: [],
    };
  }, [recommendations]);

  const getDiagnosesByEvidence = useCallback(
    (evidenceId: string): string[] => {
      return recommendations
        .filter((rec) => rec.basisList.some((basis) => basis.relatedEvidenceIds.includes(evidenceId)))
        .map((rec) => rec.id);
    },
    [recommendations]
  );

  const handleEvidenceClick = useCallback((evidenceId: string) => {
    setHighlightedEvidenceId((prev) => (prev === evidenceId ? null : evidenceId));
  }, []);

  const handleAcceptDiagnosis = useCallback((id: string, type: 'primary' | 'secondary') => {
    setRecommendations((prev) => {
      const updated = prev.map((rec) => {
        if (rec.id === id) {
          return { ...rec, status: 'accepted' as const, acceptedAs: type };
        }
        if (type === 'primary' && rec.acceptedAs === 'primary') {
          return { ...rec, acceptedAs: 'secondary' as const };
        }
        return rec;
      });
      return updated;
    });

    const diagnosis = recommendations.find((r) => r.id === id);
    setSnackbar({
      open: true,
      message: `已将"${diagnosis?.icdInfo.diagnosisName}"采纳为${type === 'primary' ? '主诊断' : '次诊断'}`,
      severity: 'success',
    });
  }, [recommendations]);

  const handleRejectDiagnosis = useCallback((id: string) => {
    setRecommendations((prev) => prev.map((rec) => (rec.id === id ? { ...rec, status: 'rejected' } : rec)));

    const diagnosis = recommendations.find((r) => r.id === id);
    setSnackbar({
      open: true,
      message: `已忽略"${diagnosis?.icdInfo.diagnosisName}"`,
      severity: 'info',
    });
  }, [recommendations]);

  const handleEditDiagnosis = useCallback((id: string) => {
    const diagnosis = recommendations.find((r) => r.id === id);
    setSnackbar({
      open: true,
      message: `编辑功能开发中: ${diagnosis?.icdInfo.diagnosisName}`,
      severity: 'warning',
    });
  }, [recommendations]);

  const handleCopyCodes = useCallback(() => {
    const codes = reportingPreview.secondaryDiagnoses
      .map((d) => `${d.icdInfo.diagnosisName}: ${d.icdInfo.clinical}`)
      .join('\n');
    const primaryCode = reportingPreview.primaryDiagnosis
      ? `主要诊断 - ${reportingPreview.primaryDiagnosis.icdInfo.diagnosisName}: ${reportingPreview.primaryDiagnosis.icdInfo.clinical}\n`
      : '';
    navigator.clipboard.writeText(primaryCode + codes);
    setSnackbar({
      open: true,
      message: '编码列表已复制到剪贴板',
      severity: 'success',
    });
  }, [reportingPreview]);

  const handleExport = useCallback(() => {
    setSnackbar({
      open: true,
      message: '导出功能开发中',
      severity: 'warning',
    });
  }, []);

  const handleSendToSystem = useCallback(() => {
    setSnackbar({
      open: true,
      message: '诊断编码已发送至病案系统',
      severity: 'success',
    });
  }, []);

  const handleCloseSnackbar = useCallback(() => {
    setSnackbar((prev) => ({ ...prev, open: false }));
  }, []);

  const renderEvidencePanel = () => (
    <EvidencePanel
      evidence={mockEvidence}
      highlightedEvidenceId={highlightedEvidenceId}
      onEvidenceClick={handleEvidenceClick}
    />
  );

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: 'grey.100' }}>
      <PatientContextBar patient={mockPatient} />

      <Box sx={{ p: { xs: 1, sm: 2, md: 3 } }}>
        {isMobile && (
          <Box sx={{ mb: 2 }}>
            <IconButton
              onClick={() => setEvidenceDrawerOpen(true)}
              sx={{
                backgroundColor: 'primary.main',
                color: 'white',
                '&:hover': { backgroundColor: 'primary.dark' },
              }}
            >
              <MenuIcon />
            </IconButton>
          </Box>
        )}

        <Box
          sx={{
            display: 'grid',
            gridTemplateColumns: {
              xs: '1fr',
              md: '35% 1fr',
              lg: '30% 45% 25%',
            },
            gap: { xs: 2, sm: 3 },
            height: 'calc(100vh - 200px)',
            minHeight: '600px',
          }}
        >
          <Box
            sx={{
              display: { xs: 'none', md: 'block' },
              height: '100%',
            }}
          >
            {renderEvidencePanel()}
          </Box>

          <Box sx={{ height: '100%', minHeight: 0 }}>
            <DiagnosisRecommendationList
              recommendations={recommendations}
              highlightedEvidenceId={highlightedEvidenceId}
              onAccept={handleAcceptDiagnosis}
              onReject={handleRejectDiagnosis}
              onEdit={handleEditDiagnosis}
              getDiagnosesByEvidence={getDiagnosesByEvidence}
            />
          </Box>

          <Box
            sx={{
              display: { xs: 'none', lg: 'block' },
              height: '100%',
            }}
          >
            <ReportingPreview
              preview={reportingPreview}
              onCopyCodes={handleCopyCodes}
              onExport={handleExport}
              onSendToSystem={handleSendToSystem}
            />
          </Box>
        </Box>

        {isTablet && (
          <Box sx={{ mt: 3, height: '400px' }}>
            <ReportingPreview
              preview={reportingPreview}
              onCopyCodes={handleCopyCodes}
              onExport={handleExport}
              onSendToSystem={handleSendToSystem}
            />
          </Box>
        )}
      </Box>

      <Drawer
        anchor="left"
        open={evidenceDrawerOpen}
        onClose={() => setEvidenceDrawerOpen(false)}
        PaperProps={{
          sx: { width: '80%', maxWidth: 360 },
        }}
      >
        <Box sx={{ p: 2, height: '100%' }}>{renderEvidencePanel()}</Box>
      </Drawer>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={3000}
        onClose={handleCloseSnackbar}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert onClose={handleCloseSnackbar} severity={snackbar.severity} sx={{ width: '100%' }}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default AIDiagnosisPage;
