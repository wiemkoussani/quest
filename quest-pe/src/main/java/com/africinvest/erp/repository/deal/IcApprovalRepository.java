package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.deal.IcApproval;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface IcApprovalRepository extends GenericDeleteRepository<IcApproval, Long>,
        RevisionRepository<IcApproval, Long, Integer> {

    @Modifying
    @Query("delete from IcApproval where deal.id = ?1")
    void deleteByDealId(Long dealId);

    public @Query("select iCApproval from IcApproval as iCApproval where iCApproval.deal.id= ?1 and iCApproval.icApprovalInstrumentType = ?2 and iCApproval.coIcApproval = false")
    IcApproval findByDealAndICApproval(
            Long dealId, ICApprovalInstrumentType icApprovalInstrumentType);

    @NativeQuery("select * from ic_approval where dealOpportunity_id = ?1")
    List<IcApproval> findAllByDealOpportunity(Long id);
}
