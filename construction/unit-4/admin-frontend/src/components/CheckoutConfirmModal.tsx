import React from 'react';

interface CheckoutConfirmModalProps {
  tableNumber: number;
  isOpen: boolean;
  onConfirm: () => void;
  onCancel: () => void;
}

export const CheckoutConfirmModal: React.FC<CheckoutConfirmModalProps> = ({
  tableNumber,
  isOpen,
  onConfirm,
  onCancel,
}) => {
  if (!isOpen) return null;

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
      aria-labelledby="checkout-modal-title"
    >
      <div
        style={{
          backgroundColor: '#fff',
          borderRadius: 8,
          padding: 24,
          maxWidth: 400,
          width: '90%',
        }}
      >
        <h2 id="checkout-modal-title" style={{ marginTop: 0 }}>이용 완료 확인</h2>
        <p>테이블 {tableNumber}번의 이용을 완료하시겠습니까?</p>
        <p style={{ fontSize: 14, color: '#666' }}>
          주문 내역이 과거 이력으로 이동되고, 보증금이 반환 처리됩니다.
        </p>
        <div style={{ display: 'flex', gap: 8, justifyContent: 'flex-end', marginTop: 16 }}>
          <button
            onClick={onCancel}
            style={{ padding: '8px 16px', minHeight: 44, cursor: 'pointer' }}
          >
            취소
          </button>
          <button
            onClick={onConfirm}
            style={{
              padding: '8px 16px',
              minHeight: 44,
              cursor: 'pointer',
              backgroundColor: '#1976d2',
              color: '#fff',
              border: 'none',
              borderRadius: 4,
            }}
          >
            확인
          </button>
        </div>
      </div>
    </div>
  );
};
