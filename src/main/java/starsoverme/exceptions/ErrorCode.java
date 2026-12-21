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
    NOT_FOUND_USER(HttpStatus.NOT_FOUND, 1010, "존재하지 않는 회원입니다."),
    BAD_PASSWORD(HttpStatus.BAD_REQUEST, 1011, "비밀번호가 틀립니다."),
    WITHDRAWN(HttpStatus.FORBIDDEN, 1012, "회원은 탈퇴 상태입니다."),
    SUSPENDED(HttpStatus.FORBIDDEN, 1013, "회원은 정지 상태입니다."),
    NOT_ACTIVE(HttpStatus.FORBIDDEN, 1014, "회원의 상태가 비정상입니다."),

    // 인증 및 인가 : 1100 ~ 1199

    // 게시글 : 1200 ~ 1299

    // 댓글 : 1300 ~ 1399

    // 좋아요 : 1400 ~ 1499

    // 팔로우 : 1500 ~ 1599

    // 결제 : 1600 ~ 1699

    // 지도 : 1700 ~ 1799

    // 알림 : 1800 ~ 1899

    ;   // ENUM 상수 끝

    private final HttpStatus status;
    private final int code;
    private final String message;

    ErrorCode(HttpStatus status, int code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}
