package com.hr.customer.domain.setting.service;

import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.exception.DuplicatedException;
import com.hr.core.data.model.entity.project.SettingCode;
import com.hr.core.data.repository.setting.SettingCodeRepository;
import com.hr.core.data.repository.setting.ProjectSettingRepository;
import com.hr.customer.domain.setting.dto.request.SettingCodeRequest;
import com.hr.customer.domain.setting.dto.request.SettingCodeUpdateRequest;
import com.hr.customer.domain.setting.dto.response.SettingCodeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 프로젝트 설정 항목 정의의 조회와 변경을 한 트랜잭션 경계에서 처리한다.
 */
@Service
@RequiredArgsConstructor
public class SettingCodeService {

    private final SettingCodeRepository settingCodeRepository;
    private final ProjectSettingRepository projectSettingRepository;

    /**
     * 설정 코드 목록 조회
     */
    @Transactional(readOnly = true)
    public List<SettingCodeResponse> settingCodes(String settingType, String settingCode, String settingName, Boolean useYn) {
        // 검색 조건에 맞는 설정 항목만 화면용 필드로 반환한다.
        return settingCodeRepository.search(settingType, settingCode, settingName, useYn).stream().map(SettingCodeResponse::from).toList();
    }

    /**
     * 설정 코드 조회
     */
    @Transactional(readOnly = true)
    public SettingCodeResponse settingCode(Long id) {
        // 없는 설정 항목의 상세 조회는 404로 처리한다.
        SettingCode settingCode = settingCodeRepository.findById(id).orElseThrow(DataNotFoundException::new);

        return SettingCodeResponse.from(settingCode);
    }

    /**
     * 설정 코드 등록
     */
    @Transactional
    public void register(SettingCodeRequest request) {
        // 코드 조합의 중복과 비밀 기본값의 평문 저장을 막는다.
        validateCode(request.getSettingType(), request.getSettingCode(), null);

        // 암호화 항목의 기본값은 평문으로 저장하지 않는다.
        validateSecretDefault(request.isEncryptYn(), request.getDefaultValue());

        // 검증된 정의만 설정 항목 Entity로 만든다.
        SettingCode settingCode = SettingCode.builder()
                .settingType(request.getSettingType())
                .settingCode(request.getSettingCode())
                .settingName(request.getSettingName())
                .valueType(request.getValueType())
                .defaultValue(request.getDefaultValue())
                .requiredYn(request.isRequiredYn())
                .encryptYn(request.isEncryptYn())
                .description(request.getDescription())
                .sortOrder(request.getSortOrder())
                .build();

        // 검증을 마친 새 행을 저장한다.
        settingCodeRepository.save(settingCode);
    }

    /**
     * 설정 코드 수정
     */
    @Transactional
    public void update(Long id, SettingCodeUpdateRequest request) {
        // 없는 설정 항목은 수정하지 않는다.
        SettingCode settingCode = settingCodeRepository.findById(id).orElseThrow(DataNotFoundException::new);

        // 변경된 유형·코드와 비밀 기본값을 저장 전에 검사한다.
        validateCode(request.getSettingType(), request.getSettingCode(), settingCode);
        validateSecretDefault(request.isEncryptYn(), request.getDefaultValue());

        // 기존 설정값이 있으면 암호화 여부를 바꿀 수 없다.
        if (settingCode.getEncryptYn() != request.isEncryptYn() && projectSettingRepository.existsBySettingCode_Id(id)) {
            throw new ConflictException("설정값이 존재해 암호화 여부를 변경할 수 없음");
        }

        // 검증된 설정 항목 정의를 갱신한다.
        settingCode.update(request.getSettingType(), request.getSettingCode(), request.getSettingName(), request.getValueType(), request.getDefaultValue(), request.isRequiredYn(), request.isEncryptYn(), request.getDescription(), request.getSortOrder());
    }

    /**
     * 설정 코드 사용 여부 변경
     */
    @Transactional
    public void use(Long id, boolean useYn) {
        // 없는 설정 항목의 사용 상태는 변경할 수 없다.
        SettingCode settingCode = settingCodeRepository.findById(id).orElseThrow(DataNotFoundException::new);

        // 물리 삭제 대신 사용 상태를 변경한다.
        settingCode.changeUse(useYn);
    }

    /**
     * 설정 코드 코드 중복 검증
     */
    private void validateCode(String type, String code, SettingCode current) {
        // 현재 항목의 유형·코드를 유지하는 수정은 중복이 아니다.
        if (current != null && type.equals(current.getSettingType()) && code.equals(current.getSettingCode())) {
            return;
        }

        // 다른 항목에서 이미 사용하는 유형·코드 조합은 저장하지 않는다.
        if (settingCodeRepository.existsBySettingTypeAndSettingCode(type, code)) {
            throw new DuplicatedException("중복 설정 코드");
        }
    }

    /**
     * 암호화 기본값 검증
     */
    private void validateSecretDefault(boolean encryptYn, String defaultValue) {
        // 비밀 기본값이 설정 파일과 응답에 평문으로 노출되지 않게 한다.
        if (encryptYn && defaultValue != null && !defaultValue.isBlank()) {
            throw new BadRequestException("암호화 항목의 기본값은 설정할 수 없음");
        }
    }

}
