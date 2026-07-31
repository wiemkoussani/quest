package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.OtherCompanyParameter;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtherCompanyParameterRepository extends
    CrudRepository<OtherCompanyParameter, Long> {

}
