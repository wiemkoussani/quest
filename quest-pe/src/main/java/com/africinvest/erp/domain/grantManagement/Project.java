package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Getter
@Setter
public class Project {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String declarationDepositCertificateNumber;

  @ManyToOne
  private Parameter sector;

  @ManyToOne
  private Parameter activity;

  @ManyToOne
  private Parameter natureOfInvestment;

  @ManyToOne
  private OtherGovernorate governorate;

  @ManyToOne
  private Delegation delegation;

  @Column
  private Double approvedInvestmentCost;

  @Column
  private Double occupationsNumber;

  @Column
  private Double grantAmount;

  @Column
  private Date activityStartDate;

  @Column
  private Double investmentProcessProgressPercentage;

  @Column
  private Double investmentProcessProgressPercentageCalculated;

  @ManyToOne
  private Company company;

  @ManyToOne
  private Contact promoter;


}
