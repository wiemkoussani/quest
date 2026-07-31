package com.africinvest.erp.domain.positionFieldsConfig;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Getter
@Setter
@NoArgsConstructor
public class PositionFieldsTransactionConfig {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "transactionNature_id", nullable = false)
  private InvestementCashflowType transactionNature;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "cashflowPositionsLinks_id")
  private List<CashflowPositionFieldsLink> cashflowPositionFieldsLinks;

  public PositionFieldsTransactionConfig(InvestementCashflowType transactionNature,
      List<CashflowPositionFieldsLink> cashflowPositionFieldsLinks) {
    this.transactionNature = transactionNature;
    this.cashflowPositionFieldsLinks = cashflowPositionFieldsLinks;
  }
}
