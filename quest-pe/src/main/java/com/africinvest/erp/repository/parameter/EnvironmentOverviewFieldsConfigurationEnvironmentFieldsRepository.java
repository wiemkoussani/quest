package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository extends
    JpaRepository<EnvironmentOverviewFieldsConfigurationEnvironmentFields, EnvironmentOverviewFieldsConfigurationEnvironmentFieldsId> {

  @Modifying
  @NativeQuery("delete from environmentOverviewFieldsConfiguration_environmentFields where environment_overview_fields not in (select distinct (id) from EnvironmentOverviewFields )")
  void deleteUnUsedEnvironmentOverviewFieldsConfigurationEnvironmentFields();

  @Transactional
  @Modifying
  @NativeQuery("DELETE FROM environmentOverviewFieldsConfiguration_environmentFields e WHERE e.environment_overview_fields IN :ids")
  void deleteIfExists(@Param("ids") List<Long> ids);
}
