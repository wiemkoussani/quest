package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.Financial;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface FinancialRepository extends CrudRepository<Financial, Long> {

  @Query("select distinct count(financial) from Financial as financial inner join financial.company.deals as deal where deal.id=?1 and financial.financialType.id = ?2 and financial.year = ?3")
  public Long countFinancialByDealCompanyAndFinancialSectorIdAndYear(Long dealId,
      Long financialSectorId,
      Integer year);

  @Query("select distinct count(financial) from Financial as financial inner join financial.company as company where company.id=?1 and financial.financialType.id = ?2 and financial.year = ?3")
  public Long countFinancialByCompanyAndFinancialSectorIdAndYear(Long companyId,
      Long financialSectorId,
      Integer year);

  @Query("select financial.id from Financial as financial where financial.company.id = ?1 and financial.financialType.value='Annual' and financial.year < ?2 ORDER BY financial.year DESC")
  public List<Long> findPreviousFinancial(Long companyId, Integer year);

  @Query("select financial.id from Financial as financial where financial.company.id = ?1 and financial.financialType.value='Annual' and financial.year > ?2 ORDER BY financial.year ")
  public List<Long> findNextFinancial(Long companyId, Integer year);
}
