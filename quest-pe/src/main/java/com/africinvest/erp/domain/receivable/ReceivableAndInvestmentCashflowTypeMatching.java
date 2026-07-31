package com.africinvest.erp.domain.receivable;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.domain.parameter.Parameter;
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
public class ReceivableAndInvestmentCashflowTypeMatching {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id;

  @OneToOne
  private Parameter type;

  @OneToOne
  private InvestementCashflowType correspondantInvestmentCashflow;

  @OneToOne
  private InvestorCashflowType correspondantInvestorCashflow;

  @Column(columnDefinition = "boolean default false")
  private boolean payable;

  public ReceivableAndInvestmentCashflowTypeMatching() {

  }
}
