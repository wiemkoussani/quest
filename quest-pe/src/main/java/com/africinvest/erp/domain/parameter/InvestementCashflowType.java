package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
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
public class InvestementCashflowType {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column
  private String code;

  @Column
  private String description;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private CashflowInstrumentEnum instrument;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private InstrumentTypeEnum instrumentType;

  @Column
  private Long sign;

  @Column
  private CashflowTypeEnum type;

  @Column
  private Integer sortRank;

  @Column(name = "defaultValue", columnDefinition = "boolean default false")
  private boolean defaultValue = false;

  @Column
  private String investmentValueExpression;

  @Column
  private String amountInFcyEquivalent;

  public InvestementCashflowType(boolean active, String code, String description, CashflowInstrumentEnum instrument,
      InstrumentTypeEnum instrumentType, Long sign, boolean defaultValue, CashflowTypeEnum type) {
    this.active = active;
    this.code = code;
    this.description = description;
    this.instrument = instrument;
    this.instrumentType = instrumentType;
    this.sign = sign;
    this.defaultValue = defaultValue;
    this.type = type;
  }
}
