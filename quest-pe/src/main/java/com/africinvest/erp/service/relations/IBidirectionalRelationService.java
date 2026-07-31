package com.africinvest.erp.service.relations;

import com.africinvest.erp.dto.relations.BidirectionalRelationDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import java.util.List;

public interface IBidirectionalRelationService {

  List<DynamicLinkDto> getBidirectionalRelationsByEntityId(Long entityId);

  BidirectionalRelationDto addRelation(BidirectionalRelationDto dto);

  void deleteRelation(Long relationId);

  BidirectionalRelationDto getBidirectionalRelationsByRelationId(Long relationId);

  BidirectionalRelationDto getBidirectionalRelationsAtSpecificRevisionId(
      Long relationId,
      Integer revisionId
  );

}
