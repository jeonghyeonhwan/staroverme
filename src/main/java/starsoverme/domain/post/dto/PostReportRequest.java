package starsoverme.domain.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 게시글 신고 요청
@Getter
@NoArgsConstructor
public class PostReportRequest {
    @NotBlank(message = "신고 사유를 입력해 주세요.")
    @Size(max = 300, message = "신고 사유는 300자 이하로 입력해 주세요.")
    private String reason;
}