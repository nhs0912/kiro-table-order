# 테이블오더 서비스 — Application Design

## 1. 시스템 아키텍처 개요

```
┌─────────────────────────────────────────────────────────────────┐
│                        클라이언트 계층                            │
│  ┌──────────────────────┐    ┌──────────────────────────────┐   │
│  │  고객 태블릿 앱       │    │  관리자 대시보드 앱            │   │
│  │  (React + TS)        │    │  (React + TS)                │   │
│  │  Port: 3000          │    │  Port: 3001                  │   │
│  └──────────┬───────────┘    └──────────────┬───────────────┘   │
│             │ REST + SSE                     │ REST + SSE        │
└─────────────┼────────────────────────────────┼──────────────────┘
              │                                │
┌─────────────┼────────────────────────────────┼──────────────────┐
│             ▼            백엔드 계층          ▼                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              Spring Boot API Server (Port: 8080)         │   │
│  │  ┌────────────┐ ┌────────────┐ ┌──────────────────────┐ │   │
│  │  │ Auth       │ │ Menu       │ │ Order                │ │   │
│  │  │ Controller │ │ Controller │ │ Controller           │ │   │
│  │  └─────┬──────┘ └─────┬──────┘ └──────────┬───────────┘ │   │
│  │  ┌─────┴──────┐ ┌─────┴──────┐ ┌──────────┴───────────┐ │   │
│  │  │ Auth       │ │ Menu       │ │ Order / ForwardOrder  │ │   │
│  │  │ Service    │ │ Service    │ │ Service               │ │   │
│  │  └─────┬──────┘ └─────┬──────┘ └──────────┬───────────┘ │   │
│  │  ┌─────┴──────┐ ┌─────┴──────┐ ┌──────────┴───────────┐ │   │
│  │  │ Table      │ │ Deposit    │ │ SSE                   │ │   │
│  │  │ Controller │ │ Controller │ │ Controller            │ │   │
│  │  └─────┬──────┘ └─────┬──────┘ └──────────┬───────────┘ │   │
│  │  ┌─────┴──────┐ ┌─────┴──────┐ ┌──────────┴───────────┐ │   │
│  │  │ Table      │ │ Deposit    │ │ SSE Emitter           │ │   │
│  │  │ Service    │ │ Service    │ │ Manager               │ │   │
│  │  └────────────┘ └────────────┘ └──────────────────────┘ │   │
│  └──────────────────────────┬───────────────────────────────┘   │
│                             │                                    │
└─────────────────────────────┼────────────────────────────────────┘
                              │
┌─────────────────────────────┼────────────────────────────────────┐
│                  데이터 계층 │                                    │
│              ┌──────────────▼──────────────┐                     │
│              │   DynamoDB Local (Port:8000) │                     │
│              └─────────────────────────────┘                     │
└──────────────────────────────────────────────────────────────────┘
```

## 2. 프로젝트 디렉토리 구조

```
table-order/
├── backend/                          # Spring Boot 백엔드
│   ├── build.gradle
│   ├── src/main/java/com/tableorder/
│   │   ├── TableOrderApplication.java
│   │   ├── config/                   # 설정 (Security, CORS, DynamoDB)
│   │   ├── auth/                     # 인증 (JWT, 로그인)
│   │   ├── menu/                     # 메뉴 CRUD
│   │   ├── order/                    # 주문 + Forward Order
│   │   ├── table/                    # 테이블 관리
│   │   ├── deposit/                  # 보증금 관리
│   │   ├── sse/                      # SSE 실시간 통신
│   │   └── common/                   # 공통 (예외, DTO, 유틸)
│   └── src/test/java/com/tableorder/ # 테스트 (jqwik PBT 포함)
│
├── customer-frontend/                # 고객용 React 앱
│   ├── package.json
│   ├── src/
│   │   ├── components/               # UI 컴포넌트
│   │   ├── pages/                    # 페이지 (메뉴, 주문내역)
│   │   ├── hooks/                    # 커스텀 훅 (SSE, Auth)
│   │   ├── services/                 # API 호출
│   │   ├── store/                    # 상태 관리
│   │   └── types/                    # TypeScript 타입
│   └── src/__tests__/                # 테스트 (fast-check PBT 포함)
│
├── admin-frontend/                   # 관리자용 React 앱
│   ├── package.json
│   ├── src/
│   │   ├── components/
│   │   ├── pages/                    # 대시보드, 메뉴관리, 테이블관리
│   │   ├── hooks/
│   │   ├── services/
│   │   ├── store/
│   │   └── types/
│   └── src/__tests__/
│
└── docs/                             # 프로젝트 문서
```

