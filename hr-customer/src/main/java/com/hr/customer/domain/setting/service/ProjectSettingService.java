package com.hr.customer.domain.setting.service;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;
import com.hr.core.data.model.entity.project.ProjectSetting;
import com.hr.core.data.model.entity.project.SettingCode;
import com.hr.customer.data.repository.setting.ProjectSettingRepository;
import com.hr.customer.data.repository.setting.SettingCodeRepository;
import com.hr.customer.data.repository.project.ProjectRepository;
import com.hr.customer.domain.setting.dto.request.ProjectSettingRequest;
import com.hr.customer.domain.setting.dto.request.ProjectSettingUpdateRequest;
import com.hr.customer.domain.setting.dto.response.ProjectSettingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 프로젝트별 설정값 관리의 조회와 변경을 한 트랜잭션 경계에서 처리한다.
 */
@Service
@RequiredArgsConstructor
public class ProjectSettingService {

    private final ProjectSettingRepository projectSettingRepository;
    private final SettingCodeRepository settingCodeRepository;
    private final ProjectRepository projectRepository;
    private final SettingValueEncryptor settingValueEncryptor;

    /**
     * 검색 조건에 맞는 목록을 조회한다.
     */
    @Transactional(readOnly = true)
    public List<ProjectSettingResponse> projectSettings(Long projectId, String environmentType, String settingGroupCode, Boolean useYn) {
        // 검색 결과를 변환할 때 암호화 항목의 설정값을 마스킹한다.
        return projectSettingRepository.search(projectId, environmentType, settingGroupCode, useYn).stream().map(this::maskedResponse).toList();
    }

    /**
     * 식별자로 상세 정보를 조회한다.
     */
    @Transactional(readOnly = true)
    public ProjectSettingResponse projectSetting(Long id, Long projectId) {
        // 없는 설정값의 상세 조회는 404로 처리한다.
        ProjectSetting projectSetting = projectSettingRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 상위 리소스에 속한 행만 반환한다.
        if (!projectSetting.getProjectId().equals(projectId)) {
            throw new BusinessException(ResponseCode.DATA_NOT_FOUND);
        }

        // 응답에는 암호화된 실제 값을 노출하지 않는다.
        return maskedResponse(projectSetting);
    }

    /**
     * 새 정보를 등록한다.
     */
    @Transactional
    public void register(Long projectId, ProjectSettingRequest request) {
        // 활성 프로젝트와 설정 항목을 확인하고 중복 조합을 막는다.
        validateProject(projectId);

        // 사용 중인 설정 항목만 프로젝트에 연결한다.
        SettingCode code = code(request.getSettingCodeId());

        // 같은 환경·그룹·항목 조합을 중복 등록하지 않는다.
        validateSelection(projectId, request.getEnvironmentType(), request.getSettingGroupCode(),
                request.getSettingCodeId(), null);

        // 비밀값은 Entity에 넣기 전에 암호화한다.
        String value = value(code, request.getSettingValue());

        // 검증된 프로젝트 설정만 새 Entity로 만든다.
        ProjectSetting projectSetting = ProjectSetting.builder()
                .projectId(projectId)
                .settingCodeId(request.getSettingCodeId())
                .environmentType(request.getEnvironmentType())
                .settingGroupCode(request.getSettingGroupCode())
                .settingValue(value)
                .build();

        // 검증을 마친 새 행을 저장한다.
        projectSettingRepository.save(projectSetting);
    }

    /**
     * 기존 정보를 수정한다.
     */
    @Transactional
    public void update(Long id, Long projectId, ProjectSettingUpdateRequest request) {
        // 없는 설정값의 수정 요청은 거부한다.
        ProjectSetting projectSetting = projectSettingRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // URL의 프로젝트에 속하지 않는 설정값은 변경하지 않는다.
        if (!projectSetting.getProjectId().equals(projectId)) {
            throw new BusinessException(ResponseCode.DATA_NOT_FOUND);
        }

        // 수정 후 연결할 설정 항목도 사용 가능해야 한다.
        SettingCode code = code(request.getSettingCodeId());

        // 현재 행을 제외하고 환경·그룹·항목 중복을 확인한다.
        validateSelection(projectId, request.getEnvironmentType(), request.getSettingGroupCode(),
                request.getSettingCodeId(), projectSetting);

        // 비밀값 입력을 생략하면 기존 암호문을 유지한다.
        String value = code.isEncryptYn() && request.getSettingValue() == null
                ? projectSetting.getSettingValue() : value(code, request.getSettingValue());

        // 소속 프로젝트는 유지하고 검증된 설정 내용만 갱신한다.
        projectSetting.update(projectSetting.getProjectId(), request.getSettingCodeId(), request.getEnvironmentType(),
                request.getSettingGroupCode(), value);
    }

