package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.Status;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface OverviewFieldsStatusConfigurationRepository
    extends CrudRepository<OverviewFieldsStatusConfiguration, Long>,
    RevisionRepository<OverviewFieldsStatusConfiguration, Long, Integer> {

  public List<OverviewFieldsStatusConfiguration> findAll();

  public List<OverviewFieldsStatusConfiguration> findByStatus(Status status);

  List<OverviewFieldsStatusConfiguration> findByStatusId(Long statusId);

  @Modifying
  @NativeQuery("delete from overview_fields_status_configuration where associatedField_id = ?1")
  void deleteByAssociatedField(Long id);

  @Modifying
  @NativeQuery("delete from overview_fields_status_configuration where associatedField_id in ?1")
  void deleteByAssociatedFieldIdsList(List<Long> ids);

  int countByAssociatedFieldAndStatus(OverviewFields field, Status status);
}
