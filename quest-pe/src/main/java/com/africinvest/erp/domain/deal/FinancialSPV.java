package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Currency;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class FinancialSPV {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Double capital;

  @Column
  private Double cashAndCashEquivalent;

  @Column
  private Date creationDate;

  @ManyToOne
  private Currency currency;

  @Column
  private Date date;

  @Column
  private Double debt;

  @Column
  private Double dividendRevenue;

  @OneToMany(targetEntity = Document.class, cascade = {CascadeType.ALL})
  private List<Document> documents = new ArrayList<Document>();

  @Column
  private Double financialCost;

  @Column
  private Double interestRevenue;

  @Column
  private Double investmentInDebt;

  @Column
  private Double investmentInEquity;

  @Column
  private Double netIncome;

  @Column
  private Double otherLiabilities;

  @Column
  private Double professionalFees;

  @Column
  private Double realizedUnrealizedCapitalGain;

  @Column
  private Double receivables;

  @Column
  private Double reserves;

  @ManyToOne
  private SPV spv;

  @Column
  private Double totalAsset;

  @Column
  private Double totalShareholdersFunds;

  @Column
  private Double totalShareholdersFundsAndLiabilities;

}
