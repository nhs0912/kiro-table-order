import api from './api';
import type { DepositInfo, DepositStatusType } from '../types/deposit';

interface ApiResponse<T> {
  success: boolean;
  data: T;
}

export const depositApi = {
  getAllDeposits: (storeId: string) =>
    api.get<ApiResponse<DepositInfo[]>>(`/api/stores/${storeId}/deposits`).then(r => r.data.data),

  updateStatus: (storeId: string, tableNumber: number, status: DepositStatusType) =>
    api.patch<ApiResponse<DepositInfo>>(`/api/stores/${storeId}/deposits/${tableNumber}/status`, { status }).then(r => r.data.data),
};
