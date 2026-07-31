package com.africinvest.erp.repository.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailReceiver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

@Repository
public interface MailReceiverRepository extends JpaRepository<MailReceiver, Integer> {

  @NativeQuery("SELECT * from mail_receiver u  WHERE u.receiver_type=?1 and u.receiver_id=?2")
  MailReceiver findMailReceiverByTypeAndId(String receiverType, Long id);
}
