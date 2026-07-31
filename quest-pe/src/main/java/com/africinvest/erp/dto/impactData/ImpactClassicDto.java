package com.africinvest.erp.dto.impactData;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactClassicDto extends ImpactDataDto {

  private Double amountInvestedInTraining;

  private Double amountOfWagesPaid;

  private Double averageAnnualSalary;

  private Double exports;

  private Double imports;

  private Integer numberOfEmployeesReceivedTraining;

  private Integer numberOfDirectJobs;

  private Integer numberOfPermanentJobs;

  private Integer numberOfPartTimeSeasonalJobs;

  private Integer numberOfWomenEmployed;

  private Integer numberOfManagementJobs;

  private Integer numberWomenHoldingManagerialPositions;

  private Integer numberOfWomenBoardCompany;

  private Integer numberEmployeesAgedGTFifty;

  private Integer numberEmployeesAgedLTThirty;

  private Integer numberOfDismissals;

  private Double taxesAndOtherPaymentsGovernment;

  private Double corporateTaxes;
}
