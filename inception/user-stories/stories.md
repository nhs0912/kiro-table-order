# User Stories

분류 방식: User Journey-Based (사용자 워크플로우 흐름)
세분화 수준: Epic 수준
수용 기준 형식: Given-When-Then (BDD)

---

## 고객 Journey

### US-01: 메뉴 탐색 및 선택

**As a** 고객 (김민수)
**I want to** 브랜드별 메뉴를 탐색하고 1개의 메뉴를 선택할 수 있다
**So that** 다음 손님에게 전달할 메뉴를 고를 수 있다

**Acceptance Criteria:**

```gherkin
Scenario: 브랜드별 메뉴 조회
  Given 고객이 태블릿에서 메뉴 화면을 보고 있다
  When 브랜드 카테고리(KFC, 맥도날드, 버거킹, 노브랜드버거)를 선택한다
  Then 해당 브랜드의 대표 메뉴가 카드 형태로 표시된다
  And 각 메뉴에 맛있는 음식 사진이 크게 표시된다
  And 메뉴명, 가격, 설명이 함께 표시된다

Scenario: 1인 1메뉴 선택
  Given 고객이 메뉴 목록을 보고 있다
  When 메뉴를 선택한다
  Then 해당 메뉴가 선택 상태로 표시된다
  And 이전에 선택한 메뉴가 있으면 자동으로 교체된다

Scenario: 선택 유지
  Given 메뉴가 선택되어 있다
  When 페이지를 새로고침한다
  Then 선택한 메뉴가 그대로 유지된다
```

---

### US-02: Forward Order 주문 생성

**As a** 고객 (김민수)
**I want to** 선택한 메뉴를 주문하여 다음 손님에게 선물할 수 있다
**So that** 나는 이전 손님이 선물한 서프라이즈 메뉴를 받을 수 있다

**Acceptance Criteria:**

```gherkin
Scenario: Forward Order 주문 확정 성공
  Given 메뉴 1개가 선택되어 있다
  When 주문 확정 버튼을 누른다
  Then 주문이 생성되고 "주문 완료! 이전 손님이 선물한 메뉴가 곧 도착합니다" 메시지가 표시된다
  And 5초 후 메뉴 화면으로 자동 리다이렉트된다
  And 선택이 초기화된다

Scenario: 서프라이즈 메뉴 수령
  Given 고객이 주문을 확정했다
  When Forward Order Queue에 이전 손님의 주문이 존재한다
  Then 이전 손님이 주문한 메뉴가 고객에게 제공된다
  And 고객은 받을 메뉴를 사전에 알 수 없다

Scenario: 당일 첫 손님 — 기본 메뉴 증정
  Given 당일 첫 번째 고객이 주문을 확정했다
  And Forward Order Queue가 비어있다
  When 주문이 처리된다
  Then 매장에서 미리 준비한 기본 메뉴가 고객에게 증정된다

Scenario: 주문 확정 실패
  Given 메뉴가 선택되어 있다
  When 주문 확정 시 서버 오류가 발생한다
  Then 에러 메시지가 표시된다
  And 선택한 메뉴가 유지된다
```

---

### US-03: 주문 내역 조회

**As a** 고객 (김민수)
**I want to** 현재 테이블 세션의 주문 내역과 배달 도착 예상 시간을 확인할 수 있다
**So that** 내가 주문한 메뉴, 받은 메뉴, 도착까지 남은 시간을 파악할 수 있다

**Acceptance Criteria:**

```gherkin
Scenario: 현재 세션 주문 내역 조회
  Given 현재 테이블 세션에서 주문이 존재한다
  When 주문 내역 화면으로 이동한다
  Then 현재 세션의 주문만 시간 순으로 표시된다
  And 각 주문에 주문번호, 주문시각, 내가 주문한 메뉴, 내가 받은 메뉴, 상태가 표시된다

Scenario: 배달 도착 예상 시간 카운트다운
  Given 주문 상태가 "준비중"으로 변경되었다
  When 주문 내역 화면을 조회한다
  Then 해당 주문 옆에 배달 도착 예상 카운트다운이 표시된다
  And 카운트다운은 서버에서 1회 수신한 예상 시간 기준으로 클라이언트에서 자동 감소한다

Scenario: 이전 세션 주문 제외
  Given 이전 테이블 세션의 주문이 존재한다
  When 주문 내역 화면을 조회한다
  Then 이전 세션의 주문은 표시되지 않는다
```

