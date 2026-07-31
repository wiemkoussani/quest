package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.BidirectionalRelationParameter;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.lang.NonNull;

public interface BidirectionalRelationParameterRepository extends
    JpaRepository<BidirectionalRelationParameter, Long>,
    RevisionRepository<BidirectionalRelationParameter, Long, Integer> {

  BidirectionalRelationParameter findByOriginalLink(@NonNull String originalLink);

  List<BidirectionalRelationParameter> findByActiveTrueOrderBySortRankAsc();
}

