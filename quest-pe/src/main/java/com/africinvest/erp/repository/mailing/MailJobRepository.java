package com.africinvest.erp.repository.mailing;

import com.africinvest.erp.domain.mailing.MailJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MailJobRepository extends JpaRepository<MailJob, Long> {

}
