package com.africinvest.erp.dto.configuration;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConflictedJointEntityDetailsDto {

  private Long id;

  private String name;

  private String type;

  private String description;

  public ConflictedJointEntityDetailsDto() {
  }

  public ConflictedJointEntityDetailsDto(Long id, String name, String type, String description) {
    this.id = id;
    this.name = name;
    this.type = type;
    this.description = description;
  }
}