---

## 관리자 Journey

### US-04: 매장 인증 및 실시간 주문 모니터링

**As a** 매장 관리자 (박지영)
**I want to** 관리자 대시보드에 로그인하여 실시간으로 주문을 모니터링하고 브랜드에 주문할 수 있다
**So that** 들어오는 주문을 FIFO 순서로 처리하고 브랜드 햄버거를 고객에게 전달할 수 있다

**Acceptance Criteria:**

```gherkin
Scenario: 관리자 로그인
  Given 관리자가 로그인 페이지에 있다
  When 매장ID, 사용자명, 비밀번호를 입력하고 로그인한다
  Then 관리자 대시보드가 표시된다
  And 16시간 동안 세션이 유지된다

Scenario: 실시간 주문 수신
  Given 관리자가 대시보드를 보고 있다
  When 고객이 새로운 주문을 생성한다
  Then 2초 이내에 대시보드에 새 주문이 표시된다
  And 신규 주문이 시각적으로 강조된다

Scenario: FIFO 주문 목록 표시
  Given 대시보드에 여러 주문이 표시되어 있다
  When 주문 목록을 확인한다
  Then 주문이 접수 시간 순서대로 정렬된다 (가장 오래된 주문이 맨 위)
  And 다음 처리해야 할 주문이 시각적으로 강조된다

Scenario: 브랜드 주문 완료 처리
  Given 대시보드에 대기중인 주문이 있다
  When 관리자가 해당 브랜드에 실제 주문 후 "브랜드 주문 완료" 버튼을 누른다
  Then 주문 상태가 "브랜드주문완료"로 변경된다

Scenario: 주문 상태 변경
  Given 대시보드에 주문이 표시되어 있다
  When 주문 상태를 변경한다 (대기중 → 준비중 → 완료)
  Then 주문 상태가 즉시 업데이트된다
  And 대기중→준비중 전환 시 배달 예상 시간이 자동 계산되어 고객 태블릿에 전달된다

Scenario: 로그인 시도 제한
  Given 관리자가 로그인을 시도한다
  When 연속으로 잘못된 비밀번호를 입력한다
  Then 일정 횟수 초과 시 로그인이 제한된다
```

---

### US-05: 테이블 및 보증금 관리

**As a** 매장 관리자 (박지영)
**I want to** 테이블 설정, 보증금 관리, 주문 삭제, 이용 완료 처리를 할 수 있다
**So that** 테이블 회전율을 관리하고 보증금을 정확하게 추적할 수 있다

**Acceptance Criteria:**

```gherkin
Scenario: 테이블 자동 배정 및 보증금 수령
  Given 빈 테이블이 존재한다
  When 새로운 고객이 입장하고 보증금 10,000원을 납부한다
  Then 빈 테이블 중 번호가 가장 낮은 테이블이 자동 배정된다
  And 해당 테이블의 보증금 상태가 "수령"으로 설정된다

Scenario: 만석 시 입장 불가
  Given 20개 테이블이 모두 사용 중이다
  When 새로운 고객이 입장을 시도한다
  Then 빈 테이블이 없음을 안내한다

Scenario: 테이블 초기 설정
  Given 관리자가 테이블 관리 화면에 있다
  When 테이블 번호와 PIN(4~6자리)을 설정한다
  Then 테이블 세션이 생성되고 태블릿 자동 로그인이 활성화된다

Scenario: 주문 삭제
  Given 테이블에 주문이 존재한다
  When 관리자가 특정 주문의 삭제 버튼을 누른다
  Then 확인 팝업이 표시된다
  And 확인 시 주문이 삭제되고 총 주문액이 재계산된다

Scenario: 테이블 이용 완료 및 보증금 반환
  Given 테이블에 주문 내역이 존재한다
  When 관리자가 이용 완료 버튼을 누른다
  Then 확인 팝업이 표시된다
  And 확인 시 주문 내역이 과거 이력으로 이동된다
  And 테이블 현재 주문 목록과 총 주문액이 0으로 리셋된다
  And 보증금 상태가 "반환"으로 전환된다

Scenario: 보증금 미반환 처리
  Given 고객이 무단이탈하여 보증금을 반환할 수 없다
  When 관리자가 "보증금 미반환" 버튼을 누른다
  Then 해당 테이블의 보증금 상태가 "미반환"으로 표시된다

Scenario: 과거 주문 내역 조회
  Given 관리자가 테이블 관리 화면에 있다
  When 과거 내역 버튼을 누른다
  Then 해당 테이블의 과거 주문 목록이 시간 역순으로 표시된다
  And 날짜 필터링이 가능하다
```

