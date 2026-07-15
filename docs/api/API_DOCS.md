# 医疗记录系统 API 接口文档

## 文档说明

本文档为前端开发人员提供详细的API接口说明，包含患者信息管理和出院记录管理两大模块。

**Base URL**: `http://localhost:8080`

**通用响应格式**:

所有接口统一返回以下JSON格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

**通用响应状态码**:

| code | message | 说明 |
|------|---------|------|
| 200 | 操作成功 | 请求成功处理 |
| 400 | 请求参数错误 | 参数缺失或格式错误 |
| 404 | 资源未找到 | 查询的数据不存在 |
| 500 | 服务器内部错误 | 业务处理异常 |

---

## 一、患者信息管理接口 (PatientController)

### 1.1 根据首页序号获取患者信息

**接口名称**: getPatientBySyxh

**请求方式**: GET

**完整URL**: `/api/patient/{syxh}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| syxh | String | 是 | 首页序号，路径参数 |

**请求示例**:
```
GET /api/patient/123456
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "syxh": "123456",
    "blh": "BL20240101",
    "name": "张三",
    "gender": "男",
    "age": 45,
    "idCard": "360102198001011234",
    "admissionDate": "2024-01-15",
    "department": "内科",
    "inHospRecord": {}
  }
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| syxh | String | 首页序号 |
| blh | String | 病案号 |
| name | String | 患者姓名 |
| gender | String | 性别 |
| age | Integer | 年龄 |
| idCard | String | 身份证号 |
| admissionDate | String | 入院日期，格式：yyyy-MM-dd |
| department | String | 住院科室 |
| inHospRecord | Object | 入院记录信息 |

**注意**: 此接口返回的数据已过滤掉出院记录和疾病诊断信息。

---

### 1.2 多条件组合搜索患者

**接口名称**: searchPatientsByParams

**请求方式**: POST

**完整URL**: `/api/patient/search/params`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| syxh | String | 否 | 首页序号 |
| blh | String | 否 | 病案号 |
| name | String | 否 | 患者姓名 |
| dischargeDate | String | 否 | 出院日期，格式：yyyy-MM-dd |

**注意**: 至少需要提供一个有效的搜索参数。

**请求示例**:

```json
{
  "syxh": "123456",
  "name": "张三"
}
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "搜索成功",
  "data": {
    "syxh": "123456",
    "blh": "BL20240101",
    "name": "张三",
    "gender": "男",
    "age": 45,
    "dischargeDate": "2024-01-20"
  }
}
```

---

### 1.3 关键字模糊搜索患者

**接口名称**: searchPatients

**请求方式**: GET

**完整URL**: `/api/patient/search`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| keyword | String | 是 | 搜索关键字（支持首页序号、病案号、姓名） |

**请求示例**:
```
GET /api/patient/search?keyword=张三
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "搜索成功",
  "data": {
    "syxh": "123456",
    "blh": "BL20240101",
    "name": "张三",
    "gender": "男",
    "age": 45
  }
}
```

---

### 1.4 获取所有患者信息

**接口名称**: getAllPatients

**请求方式**: GET

**完整URL**: `/api/patient/list`

**请求参数**: 无

**请求示例**:
```
GET /api/patient/list
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "syxh": "123456",
    "blh": "BL20240101",
    "name": "张三",
    "patients": []
  }
}
```

---

### 1.5 获取当前查询数据源类型

**接口名称**: getQuerySource

**请求方式**: GET

**完整URL**: `/api/patient/source`

**请求参数**: 无

**请求示例**:
```
GET /api/patient/source
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "获取成功",
  "data": "json"
}
```

**字段说明**:

| 返回值 | 说明 |
|--------|------|
| json | 当前使用JSON文件数据源 |
| database | 当前使用数据库数据源 |

---

### 1.6 设置查询数据源

**接口名称**: setQuerySource

**请求方式**: POST

**完整URL**: `/api/patient/source`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| source | String | 是 | 数据源类型，可选值：json、database |

**请求示例**:

```json
{
  "source": "json"
}
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "数据源切换成功",
  "data": null
}
```

---

## 二、出院记录管理接口 (DischargeRecordController)

### 2.1 生成出院记录

**接口名称**: generateDischargeRecord

**请求方式**: POST

**完整URL**: `/api/discharge-record/generate`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| syxh | String | 是 | 首页序号 |

**请求示例**:

