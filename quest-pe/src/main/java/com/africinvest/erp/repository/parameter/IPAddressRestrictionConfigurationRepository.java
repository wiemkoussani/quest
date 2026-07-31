package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.IPAddressRestrictionConfiguration;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IPAddressRestrictionConfigurationRepository
    extends CrudRepository<IPAddressRestrictionConfiguration, Long> {

  IPAddressRestrictionConfiguration findTopByOrderByIdDesc();
}
