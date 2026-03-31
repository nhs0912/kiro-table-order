import api from './api';
import type { TableInfo, TableAssignResult, CheckoutResult, OrderHistory } from '../types/table';

interface ApiResponse<T> {
  success: boolean;
  data: T;
  error?: string;
  message?: string;
}

export const tableApi = {
  getAllTables: (storeId: string) =>
    api.get<ApiResponse<TableInfo[]>>(`/api/stores/${storeId}/tables`).then(r => r.data.data),

  assignTable: (storeId: string) =>
    api.post<ApiResponse<TableAssignResult>>(`/api/stores/${storeId}/tables/assign`).then(r => r.data.data),

  setupTable: (storeId: string, tableNumber: number, pin: string) =>
    api.post<ApiResponse<any>>(`/api/stores/${storeId}/tables/${tableNumber}/setup`, { pin }).then(r => r.data.data),

  checkout: (storeId: string, tableNumber: number) =>
    api.post<ApiResponse<CheckoutResult>>(`/api/stores/${storeId}/tables/${tableNumber}/checkout`).then(r => r.data.data),

  getHistory: (storeId: string, tableNumber: number, date?: string) => {
    const params = date ? { date } : {};
    return api.get<ApiResponse<OrderHistory[]>>(`/api/stores/${storeId}/tables/${tableNumber}/history`, { params }).then(r => r.data.data);
  },
};
