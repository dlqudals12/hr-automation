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
 * 프로젝트별 설정값 관리 Entity.
 */
@Entity
@Table(name = "PROJECT_SETTING")
@Comment("프로젝트별 설정값 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProjectSetting extends GeneratedIdEntity {

    @Column(name = "PROJECT_ID", nullable = false)
    @Comment("프로젝트 ID")
    private Long projectId;

    @Column(name = "SETTING_CODE_ID", nullable = false)
    @Comment("설정 코드 ID")
    private Long settingCodeId;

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
    private boolean useYn = true;

    @Builder
    public ProjectSetting(Long projectId, Long settingCodeId, String environmentType, String settingGroupCode, String settingValue) {
        this.projectId = projectId;
        this.settingCodeId = settingCodeId;
        this.environmentType = environmentType;
        this.settingGroupCode = settingGroupCode;
        this.settingValue = settingValue;
    }

    /**
     * 프로젝트별 설정값 관리의 수정 가능한 정보를 변경한다.
     */
    public void update(Long projectId, Long settingCodeId, String environmentType, String settingGroupCode, String settingValue) {
        this.projectId = projectId;
        this.settingCodeId = settingCodeId;
        this.environmentType = environmentType;
        this.settingGroupCode = settingGroupCode;
        this.settingValue = settingValue;
    }

    /**
     * 사용 여부를 변경한다.
     */
    public void changeUse(boolean useYn) {
        this.useYn = useYn;
    }
}
