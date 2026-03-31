# Unit 4: 테이블 + 보증금 + 세션 — Functional Design

## 1. 컴포넌트 상세 설계

### 1.1 백엔드 패키지 구조

```
backend/src/main/java/com/tableorder/
├── table/
│   ├── controller/
│   │   └── TableController.java
│   ├── service/
│   │   ├── TableService.java
│   │   └── TableSessionService.java
│   ├── dto/
│   │   ├── TableResponse.java
│   │   ├── TableAssignRequest.java
│   │   ├── TableAssignResponse.java
│   │   ├── TableSetupRequest.java
│   │   └── TableHistoryResponse.java
│   ├── model/
│   │   ├── Table.java
│   │   └── TableSession.java
│   └── repository/
│       ├── TableRepository.java
│       └── TableSessionRepository.java
├── deposit/
│   ├── controller/
│   │   └── DepositController.java
│   ├── service/
│   │   └── DepositService.java
│   ├── dto/
│   │   ├── DepositResponse.java
│   │   └── DepositStatusRequest.java
│   ├── model/
│   │   └── Deposit.java
│   └── repository/
│       └── DepositRepository.java
```

### 1.2 DynamoDB 테이블 스키마

**Tables 테이블**
```
PK: storeId (String)
SK: tableNumber (Number)
Attributes:
  - status (String: AVAILABLE/OCCUPIED)
  - pin (String, 4~6자리)
  - currentSessionId (String, nullable)
  - createdAt (String, ISO-8601)
  - updatedAt (String, ISO-8601)
```

**TableSessions 테이블**
```
PK: sessionId (String)
Attributes:
  - storeId (String)
  - tableNumber (Number)
  - startTime (String, ISO-8601)
  - endTime (String, ISO-8601, nullable)
  - status (String: ACTIVE/COMPLETED)
  - createdAt (String, ISO-8601)
GSI: StoreTableIndex
  PK: storeId
  SK: tableNumber
```

**Deposits 테이블**
```
PK: storeId#date (String, e.g. "store-001#2026-03-31")
SK: tableNumber (Number)
Attributes:
  - amount (Number, 10000)
  - status (String: NOT_COLLECTED/COLLECTED/REFUNDED/FORFEITED)
  - sessionId (String)
  - createdAt (String, ISO-8601)
  - updatedAt (String, ISO-8601)
```

### 1.3 API 상세

**GET /api/stores/{storeId}/tables**
```
Response 200:
{
  "success": true,
  "data": [
    {
      "tableNumber": 1,
      "status": "AVAILABLE",
      "currentSessionId": null,
      "depositStatus": null
    },
    {
      "tableNumber": 2,
      "status": "OCCUPIED",
      "currentSessionId": "session-xxx",
      "depositStatus": "COLLECTED"
    }
  ]
}
```

**POST /api/stores/{storeId}/tables/assign**
```
Response 200:
{
  "success": true,
  "data": {
    "tableNumber": 3,
    "sessionId": "session-xxx",
    "depositStatus": "COLLECTED"
  }
}
Response 409:
{
  "success": false,
  "error": "NO_AVAILABLE_TABLE",
  "message": "빈 테이블이 없습니다"
}
```

**POST /api/stores/{storeId}/tables/{tableNumber}/setup**
```
Request:
  { "pin": "1234" }
Response 200:
{
  "success": true,
  "data": {
    "tableNumber": 5,
    "sessionId": "session-xxx",
    "pin": "1234"
  }
}
```

**POST /api/stores/{storeId}/tables/{tableNumber}/checkout**
```
Response 200:
{
  "success": true,
  "data": {
    "tableNumber": 5,
    "previousSessionId": "session-xxx",
    "depositStatus": "REFUNDED"
  }
}
```

**GET /api/stores/{storeId}/tables/{tableNumber}/history**
```
Query Params: ?date=2026-03-31 (optional)
Response 200:
{
  "success": true,
  "data": [
    {
      "orderId": "order-001",
      "orderedMenuName": "빅맥",
      "receivedMenuName": "징거버거",
      "totalAmount": 8000,
      "status": "COMPLETED",
      "createdAt": "2026-03-31T12:00:00Z"
    }
  ]
}
```

