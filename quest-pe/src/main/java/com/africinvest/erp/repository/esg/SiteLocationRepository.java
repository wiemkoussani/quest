package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.esg.SiteLocation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface SiteLocationRepository extends CrudRepository<SiteLocation, Long>,
    RevisionRepository<SiteLocation, Long, Integer> {

}
