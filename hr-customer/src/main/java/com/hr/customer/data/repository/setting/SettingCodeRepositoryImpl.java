package com.hr.customer.data.repository.setting;

import com.hr.core.data.model.entity.project.SettingCode;
import com.hr.core.data.model.entity.project.QSettingCode;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 프로젝트 설정 항목 정의 목록을 전달받은 조건만 적용하여 검색한다.
 */
@Repository
@RequiredArgsConstructor
public class SettingCodeRepositoryImpl implements SettingCodeRepositoryCustom {

    private final JPAQueryFactory jpaQueryFactory;
    private final QSettingCode code = QSettingCode.settingCode1;

    /**
     * 입력된 검색 조건을 조합한다.
     */
    @Override
    public List<SettingCode> search(String settingType, String settingCode, String settingName, Boolean useYn) {
        return jpaQueryFactory
                .selectFrom(code)
                .where(settingTypeContains(settingType), settingCodeContains(settingCode), settingNameContains(settingName), useYnEq(useYn))
                .orderBy(code.id.desc())
                .fetch();
    }

    private BooleanExpression settingTypeContains(String settingType) {
        // 검색어가 없으면 설정 유형을 제한하지 않는다.
        if (settingType == null || settingType.isBlank()) {
            return null;
        }

        return code.settingType.containsIgnoreCase(settingType);
    }

    private BooleanExpression settingCodeContains(String settingCode) {
        // 검색어가 없으면 설정 코드를 제한하지 않는다.
        if (settingCode == null || settingCode.isBlank()) {
            return null;
        }

        return code.settingCode.containsIgnoreCase(settingCode);
    }

    private BooleanExpression settingNameContains(String settingName) {
        // 검색어가 없으면 설정 항목명을 제한하지 않는다.
        if (settingName == null || settingName.isBlank()) {
            return null;
        }

        return code.settingName.containsIgnoreCase(settingName);
    }

    private BooleanExpression useYnEq(Boolean useYn) {
        // 사용 여부가 없으면 활성·비활성 항목을 모두 조회한다.
        if (useYn == null) {
            return null;
        }

        return code.useYn.eq(useYn);
    }
}
