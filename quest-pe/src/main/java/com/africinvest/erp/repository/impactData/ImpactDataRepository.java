package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactData;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface ImpactDataRepository extends GenericDeleteRepository<ImpactData, Long>,
    RevisionRepository<ImpactData, Long, Integer> {

  public Page<ImpactData> findByOrderByCreationDateDesc(Pageable pageable);

  public Page<ImpactData> findBy(Pageable pageable);

  @Query("select count(impact) from ImpactData as impact")
  public Long countImpactData();

  @Query("select distinct count(impact) from ImpactData as impact inner join impact.company.deals as deal where deal.id=?1 and impact.year=?2")
  public Long countImpactByDealCompanyAndYear(Long dealId, Integer year);

  @Query("select distinct count(impact) from ImpactData as impact inner join impact.company as company where company.id=?1 and impact.year=?2")
  public Long countImpactByCompanyAndYear(Long companyId, Integer year);

  @Query("select impact.id from ImpactData as impact  where impact.company.id = ?1 and impact.year < ?2 ORDER BY impact.year DESC")
  public List<Long> findPreviousImpact(Long companyId, Integer year);

  @Query("select impact.id from ImpactData as impact where impact.company.id = ?1 and impact.year > ?2 ORDER BY impact.year ")
  public List<Long> findNextImpact(Long companyId, Integer year);

  public void deleteByCompany_Id(Long companyId);
}
