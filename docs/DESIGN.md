# 포인트 관리 앱 설계서

> 가제: **ポイントまとめ帳** (포인트 유효기간 · 방치 계정 관리)
> 기간: 2026-11-27 ~ 2026-12-18

## 1. 한 줄 소개

여러 포인트 서비스(楽天, PayPay, dポイント 등)의 **잔액과 유효기간**을 한곳에서 관리하고,
**기한이 다가오는 포인트**와 **오래 안 쓴(休眠) 계정**을 알려주는 웹 앱.

### 만든 이유 (면접용 스토리)
- 일본에서 생활하며 ポイ活 문화를 경험함
- 가입만 하고 잊어버린 계정 → 포인트가 기한 만료로 사라짐
- "어디에 · 얼마 · 언제까지" 를 한눈에 보고 싶었다

### 설계 판단: 다른 서비스의 비밀번호는 저장하지 않는다
- 유출 시 피해가 큼 → **보안 리스크를 고려해 제외**
- 대신 "어떤 이메일로 가입했는지" 와 "로그인 페이지 링크" 만 저장

---

## 2. 기술 스택

| 용도 | 기술 |
|---|---|
| 개발 도구 | IntelliJ IDEA |
| 언어 | Java 21 |
| 프레임워크 | Spring Boot 3.5 (Maven) |
| DB | MySQL 8.0 |
| DB 연동 | MyBatis (SQL 을 XML 에 직접 작성) |
| 화면 | Thymeleaf + Bootstrap 5 |
| 인증 / 권한 | Spring Security (USER / ADMIN) |

---

## 3. 사용자 구분

| 권한 | 할 수 있는 것 |
|---|---|
| 비회원 | 메인 화면, 회원가입, 로그인 |
| **USER (사용자)** | 내 포인트 계정 · 잔액 관리, 대시보드 |
| **ADMIN (관리자)** | 사용자 기능 전부 + 포인트 서비스 마스터 관리 + 회원 관리 |

- 관리자 페이지 주소는 모두 `/admin/...` 으로 시작 → `SecurityConfig` 에서 ADMIN 만 접근 허용
- 화면 메뉴는 `sec:authorize="hasRole('ADMIN')"` 로 관리자에게만 표시

---

## 4. DB 설계 (MySQL)

```
users 1 ──── N point_accounts N ──── 1 point_services
                    │
                    1
                    │
                    N
             point_balances
```

### users (회원)
| 컬럼 | 타입 | 설명 |
|---|---|---|
| id | BIGINT PK AUTO_INCREMENT | |
| email | VARCHAR(255) UNIQUE | 로그인 ID |
| password | VARCHAR(255) | BCrypt 암호화된 비밀번호 |
| nickname | VARCHAR(50) | |
| role | VARCHAR(20) | `ROLE_USER` / `ROLE_ADMIN` |
| enabled | TINYINT(1) | 1 = 사용 가능, 0 = 관리자가 정지 |
| created_at | DATETIME | |

### point_services (포인트 서비스 마스터) ← 관리자가 관리
| 컬럼 | 타입 | 설명 |
|---|---|---|
| id | BIGINT PK | |
| name | VARCHAR(100) UNIQUE | 例) 楽天ポイント |
| login_url | VARCHAR(500) | 로그인 페이지 링크 |
| created_at | DATETIME | |

### point_accounts (내 포인트 계정) ← 사용자가 관리
| 컬럼 | 타입 | 설명 |
|---|---|---|
| id | BIGINT PK | |
| user_id | BIGINT FK | users.id |
| service_id | BIGINT FK | point_services.id |
| registered_email | VARCHAR(255) | 이 서비스에 가입한 이메일 (메모용) |
| memo | VARCHAR(500) | |
| last_used_date | DATE | 마지막 이용일 → 휴면 판단 (180일) |
| created_at | DATETIME | |

### point_balances (포인트 잔액 · 유효기간별)
| 컬럼 | 타입 | 설명 |
|---|---|---|
| id | BIGINT PK | |
| account_id | BIGINT FK | point_accounts.id |
| points | INT | 포인트 수 |
| point_type | VARCHAR(20) | `NORMAL`(通常) / `LIMITED`(期間限定) |
| expire_date | DATE NULL | NULL = 無期限, 30일 이내면 "기한 임박" |
| updated_at | DATETIME | |

> 하나의 계정에 "통상 1,200pt (2027/10까지)" + "기간한정 300pt (12/31까지)" 처럼
> 여러 건이 있을 수 있어서 잔액 테이블을 따로 나눴다. (면접 설명 포인트)

---

## 5. 화면 목록

### 공통 / 비회원
| URL | 화면 |
|---|---|
| `/` | 메인 |
| `/signup` | 회원가입 |
| `/login` | 로그인 |

### 사용자 (USER)
| URL | 화면 |
|---|---|
| `/dashboard` | 대시보드 (총 포인트, 만료 임박, 휴면 계정) |
| `/accounts` | 내 포인트 계정 목록 |
| `/accounts/new` | 계정 등록 (서비스 선택) |
| `/accounts/{id}` | 계정 상세 + 잔액 목록 |
| `/accounts/{id}/edit` | 계정 수정 |
| `/accounts/{id}/balances/new` | 잔액 추가 |

### 관리자 (ADMIN)
| URL | 화면 |
|---|---|
| `/admin/services` | 포인트 서비스 목록 · 등록 · 수정 · 삭제 |
| `/admin/users` | 회원 목록, 정지 / 해제 |

---

## 6. 개발 순서

각 기능은 항상 **화면 → 테이블 → DTO → Mapper → Service → Controller** 순서로 만든다.

```
화면(HTML)  →  테이블(SQL)  →  DTO  →  Mapper(인터페이스 + XML)  →  Service  →  Controller
"무엇을 보여줄까"  "어디에 저장할까"  "데이터 상자"  "SQL 실행"          "업무 규칙"   "URL 연결"
```

| # | 기능 | 대상 | 목표일 |
|---|---|---|---|
| 0 | 프로젝트 기본 설정 (pom, DB 접속, Security, 공통 헤더) | - | ✅ 11/27 |
| 1 | 회원가입 | 비회원 | 11/29 |
| 2 | 로그인 · 로그아웃 (DB 회원으로 로그인) | 비회원 | 12/1 |
| 3 | 포인트 서비스 마스터 CRUD | **관리자** | 12/3 |
| 4 | 내 포인트 계정 CRUD | 사용자 | 12/6 |
| 5 | 포인트 잔액 CRUD | 사용자 | 12/9 |
| 6 | 대시보드 (기한 임박 · 휴면 판정) | 사용자 | 12/11 |
| 7 | 회원 관리 (목록, 정지/해제) | **관리자** | 12/13 |
| 8 | 디자인 정리, 배포, 일본어 README | - | 12/18 |

### 여유 있으면
- 기한 임박 이메일 알림 (`@Scheduled` + Spring Mail)
- 서비스명 검색 / 유효기간 순 정렬 / 페이징
