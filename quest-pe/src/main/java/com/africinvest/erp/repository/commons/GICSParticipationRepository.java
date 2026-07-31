package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.GICSParticipation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GICSParticipationRepository extends CrudRepository<GICSParticipation, Long> {


}
