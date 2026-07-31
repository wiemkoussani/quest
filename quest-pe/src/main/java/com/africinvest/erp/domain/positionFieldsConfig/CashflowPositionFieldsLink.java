package com.africinvest.erp.domain.positionFieldsConfig;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.position.PositionFields;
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
public class CashflowPositionFieldsLink {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(nullable = false)
  private CashflowFields cashflowField;

  @ManyToOne
  @JoinColumn(nullable = false)
  private PositionFields positionField;

  @Enumerated(EnumType.STRING)
  private PositionLinkTypeEnum positionLinkTypeEnum;

  @Enumerated(EnumType.STRING)
  private PositionFormulaEnum positionFormulaEnum;

  public CashflowPositionFieldsLink(CashflowFields cashflowField, PositionFields positionField, PositionLinkTypeEnum positionLinkTypeEnum) {
    this.cashflowField = cashflowField;
    this.positionField = positionField;
    this.positionLinkTypeEnum = positionLinkTypeEnum;
  }

  public CashflowPositionFieldsLink(CashflowFields cashflowField, PositionFields positionField, PositionLinkTypeEnum positionLinkTypeEnum,
      PositionFormulaEnum positionFormulaEnum) {
    this.cashflowField = cashflowField;
    this.positionField = positionField;
    this.positionLinkTypeEnum = positionLinkTypeEnum;
    this.positionFormulaEnum = positionFormulaEnum;
  }
}
