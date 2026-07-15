/**
 * 智能诊断推荐列表组件 - 中央45%宽度
 * 功能：展示AI推荐的诊断列表，按置信度排序，支持采纳、忽略、修正操作
 */

import React, { useState } from 'react';
import {
  Paper,
  Typography,
  Box,
  Card,
  CardContent,
  Button,
  Chip,
  Collapse,
  Divider,
  Tooltip,
} from '@mui/material';
import {
  Psychology,
  ExpandMore,
  ExpandLess,
  CheckCircle,
  AddCircle,
  Edit,
  Cancel,
  LocalFireDepartment,
  Science,
  Image as ImageIcon,
  Lightbulb,
} from '@mui/icons-material';
import { motion, AnimatePresence } from 'framer-motion';
import ConfidenceRing from './ConfidenceRing';

// 类型定义直接内联在组件文件中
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

interface DiagnosisRecommendationListProps {
  recommendations: DiagnosisRecommendation[];
  highlightedEvidenceId?: string | null;
  onAccept: (id: string, type: 'primary' | 'secondary') => void;
  onReject: (id: string) => void;
  onEdit: (id: string) => void;
  getDiagnosesByEvidence?: (evidenceId: string) => string[];
}

/**
 * 获取依据类型对应的图标和颜色
 */
const getBasisTypeConfig = (type: string) => {
  const config: Record<string, { icon: React.ReactNode; color: string; label: string }> = {
    symptom: { icon: <LocalFireDepartment fontSize="small" />, color: '#ef4444', label: '症状' },
    indicator: { icon: <Science fontSize="small" />, color: '#dc2626', label: '检验' },
    imaging: { icon: <ImageIcon fontSize="small" />, color: '#ea580c', label: '影像' },
    logic: { icon: <Lightbulb fontSize="small" />, color: '#0891b2', label: '推理' },
  };
  return config[type] || config.logic;
};

/**
 * 智能诊断推荐列表组件
 */
