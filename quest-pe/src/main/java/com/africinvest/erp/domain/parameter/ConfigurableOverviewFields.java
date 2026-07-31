package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.ConfigurableOverviewFieldsEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ConfigurableOverviewFields", uniqueConstraints = @UniqueConstraint(columnNames = {
    "type",
    "parameterId"}))
@Getter
@Setter
public class ConfigurableOverviewFields {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  private OverviewFields field;

  @OneToOne(fetch = FetchType.LAZY)
  private EnvironmentOverviewFields environmentOverviewFields;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ConfigurableOverviewFieldsEnum type;

  @Column
  private Long parameterId;

  public ConfigurableOverviewFields(EnvironmentOverviewFields environmentOverviewFields, OverviewFields field,
      ConfigurableOverviewFieldsEnum type,
      Long parameterId) {
    this.environmentOverviewFields = environmentOverviewFields;
    this.field = field;
    this.type = type;
    this.parameterId = parameterId;
  }

  public ConfigurableOverviewFields() {
  }
}
