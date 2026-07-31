package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.ParameterCategoryEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class DefaultParameterConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private ParameterTypeEnum parameterType;

  @Enumerated(EnumType.STRING)
  private ParameterCategoryEnum category;

  @Column
  private Long parameterId;

  public DefaultParameterConfiguration() {
  }
}
