package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import java.util.List;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CompanyProfileRepository extends CrudRepository<CompanyProfile, Long>,
    CompanyProfileRepositoryCustom, RevisionRepository<CompanyProfile, Long, Integer> {

  public List<CompanyProfile> findAll();

  @Query("SELECT cp FROM CompanyProfile  as cp where ?1 in elements(cp.countries)")
  public List<CompanyProfile> findAllByRegion(Location region);

  @NativeQuery(
      "select (case when (select COUNT(companyProfile_id) from company_profile_metric_config where companyProfile_id =?1) >=1 then 1 else 0 End) "
          + "OR (case when (select count(PROFILE_ID) from METRIC_RULE_PROFILE where PROFILE_ID =?1) >=1 then 1 else 0 END)"
          + "OR (CASE when (SELECT COUNT(company_Profile_id) from TASK_COMPANY_SENT_TO where company_Profile_id = ?1) >=1 then 1 ELSE 0 END)")
  public int companyProfileExist(Long id);

}