```json
{
  "syxh": "123456"
}
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "生成成功",
  "data": {
    "dischargeRecord": "出院记录文本内容...",
    "generatedAt": "2024-01-20T10:30:00",
    "patientInfo": {
      "name": "张三",
      "syxh": "123456"
    }
  }
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| dischargeRecord | String | AI生成的出院记录文本 |
| generatedAt | String | 生成时间，ISO 8601格式 |
| patientInfo | Object | 患者基本信息 |

**注意**: 此接口会调用Python AI服务生成出院记录，可能需要较长的处理时间。

---

### 2.2 获取出院诊断

**接口名称**: getDischargeDiagnosis

**请求方式**: POST

**完整URL**: `/api/discharge-record/diagnosis`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| syxh | String | 是 | 首页序号 |

**请求示例**:

```json
{
  "syxh": "123456"
}
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "获取成功",
  "data": "1. 急性心肌梗死\n2. 高血压病\n3. 糖尿病"
}
```

**返回格式**: 诊断信息以换行符分隔的多行文本，每行一个诊断项目。

---

### 2.3 获取辅助检查结果

**接口名称**: getAuxiliaryExams

**请求方式**: GET

**完整URL**: `/api/discharge-record/auxiliary-exams/{syxh}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| syxh | String | 是 | 首页序号，路径参数 |

**请求示例**:
```
GET /api/discharge-record/auxiliary-exams/123456
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "血液检查": "白细胞计数: 8.5×10^9/L\n红细胞计数: 4.2×10^12/L\n血红蛋白: 128g/L",
    "生化检查": "空腹血糖: 6.2mmol/L\n总胆固醇: 5.4mmol/L",
    "影像检查": "胸部CT: 双肺纹理增多，未见明显异常",
    "心电图": "窦性心律，正常心电图"
  }
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| 血液检查 | String | 血液常规检查结果 |
| 生化检查 | String | 生化指标检查结果 |
| 影像检查 | String | CT、MRI等影像检查结果 |
| 心电图 | String | 心电图检查结果 |

---

### 2.4 获取入院诊断

**接口名称**: getAdmissionDiagnosis

**请求方式**: GET

**完整URL**: `/api/discharge-record/admission-diagnosis/{syxh}`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| syxh | String | 是 | 首页序号，路径参数 |

**请求示例**:
```
GET /api/discharge-record/admission-diagnosis/123456
```

**成功响应示例**:

```json
{
  "code": 200,
  "message": "获取成功",
  "data": "1. 胸痛待查：急性心肌梗死？\n2. 高血压病（3级，极高危）\n3. 2型糖尿病"
}
```

**返回格式**: 诊断信息以换行符分隔的多行文本，每行一个诊断项目。

---

## 三、错误处理

### 3.1 请求参数错误 (400 Bad Request)

**场景**: 请求参数缺失、格式错误或参数为空

**错误响应示例**:

```json
{
  "code": 400,
  "message": "首页序号不能为空",
  "data": null
}
```

**常见错误消息**:

| 错误消息 | 场景 |
|---------|------|
| 首页序号不能为空 | syxh参数缺失或为空 |
| 搜索关键字不能为空 | keyword参数缺失或为空 |
| 至少需要一个搜索条件 | 搜索接口未提供任何参数 |
| 数据源参数不能为空 | source参数缺失或为空 |
| 无效的数据源类型，仅支持json或database | source参数值不在可选范围内 |

---

### 3.2 资源未找到 (404 Not Found)

**场景**: 查询的数据不存在

**错误响应示例**:

```json
{
  "code": 404,
  "message": "未找到患者记录",
  "data": null
}
```

**常见错误消息**:

| 错误消息 | 场景 |
|---------|------|
| 未找到患者记录 | 根据syxh未查询到患者 |
| 未找到符合条件的患者记录 | 多条件搜索无结果 |
| 未找到匹配的患者记录 | 关键字搜索无结果 |
| 出院诊断信息为空 | 该患者无出院诊断 |
| 未找到辅助检查结果 | 该患者无辅助检查记录 |
| 未找到入院诊断信息 | 该患者无入院诊断 |

---

### 3.3 服务器内部错误 (500 Internal Server Error)

**场景**: 业务处理异常、外部服务调用失败

**错误响应示例**:

```json
{
  "code": 500,
  "message": "生成出院记录失败：Python服务连接超时",
  "data": null
}
```

**常见错误消息**:

| 错误消息 | 场景 |
|---------|------|
| 生成出院记录失败，请稍后重试 | Python AI服务返回空数据或调用失败 |
| 生成出院记录失败：XXX | 具体的异常信息 |
| 获取出院诊断失败：XXX | 获取出院诊断时发生异常 |
| 获取辅助检查结果失败：XXX | 获取辅助检查时发生异常 |
| 获取入院诊断失败：XXX | 获取入院诊断时发生异常 |

---

## 四、接口调用示例

### 4.1 使用 JavaScript (Fetch API)

```javascript
// 获取患者信息
async function getPatientInfo(syxh) {
  try {
    const response = await fetch(`/api/patient/${syxh}`);
    const result = await response.json();

    if (result.code === 200) {
      console.log('患者信息：', result.data);
      return result.data;
    } else {
      console.error('错误：', result.message);
      return null;
    }
  } catch (error) {
    console.error('请求失败：', error);
    return null;
  }
}

