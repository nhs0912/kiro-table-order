# Requirements Clarification Questions

비즈니스 컨텍스트에서 기존 요구사항과 충돌하는 부분이 발견되었습니다.
각 질문의 [Answer]: 태그 뒤에 선택한 옵션 문자를 입력해 주세요.

---

## Contradiction 1: 선결제 vs 결제 기능 제외

constraints.md에서 결제 관련 기능(카드, 현금, PG사 연동 등)은 구현 제외로 명시되어 있습니다.
그런데 "선결제를 해야만 테이블로 가져다 줄 수 있다"고 하셨습니다.
이 두 가지가 충돌합니다.

### Clarification Question 1
선결제 요구사항을 어떻게 처리하시겠습니까?

A) 실제 결제 기능 구현 — constraints.md의 결제 제외 조건을 철회하고, 실제 PG사 연동 또는 결제 처리를 구현
B) 결제 시뮬레이션 — 실제 결제 없이 "결제 완료" 버튼만 제공하여 주문 상태를 "결제완료"로 변경 (MVP용 모의 결제)
C) 결제 제외 유지 — 선결제 요구사항을 제거하고, 기존대로 주문만 처리 (결제는 별도 시스템에서 처리한다고 가정)
D) Other (please describe after [Answer]: tag below)

[Answer]: C

## Question 2
메뉴 카테고리 구조를 확인합니다. 브랜드(KFC, 맥도날드, 버거킹, 노브랜드버거)가 카테고리 역할을 하는 것이 맞습니까?

A) 예 — 브랜드가 최상위 카테고리 (예: KFC > 치킨버거, 맥도날드 > 빅맥 등)
B) 아니오 — 브랜드와 별도로 음식 종류별 카테고리 사용 (예: 버거, 사이드, 음료)
C) 2단계 구조 — 브랜드가 1차 카테고리, 음식 종류가 2차 카테고리
D) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 3
각 브랜드별 메뉴 수는 대략 어느 정도를 예상하시나요? (시드 데이터 준비 목적)

A) 브랜드당 3~5개 (소규모, 대표 메뉴만)
B) 브랜드당 10~15개 (중규모)
C) 브랜드당 20개 이상 (대규모, 실제 메뉴판 수준)
D) Other (please describe after [Answer]: tag below)

[Answer]: D : 대표 메뉴 1개만 가능해.

