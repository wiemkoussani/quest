package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.CheckList;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CheckListRepository extends GenericDeleteRepository<CheckList, Long> {

    public List<CheckList> findByDealId(Long dealId);

    @Modifying
    @Query("delete from CheckList where deal= ?1")
    public void deleteByDeal(Deal deal);
}
