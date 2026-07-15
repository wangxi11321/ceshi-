import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Box,
  Container,
  Paper,
  Typography,
  TextField,
  Button,
  CircularProgress,
  IconButton,
  Fade,
  Chip,
  Divider,
  alpha,
  Collapse,
  Alert,
  Tooltip,
} from '@mui/material';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import {
  ContentCopy,
  PictureAsPdf,
  Refresh,
  AutoAwesome,
  LocalHospital,
  Person,
  Search,
  FileCopy,
  CalendarToday,
} from '@mui/icons-material';
import { DatePicker } from '@mui/x-date-pickers/DatePicker';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import { Dayjs } from 'dayjs';
import { patientApi } from '../services/api';
import type { PageResult, Patient } from '../types';

// 模拟医疗数据
const MOCK_MEDICAL_DATA = `患者姓名：张某某，性别：男，年龄：65岁
病案号：BR20240318001
入院时间：2024-01-10
出院时间：2024-01-18
住院科室：心血管内科
主治医师：李主任医师

【入院记录】
患者因"反复胸痛1个月，加重2天"入院。患者1个月前开始出现胸骨后疼痛，呈压榨性，每次持续3-5分钟，休息或含服硝酸甘油可缓解。2天前上述症状加重，持续时间延长至15分钟，伴大汗、心悸，遂来我院就诊。

既往史：高血压病史10年，最高血压180/110mmHg，规律服用氨氯地平；2型糖尿病史5年，口服二甲双胍；否认冠心病史。

体格检查：T 36.5℃，P 85次/分，R 18次/分，BP 150/95mmHg。神清，精神可，口唇无发绀，颈静脉无怒张。双肺呼吸音清，未闻及干湿性啰音。心前区无隆起，心界向左下扩大，心率85次/分，律齐，心尖部可闻及2/6级收缩期吹风样杂音。腹平软，无压痛及反跳痛，肝脾肋下未触及，双下肢无水肿。

【辅助检查】
心电图：窦性心律，V1-V4导联ST段压低0.1-0.2mV，T波倒置。
心脏彩超：左室舒张末期内径58mm，射血分数52%，节段性室壁运动异常。
实验室检查：
- 血常规：WBC 8.5×10^9/L，Hb 135g/L，PLT 180×10^9/L
- 心肌酶谱：CK 245U/L，CK-MB 38U/L，cTnI 0.15ng/mL
- 血脂：TC 6.2mmol/L，TG 2.1mmol/L，LDL-C 4.1mmol/L
- 肾功能：Cr 85μmol/L，BUN 6.8mmol/L
- 血糖：FBG 7.2mmol/L，HbA1c 7.0%
冠脉造影：左前降支近中段80%狭窄，回旋支中段50%狭窄，右冠脉近段70%狭窄。

【诊疗经过】
入院后完善相关检查，诊断为急性非ST段抬高型心肌梗死、高血压病（3级，极高危）、2型糖尿病。给予抗血小板聚集（阿司匹林、氯吡格雷）、调脂稳斑（阿托伐他汀）、降压（氨氯地平、缬沙坦）、降糖（二甲双胍）、扩冠（硝酸甘油）等综合治疗。患者胸痛症状缓解，生命体征平稳，复查心电图较前好转。

【出院情况】
患者一般情况可，无胸闷胸痛，无心悸气促。查体：BP 130/80mmHg，HR 72次/分，律齐，各瓣膜听诊区未闻及病理性杂音。复查心肌酶谱正常，心电图示ST段较前恢复。

【出院诊断】
1. 急性非ST段抬高型心肌梗死（Killip分级I级）
2. 高血压病3级（极高危）
3. 2型糖尿病
4. 冠状动脉粥样硬化性心脏病
5. 冠状动脉支架植入术后状态`;

// 模拟生成的出院记录
const MOCK_DISCHARGE_RECORD = {
  hospitalName: '江西省人民医院',
  basicInfo: {
    name: '张某某',
    gender: '男',
    age: 65,
    recordNumber: 'BR20240318001',
    admissionDate: '2024-01-10',
    dischargeDate: '2024-01-18',
    department: '心血管内科',
    doctor: '李主任医师',
  },
  admission: '患者因"反复胸痛1个月，加重2天"于2024年1月10日入院。患者1个月前开始出现胸骨后疼痛，呈压榨性，每次持续3-5分钟，休息或含服硝酸甘油可缓解。2天前上述症状加重，持续时间延长至15分钟，伴大汗、心悸，遂来我院就诊。既往有高血压病史10年、2型糖尿病史5年。',
  admissionDiagnosis: [
    '胸痛待查：急性冠脉综合征？',
    '高血压病3级（极高危）',
    '2型糖尿病',
  ],
  treatment: '入院后完善相关检查，诊断为急性非ST段抬高型心肌梗死。给予阿司匹林肠溶片、硫酸氢氯吡格雷片双联抗血小板，阿托伐他汀钙片调脂稳斑，氨氯地平片、缬沙坦胶囊降压，二甲双胍片降糖，单硝酸异山梨酯缓释片扩冠等综合治疗。患者胸痛症状逐渐缓解，生命体征平稳。住院期间行冠状动脉造影检查，提示冠状动脉多支病变。经治疗患者一般情况好转，无胸闷胸痛发作。',
  dischargeDiagnosis: [
    '1. 急性非ST段抬高型心肌梗死（Killip分级I级）',
    '2. 高血压病3级（极高危）',
    '3. 2型糖尿病',
    '4. 冠状动脉粥样硬化性心脏病',
  ],
  dischargeOrders: [
    '1. 继续规律服药：阿司匹林100mg qd，氯吡格雷75mg qd（双抗12个月），阿托伐他汀20mg qn',
    '2. 控制血压：目标血压<130/80mmHg，氨氯地平5mg qd，缬沙坦80mg qd',
    '3. 控制血糖：目标空腹血糖<7.0mmol/L，餐后2小时血糖<10.0mmol/L',
    '4. 低盐低脂糖尿病饮食，适量运动，避免劳累和情绪激动',
    '5. 戒烟限酒，保持情绪稳定，保证充足睡眠',
    '6. 定期复查：出院后2周、1个月、3个月、6个月门诊随访',
    '7. 出现胸闷胸痛、心悸气促等不适，立即就医',
  ],
  doctor: '李主任医师',
  recordDate: '2024年1月18日',
};

