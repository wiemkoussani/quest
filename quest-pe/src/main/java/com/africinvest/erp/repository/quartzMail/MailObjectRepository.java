package com.africinvest.erp.repository.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MailObjectRepository extends JpaRepository<MailObject, Long> {
  MailObject findByMailContent(String mailContent);
}
