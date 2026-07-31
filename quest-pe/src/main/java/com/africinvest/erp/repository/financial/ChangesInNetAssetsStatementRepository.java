package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.ChangesInNetAssetsStatement;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ChangesInNetAssetsStatementRepository extends
    CrudRepository<ChangesInNetAssetsStatement, Long>,
    JpaSpecificationExecutor<ChangesInNetAssetsStatement>,
    RevisionRepository<ChangesInNetAssetsStatement, Long, Integer> {

}
