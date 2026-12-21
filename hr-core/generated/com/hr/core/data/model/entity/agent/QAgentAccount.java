package com.hr.core.data.model.entity.agent;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAgentAccount is a Querydsl query type for AgentAccount
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAgentAccount extends EntityPathBase<AgentAccount> {

    private static final long serialVersionUID = -1817608373L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAgentAccount agentAccount = new QAgentAccount("agentAccount");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final StringPath accessToken = createString("accessToken");

    public final DateTimePath<java.time.LocalDateTime> accessTokenAt = createDateTime("accessTokenAt", java.time.LocalDateTime.class);

    public final StringPath accountEmail = createString("accountEmail");

    public final StringPath accountName = createString("accountName");

    public final StringPath accountPath = createString("accountPath");

    public final EnumPath<AgentAccountScope> accountScope = createEnum("accountScope", AgentAccountScope.class);

    public final EnumPath<AgentType> agentType = createEnum("agentType", AgentType.class);

    public final DateTimePath<java.time.LocalDateTime> authCheckedAt = createDateTime("authCheckedAt", java.time.LocalDateTime.class);

    public final DateTimePath<java.time.LocalDateTime> authenticatedAt = createDateTime("authenticatedAt", java.time.LocalDateTime.class);

    public final EnumPath<AgentAuthStatus> authStatus = createEnum("authStatus", AgentAuthStatus.class);

    public final StringPath authType = createString("authType");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final DateTimePath<java.time.LocalDateTime> primaryResetAt = createDateTime("primaryResetAt", java.time.LocalDateTime.class);

    public final NumberPath<java.math.BigDecimal> primaryUsedPercent = createNumber("primaryUsedPercent", java.math.BigDecimal.class);

    public final StringPath refreshToken = createString("refreshToken");

    public final DateTimePath<java.time.LocalDateTime> refreshTokenAt = createDateTime("refreshTokenAt", java.time.LocalDateTime.class);

    public final DateTimePath<java.time.LocalDateTime> secondaryResetAt = createDateTime("secondaryResetAt", java.time.LocalDateTime.class);

    public final NumberPath<java.math.BigDecimal> secondaryUsedPercent = createNumber("secondaryUsedPercent", java.math.BigDecimal.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final DateTimePath<java.time.LocalDateTime> usageCheckedAt = createDateTime("usageCheckedAt", java.time.LocalDateTime.class);

    public final com.hr.core.data.model.entity.user.QUser user;

    public final BooleanPath useYn = createBoolean("useYn");

    public QAgentAccount(String variable) {
        this(AgentAccount.class, forVariable(variable), INITS);
    }

    public QAgentAccount(Path<? extends AgentAccount> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAgentAccount(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAgentAccount(PathMetadata metadata, PathInits inits) {
        this(AgentAccount.class, metadata, inits);
    }

    public QAgentAccount(Class<? extends AgentAccount> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.user = inits.isInitialized("user") ? new com.hr.core.data.model.entity.user.QUser(forProperty("user"), inits.get("user")) : null;
    }

}

