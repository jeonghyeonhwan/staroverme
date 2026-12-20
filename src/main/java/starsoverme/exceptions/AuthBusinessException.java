package starsoverme.exceptions;

import lombok.Getter;

@Getter
public class AuthBusinessException extends RuntimeException {
    private final AuthErrorCode errorCode;

    public AuthBusinessException(AuthErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
