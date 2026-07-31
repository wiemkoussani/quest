package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.esg.Certification;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CertificationRepository extends CrudRepository<Certification, Long>,
    RevisionRepository<Certification, Long, Integer> {

}
