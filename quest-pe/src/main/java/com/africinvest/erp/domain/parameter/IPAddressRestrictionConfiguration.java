package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.IPRestrictionStrategyEnum;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class IPAddressRestrictionConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private IPRestrictionStrategyEnum strategy;

  @ElementCollection
  @CollectionTable
  private List<String> selectedAddress;

  public IPAddressRestrictionConfiguration() {
    this.selectedAddress = new ArrayList<String>();
  }
}
