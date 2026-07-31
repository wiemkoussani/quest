package com.africinvest.erp.domain.commons;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.SequenceGenerator;
import lombok.Getter;
import lombok.Setter;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Getter
@Setter
public class EmailParams {

  @Id
  @GeneratedValue(
      generator = "EmailParamsSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "EmailParamsSequence",
      allocationSize = 10
  )
  protected Long id;
}
