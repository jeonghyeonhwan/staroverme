package starsoverme.exceptions;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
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
