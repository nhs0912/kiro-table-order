# User Stories Clarification — 대기열 기능

constraints.md에서 아래 기능이 제외 범위로 명시되어 있습니다:
- 알림 시스템 (푸시, SMS 등)
- 외부 연동 (소셜 미디어, 외부 API)
- 예약 시스템

카카오톡 대기 신청은 이 세 가지 제외 항목에 모두 해당됩니다.

---

## Clarification Question 1
카카오톡 대기 신청 기능을 어떻게 처리하시겠습니까?

A) 카카오톡 연동 구현 — constraints.md의 외부 연동/알림 제외 조건을 철회하고, 카카오 API를 연동하여 대기 신청 및 알림 구현
B) 자체 웹 대기열 — 카카오톡 대신 웹 브라우저 기반 대기열 시스템 구현 (고객이 QR코드나 URL로 접속하여 대기 등록)
C) 제외 — 대기열/대기 신청 기능을 MVP에서 제외하고, 현장에서 직접 줄서기로 운영
D) Other (please describe after [Answer]: tag below)

[Answer]: C

## Clarification Question 2
순서대로 착석하는 규칙은 시스템에서 어떻게 관리하시겠습니까?

A) 시스템 자동 배정 — 빈 테이블 중 번호가 가장 낮은 테이블을 자동 배정
B) 관리자 수동 배정 — 관리자가 대시보드에서 빈 테이블을 확인하고 직접 안내
C) 제외 — 착석 순서 관리는 시스템 범위 밖, 현장에서 직접 관리
D) Other (please describe after [Answer]: tag below)

[Answer]: A
