# 테이블오더 서비스 — Units (5인 분담)

## 분담 원칙

- 각 유닛은 독립적으로 개발 가능하도록 도메인 경계 기준으로 분리
- 공통 인프라(Unit 1)를 먼저 구축한 후 나머지 유닛이 병렬 진행
- 프론트엔드는 해당 도메인의 백엔드 담당자가 함께 구현 (풀스택)
- 유닛 간 의존성은 인터페이스(API 계약)로 해결

## 의존성 그래프

```
Unit 1 (공통 인프라 + 인증)
    │
    ├──▶ Unit 2 (메뉴 도메인)
    │        │
    ├──▶ Unit 3 (주문 + Forward Order 핵심)
    │        │
    ├──▶ Unit 4 (테이블 + 보증금 + 세션)
    │        │
    └──▶ Unit 5 (관리자 대시보드 + SSE + 브랜드주문)
             │
             └──▶ Unit 3 (SSE 이벤트 발행은 Unit 3에서)
```

---

## Unit 1: 공통 인프라 + 인증 (담당자 A)

**범위**: 프로젝트 스캐폴딩, DynamoDB 설정, JWT 인증, 보안 기반

**백엔드**:
- Spring Boot 프로젝트 초기 설정 (build.gradle, application.yml)
- DynamoDB Local 연동 설정 + 테이블 생성 스크립트
- JWT 토큰 발급/검증 (Access + Refresh)
- Spring Security 설정 (필터 체인, 역할 기반 접근 제어)
- 관리자 로그인 API (POST /api/auth/admin/login)
- 테이블 태블릿 로그인 API (POST /api/auth/table/login)
- 토큰 갱신 API (POST /api/auth/refresh)
- 로그인 시도 제한 (5회/15분 잠금)
- bcrypt 비밀번호 해싱
- CORS 설정
- HTTP 보안 헤더
- 공통 예외 처리 (GlobalExceptionHandler)
- 공통 DTO (ApiResponse, ErrorResponse)
- 시드 데이터 로더 (매장 1개, 관리자 계정 1개)

**프론트엔드 (공통)**:
- React 프로젝트 2개 초기 설정 (customer-frontend, admin-frontend)
- Axios 인스턴스 + JWT 인터셉터
- 인증 컨텍스트/훅 (useAuth)
- 관리자 로그인 페이지
- 테이블 태블릿 초기 설정 페이지 (매장ID, 테이블번호, PIN 입력 → 로컬스토리지 저장)
- 라우팅 설정 + 인증 가드

**관련 요구사항**: FR-01, FR-06, NFR-02

**DynamoDB 테이블 생성**: Stores, Admins, LoginAttempts

**PBT 대상**:
- JWT 토큰 생성/검증 속성 (유효 토큰은 항상 검증 통과, 만료 토큰은 항상 거부)
- 로그인 시도 제한 속성 (N회 실패 후 항상 잠금)

---

## Unit 2: 메뉴 도메인 (담당자 B)

**범위**: 메뉴 CRUD, 카테고리 관리, 고객 메뉴 탐색 UI

**백엔드**:
- 카테고리 조회 API (GET /api/stores/{storeId}/categories)
- 메뉴 CRUD API
  - GET /api/stores/{storeId}/menus (전체/카테고리별)
  - POST /api/stores/{storeId}/menus (등록)
  - PUT /api/stores/{storeId}/menus/{menuId} (수정)
  - DELETE /api/stores/{storeId}/menus/{menuId} (삭제)
- 메뉴 노출 순서 조정
- 입력값 검증 (필수 필드, 가격 범위)
- 시드 데이터: 4개 브랜드 카테고리 + 브랜드당 대표 메뉴 1개

**프론트엔드 (고객)**:
- 메뉴 목록 페이지 (기본 화면)
- 브랜드 카테고리 탭/필터
- 메뉴 카드 컴포넌트 (이미지 크게, 메뉴명, 가격, 설명)
- 1인 1메뉴 선택 로직 (선택 시 기존 교체, 로컬 상태 관리)
- 선택 메뉴 확인 영역 (하단 고정 바)

**프론트엔드 (관리자)**:
- 메뉴 관리 페이지 (목록, 등록, 수정, 삭제)
- 메뉴 폼 컴포넌트 (검증 포함)
- 카테고리별 필터

