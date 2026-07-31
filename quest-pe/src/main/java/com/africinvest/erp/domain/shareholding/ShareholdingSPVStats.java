package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.domain.deal.SPV;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ShareholdingSPVStats {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private double shareCapital;

  @Column
  private double totalNbOfShares;

  @Column
  private double nominalValue;

  @Column
  private double remainingNumberOfshares;

  @OneToOne(targetEntity = SPV.class, mappedBy = "shareholdingSpvStats")
  private SPV spv;
}
