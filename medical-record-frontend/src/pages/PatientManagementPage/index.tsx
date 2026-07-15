/**
 * AI 驱动的患者管理工作台
 * 功能：提供高密度的患者列表，支持多维度筛选，集成 AI 辅助诊断、出院记录生成、AI 智能编码三个核心操作
 */

import React, { useState, useCallback, useMemo, useEffect } from 'react';
import {
  Box,
  Paper,
  Typography,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TablePagination,
  Chip,
  Button,
  IconButton,
  Tooltip,
  Drawer,
  TextField,
  MenuItem,
  Divider,
  useTheme,
  useMediaQuery,
  Fade,
  Checkbox,
  InputAdornment,
} from '@mui/material';
import type { SelectChangeEvent } from '@mui/material/Select';
import {
  Search,
  FilterList,
  LocalHospital,
  Assignment,
  Code,
  MoreVert,
  AutoAwesome,
  CheckCircle,
  Schedule,
  RadioButtonUnchecked,
  Warning,
  Close,
  Refresh,
  AutoFixHigh,
} from '@mui/icons-material';
import { motion } from 'framer-motion';
import { useNavigate } from 'react-router-dom';
import { patientApi } from '../../services/api';
import type { BackendPatient } from '../../types';
import AIDiagnosisPanel from '../../components/patient/AIDiagnosisPanel';

// ============================================
// 类型定义
// ============================================

/** 患者信息 - 页面内部使用的 UI 类型 */
interface UIPatient {
  id: string;
  name: string;
  gender: '男' | '女';
  age: number;
  blh: string;
  syxh: string;
  department: string;
  bedNumber: string;
  admissionDate: string;
  estimatedDischargeDate?: string;
  actualDischargeDate?: string;
  primaryDiagnosis?: string;
  aiTasks: AITasks;
}

/** AI 任务状态 */
interface AITasks {
  diagnosis: 'completed' | 'pending' | 'not_start';
  record: 'generated' | 'available' | 'unavailable';
  coding: 'coded' | 'pending' | 'needs_diagnosis';
}

/** 筛选条件 */
interface FilterState {
  department: string;
  keyword: string;
}

/** 抽屉类型 */
type DrawerType = 'diagnosis' | 'record' | 'coding' | null;

// ============================================
// AI 任务状态标签组件
// ============================================

interface AITaskStatusProps {
  taskType: 'diagnosis' | 'record' | 'coding';
  status: string;
}

const AITaskStatus: React.FC<AITaskStatusProps> = ({ taskType, status }) => {
  const config = {
    diagnosis: {
      completed: { label: '已完成', icon: <CheckCircle fontSize="small" />, color: 'success' as const },
      pending: { label: '待确认', icon: <Schedule fontSize="small" />, color: 'warning' as const },
      not_start: { label: '未开始', icon: <RadioButtonUnchecked fontSize="small" />, color: 'default' as const },
    },
    record: {
      generated: { label: '已生成', icon: <CheckCircle fontSize="small" />, color: 'success' as const },
      available: { label: '可生成', icon: <AutoAwesome fontSize="small" />, color: 'info' as const },
      unavailable: { label: '不可用', icon: <RadioButtonUnchecked fontSize="small" />, color: 'default' as const },
    },
    coding: {
      coded: { label: '已编码', icon: <CheckCircle fontSize="small" />, color: 'success' as const },
      pending: { label: '待编码', icon: <Schedule fontSize="small" />, color: 'warning' as const },
      needs_diagnosis: { label: '需先诊断', icon: <RadioButtonUnchecked fontSize="small" />, color: 'default' as const },
    },
  };

  const { label, icon, color } = config[taskType][status as keyof typeof config[typeof taskType]] || 
    { label: status, icon: null, color: 'default' as const };

  return (
    <Chip
      icon={icon}
      label={label}
      size="small"
      color={color}
      variant={color === 'default' ? 'outlined' : 'filled'}
      sx={{ 
        fontSize: '0.75rem',
        height: 24,
        '& .MuiChip-icon': { fontSize: 14 },
      }}
    />
  );
};

// ============================================
// 智能操作按钮组件
// ============================================

interface ActionButtonsProps {
  patient: UIPatient;
  onAction: (type: DrawerType, patient: UIPatient) => void;
  onNavigate?: (path: string, patient: UIPatient) => void;
}

