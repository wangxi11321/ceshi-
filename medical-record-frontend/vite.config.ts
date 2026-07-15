import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],

  // 路径别名配置
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
      '@components': path.resolve(__dirname, './src/components'),
      '@hooks': path.resolve(__dirname, './src/hooks'),
      '@services': path.resolve(__dirname, './src/services'),
      '@app-types': path.resolve(__dirname, './src/types'),
      '@utils': path.resolve(__dirname, './src/utils'),
      '@design-system': path.resolve(__dirname, './src/design-system'),
      '@pages': path.resolve(__dirname, './src/pages'),
      '@assets': path.resolve(__dirname, './src/assets'),
    },
  },

  // 开发服务器配置
  server: {
    port: 5173,
    host: true,
    proxy: {
      '^/api/.*': {
        target: 'http://localhost:9210',
        changeOrigin: true,
        secure: false,
      },
    },
    // 热更新配置
    hmr: {
      overlay: true,
    },
  },

  // 构建配置
  build: {
    outDir: 'dist',
    sourcemap: true,
  },

  // 优化依赖预构建
  optimizeDeps: {
    include: [
      'react',
      'react-dom',
      '@mui/material',
      '@mui/icons-material',
      '@emotion/react',
      '@emotion/styled',
      'axios',
      'dayjs',
      '@tanstack/react-query',
    ],
  },

  // CSS 配置
  css: {
    devSourcemap: true,
  },

  // 预览配置
  preview: {
    port: 4173,
    host: true,
  },
})
