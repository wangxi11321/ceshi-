/**
 * API 客户端配置
 * 统一的 axios 实例和拦截器配置
 */

import axios from 'axios';
import type { AxiosInstance, AxiosError, AxiosRequestConfig } from 'axios';
import type { ApiResponse } from '../../types';

// API 基础配置
// 使用相对路径，让 Vite 代理处理请求转发
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';
const API_TIMEOUT = 30000;

/**
 * 创建 axios 实例
 */
const createApiClient = (): AxiosInstance => {
  const client = axios.create({
    baseURL: API_BASE_URL,
    timeout: API_TIMEOUT,
    headers: {
      'Content-Type': 'application/json',
    },
  });

  // 请求拦截器
  client.interceptors.request.use(
    (config) => {
      // 添加请求时间戳
      (config as any).metadata = { startTime: Date.now() };

      // 添加认证令牌（如果有）
      const token = localStorage.getItem('auth_token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }

      // 开发环境日志
      if (import.meta.env.DEV) {
        console.log(`[API Request] ${config.method?.toUpperCase()} ${config.url}`, config.params || config.data);
      }

      return config;
    },
    (error) => {
      console.error('[API Request Error]', error);
      return Promise.reject(error);
    }
  );

  // 响应拦截器
  client.interceptors.response.use(
    (response) => {
      // 计算请求耗时
      const duration = Date.now() - ((response.config as any).metadata?.startTime || 0);
      
      if (import.meta.env.DEV) {
        console.log(`[API Response] ${response.status} ${response.config.url} (${duration}ms)`, response.data);
      }
      
      return response;
    },
    (error: AxiosError<ApiResponse>) => {
      return handleApiError(error);
    }
  );

  return client;
};

/**
 * 统一错误处理
 */
const handleApiError = (error: AxiosError<ApiResponse>): Promise<never> => {
  if (error.response) {
    // 服务器返回错误响应
    const { status, data } = error.response;
    
    switch (status) {
      case 401:
        // 未授权，清除令牌并重定向
        localStorage.removeItem('auth_token');
        window.location.href = '/login';
        break;
      case 403:
        console.error('权限不足');
        break;
      case 404:
        console.error('资源不存在');
        break;
      case 500:
        console.error('服务器内部错误');
        break;
      default:
        console.error(`请求失败: ${status}`);
    }
    
    return Promise.reject({
      code: data?.code || status,
      message: data?.message || '请求失败',
      data: data?.data,
    });
  } else if (error.request) {
    // 请求发出但没有收到响应
    console.error('网络错误，请检查网络连接');
    return Promise.reject({
      code: 'NETWORK_ERROR',
      message: '网络错误，请检查网络连接',
    });
  } else {
    // 请求配置错误
    console.error('请求配置错误:', error.message);
    return Promise.reject({
      code: 'CONFIG_ERROR',
      message: error.message,
    });
  }
};

// 导出 API 客户端实例
export const apiClient = createApiClient();

/**
 * 通用请求方法
 */
export const apiRequest = {
  get: <T>(url: string, config?: AxiosRequestConfig) =>
    apiClient.get<ApiResponse<T>>(url, config).then((res) => res.data),
    
  post: <T>(url: string, data?: unknown, config?: AxiosRequestConfig) =>
    apiClient.post<ApiResponse<T>>(url, data, config).then((res) => res.data),
    
  put: <T>(url: string, data?: unknown, config?: AxiosRequestConfig) =>
    apiClient.put<ApiResponse<T>>(url, data, config).then((res) => res.data),
    
  patch: <T>(url: string, data?: unknown, config?: AxiosRequestConfig) =>
    apiClient.patch<ApiResponse<T>>(url, data, config).then((res) => res.data),
    
  delete: <T>(url: string, config?: AxiosRequestConfig) =>
    apiClient.delete<ApiResponse<T>>(url, config).then((res) => res.data),
};

export default apiClient;
