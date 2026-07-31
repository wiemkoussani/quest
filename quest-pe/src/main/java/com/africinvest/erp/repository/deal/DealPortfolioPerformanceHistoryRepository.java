package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.DealPortfolioPerformanceHistory;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface DealPortfolioPerformanceHistoryRepository extends
        JpaRepository<DealPortfolioPerformanceHistory, Long>, GenericDeleteRepository<DealPortfolioPerformanceHistory, Long> {


    @Transactional
    @Modifying
    void deleteByDeal_Id(Long id);
}
