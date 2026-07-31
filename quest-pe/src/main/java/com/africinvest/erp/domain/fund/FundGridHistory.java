package com.africinvest.erp.domain.fund;

import com.africinvest.utils.annotations.RuleField;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class FundGridHistory implements Serializable {

  @Id
  private Long id;

  private Double distributed;

  private Double dpi;

  private Double paidIn;

  private Double residualValue;

  private Double rvpi;

  private Double tvpi;

  private Double grossIrr;

  private Double grossMoic;

  private Double investedCapital;

  private Double netIrr;
  @RuleField(show = false)
  private Double realizedValue;
  @RuleField(show = false)
  private Double totalValue;

  private Double totalCommitment;

  private Double unrealizedValue;

  private Double realizedPtfGL;

  private Double unrealizedPtfGL;

  private Double nav;
  private Date calculationDate;

  @ManyToOne
  private Fund fund;

  private String regulatoryMinEmploymentRatio;
  private BigDecimal regulatoryMinEmploymentAmount;
  private BigDecimal regulatoryEffectiveEmploymentAmount;
  private BigDecimal regulatoryEffectiveEmploymentRatio;
  private BigDecimal regulatoryRemainingToInvestAmount;


  private String fiscalMinEmploymentRatio;
  private BigDecimal fiscalMinEmploymentAmount;
  private BigDecimal fiscalEffectiveEmploymentAmount;
  private BigDecimal fiscalEffectiveEmploymentRatio;
  private BigDecimal fiscalRemainingToInvestAmount;


  private String offCatalogMaxEmploymentRatio;
  private BigDecimal offCatalogMaxEmploymentAmount;
  private BigDecimal offCatalogEffectiveEmploymentAmount;
  private BigDecimal offCatalogEffectiveEmploymentRatio;
  private BigDecimal offCatalogRemainingAvailableAmount;


  private String freeMaxEmploymentRatio;
  private BigDecimal freeMaxEmploymentAmount;
  private BigDecimal freeEffectiveEmploymentAmount;
  private BigDecimal freeEffectiveEmploymentRatio;
  private BigDecimal freeRemainingAvailableAmount;


  private String ocaMaxEmploymentRatio;
  private BigDecimal ocaMaxEmploymentAmount;
  private BigDecimal ocaEffectiveEmploymentAmount;
  private BigDecimal ocaEffectiveEmploymentRatio;
  private BigDecimal ocaRemainingAvailableAmount;


  private String ocaCatalogMaxEmploymentRatio;
  private BigDecimal ocaCatalogMaxEmploymentAmount;
  private BigDecimal ocaCatalogEffectiveEmploymentAmount;
  private BigDecimal ocaCatalogEffectiveEmploymentRatio;
  private BigDecimal ocaCatalogRemainingAvailableAmount;
}
