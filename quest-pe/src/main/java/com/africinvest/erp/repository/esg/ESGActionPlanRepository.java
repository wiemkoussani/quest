package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.esg.ESGActionPlan;
import java.util.Date;
import java.util.List;
import java.util.Set;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface ESGActionPlanRepository extends GenericDeleteRepository<ESGActionPlan, Long>,
    ESGActionPlanRepositoryCustom,
    JpaSpecificationExecutor<ESGActionPlan>,
    RevisionRepository<ESGActionPlan, Long, Integer> {

  @Query("select plan from ESGActionPlan as plan inner join plan.company as company where company.companyStatus = com.africinvest.erp.enumerations.CompanyStatusEnum.IN_PORTFOLIO and plan.progress<100 order by plan.plannedStartDate desc")
  public List<ESGActionPlan> findActionPlans();

  @Query("select count(plan) from ESGActionPlan as plan inner join plan.company as company where company.companyStatus = com.africinvest.erp.enumerations.CompanyStatusEnum.IN_PORTFOLIO and plan.progress<100 order by plan.plannedStartDate desc")
  public Long countActionPlans();

  public Page<ESGActionPlan> findByCompanyId(Long companyId, Pageable pageable);

  public List<ESGActionPlan> findByCompanyId(Long companyId);

  public Long countByCompanyId(Long companyId);

  public Page<ESGActionPlan> findAllByOrderByPlannedStartDateDesc(Pageable pageable);

  @Query("select count(plan) from ESGActionPlan as plan where plan.completionIndicator.synonym <> 'Completed' and plan.plannedCompletionDate >= ?1 and plan.plannedCompletionDate <= ?2")
  public Integer countRemainingActionPlans(Date startDate, Date endDate);

  @Query("select count(plan) from ESGActionPlan as plan where plan.completionIndicator.synonym = 'Completed' and plan.plannedCompletionDate >= ?1 and plan.plannedCompletionDate <= ?2")
  public Integer countClosedActionPlans(Date startDate, Date endDate);

  @Query("select count(plan) from ESGActionPlan as plan where plan.completionIndicator.synonym <> 'Completed' and plan.plannedCompletionDate >= ?1 and plan.plannedCompletionDate <= ?2 and plan.company.id in (?3)")
  public Integer countRemainingActionPlans(Date startDate, Date endDate, List<Long> companiesList);

  @Query("select count(plan) from ESGActionPlan as plan where plan.completionIndicator.synonym = 'Completed' and plan.plannedCompletionDate >= ?1 and plan.plannedCompletionDate <= ?2 and plan.company.id in (?3)")
  public Integer countClosedActionPlans(Date startDate, Date endDate, List<Long> companiesList);

  public List<ESGActionPlan> findByCompany_IdAndFindingGreaterThan(Long companyId, Integer finding);

  public void deleteByCompany_Id(Long companyId);

  @Query("select plan from ESGActionPlan as plan "
      + "join plan.responsiblesIdentities as r "
      + "where r.id = ?1")
  Set<ESGActionPlan> findAllRelatedCompaniesByResponsibleIdentityId(Long id);
}