// 多条件搜索患者
async function searchPatients(params) {
  try {
    const response = await fetch('/api/patient/search/params', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(params)
    });
    const result = await response.json();

    if (result.code === 200) {
      console.log('搜索结果：', result.data);
      return result.data;
    } else {
      console.error('错误：', result.message);
      return null;
    }
  } catch (error) {
    console.error('请求失败：', error);
    return null;
  }
}

// 生成出院记录
async function generateDischargeRecord(syxh) {
  try {
    const response = await fetch('/api/discharge-record/generate', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ syxh })
    });
    const result = await response.json();

    if (result.code === 200) {
      console.log('出院记录：', result.data.dischargeRecord);
      return result.data;
    } else {
      console.error('错误：', result.message);
      return null;
    }
  } catch (error) {
    console.error('请求失败：', error);
    return null;
  }
}
```

### 4.2 使用 Axios

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080'
});

// 获取患者信息
export async function getPatientInfo(syxh) {
  try {
    const response = await api.get(`/api/patient/${syxh}`);
    if (response.data.code === 200) {
      return response.data.data;
    } else {
      throw new Error(response.data.message);
    }
  } catch (error) {
    console.error('请求失败：', error);
    throw error;
  }
}

// 生成出院记录
export async function generateDischargeRecord(syxh) {
  try {
    const response = await api.post('/api/discharge-record/generate', { syxh });
    if (response.data.code === 200) {
      return response.data.data;
    } else {
      throw new Error(response.data.message);
    }
  } catch (error) {
    console.error('请求失败：', error);
    throw error;
  }
}

// 获取辅助检查结果
export async function getAuxiliaryExams(syxh) {
  try {
    const response = await api.get(`/api/discharge-record/auxiliary-exams/${syxh}`);
    if (response.data.code === 200) {
      return response.data.data;
    } else if (response.data.code === 404) {
      return null; // 未找到检查结果
    } else {
      throw new Error(response.data.message);
    }
  } catch (error) {
    console.error('请求失败：', error);
    throw error;
  }
}
```

---

## 五、注意事项

### 5.1 接口调用建议

1. **错误处理**: 所有接口调用都应进行错误处理，检查返回的code字段
2. **参数校验**: 前端在发送请求前应进行基本的参数校验
3. **异步处理**: 生成出院记录等耗时操作应显示加载状态
4. **数据缓存**: 患者基本信息等不常变动的数据可进行本地缓存
5. **重试机制**: 对于网络超时等临时性错误可实现自动重试

### 5.2 数据源切换

- 开发测试时可使用JSON数据源（默认）
- 生产环境建议使用数据库数据源
- 切换数据源后需重新查询患者信息

### 5.3 性能优化

- 辅助检查结果可能包含大量文本，前端可考虑分页或懒加载
- 长文本数据（如出院记录）建议使用分块渲染
- 列表类接口可添加分页参数

### 5.4 安全性

- 所有接口均不包含认证机制，生产环境需添加身份验证
- 敏感信息（如身份证号）在前端显示时应进行脱敏处理
- 建议使用HTTPS协议保证数据传输安全

---

## 六、更新日志

| 版本 | 日期 | 更新内容 |
|------|------|----------|
| 1.0.0 | 2024-03-21 | 初始版本，包含患者信息和出院记录管理接口 |

---

## 七、联系支持

如有接口使用问题，请联系后端开发团队。
