# 医院侧数据接入配置界面 - 技术方案设计

## 1. 需求分析

### 1.1 业务背景
根据《医疗数据开放平台 - 完整技术文档》中关于医院侧数据接入（Inbound）的内容，需要设计一套直观易用的配置界面，以简化医院侧的数据接入流程。

### 1.2 核心需求

| 需求编号 | 需求描述 | 来源文档位置 |
|---------|---------|-------------|
| REQ-001 | 可视化操作完成数据接入参数设置 | 3.3.1 统一接口定义 |
| REQ-002 | 无需编写代码或复杂系统配置 | 3.3.1 统一接口定义 |
| REQ-003 | 清晰的引导说明 | 3.7.4 实施步骤 |
| REQ-004 | 表单验证与错误提示 | 3.5.1 校验规则 |
| REQ-005 | 成功反馈机制 | 3.7.6 验证流程 |
| REQ-006 | 常见医院数据接入场景模板 | 3.2 支持的接入方式 |
| REQ-007 | 可复用的配置选项 | 3.7.3 适配策略类型 |
| REQ-008 | 配置保存功能 | 3.3.2 配置模型 |
| REQ-009 | 配置导出功能 | 3.3.2 配置模型 |
| REQ-010 | 配置导入功能 | 3.3.2 配置模型 |

### 1.3 功能需求明细

#### 1.3.1 医院信息配置
- 医院基本信息录入（医院名称、编码）
- 数据源类型选择（database/rest/file）
- 数据库类型选择（mysql/sqlserver/oracle）

#### 1.3.2 连接配置
- 数据库连接信息配置
- API连接信息配置
- 文件导入路径配置
- 连接测试功能

#### 1.3.3 字段映射配置
- 表映射配置
- 字段映射配置
- 转换规则配置
- 字典映射配置

#### 1.3.4 配置管理
- 配置保存
- 配置导出（YAML/JSON格式）
- 配置导入
- 配置模板管理

#### 1.3.5 测试验证
- 连接测试
- 字段映射测试
- 数据查询测试
- 质量校验

---

## 2. 技术方案设计

### 2.1 架构设计

