package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.FollowOnDeal;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FollowOnDealRepository extends GenericDeleteRepository<FollowOnDeal, Long>,
        RevisionRepository<FollowOnDeal, Long, Integer> {

    @Modifying
    @Query("delete from FollowOnDeal where parentDeal.id = ?1")
    void deleteByDealId(Long dealId);
}
