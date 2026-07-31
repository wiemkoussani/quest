package com.africinvest.erp.domain.formBuilder;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Setter
@Getter
@Audited
@NoArgsConstructor
public class SingularValue {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT")
  private String value;

  public SingularValue(String value) {
    this.value = value;
  }
}
