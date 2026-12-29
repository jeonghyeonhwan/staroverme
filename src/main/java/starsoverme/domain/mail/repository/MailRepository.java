package starsoverme.domain.mail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import starsoverme.domain.mail.entity.MailEntity;
import starsoverme.domain.mail.type.MailStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface MailRepository extends JpaRepository<MailEntity,Long> {

    @Modifying
    @Query("update MailEntity m set m.status = :to where m.mailId = :mailId and m.status = :from")
    int updateStatusWhen(
            @Param("mailId") Long mailId,
            @Param("from") MailStatus from,
            @Param("to") MailStatus to
    );

    // 주소로 바로 보내는 메일(인증 코드)은 제외 : 재발송할 때는 이미 5분이 지나 쓸 수 없는 코드임
    @Query("select m.mailId from MailEntity m " +
            "where m.status in :statusList and m.tryCount < 3 and m.lastTryAt < :before " +
            "and m.mailAddress is null")
    List<Long> findUnsentMailId(
            List<MailStatus> statusList,
            LocalDateTime before
    );
}
