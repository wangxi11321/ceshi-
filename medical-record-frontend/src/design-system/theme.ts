/**
 * 医疗记录系统主题配置
 * 整合所有设计规范，创建统一的Theme对象
 */

import { colors, typography, spacing, borderRadius, shadows, transitions, breakpoints, zIndex } from './tokens';

// 创建完整的主题对象
export const theme = {
  // 色彩系统
  colors,

  // 排版系统
  typography,

  // 间距系统
  spacing,

  // 圆角
  borderRadius,

  // 阴影
  shadows,

  // 过渡动画
  transitions,

  // 响应式断点
  breakpoints,

  // z-index层级
  zIndex,

  // MUI主题覆盖
  mui: {
    palette: {
      primary: {
        main: colors.primary[400],
        light: colors.primary[300],
        dark: colors.primary[600],
        contrastText: '#ffffff',
      },
      secondary: {
        main: colors.secondary[500],
        light: colors.secondary[400],
        dark: colors.secondary[600],
        contrastText: '#ffffff',
      },
      error: {
        main: colors.semantic.error,
        light: '#fca5a5',
        dark: '#dc2626',
      },
      warning: {
        main: colors.semantic.warning,
        light: '#fcd34d',
        dark: '#d97706',
      },
      info: {
        main: colors.semantic.info,
        light: '#93c5fd',
        dark: '#2563eb',
      },
      success: {
        main: colors.semantic.success,
        light: '#86efac',
        dark: '#16a34a',
      },
      background: {
        default: colors.background.default,
        paper: colors.background.paper,
      },
      text: {
        primary: colors.text.primary,
        secondary: colors.text.secondary,
        disabled: colors.text.disabled,
      },
      divider: colors.border.light,
    },
    typography: {
      fontFamily: typography.fontFamily.sans,
      h1: typography.variants.h1,
      h2: typography.variants.h2,
      h3: typography.variants.h3,
      h4: typography.variants.h4,
      h5: typography.variants.h5,
      h6: typography.variants.h6,
      body1: typography.variants.body1,
      body2: typography.variants.body2,
      caption: typography.variants.caption,
      button: typography.variants.button,
      overline: typography.variants.overline,
    },
    shape: {
      borderRadius: 8,
    },
    shadows: [
      'none',
      shadows.sm,
      shadows.DEFAULT,
      shadows.md,
      shadows.lg,
      shadows.xl,
      shadows['2xl'],
      // MUI需要25个阴影值
      ...Array(18).fill(shadows['2xl']),
    ],
  },
} as const;

// 主题类型
export type Theme = typeof theme;

// 便捷访问方法
export const getTheme = () => theme;

// CSS变量生成器
export const generateCSSVariables = () => {
  const vars: Record<string, string> = {};

  // 生成颜色变量
  Object.entries(colors.primary).forEach(([key, value]) => {
    vars[`--color-primary-${key}`] = value;
  });

  Object.entries(colors.secondary).forEach(([key, value]) => {
    vars[`--color-secondary-${key}`] = value;
  });

  Object.entries(colors.gray).forEach(([key, value]) => {
    vars[`--color-gray-${key}`] = value;
  });

  // 语义化颜色
  vars['--color-success'] = colors.semantic.success;
  vars['--color-warning'] = colors.semantic.warning;
  vars['--color-error'] = colors.semantic.error;
  vars['--color-info'] = colors.semantic.info;

  // 背景色
  vars['--color-background-default'] = colors.background.default;
  vars['--color-background-paper'] = colors.background.paper;

  // 文字色
  vars['--color-text-primary'] = colors.text.primary;
  vars['--color-text-secondary'] = colors.text.secondary;

  return vars;
};
