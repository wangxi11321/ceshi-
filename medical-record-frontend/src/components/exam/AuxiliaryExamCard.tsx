/**
 * 辅助检查结果展示组件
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
  Grid,
  Divider,
} from '@mui/material';
import {
  Science,
  Refresh,
  Error as ErrorIcon,
} from '@mui/icons-material';

interface AuxiliaryExamItem {
  name: string;
  result: string;
}

interface AuxiliaryExamCardProps {
  exams: AuxiliaryExamItem[];
  loading: boolean;
  error: string | null;
  onRetry: () => void;
}

/**
 * 辅助检查结果卡片组件
 */
export const AuxiliaryExamCard: React.FC<AuxiliaryExamCardProps> = ({
  exams,
  loading,
  error,
  onRetry,
}) => {
  // 加载状态
  if (loading) {
    return (
      <Paper sx={{ p: 3, mb: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
          <Science sx={{ mr: 1, color: 'primary.main' }} />
          <Typography variant="h6" fontWeight={600}>
            辅助检查结果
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
          <Science sx={{ mr: 1, color: 'primary.main' }} />
          <Typography variant="h6" fontWeight={600}>
            辅助检查结果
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
  if (exams.length === 0) {
    return (
      <Paper sx={{ p: 3, mb: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
          <Science sx={{ mr: 1, color: 'primary.main' }} />
          <Typography variant="h6" fontWeight={600}>
            辅助检查结果
          </Typography>
          <Chip label="无数据" size="small" sx={{ ml: 2 }} />
        </Box>
        <Alert severity="info">该患者暂无辅助检查记录</Alert>
      </Paper>
    );
  }

  // 正常显示状态
  return (
    <Paper sx={{ p: 3, mb: 3 }}>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
        <Science sx={{ mr: 1, color: 'primary.main' }} />
        <Typography variant="h6" fontWeight={600}>
          辅助检查结果
        </Typography>
        <Chip
          label={`${exams.length} 项`}
          color="primary"
          size="small"
          sx={{ ml: 2 }}
        />
      </Box>

      <Grid container spacing={3}>
        {exams.map((exam, index) => (
          <Grid item xs={12} md={6} key={index}>
            <Paper
              variant="outlined"
              sx={{
                p: 2,
                height: '100%',
                '&:hover': {
                  boxShadow: 1,
                },
              }}
            >
              <Typography
                variant="subtitle2"
                color="primary"
                fontWeight={600}
                gutterBottom
              >
                {exam.name}
              </Typography>
              <Divider sx={{ my: 1 }} />
              <Typography
                variant="body2"
                sx={{
                  whiteSpace: 'pre-wrap',
                  color: 'text.secondary',
                }}
              >
                {exam.result}
              </Typography>
            </Paper>
          </Grid>
        ))}
      </Grid>
    </Paper>
  );
};

export default AuxiliaryExamCard;
