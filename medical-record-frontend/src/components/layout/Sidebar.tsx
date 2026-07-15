import React, { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { Box, Typography, Button, Collapse } from '@mui/material';
import { Home, Dashboard, BarChart, Settings, AddCircle, ExpandMore, ExpandLess } from '@mui/icons-material';

const Sidebar: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const [systemMenuOpen, setSystemMenuOpen] = useState(false);
  const [recordMenuOpen, setRecordMenuOpen] = useState(false);

  const isActive = (path: string) => location.pathname === path;

  const handleNavigate = (path: string) => {
    navigate(path);
  };

  const handleSystemMenuClick = () => {
    setSystemMenuOpen(!systemMenuOpen);
  };

  const handleRecordMenuClick = () => {
    setRecordMenuOpen(!recordMenuOpen);
  };

  const navItems = [
    { name: '首页', icon: <Home />, path: '/' },
    { name: '工作台', icon: <Dashboard />, path: '/patient/management' },
    { 
      name: '病历生成', 
      icon: <AddCircle />, 
      path: '/record',
      hasSubmenu: true,
      submenu: [
        { name: '出院记录生成', path: '/record/generation' },
      ]
    },
    { name: '统计报表', icon: <BarChart />, path: '/statistics' },
    { 
      name: '系统管理', 
      icon: <Settings />, 
      path: '/system',
      hasSubmenu: true,
      submenu: [
        { name: '科室检验项配置', path: '/system/lab-config' },
      ]
    },
  ];

  return (
    <Box
      sx={{
        width: 200,
        height: '100vh',
        position: 'fixed',
        left: 0,
        top: 0,
        backgroundColor: '#FFFFFF',
        borderRight: '1px solid #E2E8F0',
        display: 'flex',
        flexDirection: 'column',
        boxShadow: '0 1px 3px rgba(0,0,0,0.05)',
      }}
    >
      {/* Logo */}
      <Box
        sx={{
          padding: '24px',
          borderBottom: '1px solid #E2E8F0',
        }}
      >
        <Typography
          variant="h6"
          component="div"
          sx={{
            fontWeight: 600,
            color: '#0EA5E9',
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
          }}
        >
          AI临床管理平台
        </Typography>
      </Box>

      {/* 导航菜单 */}
      <Box sx={{ flex: 1, padding: '16px 0' }}>
        {navItems.map((item) => (
          <Box key={item.path}>
            {item.hasSubmenu ? (
              <>
                <Button
                  onClick={item.name === '病历生成' ? handleRecordMenuClick : handleSystemMenuClick}
                  sx={{
                    width: '100%',
                    justifyContent: 'flex-start',
                    padding: '12px 24px',
                    margin: '4px 0',
                    borderRadius: '8px',
                    color: isActive(item.path) || (item.name === '病历生成' ? recordMenuOpen : systemMenuOpen) ? '#0EA5E9' : '#475569',
                    backgroundColor: isActive(item.path) || (item.name === '病历生成' ? recordMenuOpen : systemMenuOpen) ? 'rgba(14, 165, 233, 0.1)' : 'transparent',
                    '&:hover': {
                      backgroundColor: 'rgba(14, 165, 233, 0.05)',
                    },
                    '& .MuiButton-startIcon': {
                      minWidth: '24px',
                    },
                    '& .MuiButton-endIcon': {
                      marginLeft: 'auto',
                    },
                  }}
                  startIcon={item.icon}
                  endIcon={(item.name === '病历生成' ? recordMenuOpen : systemMenuOpen) ? <ExpandLess /> : <ExpandMore />}
                >
                  {item.name}
                </Button>
                <Collapse in={item.name === '病历生成' ? recordMenuOpen : systemMenuOpen} timeout="auto" unmountOnExit>
                  <Box sx={{ pl: 4 }}>
                    {item.submenu?.map((subItem) => (
                      <Button
                        key={subItem.path}
                        onClick={() => handleNavigate(subItem.path)}
                        sx={{
                          width: '100%',
                          justifyContent: 'flex-start',
                          padding: '8px 16px',
                          margin: '2px 0',
                          borderRadius: '8px',
                          color: isActive(subItem.path) ? '#0EA5E9' : '#475569',
                          backgroundColor: isActive(subItem.path) ? 'rgba(14, 165, 233, 0.1)' : 'transparent',
                          '&:hover': {
                            backgroundColor: 'rgba(14, 165, 233, 0.05)',
                          },
                          fontSize: '0.875rem',
                        }}
                      >
                        {subItem.name}
                      </Button>
                    ))}
                  </Box>
                </Collapse>
              </>
            ) : (
              <Button
                onClick={() => handleNavigate(item.path)}
                sx={{
                  width: '100%',
                  justifyContent: 'flex-start',
                  padding: '12px 24px',
                  margin: '4px 0',
                  borderRadius: '8px',
                  color: isActive(item.path) ? '#0EA5E9' : '#475569',
                  backgroundColor: isActive(item.path) ? 'rgba(14, 165, 233, 0.1)' : 'transparent',
                  '&:hover': {
                    backgroundColor: 'rgba(14, 165, 233, 0.05)',
                  },
                }}
                startIcon={item.icon}
              >
                {item.name}
              </Button>
            )}
          </Box>
        ))}
      </Box>
    </Box>
  );
};

export default Sidebar;