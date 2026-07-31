package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.ComparatorParameters;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

public interface ComparatorParametersRepository extends CrudRepository<ComparatorParameters, Long> {

  public Page<ComparatorParameters> findAll(Pageable pageable);
}
