package com.africinvest.erp.repository.dealAndCompanyOpportunity;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealOpportunityRepository extends JpaRepository<DealOpportunity, Long> {
  Page<DealOpportunity> findBySicarCompanyIdOrderByIdDesc(Long companyId, Pageable pageable);

  long countBySicarCompanyId(Long companyId);

  @Query("SELECT COUNT(deal) " +
      "FROM DealOpportunity AS deal " +
      "WHERE deal.firstInvestment.investmentEntity.id = ?1 " +
      "AND deal.companyOpportunity.shortName = ?2 and deal.sicarCompany = ?3 ")
  Long countDealByFundIdAndCompanyShortNameAndSicarCompany(Long firstInvestmentId, String shortName, Company company);

  @Query("select count(deal) from DealOpportunity as deal where deal.secondInvestment.investmentEntity.id = ?1 AND deal.companyOpportunity.shortName = ?2  and deal.sicarCompany = ?3 ")
  Long countDealByScdFundIdAndCompanyShortNameAndSicarCompany(Long firstInvestmentId, String shortName, Company company);


  List<DealOpportunity> findByValidateDeal(Deal deal);

  @Modifying
  @Query("update DealOpportunity deal set deal.spv = null where deal.spv.id = ?1")
  void dissociateSPV(Long spvId);
}

