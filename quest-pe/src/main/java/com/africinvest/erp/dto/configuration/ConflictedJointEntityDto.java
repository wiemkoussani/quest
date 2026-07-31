package com.africinvest.erp.dto.configuration;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConflictedJointEntityDto {

  private String category;

  private List<ConflictedJointEntityDetailsDto> relatedEntities;

  public ConflictedJointEntityDto() {
    this.relatedEntities = new ArrayList<>();
  }
}
