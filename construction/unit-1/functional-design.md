# Unit 1: 공통 인프라 + 인증 — Functional Design

## 1. 컴포넌트 상세 설계

### 1.1 백엔드 패키지 구조

```
backend/src/main/java/com/tableorder/
├── TableOrderApplication.java
├── config/
│   ├── DynamoDbConfig.java          # DynamoDB 클라이언트 설정
│   ├── SecurityConfig.java          # Spring Security 필터 체인
│   ├── CorsConfig.java              # CORS 설정
│   └── SecurityHeadersConfig.java   # HTTP 보안 헤더
├── auth/
│   ├── controller/
│   │   └── AuthController.java      # 로그인, 토큰 갱신 API
│   ├── service/
│   │   ├── AuthService.java         # 인증 비즈니스 로직
│   │   ├── JwtService.java          # JWT 생성/검증
│   │   └── LoginAttemptService.java # 로그인 시도 제한
│   ├── dto/
│   │   ├── AdminLoginRequest.java
│   │   ├── TableLoginRequest.java
│   │   ├── TokenResponse.java
│   │   └── RefreshTokenRequest.java
│   ├── model/
│   │   ├── Admin.java
│   │   └── LoginAttempt.java
│   ├── repository/
│   │   ├── AdminRepository.java
│   │   └── LoginAttemptRepository.java
│   └── security/
│       ├── JwtAuthenticationFilter.java
│       └── UserRole.java            # ADMIN, TABLE enum
├── common/
│   ├── dto/
│   │   ├── ApiResponse.java         # 성공 응답 래퍼
│   │   └── ErrorResponse.java       # 에러 응답
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── AuthenticationException.java
│   │   └── AccountLockedException.java
│   └── util/
│       └── IdGenerator.java         # UUID 생성
└── seed/
    └── DataSeeder.java              # 시드 데이터 로더
```

### 1.2 DynamoDB 테이블 스키마

**Stores 테이블**
```
PK: storeId (String)
Attributes:
  - storeName (String)
  - defaultMenuId (String, nullable)
  - dailyCloseStatus (String: OPEN/CLOSED)
  - createdAt (String, ISO-8601)
```

**Admins 테이블**
```
PK: storeId (String)
SK: adminId (String)
Attributes:
  - username (String)
  - passwordHash (String, bcrypt)
  - role (String: ADMIN)
  - createdAt (String, ISO-8601)
GSI: UsernameIndex
  PK: storeId
  SK: username
```

**LoginAttempts 테이블**
```
PK: adminId (String)
SK: attemptTimestamp (String, ISO-8601)
Attributes:
  - success (Boolean)
  - ipAddress (String)
TTL: expiresAt (Number, epoch seconds) — 24시간 후 자동 삭제
```

### 1.3 JWT 토큰 구조

**Access Token (1시간)**
```json
{
  "sub": "adminId 또는 tableNumber",
  "storeId": "store-001",
  "role": "ADMIN | TABLE",
  "tableNumber": 5,          // TABLE 역할일 때만
  "sessionId": "session-xxx", // TABLE 역할일 때만
  "iat": 1711843200,
  "exp": 1711846800
}
```

**Refresh Token (16시간)**
```json
{
  "sub": "adminId 또는 tableNumber",
  "storeId": "store-001",
  "type": "refresh",
  "iat": 1711843200,
  "exp": 1711900800
}
```

### 1.4 API 상세

**POST /api/auth/admin/login**
```
Request:
  { "storeId": "store-001", "username": "admin", "password": "****" }
Response 200:
  { "accessToken": "...", "refreshToken": "...", "expiresIn": 3600 }
Response 401:
  { "error": "INVALID_CREDENTIALS", "message": "아이디 또는 비밀번호가 올바르지 않습니다" }
Response 423:
  { "error": "ACCOUNT_LOCKED", "message": "로그인 시도 횟수 초과. 15분 후 다시 시도하세요", "retryAfter": 900 }
```

**POST /api/auth/table/login**
```
Request:
  { "storeId": "store-001", "tableNumber": 5, "pin": "1234" }
Response 200:
  { "accessToken": "...", "refreshToken": "...", "sessionId": "session-xxx", "expiresIn": 3600 }
Response 401:
  { "error": "INVALID_PIN", "message": "PIN이 올바르지 않습니다" }
```

**POST /api/auth/refresh**
```
Request:
  { "refreshToken": "..." }
Response 200:
  { "accessToken": "...", "refreshToken": "...", "expiresIn": 3600 }
Response 401:
  { "error": "INVALID_TOKEN", "message": "유효하지 않은 토큰입니다" }
```

### 1.5 로그인 시도 제한 로직

