# JSON 数据源接口测试报告

**测试时间**：2026-03-20 14:39  
**测试环境**：本地 macOS（无远程数据库，使用 JSON 文件数据源）  
**后端地址**：http://localhost:9201  
**前端地址**：http://localhost:5173  
**数据源文件**：`medical-records-2024-02.json`（共 8088 条患者记录）

---

## 一、服务启动情况

| 服务 | 状态 | 说明 |
|------|------|------|
| Spring Boot 后端 | ✅ 正常启动 | 端口 9201，启动耗时约 4~5 秒，使用 `local` profile |
| Vite 前端 | ✅ 正常启动 | 端口 5173，Vite v8.0.0 |
| 数据库连接 | ⚠️ 跳过 | 本地无远程数据库，`local` profile 设置连接池初始大小为 0 |

---

## 二、PatientController 测试结果（/api/patient）

| 编号 | 接口 | 方法 | 测试用例 | 预期 | 实际 | 状态 |
|------|------|------|----------|------|------|------|
| T1 | `/api/patient/source` | GET | 获取当前数据源 | `{"data":"json"}` | `{"data":"json"}` | ✅ PASS |
| T2 | `/api/patient/{syxh}` | GET | 查询患者 1071768 | code=200，返回患者信息，过滤 outHospRecord 和 diagnoses | PatId=1071768，两字段均为 null | ✅ PASS |
| T3 | `/api/patient/search` | GET | 关键字搜索 keyword=1483912 | code=200，找到对应患者 | PatId=1071768 | ✅ PASS |
| T4 | `/api/patient/search/params` | POST | 多条件搜索 blh=1483912 | code=200，找到对应患者 | PatId=1071768 | ✅ PASS |
| T5 | `/api/patient/list` | GET | 获取所有患者 | code=200 | 成功返回 | ✅ PASS |
| T6 | `/api/patient/9999999` | GET | 不存在的 syxh | code=404 | `{"code":404,"message":"未找到患者记录"}` | ✅ PASS |
| T7 | `/api/patient/source` | POST | 切换数据源为 json | code=200 | `{"message":"数据源切换成功"}` | ✅ PASS |

**PatientController 通过率：7/7（100%）**

---

## 三、DischargeRecordController 测试结果（/api/discharge-record）

| 编号 | 接口 | 方法 | 测试用例 | 预期 | 实际 | 状态 |
|------|------|------|----------|------|------|------|
| T8 | `/api/discharge-record/diagnosis` | POST | 获取患者 1071768 出院诊断 | code=200，含ICD编码诊断列表 | 返回10条诊断，含恶性肿瘤放射治疗(Z51.003)等 | ✅ PASS |
| T9 | `/api/discharge-record/auxiliary-exams/{syxh}` | GET | 获取辅助检查（1071768） | code=200，含检验项目Map | 返回7个检查项目（含血生化等） | ✅ PASS |
| T10 | `/api/discharge-record/admission-diagnosis/{syxh}` | GET | 获取入院诊断（1071768）| code=200，含入院诊断 | 返回5条入院诊断（修复后） | ✅ PASS |
| T11 | `/api/discharge-record/diagnosis` | POST | 空首页序号参数校验 | code=400 | `{"code":400,"message":"首页序号不能为空"}` | ✅ PASS |
| T12 | `/api/discharge-record/auxiliary-exams/9999999` | GET | 不存在患者的辅助检查 | code=404 | `{"code":404,"message":"未找到辅助检查结果"}` | ✅ PASS |

**DischargeRecordController 通过率：5/5（100%）**

---

## 四、测试数据样本

**患者 1071768（syxh）/ Blh: 1483912**

- 性别：女，年龄：31岁，科室：肿瘤科
- 入院时间：2023-12-25，出院时间：2024-02-01

**出院诊断（T8 返回）：**
```
1、恶性肿瘤放射治疗（Z51.003）
2、恶性肿瘤靶向治疗（Z51.801）
3、乳腺恶性肿瘤，外侧[ER(-)、PR(-)、HER-2(3+),Ki-67(+，25%)]（C50.804）
4、睡眠障碍（G47.900）
5、轻度贫血（D64.901）
...共10条
```

**辅助检查（T9 返回，共7项）：**
- 检验-血-【检生】电解质;小肝功能+心肌酶谱;肾功能
- 检验-血-【检生】明晨抽血查小肝功能+心肌酶谱...
- 等7项检查

**入院诊断（T10 返回，修复后）：**
```
恶性肿瘤放射治疗
乳腺恶性肿瘤，(Her-2阳型，p-T4N2M0:IIIB期)
糜烂性胃炎
睡眠障碍
中度贫血
```

---

## 五、发现与修复的 Bug

### Bug #1：`getAdmissionDiagnosis` 返回 404（入院诊断提取逻辑错误）

**问题描述**：  
`DischargeRecordServiceImpl.extractAdmissionDiagnosis(Map<String, String>)` 方法在找到 key="入院诊断：" 后，调用 `extractDiagnosisFromText(value)` 尝试在 value 中用正则 `入院诊断[：:\s]*...` 二次查找，但 value 本身已经是诊断内容（不含"入院诊断"前缀），导致正则不匹配，返回 null。

**修复方案**：  
找到含"入院诊断"的 key 时，直接对 value 调用 `formatDiagnosisItems()` 格式化，避免不必要的正则提取。

### Bug #2：`cleanDiagnosisText` 未处理 `-1.` 格式前缀

**问题描述**：  
JSON 数据中入院诊断内容第一条以 `-1.恶性肿瘤放射治疗` 格式开头（负号+编号），原正则 `^[1-9][\\.、]?` 无法匹配，导致输出中保留了 `-1.` 前缀。

**修复方案**：  
将清理正则改为 `^-?\s*[1-9][0-9]*\s*[\.、。]?\s*`，兼容 `-1.`、`1.`、`1、` 等多种编号格式。

---

## 六、总结

| 维度 | 结果 |
|------|------|
| 总测试用例 | 12 |
| 通过 | 12 ✅ |
| 失败 | 0 |
| 修复 Bug | 2 个 |
| JSON 数据源功能 | ✅ 完全可用 |
| 前端服务 | ✅ 正常运行（http://localhost:5173） |
| 后端服务 | ✅ 正常运行（http://localhost:9201） |
