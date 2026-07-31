package com.africinvest.erp.repository.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailReporter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MailReporterRepository extends JpaRepository<MailReporter, Long> {}
