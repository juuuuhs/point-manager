
CREATE DATABASE IF NOT EXISTS pointdb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

-- (내 PC 전용) 프로젝트용 MySQL 계정에 권한 주기. 다른 PC 에서는 계정 이름을 바꿔서 사용
-- GRANT ALL PRIVILEGES ON pointdb.* TO 'your_mysql_user'@'localhost';

USE pointdb;


-- 회원 테이블
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT       AUTO_INCREMENT PRIMARY KEY,         -- 회원 번호 (자동 증가)
    email      VARCHAR(255) NOT NULL UNIQUE,                    -- 로그인 ID, 중복 가입 불가
    password   VARCHAR(255) NOT NULL,                           -- BCrypt 암호화된 비밀번호
    nickname   VARCHAR(50)  NOT NULL,                           -- 별명
    role       VARCHAR(20)  NOT NULL DEFAULT 'ROLE_USER',       -- 권한 (ROLE_USER / ROLE_ADMIN)
    enabled    TINYINT(1)   NOT NULL DEFAULT 1,                 -- 1 = 사용 가능, 0 = 정지
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP  -- 가입 일시
);


-- 포인트 서비스 마스터 테이블 (관리자가 관리)
CREATE TABLE IF NOT EXISTS point_services (
    id         BIGINT       AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,                    -- 例) 楽天ポイント
    login_url  VARCHAR(500) NOT NULL,                           -- 로그인 페이지 링크
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);



-- 내 포인트 계정 테이블 (사용자가 관리)
CREATE TABLE IF NOT EXISTS point_accounts (
    id               BIGINT       AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT       NOT NULL,                     -- 누구의 계정인지
    service_id       BIGINT       NOT NULL,                     -- 어떤 포인트 서비스인지
    registered_email VARCHAR(255),                              -- 이 서비스에 가입한 이메일 (메모용)
    memo             VARCHAR(500),
    last_used_date   DATE,                                      -- 마지막 이용일 → 휴면 판단 (180일)
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- 회원이 탈퇴하면 그 회원의 포인트 계정도 같이 삭제
    FOREIGN KEY (user_id)    REFERENCES users(id) ON DELETE CASCADE,
    -- 서비스 삭제는 CASCADE 없음 → 사용 중인 서비스는 MySQL 이 삭제를 막아줌
    FOREIGN KEY (service_id) REFERENCES point_services(id)
);



-- 포인트 잔액 테이블 (유효기간별로 한 건씩)
CREATE TABLE IF NOT EXISTS point_balances (
    id          BIGINT      AUTO_INCREMENT PRIMARY KEY,
    account_id  BIGINT      NOT NULL,
    points      INT         NOT NULL,                           -- 포인트 수
    point_type  VARCHAR(20) NOT NULL DEFAULT 'NORMAL',          -- NORMAL(通常) / LIMITED(期間限定)
    expire_date DATE        NULL,                               -- NULL = 無期限
    updated_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
                            ON UPDATE CURRENT_TIMESTAMP,        -- 수정할 때마다 자동 갱신

    -- 포인트 계정이 삭제되면 그 잔액도 같이 삭제
    FOREIGN KEY (account_id) REFERENCES point_accounts(id) ON DELETE CASCADE
    );
    
    -- 포인트 사용 테이블
    create table if not exists point_usages (
    id bigint auto_increment primary key,  -- 번호
    account_id bigint not null, 
    point_type varchar(20) not null,
    points int not null,
    used_at datetime not null default current_timestamp,
    foreign key (account_id) references point_accounts(id) on delete cascade
    );
    
    -- 캠페인 테이블 
    create table if not exists point_campaigns (
    id bigint auto_increment primary key ,
    service_id bigint not null,
    title varchar(200) not null,
    description varchar(500),
    url varchar(500),
    start_date date not null,
    end_date date not null,
    created_at datetime not null default current_timestamp,
    foreign key(service_id) references point_services(id) on delete cascade
    );
    
	show tables;
    
    select*from pointdb.users;
    delete from pointdb.users where email = 'claude-test@example.com';

-- 잘못 만들어진 테이블 정리 (없으면 그냥 넘어감)
DROP TABLE IF EXISTS point_balances;   -- 자식부터 지워야 함
DROP TABLE IF EXISTS point_accounts;
DROP TABLE IF EXISTS uses;
DROP TABLE IF EXISTS usesrs;

update pointdb.users set role = 'ROLE_ADMIN' where email = 'java02@sdf.com';