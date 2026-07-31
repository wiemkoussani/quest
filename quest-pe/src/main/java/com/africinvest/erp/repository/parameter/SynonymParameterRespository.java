package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.SynonymParameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface SynonymParameterRespository extends CrudRepository<SynonymParameter, Long>,
    RevisionRepository<SynonymParameter, Long, Integer> {

  public List<SynonymParameter> findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum type);


}
