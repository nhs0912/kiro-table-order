export type DepositStatusType = 'NOT_COLLECTED' | 'COLLECTED' | 'REFUNDED' | 'FORFEITED';

export interface DepositInfo {
  tableNumber: number;
  amount: number;
  status: DepositStatusType;
  sessionId: string | null;
}