const ActionButtons: React.FC<ActionButtonsProps> = ({ patient, onAction, onNavigate }) => {
  const { aiTasks } = patient;

  const diagnosisConfig = useMemo(() => {
    switch (aiTasks.diagnosis) {
      case 'completed':
        return {
          label: '查看/修正',
          variant: 'outlined' as const,
          color: 'primary' as const,
          disabled: false,
          tooltip: '查看或修正 AI 诊断结果',
        };
      case 'pending':
        return {
          label: '去诊断',
          variant: 'contained' as const,
          color: 'primary' as const,
          disabled: false,
          tooltip: '继续完成 AI 诊断',
        };
      default:
        return {
          label: 'AI 诊断',
          variant: 'contained' as const,
          color: 'primary' as const,
          disabled: false,
          tooltip: '开始 AI 辅助诊断',
        };
    }
  }, [aiTasks.diagnosis]);

  const recordConfig = useMemo(() => {
    switch (aiTasks.record) {
      case 'generated':
        return {
          label: '预览/编辑',
          variant: 'outlined' as const,
          color: 'success' as const,
          disabled: false,
          tooltip: '预览或编辑出院记录',
        };
      case 'available':
        return {
          label: '一键生成',
          variant: 'contained' as const,
          color: 'success' as const,
          disabled: false,
          tooltip: 'AI 一键生成出院记录',
          icon: <AutoAwesome fontSize="small" />,
        };
      default:
        return {
          label: '出院记录',
          variant: 'outlined' as const,
          color: 'success' as const,
          disabled: false,
          tooltip: 'AI 智能出院记录生成',
        };
    }
  }, [aiTasks.record]);

  const codingConfig = useMemo(() => {
    switch (aiTasks.coding) {
      case 'coded':
        return {
          label: '查看编码',
          variant: 'outlined' as const,
          color: 'info' as const,
          disabled: false,
          tooltip: '查看 ICD 编码结果',
        };
      default:
        return {
          label: '智能编码',
          variant: 'outlined' as const,
          color: 'info' as const,
          disabled: false,
          tooltip: 'AI 智能生成 ICD 编码',
        };
    }
  }, [aiTasks.coding]);

  return (
    <Box sx={{ display: 'flex', gap: 1, alignItems: 'center' }}>
      <Tooltip title={diagnosisConfig.tooltip} arrow>
        <span>
          <Button
            size="small"
            variant={diagnosisConfig.variant}
            color={diagnosisConfig.color}
            disabled={diagnosisConfig.disabled}
            onClick={() => onAction('diagnosis', patient)}
            startIcon={<LocalHospital fontSize="small" />}
            sx={{ 
              minWidth: 90,
              fontSize: '0.75rem',
              textTransform: 'none',
            }}
          >
            {diagnosisConfig.label}
          </Button>
        </span>
      </Tooltip>

      <Tooltip title={recordConfig.tooltip} arrow>
        <span>
          <Button
            size="small"
            variant={recordConfig.variant}
            color={recordConfig.color}
            disabled={recordConfig.disabled}
            onClick={() => onNavigate ? onNavigate('/record/generation', patient) : onAction('record', patient)}
            startIcon={recordConfig.icon || <Assignment fontSize="small" />}
            sx={{ 
              minWidth: 90,
              fontSize: '0.75rem',
              textTransform: 'none',
            }}
          >
            {recordConfig.label}
          </Button>
        </span>
      </Tooltip>

      <Tooltip title={codingConfig.tooltip} arrow>
        <span>
          <Button
            size="small"
            variant={codingConfig.variant}
            color={codingConfig.color}
            disabled={codingConfig.disabled}
            onClick={() => onAction('coding', patient)}
            startIcon={<Code fontSize="small" />}
            sx={{ 
              minWidth: 90,
              fontSize: '0.75rem',
              textTransform: 'none',
            }}
          >
            {codingConfig.label}
          </Button>
        </span>
      </Tooltip>

      <Tooltip title="更多操作" arrow>
        <IconButton size="small">
          <MoreVert fontSize="small" />
        </IconButton>
      </Tooltip>
    </Box>
  );
};

// ============================================
// 批量操作栏组件
// ============================================

interface BatchActionBarProps {
  selectedCount: number;
  onClear: () => void;
  onBatchGenerate: () => void;
  onBatchCode: () => void;
}

