package starsoverme.exceptions;
// 작성자 : 박도영, 작성일 : 2026-12-20
import lombok.Getter;

@Getter
public class AuthBusinessException extends RuntimeException {
    private final AuthErrorCode errorCode;

    public AuthBusinessException(AuthErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