---

### US-07: Forward Order 운영 관리

**As a** 매장 관리자 (박지영)
**I want to** Forward Order Queue를 관리하고 일일 마감/오픈 처리를 할 수 있다
**So that** 선순환 주문 시스템이 매일 원활하게 운영될 수 있다

**Acceptance Criteria:**

```gherkin
Scenario: 당일 기본 메뉴 설정
  Given 관리자가 매장 오픈 준비를 한다
  When 당일 첫 손님에게 증정할 기본 메뉴를 설정한다
  Then 기본 메뉴가 저장되고 Forward Order Queue가 비어있을 때 사용된다

Scenario: Forward Order Queue 현황 조회
  Given 관리자가 대시보드를 보고 있다
  When Forward Order Queue 현황을 확인한다
  Then 현재 대기 중인 주문(다음 손님에게 전달할 메뉴)이 표시된다

Scenario: 일일 마감 처리
  Given 영업 종료 시간이다
  When 관리자가 일일 마감 버튼을 누른다
  Then 확인 팝업이 표시된다
  And 확인 시 큐에 남은 주문이 "익일 이월" 상태로 전환된다

Scenario: 익일 오픈 — 이월 주문 처리
  Given 전일 마감 이월 주문이 존재한다
  When 익일 첫 손님이 주문을 확정한다
  Then 이월된 메뉴가 새로 조리되어 첫 손님에게 제공된다
  And 기본 메뉴 대신 이월 메뉴가 우선 적용된다
```

---

### US-06: 메뉴 관리

**As a** 매장 관리자 (박지영)
**I want to** 메뉴를 등록, 수정, 삭제하고 노출 순서를 조정할 수 있다
**So that** 고객에게 최신 메뉴 정보를 제공할 수 있다

**Acceptance Criteria:**

```gherkin
Scenario: 메뉴 등록
  Given 관리자가 메뉴 관리 화면에 있다
  When 메뉴명, 가격, 설명, 카테고리(브랜드), 이미지 URL을 입력하고 등록한다
  Then 새 메뉴가 등록되고 고객 화면에 표시된다

Scenario: 메뉴 수정
  Given 등록된 메뉴가 존재한다
  When 관리자가 메뉴 정보를 수정한다
  Then 변경 사항이 즉시 반영된다

Scenario: 메뉴 삭제
  Given 등록된 메뉴가 존재한다
  When 관리자가 메뉴를 삭제한다
  Then 메뉴가 삭제되고 고객 화면에서 제거된다

Scenario: 입력값 검증
  Given 관리자가 메뉴를 등록 또는 수정한다
  When 필수 필드가 비어있거나 가격이 유효 범위를 벗어난다
  Then 검증 오류 메시지가 표시되고 저장이 거부된다
```

---

## INVEST 검증

| 스토리 | I (Independent) | N (Negotiable) | V (Valuable) | E (Estimable) | S (Small) | T (Testable) |
|--------|:-:|:-:|:-:|:-:|:-:|:-:|
| US-01 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-02 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-03 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-04 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-05 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-06 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-07 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |

참고: Epic 수준 스토리이므로 각 스토리는 독립적이며, 구현 시 하위 태스크로 분해 가능.
