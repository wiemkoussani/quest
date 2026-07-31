package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.SubIcApproval;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface SubIcApprovalRepository extends GenericDeleteRepository<SubIcApproval, Long>,
        RevisionRepository<SubIcApproval, Long, Integer> {

    @Modifying
    @Query("delete from SubIcApproval where icApprovalInstrumentType.id = ?1")
    void deleteByIcApprovalInstrumentTypeId(Long id);
}
