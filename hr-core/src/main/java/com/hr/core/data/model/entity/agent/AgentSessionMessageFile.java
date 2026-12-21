package com.hr.core.data.model.entity.agent;

import com.hr.core.data.model.entity.BaseEntity;
import com.hr.core.data.model.entity.file.StoredFile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

/**
 * AI 대화 메시지와 첨부파일을 연결한다.
 */
@Getter
@Entity
@Table(name = "AGENT_SESSION_MESSAGE_FILE")
@Comment("AI 대화 메시지별 첨부파일 관리")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentSessionMessageFile extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("AI 대화 메시지 첨부 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "AGENT_SESSION_MESSAGE_ID", nullable = false)
    @Comment("첨부를 보낸 AI 대화 메시지 ID")
    private AgentSessionMessage agentSessionMessage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FILE_ID", nullable = false)
    @Comment("첨부파일 ID")
    private StoredFile file;

    /**
     * 대화 첨부 연결 생성
     */
    @Builder
    private AgentSessionMessageFile(AgentSessionMessage agentSessionMessage, StoredFile file) {
        this.agentSessionMessage = agentSessionMessage;
        this.file = file;
    }
}
