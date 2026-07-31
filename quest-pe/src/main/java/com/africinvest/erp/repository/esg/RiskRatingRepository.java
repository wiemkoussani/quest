package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.esg.RiskRating;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface RiskRatingRepository extends CrudRepository<RiskRating, Long>,
    RevisionRepository<RiskRating, Long, Integer> {

}
