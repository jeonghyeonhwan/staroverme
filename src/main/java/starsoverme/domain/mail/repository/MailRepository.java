package starsoverme.domain.mail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.mail.entity.MailEntity;

public interface MailRepository extends JpaRepository<MailEntity,String> {
}
