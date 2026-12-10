-- 기존 DB에만 운영자 확인 후 수동 적용한다. 신규 DB는 schema.sql을 사용한다.
ALTER TABLE inquiry
    CHANGE COLUMN status inquiryStatus VARCHAR(30) NOT NULL DEFAULT 'RECEIVED' COMMENT '문의 처리 상태',
    ADD COLUMN statusChangedAt DATETIME(6) NULL COMMENT '마지막 문의 상태 변경 일시';

UPDATE inquiry SET statusChangedAt = COALESCE(updatedAt, receivedAt);

ALTER TABLE inquiry
    MODIFY COLUMN statusChangedAt DATETIME(6) NOT NULL COMMENT '마지막 문의 상태 변경 일시',
    DROP INDEX idx_inquiry_customerId_status,
    ADD KEY idx_inquiry_customerId_inquiryStatus (customerId, inquiryStatus);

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