    /**
     * 사용 여부를 변경한다.
     */
    @Transactional
    public void use(Long id, Long projectId, boolean useYn) {
        // 없는 설정값의 사용 상태는 변경할 수 없다.
        ProjectSetting projectSetting = projectSettingRepository.findById(id).orElseThrow(() -> new BusinessException(ResponseCode.DATA_NOT_FOUND));

        // 다른 프로젝트의 설정값을 URL만 바꿔 수정하지 못하게 한다.
        if (!projectSetting.getProjectId().equals(projectId)) {
            throw new BusinessException(ResponseCode.DATA_NOT_FOUND);
        }

        // 물리 삭제 대신 사용 상태를 변경한다.
        projectSetting.changeUse(useYn);
    }

    /**
     * 설정을 저장할 수 있는 프로젝트인지 확인한다.
     */
    private void validateProject(Long projectId) {
        // 중지된 프로젝트에는 설정을 추가하지 않는다.
        if (projectRepository.findById(projectId).filter(project -> project.isUseYn()).isEmpty()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "사용 가능한 프로젝트 없음");
        }
    }

    /**
     * 사용 가능한 설정 항목만 연결한다.
     */
    private SettingCode code(Long settingCodeId) {
        // 비활성 항목이나 없는 항목은 설정 대상으로 사용하지 않는다.
        return settingCodeRepository.findById(settingCodeId).filter(SettingCode::isUseYn)
                .orElseThrow(() -> new BusinessException(ResponseCode.BAD_REQUEST, "사용 가능한 설정 항목 없음"));
    }

    /**
     * 환경과 설정 그룹·항목 조합의 중복을 검사한다.
     */
    private void validateSelection(Long projectId, String environment, String group, Long codeId,
                                   ProjectSetting current) {
        // 저장 가능한 환경값을 제한해 환경별 설정을 구분한다.
        if (!"COMMON".equals(environment) && !"DEV".equals(environment) && !"PROD".equals(environment)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "지원하지 않는 환경 유형");
        }

        // 현재 행의 조합이 그대로인 수정은 중복이 아니다.
        if (current != null && current.getEnvironmentType().equals(environment)
                && current.getSettingGroupCode().equals(group) && current.getSettingCodeId().equals(codeId)) {
            return;
        }

        // 같은 프로젝트에서 환경·그룹·항목 조합을 중복 저장하지 않는다.
        if (projectSettingRepository.existsByProjectIdAndEnvironmentTypeAndSettingGroupCodeAndSettingCodeId(
                projectId, environment, group, codeId)) {
            throw new BusinessException(ResponseCode.CONFLICT, "중복 프로젝트 설정");
        }
    }

    /**
     * 필수값을 확인하고 비밀값만 암호화한다.
     */
    private String value(SettingCode code, String input) {
        // 값이 생략되면 설정 항목에 정의한 기본값을 사용한다.
        String effective = input == null ? code.getDefaultValue() : input;

        // 필수 항목의 빈 값은 저장하지 않는다.
        if (code.isRequiredYn() && (effective == null || effective.isBlank())) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "필수 설정값 누락");
        }

        // 암호화 항목만 저장 전에 암호문으로 바꾼다.
        if (effective != null && code.isEncryptYn()) {
            return settingValueEncryptor.encrypt(effective);
        }

        return effective;
    }

    /**
     * 항목의 암호화 여부를 확인해 응답의 비밀값을 마스킹한다.
     */
    private ProjectSettingResponse maskedResponse(ProjectSetting projectSetting) {
        // 암호화 여부에 따라 DTO가 실제 값 또는 마스킹 값을 선택한다.
        return ProjectSettingResponse.from(projectSetting, settingCodeRepository.findById(projectSetting.getSettingCodeId())
                .map(SettingCode::isEncryptYn).orElse(false));
    }
}
