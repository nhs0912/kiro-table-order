import * as fc from 'fast-check';

interface TableInfo {
  tableNumber: number;
  status: 'AVAILABLE' | 'OCCUPIED';
}

function assignTable(tables: TableInfo[]): TableInfo | null {
  const available = tables
    .filter(t => t.status === 'AVAILABLE')
    .sort((a, b) => a.tableNumber - b.tableNumber);
  return available.length > 0 ? available[0] : null;
}

describe('테이블 자동 배정 PBT', () => {
  const tableGen = (count: number, minAvailable: number) =>
    fc.array(fc.boolean(), { minLength: count, maxLength: count }).filter(
      (arr) => arr.filter(Boolean).length >= minAvailable
    ).map((arr) =>
      arr.map((isAvailable, i): TableInfo => ({
        tableNumber: i + 1,
        status: isAvailable ? 'AVAILABLE' : 'OCCUPIED',
      }))
    );

  test('항상 가장 낮은 번호의 빈 테이블이 선택된다', () => {
    fc.assert(
      fc.property(tableGen(20, 1), (tables) => {
        const result = assignTable(tables);
        expect(result).not.toBeNull();

        const allAvailable = tables
          .filter(t => t.status === 'AVAILABLE')
          .map(t => t.tableNumber);
        const minAvailable = Math.min(...allAvailable);

        expect(result!.tableNumber).toBe(minAvailable);
      })
    );
  });

  test('만석 시 항상 null 반환', () => {
    fc.assert(
      fc.property(tableGen(20, 0).filter(ts => ts.every(t => t.status === 'OCCUPIED')), (tables) => {
        const result = assignTable(tables);
        expect(result).toBeNull();
      })
    );
  });
});
