package com.africinvest.erp.dto.relations;

import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DynamicRelationDto {

  Long linkId;
  private String linkType;
  private String linkSubType;
  private String description;
  private String entityName;
  private AfricinvestEntityEnumType entityType;
  private List<String> entityTypes;
  private List<String> relationTypes;
  private boolean isBidirectional;
  
}
