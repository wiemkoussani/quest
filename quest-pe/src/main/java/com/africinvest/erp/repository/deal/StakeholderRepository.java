package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface StakeholderRepository extends GenericDeleteRepository<Stakeholder, Long>,
        RevisionRepository<Stakeholder, Long, Integer> {

    void deleteByDeal_Id(Long dealId);

    List<Stakeholder> findByDealId(Long dealId);

    @Modifying
    @NativeQuery("delete from  DEALS_STAKEHOLDERS where STAKEHOLDER_ID = ?1")
    void deleteByStakeholder(Long stakehlderId);

    List<Stakeholder> findAllByStakeholderInfo_Id(Long id);

    List<Stakeholder> findAllByDeal_IdIn(List<Long> dealId);
}