**관련 요구사항**: FR-02, FR-03, FR-09

**DynamoDB 테이블 생성**: Categories, MenuItems

**PBT 대상**:
- 메뉴 검증 속성 (유효 입력은 항상 저장 성공, 무효 입력은 항상 거부)
- 1인 1메뉴 불변식 (선택 후 항상 정확히 1개만 선택 상태)

---

## Unit 3: 주문 + Forward Order 핵심 (담당자 C)

**범위**: 주문 생성, Forward Order Queue, 일일 마감/이월, 고객 주문 내역

**백엔드**:
- 주문 생성 API (POST /api/stores/{storeId}/orders)
  - Forward Order 로직: 선택 메뉴 → 큐에 추가 (다음 손님용)
  - 큐에서 이전 주문 꺼내기 → 현재 고객에게 배정 (receivedMenuId)
  - 큐 비어있으면 → 기본 메뉴 배정
- 세션별 주문 조회 API (GET /api/stores/{storeId}/orders?sessionId={id})
- 주문 상태 변경 API (PATCH /api/stores/{storeId}/orders/{orderId}/status)
- 주문 삭제 API (DELETE /api/stores/{storeId}/orders/{orderId})
- Forward Order Queue 현황 조회 (GET /api/stores/{storeId}/forward-orders/queue)
- 기본 메뉴 설정 (PUT /api/stores/{storeId}/forward-orders/default-menu)
- 일일 마감 (POST /api/stores/{storeId}/forward-orders/daily-close)
- 익일 이월 주문 처리 로직
- 배달 예상 시간 계산 (상태 변경 시점 기반)

**프론트엔드 (고객)**:
- 주문 확정 버튼 + 확인 모달
- 주문 성공 메시지 ("이전 손님이 선물한 메뉴가 곧 도착합니다") + 5초 리다이렉트
- 주문 내역 페이지 (주문번호, 시각, 내가 주문한 메뉴, 받은 메뉴, 상태)
- 배달 도착 예상 카운트다운 (클라이언트 측)

**프론트엔드 (관리자)**:
- Forward Order Queue 현황 패널
- 기본 메뉴 설정 UI
- 일일 마감 버튼 + 확인 팝업

**관련 요구사항**: FR-04, FR-04a, FR-05, FR-10

**DynamoDB 테이블 생성**: Orders, ForwardOrderQueue

**PBT 대상**:
- Forward Order 큐 불변식 (주문 생성 시 항상 큐에 1개 추가 + 큐에서 1개 소비)
- 주문 상태 전이 속성 (유효 전이만 허용, 역방향 전이 불가)
- 일일 마감 속성 (마감 후 PENDING 상태 주문 0개)
- 당일 첫 손님 속성 (큐 비어있으면 항상 기본 메뉴 배정)

---

## Unit 4: 테이블 + 보증금 + 세션 (담당자 D)

**범위**: 테이블 관리, 자동 배정, 보증금 추적, 세션 관리, 이용 완료

**백엔드**:
- 테이블 목록 조회 (GET /api/stores/{storeId}/tables)
- 테이블 자동 배정 (POST /api/stores/{storeId}/tables/assign)
  - 빈 테이블 중 번호가 가장 낮은 테이블 선택
  - 만석 시 에러 응답
- 테이블 초기 설정 (POST /api/stores/{storeId}/tables/{tableNumber}/setup)
- 이용 완료 (POST /api/stores/{storeId}/tables/{tableNumber}/checkout)
  - 주문 내역 → 과거 이력 이동
  - 현재 주문/총액 리셋
  - 보증금 "반환" 전환
- 과거 주문 내역 조회 (GET /api/stores/{storeId}/tables/{tableNumber}/history)
  - 날짜 필터링
- 보증금 상태 변경 (PATCH /api/stores/{storeId}/deposits/{tableNumber}/status)
- 보증금 현황 조회 (GET /api/stores/{storeId}/deposits)
- 시드 데이터: 테이블 20개 (1~20번)

**프론트엔드 (관리자)**:
- 테이블 관리 페이지 (20개 테이블 그리드)
- 테이블 카드 (상태, 보증금 상태 표시)
- 테이블 배정 버튼 (자동 배정)
- 이용 완료 버튼 + 확인 팝업
- 보증금 상태 변경 버튼 (수령/반환/미반환)
- 과거 주문 내역 모달 (날짜 필터)
- 주문 삭제 버튼 + 확인 팝업

