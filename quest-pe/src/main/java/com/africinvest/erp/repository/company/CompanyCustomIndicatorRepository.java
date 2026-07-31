package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.CompanyCustomIndicator;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyCustomIndicatorRepository extends
    CrudRepository<CompanyCustomIndicator, Long> {

}
