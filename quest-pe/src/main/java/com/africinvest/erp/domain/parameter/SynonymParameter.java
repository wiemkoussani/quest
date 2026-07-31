package com.africinvest.erp.domain.parameter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class SynonymParameter extends Parameter {

  @Column
  private String synonym;

}