**관련 요구사항**: FR-08, FR-11

**DynamoDB 테이블 생성**: Tables, TableSessions, Deposits

**PBT 대상**:
- 테이블 자동 배정 속성 (항상 가장 낮은 번호의 빈 테이블 선택)
- 보증금 상태 전이 속성 (유효 전이만 허용)
- 이용 완료 속성 (완료 후 테이블 상태 AVAILABLE + 보증금 REFUNDED)
- 만석 속성 (20개 모두 OCCUPIED이면 배정 항상 실패)

---

## Unit 5: 관리자 대시보드 + SSE + 브랜드주문 (담당자 E)

**범위**: 실시간 주문 모니터링, SSE 통신, 브랜드 주문 FIFO 처리

**백엔드**:
- SSE 엔드포인트
  - GET /api/stores/{storeId}/sse/orders (관리자용 전체 주문 스트림)
  - GET /api/stores/{storeId}/sse/tables/{tableNumber} (고객용 테이블 스트림)
- SseEmitter 관리자 (연결 관리, heartbeat, 재연결)
- 이벤트 발행 서비스 (OrderEventPublisher)
  - ORDER_CREATED, ORDER_STATUS_CHANGED, BRAND_ORDER_STATUS_CHANGED
- 브랜드 주문 목록 조회 (GET /api/stores/{storeId}/brand-orders) — FIFO 정렬
- 브랜드 주문 상태 변경 (PATCH /api/stores/{storeId}/brand-orders/{brandOrderId}/status)
- 전체 주문 조회 (GET /api/stores/{storeId}/orders) — 관리자용

**프론트엔드 (관리자)**:
- 대시보드 메인 페이지
  - 테이블별 카드 그리드 (총 주문액, 최신 주문 미리보기)
  - 주문 카드 클릭 → 상세 보기
  - 신규 주문 시각적 강조 (애니메이션)
- 브랜드 주문 처리 패널
  - FIFO 정렬 주문 목록
  - 다음 처리 주문 강조
  - "브랜드 주문 완료" 버튼
  - 상태 변경 (PENDING → BRAND_ORDERED → PICKED_UP → DELIVERED)
- SSE 연결 훅 (useSSE) — 자동 재연결

**프론트엔드 (고객)**:
- SSE 연결 훅 (useOrderSSE) — 주문 상태 실시간 업데이트

**관련 요구사항**: FR-07, FR-12, NFR-01

**DynamoDB 테이블 생성**: BrandOrders

**PBT 대상**:
- FIFO 정렬 속성 (브랜드 주문 목록은 항상 createdAt 오름차순)
- 브랜드 주문 상태 전이 속성 (유효 전이만 허용)
- SSE 이벤트 전달 속성 (주문 생성 시 항상 이벤트 발행)

---

## 개발 순서 및 일정 가이드

```
Week 1:  Unit 1 (공통 인프라) ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Week 2:  Unit 2 (메뉴) ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
         Unit 3 (주문/FO) ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
         Unit 4 (테이블/보증금) ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
         Unit 5 (대시보드/SSE) ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Week 3:  통합 테스트 + 버그 수정 ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

- Unit 1 완료 후 Unit 2~5 병렬 진행
- Unit 5의 SSE 이벤트 발행은 Unit 3의 주문 서비스에서 호출하므로, 인터페이스(OrderEventPublisher)를 먼저 정의
- Unit 3과 Unit 4는 이용 완료 시 주문 이력 이동에서 연동 → API 계약으로 해결

## 유닛 간 인터페이스 계약

| 제공 유닛 | 소비 유닛 | 인터페이스 |
|----------|----------|-----------|
| Unit 1 | All | JWT 인증 필터, SecurityContext |
| Unit 2 | Unit 3 | MenuService.getMenuById(menuId) |
| Unit 3 | Unit 5 | OrderEventPublisher (이벤트 발행 인터페이스) |
| Unit 4 | Unit 3 | TableSessionService.getActiveSession(tableNumber) |
| Unit 3 | Unit 4 | OrderService.archiveOrders(sessionId) |
