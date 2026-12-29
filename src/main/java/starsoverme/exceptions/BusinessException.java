package starsoverme.exceptions;
// 작성자 : 박도영, 작성일 : 2026-12-20
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    // ErrorCode 의 기본 문구 대신 다른 문구를 보여줄 때 사용 (박도영 2026-12-29)
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
