import React from 'react';
import { useLocation } from 'react-router-dom';
import {
  AppBar,
  Toolbar,
  Typography,
  Box,
  IconButton,
  InputBase,
  Badge,
  Avatar,
  Breadcrumbs,
  Link,
} from '@mui/material';
import { Search, Notifications, Person } from '@mui/icons-material';

const Header: React.FC = () => {
  const location = useLocation();

  // 生成面包屑路径
  const getBreadcrumbs = () => {
    const pathParts = location.pathname.split('/').filter(Boolean);
    const breadcrumbs = [
      { name: '首页', path: '/' }
    ];

    let currentPath = '';
    pathParts.forEach((part) => {
      currentPath += `/${part}`;
      breadcrumbs.push({ 
        name: part.charAt(0).toUpperCase() + part.slice(1), 
        path: currentPath 
      });
    });

    return breadcrumbs;
  };

  return (
    <AppBar
      position="fixed"
      sx={{
        height: 64,
        backgroundColor: '#FFFFFF',
        borderBottom: '1px solid #E2E8F0',
        boxShadow: '0 1px 3px rgba(0,0,0,0.05)',
        left: 200, // 与左侧导航栏宽度一致
        width: 'calc(100% - 200px)',
      }}
    >
      <Toolbar sx={{ height: '100%', padding: '0 24px' }}>
        {/* 左侧面包屑 */}
        <Box sx={{ flex: 1, display: 'flex', alignItems: 'center' }}>
          <Breadcrumbs separator="/" sx={{ '& .MuiBreadcrumbs-separator': { color: '#94A3B8' } }}>
            {getBreadcrumbs().map((breadcrumb, index) => (
              <Link
                key={index}
                underline="hover"
                color={index === getBreadcrumbs().length - 1 ? '#1E293B' : '#64748B'}
                href={breadcrumb.path}
                sx={{
                  fontSize: '14px',
                  fontWeight: index === getBreadcrumbs().length - 1 ? 600 : 400,
                }}
              >
                {breadcrumb.name}
              </Link>
            ))}
          </Breadcrumbs>
        </Box>

        {/* 右侧搜索框、通知图标、用户头像 */}
        <Box sx={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
          {/* 搜索框 */}
          <Box
            sx={{
              position: 'relative',
              backgroundColor: '#F5F7FA',
              borderRadius: 24,
              padding: '0 16px',
              display: 'flex',
              alignItems: 'center',
              width: 240,
            }}
          >
            <IconButton size="small" sx={{ color: '#64748B' }}>
              <Search />
            </IconButton>
            <InputBase
              placeholder="搜索..."
              sx={{
                ml: 1,
                flex: 1,
                fontSize: '14px',
                color: '#475569',
                '& .MuiInputBase-input': {
                  padding: '8px 0',
                },
              }}
            />
          </Box>

          {/* 通知图标 */}
          <IconButton size="large" sx={{ color: '#64748B' }}>
            <Badge badgeContent={3} color="warning">
              <Notifications />
            </Badge>
          </IconButton>

          {/* 用户头像 */}
          <Avatar
            sx={{
              width: 36,
              height: 36,
              backgroundColor: '#0EA5E9',
              color: '#FFFFFF',
              fontWeight: 600,
            }}
          >
            <Person />
          </Avatar>
        </Box>
      </Toolbar>
    </AppBar>
  );
};

export default Header;
