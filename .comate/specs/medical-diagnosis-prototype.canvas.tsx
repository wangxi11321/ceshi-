import React, { useState } from 'react';
import { Card, Stack, H1, H2, H3, Text, Table, Button, Badge, Divider, Grid, Stat, Alert, Tabs, TabPanel } from 'qoder/canvas';

interface Diagnosis {
  type: string;
  aiCode: string;
  aiName: string;
  standardDesc: string;
  evidence?: string;
  matched?: boolean;
}

interface Procedure {
  code: string;
  name: string;
  ord: number;
  memo: string;
  evidence?: string;
}

export default function MedicalRecordDiagnosisPrototype() {
  const [diagnoses, setDiagnoses] = useState<Diagnosis[]>([
    {
      type: '主要诊断',
      aiCode: 'I70.101',
      aiName: '肾动脉狭窄',
      standardDesc: '肾动脉狭窄',
      evidence: '影像学检查显示肾动脉狭窄程度>70%',
      matched: true,
    },
    {
      type: '其他诊断',
      aiCode: 'I70.114',
      aiName: '腹腔干动脉狭窄',
      standardDesc: '腹腔干动脉狭窄',
      evidence: 'CTA检查提示腹腔干动脉起始段狭窄',
      matched: true,
    },
    {
      type: '其他诊断',
      aiCode: 'I70.900x004',
      aiName: '动脉粥样硬化',
      standardDesc: '动脉粥样硬化',
      evidence: '血管超声显示多处动脉粥样斑块形成',
      matched: true,
    },
    {
      type: '其他诊断',
      aiCode: 'I10.x00x032',
      aiName: '高血压病3级',
      standardDesc: '高血压病3级',
      evidence: '入院血压180/110mmHg，既往高血压病史10年',
      matched: true,
    },
    {
      type: '其他诊断',
      aiCode: '',
      aiName: '',
      standardDesc: '肺病',
      evidence: '',
      matched: false,
    },
    {
      type: '其他诊断',
      aiCode: 'D64.900',
      aiName: '轻度贫血',
      standardDesc: '轻度贫血',
      evidence: '血红蛋白95g/L，红细胞计数偏低',
      matched: true,
    },
    {
      type: '其他诊断',
      aiCode: 'J44.900',
      aiName: '慢性阻塞性肺疾病',
      standardDesc: '',
      evidence: '肺功能检查提示阻塞性通气功能障碍',
      matched: false,
    },
  ]);

  const [procedures, setProcedures] = useState<Procedure[]>([
    {
      code: '39.29',
      name: '肾动脉支架植入术',
      ord: 1,
      memo: '右侧肾动脉',
      evidence: '手术记录：成功植入药物涂层支架一枚',
    },
    {
      code: '39.79',
      name: '其他血管内修补术',
      ord: 2,
      memo: '腹腔干动脉球囊扩张',
      evidence: '术中造影显示血流改善',
    },
  ]);

  const clinicalCourse = `患者因"发现血压升高10年，间歇性头晕2年"入院。入院后完善相关检查，明确诊断为肾动脉狭窄、腹腔干动脉狭窄、高血压病3级等。给予完善术前准备后，于2024-01-15在局麻下行肾动脉支架植入术+腹腔干动脉球囊扩张术。术后给予抗血小板聚集、调脂稳定斑块、控制血压等对症治疗。患者术后恢复良好，头晕症状明显改善，血压控制在130/80mmHg左右。复查肾功能无明显恶化，予以出院。`;

  const moveRow = (index: number, direction: 'up' | 'down') => {
    const newDiagnoses = [...diagnoses];
    if (direction === 'up' && index > 0) {
      [newDiagnoses[index - 1], newDiagnoses[index]] = [newDiagnoses[index], newDiagnoses[index - 1]];
    } else if (direction === 'down' && index < newDiagnoses.length - 1) {
      [newDiagnoses[index + 1], newDiagnoses[index]] = [newDiagnoses[index], newDiagnoses[index + 1]];
    }
    setDiagnoses(newDiagnoses);
  };

  const getMatchStatus = (diag: Diagnosis) => {
    if (!diag.aiCode && !diag.standardDesc) return null;
    if (!diag.aiCode && diag.standardDesc) return 'missing-ai';
    if (diag.aiCode && !diag.standardDesc) return 'missing-standard';
    return diag.matched ? 'matched' : 'unmatched';
  };

  const renderMatchBadge = (status: string | null) => {
    switch (status) {
      case 'matched':
        return <Badge tone="success">编码一致</Badge>;
      case 'unmatched':
        return <Badge tone="warning">编码不一致</Badge>;
      case 'missing-ai':
        return <Badge tone="danger">AI未预测</Badge>;
      case 'missing-standard':
        return <Badge tone="info">标准缺失</Badge>;
      default:
        return null;
    }
  };

  return (
    <Stack gap={24}>
      {/* Header */}
      <Card>
        <Stack gap={12}>
          <H1>病案疾病诊断信息智能编码系统</H1>
          <Text tone="secondary">首页序号：1585917 | 患者姓名：张** | 住院号：20240115001</Text>
          <Grid columns={4} gap={16}>
            <Stat value="7" label="诊断总数" />
            <Stat value="5" label="编码匹配" tone="success" />
            <Stat value="1" label="编码不一致" tone="warning" />
            <Stat value="1" label="AI未预测" tone="danger" />
          </Grid>
        </Stack>
      </Card>

      {/* Alert */}
      <Alert tone="info">
        <Text size="small">
          💡 说明：本界面展示AI预测的ICD-10编码与医生填写的标准编码对比情况。可通过上下箭头调整诊断顺序。
        </Text>
      </Alert>

      {/* Diagnoses Section */}
      <Card>
        <Stack gap={16}>
          <H2>疾病诊断信息</H2>
          
          <Table
            headers={[
              '操作',
              'ICD10疾病类型',
              'AI-ICD10疾病编码',
              'AI-ICD10疾病名称',
              'ICD疾病描述（标准）',
              '匹配状态',
              '证据链追溯',
            ]}
            rows={diagnoses.map((diag, index) => [
              <Stack direction="row" gap={4}>
                <Button 
                  size="small" 
                  onClick={() => moveRow(index, 'up')}
                  disabled={index === 0}
                >
                  ↑
                </Button>
                <Button 
                  size="small" 
                  onClick={() => moveRow(index, 'down')}
                  disabled={index === diagnoses.length - 1}
                >
                  ↓
                </Button>
              </Stack>,
              <Text weight="medium">{diag.type}</Text>,
              diag.aiCode ? (
                <Text family="monospace" color="#2563eb">{diag.aiCode}</Text>
              ) : (
                <Text tone="secondary">-</Text>
              ),
              diag.aiName || <Text tone="secondary">-</Text>,
              diag.standardDesc || <Text tone="secondary">-</Text>,
              renderMatchBadge(getMatchStatus(diag)),
              diag.evidence ? (
                <Text size="small" tone="secondary">
                  {diag.evidence.length > 30 ? diag.evidence.substring(0, 30) + '...' : diag.evidence}
                </Text>
              ) : (
                <Text size="small" tone="tertiary">暂无证据</Text>
              ),
            ])}
          />
        </Stack>
      </Card>

      {/* Procedures Section */}
      <Card>
        <Stack gap={16}>
          <H2>手术操作信息</H2>
          
          <Table
            headers={[
              '排序',
              '手术编码',
              '手术名称',
              '备注说明',
              '证据链追溯',
            ]}
            rows={procedures.map((proc) => [
              <Badge>{proc.ord}</Badge>,
              <Text family="monospace" color="#2563eb">{proc.code}</Text>,
              <Text weight="medium">{proc.name}</Text>,
              proc.memo,
              proc.evidence ? (
                <Text size="small" tone="secondary">
                  {proc.evidence.length > 30 ? proc.evidence.substring(0, 30) + '...' : proc.evidence}
                </Text>
              ) : (
                <Text size="small" tone="tertiary">暂无证据</Text>
              ),
            ])}
          />
        </Stack>
      </Card>

      {/* Clinical Course Section */}
      <Card>
        <Stack gap={12}>
          <H2>诊疗经过</H2>
          <Divider />
          <Text style={{ lineHeight: 1.8, whiteSpace: 'pre-wrap' }}>
            {clinicalCourse}
          </Text>
        </Stack>
      </Card>

      {/* Action Buttons */}
      <Card>
        <Stack direction="row" gap={12} justify="end">
          <Button variant="outline">重置</Button>
          <Button variant="outline">导出PDF</Button>
          <Button>保存修改</Button>
        </Stack>
      </Card>

      {/* Footer Info */}
      <Text size="small" tone="tertiary" align="center">
        数据来源：AI智能编码系统 v2.1 | 最后更新：2024-01-20 14:30:00
      </Text>
    </Stack>
  );
}