#### 2.1.1 前端架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        医院数据接入配置界面                      │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌───────────────────┐     ┌───────────────────┐               │
│  │   Layout层        │     │   路由导航         │               │
│  │  Header/Sidebar   │     │  (React Router)   │               │
│  └─────────┬─────────┘     └───────────────────┘               │
│            │                                                    │
│            ▼                                                    │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                     页面层 (Pages)                       │    │
│  │  ┌───────────┐ ┌───────────┐ ┌───────────┐ ┌─────────┐ │    │
│  │  │医院信息页 │ │连接配置页 │ │字段映射页 │ │测试验证页│ │    │
│  │  └─────┬─────┘ └─────┬─────┘ └─────┬─────┘ └────┬────┘ │    │
│  └─────────┼─────────────┼─────────────┼────────────┼──────┘    │
│            │             │             │            │           │
│            ▼             ▼             ▼            ▼           │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                     组件层 (Components)                  │    │
│  │  • ConfigForm        • FieldMappingTable               │    │
│  │  • ConnectionTester  • TransformRuleEditor             │    │
│  │  • TemplateSelector  • ValidationResultPanel           │    │
│  │  • ConfigImporter    • StepperWizard                   │    │
│  └─────────────────────────────────────────────────────────┘    │
│                              │                                  │
│                              ▼                                  │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                     业务逻辑层 (Hooks)                   │    │
│  │  • useHospitalConfig    • useFieldMapping              │    │
│  │  • useConnectionTest    • useValidation                │    │
│  └─────────────────────────────────────────────────────────┘    │
│                              │                                  │
│                              ▼                                  │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                     数据服务层 (API)                     │    │
│  │  • configService       • mappingService                │    │
│  │  • validationService   • templateService               │    │
│  └─────────────────────────────────────────────────────────┘    │
│                              │                                  │
│                              ▼                                  │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                     状态管理层 (Store)                   │    │
│  │  • configStore (Zustand)                               │    │
│  └─────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
```

#### 2.1.2 技术栈

| 层级 | 技术 | 版本 | 说明 |
|-----|------|------|------|
| 框架 | React | 18.3.1 | UI框架 |
| 语言 | TypeScript | 5.9.3 | 类型安全 |
| 构建工具 | Vite | 8.0.0 | 快速构建 |
| 路由 | React Router | 7.13.1 | 页面路由 |
| 状态管理 | Zustand | 5.0.12 | 轻量级状态管理 |
| 表单 | React Hook Form | 7.71.2 | 表单处理 |
| HTTP客户端 | Axios | 1.13.6 | API调用 |
| 样式 | Tailwind CSS | 4.2.1 | CSS框架 |
| UI组件 | Lucide React | 0.577.0 | 图标库 |
| 动画 | Framer Motion | 12.38.0 | 交互动画 |

### 2.2 页面结构设计

#### 2.2.1 页面总览

| 页面 | 路径 | 功能描述 |
|-----|------|---------|
| 配置首页 | `/hospital-config` | 配置流程总览、进度展示 |
| 医院信息 | `/hospital-config/info` | 医院基本信息配置 |
| 连接配置 | `/hospital-config/connection` | 数据源连接参数配置 |
| 字段映射 | `/hospital-config/mapping` | 表字段映射配置 |
| 测试验证 | `/hospital-config/validation` | 连接测试与数据验证 |
| 配置管理 | `/hospital-config/templates` | 模板管理、导入导出 |

#### 2.2.2 页面流程图

```
配置首页
   │
   ├─► [开始配置]
   │
   ▼
医院信息 ──► 连接配置 ──► 字段映射 ──► 测试验证 ──► 完成
   │              │              │              │
   └──────────────┴──────────────┴──────────────┘
          ↓ (随时可返回修改)
      配置管理
```

### 2.3 核心组件设计

#### 2.3.1 配置向导组件 (ConfigWizard)

**职责**: 引导用户完成配置流程，显示进度

**Props**:
| 属性 | 类型 | 说明 |
|-----|------|------|
| currentStep | number | 当前步骤 |
| steps | Step[] | 步骤列表 |
| onStepChange | (step: number) => void | 步骤切换回调 |

**步骤定义**:
```typescript
interface Step {
  id: string;
  title: string;
  description: string;
  icon: string;
}
```

#### 2.3.2 医院信息表单组件 (HospitalInfoForm)

**职责**: 收集医院基本信息

**表单字段**:
| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| hospitalName | string | ✅ | 医院名称 |
| hospitalCode | string | ✅ | 医院编码（平台分配） |
| dataSourceType | string | ✅ | 数据源类型 |
| databaseType | string | 条件必填 | 数据库类型 |

#### 2.3.3 连接配置组件 (ConnectionConfig)

**职责**: 配置数据源连接参数

**数据库连接字段**:
| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| host | string | ✅ | 数据库地址 |
| port | number | ✅ | 端口号 |
| database | string | ✅ | 数据库名 |
| username | string | ✅ | 用户名（只读） |
| password | string | ✅ | 密码 |
| connectionTimeout | number | ❌ | 连接超时(秒) |

**API连接字段**:
| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| apiUrl | string | ✅ | API地址 |
| apiKey | string | ✅ | API密钥 |
| authType | string | ✅ | 认证类型 |

**文件导入字段**:
| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| filePath | string | ✅ | 文件路径 |
| fileType | string | ✅ | 文件类型(CSV/Excel/JSON) |
| importFrequency | string | ❌ | 导入频率 |

#### 2.3.4 字段映射组件 (FieldMappingEditor)

**职责**: 配置表字段映射关系

**核心功能**:
- 表选择与映射
- 字段映射列表
- 转换规则配置
- 字典映射编辑

**字段映射数据结构**:
```typescript
interface FieldMapping {
  id: string;
  platformField: string;      // 平台标准字段名
  platformFieldLabel: string; // 平台字段中文名
  hospitalField: string;      // 医院实际字段名
  fieldType: string;          // string/date/number/text
  required: boolean;          // 是否必填
  defaultValue?: string;      // 默认值
  transform?: TransformRule;  // 转换规则
}

