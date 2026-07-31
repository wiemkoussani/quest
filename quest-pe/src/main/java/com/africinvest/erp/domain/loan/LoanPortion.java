package com.africinvest.erp.domain.loan;

import com.africinvest.erp.domain.receivable.Receivable;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class LoanPortion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date repaymentDate;

  @Column
  private Double restCapital;

  @Column
  private Double principal;

  @Column
  private Double periodCoeff;

  @Column
  private Double interestRate;

  @Column
  private Double interests;

  @Column
  private Double interestsCapitalization;

  @Column
  private Double totalRepayment;

  @Column
  private Double totalInterests;

  @ManyToOne
  private Loan loan;

  @OneToOne(targetEntity = Receivable.class)
  private Receivable receivable;

  public LoanPortion() {
  }
}
