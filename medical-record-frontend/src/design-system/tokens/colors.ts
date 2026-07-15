/**
 * 医疗记录系统设计系统 - 色彩规范
 * 遵循医疗行业专业、严谨、可信赖的视觉风格
 */

export const colors = {
  // 主色调 - 天蓝色
  primary: {
    50: '#e0f2fe',
    100: '#bae6fd',
    200: '#7dd3fc',
    300: '#38bdf8',
    400: '#0ea5e9',
    500: '#0284c7',
    600: '#0369a1',
    700: '#075985',
    800: '#0c4a6e',
    900: '#082f49',
  },

  // 辅助色 - slate灰
  secondary: {
    50: '#f8fafc',
    100: '#f1f5f9',
    200: '#e2e8f0',
    300: '#cbd5e1',
    400: '#94a3b8',
    500: '#64748b',
    600: '#475569',
    700: '#334155',
    800: '#1e293b',
    900: '#0f172a',
  },

  // 功能色
  semantic: {
    success: '#10B981',
    warning: '#F97316',
    error: '#ef4444',
    info: '#0EA5E9',
  },

  // 中性色
  gray: {
    50: '#f9fafb',
    100: '#f3f4f6',
    200: '#e5e7eb',
    300: '#d1d5db',
    400: '#9ca3af',
    500: '#6b7280',
    600: '#4b5563',
    700: '#374151',
    800: '#1f2937',
    900: '#111827',
  },

  // 背景色
  background: {
    default: '#F5F7FA',
    paper: '#ffffff',
    elevated: '#ffffff',
  },

  // 文字色
  text: {
    primary: '#1E293B',
    secondary: '#475569',
    disabled: '#94A3B8',
    hint: '#64748B',
  },

  // 边框色
  border: {
    light: '#E2E8F0',
    default: '#E2E8F0',
    dark: '#94A3B8',
  },

  // 医疗专用色
  medical: {
    emergency: '#F97316',    // 急诊橙
    surgery: '#7c3aed',      // 手术紫
    pharmacy: '#10B981',     // 药房绿
    laboratory: '#0EA5E9',   // 检验青
    radiology: '#ea580c',    // 影像橙
  },
} as const;

export type Colors = typeof colors;
