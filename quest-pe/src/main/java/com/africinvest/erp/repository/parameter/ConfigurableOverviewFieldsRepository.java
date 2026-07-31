package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.ConfigurableOverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.ConfigurableOverviewFieldsEnum;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfigurableOverviewFieldsRepository extends
    CrudRepository<ConfigurableOverviewFields, Long> {

  ConfigurableOverviewFields findByTypeAndAndParameterId(ConfigurableOverviewFieldsEnum type,
      Long parameterId);

  List<ConfigurableOverviewFields> findByTypeAndParameterIdIn(ConfigurableOverviewFieldsEnum type,
      List<Long> parameterId);

  List<ConfigurableOverviewFields> findByType(ConfigurableOverviewFieldsEnum type);

  void deleteByField(OverviewFields field);

  List<ConfigurableOverviewFields> findAllByParameterIdIsNull();

  @Modifying
  @NativeQuery("DELETE FROM ConfigurableOverviewFields e WHERE e.field_id IN :ids")
  void deleteByOverviewFieldIdIfExists(@Param("ids") List<Long> ids);
}
