// 게시판의 엔티티가 이미 있어서 일단 보류
//package starsoverme.domain.admin.entity;
//
//import jakarta.persistence.Entity;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.Id;
//import jakarta.persistence.Table;
//import lombok.AllArgsConstructor;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//
//import java.time.LocalDateTime;
//
//@Table(name = "postReport")
//@Entity
//@NoArgsConstructor
//@AllArgsConstructor
//@Getter
//public class ReportEntity {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long reportId;
//    private Long postId;
//    private Long reporterId;
//    private String reason;
//    private String status;  // PENDING 접수/IN_PROGRESS 처리중/DONE 완료
//    private LocalDateTime reportedAt;
//    private LocalDateTime processedAt;
//}
