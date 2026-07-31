package com.africinvest.erp.repository.dashboard;

import com.africinvest.erp.domain.dashboard.DashboardPtfCompaniesData;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface DashboardPtfCompaniesDataRepository extends
    CrudRepository<DashboardPtfCompaniesData, Long> {

  @Query("select listCompanies from DashboardPtfCompaniesData as listCompanies order by creationDate desc ")
  public List<DashboardPtfCompaniesData> findListPtfCompanies(Pageable page);
}
