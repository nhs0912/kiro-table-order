import React, { useState } from 'react';
import type { OrderHistory } from '../types/table';

interface OrderHistoryModalProps {
  tableNumber: number;
  isOpen: boolean;
  orders: OrderHistory[];
  onClose: () => void;
  onDateFilter: (date: string) => void;
}

export const OrderHistoryModal: React.FC<OrderHistoryModalProps> = ({
  tableNumber,
  isOpen,
  orders,
  onClose,
  onDateFilter,
}) => {
  const [filterDate, setFilterDate] = useState('');

  if (!isOpen) return null;

  const handleDateChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const date = e.target.value;
    setFilterDate(date);
    if (date) onDateFilter(date);
  };

  return (
    <div
      style={{
        position: 'fixed',
        inset: 0,
        backgroundColor: 'rgba(0,0,0,0.5)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 1000,
      }}
      role="dialog"
      aria-modal="true"
      aria-labelledby="history-modal-title"
    >
      <div
        style={{
          backgroundColor: '#fff',
          borderRadius: 8,
          padding: 24,
          maxWidth: 600,
          width: '90%',
          maxHeight: '80vh',
          overflow: 'auto',
        }}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h2 id="history-modal-title" style={{ margin: 0 }}>
            테이블 {tableNumber} 과거 주문 내역
          </h2>
          <button onClick={onClose} aria-label="닫기" style={{ cursor: 'pointer', minHeight: 44, minWidth: 44 }}>
            ✕
          </button>
        </div>

        <div style={{ margin: '16px 0' }}>
          <label htmlFor="date-filter">날짜 필터: </label>
          <input
            id="date-filter"
            type="date"
            value={filterDate}
            onChange={handleDateChange}
            style={{ padding: 4 }}
          />
        </div>

        {orders.length === 0 ? (
          <p style={{ color: '#666' }}>주문 내역이 없습니다.</p>
        ) : (
          <table style={{ width: '100%', borderCollapse: 'collapse' }} role="table">
            <thead>
              <tr>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #ddd' }}>주문번호</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #ddd' }}>주문 메뉴</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #ddd' }}>받은 메뉴</th>
                <th style={{ textAlign: 'right', padding: 8, borderBottom: '1px solid #ddd' }}>금액</th>
                <th style={{ textAlign: 'center', padding: 8, borderBottom: '1px solid #ddd' }}>상태</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((order) => (
                <tr key={order.orderId}>
                  <td style={{ padding: 8, borderBottom: '1px solid #eee' }}>{order.orderId}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #eee' }}>{order.orderedMenuName}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #eee' }}>{order.receivedMenuName}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #eee', textAlign: 'right' }}>
                    {order.totalAmount.toLocaleString()}원
                  </td>
                  <td style={{ padding: 8, borderBottom: '1px solid #eee', textAlign: 'center' }}>
                    {order.status}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};
