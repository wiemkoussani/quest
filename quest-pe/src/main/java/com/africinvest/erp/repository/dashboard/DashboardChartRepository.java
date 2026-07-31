package com.africinvest.erp.repository.dashboard;

import com.africinvest.erp.domain.dashboard.DashboardChart;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface DashboardChartRepository extends CrudRepository<DashboardChart, Long> {

  @Query("select dashboard from DashboardChart as dashboard where creationDate >?1")
  public List<DashboardChart> findDashboardChart(Date date);
}
