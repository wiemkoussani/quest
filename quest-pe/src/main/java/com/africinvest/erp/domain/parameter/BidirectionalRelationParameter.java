package com.africinvest.erp.domain.parameter;

import static com.africinvest.erp.enumerations.ParameterTypeEnum.BIDIRECTIONAL_RELATION;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
public class BidirectionalRelationParameter extends Parameter {


  private String originalLink;

  private String reverseLink;

  public BidirectionalRelationParameter() {
    this.setType(BIDIRECTIONAL_RELATION);
  }

}
