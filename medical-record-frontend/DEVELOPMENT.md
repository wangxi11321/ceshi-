# 医疗记录前端开发工作流指南

## 项目概述

本项目采用现代化的前端技术栈，包含完整的开发工具链：ESLint、Prettier、Vitest 测试框架和 Storybook 组件文档。

## 技术栈

- **框架**: React 18 + TypeScript
- **构建工具**: Vite
- **UI库**: Material-UI (MUI)
- **状态管理**: Zustand + React Query
- **测试**: Vitest + React Testing Library
- **文档**: Storybook

## 开发脚本

### 开发服务器
```bash
npm run dev          # 启动开发服务器
```

### 代码规范
```bash
npm run lint         # 运行 ESLint 检查
npm run lint:fix     # 自动修复 ESLint 问题
npm run format       # 格式化代码
npm run format:check # 检查代码格式
npm run typecheck    # TypeScript 类型检查
```

### 测试
```bash
npm run test         # 运行所有测试
npm run test:watch   # 监视模式运行测试
npm run test:coverage # 生成覆盖率报告
npm run test:ui      # 打开 Vitest UI
```

### Storybook
```bash
npm run storybook          # 启动 Storybook 开发服务器
npm run storybook:build    # 构建 Storybook
npm run storybook:serve    # 预览构建的 Storybook
```

### 构建
```bash
npm run build        # 生产构建
npm run preview      # 预览生产构建
```

## ESLint 配置

### 规则说明

项目使用以下 ESLint 配置：

- **基础规则**: `eslint:recommended`
- **TypeScript**: `@typescript-eslint/recommended`
- **React**: `plugin:react/recommended`
- **React Hooks**: `plugin:react-hooks/recommended`
- **Prettier**: `plugin:prettier/recommended`

### 重要规则

1. **类型导入**: 必须使用 `import type` 导入类型
   ```typescript
   // ✅ 正确
   import type { Patient } from '@/types';
   
   // ❌ 错误
   import { Patient } from '@/types';
   ```

2. **any 类型**: 尽量避免使用 `any`，使用更具体的类型
   ```typescript
   // ✅ 正确
   const handleError = (error: Error) => { ... }
   
   // ❌ 错误
   const handleError = (error: any) => { ... }
   ```

3. **未使用变量**: 未使用的变量会报错，使用下划线前缀忽略
   ```typescript
   // ✅ 正确
   const [_, setValue] = useState('');
   
   // ❌ 错误
   const [unused, setValue] = useState('');
   ```

## Prettier 配置

### 代码风格

- **缩进**: 2 个空格
- **引号**: 单引号
- **分号**: 使用分号
- **行宽**: 100 字符
- **尾随逗号**: ES5 风格

### 忽略文件

`.prettierignore` 中配置的文件不会被格式化：
- `node_modules/`
- `dist/`
- `package-lock.json`

## 测试指南

### 测试文件位置

测试文件应与被测试文件放在同一目录：
```
src/
├── hooks/
│   ├── usePatient.ts
│   └── usePatient.test.ts      # 测试文件
└── components/
    └── Button/
        ├── Button.tsx
        └── Button.test.tsx     # 测试文件
```

### 测试命名规范

```typescript
// 测试套件
describe('usePatient Hook', () => {
  // 测试场景
  describe('searchPatient', () => {
    // 具体测试用例
    it('搜索成功时应该更新患者数据', () => {
      // 测试代码
    });
  });
});
```

### Mock 数据

使用 `src/test/setup.ts` 中提供的工厂函数创建 Mock 数据：

```typescript
import { createMockPatient, createMockApiResponse } from '@/test/setup';

const mockPatient = createMockPatient({ name: '测试患者' });
const mockResponse = createMockApiResponse(mockPatient);
```

### API Mock

使用 `vi.mock` 模拟 API 模块：

```typescript
vi.mock('@/services/api', () => ({
  patientApi: {
    searchByParams: vi.fn(),
    getBySyxh: vi.fn(),
  },
}));
```

## Storybook 使用

### 创建 Story

