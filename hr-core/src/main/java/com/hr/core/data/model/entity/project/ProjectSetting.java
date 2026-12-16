package com.hr.core.data.model.entity.project;

import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 프로젝트별 설정값 관리 Entity.
 */
@Entity
@Table(name = "PROJECT_SETTING")
@Comment("프로젝트별 설정값 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProjectSetting extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("프로젝트 설정 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PROJECT_ID", nullable = false)
    @Comment("프로젝트 ID")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SETTING_CODE_ID", nullable = false)
    @Comment("설정 코드 ID")
    private SettingCode settingCode;

    @Column(name = "ENVIRONMENT_TYPE", nullable = false, length = 30)
    @Comment("환경 유형")
    private String environmentType;

    @Column(name = "SETTING_GROUP_CODE", nullable = false, length = 100)
    @Comment("설정 그룹 코드")
    private String settingGroupCode;

    @Column(name = "SETTING_VALUE")
    @Comment("프로젝트 설정값")
    private String settingValue;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    /**
     * 프로젝트 설정 생성
     */
    @Builder
    public ProjectSetting(Project project, SettingCode settingCode, String environmentType, String settingGroupCode, String settingValue) {
        this.project = project;
        this.settingCode = settingCode;
        this.environmentType = environmentType;
        this.settingGroupCode = settingGroupCode;
        this.settingValue = settingValue;
    }

    /**
     * 프로젝트 설정 수정
     */
    public void update(Project project, SettingCode settingCode, String environmentType, String settingGroupCode, String settingValue) {
        this.project = project;
        this.settingCode = settingCode;
        this.environmentType = environmentType;
        this.settingGroupCode = settingGroupCode;
        this.settingValue = settingValue;
    }

    /**
     * 프로젝트 설정 사용 여부 변경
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
