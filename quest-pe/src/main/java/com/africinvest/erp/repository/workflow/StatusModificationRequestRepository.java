package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.StatusModificationRequest;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusModificationRequestRepository extends
        GenericDeleteRepository<StatusModificationRequest, Long> {

    @Modifying
    @Query("update StatusModificationRequest p set p.deal=null where p.deal=?1")
    public void deleteByDeal(Deal deal);

    public List<StatusModificationRequest> findByDeal(Deal deal);

    @Modifying
    @NativeQuery("update status_modification_request set applicant_id=null where applicant_id=?1")
    public void updateOnUserDelete(Long userId);
}