interface TransformRule {
  type: string;              // DATE_FORMAT/DICTIONARY_MAP/STRING_REPLACE/TRIM
  params?: Record<string, any>;
  dictionary?: Record<string, string>;
}
```

#### 2.3.5 连接测试组件 (ConnectionTester)

**职责**: 测试数据源连接

**测试功能**:
- 连接测试
- 表权限测试
- 字段验证测试
- 测试结果展示

**测试结果结构**:
```typescript
interface TestResult {
  success: boolean;
  message: string;
  details?: {
    connection: boolean;
    tables: string[];
    permissions: string[];
    latency: number;
  };
}
```

#### 2.3.6 模板选择组件 (TemplateSelector)

**职责**: 提供预定义配置模板

**模板类型**:
| 模板名称 | 适用场景 | 数据源类型 |
|---------|---------|-----------|
| 标准医院模板 | 常规医院HIS系统 | database |
| 区域医疗中心模板 | 大型三甲医院 | database |
| API对接模板 | 已有REST接口医院 | rest |
| 文件导入模板 | 定期CSV导出医院 | file |

#### 2.3.7 配置导入导出组件 (ConfigImportExport)

**职责**: 配置的导入导出

**支持格式**:
- YAML格式（推荐）
- JSON格式

**导出内容结构**:
```typescript
interface ExportedConfig {
  version: string;
  exportTime: string;
  hospital: {
    name: string;
    code: string;
  };
  dataSource: {
    type: string;
    databaseType?: string;
    properties: Record<string, any>;
  };
  tableMappings: TableFieldMapping[];
  globalTransforms?: Record<string, TransformRule>;
}
```

### 2.4 状态管理设计

#### 2.4.1 配置状态结构

```typescript
interface HospitalConfigState {
  // 医院信息
  hospitalInfo: {
    hospitalName: string;
    hospitalCode: string;
    dataSourceType: string;
    databaseType: string;
    enabled: boolean;
  };

  // 连接配置
  connection: {
    // 数据库配置
    database: {
      host: string;
      port: number;
      database: string;
      username: string;
      password: string;
      connectionTimeout: number;
    };
    // API配置
    api: {
      url: string;
      apiKey: string;
      authType: string;
    };
    // 文件配置
    file: {
      path: string;
      type: string;
      frequency: string;
    };
  };

  // 字段映射
  mappings: {
    tableMappings: TableFieldMapping[];
    globalTransforms: Record<string, TransformRule>;
  };