```
1. 로그인 요청 수신
2. LoginAttempts에서 최근 15분 내 실패 횟수 조회
3. 실패 횟수 >= 5 → 423 ACCOUNT_LOCKED 응답
4. 비밀번호 검증
5. 실패 시 → LoginAttempts에 실패 기록 저장 (TTL 24시간)
6. 성공 시 → JWT 토큰 발급
```

### 1.6 Spring Security 필터 체인

```
요청 → CorsFilter → SecurityHeadersFilter → JwtAuthenticationFilter → Controller
                                                    │
                                              토큰 검증 실패 → 401
                                              역할 불일치 → 403
```

**공개 엔드포인트** (인증 불필요):
- POST /api/auth/admin/login
- POST /api/auth/table/login
- POST /api/auth/refresh

**ADMIN 전용**:
- /api/stores/{storeId}/menus (POST, PUT, DELETE)
- /api/stores/{storeId}/tables/**
- /api/stores/{storeId}/deposits/**
- /api/stores/{storeId}/forward-orders/**
- /api/stores/{storeId}/brand-orders/**
- /api/stores/{storeId}/sse/orders
- /api/stores/{storeId}/orders (GET 전체, PATCH, DELETE)

**TABLE 전용**:
- /api/stores/{storeId}/orders (POST, GET ?sessionId)
- /api/stores/{storeId}/sse/tables/{tableNumber}

**공통 (ADMIN + TABLE)**:
- /api/stores/{storeId}/menus (GET)
- /api/stores/{storeId}/categories (GET)

### 1.7 시드 데이터

```java
// 매장 1개
Store: { storeId: "store-001", storeName: "Forward Burger", dailyCloseStatus: "OPEN" }

// 관리자 1명
Admin: { storeId: "store-001", adminId: "admin-001", username: "admin", passwordHash: bcrypt("admin1234"), role: "ADMIN" }
```

## 2. 프론트엔드 설계

### 2.1 고객 앱 (customer-frontend)

```
src/
├── App.tsx                    # 라우터 설정
├── main.tsx
├── services/
│   └── api.ts                 # Axios 인스턴스 + JWT 인터셉터
├── hooks/
│   └── useAuth.ts             # 인증 상태 관리 훅
├── contexts/
│   └── AuthContext.tsx         # 인증 컨텍스트
├── pages/
│   └── TableSetupPage.tsx     # 태블릿 초기 설정 (매장ID, 테이블번호, PIN)
├── components/
│   └── ProtectedRoute.tsx     # 인증 가드
└── types/
    └── auth.ts                # 인증 관련 타입
```

**태블릿 초기 설정 플로우**:
1. 로컬스토리지에 설정 정보 없음 → TableSetupPage 표시
2. 매장ID, 테이블번호, PIN 입력 → POST /api/auth/table/login
3. 성공 → 토큰 + 설정 정보 로컬스토리지 저장 → 메뉴 화면 이동
4. 이후 앱 시작 시 로컬스토리지에서 자동 로그인 (토큰 만료 시 refresh)

### 2.2 관리자 앱 (admin-frontend)

```
src/
├── App.tsx
├── main.tsx
├── services/
│   └── api.ts
├── hooks/
│   └── useAuth.ts
├── contexts/
│   └── AuthContext.tsx
├── pages/
│   └── LoginPage.tsx          # 관리자 로그인
├── components/
│   └── ProtectedRoute.tsx
└── types/
    └── auth.ts
```

**관리자 로그인 플로우**:
1. 매장ID, 사용자명, 비밀번호 입력
2. POST /api/auth/admin/login
3. 성공 → 토큰 저장 → 대시보드 이동
4. 실패 → 에러 메시지 표시 (잠금 시 남은 시간 표시)

## 3. PBT (Property-Based Testing) 설계

### 3.1 JWT 속성 (jqwik)

```
Property 1: 유효 토큰 검증
  ∀ (storeId, userId, role) ∈ ValidClaims:
    verify(generate(storeId, userId, role)) == true

Property 2: 만료 토큰 거부
  ∀ token ∈ ExpiredTokens:
    verify(token) throws TokenExpiredException

Property 3: 변조 토큰 거부
  ∀ token ∈ ValidTokens, tamperedToken = tamper(token):
    verify(tamperedToken) throws InvalidTokenException
```

### 3.2 로그인 시도 제한 속성 (jqwik)

```
Property 4: N회 실패 후 잠금
  ∀ n ∈ [5, 100]:
    after n consecutive failures within 15min → isLocked == true

Property 5: 15분 경과 후 잠금 해제
  ∀ lockedAccount:
    after 15min elapsed → isLocked == false
```
