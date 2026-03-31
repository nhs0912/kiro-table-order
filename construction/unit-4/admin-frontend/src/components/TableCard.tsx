import React from 'react';
import type { TableInfo } from '../types/table';

interface TableCardProps {
  table: TableInfo;
  onCheckout: (tableNumber: number) => void;
  onViewHistory: (tableNumber: number) => void;
  onDepositChange: (tableNumber: number, status: string) => void;
}

const statusColors: Record<string, string> = {
  AVAILABLE: '#4caf50',
  OCCUPIED: '#f44336',
};

const depositLabels: Record<string, string> = {
  NOT_COLLECTED: '미수령',
  COLLECTED: '수령',
  REFUNDED: '반환',
  FORFEITED: '미반환',
};

export const TableCard: React.FC<TableCardProps> = ({
  table,
  onCheckout,
  onViewHistory,
  onDepositChange,
}) => {
  const isOccupied = table.status === 'OCCUPIED';

  return (
    <div
      style={{
        border: '2px solid',
        borderColor: statusColors[table.status] || '#ccc',
        borderRadius: 8,
        padding: 16,
        minWidth: 140,
        textAlign: 'center',
      }}
      role="article"
      aria-label={`테이블 ${table.tableNumber}번 - ${isOccupied ? '사용중' : '비어있음'}`}
    >
      <h3 style={{ margin: '0 0 8px' }}>테이블 {table.tableNumber}</h3>
      <span
        style={{
          display: 'inline-block',
          padding: '2px 8px',
          borderRadius: 4,
          backgroundColor: statusColors[table.status],
          color: '#fff',
          fontSize: 12,
        }}
      >
        {isOccupied ? '사용중' : '비어있음'}
      </span>

      {table.depositStatus && (
        <p style={{ fontSize: 12, marginTop: 8 }}>
          보증금: {depositLabels[table.depositStatus] || table.depositStatus}
        </p>
      )}

      {isOccupied && (
        <div style={{ marginTop: 12, display: 'flex', flexDirection: 'column', gap: 4 }}>
          <button
            onClick={() => onCheckout(table.tableNumber)}
            style={{ padding: '6px 12px', minHeight: 44, cursor: 'pointer' }}
            aria-label={`테이블 ${table.tableNumber} 이용 완료`}
          >
            이용 완료
          </button>
          <button
            onClick={() => onDepositChange(table.tableNumber, 'FORFEITED')}
            style={{ padding: '6px 12px', minHeight: 44, cursor: 'pointer', color: '#d32f2f' }}
            aria-label={`테이블 ${table.tableNumber} 보증금 미반환`}
          >
            보증금 미반환
          </button>
          <button
            onClick={() => onViewHistory(table.tableNumber)}
            style={{ padding: '6px 12px', minHeight: 44, cursor: 'pointer' }}
            aria-label={`테이블 ${table.tableNumber} 과거 내역`}
          >
            과거 내역
          </button>
        </div>
      )}
    </div>
  );
};
