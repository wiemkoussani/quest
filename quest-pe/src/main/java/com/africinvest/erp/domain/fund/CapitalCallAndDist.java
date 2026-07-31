package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Audited
@Entity
@Getter
@Setter
public class CapitalCallAndDist implements OwnedEntityDealOrFundRelated {

  @Column
  private double amount;

  @Column
  private Date creationDate;

  @Column
  private Date date;

  @Column(columnDefinition = "TEXT")
  private String description;

  @ManyToOne
  private Fund fund;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private Investor investor;

  @ManyToOne
  @JoinColumn(name = "investorCfType_id")
  private InvestorCashflowType typeCashflow;

  @NotAudited
  @ManyToOne
  private LoanPortion loanPortion;

  @ManyToOne
  private Loan loan;

  @OneToOne
  private Currency currency;

  private double amountSecondary;

  @ManyToOne
  private SubFund subFund;

  @ManyToOne
  private FundShareholding fundShareholding;

  public double getSignedAmount() {
    return amount * getSign();
  }

  public int getSign() {
    return this.getTypeCashflow().getSign().intValue();
  }

  public boolean isCapitalCall() {
    return this.typeCashflow.getType().equals(InvestorCashflowTypeEnum.CAPITAL_CALL);
  }

  public boolean isDistribution() {
    return this.typeCashflow.getType().equals(InvestorCashflowTypeEnum.DISTRIBUTION)
        || this.typeCashflow.getType()
        .equals(InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS);
  }

  public boolean isResidualValue() {
    return this.typeCashflow.getType().equals(InvestorCashflowTypeEnum.RESIDUAL_VALUE);
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    return null;
  }

  @Override
  public List<Deal> getDeals() {
    return null;
  }

  @Override
  public List<Fund> getFunds() {
    List<Fund> funds = new ArrayList<>();
    if (fund != null) {
      funds.add(fund);
    }
    return funds;
  }
}
