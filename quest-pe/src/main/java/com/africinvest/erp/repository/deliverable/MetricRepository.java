package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.Metric;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface MetricRepository extends CrudRepository<Metric, Long>,
    RevisionRepository<Metric, Long, Integer> {

  @Modifying
  @Query("update Metric m set m.active=false where m.id in ?1")
  void deleteMetrics(List<Long> ids);

  @Query("select metric from Metric metric where id in ?1")
  List<Metric> findAllById(List<Long> ids);

}