## 3. 핵심 도메인 모델

### 3.1 엔티티 관계도

```
┌──────────┐     ┌──────────────┐     ┌──────────────────┐
│  Store   │────▶│  Table       │────▶│  TableSession    │
│          │     │  (1~20)      │     │  (활성 세션)      │
└──────────┘     └──────────────┘     └────────┬─────────┘
     │                                          │
     │           ┌──────────────┐               │
     ├──────────▶│  Category    │               │
     │           │  (브랜드)     │               │
     │           └──────┬───────┘               │
     │                  │                       │
     │           ┌──────▼───────┐        ┌──────▼─────────┐
     │           │  MenuItem    │◀───────│  Order         │
     │           │  (메뉴)      │        │  (주문)         │
     │           └──────────────┘        └──────┬─────────┘
     │                                          │
     │           ┌──────────────┐        ┌──────▼─────────┐
     ├──────────▶│  ForwardOrder│◀───────│  BrandOrder    │
     │           │  Queue       │        │  (브랜드주문)   │
     │           └──────────────┘        └────────────────┘
     │
     │           ┌──────────────┐
     └──────────▶│  Deposit     │
                 │  (보증금)     │
                 └──────────────┘
```

### 3.2 DynamoDB 테이블 설계 (다중 테이블)

| 테이블명 | PK | SK | 주요 속성 |
|---------|----|----|----------|
| Stores | storeId | — | storeName, defaultMenuId, dailyCloseStatus |
| Admins | storeId | adminId | username, passwordHash, role |
| Tables | storeId | tableNumber | status(AVAILABLE/OCCUPIED), pin, currentSessionId |
| TableSessions | sessionId | — | storeId, tableNumber, startTime, endTime, status |
| Categories | storeId | categoryId | name, displayOrder |
| MenuItems | storeId | menuId | name, price, description, imageUrl, categoryId, displayOrder |
| Orders | storeId#date | orderId | sessionId, tableNumber, orderedMenuId, receivedMenuId, status, createdAt, estimatedDeliveryTime |
| ForwardOrderQueue | storeId | queueEntryId | orderId, menuId, status(PENDING/DELIVERED/CARRIED_OVER), createdAt |
| Deposits | storeId#date | tableNumber | amount, status(COLLECTED/REFUNDED/FORFEITED), sessionId |
| BrandOrders | storeId#date | brandOrderId | orderId, menuId, brandName, status(PENDING/BRAND_ORDERED/PICKED_UP/DELIVERED), createdAt |
| LoginAttempts | adminId | attemptTimestamp | success, ipAddress |

### 3.3 주요 상태 전이

**주문 상태**: `PENDING` → `PREPARING` → `COMPLETED`

**Forward Order Queue 상태**: `PENDING` → `DELIVERED` | `CARRIED_OVER`

**브랜드 주문 상태**: `PENDING` → `BRAND_ORDERED` → `PICKED_UP` → `DELIVERED`

**보증금 상태**: `NOT_COLLECTED` → `COLLECTED` → `REFUNDED` | `FORFEITED`

**테이블 상태**: `AVAILABLE` → `OCCUPIED` → `AVAILABLE`

## 4. API 엔드포인트 설계

### 4.1 인증 API
| Method | Path | 설명 |
|--------|------|------|
| POST | /api/auth/admin/login | 관리자 로그인 |
| POST | /api/auth/table/login | 테이블 태블릿 로그인 (PIN) |
| POST | /api/auth/refresh | 토큰 갱신 |

