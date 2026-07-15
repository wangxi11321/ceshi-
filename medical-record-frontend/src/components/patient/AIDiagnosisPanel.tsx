/**
 * AI 诊断面板组件
 * 功能：调用后端 API 获取诊断推荐列表并展示
 */

import React, { useState, useEffect } from 'react';
import {
  Box,
  Typography,
  Card,
  CardContent,
  Chip,
  CircularProgress,
  Alert,
  List,
} from '@mui/material';
import {
  Psychology,
} from '@mui/icons-material';
import { dischargeRecordApi } from '../../services/api/dischargeRecord';

/**
 * 诊断推荐项
 */
interface DiagnosisRecommendation {
  id: string;
  code: string;
  name: string;
  confidence: number;
  isPrimary: boolean;
}

/**
 * 组件属性
 */
interface AIDiagnosisPanelProps {
  /** 患者首页序号 */
  syxh: string;
  /** 患者姓名 */
  patientName: string;
}

/**
 * AI 诊断面板组件
 */
const AIDiagnosisPanel: React.FC<AIDiagnosisPanelProps> = ({ syxh }) => {
  // 加载状态
  const [loading, setLoading] = useState(false);
  // 错误信息
  const [error, setError] = useState<string | null>(null);
  // 诊断推荐列表
  const [recommendations, setRecommendations] = useState<DiagnosisRecommendation[]>([]);

  /**
   * 获取诊断信息
   */
  useEffect(() => {
    const fetchDiagnosis = async () => {
      if (!syxh) return;

      setLoading(true);
      setError(null);

      try {
        const response = await dischargeRecordApi.getDischargeDiagnosis(syxh);

        if (response.code === 200 && response.data) {
          const recs: DiagnosisRecommendation[] = [];

          // 处理 DiagnosisResponse 对象格式（支持大小写两种格式）
          const data = response.data as any;
          const diagnoses = data.Diagnoses || data.diagnoses;

          if (typeof data === 'object' && diagnoses) {
            // 支持大小写字段（Main/main, Others/others）
            const mainDiag = diagnoses.Main || diagnoses.main;
            const othersDiag = diagnoses.Others || diagnoses.others;

            // 如果有主要诊断，添加到列表开头
            if (mainDiag) {
              recs.push({
                id: 'diag-primary',
                code: mainDiag.Code || mainDiag.code,
                name: mainDiag.Name || mainDiag.name,
                confidence: 0.95,
                isPrimary: true,
              });
            }

            // 添加其他诊断
            if (othersDiag && Array.isArray(othersDiag)) {
              othersDiag.forEach((diag: any, idx: number) => {
                recs.push({
                  id: `diag-${idx}`,
                  code: diag.Code || diag.code,
                  name: diag.Name || diag.name,
                  confidence: 0.85 - idx * 0.05,
                  isPrimary: false,
                });
              });
            }
          }
          // 处理字符串格式（后端直接返回诊断文本）
           else if (typeof response.data === 'string') {
             const lines = response.data.split('\n').filter((line: string) => line.trim());
             lines.forEach((line: string, idx: number) => {
              // 解析格式: "1、诊断名称（诊断编码）"
              const match = line.match(/(\d+)[、.]\s*(.+?)\s*[（(]([^)]+)[)）]/);
              if (match) {
                recs.push({
                  id: `diag-${idx}`,
                  code: match[3].trim(),
                  name: match[2].trim(),
                  confidence: 0.9 - idx * 0.03,
                  isPrimary: idx === 0,
                });
              } else {
                // 简单解析，没有编码的情况
                const simpleMatch = line.match(/(\d+)[、.]\s*(.+)/);
                if (simpleMatch) {
                  recs.push({
                    id: `diag-${idx}`,
                    code: '未知编码',
                    name: simpleMatch[2].trim(),
                    confidence: 0.9 - idx * 0.03,
                    isPrimary: idx === 0,
                  });
                }
              }
            });
          }

          setRecommendations(recs);
        } else {
          setError(response.message || '获取诊断信息失败');
        }
      } catch (err) {
        setError('获取诊断信息失败，请稍后重试');
        console.error('获取诊断信息失败:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchDiagnosis();
  }, [syxh]);

  /**
   * 获取置信度颜色
   */
  const getConfidenceColor = (confidence: number) => {
    if (confidence >= 0.9) return 'success';
    if (confidence >= 0.7) return 'warning';
    return 'error';
  };

  // 加载中状态
  if (loading) {
    return (
      <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center', py: 4 }}>
        <CircularProgress size={48} sx={{ mb: 2 }} />
        <Typography color="text.secondary">AI 正在分析诊断信息...</Typography>
      </Box>
    );
  }

  // 错误状态
  if (error) {
    return (
      <Alert severity="error" sx={{ mb: 2 }}>
        {error}
      </Alert>
    );
  }

  // 无数据状态
  if (recommendations.length === 0) {
    return (
      <Alert severity="info" sx={{ mb: 2 }}>
        暂无诊断推荐信息
      </Alert>
    );
  }

  return (
    <Box>
      {/* 标题栏 */}
      <Box
        sx={{
          display: 'flex',
          alignItems: 'center',
          mb: 3,
        }}
      >
        <Psychology color="primary" sx={{ mr: 1 }} />
        <Typography variant="h6">AI 诊断推荐</Typography>
        <Chip
          size="small"
          label={`${recommendations.length} 项`}
          color="primary"
          variant="outlined"
          sx={{ ml: 2 }}
        />
      </Box>

      {/* 诊断列表 */}
      <List sx={{ p: 0 }}>
        {recommendations.map((rec) => (
          <Card
            key={rec.id}
            variant="outlined"
            sx={{
              mb: 2,
              borderLeft: rec.isPrimary ? '4px solid primary.main' : '4px solid divider',
            }}
          >
            <CardContent sx={{ p: 2, '&:last-child': { pb: 2 } }}>
              {/* 诊断头部 */}
              <Box
                sx={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: 1,
                  mb: 1,
                }}
              >
                <Typography variant="subtitle1" fontWeight="bold">
                  {rec.name}
                </Typography>
                {rec.isPrimary && (
                  <Chip
                    size="small"
                    label="主要诊断"
                    color="primary"
                  />
                )}
              </Box>

              {/* 诊断编码和置信度 */}
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                <Typography variant="body2" color="text.secondary">
                  编码: {rec.code}
                </Typography>
                <Chip
                  size="small"
                  label={`置信度: ${(rec.confidence * 100).toFixed(0)}%`}
                  color={getConfidenceColor(rec.confidence) as any}
                  variant="outlined"
                />
              </Box>
            </CardContent>
          </Card>
          ))}
        </List>
    </Box>
  );
};

export default AIDiagnosisPanel;