**PATCH /api/stores/{storeId}/deposits/{tableNumber}/status**
```
Request:
  { "status": "REFUNDED" }
Response 200:
{
  "success": true,
  "data": {
    "tableNumber": 5,
    "status": "REFUNDED",
    "amount": 10000
  }
}
```

**GET /api/stores/{storeId}/deposits**
```
Response 200:
{
  "success": true,
  "data": [
    {
      "tableNumber": 1,
      "amount": 10000,
      "status": "COLLECTED",
      "sessionId": "session-xxx"
    }
  ]
}
```

### 1.4 테이블 자동 배정 로직

```
1. Tables에서 storeId의 모든 테이블 조회
2. status == AVAILABLE인 테이블 필터링
3. 빈 테이블 없음 → 409 NO_AVAILABLE_TABLE
4. tableNumber 오름차순 정렬 → 첫 번째 선택
5. 새 TableSession 생성 (status: ACTIVE)
6. Table 상태 업데이트 (OCCUPIED, currentSessionId 설정)
7. Deposit 생성 (status: COLLECTED, amount: 10000)
8. 배정 결과 반환
```

### 1.5 이용 완료(Checkout) 로직

```
1. Table 조회 → OCCUPIED 확인
2. 현재 세션의 주문 내역 아카이브 (Unit 3 인터페이스 호출)
3. TableSession 종료 (endTime 설정, status: COMPLETED)
4. Table 상태 업데이트 (AVAILABLE, currentSessionId: null)
5. Deposit 상태 → REFUNDED
6. 결과 반환
```

### 1.6 보증금 상태 전이

```
NOT_COLLECTED → COLLECTED (테이블 배정 시)
COLLECTED → REFUNDED (이용 완료 시)
COLLECTED → FORFEITED (무단이탈 시, 관리자 수동)
```

## 2. 프론트엔드 설계 (관리자)

### 2.1 관리자 앱 컴포넌트

```
admin-frontend/src/
├── pages/
│   └── TableManagementPage.tsx
├── components/
│   ├── TableGrid.tsx              # 20개 테이블 그리드
│   ├── TableCard.tsx              # 개별 테이블 카드
│   ├── TableAssignButton.tsx      # 자동 배정 버튼
│   ├── CheckoutConfirmModal.tsx   # 이용 완료 확인 팝업
│   ├── DepositStatusButton.tsx    # 보증금 상태 변경
│   ├── OrderHistoryModal.tsx      # 과거 주문 내역 모달
│   └── OrderDeleteButton.tsx      # 주문 삭제 버튼
├── services/
│   ├── tableApi.ts
│   └── depositApi.ts
└── types/
    ├── table.ts
    └── deposit.ts
```

## 3. PBT 설계

### 3.1 테이블 자동 배정 속성 (jqwik)

```
Property 1: 항상 가장 낮은 번호의 빈 테이블 선택
  ∀ tables ∈ TablesWithAtLeastOneAvailable:
    assign(tables).tableNumber == min(available(tables).tableNumber)

Property 2: 만석 시 항상 실패
  ∀ tables where all OCCUPIED:
    assign(tables) throws NoAvailableTableException
```

### 3.2 보증금 상태 전이 속성 (jqwik)

```
Property 3: 유효 전이만 허용
  ∀ (currentStatus, newStatus) ∈ ValidTransitions:
    changeStatus(currentStatus, newStatus) == success

Property 4: 무효 전이 거부
  ∀ (currentStatus, newStatus) ∉ ValidTransitions:
    changeStatus(currentStatus, newStatus) throws InvalidTransitionException
```

### 3.3 이용 완료 속성 (jqwik)

```
Property 5: 완료 후 테이블 AVAILABLE + 보증금 REFUNDED
  ∀ occupiedTable:
    checkout(occupiedTable) → table.status == AVAILABLE ∧ deposit.status == REFUNDED
```
