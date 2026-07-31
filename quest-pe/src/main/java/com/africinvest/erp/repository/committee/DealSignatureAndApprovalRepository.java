package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.DealSignatureAndApproval;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DealSignatureAndApprovalRepository extends CrudRepository<DealSignatureAndApproval, Long> {


  @Query("select dealSignatureAndApproval.id from DealSignatureAndApproval dealSignatureAndApproval where dealSignatureAndApproval.deal.id =?1")
  List<Long> findByDeal_Id(Long id);

  @Modifying
  @NativeQuery("delete from signature__deal_signature_and_approvals where dealSignatureAndApprovals_id in ?1")
  void deleteByDealSignatureAndApproval_IdIn(List<Long> ids);

  void deleteByIdIn(Collection<Long> ids);
}
