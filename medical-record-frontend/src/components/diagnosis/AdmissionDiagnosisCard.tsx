/**
 * 入院诊断展示组件
 */

import React from 'react';
import {
  Paper,
  Typography,
  Box,
  Chip,
  CircularProgress,
  Alert,
  Button,
  List,
  ListItem,
  ListItemIcon,
  ListItemText,
} from '@mui/material';
import {
  LocalHospital,
  Refresh,
  CheckCircle,
} from '@mui/icons-material';

interface AdmissionDiagnosisCardProps {
  diagnosisList: string[];
  loading: boolean;
  error: string | null;
  onRetry: () => void;
}

/**
 * 入院诊断卡片组件
 */
export const AdmissionDiagnosisCard: React.FC<AdmissionDiagnosisCardProps> = ({
  diagnosisList,
  loading,
  error,
  onRetry,
}) => {
  // 加载状态
  if (loading) {
    return (
      <Paper sx={{ p: 3, mb: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
          <LocalHospital sx={{ mr: 1, color: 'secondary.main' }} />
          <Typography variant="h6" fontWeight={600}>
            入院诊断
          </Typography>
        </Box>
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
          <CircularProgress />
        </Box>
      </Paper>
    );
  }

  // 错误状态
  if (error) {
    return (
      <Paper sx={{ p: 3, mb: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
          <LocalHospital sx={{ mr: 1, color: 'secondary.main' }} />
          <Typography variant="h6" fontWeight={600}>
            入院诊断
          </Typography>
        </Box>
        <Alert
          severity="error"
          action={
            <Button
              color="inherit"
              size="small"
              startIcon={<Refresh />}
              onClick={onRetry}
            >
              重试
            </Button>
          }
        >
          {error}
        </Alert>
      </Paper>
    );
  }

  // 无数据状态
  if (diagnosisList.length === 0) {
    return (
      <Paper sx={{ p: 3, mb: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
          <LocalHospital sx={{ mr: 1, color: 'secondary.main' }} />
          <Typography variant="h6" fontWeight={600}>
            入院诊断
          </Typography>
          <Chip label="无数据" size="small" sx={{ ml: 2 }} />
        </Box>
        <Alert severity="info">该患者暂无入院诊断记录</Alert>
      </Paper>
    );
  }

  // 正常显示状态
  return (
    <Paper sx={{ p: 3, mb: 3 }}>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
        <LocalHospital sx={{ mr: 1, color: 'secondary.main' }} />
        <Typography variant="h6" fontWeight={600}>
          入院诊断
        </Typography>
        <Chip
          label={`${diagnosisList.length} 项`}
          color="secondary"
          size="small"
          sx={{ ml: 2 }}
        />
      </Box>

      <List dense>
        {diagnosisList.map((diagnosis, index) => (
          <ListItem key={index} sx={{ py: 0.5 }}>
            <ListItemIcon sx={{ minWidth: 36 }}>
              <CheckCircle color="success" fontSize="small" />
            </ListItemIcon>
            <ListItemText
              primary={diagnosis}
              primaryTypographyProps={{
                variant: 'body1',
                sx: { fontWeight: 500 },
              }}
            />
          </ListItem>
        ))}
      </List>
    </Paper>
  );
};

export default AdmissionDiagnosisCard;
