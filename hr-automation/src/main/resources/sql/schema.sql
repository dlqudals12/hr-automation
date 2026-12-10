-- 초기 구현용 MariaDB 스키마. ID는 애플리케이션에서 생성한다.
-- DB 외래키 제약 없이 서비스에서 참조 무결성을 검증한다.

CREATE TABLE IF NOT EXISTS team (
    id BIGINT NOT NULL COMMENT 'PK',
    teamName VARCHAR(100) NOT NULL COMMENT '팀 이름',
    description VARCHAR(500) NULL COMMENT '설명',
    enabledYn BOOLEAN NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='팀 정보';

CREATE TABLE IF NOT EXISTS user (
    id BIGINT NOT NULL COMMENT 'PK',
    teamId BIGINT NULL COMMENT '소속 팀 PK',
    userId VARCHAR(20) NOT NULL COMMENT '로그인 ID',
    password VARCHAR(255) NOT NULL COMMENT '비밀번호 해시',
    email VARCHAR(200) NOT NULL COMMENT '이메일',
    userName VARCHAR(100) NOT NULL COMMENT '사용자 이름',
    role VARCHAR(30) NOT NULL COMMENT '권한: USER, ADMIN',
    enabledYn BOOLEAN NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    lastLoginAt DATETIME(6) NULL COMMENT '마지막 로그인 일시',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_userId (userId),
    KEY idx_user_teamId (teamId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='사용자 정보';

CREATE TABLE IF NOT EXISTS user_setting (
    id BIGINT NOT NULL COMMENT 'PK',
    userId BIGINT NOT NULL COMMENT '사용자 PK',
    theme VARCHAR(20) NOT NULL DEFAULT 'LIGHT' COMMENT '화면 테마',
    agentType VARCHAR(30) NULL COMMENT '기본 Agent 유형',
    model VARCHAR(100) NULL COMMENT '기본 모델',
    reasoningEffort VARCHAR(30) NULL COMMENT '기본 추론 수준',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_userSetting_userId (userId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='개인 설정';

CREATE TABLE IF NOT EXISTS customer (
    id BIGINT NOT NULL COMMENT 'PK',
    externalId VARCHAR(100) NULL COMMENT 'ITSM 고객사 식별자',
    customerCode VARCHAR(50) NOT NULL COMMENT '고객사 코드',
    customerName VARCHAR(200) NOT NULL COMMENT '고객사 이름',
    description TEXT NULL COMMENT '설명',
    enabledYn BOOLEAN NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    syncedAt DATETIME(6) NULL COMMENT 'ITSM 동기화 일시',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_customer_customerCode (customerCode),
    UNIQUE KEY uk_customer_externalId (externalId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='고객사 정보';

CREATE TABLE IF NOT EXISTS customer_group (
    id BIGINT NOT NULL COMMENT 'PK',
    teamId BIGINT NOT NULL COMMENT '소속 팀 PK',
    groupName VARCHAR(100) NOT NULL COMMENT '그룹 이름',
    description VARCHAR(500) NULL COMMENT '설명',
    enabledYn BOOLEAN NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    KEY idx_customerGroup_teamId (teamId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='고객사 담당 그룹';

CREATE TABLE IF NOT EXISTS group_member (
    id BIGINT NOT NULL COMMENT 'PK',
    groupId BIGINT NOT NULL COMMENT '그룹 PK',
    userId BIGINT NOT NULL COMMENT '사용자 PK',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_groupMember_groupId_userId (groupId, userId),
    KEY idx_groupMember_userId (userId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='그룹 소속 사용자';

CREATE TABLE IF NOT EXISTS group_customer (
    id BIGINT NOT NULL COMMENT 'PK',
    groupId BIGINT NOT NULL COMMENT '그룹 PK',
    customerId BIGINT NOT NULL COMMENT '고객사 PK',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_groupCustomer_groupId_customerId (groupId, customerId),
    KEY idx_groupCustomer_customerId (customerId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='그룹 담당 고객사';

CREATE TABLE IF NOT EXISTS customer_manager (
    id BIGINT NOT NULL COMMENT 'PK',
    customerId BIGINT NOT NULL COMMENT '고객사 PK',
    userId BIGINT NOT NULL COMMENT '주담당 사용자 PK',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_customerManager_customerId (customerId),
    KEY idx_customerManager_userId (userId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='고객사 주담당자';

CREATE TABLE IF NOT EXISTS project (
    id BIGINT NOT NULL COMMENT 'PK',
    customerId BIGINT NOT NULL COMMENT '고객사 PK',
    projectName VARCHAR(200) NOT NULL COMMENT '프로젝트 이름',
    description TEXT NULL COMMENT '설명',
    gitUrl VARCHAR(1000) NULL COMMENT 'Git 저장소 주소',
    enabledYn BOOLEAN NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    KEY idx_project_customerId (customerId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='고객사 프로젝트';

CREATE TABLE IF NOT EXISTS project_environment (
    id BIGINT NOT NULL COMMENT 'PK',
    projectId BIGINT NOT NULL COMMENT '프로젝트 PK',
    environmentType VARCHAR(30) NOT NULL COMMENT '환경 유형: DEV, PROD',
    branchName VARCHAR(255) NULL COMMENT 'Git 브랜치',
    enabledYn BOOLEAN NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_projectEnvironment_projectId_environmentType (projectId, environmentType)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='프로젝트 실행 환경';

CREATE TABLE IF NOT EXISTS file (
    id BIGINT NOT NULL COMMENT 'PK',
    originalName VARCHAR(255) NOT NULL COMMENT '원본 파일명',
    storageKey VARCHAR(500) NOT NULL COMMENT '저장소 내부 식별자',
    contentType VARCHAR(200) NULL COMMENT 'MIME 유형',
    fileSize BIGINT NOT NULL COMMENT '파일 크기 바이트',
    checksum VARCHAR(128) NULL COMMENT '파일 체크섬',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_file_storageKey (storageKey),
    CONSTRAINT ck_file_fileSize CHECK (fileSize >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='파일 메타데이터';

CREATE TABLE IF NOT EXISTS inquiry (
    id BIGINT NOT NULL COMMENT 'PK',
    customerId BIGINT NOT NULL COMMENT '고객사 PK',
    projectId BIGINT NULL COMMENT '프로젝트 PK',
    assigneeId BIGINT NULL COMMENT '문의 담당 사용자 PK',
    sourceType VARCHAR(30) NOT NULL COMMENT '문의 출처: ITSM, EMAIL, PHONE, ETC',
    externalId VARCHAR(100) NULL COMMENT '외부 문의 식별자',
    title VARCHAR(500) NOT NULL COMMENT '문의 제목',
    content LONGTEXT NOT NULL COMMENT '문의 원문',
    inquiryStatus VARCHAR(30) NOT NULL DEFAULT 'RECEIVED' COMMENT '문의 처리 상태',
    statusChangedAt DATETIME(6) NOT NULL COMMENT '마지막 문의 상태 변경 일시',
    receivedAt DATETIME(6) NOT NULL COMMENT '문의 접수 일시',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_inquiry_sourceType_externalId (sourceType, externalId),
    KEY idx_inquiry_customerId_inquiryStatus (customerId, inquiryStatus),
    KEY idx_inquiry_assigneeId (assigneeId),
    KEY idx_inquiry_projectId (projectId),
    KEY idx_inquiry_receivedAt (receivedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='문의 정보';

CREATE TABLE IF NOT EXISTS inquiry_history (
    id BIGINT NOT NULL COMMENT 'PK',
    inquiryId BIGINT NOT NULL COMMENT '문의 PK',
    previousStatus VARCHAR(30) NULL COMMENT '변경 전 문의 상태, 최초 등록은 NULL',
    inquiryStatus VARCHAR(30) NOT NULL COMMENT '변경 후 문의 상태',
    changedBy VARCHAR(255) NOT NULL COMMENT '상태 변경자 로그인 ID',
    changedAt DATETIME(6) NOT NULL COMMENT '상태 변경 일시',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    KEY idx_inquiryHistory_inquiryId_changedAt (inquiryId, changedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='문의 상태 변경 이력';

CREATE TABLE IF NOT EXISTS inquiry_attachment (
    id BIGINT NOT NULL COMMENT 'PK',
    inquiryId BIGINT NOT NULL COMMENT '문의 PK',
    fileId BIGINT NOT NULL COMMENT '파일 PK',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_inquiryAttachment_inquiryId_fileId (inquiryId, fileId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='문의 첨부파일';

CREATE TABLE IF NOT EXISTS conversation (
    id BIGINT NOT NULL COMMENT 'PK',
    inquiryId BIGINT NULL COMMENT '연결 문의 PK',
    title VARCHAR(500) NOT NULL COMMENT '대화방 제목',
    ownerId BIGINT NOT NULL COMMENT '생성 사용자 PK',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE' COMMENT '대화방 상태',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    KEY idx_conversation_inquiryId (inquiryId),
    KEY idx_conversation_ownerId (ownerId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 대화방';

CREATE TABLE IF NOT EXISTS conversation_message (
    id BIGINT NOT NULL COMMENT 'PK',
    conversationId BIGINT NOT NULL COMMENT '대화방 PK',
    userId BIGINT NULL COMMENT '발신 사용자 PK',
    messageRole VARCHAR(30) NOT NULL COMMENT '발신 유형: USER, ASSISTANT, SYSTEM, TOOL',
    content LONGTEXT NOT NULL COMMENT '메시지 내용',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '메시지 등록 일시',
    PRIMARY KEY (id),
    KEY idx_conversationMessage_conversationId_createdAt (conversationId, createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 대화 메시지';

CREATE TABLE IF NOT EXISTS agent_instruction (
    id BIGINT NOT NULL COMMENT 'PK',
    scopeType VARCHAR(30) NOT NULL COMMENT '범위: COMPANY_GLOBAL, COMPANY_PROJECT, PERSONAL_GLOBAL, PERSONAL_PROJECT',
    userId BIGINT NULL COMMENT '개인 지침 사용자 PK',
    projectId BIGINT NULL COMMENT '프로젝트 PK',
    fileId BIGINT NOT NULL COMMENT '지침 파일 PK',
    enabledYn BOOLEAN NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    KEY idx_agentInstruction_scopeType_userId_projectId (scopeType, userId, projectId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 지침 파일';

CREATE TABLE IF NOT EXISTS guardrail_rule (
    id BIGINT NOT NULL COMMENT 'PK',
    ruleName VARCHAR(100) NOT NULL COMMENT '규칙 이름',
    targetType VARCHAR(30) NOT NULL COMMENT '검사 대상 유형',
    matchType VARCHAR(30) NOT NULL COMMENT '검출 방식: REGEX, KEYWORD, COLUMN, PATH',
    pattern TEXT NOT NULL COMMENT '검출 규칙',
    actionType VARCHAR(30) NOT NULL COMMENT '처리 방식: MASK, TOKENIZE, BLOCK',
    priority INT NOT NULL DEFAULT 0 COMMENT '처리 순서',
    enabledYn BOOLEAN NOT NULL DEFAULT TRUE COMMENT '사용 여부',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    KEY idx_guardrailRule_enabledYn_priority (enabledYn, priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='가드레일 검증 규칙';

CREATE TABLE IF NOT EXISTS guardrail_mapping (
    id BIGINT NOT NULL COMMENT 'PK',
    conversationId BIGINT NOT NULL COMMENT '대화방 PK',
    token VARCHAR(100) NOT NULL COMMENT '치환 식별자',
    originalEncrypted LONGTEXT NOT NULL COMMENT '암호화된 원본 값',
    originalFingerprint VARCHAR(128) NOT NULL COMMENT '원본 식별용 키 기반 해시',
    expiresAt DATETIME(6) NULL COMMENT '매핑 만료 일시',
    createdBy VARCHAR(255) NOT NULL COMMENT '등록한 사용자 로그인 ID',
    updatedBy VARCHAR(255) NOT NULL COMMENT '수정한 사용자 로그인 ID',
    createdAt DATETIME(6) NOT NULL COMMENT '등록 일시',
    updatedAt DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    UNIQUE KEY uk_guardrailMapping_conversationId_token (conversationId, token),
    UNIQUE KEY uk_guardrailMapping_conversationId_originalFingerprint (conversationId, originalFingerprint)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='가드레일 치환값 매핑';
