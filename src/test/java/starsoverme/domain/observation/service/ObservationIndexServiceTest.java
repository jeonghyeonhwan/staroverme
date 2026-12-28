package starsoverme.domain.observation.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import starsoverme.domain.light.entity.LightPollutionEntity;
import starsoverme.domain.light.repository.LightPollutionRepository;
import starsoverme.domain.observation.dto.ObservationIndexResponse;
import starsoverme.domain.observation.entity.ObservationIndexEntity;
import starsoverme.domain.observation.repository.ObservationIndexRepository;
import starsoverme.domain.weather.entity.WeatherInfoEntity;
import starsoverme.domain.weather.repository.WeatherInfoRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ObservationIndexServiceTest {

    private static final Long REGION_ID = 1L;
    private static final LocalDateTime TARGET_AT = LocalDateTime.of(2026, 12, 28, 21, 0);

    @Mock
    WeatherInfoRepository weatherInfoRepository;
    @Mock
    LightPollutionRepository lightPollutionRepository;
    @Mock
    ObservationIndexRepository observationIndexRepository;
    @Mock
    SpotAlarmService spotAlarmService;
    @Captor
    ArgumentCaptor<List<ObservationIndexEntity>> captor;
    @InjectMocks
    ObservationIndexService observationIndexService;

    private void givenLight() {
        given(lightPollutionRepository.findAll()).willReturn(List.of(LightPollutionEntity.builder()
                .regionId(REGION_ID)
                .lightValue(BigDecimal.ZERO)
                .build()));
    }

    @Test
    @DisplayName("저장 : 관측지수가 없는 시각이면 새로 저장한다")
    void calculateAll_create() {
        givenLight();
        given(observationIndexRepository.findAllByTargetAtGreaterThanEqual(any())).willReturn(List.of());
        given(weatherInfoRepository.findAllByTargetAtGreaterThanEqual(any()))
                .willReturn(List.of(clearWeather(REGION_ID)));

        observationIndexService.calculateAll();

        verify(observationIndexRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).singleElement().satisfies(index -> {
            assertThat(index.getRegionId()).isEqualTo(REGION_ID);
            assertThat(index.getTargetAt()).isEqualTo(TARGET_AT);
            assertThat(index.getScore()).isEqualTo(100);
        });
    }

    @Test
    @DisplayName("저장 : 이미 있는 시각이면 새로 저장하지 않고 점수만 갱신한다")
    void calculateAll_update() {
        givenLight();
        ObservationIndexEntity index = ObservationIndexEntity.builder()
                .regionId(REGION_ID)
                .targetAt(TARGET_AT)
                .score(30)
                .build();
        given(observationIndexRepository.findAllByTargetAtGreaterThanEqual(any())).willReturn(List.of(index));
        given(weatherInfoRepository.findAllByTargetAtGreaterThanEqual(any()))
                .willReturn(List.of(clearWeather(REGION_ID)));

        observationIndexService.calculateAll();

        assertThat(index.getScore()).isEqualTo(100);
        // 갱신된 점수도 알림 확인 대상
        verify(spotAlarmService).sendCurrentAlarm(eq(List.of(index)), any());
        verify(observationIndexRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).isEmpty();
    }

    @Test
    @DisplayName("저장 : 광공해 값이 없는 지역은 저장하지 않는다")
    void calculateAll_withoutLight() {
        givenLight();
        given(observationIndexRepository.findAllByTargetAtGreaterThanEqual(any())).willReturn(List.of());
        given(weatherInfoRepository.findAllByTargetAtGreaterThanEqual(any()))
                .willReturn(List.of(clearWeather(2L)));

        observationIndexService.calculateAll();

        verify(observationIndexRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).isEmpty();
    }

    @Test
    @DisplayName("조회 : 지역의 현재 관측지수를 돌려준다")
    void getCurrentIndex() {
        given(observationIndexRepository
                .findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(eq(REGION_ID), any()))
                .willReturn(Optional.of(ObservationIndexEntity.builder()
                        .regionId(REGION_ID)
                        .targetAt(TARGET_AT)
                        .score(59)
                        .build()));

        ObservationIndexResponse response = observationIndexService.getCurrentIndex(REGION_ID);

        assertThat(response.getTargetAt()).isEqualTo(TARGET_AT);
        assertThat(response.getScore()).isEqualTo(59);
    }

    @Test
    @DisplayName("조회 : 저장된 관측지수가 없으면 NOT_FOUND_OBSERVATION_INDEX 예외")
    void getCurrentIndex_notFound() {
        given(observationIndexRepository
                .findFirstByRegionIdAndTargetAtGreaterThanEqualOrderByTargetAtAsc(eq(REGION_ID), any()))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> observationIndexService.getCurrentIndex(REGION_ID))
                .isInstanceOf(BusinessException.class)
                .hasMessage(ErrorCode.NOT_FOUND_OBSERVATION_INDEX.getMessage());
    }

    private WeatherInfoEntity clearWeather(Long regionId) {
        WeatherInfoEntity weather = WeatherInfoEntity.builder()
                .regionId(regionId)
                .targetAt(TARGET_AT)
                .build();
        weather.updateCloudCover(0);
        weather.updateForecast("POP", "0");
        return weather;
    }
}