const loadingSteps = [
  '正在分析数据结构...',
  '正在提取关键信息...',
  '正在生成诊断报告...',
  '正在优化语言表达...',
  '即将完成...',
];

interface PatientData {
  syxh: string;
  blh: string;
  name: string;
  gender: string;
  age: number;
  idCard: string;
  admissionDate: string;
  dischargeDate?: string;
  department: string;
}

const RecordGenerationPage: React.FC = () => {
  const [inputData, setInputData] = useState(MOCK_MEDICAL_DATA);
  const [isGenerating, setIsGenerating] = useState(false);
  const [currentStep, setCurrentStep] = useState(0);
  const [showResult, setShowResult] = useState(false);

  // 智能检索相关状态
  const [searchParams, setSearchParams] = useState({
    syxh: '',
    blh: '',
    dischargeDate: null as Dayjs | null,
  });
  const [isSearching, setIsSearching] = useState(false);
  const [searchError, setSearchError] = useState<string | null>(null);
  const [patientDataList, setPatientDataList] = useState<PatientData[]>([]);
  const [patientData, setPatientData] = useState<PatientData | null>(null);
  const [selectedPatient, setSelectedPatient] = useState<PatientData | null>(null);

  const handleGenerate = () => {
    setIsGenerating(true);
    setShowResult(false);
    setCurrentStep(0);

    // 模拟AI生成过程
    let step = 0;
    const interval = setInterval(() => {
      step++;
      setCurrentStep(step);
      if (step >= loadingSteps.length - 1) {
        clearInterval(interval);
        setTimeout(() => {
          setIsGenerating(false);
          setShowResult(true);
        }, 1000);
      }
    }, 800);
  };

  const handleSearch = async () => {
    // 构建非空参数
    const params: Record<string, string> = {};
    if (searchParams.syxh.trim()) params.syxh = searchParams.syxh.trim();
    if (searchParams.blh.trim()) params.blh = searchParams.blh.trim();
    if (searchParams.dischargeDate) {
      params.dischargeDate = searchParams.dischargeDate.format('YYYY-MM-DD');
    }

    // 验证至少有一个搜索条件
    if (Object.keys(params).length === 0) {
      setSearchError('请至少填写一个搜索条件');
      return;
    }

    setIsSearching(true);
    setSearchError(null);
    setPatientData(null);
    setPatientDataList([]);
    setSelectedPatient(null);

    try {
      const request = {
        pageNum: 1,
        pageSize: 10,
        params
      };
      const response = await patientApi.searchByParams(request);
      const result = response.data;

      // 后端返回的是分页结果 PageResult<Patient>
      if (response.code === 200 && result) {
        const pageResult = result as PageResult<Patient>;
        setPatientDataList(pageResult.list as unknown as PatientData[]);

        // 如果只有一条记录，自动选中
        if (pageResult.list.length === 1) {
          setPatientData(pageResult.list[0] as unknown as PatientData);
          setSelectedPatient(pageResult.list[0] as unknown as PatientData);
        } else if (pageResult.list.length === 0) {
          setSearchError('未找到符合条件的患者档案');
        }
      } else if (response.code === 404) {
        setSearchError(response.message || '未找到符合条件的患者档案');
      } else if (response.code === 400) {
        setSearchError(response.message || '请求参数错误');
      } else {
        setSearchError(response.message || '搜索失败，请稍后重试');
      }
    } catch (err: any) {
      console.error('搜索患者档案失败:', err);
      if (err.response?.data?.message) {
        setSearchError(err.response.data.message);
      } else if (err.response?.status === 404) {
        setSearchError('未找到符合条件的患者档案');
      } else if (err.response?.status === 500) {
        setSearchError('服务器内部错误，请稍后重试');
      } else {
        setSearchError('网络错误，请检查网络连接');
      }
    } finally {
      setIsSearching(false);
    }
  };

  const handleSelectPatient = (patient: PatientData) => {
    setSelectedPatient(patient);
    setPatientData(patient);
    setSearchError(null);
  };

  const handleResetSearch = () => {
    setSearchParams({
      syxh: '',
      blh: '',
      dischargeDate: null,
    });
    setSearchError(null);
    setPatientData(null);
    setPatientDataList([]);
    setSelectedPatient(null);
  };

  const handleCopy = () => {
    const recordText = generateRecordText();
    navigator.clipboard.writeText(recordText);
  };

  const handleExportPDF = () => {
    window.print();
  };

  const handleRegenerate = () => {
    setShowResult(false);
    handleGenerate();
  };

  const generateRecordText = () => {
    const record = MOCK_DISCHARGE_RECORD;
    return `${record.hospitalName} 出院记录

姓名：${record.basicInfo.name}  性别：${record.basicInfo.gender}  年龄：${record.basicInfo.age}岁
病案号：${record.basicInfo.recordNumber}
入院日期：${record.basicInfo.admissionDate}  出院日期：${record.basicInfo.dischargeDate}
住院科室：${record.basicInfo.department}  主治医师：${record.basicInfo.doctor}

【入院情况】
${record.admission}

【入院诊断】
${record.admissionDiagnosis.join('\n')}

【诊疗经过】
${record.treatment}

【出院诊断】
${record.dischargeDiagnosis.join('\n')}

【出院医嘱】
${record.dischargeOrders.join('\n')}

主治医师：${record.doctor}
日期：${record.recordDate}`;
  };

  return (
    <LocalizationProvider dateAdapter={AdapterDayjs}>
      <Box
        sx={{
          minHeight: '100vh',
          background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
          pt: 12,
          pb: 6,
        }}
      >
        <Container maxWidth="xl">
          {/* 页面标题 */}
          <motion.div
            initial={{ opacity: 0, y: -20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6 }}
          >
            <Box sx={{ mb: 4, textAlign: 'center' }}>
              <Typography
                variant="h3"
                sx={{
                  color: 'white',
                  fontWeight: 700,
                  mb: 2,
                  textShadow: '0 2px 4px rgba(0,0,0,0.1)',
                }}
              >
                <AutoAwesome sx={{ verticalAlign: 'middle', mr: 1 }} />
                AI 智能出院记录生成系统
              </Typography>
              <Typography variant="subtitle1" sx={{ color: 'white', opacity: 0.9 }}>
                将杂乱的医疗信息转化为规范的出院记录文档
              </Typography>
            </Box>
          </motion.div>

          {/* 智能检索区 */}
          <motion.div
            initial={{ opacity: 0, y: -20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6, delay: 0.1 }}
          >
            <Paper
              elevation={3}
              sx={{
                p: 4,
                maxWidth: 800,
                mx: 'auto',
                mb: 4,
                borderRadius: 3,
                bgcolor: 'white',
                boxShadow: '0 8px 32px rgba(0,0,0,0.08)',
              }}
            >
              <Typography
                variant="h5"
                sx={{
                  mb: 3,
                  fontWeight: 600,
                  color: '#1565c0',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                }}
              >
                <Search sx={{ mr: 1 }} />
                智能检索患者档案
              </Typography>

              <Box sx={{ display: 'flex', flexDirection: { xs: 'column', md: 'row' }, gap: 2 }}>
                {/* 首页序号 */}
                <Box sx={{ flex: 1 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                    <Person sx={{ fontSize: 18, mr: 0.5, color: '#667eea' }} />
                    <Typography variant="subtitle2" sx={{ fontWeight: 600 }}>
                      首页序号
                    </Typography>
                  </Box>
                  <TextField
                    fullWidth
                    placeholder="请输入首页序号"
                    value={searchParams.syxh}
                    onChange={(e) => {
                      setSearchParams(prev => ({ ...prev, syxh: e.target.value }));
                      if (searchError) setSearchError(null);
                    }}
                    size="small"
                    sx={{
                      '& .MuiOutlinedInput-root': {
                        borderRadius: 2,
                        transition: 'all 0.3s ease',
                        '&:hover': {
                          '& .MuiOutlinedInput-notchedOutline': {
                            borderColor: '#667eea',
                          },
                        },
                        '&.Mui-focused': {
                          '& .MuiOutlinedInput-notchedOutline': {
                            borderColor: '#667eea',
                            borderWidth: 2,
                          },
                        },
                      },
                    }}
                  />
                </Box>

                {/* 病案号 */}
                <Box sx={{ flex: 1 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                    <FileCopy sx={{ fontSize: 18, mr: 0.5, color: '#667eea' }} />
                    <Typography variant="subtitle2" sx={{ fontWeight: 600 }}>
                      病案号
                    </Typography>
                  </Box>
                  <TextField
                    fullWidth
                    placeholder="请输入病案号"
                    value={searchParams.blh}
                    onChange={(e) => {
                      setSearchParams(prev => ({ ...prev, blh: e.target.value }));
                      if (searchError) setSearchError(null);
                    }}
                    size="small"
                    sx={{
                      '& .MuiOutlinedInput-root': {
                        borderRadius: 2,
                        transition: 'all 0.3s ease',
                        '&:hover': {
                          '& .MuiOutlinedInput-notchedOutline': {
                            borderColor: '#667eea',
                          },
                        },
                        '&.Mui-focused': {
                          '& .MuiOutlinedInput-notchedOutline': {
                            borderColor: '#667eea',
                            borderWidth: 2,
                          },
                        },
                      },
                    }}
                  />
                </Box>

                {/* 出院时间 */}
                <Box sx={{ flex: 1 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                    <CalendarToday sx={{ fontSize: 18, mr: 0.5, color: '#667eea' }} />
                    <Typography variant="subtitle2" sx={{ fontWeight: 600 }}>
                      出院时间
                    </Typography>
                  </Box>
                  <DatePicker
                    value={searchParams.dischargeDate}
                    onChange={(newValue) => {
                      setSearchParams(prev => ({ ...prev, dischargeDate: newValue }));
                      if (searchError) setSearchError(null);
                    }}
                    slotProps={{
                      textField: {
                        fullWidth: true,
                        size: 'small',
                        placeholder: '选择出院时间',
                        sx: {
                          '& .MuiOutlinedInput-root': {
                            borderRadius: 2,
                            transition: 'all 0.3s ease',
                            '&:hover': {
                              '& .MuiOutlinedInput-notchedOutline': {
                                borderColor: '#667eea',
                              },
                            },
                            '&.Mui-focused': {
                              '& .MuiOutlinedInput-notchedOutline': {
                                borderColor: '#667eea',
                                borderWidth: 2,
                              },
                            },
                          },
                        },
                      },
                    }}
                  />
                </Box>
              </Box>

              {/* 搜索和重置按钮 */}
              <Box sx={{ mt: 4, display: 'flex', gap: 2, justifyContent: 'center' }}>
                <Button
                  variant="contained"
                  size="large"
                  onClick={handleSearch}
                  disabled={isSearching}
                  startIcon={isSearching ? <CircularProgress size={20} color="inherit" /> : <Search />}
                  sx={{
                    px: 4,
                    py: 1.5,
                    borderRadius: 2,
                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                    fontSize: '16px',
                    fontWeight: 600,
                    '&:hover': {
                      background: 'linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%)',
                    },
                    '&:disabled': {
                      background: '#bdbdbd',
                    },
                  }}
                >
                  {isSearching ? '检索中...' : '🔍 检索患者档案'}
                </Button>
                <Button
                  variant="outlined"
                  size="large"
                  onClick={handleResetSearch}
                  disabled={isSearching}
                  sx={{
                    px: 4,
                    py: 1.5,
                    borderRadius: 2,
                    fontSize: '16px',
                    fontWeight: 600,
                    borderColor: '#667eea',
                    color: '#667eea',
                    '&:hover': {
                      borderColor: '#5a6fd6',
                      backgroundColor: alpha('#667eea', 0.04),
                    },
                    '&:disabled': {
                      borderColor: '#bdbdbd',
                      color: '#bdbdbd',
                    },
                  }}
                >
                  重置
                </Button>
              </Box>

              {/* 搜索提示 */}
              <Box sx={{ mt: 3, display: 'flex', gap: 1, flexWrap: 'wrap', justifyContent: 'center' }}>
                <Chip
                  label="可单独或组合使用以上条件"
                  size="small"
                  sx={{
                    bgcolor: alpha('#667eea', 0.08),
                    color: '#667eea',
                    fontSize: '13px',
                  }}
                />
                <Chip
                  label="至少填写一个搜索条件"
                  size="small"
                  sx={{
                    bgcolor: alpha('#667eea', 0.08),
                    color: '#667eea',
                    fontSize: '13px',
                  }}
                />
              </Box>
            </Paper>
          </motion.div>

          {/* 错误信息展示 */}
          <AnimatePresence>
            {searchError && (
              <motion.div
                initial={{ opacity: 0, y: -10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -10 }}
                transition={{ duration: 0.3 }}
              >
                <Box sx={{ mb: 4, maxWidth: 800, mx: 'auto' }}>
                  <Alert
                    severity="error"
                    onClose={() => setSearchError(null)}
                    sx={{
                      borderRadius: 2,
                      fontSize: '15px',
                    }}
                  >
                    {searchError}
                  </Alert>
                </Box>
              </motion.div>
            )}
          </AnimatePresence>

          {/* 患者列表（多条记录时） */}
          <AnimatePresence>
            {patientDataList.length > 1 && (
              <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -20 }}
                transition={{ duration: 0.5 }}
              >
                <Box sx={{ mb: 4, maxWidth: 800, mx: 'auto' }}>
                  <Paper
                    elevation={2}
                    sx={{
                      p: 4,
                      borderRadius: 3,
                      bgcolor: 'white',
                      boxShadow: '0 4px 20px rgba(0,0,0,0.08)',
                    }}
                  >
                    <Box
                      sx={{
                        display: 'flex',
                        alignItems: 'center',
                        mb: 3,
                        pb: 2,
                        borderBottom: '2px solid #e3f2fd',
                      }}
                    >
                      <Person sx={{ fontSize: 32, mr: 1.5, color: '#667eea' }} />
                      <Typography
                        variant="h5"
                        sx={{
                          fontWeight: 700,
                          color: '#1565c0',
                        }}
                      >
                        搜索结果（{patientDataList.length}条记录）
                      </Typography>
                      <Chip
                        label="请选择一条记录"
                        color="info"
                        size="small"
                        sx={{ ml: 2, fontSize: '13px', fontWeight: 600 }}
                      />
                    </Box>

                    <Box sx={{ maxHeight: '500px', overflowY: 'auto', display: 'flex', flexDirection: 'column', gap: 2 }}>
                      {patientDataList.map((patient, index) => {
                        const isSelected = selectedPatient?.syxh === patient.syxh;
                        return (
                          <Paper
                            key={patient.syxh || index}
                            onClick={() => handleSelectPatient(patient)}
                            sx={{
                              p: 3,
                              cursor: 'pointer',
                              border: `2px solid ${isSelected ? '#667eea' : 'divider'}`,
                              bgcolor: isSelected ? alpha('#667eea', 0.05) : 'background.paper',
                              transition: 'all 0.2s ease',
                              '&:hover': {
                                borderColor: isSelected ? '#667eea' : '#90caf9',
                                bgcolor: isSelected ? alpha('#667eea', 0.1) : alpha('#667eea', 0.03),
                              },
                            }}
                          >
                            <Box
                              sx={{
                                display: 'grid',
                                gridTemplateColumns: { xs: '1fr', sm: 'repeat(3, 1fr)' },
                                gap: 2,
                              }}
                            >
                              <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.03) }}>
                                <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                                  首页序号
                                </Typography>
                                <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                                  {patient.syxh}
                                </Typography>
                              </Box>
                              <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.03) }}>
                                <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                                  病案号
                                </Typography>
                                <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                                  {patient.blh}
                                </Typography>
                              </Box>
                              <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.03) }}>
                                <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                                  姓名
                                </Typography>
                                <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                                  {patient.name}
                                </Typography>
                              </Box>
                              <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.03) }}>
                                <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                                  性别
                                </Typography>
                                <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                                  {patient.gender}
                                </Typography>
                              </Box>
                              <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.03) }}>
                                <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                                  年龄
                                </Typography>
                                <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                                  {patient.age} 岁
                                </Typography>
                              </Box>
                              <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.03) }}>
                                <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                                  科室
                                </Typography>
                                <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                                  {patient.department}
                                </Typography>
                              </Box>
                            </Box>
                          </Paper>
                        );
                      })}
                    </Box>
                  </Paper>
                </Box>
              </motion.div>
            )}
          </AnimatePresence>

          {/* 患者摘要卡片 */}
          <AnimatePresence>
            {patientData && (
              <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -20 }}
                transition={{ duration: 0.5 }}
              >
                <Collapse in={!!patientData} timeout={500}>
                  <Box sx={{ mb: 4, maxWidth: 800, mx: 'auto' }}>
                    <Paper
                      elevation={2}
                      sx={{
                        p: 4,
                        borderRadius: 3,
                        bgcolor: 'white',
                        boxShadow: '0 4px 20px rgba(0,0,0,0.08)',
                      }}
                    >
                      <Box
                        sx={{
                          display: 'flex',
                          alignItems: 'center',
                          mb: 3,
                          pb: 2,
                          borderBottom: '2px solid #e3f2fd',
                        }}
                      >
                        <Person sx={{ fontSize: 32, mr: 1.5, color: '#667eea' }} />
                        <Typography
                          variant="h5"
                          sx={{
                            fontWeight: 700,
                            color: '#1565c0',
                          }}
                        >
                          患者档案信息
                        </Typography>
                        <Chip
                          label="检索成功"
                          color="success"
                          size="small"
                          sx={{ ml: 'auto', fontSize: '13px', fontWeight: 600 }}
                        />
                      </Box>

                      <Box
                        sx={{
                          display: 'grid',
                          gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' },
                          gap: 2,
                        }}
                      >
                        <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.05) }}>
                          <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                            姓名
                          </Typography>
                          <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                            {patientData.name}
                          </Typography>
                        </Box>
                        <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.05) }}>
                          <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                            性别
                          </Typography>
                          <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                            {patientData.gender}
                          </Typography>
                        </Box>
                        <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.05) }}>
                          <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                            年龄
                          </Typography>
                          <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                            {patientData.age} 岁
                          </Typography>
                        </Box>
                        <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.05) }}>
                          <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                            首页序号
                          </Typography>
                          <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                            {patientData.syxh}
                          </Typography>
                        </Box>
                        <Box sx={{ p: 2, borderRadius: 2, bgcolor: alpha('#667eea', 0.05) }}>
                          <Typography variant="caption" sx={{ color: '#757575', fontSize: '12px', mb: 0.5, display: 'block' }}>
                            病案号
                          </Typography>
                          <Typography variant="h6" sx={{ fontWeight: 600, color: '#212121' }}>
                            {patientData.blh}
                          </Typography>
                        </Box>
                      </Box>
                    </Paper>
                  </Box>
                </Collapse>
              </motion.div>
            )}
          </AnimatePresence>

          {/* 左右分栏布局 */}
          <Box sx={{ display: 'flex', gap: 3, flexDirection: { xs: 'column', md: 'row' } }}>
            {/* 左侧 - 原始数据投喂区 (40%) */}
            <Box sx={{ flex: { xs: 1, md: 0.4 } }}>
              <motion.div
                initial={{ opacity: 0, x: -20 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ duration: 0.6, delay: 0.2 }}
              >
                <Paper
                  sx={{
                    height: 'calc(100vh - 200px)',
                    minHeight: 600,
                    display: 'flex',
                    flexDirection: 'column',
                    bgcolor: alpha('#fff', 0.95),
                    backdropFilter: 'blur(10px)',
                    boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
                  }}
                >
                  <Box sx={{ p: 3, borderBottom: '2px dashed #e0e0e0' }}>
                    <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                      <FileCopy sx={{ mr: 1, color: '#667eea' }} />
                      <Typography variant="h6" fontWeight={600}>
                        原始数据投喂区
                      </Typography>
                    </Box>
                    <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                      请粘贴包含患者基本信息、检验检查结果的医疗文本
                    </Typography>
                    <Chip
                      label="支持：入院记录、检验报告、检查结果等"
                      size="small"
                      sx={{
                        bgcolor: alpha('#667eea', 0.1),
                        color: '#667eea',
                      }}
                    />
                  </Box>

                  <Box sx={{ flex: 1, p: 3, overflow: 'hidden' }}>
                    <TextField
                      multiline
                      fullWidth
                      value={inputData}
                      onChange={(e) => setInputData(e.target.value)}
                      placeholder="请在此粘贴医疗数据..."
                      sx={{
                        height: '100%',
                        '& .MuiInputBase-root': {
                          height: '100%',
                          alignItems: 'flex-start',
                          p: 2,
                          bgcolor: alpha('#f5f5f5', 0.5),
                          border: '2px dashed #ccc',
                          borderRadius: 2,
                          fontSize: '14px',
                          fontFamily: 'monospace',
                          lineHeight: 1.8,
                        },
                        '& .MuiInputBase-root:hover': {
                          borderColor: '#667eea',
                          bgcolor: alpha('#f5f5f5', 0.8),
                        },
                        '& .MuiInputBase-root:focus-within': {
                          borderColor: '#667eea',
                          bgcolor: alpha('#f5f5f5', 0.8),
                        },
                        '& .MuiOutlinedInput-notchedOutline': {
                          border: 'none',
                        },
                      }}
                      InputProps={{
                        sx: {
                          '& textarea': {
                            resize: 'none',
                          },
                        },
                      }}
                    />
                  </Box>

                  <Box sx={{ p: 3, borderTop: '1px solid #e0e0e0' }}>
                    <Button
                      fullWidth
                      variant="contained"
                      size="large"
                      onClick={handleGenerate}
                      disabled={isGenerating}
                      startIcon={isGenerating ? <CircularProgress size={20} color="inherit" /> : <AutoAwesome />}
                      sx={{
                        py: 2,
                        fontSize: '16px',
                        fontWeight: 600,
                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                        '&:hover': {
                          background: 'linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%)',
                        },
                        '&:disabled': {
                          background: '#bdbdbd',
                        },
                      }}
                    >
                      {isGenerating ? '生成中...' : '生成出院记录'}
                    </Button>
                  </Box>
                </Paper>
              </motion.div>
            </Box>

            {/* 右侧 - 出院记录预览区 (60%) */}
            <Box sx={{ flex: { xs: 1, md: 0.6 } }}>
              <motion.div
                initial={{ opacity: 0, x: 20 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ duration: 0.6, delay: 0.3 }}
              >
                <Paper
                  sx={{
                    height: 'calc(100vh - 200px)',
                    minHeight: 600,
                    display: 'flex',
                    flexDirection: 'column',
                    bgcolor: alpha('#fff', 0.95),
                    backdropFilter: 'blur(10px)',
                    boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
                    position: 'relative',
                  }}
                >
                  {/* 加载状态 */}
                  {isGenerating && (
                    <Box
                      sx={{
                        flex: 1,
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        justifyContent: 'center',
                        gap: 3,
                      }}
                    >
                      <CircularProgress size={80} sx={{ color: '#667eea' }} />
                      <Typography variant="h6" sx={{ color: '#667eea', fontWeight: 600 }}>
                        {loadingSteps[currentStep]}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        AI正在处理您的医疗数据...
                      </Typography>
                    </Box>
                  )}

                  {/* 空状态 */}
                  {!isGenerating && !showResult && (
                    <Box
                      sx={{
                        flex: 1,
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        justifyContent: 'center',
                        gap: 2,
                        p: 4,
                      }}
                    >
                      <LocalHospital sx={{ fontSize: 80, color: '#e0e0e0' }} />
                      <Typography variant="h6" color="text.secondary">
                        在左侧输入医疗数据，点击生成按钮
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        AI 将为您生成规范的出院记录
                      </Typography>
                    </Box>
                  )}

                  {/* 结果展示 */}
                  <AnimatePresence>
                    {showResult && (
                      <motion.div
                        initial={{ opacity: 0, y: 20 }}
                        animate={{ opacity: 1, y: 0 }}
                        exit={{ opacity: 0 }}
                        transition={{ duration: 0.5 }}
                        style={{ height: '100%', display: 'flex', flexDirection: 'column' }}
                      >
                        {/* 操作按钮栏 */}
                        <Box
                          sx={{
                            p: 2,
                            borderBottom: '1px solid #e0e0e0',
                            display: 'flex',
                            justifyContent: 'flex-end',
                            gap: 1,
                          }}
                        >
                          <Tooltip title="复制全文">
                            <IconButton onClick={handleCopy} color="primary">
                              <ContentCopy />
                            </IconButton>
                          </Tooltip>
                          <Tooltip title="导出 PDF">
                            <IconButton onClick={handleExportPDF} color="primary">
                              <PictureAsPdf />
                            </IconButton>
                          </Tooltip>
                          <Tooltip title="重新生成">
                            <IconButton onClick={handleRegenerate} color="primary">
                              <Refresh />
                            </IconButton>
                          </Tooltip>
                        </Box>

                        {/* A4纸张样式的内容区域 */}
                        <Box
                          sx={{
                            flex: 1,
                            p: 3,
                            overflow: 'auto',
                            display: 'flex',
                            justifyContent: 'center',
                          }}
                        >
                          <Paper
                            elevation={0}
                            sx={{
                              width: '100%',
                              maxWidth: '210mm',
                              minHeight: '297mm',
                              p: 4,
                              bgcolor: 'white',
                              boxShadow: '0 0 10px rgba(0,0,0,0.05)',
                              fontFamily: '"Georgia", "Times New Roman", serif',
                            }}
                          >
                            {MOCK_DISCHARGE_RECORD && (
                              <Box sx={{ width: '100%' }}>
                                <Fade in={true} timeout={600}>
                                  <Box>
                                    {/* 医院名称 */}
                                    <Typography
                                      variant="h4"
                                      align="center"
                                      sx={{
                                        mb: 4,
                                        fontWeight: 700,
                                        color: '#1a237e',
                                        borderBottom: '3px double #1a237e',
                                        pb: 2,
                                      }}
                                    >
                                      {MOCK_DISCHARGE_RECORD.hospitalName}
                                    </Typography>

                                    <Typography
                                      variant="h5"
                                      align="center"
                                      sx={{
                                        mb: 4,
                                        fontWeight: 600,
                                        color: '#333',
                                      }}
                                    >
                                      出院记录
                                    </Typography>

                                    {/* 基本信息 */}
                                    <Box sx={{ mb: 3, p: 2, bgcolor: '#f5f5f5', borderRadius: 1 }}>
                                      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 3, mb: 2 }}>
                                        <Box sx={{ display: 'flex', alignItems: 'center', flex: '0 0 auto' }}>
                                          <Person sx={{ fontSize: 18, mr: 0.5, color: '#667eea' }} />
                                          <Typography variant="body1">
                                            姓名：<strong>{MOCK_DISCHARGE_RECORD.basicInfo.name}</strong>
                                          </Typography>
                                        </Box>
                                        <Typography variant="body1">
                                          性别：<strong>{MOCK_DISCHARGE_RECORD.basicInfo.gender}</strong>
                                        </Typography>
                                        <Typography variant="body1">
                                          年龄：<strong>{MOCK_DISCHARGE_RECORD.basicInfo.age}岁</strong>
                                        </Typography>
                                      </Box>
                                      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 3 }}>
                                        <Typography variant="body1">
                                          病案号：<strong>{MOCK_DISCHARGE_RECORD.basicInfo.recordNumber}</strong>
                                        </Typography>
                                        <Box sx={{ display: 'flex', alignItems: 'center' }}>
                                          <CalendarToday sx={{ fontSize: 16, mr: 0.5, color: '#667eea' }} />
                                          <Typography variant="body1">
                                            <strong>{MOCK_DISCHARGE_RECORD.basicInfo.admissionDate}</strong> 入院 -{' '}
                                            <strong>{MOCK_DISCHARGE_RECORD.basicInfo.dischargeDate}</strong> 出院
                                          </Typography>
                                        </Box>
                                      </Box>
                                      <Box sx={{ mt: 1 }}>
                                        <Typography variant="body1">
                                          住院科室：<strong>{MOCK_DISCHARGE_RECORD.basicInfo.department}</strong>
                                        </Typography>
                                        <Typography variant="body1">
                                          主治医师：<strong>{MOCK_DISCHARGE_RECORD.basicInfo.doctor}</strong>
                                        </Typography>
                                      </Box>
                                    </Box>

                                    <Divider sx={{ my: 3 }} />

                                    {/* 入院情况 */}
                                    <Fade in={true} timeout={800}>
                                      <Box sx={{ mb: 3 }}>
                                        <Typography
                                          variant="h6"
                                          sx={{
                                            mb: 1.5,
                                            fontWeight: 600,
                                            color: '#1976d2',
                                            display: 'flex',
                                            alignItems: 'center',
                                          }}
                                        >
                                          <Box
                                            sx={{
                                              width: 4,
                                              height: 20,
                                              bgcolor: '#1976d2',
                                              mr: 1,
                                            }}
                                          />
                                          入院情况
                                        </Typography>
                                        <Typography
                                          variant="body1"
                                          sx={{
                                            lineHeight: 2,
                                            textAlign: 'justify',
                                            textIndent: '2em',
                                          }}
                                        >
                                          {MOCK_DISCHARGE_RECORD.admission}
                                        </Typography>
                                      </Box>
                                    </Fade>

                                    {/* 入院诊断 */}
                                    <Fade in={true} timeout={1000}>
                                      <Box sx={{ mb: 3 }}>
                                        <Typography
                                          variant="h6"
                                          sx={{
                                            mb: 1.5,
                                            fontWeight: 600,
                                            color: '#1976d2',
                                            display: 'flex',
                                            alignItems: 'center',
                                          }}
                                        >
                                          <Box
                                            sx={{
                                              width: 4,
                                              height: 20,
                                              bgcolor: '#1976d2',
                                              mr: 1,
                                            }}
                                          />
                                          入院诊断
                                        </Typography>
                                        <Box sx={{ pl: 2 }}>
                                          {MOCK_DISCHARGE_RECORD.admissionDiagnosis.map((diagnosis, index) => (
                                            <Typography
                                              key={index}
                                              variant="body1"
                                              sx={{
                                                lineHeight: 2,
                                                mb: 0.5,
                                              }}
                                            >
                                              {diagnosis}
                                            </Typography>
                                          ))}
                                        </Box>
                                      </Box>
                                    </Fade>

                                    {/* 诊疗经过 */}
                                    <Fade in={true} timeout={1200}>
                                      <Box sx={{ mb: 3 }}>
                                        <Typography
                                          variant="h6"
                                          sx={{
                                            mb: 1.5,
                                            fontWeight: 600,
                                            color: '#1976d2',
                                            display: 'flex',
                                            alignItems: 'center',
                                          }}
                                        >
                                          <Box
                                            sx={{
                                              width: 4,
                                              height: 20,
                                              bgcolor: '#1976d2',
                                              mr: 1,
                                            }}
                                          />
                                          诊疗经过
                                        </Typography>
                                        <Typography
                                          variant="body1"
                                          sx={{
                                            lineHeight: 2,
                                            textAlign: 'justify',
                                            textIndent: '2em',
                                          }}
                                        >
                                          {MOCK_DISCHARGE_RECORD.treatment}
                                        </Typography>
                                      </Box>
                                    </Fade>

                                    {/* 出院诊断 */}
                                    <Fade in={true} timeout={1400}>
                                      <Box sx={{ mb: 3 }}>
                                        <Typography
                                          variant="h6"
                                          sx={{
                                            mb: 1.5,
                                            fontWeight: 600,
                                            color: '#1976d2',
                                            display: 'flex',
                                            alignItems: 'center',
                                          }}
                                        >
                                          <Box
                                            sx={{
                                              width: 4,
                                              height: 20,
                                              bgcolor: '#1976d2',
                                              mr: 1,
                                            }}
                                          />
                                          出院诊断
                                        </Typography>
                                        <Box sx={{ pl: 2 }}>
                                          {MOCK_DISCHARGE_RECORD.dischargeDiagnosis.map((diagnosis, index) => (
                                            <Typography
                                              key={index}
                                              variant="body1"
                                              sx={{
                                                lineHeight: 2,
                                                mb: 0.5,
                                              }}
                                            >
                                              {diagnosis}
                                            </Typography>
                                          ))}
                                        </Box>
                                      </Box>
                                    </Fade>

                                    {/* 出院医嘱 */}
                                    <Fade in={true} timeout={1600}>
                                      <Box sx={{ mb: 4 }}>
                                        <Typography
                                          variant="h6"
                                          sx={{
                                            mb: 1.5,
                                            fontWeight: 600,
                                            color: '#1976d2',
                                            display: 'flex',
                                            alignItems: 'center',
                                          }}
                                        >
                                          <Box
                                            sx={{
                                              width: 4,
                                              height: 20,
                                              bgcolor: '#1976d2',
                                              mr: 1,
                                            }}
                                          />
                                          出院医嘱
                                        </Typography>
                                        <Box sx={{ pl: 2 }}>
                                          {MOCK_DISCHARGE_RECORD.dischargeOrders.map((order, index) => (
                                            <Typography
                                              key={index}
                                              variant="body1"
                                              sx={{
                                                lineHeight: 2,
                                                mb: 0.5,
                                              }}
                                            >
                                              {order}
                                            </Typography>
                                          ))}
                                        </Box>
                                      </Box>
                                    </Fade>

                                    <Divider sx={{ my: 3 }} />

                                    {/* 医师签名 */}
                                    <Fade in={true} timeout={1800}>
                                      <Box sx={{ textAlign: 'right', mt: 4 }}>
                                        <Typography variant="body1" sx={{ mb: 1 }}>
                                          主治医师：{MOCK_DISCHARGE_RECORD.doctor}
                                        </Typography>
                                        <Typography variant="body1" color="text.secondary">
                                          {MOCK_DISCHARGE_RECORD.recordDate}
                                        </Typography>
                                      </Box>
                                    </Fade>
                                  </Box>
                                </Fade>
                              </Box>
                            )}
                          </Paper>
                        </Box>
                      </motion.div>
                    )}
                  </AnimatePresence>
                </Paper>
              </motion.div>
            </Box>
          </Box>
        </Container>
      </Box>
    </LocalizationProvider>
  );
};

export default RecordGenerationPage;
