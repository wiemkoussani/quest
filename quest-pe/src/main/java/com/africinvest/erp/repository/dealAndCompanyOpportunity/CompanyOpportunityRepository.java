package com.africinvest.erp.repository.dealAndCompanyOpportunity;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyOpportunityRepository extends JpaRepository<CompanyOpportunity, Long> {
  Page<CompanyOpportunity> findBySicarCompanyIdOrderByIdDesc(Long companyId, Pageable pageable);

  long countBySicarCompanyId(Long companyId);

  @Query("SELECT COUNT(c.id) FROM CompanyOpportunity c WHERE c.name = ?1 AND c.sicarCompany = ?2 AND c.statusOpportunity != 'REJECTED'")
  Long countByNameAndSicarCompanyAndStatusNotRejected(String name, Company company);

  @Query("SELECT c FROM CompanyOpportunity c WHERE  c.name like %?1% AND c.sicarCompany = ?2 AND c.statusOpportunity = 'VALIDATED'")
  List<CompanyOpportunity> searchByNameAndSicarCompanyAndStatusValidated(String name, Company company);

  @Query("SELECT COUNT(c.id) FROM CompanyOpportunity c WHERE c.shortName = ?1 AND c.sicarCompany = ?2 AND c.statusOpportunity != 'REJECTED'")
  Long countByShortNameAndSicarCompanyAndStatusNotRejected(String name, Company company);

  @Query("SELECT COUNT(c.id) FROM CompanyOpportunity c WHERE c.uniqueIdentifier = ?1 AND c.sicarCompany = ?2 AND c.statusOpportunity != 'REJECTED'")
  Long countByUniqueIdentifierAndSicarCompanyAndStatusNotRejected(String companyId, Company company);

  List<CompanyOpportunity> findByValidateCompany(Company company);
}

