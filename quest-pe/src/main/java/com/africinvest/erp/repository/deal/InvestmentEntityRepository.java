package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface InvestmentEntityRepository extends GenericDeleteRepository<InvestmentEntity, Long>,
    JpaSpecificationExecutor<InvestmentEntity>,
    RevisionRepository<InvestmentEntity, Long, Integer> {

  //public void deleteByDeal(Deal deal);
  @Override
  public long count();

  @Modifying
  @Query(value = "DELETE FROM investment_entity WHERE deal_id = ?1", nativeQuery = true)
  void deleteByDealIdNative(Long dealId);
}
