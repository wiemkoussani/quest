package com.africinvest.erp.builder;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;

public class AfricinvestEntitySummaryBuilder {

  private Long id;
  private String name;
  private AfricinvestEntityEnumType type;
  private String subType;
  private AfricinvestEntityCategoryEnum category;
  private AfricinvestEntity africinvestEntity;

  public AfricinvestEntitySummaryBuilder setId(Long id) {
    this.id = id;
    return this;
  }

  public AfricinvestEntitySummaryBuilder setName(String name) {
    this.name = name;
    return this;
  }

  public AfricinvestEntitySummaryBuilder setType(AfricinvestEntityEnumType type) {
    this.type = type;
    return this;
  }

  public AfricinvestEntitySummaryBuilder setSubType(String subType) {
    this.subType = subType;
    return this;
  }

  public AfricinvestEntitySummaryBuilder setCategory(AfricinvestEntityCategoryEnum category) {
    this.category = category;
    return this;
  }


  public AfricinvestEntitySummaryBuilder setAfricinvestEntity(AfricinvestEntity africinvestEntity) {
    this.africinvestEntity = africinvestEntity;
    return this;
  }

  public AfricinvestEntitySummary createAfricinvestEntitySummary() {
    return new AfricinvestEntitySummary(id, category, name, type, subType, africinvestEntity);
  }
}
