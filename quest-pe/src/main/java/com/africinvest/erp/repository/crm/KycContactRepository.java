package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.KycContact;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface KycContactRepository extends JpaRepository<KycContact, Long>,
    RevisionRepository<KycContact, Long, Integer> {

  @Query("SELECT kyc.submittedForm FROM KycContact kyc WHERE kyc.contact.id IN :contactIds")
  List<SubmittedForm> findSubmittedFormsByContactIds(@Param("contactIds") Set<Long> contactIds);
}