const BatchActionBar: React.FC<BatchActionBarProps> = ({
  selectedCount,
  onClear,
  onBatchGenerate,
  onBatchCode,
}) => {
  return (
    <Fade in={selectedCount > 0}>
      <Paper
        elevation={3}
        sx={{
          position: 'fixed',
          bottom: 24,
          left: '50%',
          transform: 'translateX(-50%)',
          zIndex: 1000,
          px: 3,
          py: 1.5,
          borderRadius: 3,
          display: 'flex',
          alignItems: 'center',
          gap: 2,
          backgroundColor: 'background.paper',
          boxShadow: '0 4px 20px rgba(0,0,0,0.15)',
        }}
      >
        <Typography variant="body2" color="text.secondary">
          已选择 <strong>{selectedCount}</strong> 位患者
        </Typography>
        <Divider orientation="vertical" flexItem />
        <Button
          size="small"
          variant="contained"
          color="success"
          startIcon={<AutoFixHigh />}
          onClick={onBatchGenerate}
        >
          批量生成病历
        </Button>
        <Button
          size="small"
          variant="contained"
          color="info"
          startIcon={<Code />}
          onClick={onBatchCode}
        >
          批量编码
        </Button>
        <IconButton size="small" onClick={onClear}>
          <Close fontSize="small" />
        </IconButton>
      </Paper>
    </Fade>
  );
};

// ============================================
// 侧边抽屉内容组件
// ============================================

interface DrawerContentProps {
  type: DrawerType;
  patient: UIPatient | null;
}

const DrawerContent: React.FC<DrawerContentProps> = ({ type, patient }) => {
  if (!patient || !type) return null;

  const contentMap = {
    diagnosis: {
      title: 'AI 辅助诊断',
      icon: <LocalHospital color="primary" />,
      description: '基于患者病历数据，AI 智能分析并推荐诊断结果',
    },
    record: {
      title: '出院记录生成',
      icon: <Assignment color="success" />,
      description: 'AI 自动生成完整的出院记录文档',
    },
    coding: {
      title: '智能 ICD 编码',
      icon: <Code color="info" />,
      description: '自动映射诊断到标准 ICD-10 编码',
    },
  };

  const content = contentMap[type];

  return (
    <Box sx={{ width: 480, p: 3 }}>
      <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 3 }}>
        {content.icon}
        <Box>
          <Typography variant="h6">{content.title}</Typography>
          <Typography variant="body2" color="text.secondary">
            {content.description}
          </Typography>
        </Box>
      </Box>

      <Divider sx={{ mb: 3 }} />

      <Paper sx={{ p: 2, mb: 3, backgroundColor: 'grey.50' }}>
        <Typography variant="subtitle2" gutterBottom>
          当前患者
        </Typography>
        <Box sx={{ display: 'flex', gap: 2, alignItems: 'center' }}>
          <Typography variant="h6">{patient.name}</Typography>
          <Chip 
            size="small" 
            label={`${patient.gender} · ${patient.age}岁`} 
            variant="outlined" 
          />
          <Chip 
            size="small" 
            label={patient.department} 
            color="primary" 
            variant="outlined" 
          />
        </Box>
        <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
          病案号：{patient.blh} | 首页序号：{patient.syxh}
        </Typography>
      </Paper>

      {type === 'diagnosis' ? (
        <AIDiagnosisPanel syxh={patient.syxh} patientName={patient.name} />
      ) : (
        <Box
          sx={{
            minHeight: 400,
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: 2,
            border: '2px dashed',
            borderColor: 'divider',
            borderRadius: 2,
            p: 4,
          }}
        >
          <AutoAwesome sx={{ fontSize: 48, color: 'primary.main', opacity: 0.5 }} />
          <Typography variant="h6" color="text.secondary">
            {type === 'record' && '正在生成出院记录...'}
            {type === 'coding' && '正在映射 ICD 编码...'}
          </Typography>
          <Typography variant="body2" color="text.secondary" align="center">
            此区域将展示详细的{type === 'record' ? '出院记录编辑界面' : 'ICD 编码映射结果'}
          </Typography>
        </Box>
      )}
    </Box>
  );
};

// ============================================
// 主页面组件
// ============================================

