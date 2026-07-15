import type { Meta, StoryObj } from '@storybook/react';
import { colors } from './colors';
import { Box, Typography, Grid, Paper } from '@mui/material';

const meta: Meta = {
  title: 'Design System/Colors',
  parameters: {
    docs: {
      description: {
        component: '医疗记录系统设计系统色彩规范，遵循医疗行业专业、严谨、可信赖的视觉风格。',
      },
    },
  },
};

export default meta;

// 颜色展示组件
const ColorSwatch = ({ name, color }: { name: string; color: string }) => (
  <Box sx={{ mb: 2 }}>
    <Paper
      elevation={2}
      sx={{
        width: '100%',
        height: 80,
        bgcolor: color,
        mb: 1,
        borderRadius: 1,
        border: '1px solid #e0e0e0',
      }}
    />
    <Typography variant="caption" display="block" fontWeight={500}>
      {name}
    </Typography>
    <Typography variant="caption" color="text.secondary" display="block">
      {color}
    </Typography>
  </Box>
);

// 主色调
export const Primary: StoryObj = {
  render: () => (
    <Grid container spacing={2}>
      {Object.entries(colors.primary).map(([key, value]) => (
        <Grid item xs={6} sm={4} md={3} lg={2} key={key}>
          <ColorSwatch name={`primary.${key}`} color={value} />
        </Grid>
      ))}
    </Grid>
  ),
};

// 次要色
export const Secondary: StoryObj = {
  render: () => (
    <Grid container spacing={2}>
      {Object.entries(colors.secondary).map(([key, value]) => (
        <Grid item xs={6} sm={4} md={3} lg={2} key={key}>
          <ColorSwatch name={`secondary.${key}`} color={value} />
        </Grid>
      ))}
    </Grid>
  ),
};

// 语义化颜色
export const Semantic: StoryObj = {
  render: () => (
    <Grid container spacing={2}>
      {Object.entries(colors.semantic).map(([key, value]) => (
        <Grid item xs={6} sm={3} key={key}>
          <ColorSwatch name={key} color={value} />
        </Grid>
      ))}
    </Grid>
  ),
};

// 灰度色阶
export const GrayScale: StoryObj = {
  render: () => (
    <Grid container spacing={2}>
      {Object.entries(colors.gray).map(([key, value]) => (
        <Grid item xs={6} sm={4} md={3} lg={2} key={key}>
          <ColorSwatch name={`gray.${key}`} color={value} />
        </Grid>
      ))}
    </Grid>
  ),
};

// 医疗专用色
export const Medical: StoryObj = {
  render: () => (
    <Grid container spacing={2}>
      {Object.entries(colors.medical).map(([key, value]) => (
        <Grid item xs={6} sm={4} md={3} key={key}>
          <ColorSwatch name={`medical.${key}`} color={value} />
        </Grid>
      ))}
    </Grid>
  ),
};

// 背景色
export const Background: StoryObj = {
  render: () => (
    <Grid container spacing={2}>
      {Object.entries(colors.background).map(([key, value]) => (
        <Grid item xs={6} sm={4} key={key}>
          <ColorSwatch name={`background.${key}`} color={value} />
        </Grid>
      ))}
    </Grid>
  ),
};
