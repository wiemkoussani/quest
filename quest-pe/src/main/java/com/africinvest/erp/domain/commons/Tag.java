package com.africinvest.erp.domain.commons;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Tag extends AfricinvestEntity {

  private String value;

  public Tag() {
    super();
    // TODO Auto-generated constructor stub
  }

  public Tag(String value) {
    super();
    this.value = value;
  }

}
