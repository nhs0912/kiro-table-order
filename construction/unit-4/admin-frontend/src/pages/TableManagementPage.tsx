import React, { useEffect, useState, useCallback } from 'react';
import { TableGrid } from '../components/TableGrid';
import { CheckoutConfirmModal } from '../components/CheckoutConfirmModal';
import { OrderHistoryModal } from '../components/OrderHistoryModal';
import { tableApi } from '../services/tableApi';
import { depositApi } from '../services/depositApi';
import type { TableInfo, OrderHistory } from '../types/table';
import type { DepositStatusType } from '../types/deposit';

const STORE_ID = 'store-001';

export const TableManagementPage: React.FC = () => {
  const [tables, setTables] = useState<TableInfo[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Checkout modal
  const [checkoutTable, setCheckoutTable] = useState<number | null>(null);

  // History modal
  const [historyTable, setHistoryTable] = useState<number | null>(null);
  const [historyOrders, setHistoryOrders] = useState<OrderHistory[]>([]);

  const fetchTables = useCallback(async () => {
    try {
      setLoading(true);
      const data = await tableApi.getAllTables(STORE_ID);
      setTables(data);
      setError(null);
    } catch {
      setError('테이블 목록을 불러오는데 실패했습니다');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchTables();
  }, [fetchTables]);

  const handleAssign = async () => {
    try {
      await tableApi.assignTable(STORE_ID);
      await fetchTables();
    } catch (err: any) {
      const message = err?.response?.data?.message || '테이블 배정에 실패했습니다';
      alert(message);
    }
  };

  const handleCheckout = async () => {
    if (checkoutTable === null) return;
    try {
      await tableApi.checkout(STORE_ID, checkoutTable);
      setCheckoutTable(null);
      await fetchTables();
    } catch {
      alert('이용 완료 처리에 실패했습니다');
    }
  };

  const handleDepositChange = async (tableNumber: number, status: string) => {
    const confirmed = window.confirm(
      `테이블 ${tableNumber}번의 보증금을 "${status === 'FORFEITED' ? '미반환' : status}" 처리하시겠습니까?`
    );
    if (!confirmed) return;

    try {
      await depositApi.updateStatus(STORE_ID, tableNumber, status as DepositStatusType);
      await fetchTables();
    } catch {
      alert('보증금 상태 변경에 실패했습니다');
    }
  };

  const handleViewHistory = async (tableNumber: number) => {
    setHistoryTable(tableNumber);
    try {
      const orders = await tableApi.getHistory(STORE_ID, tableNumber);
      setHistoryOrders(orders);
    } catch {
      setHistoryOrders([]);
    }
  };

  const handleDateFilter = async (date: string) => {
    if (historyTable === null) return;
    try {
      const orders = await tableApi.getHistory(STORE_ID, historyTable, date);
      setHistoryOrders(orders);
    } catch {
      setHistoryOrders([]);
    }
  };

  if (loading) return <p>로딩 중...</p>;
  if (error) return <p style={{ color: 'red' }}>{error}</p>;

  const availableCount = tables.filter(t => t.status === 'AVAILABLE').length;
  const occupiedCount = tables.filter(t => t.status === 'OCCUPIED').length;

  return (
    <div style={{ padding: 16 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <div>
          <h1 style={{ margin: 0 }}>테이블 관리</h1>
          <p style={{ margin: '4px 0', color: '#666' }}>
            비어있음: {availableCount} / 사용중: {occupiedCount} / 전체: {tables.length}
          </p>
        </div>
        <button
          onClick={handleAssign}
          disabled={availableCount === 0}
          style={{
            padding: '12px 24px',
            minHeight: 44,
            cursor: availableCount === 0 ? 'not-allowed' : 'pointer',
            backgroundColor: availableCount === 0 ? '#ccc' : '#4caf50',
            color: '#fff',
            border: 'none',
            borderRadius: 4,
            fontSize: 16,
          }}
          aria-label="테이블 자동 배정"
        >
          테이블 자동 배정
        </button>
      </div>

      <TableGrid
        tables={tables}
        onCheckout={(tn) => setCheckoutTable(tn)}
        onViewHistory={handleViewHistory}
        onDepositChange={handleDepositChange}
      />

      <CheckoutConfirmModal
        tableNumber={checkoutTable ?? 0}
        isOpen={checkoutTable !== null}
        onConfirm={handleCheckout}
        onCancel={() => setCheckoutTable(null)}
      />

      <OrderHistoryModal
        tableNumber={historyTable ?? 0}
        isOpen={historyTable !== null}
        orders={historyOrders}
        onClose={() => setHistoryTable(null)}
        onDateFilter={handleDateFilter}
      />
    </div>
  );
};