  // 配置状态
  status: {
    currentStep: number;
    saved: boolean;
    validated: boolean;
    lastSavedAt: string;
  };
}
```

#### 2.4.2 Action定义

| Action | 功能 |
|-------|------|
| updateHospitalInfo | 更新医院信息 |
| updateConnection | 更新连接配置 |
| addTableMapping | 添加表映射 |
| updateTableMapping | 更新表映射 |
| removeTableMapping | 删除表映射 |
| addFieldMapping | 添加字段映射 |
| updateFieldMapping | 更新字段映射 |
| removeFieldMapping | 删除字段映射 |
| saveConfig | 保存配置 |
| loadConfig | 加载配置 |
| exportConfig | 导出配置 |
| importConfig | 导入配置 |
| resetConfig | 重置配置 |

### 2.5 API接口设计

#### 2.5.1 配置管理接口

| 接口 | 方法 | 路径 | 说明 |
|-----|------|------|------|
| 获取配置列表 | GET | `/api/configs` | 获取所有医院配置列表 |
| 获取配置详情 | GET | `/api/configs/{id}` | 获取指定配置详情 |
| 创建配置 | POST | `/api/configs` | 创建新配置 |
| 更新配置 | PUT | `/api/configs/{id}` | 更新配置 |
| 删除配置 | DELETE | `/api/configs/{id}` | 删除配置 |
| 导出配置 | GET | `/api/configs/{id}/export` | 导出配置文件 |
| 导入配置 | POST | `/api/configs/import` | 导入配置文件 |

#### 2.5.2 测试验证接口

| 接口 | 方法 | 路径 | 说明 |
|-----|------|------|------|
| 测试连接 | POST | `/api/configs/{id}/test-connection` | 测试数据库连接 |
| 测试字段映射 | POST | `/api/configs/{id}/test-mapping` | 测试字段映射 |
| 执行质量校验 | POST | `/api/configs/{id}/validate` | 执行数据质量校验 |
| 获取医院表结构 | GET | `/api/configs/{id}/tables` | 获取医院数据库表结构 |

#### 2.5.3 模板管理接口

| 接口 | 方法 | 路径 | 说明 |
|-----|------|------|------|
| 获取模板列表 | GET | `/api/templates` | 获取预定义模板列表 |
| 获取模板详情 | GET | `/api/templates/{id}` | 获取模板详情 |
| 创建模板 | POST | `/api/templates` | 创建自定义模板 |
| 更新模板 | PUT | `/api/templates/{id}` | 更新模板 |
| 删除模板 | DELETE | `/api/templates/{id}` | 删除模板 |

---

## 3. 交互设计

### 3.1 配置流程交互

#### 3.1.1 步骤导航

- **线性流程**: 医院信息 → 连接配置 → 字段映射 → 测试验证
- **灵活跳转**: 支持随时返回上一步修改
- **进度指示**: 顶部显示当前进度

#### 3.1.2 表单交互

- **实时验证**: 输入时即时验证字段格式
- **错误提示**: 字段下方显示错误信息
- **成功反馈**: 验证通过显示绿色勾选
- **自动保存**: 每30秒自动保存草稿

#### 3.1.3 连接测试交互

- **测试按钮**: 点击后显示加载状态
- **测试结果**: 成功显示绿色，失败显示红色
- **详细信息**: 展开显示测试详情

#### 3.1.4 字段映射交互

- **表选择**: 下拉选择医院表
- **字段匹配**: 自动建议字段映射
- **转换规则**: 弹窗配置转换规则
- **批量操作**: 支持批量添加/删除

### 3.2 导入导出交互

#### 3.2.1 导出流程

```
点击导出按钮
   │
   ▼
选择导出格式 (YAML/JSON)
   │
   ▼
生成配置文件
   │
   ▼
下载文件
```

#### 3.2.2 导入流程

```
点击导入按钮
   │
   ▼
选择文件
   │
   ▼
解析文件内容
   │
   ├─► 格式错误 → 显示错误提示
   │
   └─► 格式正确 → 预览配置内容
           │
           ▼
确认导入
           │
           ▼
