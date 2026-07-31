package com.africinvest.erp.domain.fund;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class SubFund {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Integer releaseYear;

  @Column
  private Double releasedAmount;

  @Column
  private Double reimbursedAmount;

  @Column
  private Date usageEndDate;

  @Column
  private Date alertLaunchStartDate;

  @Column
  private Date repaymentStartDate;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;
  @Column
  private BigDecimal regulatoryMinEmploymentAmount;
  @Column
  private BigDecimal regulatoryEffectiveEmploymentAmount;
  @Column
  private BigDecimal regulatoryEffectiveEmploymentRatio;
  @Column
  private BigDecimal regulatoryRemainingToInvestAmount;
  @Column
  private BigDecimal fiscalMinEmploymentAmount;
  @Column
  private BigDecimal fiscalEffectiveEmploymentAmount;
  @Column
  private BigDecimal fiscalEffectiveEmploymentRatio;
  @Column
  private BigDecimal fiscalRemainingToInvestAmount;
  @Column
  private BigDecimal offCatalogMaxEmploymentAmount;
  @Column
  private BigDecimal offCatalogEffectiveEmploymentAmount;
  @Column
  private BigDecimal offCatalogEffectiveEmploymentRatio;
  @Column
  private BigDecimal offCatalogRemainingAvailableAmount;
  @Column
  private BigDecimal freeMaxEmploymentAmount;
  @Column
  private BigDecimal freeEffectiveEmploymentAmount;
  @Column
  private BigDecimal freeEffectiveEmploymentRatio;
  @Column
  private BigDecimal freeRemainingAvailableAmount;
  @Column
  private BigDecimal ocaMaxEmploymentAmount;
  @Column
  private BigDecimal ocaEffectiveEmploymentAmount;
  @Column
  private BigDecimal ocaEffectiveEmploymentRatio;
  @Column
  private BigDecimal ocaRemainingAvailableAmount;
  @Column
  private BigDecimal ocaCatalogMaxEmploymentAmount;
  @Column
  private BigDecimal ocaCatalogEffectiveEmploymentAmount;
  @Column
  private BigDecimal ocaCatalogEffectiveEmploymentRatio;
  @Column
  private BigDecimal ocaCatalogRemainingAvailableAmount;
  @ManyToOne
  private Fund fund;

  public void setUsageEndDate(Date usageEndDate) {
    this.usageEndDate = usageEndDate;

    if (usageEndDate != null) {
      Calendar cal = Calendar.getInstance();
      cal.setTime(usageEndDate);
      cal.add(Calendar.YEAR, -1);
      this.alertLaunchStartDate = cal.getTime();
    } else {
      this.alertLaunchStartDate = null;
    }
  }


}
