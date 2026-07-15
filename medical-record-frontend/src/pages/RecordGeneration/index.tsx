/**
 * 出院记录生成页面（重构版）
 * 采用新的设计系统和架构
 */

import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  Box,
  Container,
  Paper,
  Typography,
  TextField,
  Button,
  Grid,
  Alert,
  CircularProgress,
  Chip,
  Divider,
  List,
  ListItem,
  ListItemIcon,
  ListItemText,
  useTheme,
} from '@mui/material';
import {
  Search,
  Person,
  CalendarToday,
  FileCopy,
  LocalHospital,
  AutoAwesome,
  CheckCircle,
  Science,
  Refresh,
  PictureAsPdf,
} from '@mui/icons-material';
import { exportToPDF } from '../../utils/pdfExport';

import { usePatient, useRecord, useAuxiliaryExams, useAdmissionDiagnosis } from '../../hooks';
import type { PatientSearchParams } from '../../types';

// 患者信息卡片组件
const PatientInfoCard: React.FC<{ patient: any }> = ({ patient }) => (
  <Paper sx={{ p: 3, mb: 3, bgcolor: 'background.paper' }}>
    <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
      <Person sx={{ mr: 1, color: 'primary.main' }} />
      <Typography variant="h6" fontWeight={600}>
        患者信息
      </Typography>
      <Chip label="已检索" color="success" size="small" sx={{ ml: 'auto' }} />
    </Box>
    <Grid container spacing={2}>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">首页序号</Typography>
        <Typography variant="body1" fontWeight={500}>{patient.PatId}</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">病案号</Typography>
        <Typography variant="body1">{patient.Blh}</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">性别</Typography>
        <Typography variant="body1">{patient.Sex || '未知'}</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">年龄</Typography>
        <Typography variant="body1">{patient.Xsnl || '-'} </Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">入院日期</Typography>
        <Typography variant="body1">{patient.Ryrq || '-'}</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">出院日期</Typography>
        <Typography variant="body1">{patient.OutHospTime || '-'}</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">入院科室</Typography>
        <Typography variant="body1">{patient.Ryksmc || '-'}</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">出院科室</Typography>
        <Typography variant="body1">{patient.Cyksmc || '-'}</Typography>
      </Grid>
    </Grid>
  </Paper>
);

// 搜索表单组件
const PatientSearchForm: React.FC<{
  onSearch: (params: PatientSearchParams) => void;
  loading: boolean;
}> = ({ onSearch, loading }) => {
  const [syxh, setSyxh] = useState('');
  const [blh, setBlh] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSearch({
      syxh: syxh || undefined,
      blh: blh || undefined,
    });
  };

  return (
    <Paper component="form" onSubmit={handleSubmit} sx={{ p: 3, mb: 3 }}>
      <Typography variant="h6" sx={{ mb: 3, display: 'flex', alignItems: 'center' }}>
        <Search sx={{ mr: 1 }} />
        患者检索
      </Typography>

      <Grid container spacing={3}>
        <Grid item xs={12} md={6}>
          <TextField
            fullWidth
            label="首页序号"
            value={syxh}
            onChange={(e) => setSyxh(e.target.value)}
            placeholder="请输入首页序号"
          />
        </Grid>
        <Grid item xs={12} md={6}>
          <TextField
            fullWidth
            label="病案号"
            value={blh}
            onChange={(e) => setBlh(e.target.value)}
            placeholder="请输入病案号"
          />
        </Grid>
      </Grid>

      <Box sx={{ mt: 3, display: 'flex', gap: 2 }}>
        <Button
          type="submit"
          variant="contained"
          disabled={loading}
          startIcon={loading ? <CircularProgress size={20} /> : <Search />}
        >
          {loading ? '检索中...' : '检索患者'}
        </Button>
        <Button
          type="button"
          variant="outlined"
          onClick={() => {
            setSyxh('');
            setBlh('');
          }}
        >
          重置
        </Button>
      </Box>
    </Paper>
  );
};

