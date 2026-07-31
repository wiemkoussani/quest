package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ConflictedOutlookContactRepository extends
    CrudRepository<ConflictedOutlookContact, Long> {

  public Page<ConflictedOutlookContact> findAll(Pageable pageable);

  public List<ConflictedOutlookContact> findAll();

  @Transactional
  @Modifying
  @NativeQuery("update conflicted_outlook_contact set employee_id = null where employee_id = ?1 ")
  void deleteByAfricaInvestEntity(Long id);

  void deleteByIdenticalContact_Id(Long id);

}
