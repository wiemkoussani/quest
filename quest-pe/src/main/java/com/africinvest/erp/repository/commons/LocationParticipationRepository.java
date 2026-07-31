package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.LocationParticipation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationParticipationRepository extends
    CrudRepository<LocationParticipation, Long>,
    RevisionRepository<LocationParticipation, Long, Integer> {

}
