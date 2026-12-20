package starsoverme.exceptions;
// 작성자 : 박도영, 작성일 : 2026-12-20

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // 회원 : 1000 ~ 1999
    INVALID_INPUT(HttpStatus.BAD_REQUEST, 1000, "입력값이 올바르지 않습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, 1001, "이미 가입된 이메일입니다."),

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