### 4.2 메뉴 API
| Method | Path | 설명 |
|--------|------|------|
| GET | /api/stores/{storeId}/categories | 카테고리 목록 |
| GET | /api/stores/{storeId}/menus | 전체 메뉴 목록 |
| GET | /api/stores/{storeId}/menus?categoryId={id} | 카테고리별 메뉴 |
| POST | /api/stores/{storeId}/menus | 메뉴 등록 (관리자) |
| PUT | /api/stores/{storeId}/menus/{menuId} | 메뉴 수정 (관리자) |
| DELETE | /api/stores/{storeId}/menus/{menuId} | 메뉴 삭제 (관리자) |

### 4.3 주문 API
| Method | Path | 설명 |
|--------|------|------|
| POST | /api/stores/{storeId}/orders | 주문 생성 (Forward Order) |
| GET | /api/stores/{storeId}/orders?sessionId={id} | 세션별 주문 조회 |
| GET | /api/stores/{storeId}/orders | 전체 주문 조회 (관리자) |
| PATCH | /api/stores/{storeId}/orders/{orderId}/status | 주문 상태 변경 |
| DELETE | /api/stores/{storeId}/orders/{orderId} | 주문 삭제 (관리자) |

### 4.4 테이블 API
| Method | Path | 설명 |
|--------|------|------|
| GET | /api/stores/{storeId}/tables | 테이블 목록 |
| POST | /api/stores/{storeId}/tables/assign | 테이블 자동 배정 |
| POST | /api/stores/{storeId}/tables/{tableNumber}/setup | 테이블 초기 설정 (PIN) |
| POST | /api/stores/{storeId}/tables/{tableNumber}/checkout | 이용 완료 |
| GET | /api/stores/{storeId}/tables/{tableNumber}/history | 과거 주문 내역 |

### 4.5 보증금 API
| Method | Path | 설명 |
|--------|------|------|
| PATCH | /api/stores/{storeId}/deposits/{tableNumber}/status | 보증금 상태 변경 |
| GET | /api/stores/{storeId}/deposits | 보증금 현황 조회 |

### 4.6 Forward Order API
| Method | Path | 설명 |
|--------|------|------|
| GET | /api/stores/{storeId}/forward-orders/queue | 큐 현황 조회 |
| PUT | /api/stores/{storeId}/forward-orders/default-menu | 기본 메뉴 설정 |
| POST | /api/stores/{storeId}/forward-orders/daily-close | 일일 마감 |

### 4.7 브랜드 주문 API
| Method | Path | 설명 |
|--------|------|------|
| GET | /api/stores/{storeId}/brand-orders | 브랜드 주문 목록 (FIFO) |
| PATCH | /api/stores/{storeId}/brand-orders/{brandOrderId}/status | 브랜드 주문 상태 변경 |

### 4.8 SSE API
| Method | Path | 설명 |
|--------|------|------|
| GET | /api/stores/{storeId}/sse/orders | 주문 실시간 스트림 (관리자) |
| GET | /api/stores/{storeId}/sse/tables/{tableNumber} | 테이블별 주문 상태 스트림 (고객) |

## 5. 보안 설계

- JWT 토큰: Access Token (1시간) + Refresh Token (16시간)
- 역할 기반 접근 제어: ADMIN, TABLE
- bcrypt 비밀번호 해싱 (strength 10)
- 로그인 시도 제한: 5회 실패 시 15분 잠금
- CORS: 고객앱(3000), 관리자앱(3001)만 허용
- HTTP 보안 헤더: X-Content-Type-Options, X-Frame-Options, Content-Security-Policy
- 입력값 검증: Bean Validation (@Valid)

## 6. 실시간 통신 설계 (SSE)

- SseEmitter 기반 (Spring MVC)
- 관리자: 전체 주문 이벤트 구독 (신규 주문, 상태 변경)
- 고객: 본인 테이블 주문 상태 변경 이벤트 구독
- 이벤트 타입: `ORDER_CREATED`, `ORDER_STATUS_CHANGED`, `BRAND_ORDER_STATUS_CHANGED`
- 연결 타임아웃: 30분 (자동 재연결)
- Heartbeat: 15초 간격
