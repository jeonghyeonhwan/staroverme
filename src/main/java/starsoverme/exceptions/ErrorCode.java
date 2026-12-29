package starsoverme.exceptions;
// 작성자 : 박도영, 작성일 : 2026-12-20

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // 회원 : 1000 ~ 1999
    INVALID_INPUT(HttpStatus.BAD_REQUEST, 1000, "입력값이 올바르지 않습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, 1001, "이미 가입된 이메일입니다."),
    DUPLICATE_NICKNAME(HttpStatus.CONFLICT, 1002, "이미 사용 중인 닉네임입니다."),
    DATA_CONFLICT(HttpStatus.CONFLICT, 1003, "이미 처리되었거나 저장할 수 없는 요청입니다. 새로고침한 뒤 다시 시도해 주세요."),
    NOT_FOUND_USER(HttpStatus.NOT_FOUND, 1010, "존재하지 않는 회원입니다."),
    BAD_PASSWORD(HttpStatus.BAD_REQUEST, 1011, "비밀번호가 틀립니다."),
    WITHDRAWN(HttpStatus.FORBIDDEN, 1012, "회원은 탈퇴 상태입니다."),
    SUSPENDED(HttpStatus.FORBIDDEN, 1013, "회원은 정지 상태입니다."),
    NOT_ACTIVE(HttpStatus.FORBIDDEN, 1014, "회원의 상태가 비정상입니다."),
    ACTIVE_SUBSCRIPTION(HttpStatus.CONFLICT, 1015, "구독 중에는 탈퇴할 수 없습니다. 먼저 구독을 해지해 주세요."),
    BAD_TARGET(HttpStatus.BAD_REQUEST, 1016, "관리자는 처리할 수 없습니다."),
    ALREADY_SUSPENDED(HttpStatus.BAD_REQUEST, 1017, "이미 정지된 회원입니다."),
    NOT_SUSPEND_STATUS(HttpStatus.BAD_REQUEST, 1018, "이미 정지되지 않은 회원을 해제하려 하고있습니다."),
    EMAIL_NOT_VERIFIED(HttpStatus.BAD_REQUEST, 1020, "이메일 인증을 완료해 주세요."),
    INVALID_VERIFICATION_CODE(HttpStatus.BAD_REQUEST, 1021, "인증 코드가 일치하지 않습니다."),
    EXPIRED_VERIFICATION_CODE(HttpStatus.BAD_REQUEST, 1022, "인증 코드가 만료되었습니다. 재전송해 주세요."),
    VERIFICATION_FAIL_LIMIT(HttpStatus.TOO_MANY_REQUESTS, 1023, "인증 코드를 여러 번 틀렸습니다. 재전송해 주세요."),
    VERIFICATION_RESEND_LIMIT(HttpStatus.TOO_MANY_REQUESTS, 1024, "인증 메일은 1분에 한 번만 보낼 수 있습니다."),
    VERIFICATION_MAIL_FAILED(HttpStatus.BAD_GATEWAY, 1025, "인증 메일을 보내지 못했습니다. 잠시 후 다시 시도해 주세요."),

    // 인증 및 인가 : 1100 ~ 1199
    LOGIN_REQUIRED(HttpStatus.UNAUTHORIZED, 1100, "로그인이 필요합니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, 1101, "유효하지 않은 토큰입니다."),
    NOT_FOUND_TOKEN(HttpStatus.NOT_FOUND, 1102, "DB에 존재하지 않은 리프레시 토큰입니다."),

    // 게시글 : 1200 ~ 1299
    NOT_FOUND_POST(HttpStatus.NOT_FOUND, 1200, "존재하지 않거나 삭제된 게시글입니다."),
    NOT_POST_OWNER(HttpStatus.FORBIDDEN, 1201, "작성자만 수정·삭제할 수 있습니다."),
    REQUIRED_REPRESENTATIVE_PHOTO(HttpStatus.BAD_REQUEST, 1202, "대표 사진을 올려 주세요."),
    EMPTY_PHOTO(HttpStatus.BAD_REQUEST, 1203, "사진 파일이 비어 있습니다."),
    INVALID_PHOTO_EXTENSION(HttpStatus.BAD_REQUEST, 1204, "jpg, jpeg, png, webp 사진만 올릴 수 있습니다."),
    FAILED_PHOTO_UPLOAD(HttpStatus.INTERNAL_SERVER_ERROR, 1205, "사진 저장에 실패했습니다."),
    DUPLICATE_REPORT(HttpStatus.CONFLICT, 1206, "이미 신고한 게시글입니다."),
    FOLLOWER_ONLY_POST(HttpStatus.FORBIDDEN, 1207, "팔로워만 볼 수 있는 게시글입니다."),

    NULL_POST_ID(HttpStatus.NOT_FOUND, 1210, "id 가 null 입니다."),
    NOT_FOUND_REPORT(HttpStatus.NOT_FOUND,1211,"존재하지 않는 신고입니다."),
    BAD_POST(HttpStatus.BAD_REQUEST, 1212, "신고 요청된 내용과 삭제하려는 내용이 맞지않습니다."),
    BAD_REPORT_STATUS(HttpStatus.BAD_REQUEST, 1213, "아직 확인되지 않은 신고이거나, 이미 처리된 신고입니다."),

    // 댓글 : 1300 ~ 1399
    NOT_FOUND_COMMENT(HttpStatus.NOT_FOUND, 1300, "존재하지 않는 댓글입니다."),
    FORBIDDEN_COMMENT(HttpStatus.FORBIDDEN, 1301, "댓글 권한이 없습니다."),

    // 좋아요 : 1400 ~ 1499
    DUPLICATE_LIKE(HttpStatus.CONFLICT, 1400, "이미 좋아요를 누른 게시글입니다."),
    NOT_FOUND_LIKE(HttpStatus.NOT_FOUND, 1401, "좋아요를 누르지 않은 게시글입니다."),

    // 팔로우 : 1500 ~ 1599
    SELF_FOLLOW(HttpStatus.BAD_REQUEST, 1500, "자기 자신은 팔로우할 수 없습니다."),
    DUPLICATE_FOLLOW(HttpStatus.CONFLICT, 1501, "이미 팔로우한 회원입니다."),

    // 결제 : 1600 ~ 1699
    DUPLICATE_SUBSCRIPTION(HttpStatus.CONFLICT, 1600, "이미 구독 중입니다."),
    CUSTOMER_KEY_MISMATCH(HttpStatus.BAD_REQUEST, 1601, "고객 정보가 일치하지 않습니다."),
    PAYMENT_FAILED(HttpStatus.BAD_REQUEST, 1602, "결제에 실패했습니다. 카드 상태를 확인해 주세요."),
    PAYMENT_RESULT_UNKNOWN(HttpStatus.BAD_GATEWAY, 1603,
            "결제 결과를 확인하지 못했습니다. 다시 결제하지 말고 20분쯤 뒤에 결제 내역을 확인해 주세요."),
    PAYMENT_CHECKING(HttpStatus.CONFLICT, 1608, "이전 결제를 확인하고 있습니다. 20분쯤 뒤에 다시 확인해 주세요."),
    BILLING_KEY_ISSUE_FAILED(HttpStatus.BAD_GATEWAY, 1604, "카드 등록에 실패했습니다. 다시 시도해 주세요."),
    SUBSCRIPTION_NOT_FOUND(HttpStatus.NOT_FOUND, 1605, "이용 중인 구독이 없습니다."),
    ALREADY_CANCELED_SUBSCRIPTION(HttpStatus.CONFLICT, 1606, "이미 해지한 구독입니다."),
    NOT_CANCELED_SUBSCRIPTION(HttpStatus.CONFLICT, 1607, "해지한 구독이 아닙니다."),

    // 지도 : 1700 ~ 1799
    LIGHT_POLLUTION_API_ERROR(HttpStatus.BAD_GATEWAY, 1700, "빛공해 정보를 가져오지 못했습니다."),
    NOT_FOUND_LIGHT_POLLUTION(HttpStatus.NOT_FOUND, 1701, "해당 지역의 빛공해 정보가 없습니다."),
    NOT_FOUND_SPOT(HttpStatus.NOT_FOUND, 1702, "존재하지 않는 관측 명소입니다."),
    FORBIDDEN_SPOT(HttpStatus.FORBIDDEN, 1703, "유료 회원만 관심 관측지를 등록할 수 있습니다."),
    MAP_SUBSCRIPTION_REQUIRED(HttpStatus.FORBIDDEN, 1704, "내 촬영 지도는 구독 후 이용할 수 있습니다."),
    MAP_ACCESS_DENIED(HttpStatus.FORBIDDEN, 1705, "이 촬영 지도를 열람할 권한이 없습니다."),
    INVALID_MAP_VISIBILITY(HttpStatus.BAD_REQUEST, 1706, "지도 공개 범위 또는 사진 표시 설정이 올바르지 않습니다."),
    NOT_FOUND_MAP_PHOTO(HttpStatus.NOT_FOUND, 1707, "내 지도에서 해당 사진을 찾을 수 없습니다."),
    NOT_FOUND_PERSONAL_MAP(HttpStatus.NOT_FOUND, 1708, "이용할 수 있는 촬영 지도가 없습니다."),
    MAP_CONFIG_MISSING(HttpStatus.INTERNAL_SERVER_ERROR, 1709, "지도 설정을 불러올 수 없습니다."),
    INVALID_MAP_PARAMETER(HttpStatus.BAD_REQUEST, 1710, "지도 요청 번호가 올바르지 않습니다."),
    MAP_DATA_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, 1711, "지도 데이터를 처리하지 못했습니다. " +
            "잠시 후 다시 시도해 주세요."),

    // 알림 : 1800 ~ 1899
    NOT_FOUND_NOTIFICATION(HttpStatus.NOT_FOUND, 1800, "알림을 찾을 수 없습니다"),

    // 날씨 : 1900~ 1999
    WEATHER_API_ERROR(HttpStatus.BAD_GATEWAY, 1900, "날씨 정보를 가져오지 못했습니다."),
    NOT_FOUND_WEATHER(HttpStatus.NOT_FOUND, 1901, "해당 지역의 날씨 정보가 없습니다."),
    NOT_FOUND_OBSERVATION_INDEX(HttpStatus.NOT_FOUND, 1902, "해당 지역의 관측지수가 없습니다."),

    // 메일 : 2000 ~ 2099
    NOT_FOUND_MAIL(HttpStatus.NOT_FOUND, 2000, "해당 메일 정보가 없습니다."),

    // 신고 : 2100 ~ 2199
    ALREADY_REPORT_DONE(HttpStatus.CONFLICT, 2100, "이미 처리 완료된 신고입니다.")
    ;

    // ENUM 상수 끝

    private final HttpStatus status;
    private final int code;
    private final String message;

    ErrorCode(HttpStatus status, int code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}
