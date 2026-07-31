package com.africinvest.erp.domain.esg;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class APSItem {

  private Boolean picked = false;
  @Column(columnDefinition = "TEXT")
  private String risk;
  @Column(columnDefinition = "TEXT")
  private String opportunity;

  public APSItem(Boolean picked, String risk, String opportunity) {
    this.picked = picked != null ? picked : false;
    this.risk = risk;
    this.opportunity = opportunity;
  }
}