应用配置
```

### 3.3 错误处理交互

- **表单错误**: 字段级别的即时错误提示
- **连接错误**: 显示详细的错误信息和解决方案
- **导入错误**: 显示解析错误位置和原因
- **全局错误**: Toast通知显示系统错误

---

## 4. 视觉设计

### 4.1 设计原则

1. **专业可信**: 医疗行业特性，采用蓝色为主色调
2. **清晰易用**: 表单布局清晰，引导明确
3. **反馈及时**: 操作后即时反馈状态
4. **响应适配**: 支持不同屏幕尺寸

### 4.2 色彩方案

| 用途 | 颜色 | 说明 |
|-----|------|------|
| 主色调 | #0284c7 | 天蓝色，医疗行业常用 |
| 成功 | #10B981 | 绿色 |
| 警告 | #F97316 | 橙色 |
| 错误 | #ef4444 | 红色 |
| 信息 | #0EA5E9 | 青色 |
| 背景 | #F5F7FA | 浅灰 |
| 卡片 | #ffffff | 白色 |

### 4.3 布局规范

- **边距**: 卡片间距 16px，内容间距 8-16px
- **圆角**: 卡片圆角 8px，按钮圆角 4px
- **阴影**: 卡片阴影 shadow-sm，hover时 shadow-md
- **字体**: 标题 16-18px，正文 14px，辅助文字 12px

---

## 5. 数据安全

### 5.1 敏感信息保护

- **密码字段**: 输入时显示为星号
- **API密钥**: 显示部分字符，可切换显示/隐藏
- **配置导出**: 密码字段加密存储

### 5.2 权限控制

- **角色权限**: 只有管理员可配置
- **操作日志**: 记录所有配置变更
- **审计追踪**: 支持操作追溯

### 5.3 数据传输

- **HTTPS**: 强制使用HTTPS协议
- **数据签名**: API请求签名验证

---

## 6. 性能优化

### 6.1 前端优化

- **懒加载**: 组件按需加载
- **缓存策略**: 配置数据本地缓存
- **防抖节流**: 搜索输入防抖

### 6.2 API优化

- **批量操作**: 支持批量字段映射更新
- **异步验证**: 连接测试异步执行
- **分页查询**: 大列表分页展示

---

## 7. 兼容性

### 7.1 浏览器支持

- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

### 7.2 设备支持

- 桌面端：1920x1080+
- 平板端：768px+
- 移动端：320px+（响应式适配）

---

## 8. 实施计划

### 8.1 开发阶段

| 阶段 | 时间 | 任务 |
|-----|------|------|
| 第一阶段 | 2周 | 页面框架搭建、医院信息配置 |
| 第二阶段 | 2周 | 连接配置、连接测试功能 |
| 第三阶段 | 2周 | 字段映射配置、转换规则 |
| 第四阶段 | 1周 | 测试验证、导入导出功能 |
| 第五阶段 | 1周 | 联调测试、Bug修复 |

### 8.2 测试阶段

| 测试类型 | 内容 |
|---------|------|
| 单元测试 | 组件和工具函数 |
| 集成测试 | API接口和数据流 |
| 端到端测试 | 完整配置流程 |
| 兼容性测试 | 各浏览器和设备 |

---

## 附录：数据结构定义

```typescript
// 医院数据源配置
export interface HospitalDataSourceConfig {
  id: string;
  hospitalCode: string;
  hospitalName: string;
  type: 'database' | 'rest' | 'file';
  databaseType?: 'mysql' | 'sqlserver' | 'oracle';
  enabled: boolean;
  properties: Record<string, any>;
  tableMappings: TableFieldMapping[];
  globalTransforms?: Record<string, TransformRule>;
}

// 表字段映射
export interface TableFieldMapping {
  platformTable: string;
  hospitalTable: string;
  fieldMappings: FieldMapping[];
  useView: boolean;
}

// 字段映射
export interface FieldMapping {
  platformField: string;
  hospitalField: string;
  fieldType: 'string' | 'date' | 'number' | 'text';
  required: boolean;
  defaultValue?: string;
  transform?: TransformRule;
}

// 转换规则
export interface TransformRule {
  type: 'DATE_FORMAT' | 'DICTIONARY_MAP' | 'STRING_REPLACE' | 'TRIM';
  params?: Record<string, any>;
  dictionary?: Record<string, string>;
}

// 验证结果
export interface ValidationResult {
  success: boolean;
  errors: ValidationError[];
  warnings: string[];
}

export interface ValidationError {
  field: string;
  code: string;
  message: string;
}
```
