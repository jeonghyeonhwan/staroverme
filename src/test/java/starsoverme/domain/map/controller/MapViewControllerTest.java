package starsoverme.domain.map.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import starsoverme.domain.auth.entity.AuthEntity;
import starsoverme.domain.auth.repository.AuthRepository;
import starsoverme.domain.map.service.MapService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

// 내 촬영 지도 화면 : 등급별 이동 검증
@ExtendWith(MockitoExtension.class)
class MapViewControllerTest {

    private static final Long USER_ID = 3L;

    @Mock
    AuthRepository authRepository;
    @InjectMocks
    MapService mapService;

    @ParameterizedTest
    @CsvSource({
            "FREE, redirect:/subscription",
            "PREMIUM, map/main",
            "ADMIN, map/main"
    })
    @DisplayName("내 촬영 지도 : 무료 회원은 구독 화면으로, 유료 회원과 관리자는 지도 화면으로 간다")
    void showMap(String role, String expected) {
        AuthEntity user = mock(AuthEntity.class);
        given(user.getRole()).willReturn(role);
        given(authRepository.findById(USER_ID)).willReturn(Optional.of(user));

        assertThat(new MapViewController(mapService).showMap(USER_ID)).isEqualTo(expected);
    }

    @Test
    @DisplayName("내 촬영 지도 : 비회원은 로그인 화면으로 간다")
    void showMap_guest() {
        assertThat(new MapViewController(mapService).showMap(null)).isEqualTo("redirect:/login?redirect=/map");
        verifyNoInteractions(authRepository);
    }

    @Test
    @DisplayName("다른 회원의 촬영 지도 : 무료 회원도 구독 화면으로 보내지 않는다")
    void showSharedMap() {
        assertThat(new MapViewController(mapService).showSharedMap(USER_ID, 5L)).isEqualTo("map/main");
        verifyNoInteractions(authRepository);
    }
}
