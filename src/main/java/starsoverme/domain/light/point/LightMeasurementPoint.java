package starsoverme.domain.light.point;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

// 빛공해 측정 지점 : 도마다 5곳 (좌표는 시청·군청·읍면사무소 부근)
@Getter
@RequiredArgsConstructor
public enum LightMeasurementPoint {

    // 경기
    GG_SUWON("경기 수원시", "37.2636", "127.0286"),
    GG_GAPYEONG("경기 가평군", "37.8315", "127.5105"),
    GG_YANGPYEONG("경기 양평군", "37.4917", "127.4875"),
    GG_POCHEON("경기 포천시", "37.8949", "127.2003"),
    GG_YEONCHEON("경기 연천군", "38.0966", "127.0748"),

    // 강원
    GW_CHUNCHEON("강원 춘천시", "37.8813", "127.7298"),
    GW_GANGNEUNG("강원 강릉시", "37.7519", "128.8761"),
    GW_WONJU("강원 원주시", "37.3422", "127.9202"),
    GW_YEONGWOL("강원 영월군", "37.1837", "128.4617"),
    GW_INJE("강원 인제군", "38.0697", "128.1707"),

    // 충북
    CB_CHEONGJU("충북 청주시", "36.6424", "127.4890"),
    CB_CHUNGJU("충북 충주시", "36.9910", "127.9259"),
    CB_JECHEON("충북 제천시", "37.1326", "128.1910"),
    CB_BOEUN("충북 보은군", "36.4895", "127.7295"),
    CB_DANYANG("충북 단양군", "36.9846", "128.3655"),

    // 충남
    CN_CHEONAN("충남 천안시", "36.8151", "127.1139"),
    CN_GONGJU("충남 공주시", "36.4465", "127.1190"),
    CN_BORYEONG("충남 보령시", "36.3333", "126.6127"),
    CN_SEOSAN("충남 서산시", "36.7848", "126.4503"),
    CN_TAEAN("충남 태안군", "36.7456", "126.2980"),

    // 전북
    JB_JEONJU("전북 전주시", "35.8242", "127.1480"),
    JB_GUNSAN("전북 군산시", "35.9676", "126.7366"),
    JB_NAMWON("전북 남원시", "35.4164", "127.3904"),
    JB_MUJU("전북 무주군", "36.0068", "127.6608"),
    JB_JINAN("전북 진안군", "35.7917", "127.4249"),

    // 전남
    JN_MOKPO("전남 목포시", "34.8118", "126.3922"),
    JN_YEOSU("전남 여수시", "34.7604", "127.6622"),
    JN_SUNCHEON("전남 순천시", "34.9506", "127.4872"),
    JN_BOSEONG("전남 보성군", "34.7714", "127.0800"),
    JN_HAENAM("전남 해남군", "34.5734", "126.5992"),

    // 경북
    GB_POHANG("경북 포항시", "36.0190", "129.3435"),
    GB_GYEONGJU("경북 경주시", "35.8562", "129.2247"),
    GB_ANDONG("경북 안동시", "36.5684", "128.7294"),
    GB_YEONGYANG("경북 영양군", "36.6667", "129.1124"),
    GB_ULLEUNG("경북 울릉군", "37.4844", "130.9057"),

    // 경남
    GN_CHANGWON("경남 창원시", "35.2280", "128.6811"),
    GN_JINJU("경남 진주시", "35.1800", "128.1076"),
    GN_TONGYEONG("경남 통영시", "34.8544", "128.4332"),
    GN_GEOCHANG("경남 거창군", "35.6867", "127.9095"),
    GN_NAMHAE("경남 남해군", "34.8377", "127.8924"),

    // 제주
    JJ_JEJU("제주 제주시", "33.4996", "126.5312"),
    JJ_SEOGWIPO("제주 서귀포시", "33.2541", "126.5600"),
    JJ_HALLIM("제주 한림읍", "33.4111", "126.2694"),
    JJ_SEONGSAN("제주 성산읍", "33.4370", "126.9173"),
    JJ_PYOSEON("제주 표선면", "33.3260", "126.8305");

    private final String regionName;
    private final String latitude;
    private final String longitude;

    public BigDecimal getLatitudeValue() {
        return new BigDecimal(latitude);
    }

    public BigDecimal getLongitudeValue() {
        return new BigDecimal(longitude);
    }
}