const DiagnosisRecommendationList: React.FC<DiagnosisRecommendationListProps> = ({
  recommendations,
  highlightedEvidenceId,
  onAccept,
  onReject,
  onEdit,
  getDiagnosesByEvidence,
}) => {
  // 展开的卡片ID列表
  const [expandedIds, setExpandedIds] = useState<Set<string>>(new Set());

  /**
   * 切换卡片展开状态
   */
  const toggleExpand = (id: string) => {
    setExpandedIds((prev) => {
      const newSet = new Set(prev);
      if (newSet.has(id)) {
        newSet.delete(id);
      } else {
        newSet.add(id);
      }
      return newSet;
    });
  };

  /**
   * 检查诊断是否依赖当前高亮的证据
   */
  const isHighlightedByEvidence = (recommendation: DiagnosisRecommendation): boolean => {
    if (!highlightedEvidenceId || !getDiagnosesByEvidence) return false;
    const relatedDiagnoses = getDiagnosesByEvidence(highlightedEvidenceId);
    return relatedDiagnoses.includes(recommendation.id);
  };

  /**
   * 获取卡片边框颜色
   */
  const getCardBorderColor = (recommendation: DiagnosisRecommendation): string => {
    // 已采纳的主诊断
    if (recommendation.status === 'accepted' && recommendation.acceptedAs === 'primary') {
      return '#22c55e';
    }
    // 已采纳的次诊断
    if (recommendation.status === 'accepted' && recommendation.acceptedAs === 'secondary') {
      return '#3b82f6';
    }
    // 被高亮的诊断
    if (isHighlightedByEvidence(recommendation)) {
      return '#1976d2';
    }
    // 默认根据置信度
    if (recommendation.confidence >= 0.8) return '#22c55e';
    if (recommendation.confidence >= 0.5) return '#eab308';
    return '#ef4444';
  };

  /**
   * 渲染ICD编码展示
   */
  const renderICDCodes = (recommendation: DiagnosisRecommendation) => {
    const { icdInfo } = recommendation;
    return (
      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1, mt: 1 }}>
        <Tooltip title="临床版ICD编码" arrow>
          <Chip
            size="small"
            label={`临床: ${icdInfo.clinical}`}
            color="primary"
            variant="outlined"
            sx={{ fontSize: '0.75rem' }}
          />
        </Tooltip>
        <Tooltip title="医保版ICD编码" arrow>
          <Chip
            size="small"
            label={`医保: ${icdInfo.insurance}`}
            color="secondary"
            variant="outlined"
            sx={{ fontSize: '0.75rem' }}
          />
        </Tooltip>
        <Tooltip title="国标版ICD编码" arrow>
          <Chip
            size="small"
            label={`国标: ${icdInfo.national}`}
            color="info"
            variant="outlined"
            sx={{ fontSize: '0.75rem' }}
          />
        </Tooltip>
      </Box>
    );
  };

  /**
   * 渲染诊断依据
   */
  const renderBasisList = (basisList: DiagnosisBasis[]) => {
    return (
      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1 }}>
        {basisList.map((basis, index) => {
          const config = getBasisTypeConfig(basis.type);
          return (
            <Box
              key={index}
              sx={{
                display: 'flex',
                alignItems: 'flex-start',
                gap: 1,
                p: 1,
                backgroundColor: 'grey.50',
                borderRadius: 1,
              }}
            >
              <Box sx={{ color: config.color, mt: 0.2 }}>{config.icon}</Box>
              <Box sx={{ flex: 1 }}>
                <Typography variant="caption" color="text.secondary" fontWeight="medium">
                  {config.label}
                </Typography>
                <Typography variant="body2" color="text.primary">
                  {basis.description}
                </Typography>
              </Box>
            </Box>
          );
        })}
      </Box>
    );
  };

  /**
   * 渲染操作按钮
   */
  const renderActionButtons = (recommendation: DiagnosisRecommendation) => {
    if (recommendation.status === 'accepted') {
      return (
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <Chip
            size="small"
            icon={<CheckCircle fontSize="small" />}
            label={recommendation.acceptedAs === 'primary' ? '已采纳为主诊断' : '已采纳为次诊断'}
            color={recommendation.acceptedAs === 'primary' ? 'success' : 'info'}
            variant="filled"
          />
        </Box>
      );
    }

    if (recommendation.status === 'rejected') {
      return (
        <Chip
          size="small"
          icon={<Cancel fontSize="small" />}
          label="已忽略"
          color="default"
          variant="outlined"
        />
      );
    }

    return (
      <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap' }}>
        <Button
          size="small"
          variant="contained"
          color="success"
          startIcon={<CheckCircle />}
          onClick={() => onAccept(recommendation.id, 'primary')}
          sx={{ textTransform: 'none' }}
        >
          采纳为主诊断
        </Button>
        <Button
          size="small"
          variant="outlined"
          color="info"
          startIcon={<AddCircle />}
          onClick={() => onAccept(recommendation.id, 'secondary')}
          sx={{ textTransform: 'none' }}
        >
          采纳为次诊断
        </Button>
        <Button
          size="small"
          variant="outlined"
          color="warning"
          startIcon={<Edit />}
          onClick={() => onEdit(recommendation.id)}
          sx={{ textTransform: 'none' }}
        >
          手动修正
        </Button>
        <Button
          size="small"
          variant="outlined"
          color="error"
          startIcon={<Cancel />}
          onClick={() => onReject(recommendation.id)}
          sx={{ textTransform: 'none' }}
        >
          忽略
        </Button>
      </Box>
    );
  };

  // 按置信度排序（高到低）
  const sortedRecommendations = [...recommendations].sort((a, b) => b.confidence - a.confidence);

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
        <Psychology color="primary" />
        <Typography variant="subtitle1" fontWeight="bold">
          AI 智能诊断推荐
        </Typography>
        <Chip
          size="small"
          label={`${recommendations.filter((r) => r.status === 'pending').length} 个待确认`}
          color="primary"
          variant="outlined"
          sx={{ ml: 'auto' }}
        />
      </Box>

      {/* 推荐列表 - 可滚动 */}
      <Box sx={{ flex: 1, overflow: 'auto', p: 2 }}>
        <AnimatePresence>
          {sortedRecommendations.map((recommendation, index) => {
            const isExpanded = expandedIds.has(recommendation.id);
            const borderColor = getCardBorderColor(recommendation);
            const isHighlighted = isHighlightedByEvidence(recommendation);

            return (
              <motion.div
                key={recommendation.id}
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, x: -100 }}
                transition={{ duration: 0.3, delay: index * 0.05 }}
              >
                <Card
                  variant="outlined"
                  sx={{
                    mb: 2,
                    borderLeft: `4px solid ${borderColor}`,
                    borderColor: isHighlighted ? '#1976d2' : undefined,
                    boxShadow: isHighlighted ? '0 0 0 2px #1976d2, 0 4px 12px rgba(25, 118, 210, 0.15)' : undefined,
                    transition: 'all 0.2s ease',
                    '&:hover': {
                      boxShadow: '0 4px 12px rgba(0,0,0,0.1)',
                    },
                  }}
                >
                  <CardContent sx={{ pb: 1 }}>
                    {/* 卡片头部：诊断名称 + 置信度 */}
                    <Box sx={{ display: 'flex', alignItems: 'flex-start', gap: 2, mb: 1 }}>
                      <Box sx={{ flex: 1 }}>
                        <Typography variant="h6" fontWeight="bold" color="text.primary">
                          {recommendation.icdInfo.diagnosisName}
                        </Typography>
                        {renderICDCodes(recommendation)}
                      </Box>
                      <ConfidenceRing confidence={recommendation.confidence} size={56} />
                    </Box>

                    {/* 推理逻辑摘要 */}
                    <Typography
                      variant="body2"
                      color="text.secondary"
                      sx={{
                        mb: 2,
                        display: '-webkit-box',
                        WebkitLineClamp: isExpanded ? undefined : 2,
                        WebkitBoxOrient: 'vertical',
                        overflow: isExpanded ? 'visible' : 'hidden',
                      }}
                    >
                      <Lightbulb fontSize="small" sx={{ mr: 0.5, verticalAlign: 'middle', color: 'warning.main' }} />
                      {recommendation.reasoning}
                    </Typography>

                    {/* 操作按钮 */}
                    <Box sx={{ mb: 1 }}>{renderActionButtons(recommendation)}</Box>

                    {/* 展开/收起按钮 */}
                    <Button
                      size="small"
                      onClick={() => toggleExpand(recommendation.id)}
                      endIcon={isExpanded ? <ExpandLess /> : <ExpandMore />}
                      sx={{ textTransform: 'none', color: 'text.secondary' }}
                    >
                      {isExpanded ? '收起依据' : '查看AI判断依据'}
                    </Button>

                    {/* 展开的详细依据 */}
                    <Collapse in={isExpanded} timeout="auto" unmountOnExit>
                      <Divider sx={{ my: 2 }} />
                      <Typography variant="subtitle2" fontWeight="medium" sx={{ mb: 1 }}>
                        AI 判断依据
                      </Typography>
                      {renderBasisList(recommendation.basisList)}
                    </Collapse>
                  </CardContent>
                </Card>
              </motion.div>
            );
          })}
        </AnimatePresence>

        {sortedRecommendations.length === 0 && (
          <Box sx={{ textAlign: 'center', py: 8 }}>
            <Psychology sx={{ fontSize: 48, color: 'grey.300', mb: 2 }} />
            <Typography variant="body1" color="text.secondary">
              暂无AI诊断推荐
            </Typography>
            <Typography variant="caption" color="text.secondary">
              请等待AI分析完成或检查患者数据
            </Typography>
          </Box>
        )}
      </Box>
    </Paper>
  );
};

export default DiagnosisRecommendationList;
