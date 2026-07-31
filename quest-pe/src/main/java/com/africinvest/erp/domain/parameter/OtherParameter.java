package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.ParameterSectionEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class OtherParameter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String value;

  @Column
  private boolean active = true;

  @Column
  private Integer sortRank;

  @Column
  private ParameterSectionEnum section;

  public OtherParameter() {
  }
}
