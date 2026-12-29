package starsoverme.config.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import starsoverme.domain.auth.repository.RefreshTokenRepository;
import starsoverme.domain.chat.controller.ChatViewController;
import starsoverme.domain.spot.controller.ObservationSpotController;
import starsoverme.domain.spot.controller.ObservationSpotViewController;
import starsoverme.domain.spot.service.ObservationSpotService;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// 비회원·일반 회원·관리자별 접근 검증
@WebMvcTest({ObservationSpotController.class, ObservationSpotViewController.class, ChatViewController.class})
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    JwtUtil jwtUtil;
    @MockitoBean
    RefreshTokenRepository refreshTokenRepository;
    @MockitoBean
    ObservationSpotService observationSpotService;

    @Test
    @DisplayName("비회원이 로그인이 필요한 화면을 열면 로그인으로 이동하고, 원래 주소를 넘긴다")
    void guestPage() throws Exception {
        mockMvc.perform(get("/chat-rooms?roomId=5").accept(MediaType.TEXT_HTML))
                .andExpect(redirectedUrl("/login?redirect=%2Fchat-rooms%3FroomId%3D5"));
    }

    @Test
    @DisplayName("비회원이 로그인이 필요한 API를 호출하면 401")
    void guestApi() throws Exception {
        mockMvc.perform(get("/api/observation-spots/favorites").accept(MediaType.TEXT_HTML))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("관측지 수집 : 일반 회원은 403, 수집하지 않는다")
    void collect_free() throws Exception {
        mockMvc.perform(post("/api/observation-spots/collect").with(loginAs("FREE")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(observationSpotService);
    }

    @Test
    @DisplayName("관측지 수집 : 관리자는 실행할 수 있다")
    void collect_admin() throws Exception {
        mockMvc.perform(post("/api/observation-spots/collect").with(loginAs("ADMIN")))
                .andExpect(status().isOk());
        verify(observationSpotService).collectObservationSpots();
    }

    @Test
    @DisplayName("없는 관측지 화면은 JSON 대신 안내 화면을 보여 준다")
    void spotNotFound() throws Exception {
        given(observationSpotService.getObservationSpot(999L))
                .willThrow(new BusinessException(ErrorCode.NOT_FOUND_SPOT));

        mockMvc.perform(get("/spots/999").accept(MediaType.TEXT_HTML))
                .andExpect(status().isNotFound())
                .andExpect(view().name("spot/error"));
    }

    private RequestPostProcessor loginAs(String role) {
        return authentication(new UsernamePasswordAuthenticationToken(
                3L, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }
}
