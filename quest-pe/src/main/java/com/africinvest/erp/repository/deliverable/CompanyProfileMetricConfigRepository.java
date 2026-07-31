package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.CompanyProfileMetricConfig;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyProfileMetricConfigRepository extends
    CrudRepository<CompanyProfileMetricConfig, Long> {

  List<CompanyProfileMetricConfig> findAll();

  @Query("select count(*) from CompanyProfileMetricConfig as config where config.companyProfile.id=?1")
  Long countCompanyProfile(Long id);

  @Query("select config from CompanyProfileMetricConfig as config where config.companyProfile.id IN ?1")
  List<CompanyProfileMetricConfig> findConfigByCompanyProfile(List<Long> companyProfilesIds);
}
