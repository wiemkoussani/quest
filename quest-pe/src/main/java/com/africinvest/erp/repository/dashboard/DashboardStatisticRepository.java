package com.africinvest.erp.repository.dashboard;

import com.africinvest.erp.domain.dashboard.DashboardStatistic;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DashboardStatisticRepository extends CrudRepository<DashboardStatistic, Long> {

  @Query("select dashboard from DashboardStatistic as dashboard where valuationDate=(select Max(valuationDate) from DashboardStatistic)")
  public DashboardStatistic findByMaxValuationDate();

}
