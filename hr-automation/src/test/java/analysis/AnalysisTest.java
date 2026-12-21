package analysis;

import com.hr.ai.domain.agentaccount.service.AgentTokenEncryptor;
import com.hr.ai.domain.analysis.service.AnalysisExecutorService;
import com.hr.automation.HrAutomationApplication;
import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.data.model.entity.user.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

@SpringBootTest(
        classes = HrAutomationApplication.class,
        properties = {
                "spring.config.import=optional:file:../.env[.properties]"
        }
)
@DisplayName("AI 문의 분석 서비스 테스트")
public class AnalysisTest {

    @Autowired
    private AnalysisExecutorService analysisExecutorService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private AgentTokenEncryptor agentTokenEncryptor;

    @BeforeEach
    void setUp() {
        // 실제 테스트에 사용할 사용자 정보 생성
        CustomUserDetails user = new CustomUserDetails(920934517316904656L, "lbm1212", "이병민", Role.USER);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getAuthorities()
                );

        authentication.setDetails(user);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("문의 최초 분석 실행 테스트")
    void analysisFirst() {
        analysisExecutorService.analyzeInquiry(127214340892606464L);
    }

    @Test
    void d() {
        String encrypt = agentTokenEncryptor.encrypt("eyJhbGciOiJSUzI1NiIsImtpZCI6Ilhha0F1eXk4MDdWOXZPdjJic0RBTG9pWC11VUw5a0RpZUFPVWtPWFhUUGsiLCJ0eXAiOiJKV1QifQ.eyJodHRwczovL2FwaS5vcGVuYWkuY29tL2F1dGgiOnsidXNlcl9pZCI6InVzZXItRkFZNWxtSHB3d3VDaTRxVnRlcTNWaDBZIiwicG9pZCI6Im9yZy1SRWZsMlEzS0VHaDZTWDVLVmtTb2gxMlIiLCJjaGF0Z3B0X2FjY291bnRfdXNlcl9pZCI6InVzZXItRkFZNWxtSHB3d3VDaTRxVnRlcTNWaDBZX182MWQ0YmE2Mi1kYmFiLTRkNzMtODI2MS1mMDFjYWU5YjEyZDMiLCJjaGF0Z3B0X2FjY291bnRfaWQiOiI2MWQ0YmE2Mi1kYmFiLTRkNzMtODI2MS1mMDFjYWU5YjEyZDMiLCJjaGF0Z3B0X3VzZXJfaWQiOiJ1c2VyLUZBWTVsbUhwd3d1Q2k0cVZ0ZXEzVmgwWSIsImNoYXRncHRfcGxhbl90eXBlIjoicGx1cyIsImNoYXRncHRfY29tcHV0ZV9yZXNpZGVuY3kiOiJub19jb25zdHJhaW50IiwiYW1yIjpbInVybjpvcGVuYWk6YW1yOmdvb2dsZSJdfSwiaHR0cHM6Ly9hcGkub3BlbmFpLmNvbS9wcm9maWxlIjp7ImVtYWlsIjoiZGxxdWRhbHN3a2RAZ21haWwuY29tIiwiZW1haWxfdmVyaWZpZWQiOnRydWUsIm5hbWUiOiJcdWM3NzRcdWJjZDFcdWJiZmMiLCJmYW1pbHlfbmFtZSI6Ilx1Yzc3NCIsImdpdmVuX25hbWUiOiJcdWJjZDFcdWJiZmMiLCJwaWN0dXJlIjoiaHR0cHM6Ly9saDMuZ29vZ2xldXNlcmNvbnRlbnQuY29tL2EvQUNnOG9jTGxNdEEtNnFpRzQ1dXNMZHBIZGdkMUpKaFBQVEJtZEdxM2J4bEx1SEhScVlYY3hLcz1zOTYtYyJ9LCJwd2RfYXV0aF90aW1lIjoxNzk3NDY3NjA2NTU2LCJzZXNzaW9uX2lkIjoiYXV0aHNlc3NfN1U0MGxqeHRFbWZVb0h1dEFjTWRqUkJ0IiwiaXNzIjoiaHR0cHM6Ly9hdXRoLm9wZW5haS5jb20iLCJzdWIiOiJnb29nbGUtb2F1dGgyfDExNTUyNDE3ODc5NTU1NjM4NDM5NyIsImF1ZCI6WyJodHRwczovL2FwaS5vcGVuYWkuY29tL3YxIl0sImNsaWVudF9pZCI6ImFwcF9FTW9hbUVFWjczZjBDa1hhWHA3aHJhbm4iLCJzY3AiOlsib3BlbmlkIiwicHJvZmlsZSIsImVtYWlsIiwib2ZmbGluZV9hY2Nlc3MiXSwiaWF0IjoxNzk3NDY3NjE1LCJleHAiOjE3OTgzMzE2MTUsImp0aSI6IjMyZTE0NjZlMzQ1MjRhZmY5MDJhNGVhYzk4NGVkNzU2IiwibmJmIjoxNzk3NDY3NjE1fQ.SLtvdkr52FUKF2Bp_TGs2rtASxxiRvTto7eCP6tOSrQ4hMzovdB-nHoGFAtI1ZcSqF3qmOWsG_2x2oXQ58oVvHlrsubLgcTbE4Ic6WzQS6oLjpkpdU93adLeJ5Gu0jhPCVGxQaM9VE9Wu0h7fml7tBo3LF_q90vIKrs6tpa_VsRF_AuZD33FBPMNZCB2cupq0sSiplk10TPKXMk63HtVGI3tQGHobS-M72n_Jy4sEd4oG8P0Kv09FN4Rf9LtzE7kQ5KA96cQJJcsFg3i2bvQ5NoFMHKE8VS9aHakxBwStitA9YGPdc6plE11sdVj7RIjk6eO2s360DHz6AI1G-6ZQA");
        System.out.println(encrypt);
    }
}