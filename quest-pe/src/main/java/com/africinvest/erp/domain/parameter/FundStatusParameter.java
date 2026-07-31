package com.africinvest.erp.domain.parameter;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Audited
public class FundStatusParameter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column(name = "value")
  private String value;

  @Column
  private Integer sortRank;

  @Column
  private boolean displayedInDealSnapshot;

  @Column(name = "defaultValue", columnDefinition = "boolean default false")
  private boolean defaultValue = false;

}
