/**
 * 证据溯源面板组件 - 左侧30%宽度
 * 功能：展示关键医疗证据，支持与右侧诊断推荐建立视觉关联
 */

import React from 'react';
import {
  Paper,
  Typography,
  Box,
  Chip,
  Card,
  CardContent,
  Divider,
  Tooltip,
  IconButton,
} from '@mui/material';
import {
  Search,
  LocalFireDepartment,
  Science,
  Image as ImageIcon,
  TrendingUp,
  TrendingDown,
} from '@mui/icons-material';

// 类型定义直接内联在组件文件中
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

interface EvidencePanelProps {
  evidence: MedicalEvidence;
  highlightedEvidenceId?: string | null;
  onEvidenceClick?: (evidenceId: string, evidenceType: 'symptom' | 'indicator' | 'imaging') => void;
}

/**
 * 获取症状严重程度对应的颜色
 */
const getSeverityColor = (severity: string) => {
  const colorMap: Record<string, { bg: string; text: string; border: string }> = {
    mild: { bg: '#e8f5e9', text: '#2e7d32', border: '#a5d6a7' },
    moderate: { bg: '#fff3e0', text: '#ef6c00', border: '#ffcc80' },
    severe: { bg: '#ffebee', text: '#c62828', border: '#ef9a9a' },
    critical: { bg: '#f3e5f5', text: '#7b1fa2', border: '#ce93d8' },
  };
  return colorMap[severity] || colorMap.mild;
};

/**
 * 证据溯源面板组件
 */
