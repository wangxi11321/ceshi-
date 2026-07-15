/**
 * 患者上下文组件 - 顶部固定显示患者基本信息
 * 功能：简洁展示患者基本信息，方便医生随时核对
 */

import React from 'react';
import { Paper, Typography, Box, Chip, Divider } from '@mui/material';
import { Person, CalendarToday, Assignment, LocalHospital } from '@mui/icons-material';

// 类型定义直接内联在组件文件中
interface PatientContext {
  name: string;
  gender: '男' | '女' | '未知';
  age: number;
  hospitalId: string;
  medicalRecordNo: string;
  admissionDate: string;
  dischargeDate?: string;
  department: string;
}

interface PatientContextBarProps {
  patient: PatientContext;
}

/**
 * 患者上下文组件
 * 固定在页面顶部，展示患者核心信息
 */
const PatientContextBar: React.FC<PatientContextBarProps> = ({ patient }) => {
  // 格式化日期显示
  const formatDate = (dateStr: string) => {
    if (!dateStr) return '-';
    const date = new Date(dateStr);
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
    });
  };

  // 计算住院天数
  const getHospitalDays = () => {
    const admission = new Date(patient.admissionDate);
    const discharge = patient.dischargeDate ? new Date(patient.dischargeDate) : new Date();
    const diffTime = Math.abs(discharge.getTime() - admission.getTime());
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return diffDays;
  };

  return (
    <Paper
      elevation={2}
      sx={{
        position: 'sticky',
        top: 64, // Header高度
        zIndex: 100,
        px: 3,
        py: 2,
        background: 'linear-gradient(135deg, #ffffff 0%, #f8fafc 100%)',
        borderBottom: '2px solid',
        borderColor: 'primary.main',
      }}
    >
      <Box sx={{ display: 'flex', alignItems: 'center', gap: 3, flexWrap: 'wrap' }}>
        {/* 患者姓名和性别年龄 */}
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
          <Person color="primary" />
          <Typography variant="h6" fontWeight="bold" color="primary.main">
            {patient.name}
          </Typography>
          <Chip
            size="small"
            label={`${patient.gender} · ${patient.age}岁`}
            color={patient.gender === '男' ? 'primary' : 'secondary'}
            variant="outlined"
          />
        </Box>

        <Divider orientation="vertical" flexItem />

        {/* 住院号 */}
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <LocalHospital fontSize="small" color="action" />
          <Typography variant="body2" color="text.secondary">
            住院号
          </Typography>
          <Typography variant="body1" fontWeight="medium">
            {patient.hospitalId}
          </Typography>
        </Box>

        {/* 病案号 */}
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <Assignment fontSize="small" color="action" />
          <Typography variant="body2" color="text.secondary">
            病案号
          </Typography>
          <Typography variant="body1" fontWeight="medium">
            {patient.medicalRecordNo}
          </Typography>
        </Box>

        <Divider orientation="vertical" flexItem />

        {/* 入院信息 */}
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <CalendarToday fontSize="small" color="action" />
          <Typography variant="body2" color="text.secondary">
            入院
          </Typography>
          <Typography variant="body1" fontWeight="medium">
            {formatDate(patient.admissionDate)}
          </Typography>
        </Box>

        {/* 科室 */}
        <Chip
          size="small"
          label={patient.department}
          color="info"
          variant="filled"
          sx={{ fontWeight: 500 }}
        />

        {/* 住院天数 */}
        <Chip
          size="small"
          label={`住院 ${getHospitalDays()} 天`}
          color="default"
          variant="outlined"
          sx={{ ml: 'auto' }}
        />
      </Box>
    </Paper>
  );
};

export default PatientContextBar;
