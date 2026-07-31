package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.GlobalParameter;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface GlobalParameterRepository extends CrudRepository<GlobalParameter, Long> {

  @Query("select globalParameter from GlobalParameter as globalParameter order by globalParameter.id desc")
  List<GlobalParameter> findOrderByIdDesc();

}
