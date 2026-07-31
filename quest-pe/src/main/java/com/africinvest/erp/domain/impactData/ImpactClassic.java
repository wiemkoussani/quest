package com.africinvest.erp.domain.impactData;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ImpactClassic extends ImpactData {

  @Column
  private Double amountInvestedInTraining;

  @Column
  private Double amountOfWagesPaid;

  @Column
  private Double averageAnnualSalary;

  @Column
  private Double exports;

  @Column
  private Double imports;

  @Column
  private Integer numberOfEmployeesReceivedTraining;

  @Column
  private Integer numberOfDirectJobs;

  @Column
  private Integer numberOfPermanentJobs;

  @Column
  private Integer numberOfPartTimeSeasonalJobs;

  @Column
  private Integer numberOfWomenEmployed;

  @Column
  private Integer numberOfManagementJobs;

  @Column
  private Integer numberWomenHoldingManagerialPositions;

  @Column
  private Integer numberOfWomenBoardCompany;

  @Column
  private Integer numberEmployeesAgedGTFifty;

  @Column
  private Integer numberEmployeesAgedLTThirty;

  @Column
  private Integer numberOfDismissals;

  @Column
  private Double taxesAndOtherPaymentsGovernment;

  @Column
  private Double corporateTaxes;
}
