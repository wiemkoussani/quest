package com.africinvest.erp.domain.loan;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.enumerations.LoanType;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@Getter
@Setter
@NamedEntityGraph(name = "Loan.detail",
    attributeNodes = {
        @NamedAttributeNode("beneficiary"),
        @NamedAttributeNode("lender")
    })
public class Loan {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true)
  private String name;

  @Column
  private Double amount;

  @Column
  private Integer duration;

  @Column
  private Double ratePercentage;

  @Column
  private Integer periodicity;

  @Column
  private LoanType type;

  @Column
  private Date signatureDate;

  @Column
  private Date firstPayDate;

  @Column
  private Date maturityDate;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "beneficiary_id")
  private AfricinvestEntity beneficiary;

  @Column(columnDefinition = "TEXT")
  private String comment;

  @OneToMany(targetEntity = LoanPortion.class, mappedBy = "loan")
  @NotAudited
  private List<LoanPortion> portions;

  @Column
  private Double totalInterests;

  @Column(columnDefinition = "boolean default false")
  private boolean capitalizedInterest;

  @ManyToOne
  private Currency currency;

  @ManyToOne
  private SPV spv;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private Fund fund;


  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "lender_id")
  private AfricinvestEntity lender;

  @Column(columnDefinition = "boolean default false")
  private boolean convertible;

  @Column
  private boolean generateCashflow;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private LoanCategoryEnum category;

  @OneToOne
  private SubmittedForm submittedForm;

  private Integer gracePeriod;

  private boolean regularPayment;

  private boolean datesEffectCalculation;

  private boolean interestCapitalization;

  public Loan() {
    this.portions = new ArrayList<LoanPortion>();
    this.gracePeriod = 0;
  }

}
