/**
 * Vitest 测试环境设置
 * 配置测试库和全局模拟
 */

import '@testing-library/jest-dom';
import { vi } from 'vitest';

// 全局模拟
// ============================================

// 模拟 window.matchMedia
Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: vi.fn().mockImplementation((query: string) => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: vi.fn(), // 已弃用
    removeListener: vi.fn(), // 已弃用
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
    dispatchEvent: vi.fn(),
  })),
});

// 模拟 IntersectionObserver
class MockIntersectionObserver {
  observe = vi.fn();
  disconnect = vi.fn();
  unobserve = vi.fn();
}

Object.defineProperty(window, 'IntersectionObserver', {
  writable: true,
  value: MockIntersectionObserver,
});

// 模拟 ResizeObserver
class MockResizeObserver {
  observe = vi.fn();
  disconnect = vi.fn();
  unobserve = vi.fn();
}

Object.defineProperty(window, 'ResizeObserver', {
  writable: true,
  value: MockResizeObserver,
});

// 模拟 scrollTo
window.scrollTo = vi.fn();

// 模拟 localStorage
const localStorageMock = {
  getItem: vi.fn(),
  setItem: vi.fn(),
  removeItem: vi.fn(),
  clear: vi.fn(),
};

Object.defineProperty(window, 'localStorage', {
  value: localStorageMock,
});

// 模拟 sessionStorage
const sessionStorageMock = {
  getItem: vi.fn(),
  setItem: vi.fn(),
  removeItem: vi.fn(),
  clear: vi.fn(),
};

Object.defineProperty(window, 'sessionStorage', {
  value: sessionStorageMock,
});

// 清理函数
afterEach(() => {
  vi.clearAllMocks();
});

// 全局测试工具
// ============================================

/**
 * 等待指定时间
 */
export const wait = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms));

/**
 * 模拟 API 延迟
 */
export const mockApiDelay = () => wait(100);

// 测试数据工厂
// ============================================

/**
 * 创建模拟患者数据
 */
export const createMockPatient = (overrides = {}) => ({
  syxh: 'SYXH001',
  blh: 'BLH001',
  name: '张某某',
  gender: '男' as const,
  age: 65,
  idCard: '360102195901011234',
  admissionDate: '2024-01-10',
  dischargeDate: '2024-01-18',
  department: '心血管内科',
  doctor: '李主任医师',
  ...overrides,
});

/**
 * 创建模拟出院记录
 */
export const createMockDischargeRecord = (overrides = {}) => ({
  hospitalName: '江西省人民医院',
  basicInfo: {
    name: '张某某',
    gender: '男',
    age: 65,
    recordNumber: 'BLH001',
    admissionDate: '2024-01-10',
    dischargeDate: '2024-01-18',
    department: '心血管内科',
    doctor: '李主任医师',
  },
  admission: '患者因反复胸痛1个月，加重2天入院...',
  admissionDiagnosis: ['胸痛待查：急性冠脉综合征？', '高血压病3级（极高危）'],
  treatment: '入院后完善相关检查，给予抗血小板聚集...',
  dischargeDiagnosis: ['急性非ST段抬高型心肌梗死', '高血压病3级（极高危）'],
  dischargeOrders: ['继续规律服药', '定期复查'],
  doctor: '李主任医师',
  recordDate: '2024年1月18日',
  ...overrides,
});

/**
 * 创建模拟 API 响应
 */
export const createMockApiResponse = <T>(data: T, code = 200, message = 'success') => ({
  code,
  message,
  data,
  timestamp: Date.now(),
});

/**
 * 创建模拟分页响应
 */
export const createMockPageResult = <T>(list: T[], pageNum = 1, pageSize = 10, total = 0) => ({
  list,
  pageNum,
  pageSize,
  total: total || list.length,
  pages: Math.ceil((total || list.length) / pageSize),
  hasNextPage: pageNum < Math.ceil((total || list.length) / pageSize),
  hasPreviousPage: pageNum > 1,
  isFirstPage: pageNum === 1,
  isLastPage: pageNum >= Math.ceil((total || list.length) / pageSize),
});
