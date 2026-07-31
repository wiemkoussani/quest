package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.PortfolioHistory;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface PortfolioHistoryRepository extends CrudRepository<PortfolioHistory, Long> {

  Optional<PortfolioHistory> findByDealId(Long dealId);

  Optional<PortfolioHistory> findByDealIdAndForcedIndicatorsIsTrue(Long dealId);

  void deleteByDeal_Id(Long id);

  @Query("select portfolioHistory.id from PortfolioHistory portfolioHistory where portfolioHistory.deal.id = ?1")
  List<Long> findByDeal_Id(Long id);


}
