package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingSPV;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ShareholdingSPVRepository extends CrudRepository<ShareholdingSPV, Long>,
    RevisionRepository<ShareholdingSPV, Long, Integer> {

}
