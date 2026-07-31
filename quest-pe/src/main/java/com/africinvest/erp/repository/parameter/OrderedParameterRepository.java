package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderedParameterRepository extends CrudRepository<OrderedParameter, Long>,
    RevisionRepository<OrderedParameter, Long, Integer> {
  // public List<OrderedParameter> findByTypeAndActiveTrue(ParameterTypeEnum
  // type);

  public List<OrderedParameter> findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum type);

  public List<OrderedParameter> findParameterByValueAndTypeAndActiveTrue(String value,
      ParameterTypeEnum type);

  @Query("select distinct param from OrderedParameter as param where param.type = ?2 and param.value LIKE ?1% and param.active=true")
  public List<OrderedParameter> findScenariosByCodeSearch(String value, ParameterTypeEnum type);
}
