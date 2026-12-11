package com.hr.automation.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 업무 모듈의 동적 검색이 같은 영속성 컨텍스트를 사용하도록 한다.
 */
@Configuration
public class QuerydslConfig {

    /**
     * QueryDSL 검색용 팩토리를 등록한다.
     */
    @Bean
    public JPAQueryFactory jpaQueryFactory(EntityManager entityManager) {
        return new JPAQueryFactory(entityManager);
    }
}
