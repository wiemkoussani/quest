package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
public class BenefitNameType {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String value;
  private GrantTypeEnum type;
  @Column
  private Integer sortRank;
  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;
}
