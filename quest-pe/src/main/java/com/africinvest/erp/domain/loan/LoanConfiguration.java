package com.africinvest.erp.domain.loan;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

@Entity
@Audited
@Getter
@Setter
public class LoanConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private Parameter receivableDefaultType;

  @ManyToOne
  private Parameter payableDefaultType;

  @ManyToOne
  private InvestementCashflowType investementCashflowType;

  @ManyToOne
  private InvestorCashflowType investorCashflowType;

  @ManyToOne
  @JoinColumn(name = "loan_config_id")
  private InvestementCashflowType valuationCashflowType;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private LoanCategoryEnum loanCategory;

  public LoanConfiguration() {
  }
}
