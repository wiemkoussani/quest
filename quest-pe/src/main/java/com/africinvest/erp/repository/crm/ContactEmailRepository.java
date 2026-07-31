package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.ContactEmail;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactEmailRepository extends CrudRepository<ContactEmail, Long> {

  @Modifying
  @Query(value = "update ContactEmail set sender= null where sender = ?1")
  public void updateOnUserDelete(AIUser user);

  List<ContactEmail> findAllByContact_Id(Long id);

  @Modifying
  @NativeQuery("delete from contact_email__mails  where contact_email_id in ?1")
  void deleteByContactEmailIds(List<Long> ids);
}
