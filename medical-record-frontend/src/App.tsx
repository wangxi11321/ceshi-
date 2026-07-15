/**
 * 医疗记录系统 - 主应用组件
 * 重构版：采用模块化架构和设计系统
 */

import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import { Box, Paper, Typography, Button, Divider } from '@mui/material';
import { CalendarToday, AccessTime, PersonAdd, Settings } from '@mui/icons-material';

import { theme as designTheme } from './design-system';
import Header from './components/layout/Header';
import Sidebar from './components/layout/Sidebar';
import RecordGenerationPage from './pages/RecordGeneration';
import AIDiagnosisPage from './pages/AIDiagnosisPage';
import PatientManagementPage from './pages/PatientManagementPage';
import LabConfigPage from './pages/SystemManagement/LabConfigPage';

// 创建 MUI 主题
const muiTheme = createTheme({
  palette: {
    primary: {
      main: designTheme.colors.primary[400],
      light: designTheme.colors.primary[300],
      dark: designTheme.colors.primary[600],
      contrastText: '#ffffff',
    },
    secondary: {
      main: designTheme.colors.secondary[500],
      light: designTheme.colors.secondary[400],
      dark: designTheme.colors.secondary[600],
    },
    background: {
      default: designTheme.colors.background.default,
      paper: designTheme.colors.background.paper,
    },
    text: {
      primary: designTheme.colors.text.primary,
      secondary: designTheme.colors.text.secondary,
    },
    error: {
      main: designTheme.colors.semantic.error,
    },
    warning: {
      main: designTheme.colors.semantic.warning,
    },
    success: {
      main: designTheme.colors.semantic.success,
    },
    info: {
      main: designTheme.colors.semantic.info,
    },
  },
  typography: {
    fontFamily: designTheme.typography.fontFamily.sans,
    h1: designTheme.typography.variants.h1,
    h2: designTheme.typography.variants.h2,
    h3: designTheme.typography.variants.h3,
    h4: designTheme.typography.variants.h4,
    h5: designTheme.typography.variants.h5,
    h6: designTheme.typography.variants.h6,
    body1: designTheme.typography.variants.body1,
    body2: designTheme.typography.variants.body2,
    button: designTheme.typography.variants.button,
    caption: designTheme.typography.variants.caption,
  },
  shape: {
    borderRadius: 8,
  },
  components: {
    MuiButton: {
      styleOverrides: {
        root: {
          textTransform: 'none',
          fontWeight: 600,
        },
      },
    },
    MuiPaper: {
      styleOverrides: {
        root: {
          boxShadow: designTheme.shadows.card,
          borderRadius: 12,
          border: '1px solid #E2E8F0',
        },
      },
    },
    MuiTextField: {
      styleOverrides: {
        root: {
          '& .MuiOutlinedInput-root': {
            borderRadius: 8,
          },
        },
      },
    },
  },
});

// 创建 QueryClient
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 2,
      refetchOnWindowFocus: false,
      staleTime: 5 * 60 * 1000, // 5分钟
    },
  },
});

// 右侧面板组件
const RightPanel: React.FC = () => {
  return (
    <Box
      sx={{
        width: 320,
        height: '100vh',
        position: 'fixed',
        right: 0,
        top: 0,
        backgroundColor: '#FFFFFF',
        borderLeft: '1px solid #E2E8F0',
        boxShadow: '0 1px 3px rgba(0,0,0,0.05)',
        display: 'flex',
        flexDirection: 'column',
        padding: '24px',
        gap: '24px',
      }}
    >
      <Typography variant="h6" sx={{ fontWeight: 600, color: '#1E293B' }}>
        快捷操作
      </Typography>
      
      <Paper sx={{ padding: '20px' }}>
        <Typography variant="subtitle2" sx={{ fontWeight: 600, color: '#1E293B', mb: 2 }}>
          今日日程
        </Typography>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: '12px', mb: '16px' }}>
          <CalendarToday sx={{ color: '#0EA5E9' }} />
          <Typography variant="body2" sx={{ color: '#475569' }}>
            今日门诊: 15 位患者
          </Typography>
        </Box>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
          <AccessTime sx={{ color: '#0EA5E9' }} />
          <Typography variant="body2" sx={{ color: '#475569' }}>
            剩余时间: 4 小时
          </Typography>
        </Box>
      </Paper>
      
      <Paper sx={{ padding: '20px' }}>
        <Typography variant="subtitle2" sx={{ fontWeight: 600, color: '#1E293B', mb: 2 }}>
          快速访问
        </Typography>
        <Button
          fullWidth
          variant="outlined"
          startIcon={<PersonAdd />}
          sx={{
            marginBottom: '12px',
            borderRadius: 8,
            borderColor: '#E2E8F0',
            color: '#475569',
            '&:hover': {
              borderColor: '#0EA5E9',
              color: '#0EA5E9',
            },
          }}
        >
          新增患者
        </Button>
        <Button
          fullWidth
          variant="outlined"
          startIcon={<Settings />}
          sx={{
            borderRadius: 8,
            borderColor: '#E2E8F0',
            color: '#475569',
            '&:hover': {
              borderColor: '#0EA5E9',
              color: '#0EA5E9',
            },
          }}
        >
          系统设置
        </Button>
      </Paper>
    </Box>
  );
};

/**
 * 主应用组件
 */
const App: React.FC = () => {
  return (
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={muiTheme}>
        <CssBaseline />
        <Router>
          <Box sx={{ minHeight: '100vh', backgroundColor: '#F5F7FA' }}>
            {/* 左侧导航栏 */}
            <Sidebar />
            
            {/* 顶部栏 */}
            <Header />
            
            {/* 右侧面板 - 暂时隐藏 */}
            {/* <RightPanel /> */}
            
            {/* 主内容区 */}
            <Box
              component="main"
              sx={{
                position: 'absolute',
                left: 200,
                right: 0,
                top: 64,
                padding: '24px',
                minHeight: 'calc(100vh - 64px)',
                backgroundColor: '#F5F7FA',
              }}
            >
              <Routes>
                <Route path="/patient/management" element={<PatientManagementPage />} />
                <Route path="/record/generation" element={<RecordGenerationPage />} />
                <Route path="/ai/diagnosis" element={<AIDiagnosisPage />} />
                <Route path="/system/lab-config" element={<LabConfigPage />} />
                <Route path="/" element={<Navigate to="/patient/management" replace />} />
                <Route path="*" element={<Navigate to="/patient/management" replace />} />
              </Routes>
            </Box>
          </Box>
        </Router>
      </ThemeProvider>
    </QueryClientProvider>
  );
};

export default App;
