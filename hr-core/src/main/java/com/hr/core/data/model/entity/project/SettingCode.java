package com.hr.core.data.model.entity.project;

import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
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
public class SettingCode extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("설정 코드 ID")
    private Long id;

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
    private Boolean requiredYn = false;

    @Column(name = "ENCRYPT_YN", nullable = false)
    @Comment("암호화 여부")
    private Boolean encryptYn = false;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("설정 항목 설명")
    private String description;

    @Column(name = "SORT_ORDER", nullable = false)
    @Comment("표시 순서")
    private Integer sortOrder;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    /**
     * 설정 코드 생성
     */
    @Builder
    public SettingCode(String settingType, String settingCode, String settingName, String valueType, String defaultValue, Boolean requiredYn, Boolean encryptYn, String description, Integer sortOrder) {
        this.settingType = settingType;
        this.settingCode = settingCode;
        this.settingName = settingName;
        this.valueType = valueType;
        this.defaultValue = defaultValue;
        this.requiredYn = requiredYn == null ? false : requiredYn;
        this.encryptYn = encryptYn == null ? false : encryptYn;
        this.description = description;
        this.sortOrder = sortOrder;
    }

    /**
     * 설정 코드 수정
     */
    public void update(String settingType, String settingCode, String settingName, String valueType, String defaultValue, Boolean requiredYn, Boolean encryptYn, String description, Integer sortOrder) {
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
     * 설정 코드 사용 여부 변경
     */
    public void changeUse(Boolean useYn) {
        this.useYn = useYn;
    }

    /**
     * 식별자 할당
     */
    @PrePersist
    protected void assignId() {

        // 새 Entity에만 식별자를 부여한다.
        if (id == null) {
            id = IdGenerator.next();
        }
    }
}
