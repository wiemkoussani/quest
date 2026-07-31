package com.africinvest.erp.repository.dashboard;

import com.africinvest.erp.domain.dashboard.FinancialChartsDefinition;
import org.springframework.data.repository.CrudRepository;

public interface FinancialChartsConfigurationRepository extends
    CrudRepository<FinancialChartsDefinition, Long> {

}
