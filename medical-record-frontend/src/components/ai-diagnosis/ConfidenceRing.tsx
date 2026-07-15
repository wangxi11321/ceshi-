/**
 * 置信度环形图组件
 * 功能：可视化展示AI诊断推荐的置信度，使用交通灯色系
 */

import React from 'react';
import { Box, Typography, Tooltip } from '@mui/material';

interface ConfidenceRingProps {
  /** 置信度值 (0-1) */
  confidence: number;
  /** 尺寸 */
  size?: number;
  /** 是否显示百分比文字 */
  showText?: boolean;
}

/**
 * 根据置信度获取颜色配置
 * 使用降低饱和度的交通灯色系，避免引起过度焦虑
 */
const getConfidenceColor = (confidence: number): { main: string; light: string; level: string } => {
  if (confidence >= 0.8) {
    // 高置信度 - 绿色系（降低饱和度）
    return { main: '#22c55e', light: '#86efac', level: 'high' };
  } else if (confidence >= 0.5) {
    // 中等置信度 - 黄色系（降低饱和度）
    return { main: '#eab308', light: '#fde047', level: 'medium' };
  } else {
    // 低置信度 - 红色系（降低饱和度）
    return { main: '#ef4444', light: '#fca5a5', level: 'low' };
  }
};

/**
 * 获取置信度等级中文描述
 */
const getConfidenceLabel = (confidence: number): string => {
  if (confidence >= 0.8) return '高置信度';
  if (confidence >= 0.5) return '中等置信度';
  return '需进一步确认';
};

/**
 * 置信度环形图组件
 */
const ConfidenceRing: React.FC<ConfidenceRingProps> = ({
  confidence,
  size = 56,
  showText = true,
}) => {
  const colors = getConfidenceColor(confidence);
  const percentage = Math.round(confidence * 100);
  
  // 计算圆环参数
  const strokeWidth = 4;
  const radius = (size - strokeWidth) / 2;
  const circumference = 2 * Math.PI * radius;
  const strokeDashoffset = circumference - (confidence * circumference);
  
  return (
    <Tooltip 
      title={`${getConfidenceLabel(confidence)} (${percentage}%)`}
      arrow
      placement="top"
    >
      <Box
        sx={{
          position: 'relative',
          width: size,
          height: size,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
        }}
      >
        {/* 背景圆环 */}
        <svg
          width={size}
          height={size}
          style={{
            position: 'absolute',
            transform: 'rotate(-90deg)',
          }}
        >
          {/* 底色圆环 */}
          <circle
            cx={size / 2}
            cy={size / 2}
            r={radius}
            fill="none"
            stroke={colors.light}
            strokeWidth={strokeWidth}
            opacity={0.3}
          />
          {/* 进度圆环 */}
          <circle
            cx={size / 2}
            cy={size / 2}
            r={radius}
            fill="none"
            stroke={colors.main}
            strokeWidth={strokeWidth}
            strokeLinecap="round"
            strokeDasharray={circumference}
            strokeDashoffset={strokeDashoffset}
            style={{
              transition: 'stroke-dashoffset 0.5s ease-in-out',
            }}
          />
        </svg>
        
        {/* 中心文字 */}
        {showText && (
          <Box
            sx={{
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            <Typography
              variant="caption"
              fontWeight="bold"
              sx={{
                color: colors.main,
                fontSize: '0.75rem',
                lineHeight: 1,
              }}
            >
              {percentage}%
            </Typography>
          </Box>
        )}
      </Box>
    </Tooltip>
  );
};

export default ConfidenceRing;
