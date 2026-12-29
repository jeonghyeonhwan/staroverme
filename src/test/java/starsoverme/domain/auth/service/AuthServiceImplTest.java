package starsoverme.domain.auth.service;
// 작성자 : 박도영, 작성일 : 2026-12-21

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import starsoverme.domain.auth.dto.AuthLoginRequest;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

// AuthServiceImpl 단위 테스트 : DB 없이 가짜(Mock) Repository 로 서비스 로직만 검증
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    AuthRepository authRepository;      // 가짜 Repository (실제 DB 에 가지 않음)

    @Mock
    PasswordEncoder passwordEncoder;    // 가짜 비밀번호 인코더

    @InjectMocks
    AuthServiceImpl authService;        // 위 가짜들을 생성자로 주입받은 진짜 서비스

    private static final String EMAIL = "star@test.com";
    private static final String RAW_PASSWORD = "star1234";
    private static final String ENCODED_PASSWORD = "encoded-star1234";

    // ===================== getNickname =====================

    @Test
    @DisplayName("getNickname : 존재하는 회원이면 닉네임을 반환한다")
    void getNickname_success() {
        // given
        AuthEntity user = mock(AuthEntity.class);
        given(user.getDisplayNickname()).willReturn("별보는사람");
        given(authRepository.findById(5L)).willReturn(Optional.of(user));

        // when
        String nickname = authService.getNickname(5L);

        // then
        assertThat(nickname).isEqualTo("별보는사람");
    }

    @Test
    @DisplayName("getNickname : 없는 회원이면 NOT_FOUND_USER 예외")
    void getNickname_notFound() {
        // given
        given(authRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> authService.getNickname(999L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND_USER);
    }

    // ===================== getNicknameMap =====================

    @Test
    @DisplayName("getNicknameMap : 찾은 회원만 {userId : 닉네임} 으로 담고, 없는 id 는 빠진다")
    void getNicknameMap_success() {
        // given
        AuthEntity user1 = mock(AuthEntity.class);
        given(user1.getUserId()).willReturn(5L);
        given(user1.getDisplayNickname()).willReturn("별보는사람");

        AuthEntity user2 = mock(AuthEntity.class);
        given(user2.getUserId()).willReturn(8L);
        given(user2.getDisplayNickname()).willReturn("달토끼");

        List<Long> userIdList = List.of(5L, 8L, 999L);   // 999 는 없는 회원
        given(authRepository.findAllById(userIdList)).willReturn(List.of(user1, user2));

        // when
        Map<Long, String> result = authService.getNicknameMap(userIdList);

        // then
        assertThat(result)
                .hasSize(2)
                .containsEntry(5L, "별보는사람")
                .containsEntry(8L, "달토끼")
                .doesNotContainKey(999L);
    }

    @Test
    @DisplayName("getNicknameMap : 빈 목록이면 DB 조회 없이 빈 Map 반환")
    void getNicknameMap_emptyList() {
        // when
        Map<Long, String> result = authService.getNicknameMap(List.of());

        // then
        assertThat(result).isEmpty();
        verify(authRepository, never()).findAllById(any());   // DB 에 가지 않았는지 확인
    }

    // ===================== validateUser =====================

    @Test
    @DisplayName("validateUser : 이메일·비밀번호가 맞고 ACTIVE 면 회원을 반환한다")
    void validateUser_success() {
        // given
        AuthEntity user = mockUser("ACTIVE");
        given(authRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));
        given(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).willReturn(true);

        // when
        AuthEntity result = authService.validateUser(new AuthLoginRequest(EMAIL, RAW_PASSWORD));

        // then
        assertThat(result).isSameAs(user);
    }

    @Test
    @DisplayName("validateUser : 없는 이메일이면 NOT_FOUND_USER 예외")
    void validateUser_notFound() {
        // given
        given(authRepository.findByEmail(EMAIL)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> authService.validateUser(new AuthLoginRequest(EMAIL, RAW_PASSWORD)))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND_USER);
    }

    @Test
    @DisplayName("validateUser : 비밀번호가 틀리면 BAD_PASSWORD 예외")
    void validateUser_badPassword() {
        // given
        AuthEntity user = mock(AuthEntity.class);
        given(user.getPassword()).willReturn(ENCODED_PASSWORD);
        given(authRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));
        given(passwordEncoder.matches("wrong1234", ENCODED_PASSWORD)).willReturn(false);

        // when & then
        assertThatThrownBy(() -> authService.validateUser(new AuthLoginRequest(EMAIL, "wrong1234")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BAD_PASSWORD);
    }

    @Test
    @DisplayName("validateUser : 탈퇴 회원이면 WITHDRAWN 예외")
    void validateUser_withdrawn() {
        assertStatusFails("WITHDRAWN", ErrorCode.WITHDRAWN);
    }

    @Test
    @DisplayName("validateUser : 정지 회원이면 SUSPENDED 예외")
    void validateUser_suspended() {
        assertStatusFails("SUSPENDED", ErrorCode.SUSPENDED);
    }

    @Test
    @DisplayName("validateUser : 정지 회원이면 예외 문구에 정지 사유가 담긴다")
    void validateUser_suspendReason() {
        // given
        AuthEntity user = mockUser("SUSPENDED");
        given(user.getSuspendReason()).willReturn("광고 게시글 반복 등록");
        given(authRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));
        given(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> authService.validateUser(new AuthLoginRequest(EMAIL, RAW_PASSWORD)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("광고 게시글 반복 등록");
    }

    @Test
    @DisplayName("validateUser : 탈퇴하며 이메일이 바뀐 회원도 원래 이메일·비밀번호면 WITHDRAWN 예외")
    void validateUser_withdrawnEmail() {
        // given
        AuthEntity user = AuthEntity.builder().email(EMAIL).password(ENCODED_PASSWORD).nickname("별지기").build();
        user.withdraw();
        given(authRepository.findByEmail(EMAIL)).willReturn(Optional.empty());
        given(authRepository.findByStatusAndEmailStartingWith("WITHDRAWN", EMAIL + "_")).willReturn(List.of(user));
        given(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> authService.validateUser(new AuthLoginRequest(EMAIL, RAW_PASSWORD)))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.WITHDRAWN);
    }

    @Test
    @DisplayName("validateUser : 알 수 없는 상태면 NOT_ACTIVE 예외")
    void validateUser_notActive() {
        assertStatusFails("UNKNOWN", ErrorCode.NOT_ACTIVE);
    }

    // ===================== 공통 준비 메서드 =====================

    // 비밀번호와 상태값만 정해 둔 가짜 회원
    private AuthEntity mockUser(String status) {
        AuthEntity user = mock(AuthEntity.class);
        given(user.getPassword()).willReturn(ENCODED_PASSWORD);
        given(user.getStatus()).willReturn(status);
        return user;
    }

    // 비밀번호는 맞지만 상태 때문에 실패하는 경우를 한 번에 검사
    private void assertStatusFails(String status, ErrorCode expected) {
        // given
        AuthEntity user = mockUser(status);
        given(authRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));
        given(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> authService.validateUser(new AuthLoginRequest(EMAIL, RAW_PASSWORD)))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(expected);
    }
}