// 主页面组件
// 患者列表项组件
const PatientListItem: React.FC<{ patient: any; onSelect: () => void; selected: boolean }> = ({ patient, onSelect, selected }) => (
  <Paper
    onClick={onSelect}
    sx={{
      p: 2,
      mb: 2,
      cursor: 'pointer',
      border: selected ? '2px solid' : '1px solid',
      borderColor: selected ? 'primary.main' : 'divider',
      bgcolor: selected ? 'primary.light' : 'background.paper',
      '&:hover': {
        borderColor: selected ? 'primary.main' : 'primary.light',
      },
      transition: 'all 0.2s ease',
    }}
  >
    <Grid container spacing={2} alignItems="center">
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">首页序号</Typography>
        <Typography variant="body2" fontWeight={500}>{patient.PatId}</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">病案号</Typography>
        <Typography variant="body2">{patient.Blh}</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">性别/年龄</Typography>
        <Typography variant="body2">{patient.Sex || '未知'} / {patient.Xsnl || '-'}岁</Typography>
      </Grid>
      <Grid item xs={12} sm={6} md={3}>
        <Typography variant="caption" color="text.secondary">出院日期</Typography>
        <Typography variant="body2">{patient.OutHospTime || '-'}</Typography>
      </Grid>
      <Grid item xs={12} sm={6}>
        <Typography variant="caption" color="text.secondary">入院科室</Typography>
        <Typography variant="body2">{patient.Ryksmc || '-'}</Typography>
      </Grid>
      <Grid item xs={12} sm={6}>
        <Typography variant="caption" color="text.secondary">出院科室</Typography>
        <Typography variant="body2">{patient.Cyksmc || '-'}</Typography>
      </Grid>
    </Grid>
  </Paper>
);

