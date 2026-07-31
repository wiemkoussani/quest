package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.CompanyStatusConfig;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CompanyStatusConfigRepository extends CrudRepository<CompanyStatusConfig, Long>,
    RevisionRepository<CompanyStatusConfig, Long, Integer> {

}
