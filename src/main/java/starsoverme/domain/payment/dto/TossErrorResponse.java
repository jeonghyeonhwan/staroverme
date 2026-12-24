package starsoverme.domain.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 토스가 요청을 거절했을 때 보내는 오류 내용을 담는 DTO
@NoArgsConstructor
@AllArgsConstructor
@Getter
@JsonIgnoreProperties(ignoreUnknown = true) // 여기에 없는 값이 와도 무시
public class TossErrorResponse {
    private String code;    // 예 : REJECT_CARD_PAYMENT
    private String message; // 예 : 한도초과 혹은 잔액부족으로 결제에 실패했습니다.
}
