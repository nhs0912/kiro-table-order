# Requirements Verification Questions

요구사항 문서를 분석한 결과, 다음 사항들에 대한 확인이 필요합니다.
각 질문의 [Answer]: 태그 뒤에 선택한 옵션 문자를 입력해 주세요.

---

## Question 1
백엔드 프레임워크 및 프로그래밍 언어는 무엇을 사용하시겠습니까?

A) Node.js + Express (JavaScript/TypeScript)
B) Python + FastAPI
C) Java + Spring Boot
D) Go + Gin/Echo
E) Other (please describe after [Answer]: tag below)

[Answer]: C

## Question 2
프론트엔드 프레임워크는 무엇을 사용하시겠습니까?

A) React (JavaScript/TypeScript)
B) Vue.js
C) Next.js (React 기반 풀스택)
D) Vanilla HTML/CSS/JavaScript (프레임워크 없음)
E) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 3
데이터베이스는 무엇을 사용하시겠습니까?

A) PostgreSQL (관계형)
B) MySQL (관계형)
C) Amazon DynamoDB (NoSQL)
D) SQLite (경량 관계형, 개발/소규모 매장용)
E) Other (please describe after [Answer]: tag below)

[Answer]: C

## Question 4
배포 환경은 어디를 대상으로 하시겠습니까?

A) AWS 클라우드 (EC2, ECS, Lambda 등)
B) 로컬/온프레미스 서버
C) Docker 컨테이너 (환경 무관)
D) 아직 미정 — 로컬 개발 환경에서 먼저 동작하도록 구현
E) Other (please describe after [Answer]: tag below)

[Answer]: B

## Question 5
매장(Store)은 단일 매장만 지원하면 되나요, 아니면 다중 매장(멀티테넌트)을 지원해야 하나요?

A) 단일 매장만 지원 (MVP 단순화)
B) 다중 매장 지원 (멀티테넌트 — 각 매장이 독립적으로 운영)
C) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 6
메뉴 이미지는 어떻게 관리하시겠습니까?

A) 외부 이미지 URL만 저장 (이미지 호스팅은 별도)
B) 서버에 직접 이미지 파일 업로드 및 저장
C) AWS S3 등 클라우드 스토리지에 업로드
D) MVP에서는 이미지 URL만 텍스트로 저장, 업로드 기능 제외
E) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 7
관리자 계정은 어떻게 관리하시겠습니까?

A) 사전 등록된 관리자 계정만 사용 (DB에 직접 등록)
B) 관리자 회원가입 기능 포함
C) 초기 관리자 계정을 시드 데이터로 생성하고, 추가 계정은 기존 관리자가 생성
D) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 8
고객용 인터페이스와 관리자용 인터페이스를 어떻게 구성하시겠습니까?

A) 하나의 웹 애플리케이션에서 라우팅으로 분리 (예: /customer, /admin)
B) 완전히 별도의 프론트엔드 애플리케이션 2개
C) Other (please describe after [Answer]: tag below)

[Answer]: B

## Question 9
테이블 비밀번호의 용도와 보안 수준은 어떻게 설정하시겠습니까?

A) 단순 숫자 PIN (4~6자리) — 태블릿 초기 설정 시 인증용
B) 영문+숫자 조합 비밀번호 — 보안 강화
C) 비밀번호 없이 매장ID + 테이블번호만으로 인증
D) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 10: Security Extensions
Should security extension rules be enforced for this project?

A) Yes — enforce all SECURITY rules as blocking constraints (recommended for production-grade applications)
B) No — skip all SECURITY rules (suitable for PoCs, prototypes, and experimental projects)
X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 11: Property-Based Testing Extension
Should property-based testing (PBT) rules be enforced for this project?

A) Yes — enforce all PBT rules as blocking constraints (recommended for projects with business logic, data transformations, serialization, or stateful components)
B) Partial — enforce PBT rules only for pure functions and serialization round-trips (suitable for projects with limited algorithmic complexity)
C) No — skip all PBT rules (suitable for simple CRUD applications, UI-only projects, or thin integration layers with no significant business logic)
X) Other (please describe after [Answer]: tag below)

[Answer]: A