const EvidencePanel: React.FC<EvidencePanelProps> = ({
  evidence,
  highlightedEvidenceId,
  onEvidenceClick,
}) => {
  /**
   * 渲染症状标签云
   */
  const renderSymptomCloud = () => {
    if (!evidence.symptoms || evidence.symptoms.length === 0) {
      return (
        <Typography variant="body2" color="text.secondary" sx={{ py: 2, textAlign: 'center' }}>
          暂无提取的症状信息
        </Typography>
      );
    }

    return (
      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1, py: 1 }}>
        {evidence.symptoms.map((symptom: SymptomTag) => {
          const colors = getSeverityColor(symptom.severity);
          const isHighlighted = highlightedEvidenceId === symptom.id;

          return (
            <Tooltip
              key={symptom.id}
              title={`置信度: ${(symptom.confidence * 100).toFixed(0)}%`}
              arrow
            >
              <Chip
                label={symptom.name}
                size="small"
                onClick={() => onEvidenceClick?.(symptom.id, 'symptom')}
                sx={{
                  backgroundColor: colors.bg,
                  color: colors.text,
                  border: `1px solid ${isHighlighted ? '#1976d2' : colors.border}`,
                  boxShadow: isHighlighted ? '0 0 0 2px #1976d2' : 'none',
                  fontWeight: 500,
                  cursor: 'pointer',
                  transition: 'all 0.2s ease',
                  '&:hover': {
                    transform: 'translateY(-1px)',
                    boxShadow: '0 2px 4px rgba(0,0,0,0.1)',
                  },
                }}
              />
            </Tooltip>
          );
        })}
      </Box>
    );
  };

  /**
   * 渲染异常指标卡片
   */
  const renderAbnormalIndicators = () => {
    if (!evidence.abnormalIndicators || evidence.abnormalIndicators.length === 0) {
      return (
        <Typography variant="body2" color="text.secondary" sx={{ py: 2, textAlign: 'center' }}>
          暂无异常检验指标
        </Typography>
      );
    }

    return (
      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1.5, py: 1 }}>
        {evidence.abnormalIndicators.map((indicator: AbnormalIndicator) => {
          const isHighlighted = highlightedEvidenceId === indicator.id;
          const isHigh = indicator.direction === 'high';

          return (
            <Card
              key={indicator.id}
              variant="outlined"
              onClick={() => onEvidenceClick?.(indicator.id, 'indicator')}
              sx={{
                cursor: 'pointer',
                borderColor: isHighlighted ? '#1976d2' : undefined,
                boxShadow: isHighlighted ? '0 0 0 2px #1976d2' : 'none',
                transition: 'all 0.2s ease',
                '&:hover': {
                  borderColor: '#ef4444',
                  backgroundColor: '#fef2f2',
                },
              }}
            >
              <CardContent sx={{ py: 1.5, px: 2, '&:last-child': { pb: 1.5 } }}>
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <Box>
                    <Typography variant="subtitle2" fontWeight="medium">
                      {indicator.name}
                      <Typography component="span" variant="caption" color="text.secondary" sx={{ ml: 0.5 }}>
                        ({indicator.code})
                      </Typography>
                    </Typography>
                    <Typography variant="caption" color="text.secondary">
                      参考范围: {indicator.refMin ?? '-'} - {indicator.refMax ?? '-'} {indicator.unit}
                    </Typography>
                  </Box>
                  <Box sx={{ textAlign: 'right' }}>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5, color: '#dc2626' }}>
                      {isHigh ? <TrendingUp fontSize="small" /> : <TrendingDown fontSize="small" />}
                      <Typography variant="h6" fontWeight="bold" color="error">
                        {indicator.value}
                      </Typography>
                      <Typography variant="caption" color="error">
                        {indicator.unit}
                      </Typography>
                    </Box>
                    <Typography variant="caption" color="error" fontWeight="medium">
                      {isHigh ? '⬆️' : '⬇️'} 偏离 {indicator.deviation.toFixed(1)}x
                    </Typography>
                  </Box>
                </Box>
              </CardContent>
            </Card>
          );
        })}
      </Box>
    );
  };

  /**
   * 渲染影像结论摘要
   */
  const renderImagingConclusions = () => {
    if (!evidence.imagingConclusions || evidence.imagingConclusions.length === 0) {
      return (
        <Typography variant="body2" color="text.secondary" sx={{ py: 2, textAlign: 'center' }}>
          暂无影像检查结论
        </Typography>
      );
    }

    return (
      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1.5, py: 1 }}>
        {evidence.imagingConclusions.map((imaging: ImagingConclusion, index: number) => {
          const imagingId = `imaging-${index}`;
          const isHighlighted = highlightedEvidenceId === imagingId;

          return (
            <Card
              key={imagingId}
              variant="outlined"
              onClick={() => onEvidenceClick?.(imagingId, 'imaging')}
              sx={{
                cursor: 'pointer',
                borderColor: isHighlighted ? '#1976d2' : undefined,
                boxShadow: isHighlighted ? '0 0 0 2px #1976d2' : 'none',
                transition: 'all 0.2s ease',
                '&:hover': {
                  borderColor: '#ea580c',
                  backgroundColor: '#fff7ed',
                },
              }}
            >
              <CardContent sx={{ py: 1.5, px: 2, '&:last-child': { pb: 1.5 } }}>
                <Box sx={{ display: 'flex', alignItems: 'flex-start', gap: 1.5 }}>
                  <ImageIcon fontSize="small" color="warning" sx={{ mt: 0.3 }} />
                  <Box sx={{ flex: 1 }}>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 0.5 }}>
                      <Typography variant="subtitle2" fontWeight="medium">
                        {imaging.type}
                      </Typography>
                      <Chip size="small" label={imaging.bodyPart} color="warning" variant="outlined" sx={{ height: 20 }} />
                    </Box>
                    <Typography variant="body2" color="text.primary">
                      {imaging.conclusion}
                    </Typography>
                    <Typography variant="caption" color="text.secondary" sx={{ mt: 0.5, display: 'block' }}>
                      检查日期: {imaging.date}
                    </Typography>
                  </Box>
                </Box>
              </CardContent>
            </Card>
          );
        })}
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
        <Search color="primary" />
        <Typography variant="subtitle1" fontWeight="bold">
          关键医疗证据
        </Typography>
        <Tooltip title="点击证据项可高亮关联的诊断推荐">
          <IconButton size="small" sx={{ ml: 'auto' }}>
            <LocalFireDepartment fontSize="small" color="action" />
          </IconButton>
        </Tooltip>
      </Box>

      {/* 面板内容 - 可滚动 */}
      <Box sx={{ flex: 1, overflow: 'auto', p: 2 }}>
        {/* 症状标签云 */}
        <Box sx={{ mb: 3 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
            <LocalFireDepartment fontSize="small" color="error" />
            <Typography variant="subtitle2" fontWeight="medium" color="text.primary">
              症状标签
            </Typography>
          </Box>
          {renderSymptomCloud()}
        </Box>

        <Divider sx={{ my: 2 }} />

        {/* 异常检验指标 */}
        <Box sx={{ mb: 3 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
            <Science fontSize="small" color="error" />
            <Typography variant="subtitle2" fontWeight="medium" color="text.primary">
              异常检验指标
            </Typography>
          </Box>
          {renderAbnormalIndicators()}
        </Box>

        <Divider sx={{ my: 2 }} />

        {/* 影像结论摘要 */}
        <Box>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
            <ImageIcon fontSize="small" color="warning" />
            <Typography variant="subtitle2" fontWeight="medium" color="text.primary">
              影像结论摘要
            </Typography>
          </Box>
          {renderImagingConclusions()}
        </Box>
      </Box>

      {/* 底部提示 */}
      <Box
        sx={{
          px: 2,
          py: 1,
          backgroundColor: 'info.light',
          borderTop: '1px solid',
          borderColor: 'info.main',
        }}
      >
        <Typography variant="caption" color="info.dark">
          💡 点击任意证据项，可高亮显示依赖该证据的AI诊断推荐
        </Typography>
      </Box>
    </Paper>
  );
};

export default EvidencePanel;
