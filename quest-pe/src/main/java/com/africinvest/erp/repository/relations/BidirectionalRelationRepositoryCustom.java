package com.africinvest.erp.repository.relations;

import com.africinvest.erp.domain.relations.BidirectionalRelation;

public interface BidirectionalRelationRepositoryCustom {

  BidirectionalRelation findAtSpecificRevision(Long relationId, Integer revisionId);
}
