package com.africinvest.erp.domain.financialInstrument.specificCharacteristics;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class Preference {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String preferentialDividends;

  private String preferentialLiquidity;

  private String otherPreferences;

  private String comments;
}
