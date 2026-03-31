export interface TableInfo {
  tableNumber: number;
  status: 'AVAILABLE' | 'OCCUPIED';
  currentSessionId: string | null;
  depositStatus: string | null;
}

export interface TableAssignResult {
  tableNumber: number;
  sessionId: string;
  depositStatus: string;
}

export interface CheckoutResult {
  tableNumber: number;
  previousSessionId: string;
  depositStatus: string;
}

export interface OrderHistory {
  orderId: string;
  orderedMenuName: string;
  receivedMenuName: string;
  totalAmount: number;
  status: string;
  createdAt: string;
}
