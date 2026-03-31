import * as fc from 'fast-check';

type DepositStatus = 'NOT_COLLECTED' | 'COLLECTED' | 'REFUNDED' | 'FORFEITED';

const VALID_TRANSITIONS: Record<string, DepositStatus[]> = {
  NOT_COLLECTED: ['COLLECTED'],
  COLLECTED: ['REFUNDED', 'FORFEITED'],
  REFUNDED: [],
  FORFEITED: [],
};

function canTransition(from: DepositStatus, to: DepositStatus): boolean {
  return VALID_TRANSITIONS[from]?.includes(to) ?? false;
}

describe('보증금 상태 전이 PBT', () => {
  const allStatuses: DepositStatus[] = ['NOT_COLLECTED', 'COLLECTED', 'REFUNDED', 'FORFEITED'];

  test('유효 전이는 항상 성공', () => {
    const validPairs: [DepositStatus, DepositStatus][] = [
      ['NOT_COLLECTED', 'COLLECTED'],
      ['COLLECTED', 'REFUNDED'],
      ['COLLECTED', 'FORFEITED'],
    ];

    fc.assert(
      fc.property(
        fc.constantFrom(...validPairs),
        ([from, to]) => {
          expect(canTransition(from, to)).toBe(true);
        }
      )
    );
  });

  test('종료 상태에서는 어떤 전이도 불가', () => {
    const terminalStatuses: DepositStatus[] = ['REFUNDED', 'FORFEITED'];

    fc.assert(
      fc.property(
        fc.constantFrom(...terminalStatuses),
        fc.constantFrom(...allStatuses),
        (terminal, target) => {
          expect(canTransition(terminal, target)).toBe(false);
        }
      )
    );
  });

  test('자기 자신으로의 전이는 불가', () => {
    fc.assert(
      fc.property(
        fc.constantFrom(...allStatuses),
        (status) => {
          expect(canTransition(status, status)).toBe(false);
        }
      )
    );
  });
});
