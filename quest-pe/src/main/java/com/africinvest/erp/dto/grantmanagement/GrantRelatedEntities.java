package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.grantManagement.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GrantRelatedEntities {

  private Company company;
  private Project project;
  private Contact promoter;
  private InvestmentPlan investmentPlan;
  private FinancialPlan financialPlan;
  private List<Document> documents;
  private FtiGrant ftiGrant;
  private RegionalDevelopmentGrant regionalDevelopmentGrant;
  private EconomicPerformance economicPerformance;
  private EconomicSectors economicSectors;
  private PrioritySectors prioritySectors;
  private SustainableDevelopment sustainableDevelopment;
  private NationalInterestProject nationalInterestProject;

  public GrantRelatedEntities(Company company, Project project, Contact promoter, InvestmentPlan investmentPlan, FinancialPlan financialPlan, List<Document> documents) {
    this.company = company;
    this.project = project;
    this.promoter = promoter;
    this.investmentPlan = investmentPlan;
    this.financialPlan = financialPlan;
    this.documents = documents;
  }

  public GrantRelatedEntities(Company company, Project project, Contact promoter, FtiGrant ftiGrant, RegionalDevelopmentGrant regionalDevelopmentGrant, EconomicPerformance economicPerformance, EconomicSectors economicSectors, PrioritySectors prioritySectors, SustainableDevelopment sustainableDevelopment, NationalInterestProject nationalInterestProject) {
    this.company = company;
    this.project = project;
    this.promoter = promoter;
    this.ftiGrant = ftiGrant;
    this.regionalDevelopmentGrant = regionalDevelopmentGrant;
    this.economicPerformance = economicPerformance;
    this.economicSectors = economicSectors;
    this.prioritySectors = prioritySectors;
    this.sustainableDevelopment = sustainableDevelopment;
    this.nationalInterestProject = nationalInterestProject;
  }
}
