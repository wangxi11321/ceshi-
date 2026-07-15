/// <reference types="vitest" />
import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  test: {
    // 测试环境
    environment: 'jsdom',
    // 全局导入测试API
    globals: true,
    // 测试文件匹配模式
    include: ['src/**/*.{test,spec}.{js,mjs,cjs,ts,mts,cts,jsx,tsx}'],
    // 排除目录
    exclude: ['node_modules', 'dist', '.idea', '.git', '.cache'],
    // 覆盖率配置
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html', 'lcov'],
      reportsDirectory: './coverage',
      // 覆盖率阈值
      thresholds: {
        lines: 80,
        functions: 80,
        branches: 80,
        statements: 80,
      },
      // 排除的文件
      exclude: [
        'node_modules/',
        'src/**/*.d.ts',
        'src/**/*.test.{ts,tsx}',
        'src/**/*.spec.{ts,tsx}',
        'src/main.tsx',
        'src/App.tsx',
        'src/**/index.ts',
        'src/design-system/**',
        'src/types/**',
      ],
    },
    // 设置文件
    setupFiles: ['./src/test/setup.ts'],
    // 模拟配置
    mockReset: true,
    restoreMocks: true,
    //  reporters
    reporters: ['verbose'],
    // 输出目录
    outputFile: './test-results/test-results.xml',
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
      '@components': path.resolve(__dirname, './src/components'),
      '@hooks': path.resolve(__dirname, './src/hooks'),
      '@services': path.resolve(__dirname, './src/services'),
      '@types': path.resolve(__dirname, './src/types'),
      '@utils': path.resolve(__dirname, './src/utils'),
      '@design-system': path.resolve(__dirname, './src/design-system'),
      '@pages': path.resolve(__dirname, './src/pages'),
      '@assets': path.resolve(__dirname, './src/assets'),
    },
  },
  // CSS 处理
  css: {
    modules: {
      classNameStrategy: 'non-scoped',
    },
  },
});