// 主页面组件
const RecordGenerationPage: React.FC = () => {
  const theme = useTheme();
  const [searchParams] = useSearchParams();
  const { patient, patients, loading, error, searchPatient, clearPatient, clearError, getPatientBySyxh } = usePatient();
  const [selectedPatient, setSelectedPatient] = useState<any>(null);
  const { record, isGenerating, currentStep, generateRecord, reset } = useRecord();

  // 辅助检查和入院诊断
  const {
    exams,
    loading: examsLoading,
    error: examsError,
    fetchExams,
    clearExams,
  } = useAuxiliaryExams();

  const {
    diagnosisList,
    loading: diagnosisLoading,
    error: diagnosisError,
    fetchDiagnosis,
    clearDiagnosis,
  } = useAdmissionDiagnosis();

  // 是否已生成（控制结果显示）
  const [hasGenerated, setHasGenerated] = useState(false);

  // 从 URL 参数获取 syxh 并自动查询患者（精确匹配单个患者）
  useEffect(() => {
    const syxhFromUrl = searchParams.get('syxh');
    if (syxhFromUrl && !patient && patients.length === 0) {
      getPatientBySyxh(syxhFromUrl);
    }
  }, [searchParams, patient, patients, getPatientBySyxh]);

  // 当搜索结果返回时，自动选中第一条记录（向后兼容）
  useEffect(() => {
    if (patients.length > 0 && !selectedPatient) {
      setSelectedPatient(patients[0]);
    }
  }, [patients, selectedPatient]);

  // 清空所有数据
  const handleClear = () => {
    clearPatient();
    clearExams();
    clearDiagnosis();
    reset();
    setHasGenerated(false);
    setSelectedPatient(null);
  };

  // 选择患者
  const handleSelectPatient = (patientData: any) => {
    setSelectedPatient(patientData);
    setHasGenerated(false); // 重置生成状态
  };

  // 生成按钮点击处理：同时调用三个接口
  const handleGenerate = async () => {
    const targetPatient = selectedPatient || patient;
    if (!targetPatient?.PatId) return;

    setHasGenerated(true);

    // 同时调用三个接口
    await Promise.all([
      generateRecord(targetPatient.PatId),
      fetchExams(targetPatient.PatId),
      fetchDiagnosis(targetPatient.PatId),
    ]);
  };

  const generationSteps = [
    '正在分析数据结构...',
    '正在提取关键信息...',
    '正在生成诊断报告...',
    '正在优化语言表达...',
    '即将完成...',
  ];

  // 判断是否在加载中
  const isLoading = isGenerating || examsLoading || diagnosisLoading;

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: 'background.default', py: 4 }}>
        <Container maxWidth="lg">
          {/* 页面标题 */}
          <Box sx={{ mb: 4, textAlign: 'center' }}>
            <Typography variant="h4" component="h1" fontWeight={700} gutterBottom>
              <LocalHospital sx={{ verticalAlign: 'middle', mr: 1, color: 'primary.main' }} />
              AI 智能出院记录生成系统
            </Typography>
            <Typography variant="body1" color="text.secondary">
              基于人工智能技术，快速生成规范、专业的出院记录文档
            </Typography>
          </Box>

          {/* 错误提示 */}
          {error && (
            <Alert severity="error" sx={{ mb: 3 }} onClose={clearError}>
              {error}
            </Alert>
          )}

          {/* 搜索表单 */}
          {patients.length === 0 && !patient && (
            <PatientSearchForm onSearch={searchPatient} loading={loading} />
          )}

          {/* 患者列表（多条记录） */}
          {patients.length > 1 && (
            <Paper sx={{ p: 3, mb: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Person sx={{ mr: 1, color: 'primary.main' }} />
                <Typography variant="h6" fontWeight={600}>
                  搜索结果（{patients.length}条记录）
                </Typography>
                <Chip label="请选择一条记录" color="info" size="small" sx={{ ml: 2 }} />
              </Box>
              <Box sx={{ maxHeight: '600px', overflowY: 'auto' }}>
                {patients.map((p, index) => (
                  <PatientListItem
                    key={p.PatId || index}
                    patient={p}
                    onSelect={() => handleSelectPatient(p)}
                    selected={selectedPatient?.PatId === p.PatId}
                  />
                ))}
              </Box>
            </Paper>
          )}

          {/* 患者信息（单条记录或选中记录） */}
          {(patient || selectedPatient) && (
            <>
              <PatientInfoCard patient={selectedPatient || patient} />

              {/* 生成按钮 */}
              {!hasGenerated && (
                <Paper sx={{ p: 3, mb: 3, textAlign: 'center' }}>
                  <Button
                    variant="contained"
                    size="large"
                    disabled={isLoading}
                    onClick={handleGenerate}
                    startIcon={isLoading ? <CircularProgress size={24} /> : <AutoAwesome />}
                    sx={{ minWidth: 200 }}
                  >
                    {isLoading ? generationSteps[currentStep] : '生成出院记录'}
                  </Button>
                  <Button
                    variant="outlined"
                    sx={{ ml: 2 }}
                    onClick={handleClear}
                  >
                    重新检索
                  </Button>
                </Paper>
              )}

              {/* 生成结果展示区域 - 整合到 AI 智能出院记录卡片内 */}
              {hasGenerated && (
                <>
                  {/* AI 智能出院记录 - 包含所有信息 */}
                  <Paper id="discharge-record-content" sx={{ p: 4, mt: 3 }}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
                      <Typography variant="h5" fontWeight={600}>
                        AI 智能出院记录
                      </Typography>
                      <Box>
                        <Button
                          variant="outlined"
                          size="small"
                          sx={{ mr: 1 }}
                          startIcon={<PictureAsPdf />}
                          onClick={async () => {
                            try {
                              const currentPatient = selectedPatient || patient;
                              const patientName = currentPatient?.Name || currentPatient?.PatId || '患者';
                              await exportToPDF(
                                'discharge-record-content',
                                `出院记录_${patientName}_${new Date().toISOString().split('T')[0]}.pdf`
                              );
                            } catch (error) {
                              alert('PDF 导出失败，请重试');
                            }
                          }}
                        >
                          导出 PDF
                        </Button>
                      </Box>
                    </Box>

                    <Divider sx={{ mb: 3 }} />

                    {/* 记录内容 */}
                    <Box sx={{ fontFamily: 'serif', lineHeight: 1.8 }}>
                      <Typography variant="h4" align="center" gutterBottom>
                        江西省人民医院
                      </Typography>
                      <Typography variant="h5" align="center" gutterBottom>
                        出院记录
                      </Typography>

                      {/* 加载状态 */}
                      {isLoading && (
                        <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
                          <CircularProgress />
                        </Box>
                      )}

                      {/* 错误状态 */}
                      {!isLoading && record?.error && (
                        <Alert severity="error" sx={{ mt: 3 }}>
                          生成失败：{record.error}
                        </Alert>
                      )}

                      {/* 内容展示 */}
                      {!isLoading && !record?.error && (
                        <>
                          {/* AI 生成的出院记录内容 */}
                          {record && (
                            <>
                              <Box sx={{ mt: 3 }}>
                                <Typography variant="h6" gutterBottom>【简要病史】</Typography>
                                <Typography paragraph sx={{ whiteSpace: 'pre-wrap' }}>
                                  {record.brief_history}
                                </Typography>

                                <Typography variant="h6" gutterBottom sx={{ mt: 2 }}>【诊疗经过】</Typography>
                                <Typography paragraph sx={{ whiteSpace: 'pre-wrap' }}>
                                  {record.treatment_course}
                                </Typography>

                                <Typography variant="h6" gutterBottom sx={{ mt: 2 }}>【出院情况】</Typography>
                                <Typography paragraph sx={{ whiteSpace: 'pre-wrap' }}>
                                  {record.discharge_condition}
                                </Typography>

                                {record.discharge_instructions && (
                                  <>
                                    <Typography variant="h6" gutterBottom sx={{ mt: 2 }}>【出院医嘱】</Typography>
                                    <Typography paragraph sx={{ whiteSpace: 'pre-wrap' }}>
                                      {record.discharge_instructions}
                                    </Typography>
                                  </>
                                )}
                              </Box>

                              <Divider sx={{ my: 3 }} />
                            </>
                          )}

                          {/* 入院诊断区域 */}
                          <Box sx={{ mt: 3 }}>
                            <Typography variant="h6" gutterBottom sx={{ color: 'primary.main' }}>
                              【入院诊断】
                            </Typography>
                            {diagnosisLoading ? (
                              <CircularProgress size={20} />
                            ) : diagnosisError ? (
                              <Alert severity="warning" sx={{ mt: 1 }}>
                                {diagnosisError}
                              </Alert>
                            ) : diagnosisList.length === 0 ? (
                              <Typography color="text.secondary">暂无入院诊断记录</Typography>
                            ) : (
                              <List dense>
                                {diagnosisList.map((diagnosis, index) => (
                                  <ListItem key={index} sx={{ py: 0.5 }}>
                                    <ListItemIcon sx={{ minWidth: 36 }}>
                                      <CheckCircle color="success" fontSize="small" />
                                    </ListItemIcon>
                                    <ListItemText primary={diagnosis} />
                                  </ListItem>
                                ))}
                              </List>
                            )}
                          </Box>

                          {/* 辅助检查结果区域 */}
                          <Box sx={{ mt: 3 }}>
                            <Typography variant="h6" gutterBottom sx={{ color: 'primary.main' }}>
                              【辅助检查结果】
                            </Typography>
                            {examsLoading ? (
                              <CircularProgress size={20} />
                            ) : examsError ? (
                              <Alert severity="warning" sx={{ mt: 1 }}>
                                {examsError}
                              </Alert>
                            ) : exams.length === 0 ? (
                              <Typography color="text.secondary">暂无辅助检查记录</Typography>
                            ) : (
                              <List dense>
                                {exams.map((exam, index) => (
                                  <ListItem key={index} sx={{ py: 1, flexDirection: 'column', alignItems: 'flex-start' }}>
                                    <Typography variant="subtitle2" color="primary" fontWeight={600}>
                                      {exam.name}
                                    </Typography>
                                    <Typography variant="body2" sx={{ whiteSpace: 'pre-wrap', color: 'text.secondary', mt: 0.5 }}>
                                      {exam.result}
                                    </Typography>
                                  </ListItem>
                                ))}
                              </List>
                            )}
                          </Box>

                          {record && (
                            <Box sx={{ mt: 4, textAlign: 'right' }}>
                              <Typography color="text.secondary">
                                生成耗时：{record.time_cost.toFixed(2)} 秒
                              </Typography>
                            </Box>
                          )}
                        </>
                      )}
                    </Box>
                  </Paper>

                  {/* 重新生成按钮 */}
                  <Paper sx={{ p: 3, mt: 3, textAlign: 'center' }}>
                    <Button
                      variant="outlined"
                      onClick={handleClear}
                    >
                      重新检索患者
                    </Button>
                  </Paper>
                </>
              )}
            </>
          )}
        </Container>
      </Box>
  );
};

export default RecordGenerationPage;
