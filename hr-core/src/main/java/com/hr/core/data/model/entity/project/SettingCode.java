package com.hr.core.data.model.entity.project;

import com.hr.core.data.model.entity.GeneratedIdEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 프로젝트 설정 항목 정의 Entity.
 */
@Entity
@Table(name = "SETTING_CODE")
@Comment("프로젝트 설정 항목 정의")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SettingCode extends GeneratedIdEntity {

    @Column(name = "SETTING_TYPE", nullable = false, length = 50)
    @Comment("설정 유형")
    private String settingType;

    @Column(name = "SETTING_CODE", nullable = false, length = 100)
    @Comment("설정 항목 코드")
    private String settingCode;

    @Column(name = "SETTING_NAME", nullable = false, length = 100)
    @Comment("설정 항목명")
    private String settingName;

    @Column(name = "VALUE_TYPE", nullable = false, length = 30)
    @Comment("설정값 데이터 유형")
    private String valueType;

    @Column(name = "DEFAULT_VALUE")
    @Comment("기본 설정값")
    private String defaultValue;

    @Column(name = "REQUIRED_YN", nullable = false)
    @Comment("필수 여부")
    private boolean requiredYn;

    @Column(name = "ENCRYPT_YN", nullable = false)
    @Comment("암호화 여부")
    private boolean encryptYn;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("설정 항목 설명")
    private String description;

    @Column(name = "SORT_ORDER", nullable = false)
    @Comment("표시 순서")
    private int sortOrder;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private boolean useYn = true;

    @Builder
    public SettingCode(String settingType, String settingCode, String settingName, String valueType, String defaultValue, boolean requiredYn, boolean encryptYn, String description, int sortOrder) {
        this.settingType = settingType;
        this.settingCode = settingCode;
        this.settingName = settingName;
        this.valueType = valueType;
        this.defaultValue = defaultValue;
        this.requiredYn = requiredYn;
        this.encryptYn = encryptYn;
        this.description = description;
        this.sortOrder = sortOrder;
    }

    /**
     * 프로젝트 설정 항목 정의의 수정 가능한 정보를 변경한다.
     */
    public void update(String settingType, String settingCode, String settingName, String valueType, String defaultValue, boolean requiredYn, boolean encryptYn, String description, int sortOrder) {
        this.settingType = settingType;
        this.settingCode = settingCode;
        this.settingName = settingName;
        this.valueType = valueType;
        this.defaultValue = defaultValue;
        this.requiredYn = requiredYn;
        this.encryptYn = encryptYn;
        this.description = description;
        this.sortOrder = sortOrder;
    }

    /**
     * 사용 여부를 변경한다.
     */
    public void changeUse(boolean useYn) {
        this.useYn = useYn;
    }
}
