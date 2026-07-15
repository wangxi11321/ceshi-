# 技术架构文档 — 慧医疗 AI 病案智能系统演示原型

## 1. 架构设计

原型为纯前端单页应用（SPA），不依赖任何后端服务，所有数据使用 TypeScript 模拟数据。整体分层清晰：

```mermaid
flowchart LR
    subgraph "表现层 (React 组件)"
        A1["页面组件: Overview / DischargeDiagnosis / DischargeSummary / CodingCompare"]
        A2["通用组件: Header / Sidebar / Card / Modal / Toast / Tabs"]
        A3["业务组件: PatientInfoCard / LabTable / DiagnosisTable / TransparencyPanel"]
    end
    subgraph "状态层 (Zustand)"
        B1["useAppStore: 当前角色/医生/页面"]
        B2["usePatientStore: 当前患者/完整度"]
    end
    subgraph "数据层 (TS Mock)"
        C1["mockPatients: 多患者档案"]
        C2["mockDiagnoses: 诊断与证据"]
        C3["mockDischarge: 出院记录原始与 AI 模板"]
        C4["mockCoding: 编码对照表"]
    end
    subgraph "路由层 (react-router-dom)"
        D1["/ 首页"]
        D2["/discharge-diagnosis"]
        D3["/discharge-summary"]
        D4["/coding-compare"]
    end
    A1 --> A2
    A1 --> A3
    A1 --> B1
    A1 --> B2
    A2 --> B1
    A3 --> B2
    B1 --> C1
    B2 --> C2
    B2 --> C3
    A1 --> D1
    A1 --> D2
    A1 --> D3
    A1 --> D4
```

## 2. 技术栈说明

- **构建工具**：Vite@5（`pnpm create vite-init@latest` 模板 react-ts）
- **UI 框架**：React@18 + TypeScript@5
- **路由**：`react-router-dom@6`（4 个路由）
- **状态管理**：`zustand@4`（轻量、契合演示原型）
- **样式**：CSS 变量 + 原生 CSS（参照原 HTML 中已定义的 design token 体系）
- **图标**：统一使用 emoji + 文本符号，规避图标库依赖与字体加载
- **包管理器**：pnpm（项目规则优先 pnpm）
- **后端**：无（纯前端 + Mock）
- **数据库**：无

## 3. 路由定义

| 路由 | 用途 |
|------|------|
| `/` | 总览首页：价值主张 + 三大功能入口 + 端到端流程时间线 |
| `/discharge-diagnosis` | AI 出院诊断：患者病历、AI 诊断、透明化视图 |
| `/discharge-summary` | AI 出院记录生成：原始病历 + AI 生成区 |
| `/coding-compare` | 病案智能编码：病历 Tab + AI 编码对照表 |

## 4. API 定义

无后端 API。所有数据来源于 `src/mock/*.ts` 中的静态常量。统一通过 `import { ... } from '@/mock/xxx'` 读取。

## 5. 服务器架构图

无后端。原型以 `vite dev` 启动后即可在 `http://localhost:5173/` 访问。

## 6. 数据模型

### 6.1 数据模型定义

```mermaid
erDiagram
    PATIENT ||--o{ DIAGNOSIS : has
    PATIENT ||--o{ LAB_REPORT : has
    PATIENT ||--o{ MEDICAL_RECORD : has
    PATIENT ||--o{ DISCHARGE_SUMMARY : has
    DIAGNOSIS ||--o{ EVIDENCE : has
    DIAGNOSIS ||--o{ KNOWLEDGE_NODE : has
    DIAGNOSIS ||--o{ REASONING_STEP : has
    DISCHARGE_SUMMARY ||--o{ SECTION : has

    PATIENT {
        string id
        string name
        string gender
        number age
        string dept
        string bedNo
        string admissionNo
        string admissionDate
        string status
    }
    DIAGNOSIS {
        string id
        string name
        string icdCode
        string type
        number confidence
        boolean recommended
        string evidenceSection
    }
    LAB_REPORT {
        string group
        date time
        string item
        string value
        string range
        string status
    }
    EVIDENCE {
        string source
        string time
        string content
    }
    SECTION {
        string title
        string content
    }
```

### 6.2 数据定义语言

数据为 TS 常量，关键类型如下（详见 `src/mock/` 实现）：

```ts
type Patient = {
  id: string;
  name: string;
  gender: '男' | '女';
  age: number;
  dept: string;
  bedNo: string;
  admissionNo: string;
  admissionDate: string;
  days: number;
  status: '待出院' | '在院' | '已出院';
};

type Diagnosis = {
  id: string;
  name: string;
  icd: string;
  type: '主要诊断' | '次要诊断' | '手术操作' | '主要操作';
  recommended?: boolean;
  evidence: Evidence[];
  knowledge: KnowledgeNode[];
  reasoning: ReasoningStep[];
};

type Evidence = { source: string; time: string; content: string };
type KnowledgeNode = { title: string; content: string };
type ReasoningStep = { title: string; desc: string; confidence: number };

type DischargeSummary = {
  patient: Patient;
  sections: { title: string; content: string }[];
};

type CodingRow = {
  type: string;
  aiCode: string;
  aiName: string;
  standardDesc: string;
  matched: 'matched' | 'unmatched' | 'missing-ai' | 'missing-standard';
  evidence: string;
  evidenceSection: string;
};
```

## 7. 项目结构

```
medical-record-demo/
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
└── src/
    ├── main.tsx                # 入口
    ├── App.tsx                 # 路由与全局布局
    ├── styles/
    │   └── tokens.css          # 设计 token（颜色/间距/圆角/阴影）
    ├── components/
    │   ├── layout/Header.tsx
    │   ├── layout/RoleSwitcher.tsx
    │   ├── ui/Card.tsx
    │   ├── ui/Button.tsx
    │   ├── ui/Modal.tsx
    │   ├── ui/Toast.tsx
    │   └── ui/Tag.tsx
    ├── pages/
    │   ├── OverviewPage.tsx
    │   ├── DischargeDiagnosisPage.tsx
    │   ├── DischargeSummaryPage.tsx
    │   └── CodingComparePage.tsx
    ├── store/
    │   └── useAppStore.ts
    └── mock/
        ├── patients.ts
        ├── labReports.ts
        ├── diagnoses.ts
        ├── discharge.ts
        └── coding.ts
```

## 8. 主题设计 Token

直接复用参考文档的色彩与阴影体系，在 `src/styles/tokens.css` 中定义 CSS 变量，全局可访问。

## 9. 运行与构建

```bash
# 安装依赖
pnpm install

# 启动开发服务器
pnpm dev

# 打包构建
pnpm build
```

## 10. 兼容性

- 桌面端 Chrome / Edge / Safari / Firefox 最新两个大版本
- 最低宽度 1280px（原型为桌面优先），< 1200px 自动降级为单列堆叠
