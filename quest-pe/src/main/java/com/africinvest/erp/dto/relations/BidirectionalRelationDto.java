package com.africinvest.erp.dto.relations;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.parameter.BidirectionalRelationParameterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BidirectionalRelationDto {

  private BidirectionalRelationParameterDto relationType;

  private Long id;
  private AfricinvestEntityDto relationOwner;
  private boolean ownerIsOriginalLink;
  private String ownerLink;
  private String ownerDescription;

  private Long reversedRelationId;
  private AfricinvestEntityDto relatedEntity;
  private boolean relatedEntityIsOriginalLink;
  private String relatedEntityLink;
  private String relatedEntityDescription;
}
