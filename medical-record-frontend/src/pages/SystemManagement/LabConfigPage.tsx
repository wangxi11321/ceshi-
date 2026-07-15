import React from 'react';
import { Box, Typography, Paper } from '@mui/material';

const LabConfigPage: React.FC = () => {
  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" sx={{ fontWeight: 600, mb: 2 }}>
        科室检验项配置
      </Typography>
      <Paper sx={{ p: 3 }}>
        <Typography variant="body1" color="text.secondary">
          此页面用于配置各科室的检验项目
        </Typography>
      </Paper>
    </Box>
  );
};

export default LabConfigPage;
