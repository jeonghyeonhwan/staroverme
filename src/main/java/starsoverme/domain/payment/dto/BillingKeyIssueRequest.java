package starsoverme.domain.payment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class BillingKeyIssueRequest {
    @NotBlank(message = "authKey(임시키)가 없습니다.")
    private String authKey;
    @NotBlank(message = "customerKey(고객키)가 없습니다.")
    private String customerKey;
}
