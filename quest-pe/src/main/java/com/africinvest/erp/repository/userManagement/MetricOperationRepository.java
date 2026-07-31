package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.MetricOperation;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface MetricOperationRepository extends CrudRepository<MetricOperation, Integer>,
    RevisionRepository<MetricOperation, Integer, Integer> {
  MetricOperation findByOperationAndActiveIsTrue(String operation);

  List<MetricOperation> findAllByActiveTrue();

  @Transactional
  @Modifying
  @Query("update MetricOperation m set m.active = false where m.metricCategory not in ?1")
  void updateActiveByMetricCategory(List<Parameter> metricCategory);

}
