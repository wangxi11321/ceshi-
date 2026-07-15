/**
 * 上报预览与编码清单组件 - 右侧25%宽度
 * 功能：展示已采纳的诊断编码，支持复制、导出、发送至病案系统
 */

import React from 'react';
import {
  Paper,
  Typography,
  Box,
  Card,
  CardContent,
  Button,
  Chip,
  Divider,
  List,
  ListItem,
  ListItemText,
  Alert,
} from '@mui/material';
import {
  Assignment,
  ContentCopy,
  Download,
  Send,
  CheckCircle,
  LocalHospital,
} from '@mui/icons-material';
import { motion, AnimatePresence } from 'framer-motion';

// 类型定义直接内联在组件文件中
interface ICDCodeInfo {
  clinical: string;
  insurance: string;
  national: string;
  diagnosisName: string;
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

interface ReportingPreviewProps {
  preview: ReportingPreviewData;
  onCopyCodes: () => void;
  onExport: () => void;
  onSendToSystem: () => void;
}

/**
 * 上报预览与编码清单组件
 */
const ReportingPreview: React.FC<ReportingPreviewProps> = ({
  preview,
  onCopyCodes,
  onExport,
  onSendToSystem,
}) => {
  // 计算已选诊断数量
  const totalDiagnoses = (preview.primaryDiagnosis ? 1 : 0) + preview.secondaryDiagnoses.length;

  /**
   * 渲染主要诊断
   */
  const renderPrimaryDiagnosis = () => {
    if (!preview.primaryDiagnosis) {
      return (
        <Alert severity="info" sx={{ mb: 2 }}>
          <Typography variant="body2">尚未设置主要诊断</Typography>
        </Alert>
      );
    }

    const { icdInfo } = preview.primaryDiagnosis;

    return (
      <motion.div
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ duration: 0.3 }}
      >
        <Card
          variant="outlined"
          sx={{
            mb: 2,
            borderLeft: '4px solid #22c55e',
            backgroundColor: '#f0fdf4',
          }}
        >
          <CardContent sx={{ py: 1.5, '&:last-child': { pb: 1.5 } }}>
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
              <CheckCircle color="success" fontSize="small" />
              <Typography variant="subtitle2" fontWeight="bold" color="success.main">
                主要诊断
              </Typography>
            </Box>
            <Typography variant="body1" fontWeight="medium" color="text.primary">
              {icdInfo.diagnosisName}
            </Typography>
            <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5, mt: 1 }}>
              <Chip size="small" label={`临床: ${icdInfo.clinical}`} color="success" variant="outlined" sx={{ height: 20, fontSize: '0.7rem' }} />
              <Chip size="small" label={`医保: ${icdInfo.insurance}`} color="success" variant="outlined" sx={{ height: 20, fontSize: '0.7rem' }} />
            </Box>
          </CardContent>
        </Card>
      </motion.div>
    );
  };

  /**
   * 渲染其他诊断列表
   */
  const renderSecondaryDiagnoses = () => {
    if (preview.secondaryDiagnoses.length === 0) {
      return (
        <Alert severity="info" sx={{ mb: 2 }}>
          <Typography variant="body2">暂无其他诊断</Typography>
        </Alert>
      );
    }

    return (
      <List dense sx={{ py: 0 }}>
        <AnimatePresence>
          {preview.secondaryDiagnoses.map((diagnosis, index) => (
            <motion.div
              key={diagnosis.recommendationId}
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -20 }}
              transition={{ duration: 0.3, delay: index * 0.05 }}
            >
              <ListItem
                sx={{
                  px: 1.5,
                  py: 1,
                  mb: 1,
                  backgroundColor: '#eff6ff',
                  borderRadius: 1,
                  borderLeft: '3px solid #3b82f6',
                }}
              >
                <ListItemText
                  primary={
                    <Typography variant="body2" fontWeight="medium">
                      {diagnosis.icdInfo.diagnosisName}
                    </Typography>
                  }
                  secondary={
                    <Box sx={{ display: 'flex', gap: 0.5, mt: 0.5 }}>
                      <Typography variant="caption" color="text.secondary">
                        {diagnosis.icdInfo.clinical}
                      </Typography>
                    </Box>
                  }
                />
              </ListItem>
            </motion.div>
          ))}
        </AnimatePresence>
      </List>
    );
  };

  /**
   * 渲染手术/操作预留区域
   */
  const renderProcedures = () => {
    return (
      <Alert severity="info" icon={<LocalHospital />} sx={{ mb: 2 }}>
        <Typography variant="body2">手术/操作编码（功能预留）</Typography>
      </Alert>
    );
  };

  /**
   * 渲染空状态
   */
  const renderEmptyState = () => {
    return (
      <Box
        sx={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          py: 6,
          textAlign: 'center',
        }}
      >
        <Assignment sx={{ fontSize: 48, color: 'grey.300', mb: 2 }} />
        <Typography variant="h6" color="text.secondary" gutterBottom>
          病案首页编码预览
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          请从中间列表采纳诊断
        </Typography>
        <Alert severity="info" sx={{ width: '100%' }}>
          <Typography variant="body2">
            点击诊断卡片上的"采纳为主诊断"或"采纳为次诊断"按钮，诊断将自动添加到此预览区
          </Typography>
        </Alert>
      </Box>
    );
  };

  /**
   * 渲染统计信息
   */
  const renderStatistics = () => {
    return (
      <Box
        sx={{
          display: 'flex',
          gap: 2,
          mb: 2,
          p: 1.5,
          backgroundColor: 'grey.50',
          borderRadius: 1,
        }}
      >
        <Box sx={{ textAlign: 'center', flex: 1 }}>
          <Typography variant="h6" fontWeight="bold" color="primary.main">
            {totalDiagnoses}
          </Typography>
          <Typography variant="caption" color="text.secondary">
            已选诊断
          </Typography>
        </Box>
        <Divider orientation="vertical" flexItem />
        <Box sx={{ textAlign: 'center', flex: 1 }}>
          <Typography variant="h6" fontWeight="bold" color="success.main">
            {preview.primaryDiagnosis ? 1 : 0}
          </Typography>
          <Typography variant="caption" color="text.secondary">
            主要诊断
          </Typography>
        </Box>
        <Divider orientation="vertical" flexItem />
        <Box sx={{ textAlign: 'center', flex: 1 }}>
          <Typography variant="h6" fontWeight="bold" color="info.main">
            {preview.secondaryDiagnoses.length}
          </Typography>
          <Typography variant="caption" color="text.secondary">
            其他诊断
          </Typography>
        </Box>
      </Box>
    );
  };

  /**
   * 渲染操作按钮
   */
  const renderActionButtons = () => {
    const hasDiagnoses = totalDiagnoses > 0;

    return (
      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1 }}>
        <Button
          fullWidth
          variant="outlined"
          startIcon={<ContentCopy />}
          onClick={onCopyCodes}
          disabled={!hasDiagnoses}
          sx={{ textTransform: 'none' }}
        >
          复制编码列表
        </Button>
        <Button
          fullWidth
          variant="outlined"
          startIcon={<Download />}
          onClick={onExport}
          disabled={!hasDiagnoses}
          sx={{ textTransform: 'none' }}
        >
          导出上报文件
        </Button>
        <Button
          fullWidth
          variant="contained"
          color="primary"
          startIcon={<Send />}
          onClick={onSendToSystem}
          disabled={!hasDiagnoses}
          sx={{ textTransform: 'none' }}
        >
          发送至病案系统
        </Button>
      </Box>
    );
  };

  return (
    <Paper
      elevation={1}
      sx={{
        height: '100%',
        display: 'flex',
        flexDirection: 'column',
        overflow: 'hidden',
      }}
    >
      {/* 面板标题 */}
      <Box
        sx={{
          px: 2,
          py: 1.5,
          backgroundColor: 'grey.50',
          borderBottom: '1px solid',
          borderColor: 'divider',
          display: 'flex',
          alignItems: 'center',
          gap: 1,
        }}
      >
        <Assignment color="primary" />
        <Typography variant="subtitle1" fontWeight="bold">
          病案首页编码预览
        </Typography>
        {totalDiagnoses > 0 && (
          <Chip
            size="small"
            label={`${totalDiagnoses} 个`}
            color="primary"
            variant="outlined"
            sx={{ ml: 'auto' }}
          />
        )}
      </Box>

      {/* 面板内容 - 可滚动 */}
      <Box sx={{ flex: 1, overflow: 'auto', p: 2 }}>
        {totalDiagnoses === 0 ? (
          renderEmptyState()
        ) : (
          <>
            {/* 统计信息 */}
            {renderStatistics()}

            {/* 主要诊断 */}
            <Box sx={{ mb: 2 }}>
              <Typography variant="subtitle2" fontWeight="medium" color="text.primary" sx={{ mb: 1 }}>
                主要诊断
              </Typography>
              {renderPrimaryDiagnosis()}
            </Box>

            <Divider sx={{ my: 2 }} />

            {/* 其他诊断 */}
            <Box sx={{ mb: 2 }}>
              <Typography variant="subtitle2" fontWeight="medium" color="text.primary" sx={{ mb: 1 }}>
                其他诊断 ({preview.secondaryDiagnoses.length})
              </Typography>
              {renderSecondaryDiagnoses()}
            </Box>

            <Divider sx={{ my: 2 }} />

            {/* 手术/操作 */}
            <Box sx={{ mb: 2 }}>
              <Typography variant="subtitle2" fontWeight="medium" color="text.primary" sx={{ mb: 1 }}>
                手术/操作
              </Typography>
              {renderProcedures()}
            </Box>
          </>
        )}
      </Box>

      {/* 底部操作按钮 */}
      {totalDiagnoses > 0 && (
        <Box
          sx={{
            p: 2,
            borderTop: '1px solid',
            borderColor: 'divider',
            backgroundColor: 'grey.50',
          }}
        >
          {renderActionButtons()}
        </Box>
      )}
    </Paper>
  );
};

export default ReportingPreview;
