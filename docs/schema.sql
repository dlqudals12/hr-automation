-- ============================================================
-- 1. TEAM : 내부 운영팀 관리
-- ============================================================
CREATE TABLE IF NOT EXISTS TEAM
(
    ID          BIGINT       NOT NULL COMMENT '팀 ID',
    TEAM_NAME   VARCHAR(100) NOT NULL COMMENT '팀명',
    DESCRIPTION VARCHAR(500) NULL     COMMENT '팀 설명',
    USE_YN      BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    CREATED_BY  VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT  DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY  VARCHAR(255) NULL     COMMENT '수정자',
    UPDATED_AT  DATETIME(6)  NULL     COMMENT '수정일시',

    PRIMARY KEY (ID)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '팀 관리';


-- ============================================================
-- 2. TEAM_GROUP : 팀 하위 그룹 관리
-- ============================================================
CREATE TABLE IF NOT EXISTS TEAM_GROUP
(
    ID          BIGINT       NOT NULL COMMENT '그룹 ID',
    TEAM_ID     BIGINT       NOT NULL COMMENT '소속 팀 ID',
    GROUP_NAME  VARCHAR(100) NOT NULL COMMENT '그룹명',
    DESCRIPTION VARCHAR(500) NULL     COMMENT '그룹 설명',
    USE_YN      BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    CREATED_BY  VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT  DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY  VARCHAR(255) NULL     COMMENT '수정자',
    UPDATED_AT  DATETIME(6)  NULL     COMMENT '수정일시',

    PRIMARY KEY (ID),

    UNIQUE KEY UK_TEAM_GROUP_TEAM_ID_GROUP_NAME
        (TEAM_ID, GROUP_NAME),

    CONSTRAINT FK_TEAM_GROUP_TEAM
        FOREIGN KEY (TEAM_ID) REFERENCES TEAM (ID)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '팀 그룹 관리';


-- ============================================================
-- 3. USER : 내부 사용자 관리
-- ============================================================
CREATE TABLE IF NOT EXISTS `USER`
(
    ID           BIGINT       NOT NULL COMMENT '사용자 TSID',
    TEAM_ID      BIGINT       NOT NULL COMMENT '소속 팀 ID',
    GROUP_ID     BIGINT       NULL     COMMENT '소속 그룹 ID',
    LOGIN_ID     VARCHAR(100) NOT NULL COMMENT '로그인 ID',
    PASSWORD     VARCHAR(255) NOT NULL COMMENT '비밀번호 해시',
    USER_NAME    VARCHAR(100) NOT NULL COMMENT '사용자명',
    EMAIL        VARCHAR(255) NULL     COMMENT '이메일',
    PHONE_NUMBER VARCHAR(30)  NULL     COMMENT '연락처',
    ROLE_TYPE    VARCHAR(30)  NOT NULL COMMENT '시스템 권한 유형',
    LEADER_YN    BOOLEAN      NOT NULL DEFAULT FALSE COMMENT '팀 리더 여부',
    USE_YN       BOOLEAN      NOT NULL DEFAULT TRUE  COMMENT '사용 여부',
    CREATED_BY   VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT   DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY   VARCHAR(255) NULL     COMMENT '수정자',
    UPDATED_AT   DATETIME(6)  NULL     COMMENT '수정일시',

    PRIMARY KEY (ID),

    UNIQUE KEY UK_USER_LOGIN_ID (LOGIN_ID),

    KEY IDX_USER_TEAM_ID (TEAM_ID),
    KEY IDX_USER_GROUP_ID (GROUP_ID),

    CONSTRAINT FK_USER_TEAM
        FOREIGN KEY (TEAM_ID) REFERENCES TEAM (ID),

    CONSTRAINT FK_USER_TEAM_GROUP
        FOREIGN KEY (GROUP_ID) REFERENCES TEAM_GROUP (ID)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '내부 사용자 관리';


-- ============================================================
-- 4. CUSTOMER : 고객사 관리
-- ============================================================
CREATE TABLE IF NOT EXISTS CUSTOMER
(
    ID            BIGINT       NOT NULL COMMENT '고객사 TSID',
    CUSTOMER_CODE VARCHAR(100) NULL     COMMENT '고객사 코드',
    CUSTOMER_NAME VARCHAR(200) NOT NULL COMMENT '고객사명',
    DESCRIPTION   VARCHAR(500) NULL     COMMENT '고객사 설명',
    USE_YN        BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    CREATED_BY    VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT    DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY    VARCHAR(255) NULL     COMMENT '수정자',
    UPDATED_AT    DATETIME(6)  NULL     COMMENT '수정일시',

    PRIMARY KEY (ID),

    UNIQUE KEY UK_CUSTOMER_CUSTOMER_CODE (CUSTOMER_CODE)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '고객사 관리';


-- ============================================================
-- 5. CUSTOMER_MANAGER : 고객사 측 담당자 관리
--
-- EXTERNAL_PID : ITSM 외부 담당자 식별값
-- ITSM 문의 수신 시 EXTERNAL_PID를 통해 담당자 및 고객사 식별
-- ============================================================
CREATE TABLE IF NOT EXISTS CUSTOMER_MANAGER
(
    ID              BIGINT       NOT NULL COMMENT '고객사 담당자 ID',
    CUSTOMER_ID     BIGINT       NOT NULL COMMENT '소속 고객사 ID',
    EXTERNAL_PID    VARCHAR(100) NULL     COMMENT 'ITSM 외부 담당자 식별값',
    MANAGER_NAME    VARCHAR(100) NOT NULL COMMENT '담당자명',
    DEPARTMENT_NAME VARCHAR(100) NULL     COMMENT '부서명',
    POSITION_NAME   VARCHAR(100) NULL     COMMENT '직급 및 직책',
    EMAIL           VARCHAR(255) NULL     COMMENT '이메일',
    PHONE_NUMBER    VARCHAR(30)  NULL     COMMENT '연락처',
    DESCRIPTION     VARCHAR(500) NULL     COMMENT '담당자 비고',
    USE_YN          BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    CREATED_BY      VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT      DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY      VARCHAR(255) NULL     COMMENT '수정자',
    UPDATED_AT      DATETIME(6)  NULL     COMMENT '수정일시',

    PRIMARY KEY (ID),

    UNIQUE KEY UK_CUSTOMER_MANAGER_EXTERNAL_PID (EXTERNAL_PID),

    KEY IDX_CUSTOMER_MANAGER_CUSTOMER_ID (CUSTOMER_ID),

    CONSTRAINT FK_CUSTOMER_MANAGER_CUSTOMER
        FOREIGN KEY (CUSTOMER_ID) REFERENCES CUSTOMER (ID)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '고객사 담당자 관리';


-- ============================================================
-- 6. PROJECT : 프로젝트 관리
--
-- CUSTOMER_ID         : 고객사
-- CUSTOMER_MANAGER_ID : 고객사 측 대표 담당자
-- GROUP_ID            : 내부 담당 그룹
-- USER_ID             : 내부 주담당자
-- ============================================================
CREATE TABLE IF NOT EXISTS PROJECT
(
    ID                  BIGINT       NOT NULL COMMENT '프로젝트 ID',
    CUSTOMER_ID         BIGINT       NOT NULL COMMENT '고객사 ID',
    CUSTOMER_MANAGER_ID BIGINT       NULL     COMMENT '고객사 측 대표 담당자 ID',
    GROUP_ID            BIGINT       NOT NULL COMMENT '내부 담당 그룹 ID',
    USER_ID             BIGINT       NOT NULL COMMENT '내부 주담당자 ID',
    PROJECT_CODE        VARCHAR(100) NULL     COMMENT '프로젝트 코드',
    PROJECT_NAME        VARCHAR(200) NOT NULL COMMENT '프로젝트명',
    DESCRIPTION         VARCHAR(500) NULL     COMMENT '프로젝트 설명',
    USE_YN              BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    CREATED_BY          VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT          DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY          VARCHAR(255) NULL     COMMENT '수정자',
    UPDATED_AT          DATETIME(6)  NULL     COMMENT '수정일시',

    PRIMARY KEY (ID),

    UNIQUE KEY UK_PROJECT_CUSTOMER_ID_PROJECT_CODE
        (CUSTOMER_ID, PROJECT_CODE),

    KEY IDX_PROJECT_CUSTOMER_MANAGER_ID (CUSTOMER_MANAGER_ID),
    KEY IDX_PROJECT_GROUP_ID (GROUP_ID),
    KEY IDX_PROJECT_USER_ID (USER_ID),

    CONSTRAINT FK_PROJECT_CUSTOMER
        FOREIGN KEY (CUSTOMER_ID) REFERENCES CUSTOMER (ID),

    CONSTRAINT FK_PROJECT_CUSTOMER_MANAGER
        FOREIGN KEY (CUSTOMER_MANAGER_ID) REFERENCES CUSTOMER_MANAGER (ID),

    CONSTRAINT FK_PROJECT_TEAM_GROUP
        FOREIGN KEY (GROUP_ID) REFERENCES TEAM_GROUP (ID),

    CONSTRAINT FK_PROJECT_USER
        FOREIGN KEY (USER_ID) REFERENCES `USER` (ID)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '프로젝트 관리';

-- ============================================================
-- SETTING_CODE : 프로젝트 설정 항목 정의
-- ============================================================
CREATE TABLE IF NOT EXISTS SETTING_CODE
(
    ID            BIGINT       NOT NULL COMMENT '설정 코드 ID',
    SETTING_TYPE  VARCHAR(50)  NOT NULL COMMENT '설정 유형',
    SETTING_CODE  VARCHAR(100) NOT NULL COMMENT '설정 항목 코드',
    SETTING_NAME  VARCHAR(100) NOT NULL COMMENT '설정 항목명',
    VALUE_TYPE    VARCHAR(30)  NOT NULL COMMENT '설정값 데이터 유형',
    DEFAULT_VALUE TEXT         NULL     COMMENT '기본 설정값',
    REQUIRED_YN   BOOLEAN      NOT NULL DEFAULT FALSE COMMENT '필수 여부',
    ENCRYPT_YN    BOOLEAN      NOT NULL DEFAULT FALSE COMMENT '암호화 여부',
    DESCRIPTION   VARCHAR(500) NULL     COMMENT '설정 항목 설명',
    SORT_ORDER    INT          NOT NULL DEFAULT 0 COMMENT '표시 순서',
    USE_YN        BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    CREATED_BY    VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT    DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY    VARCHAR(255) NULL     COMMENT '수정자',
    UPDATED_AT    DATETIME(6)  NULL     COMMENT '수정일시',

    PRIMARY KEY (ID),

    UNIQUE KEY UK_SETTING_CODE_TYPE_CODE
        (SETTING_TYPE, SETTING_CODE)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '프로젝트 설정 항목 정의';


-- ============================================================
-- PROJECT_SETTING : 프로젝트별 설정값 관리
--
-- ENVIRONMENT_TYPE   : COMMON, DEV, PROD
-- SETTING_GROUP_CODE : DEFAULT, WAS_01, WAS_02, MAIN_DB 등
-- SETTING_CODE_ID    : 설정 항목 정의 참조
-- SETTING_VALUE      : 실제 프로젝트 설정값
-- ============================================================
CREATE TABLE IF NOT EXISTS PROJECT_SETTING
(
    ID                 BIGINT       NOT NULL COMMENT '프로젝트 설정 ID',
    PROJECT_ID         BIGINT       NOT NULL COMMENT '프로젝트 ID',
    SETTING_CODE_ID    BIGINT       NOT NULL COMMENT '설정 코드 ID',
    ENVIRONMENT_TYPE   VARCHAR(30)  NOT NULL COMMENT '환경 유형',
    SETTING_GROUP_CODE VARCHAR(100) NOT NULL DEFAULT 'DEFAULT' COMMENT '설정 그룹 코드',
    SETTING_VALUE      TEXT         NULL     COMMENT '설정값',
    USE_YN             BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    CREATED_BY         VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT         DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY         VARCHAR(255) NULL     COMMENT '수정자',
    UPDATED_AT         DATETIME(6)  NULL     COMMENT '수정일시',

    PRIMARY KEY (ID),

    UNIQUE KEY UK_PROJECT_SETTING_ITEM
    (
        PROJECT_ID,
        ENVIRONMENT_TYPE,
        SETTING_GROUP_CODE,
        SETTING_CODE_ID
    ),

    KEY IDX_PROJECT_SETTING_SETTING_CODE_ID (SETTING_CODE_ID),

    CONSTRAINT FK_PROJECT_SETTING_PROJECT
        FOREIGN KEY (PROJECT_ID) REFERENCES PROJECT (ID),

    CONSTRAINT FK_PROJECT_SETTING_SETTING_CODE
        FOREIGN KEY (SETTING_CODE_ID) REFERENCES SETTING_CODE (ID)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '프로젝트별 설정값 관리';

-- ============================================================
-- USER_SETTING : 기존 개인 화면 설정
-- ============================================================
CREATE TABLE IF NOT EXISTS USER_SETTING
(
    ID               BIGINT       NOT NULL COMMENT '사용자 설정 ID',
    USER_ID          BIGINT       NOT NULL COMMENT '사용자 ID',
    THEME            VARCHAR(20)  NOT NULL DEFAULT 'LIGHT' COMMENT '화면 테마',
    AGENT_TYPE       VARCHAR(30)  NULL COMMENT '기본 AI 에이전트 유형',
    MODEL            VARCHAR(100) NULL COMMENT '기본 AI 모델',
    REASONING_EFFORT VARCHAR(30)  NULL COMMENT '기본 추론 수준',
    CREATED_BY       VARCHAR(255) NOT NULL COMMENT '등록자',
    CREATED_AT       DATETIME(6)  NOT NULL COMMENT '등록일시',
    UPDATED_BY       VARCHAR(255) NULL COMMENT '수정자',
    UPDATED_AT       DATETIME(6)  NULL COMMENT '수정일시',
    PRIMARY KEY (ID),
    UNIQUE KEY UK_USER_SETTING_USER_ID (USER_ID),
    CONSTRAINT FK_USER_SETTING_USER FOREIGN KEY (USER_ID) REFERENCES `USER` (ID)
)
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_unicode_ci
COMMENT = '사용자별 화면 및 AI 기본 설정';
