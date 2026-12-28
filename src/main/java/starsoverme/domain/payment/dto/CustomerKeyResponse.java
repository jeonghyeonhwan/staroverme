package starsoverme.domain.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 작성자 : 조성식, 작성일 : 2026-12-24
// 서버가 브라우저에 고객키를 돌려줄 때 쓰는 DTO
@Getter
@AllArgsConstructor
public class CustomerKeyResponse {
    private String customerKey;
}
