import React from 'react';
import { TableCard } from './TableCard';
import type { TableInfo } from '../types/table';

interface TableGridProps {
  tables: TableInfo[];
  onCheckout: (tableNumber: number) => void;
  onViewHistory: (tableNumber: number) => void;
  onDepositChange: (tableNumber: number, status: string) => void;
}

export const TableGrid: React.FC<TableGridProps> = ({
  tables,
  onCheckout,
  onViewHistory,
  onDepositChange,
}) => {
  return (
    <div
      style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fill, minmax(160px, 1fr))',
        gap: 16,
        padding: 16,
      }}
      role="list"
      aria-label="테이블 목록"
    >
      {tables.map((table) => (
        <div key={table.tableNumber} role="listitem">
          <TableCard
            table={table}
            onCheckout={onCheckout}
            onViewHistory={onViewHistory}
            onDepositChange={onDepositChange}
          />
        </div>
      ))}
    </div>
  );
};
