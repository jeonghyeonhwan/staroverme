package starsoverme.exceptions;
// 작성자 : 박도영, 작성일 : 2026-12-20

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum AuthErrorCode {
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, 1001, "이미 가입된 이메일입니다.");

    private final HttpStatus status;
    private final int code;
    private final String message;

    AuthErrorCode (HttpStatus status, int code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}
