package com.africinvest.erp.repository.dashboard;

import com.africinvest.erp.domain.dashboard.ReportingFilter;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;

public interface ReportingFilterRepository extends CrudRepository<ReportingFilter, Long> {

  @Modifying
  @NativeQuery("delete from reporting_filter__companies where companies_id =?1")
  void removeCompanyFromReportingFilter(Long id);

  @Modifying
  @NativeQuery("delete from reporting_filter__funds where funds_id =?1")
  void removeFundFromReportingFilter(Long id);
}
