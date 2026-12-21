package com.hr.core.global.generator;

import org.hibernate.MappingException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.enhanced.SequenceStyleGenerator;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.type.Type;

import java.util.Properties;

/**
 * Hibernate의 DB 시퀀스를 사용해 지정한 시작값부터 PK를 생성한다.
 */
public class StartAtIdGenerator extends SequenceStyleGenerator {

    private final int startAt;

    /**
     * PK 시작값 설정
     */
    public StartAtIdGenerator(StartAtId annotation) {
        this.startAt = annotation.value();

        if (startAt < 1) {
            throw new MappingException("PK 시작값은 1 이상이어야 함");
        }
    }

    /**
     * DB 시퀀스 설정
     */
    @Override
    public void configure(Type type, Properties parameters, ServiceRegistry serviceRegistry) {
        // 새 시퀀스의 시작값을 지정하고 한 건씩 번호를 받는다.
        parameters.setProperty(INITIAL_PARAM, Integer.toString(startAt));
        parameters.setProperty(INCREMENT_PARAM, "1");
        super.configure(type, parameters, serviceRegistry);
    }

    /**
     * PK 생성
     */
    @Override
    public Object generate(SharedSessionContractImplementor session, Object entity) {
        // 이미 존재하는 시퀀스의 시작값도 어노테이션과 일치해야 한다.
        Number id = (Number) super.generate(session, entity);

        if (id.longValue() < startAt) {
            throw new IllegalStateException("DB 시퀀스 값이 PK 시작값보다 작음");
        }

        return id;
    }
}
