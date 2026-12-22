package starsoverme.domain.payment.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@JsonIgnoreProperties(ignoreUnknown = true) // 토스 응답의 나머지 필드는 무시
public class BillingKeyIssueResponse {
    private String billingKey;
    private String customerKey;
    private String cardCompany;
    private Card card;

    /*
    // 작성자 : 조성식, 작성일 : 2026-12-22
    토스 응답의 JSON 구조가 아래와 같아서 Card를 내부 클래스에 추가
    {
      "billingKey": "...",
      "card": { "number": "433012******1234" }
    }
    */

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Card {
        private String number;   // 마스킹된 카드번호
    }
}