const PatientManagementPage: React.FC = () => {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('md'));
  const isTablet = useMediaQuery(theme.breakpoints.down('lg'));
  const navigate = useNavigate();

  const [patients, setPatients] = useState<UIPatient[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [filters, setFilters] = useState<FilterState>({
    department: '',
    keyword: '',
  });
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [selectedPatients, setSelectedPatients] = useState<Set<string>>(new Set());
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [activeDrawer, setActiveDrawer] = useState<DrawerType>(null);
  const [activePatient, setActivePatient] = useState<UIPatient | null>(null);

  const searchPatients = useCallback(async (searchParams?: {
    syxh?: string;
    blh?: string;
    name?: string;
    department?: string;
  }) => {
    setLoading(true);
    setError(null);
    try {
      const requestParams: any = {
        pageNum: 1,
        pageSize: 100,
        params: {}
      };

      if (searchParams?.syxh?.trim()) requestParams.params.syxh = searchParams.syxh.trim();
      if (searchParams?.blh?.trim()) requestParams.params.blh = searchParams.blh.trim();
      if (searchParams?.name?.trim()) requestParams.params.name = searchParams.name.trim();
      if (searchParams?.department?.trim()) requestParams.params.department = searchParams.department.trim();

      const response = await patientApi.searchByParams(requestParams);

      if (response.code === 200 && response.data) {
        const patientList = response.data.list || [];

        const formattedPatients: UIPatient[] = patientList.map((item: any, index: number) => {
          let primaryDiagnosis = '';
          try {
            if (item.Diagnoses) {
              if (typeof item.Diagnoses === 'string') {
                try {
                  const diagnosesObj = JSON.parse(item.Diagnoses);
                  primaryDiagnosis = diagnosesObj.main?.name || '';
                } catch (e) {
                  primaryDiagnosis = '';
                }
              } else {
                primaryDiagnosis = item.Diagnoses.main?.name || '';
              }
            }
          } catch (e) {
            console.warn('解析诊断信息失败:', e);
            primaryDiagnosis = '';
          }

          return {
            id: String(index + 1),
            name: item.Hzxm || `患者${item.PatId}`,
            gender: (item.Sex?.trim() === '女' ? '女' : '男') as '男' | '女',
            age: parseInt(item.Xsnl || '0') || 0,
            blh: item.Blh || '',
            syxh: item.PatId || '',
            department: item.Cyksmc || item.Ryksmc || '未知科室',
            bedNumber: '',
            admissionDate: item.Ryrq ? item.Ryrq.substring(0, 8) : '',
            estimatedDischargeDate: item.OutHospTime ? item.OutHospTime.substring(0, 8) : undefined,
            actualDischargeDate: item.OutHospTime ? item.OutHospTime.substring(0, 8) : undefined,
            primaryDiagnosis: primaryDiagnosis,
            aiTasks: {
              diagnosis: 'not_start',
              record: 'unavailable',
              coding: 'needs_diagnosis',
            },
          };
        });
        setPatients(formattedPatients);
      } else if (response.code === 404) {
        setPatients([]);
        setError('未找到符合条件的患者记录');
      } else {
        setPatients([]);
        setError(response.message || '搜索患者失败');
      }
    } catch (err) {
      console.warn('后端服务不可用:', err);
      setPatients([]);
      setError('无法连接到后端服务');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    searchPatients({});
  }, [searchPatients]);

  const filteredPatients = useMemo(() => {
    return patients.filter(patient => {
      if (filters.department && !patient.department.includes(filters.department)) {
        return false;
      }
      
      if (filters.keyword) {
        const keyword = filters.keyword.toLowerCase();
        const matchName = patient.name.toLowerCase().includes(keyword);
        const matchBlh = patient.blh.toLowerCase().includes(keyword);
        const matchSyxh = patient.syxh.toLowerCase().includes(keyword);
        if (!matchName && !matchBlh && !matchSyxh) return false;
      }
      
      return true;
    });
  }, [patients, filters]);

  const handleDepartmentChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setFilters(prev => ({ ...prev, department: event.target.value }));
    setPage(0);
  };

  const handleKeywordChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setFilters(prev => ({ ...prev, keyword: event.target.value }));
    setPage(0);
  };



  const handleChangePage = (_: unknown, newPage: number) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event: React.ChangeEvent<HTMLInputElement>) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const handleSelectAll = (event: React.ChangeEvent<HTMLInputElement>) => {
    if (event.target.checked) {
      setSelectedPatients(new Set(filteredPatients.map(p => p.id)));
    } else {
      setSelectedPatients(new Set());
    }
  };

  const handleSelectPatient = (patientId: string) => {
    setSelectedPatients(prev => {
      const newSet = new Set(prev);
      if (newSet.has(patientId)) {
        newSet.delete(patientId);
      } else {
        newSet.add(patientId);
      }
      return newSet;
    });
  };

  const handleAction = useCallback((type: DrawerType, patient: UIPatient) => {
    setActiveDrawer(type);
    setActivePatient(patient);
    setDrawerOpen(true);
  }, []);

  const handleNavigate = useCallback((path: string, patient: UIPatient) => {
    navigate(`${path}?syxh=${patient.syxh}`);
  }, [navigate]);

  const handleCloseDrawer = () => {
    setDrawerOpen(false);
    setActiveDrawer(null);
    setActivePatient(null);
  };

  const handleBatchGenerate = () => {
    console.log('批量生成病历:', Array.from(selectedPatients));
  };

  const handleBatchCode = () => {
    console.log('批量编码:', Array.from(selectedPatients));
  };

  const handleClearSelection = () => {
    setSelectedPatients(new Set());
  };

  const columns = [
    {
      key: 'patientInfo',
      title: '患者信息',
      width: 180,
      render: (patient: UIPatient) => (
        <Box>
          <Typography variant="subtitle2" sx={{ fontWeight: 600 }}>
            {patient.name}
          </Typography>
          <Typography variant="caption" color="text.secondary">
            {patient.gender} · {patient.age}岁
          </Typography>
          <Typography variant="caption" color="text.secondary" display="block">
            {patient.blh} | {patient.syxh}
          </Typography>
        </Box>
      ),
    },
    {
      key: 'department',
      title: '科室',
      width: 140,
      render: (patient: UIPatient) => (
        <Typography variant="body2">{patient.department}</Typography>
      ),
    },
    {
      key: 'timeNodes',
      title: '时间节点',
      width: 200,
      hidden: isMobile,
      render: (patient: UIPatient) => (
        <Box sx={{ fontSize: '0.8rem' }}>
          <Typography variant="caption" display="block" color="text.secondary">
            入院：{patient.admissionDate}
          </Typography>
          <Typography variant="caption" display="block" color="text.secondary">
            实际出院：{patient.actualDischargeDate || '-'}
          </Typography>
        </Box>
      ),
    },
    {
      key: 'actions',
      title: '智能操作',
      width: 320,
      fixed: 'right',
      render: (patient: UIPatient) => (
        <ActionButtons patient={patient} onAction={handleAction} onNavigate={handleNavigate} />
      ),
    },
  ];

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: 'grey.50', pb: 4 }}>
      <Box sx={{ px: 3, mb: 3 }}>
      </Box>

      <Paper sx={{ mx: 3, mb: 2, p: 2, borderRadius: 2 }}>
        <Box
          sx={{
            display: 'flex',
            flexWrap: 'wrap',
            gap: 2,
            alignItems: 'center',
          }}
        >
          <TextField
            size="small"
            label="科室"
            value={filters.department}
            onChange={handleDepartmentChange}
            placeholder="输入科室名称"
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <LocalHospital />
                </InputAdornment>
              ),
            }}
          />

          <TextField
            size="small"
            placeholder="姓名/病案号/首页序号"
            value={filters.keyword}
            onChange={handleKeywordChange}
            onKeyDown={(e) => {
              if (e.key === 'Enter') {
                e.currentTarget.nextElementSibling?.querySelector('button')?.click();
              }
            }}
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <Search fontSize="small" />
                </InputAdornment>
              ),
            }}
            sx={{ flex: 1, minWidth: 200 }}
          />

          <Button
            variant="contained"
            startIcon={<FilterList />}
            onClick={async () => {
              const searchParams: any = {};

              if (filters.keyword.trim()) {
                const keyword = filters.keyword.trim();

                if (/^\d{6,}$/.test(keyword) || /^[A-Za-z]\d+$/.test(keyword)) {
                  searchParams.syxh = keyword;
                } else if (/^(BA|BR|H|Z)\d+/i.test(keyword)) {
                  searchParams.blh = keyword;
                } else {
                  searchParams.name = keyword;
                }
              }

              if (filters.department) {
                searchParams.department = filters.department;
              }

              await searchPatients(searchParams);
              setPage(0);
            }}
          >
            查询
          </Button>

          <Button
            variant="outlined"
            startIcon={<Refresh />}
            onClick={async () => {
              setFilters({
                department: '',
                keyword: '',
              });
              setPage(0);
              await searchPatients({});
            }}
          >
            重置
          </Button>
        </Box>
      </Paper>

      {loading && (
        <Paper sx={{ mx: 3, p: 4, textAlign: 'center' }}>
          <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2 }}>
            <Typography variant="h6">正在加载患者数据...</Typography>
            <Typography variant="body2" color="text.secondary">
              请稍候，正在从数据库获取患者信息
            </Typography>
          </Box>
        </Paper>
      )}

      {error && !loading && (
        <Paper sx={{ mx: 3, p: 4, textAlign: 'center', bgcolor: 'error.lightest' }}>
          <Typography color="error" variant="h6">
            {error}
          </Typography>
        </Paper>
      )}

      {!loading && !error && (
      <Paper sx={{ mx: 3, borderRadius: 2, overflow: 'hidden' }}>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell padding="checkbox">
                  <Checkbox
                    checked={filteredPatients.length > 0 && selectedPatients.size === filteredPatients.length}
                    onChange={handleSelectAll}
                  />
                </TableCell>
                {columns
                  .filter(col => !col.hidden)
                  .map(col => (
                    <TableCell key={col.key} sx={{ width: col.width }}>
                      {col.title}
                    </TableCell>
                  ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {filteredPatients
                .slice(page * rowsPerPage, page * rowsPerPage + rowsPerPage)
                .map((patient, index) => (
                  <motion.tr
                    key={patient.id}
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ delay: index * 0.05 }}
                    style={{
                      backgroundColor: index % 2 === 0 ? 'transparent' : 'rgba(0,0,0,0.02)',
                    }}
                  >
                    <TableCell padding="checkbox">
                      <Checkbox
                        checked={selectedPatients.has(patient.id)}
                        onChange={() => handleSelectPatient(patient.id)}
                      />
                    </TableCell>
                    {columns
                      .filter(col => !col.hidden)
                      .map(col => (
                        <TableCell key={col.key} sx={{ width: col.width }}>
                          {col.render(patient)}
                        </TableCell>
                      ))}
                  </motion.tr>
                ))}
            </TableBody>
          </Table>

          {filteredPatients.length === 0 && (
            <Box
              sx={{
                p: 8,
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                justifyContent: 'center',
                gap: 2,
              }}
            >
              <Search sx={{ fontSize: 64, color: 'text.disabled', opacity: 0.3 }} />
              <Typography variant="h6" color="text.secondary">
                未找到符合条件的患者
              </Typography>
              <Typography variant="body2" color="text.disabled">
                请尝试调整搜索条件或重置筛选器
              </Typography>
            </Box>
          )}
        </TableContainer>

        {filteredPatients.length > 0 && (
        <TablePagination
          component="div"
          count={filteredPatients.length}
          page={page}
          onPageChange={handleChangePage}
          rowsPerPage={rowsPerPage}
          onRowsPerPageChange={handleChangeRowsPerPage}
          rowsPerPageOptions={[5, 10, 25, 50]}
          labelRowsPerPage="每页行数:"
          labelDisplayedRows={({ from, to, count }) =>
            `${from}-${to} 共 ${count} 条`
          }
        />
        )}
      </Paper>
      )}

      <BatchActionBar
        selectedCount={selectedPatients.size}
        onClear={handleClearSelection}
        onBatchGenerate={handleBatchGenerate}
        onBatchCode={handleBatchCode}
      />

      <Drawer
        anchor="right"
        open={drawerOpen}
        onClose={handleCloseDrawer}
        PaperProps={{
          sx: { width: { xs: '100%', sm: 480 } },
        }}
      >
        <Box sx={{ display: 'flex', justifyContent: 'flex-end', p: 1 }}>
          <IconButton onClick={handleCloseDrawer}>
            <Close />
          </IconButton>
        </Box>
        <DrawerContent type={activeDrawer} patient={activePatient} />
      </Drawer>
    </Box>
  );
};

export default PatientManagementPage;
