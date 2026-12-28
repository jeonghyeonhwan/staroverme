package starsoverme.domain.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PostReportProcessRequest {
    private Long postId;
    @NotNull(message = "처리 결과가 선택되지 않았습니다.")
    private ReportResult result;    // DELETE, KEEP
    @NotBlank(message = "신고자에게 전송할 안내 메시지를 입력하지 않았습니다.")
    @Size(max = 300, message = "안내 메시지를 300자 이하로 입력하세요.")
    private String message;
}
