package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.CompanyOpportunityStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyOpportunityStatusHistoryRepository extends JpaRepository<CompanyOpportunityStatusHistory, Long> {
  @Query("select companyOpportunityStatusHistory from CompanyOpportunityStatusHistory as companyOpportunityStatusHistory where companyOpportunityStatusHistory.companyOpportunity.id = ?1")
  List<CompanyOpportunityStatusHistory> findByCompanyOpportunityId(Long id);
}
