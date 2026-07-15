import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import PatientSearch from './PatientSearch';
import { api } from '../../services/api';

// 模拟API
jest.mock('../../services/api', () => ({
  api: {
    getPatient: jest.fn(),
  },
}));

const mockApi = api as jest.Mocked<typeof api>;

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: false,
    },
  },
});

const renderWithProviders = (component: React.ReactElement) => {
  return render(
    <QueryClientProvider client={queryClient}>
      {component}
    </QueryClientProvider>
  );
};

describe('PatientSearch', () => {
  beforeEach(() => {
    mockApi.getPatient.mockClear();
  });

  it('renders search input and button', () => {
    renderWithProviders(<PatientSearch />);
    expect(screen.getByPlaceholderText('请输入患者唯一标识符 (syxh)')).toBeInTheDocument();
    expect(screen.getByText('搜索')).toBeInTheDocument();
  });

  it('calls API when search button is clicked', async () => {
    const mockPatient = {
      syxh: '123456',
      name: '张三',
      gender: '男',
      age: 30,
      admissionDate: '2023-01-01',
      department: '内科',
      bedNumber: '101',
      diagnosis: '高血压',
    };

    mockApi.getPatient.mockResolvedValue(mockPatient);

    renderWithProviders(<PatientSearch />);

    const input = screen.getByPlaceholderText('请输入患者唯一标识符 (syxh)');
    const button = screen.getByText('搜索');

    fireEvent.change(input, { target: { value: '123456' } });
    fireEvent.click(button);

    await waitFor(() => {
      expect(mockApi.getPatient).toHaveBeenCalledWith('123456');
    });
  });

  it('shows loading state when searching', async () => {
    mockApi.getPatient.mockResolvedValue({} as any);

    renderWithProviders(<PatientSearch />);

    const input = screen.getByPlaceholderText('请输入患者唯一标识符 (syxh)');
    const button = screen.getByText('搜索');

    fireEvent.change(input, { target: { value: '123456' } });
    fireEvent.click(button);

    expect(button).toBeDisabled();
  });
});