# Story Generation Plan

## Part 1: Planning Questions

아래 질문에 답변해 주세요. 각 [Answer]: 태그 뒤에 선택한 옵션 문자를 입력해 주세요.

---

## Question 1
스토리 분류(breakdown) 방식은 어떤 것을 선호하시나요?

A) User Journey-Based — 사용자 워크플로우 흐름에 따라 스토리 구성 (예: 메뉴 탐색 → 장바구니 → 주문 → 주문 확인)
B) Feature-Based — 시스템 기능 단위로 스토리 구성 (예: 메뉴 관리, 주문 관리, 테이블 관리)
C) Persona-Based — 사용자 유형별로 스토리 그룹화 (예: 고객 스토리, 관리자 스토리)
D) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 2
스토리의 세분화 수준은 어느 정도를 원하시나요?

A) 큰 단위 (Epic 수준) — 기능 영역당 1~2개 스토리 (예: "고객으로서 메뉴를 보고 주문할 수 있다")
B) 중간 단위 — 주요 기능별 스토리 (예: "메뉴 조회", "장바구니 추가", "주문 생성" 각각 별도 스토리)
C) 세분화 — 세부 인터랙션별 스토리 (예: "메뉴 카테고리 전환", "수량 증가", "수량 감소" 각각 별도)
D) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 3
수용 기준(Acceptance Criteria) 형식은 어떤 것을 선호하시나요?

A) Given-When-Then 형식 (BDD 스타일)
B) 체크리스트 형식 (간결한 조건 나열)
C) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Part 2: Generation Plan (답변 확인 후 실행)

- [x] Step 1: 페르소나 정의 (고객, 관리자)
- [x] Step 2: 사용자 스토리 작성 (승인된 분류 방식에 따라)
- [x] Step 3: 각 스토리에 수용 기준 추가
- [x] Step 4: 페르소나-스토리 매핑
- [x] Step 5: INVEST 기준 검증
- [x] Step 6: personas.md 생성
- [x] Step 7: stories.md 생성
