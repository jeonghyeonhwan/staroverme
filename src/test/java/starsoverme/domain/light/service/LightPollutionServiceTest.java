package starsoverme.domain.light.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import starsoverme.domain.light.client.LightPollutionClient;
import starsoverme.domain.light.entity.LightPollutionEntity;
import starsoverme.domain.light.point.LightMeasurementPoint;
import starsoverme.domain.light.repository.LightPollutionRepository;
import starsoverme.domain.region.entity.RegionEntity;
import starsoverme.domain.region.repository.RegionRepository;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class LightPollutionServiceTest {

    private static final Long REGION_ID = 1L;
    private static final BigDecimal NEW_VALUE = new BigDecimal("12.345");

    @Mock
    LightPollutionClient lightPollutionClient;
    @Mock
    LightPollutionRepository lightPollutionRepository;
    @Mock
    RegionRepository regionRepository;
    @Mock
    PlatformTransactionManager transactionManager;
    @Spy
    TransactionTemplate transactionTemplate = new TransactionTemplate();
    @InjectMocks
    LightPollutionService lightPollutionService;

    @BeforeEach
    void setUp() {
        transactionTemplate.setTransactionManager(transactionManager);
    }

    @Test
    @DisplayName("수집 : 이미 저장된 지역은 새로 저장하지 않고 값만 갱신한다")
    void collectAll_update() {
        // given
        RegionEntity region = mock(RegionEntity.class);
        given(region.getRegionId()).willReturn(REGION_ID);
        given(region.getRegionName()).willReturn("강원 춘천시");
        LightPollutionEntity light = LightPollutionEntity.builder()
                .regionId(REGION_ID)
                .measurementPoint("강원 춘천시")
                .lightValue(new BigDecimal("66.272"))
                .build();
        given(lightPollutionClient.getPointValue(any(), any())).willReturn(NEW_VALUE);
        given(regionRepository.findFirstByRegionName(any())).willReturn(Optional.of(region));
        given(lightPollutionRepository.findByRegionId(REGION_ID)).willReturn(Optional.of(light));

        // when
        lightPollutionService.collectAll();

        // then
        assertThat(light.getLightValue()).isEqualByComparingTo(NEW_VALUE);
        verify(regionRepository, never()).save(any());
        verify(lightPollutionRepository, never()).save(any());
    }

    @Test
    @DisplayName("수집 : 처음 수집하는 지역은 지역과 빛공해 값을 새로 저장한다")
    void collectAll_create() {
        // given
        int pointCount = LightMeasurementPoint.values().length;
        given(lightPollutionClient.getPointValue(any(), any())).willReturn(NEW_VALUE);
        given(regionRepository.findFirstByRegionName(any())).willReturn(Optional.empty());
        given(regionRepository.save(any())).willAnswer(call -> call.getArgument(0));

        // when
        lightPollutionService.collectAll();

        // then
        verify(regionRepository, times(pointCount)).save(any());
        verify(lightPollutionRepository, times(pointCount)).save(any());
    }

    @Test
    @DisplayName("수집 : 모든 지점의 API 호출이 끝난 뒤에 트랜잭션을 시작한다")
    void collectAll_transactionAfterApi() {
        // given
        given(lightPollutionClient.getPointValue(any(), any())).willReturn(NEW_VALUE);
        given(regionRepository.findFirstByRegionName(any())).willReturn(Optional.empty());
        given(regionRepository.save(any())).willAnswer(call -> call.getArgument(0));

        // when
        lightPollutionService.collectAll();

        // then
        InOrder order = inOrder(lightPollutionClient, transactionManager, regionRepository);
        order.verify(lightPollutionClient, times(LightMeasurementPoint.values().length)).getPointValue(any(), any());
        order.verify(transactionManager).getTransaction(any());
        order.verify(regionRepository, atLeastOnce()).save(any());
        order.verify(transactionManager).commit(any());
    }

    @Test
    @DisplayName("수집 : API 호출이 실패하면 트랜잭션을 시작하지 않고 저장하지 않는다")
    void collectAll_apiFail() {
        // given
        given(lightPollutionClient.getPointValue(any(), any()))
                .willReturn(NEW_VALUE)
                .willThrow(new BusinessException(ErrorCode.LIGHT_POLLUTION_API_ERROR));

        // when & then
        assertThatThrownBy(() -> lightPollutionService.collectAll())
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.LIGHT_POLLUTION_API_ERROR);
        verifyNoInteractions(transactionManager, regionRepository, lightPollutionRepository);
    }
}