```typescript
import type { Meta, StoryObj } from '@storybook/react';
import { Button } from './Button';

const meta: Meta<typeof Button> = {
  title: 'Components/Button',
  component: Button,
  parameters: {
    docs: {
      description: {
        component: '按钮组件描述',
      },
    },
  },
};

export default meta;

export const Primary: StoryObj<typeof Button> = {
  args: {
    variant: 'primary',
    children: '主要按钮',
  },
};
```

### Story 分类

- **Design System**: 设计系统相关（颜色、排版等）
- **Components**: 可复用组件
- **Pages**: 页面级组件
- **Hooks**: Hooks 文档

## 代码规范

### 文件组织

```typescript
// 1. 导入 React
import React from 'react';

// 2. 导入第三方库
import { useQuery } from '@tanstack/react-query';

// 3. 导入内部模块
import { patientApi } from '@/services/api';
import { usePatient } from '@/hooks';

// 4. 导入类型
import type { Patient } from '@/types';

// 5. 导入样式
import './styles.css';
```

### 组件结构

```typescript
// 类型定义
interface Props {
  patient: Patient;
  onSelect: (patient: Patient) => void;
}

// 组件
export const PatientCard: React.FC<Props> = ({ patient, onSelect }) => {
  // 状态和 Hooks
  const [expanded, setExpanded] = useState(false);
  
  // 事件处理
  const handleClick = useCallback(() => {
    onSelect(patient);
  }, [patient, onSelect]);
  
  // 渲染
  return (
    <Card onClick={handleClick}>
      {/* 组件内容 */}
    </Card>
  );
};
```

### 命名规范

- **组件**: PascalCase (如 `PatientCard`)
- **Hooks**: camelCase，以 `use` 开头 (如 `usePatient`)
- **工具函数**: camelCase (如 `formatDate`)
- **常量**: SCREAMING_SNAKE_CASE (如 `API_BASE_URL`)
- **类型**: PascalCase (如 `Patient`)
- **接口**: PascalCase，以 `I` 开头 (如 `IProps`)

## 性能优化

### React 优化

1. **使用 `useMemo` 缓存计算结果**
   ```typescript
   const filteredPatients = useMemo(() => {
     return patients.filter(p => p.age > 18);
   }, [patients]);
   ```

2. **使用 `useCallback` 缓存回调函数**
   ```typescript
   const handleSubmit = useCallback(() => {
     submitForm(data);
   }, [data]);
   ```

3. **使用 `React.memo` 避免不必要的重渲染**
   ```typescript
   export const PatientCard = React.memo(({ patient }) => {
     return <div>{patient.name}</div>;
   });
   ```

### 构建优化

- 代码分割：Vite 自动进行代码分割
- Tree Shaking：确保使用 ES Module 导入
- 懒加载：使用 `React.lazy` 和 `Suspense`

## 故障排除

### 常见问题

1. **ESLint 报错 `any` 类型**
   - 解决方案：使用具体类型替代 `any`
   - 临时方案：添加 `// eslint-disable-next-line @typescript-eslint/no-explicit-any`

2. **测试失败：找不到模块**
   - 检查 `vitest.config.ts` 中的 alias 配置
   - 确保测试文件正确导入模块

3. **Storybook 样式不生效**
   - 检查 `.storybook/preview.tsx` 中的主题配置
   - 确保 MUI 主题正确导入

4. **Prettier 格式化不一致**
   - 确保 IDE 使用项目中的 Prettier 配置
   - 运行 `npm run format` 统一格式

## Git 工作流

### 提交规范

使用约定式提交（Conventional Commits）：

```
feat: 添加患者搜索功能
fix: 修复日期选择器 bug
docs: 更新 API 文档
style: 格式化代码
refactor: 重构患者卡片组件
test: 添加单元测试
chore: 更新依赖
```

### 提交前检查

```bash
# 运行所有检查
npm run lint && npm run typecheck && npm run test
```

## 相关文档

- [React 文档](https://react.dev/)
- [TypeScript 文档](https://www.typescriptlang.org/docs/)
- [MUI 文档](https://mui.com/material-ui/)
- [Vitest 文档](https://vitest.dev/)
- [Storybook 文档](https://storybook.js.org/docs/react)
