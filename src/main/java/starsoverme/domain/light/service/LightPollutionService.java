package starsoverme.domain.light.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import starsoverme.domain.light.client.LightPollutionClient;
import starsoverme.domain.light.dto.LightPollutionResponse;
import starsoverme.domain.light.entity.LightPollutionEntity;
import starsoverme.domain.light.point.LightMeasurementPoint;
import starsoverme.domain.light.repository.LightPollutionRepository;
import starsoverme.domain.region.entity.RegionEntity;
import starsoverme.domain.region.repository.RegionRepository;
import starsoverme.domain.region.util.KmaGridConverter;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LightPollutionService {

    private final LightPollutionClient lightPollutionClient;
    private final LightPollutionRepository lightPollutionRepository;
    private final RegionRepository regionRepository;

    // 도마다 5개 측정 지점의 빛공해 값을 조회해서 저장 (지점당 API 1회 호출)
    @Transactional
    public List<LightPollutionResponse> collectAll() {
        for (LightMeasurementPoint point : LightMeasurementPoint.values()) {
            BigDecimal lightValue = lightPollutionClient
                    .getPointValue(point.getLatitudeValue(), point.getLongitudeValue());

            RegionEntity region = findOrCreateRegion(point);

            lightPollutionRepository.findByRegionId(region.getRegionId())
                    .ifPresentOrElse(
                            light -> light.updateLightValue(region.getRegionName(), lightValue),
                            () -> lightPollutionRepository.save(LightPollutionEntity.builder()
                                    .regionId(region.getRegionId())
                                    .measurementPoint(region.getRegionName())
                                    .lightValue(lightValue)
                                    .build())
                    );

            log.info("[빛공해 수집] {} : {}", region.getRegionName(), lightValue);
        }

        return getAll();
    }

    // 측정 지점과 같은 이름의 지역이 없으면 새로 등록 (기상청 격자는 위경도로 계산)
    private RegionEntity findOrCreateRegion(LightMeasurementPoint point) {
        return regionRepository.findFirstByRegionName(point.getRegionName())
                .orElseGet(() -> {
                    int[] grid = KmaGridConverter.toGrid(
                            point.getLatitudeValue().doubleValue(),
                            point.getLongitudeValue().doubleValue());

                    return regionRepository.save(RegionEntity.builder()
                            .regionName(point.getRegionName())
                            .gridX(grid[0])
                            .gridY(grid[1])
                            .latitude(point.getLatitudeValue())
                            .longitude(point.getLongitudeValue())
                            .build());
                });
    }

    @Transactional(readOnly = true)
    public List<LightPollutionResponse> getAll() {
        return lightPollutionRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LightPollutionResponse getByRegion(Long regionId) {
        LightPollutionEntity light = lightPollutionRepository.findByRegionId(regionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_LIGHT_POLLUTION));

        return toResponse(light);
    }

    private LightPollutionResponse toResponse(LightPollutionEntity light) {
        return LightPollutionResponse.builder()
                .regionId(light.getRegionId())
                .measurementPoint(light.getMeasurementPoint())
                .lightValue(light.getLightValue())
                .build();
    }
}
