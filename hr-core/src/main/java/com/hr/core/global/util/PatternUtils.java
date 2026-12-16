package com.hr.core.global.util;

import java.util.regex.Pattern;

/**
 * 외부 콘솔 출력에서 재사용하는 정규식을 모아 둔다.
 */
public final class PatternUtils {

    public static final Pattern ANSI_ESCAPE = Pattern.compile("\\u001B\\[[;\\d]*m");
    public static final Pattern CODEX_DEVICE_URL = Pattern.compile("https://[^\\s]+/codex/device");
    public static final Pattern CODEX_DEVICE_CODE = Pattern.compile("(?<![A-Z0-9])[A-Z0-9]{4}-[A-Z0-9]{5}(?![A-Z0-9])");

    private PatternUtils() {
    }
}
