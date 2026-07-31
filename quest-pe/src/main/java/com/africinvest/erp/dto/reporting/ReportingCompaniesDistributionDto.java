package com.africinvest.erp.dto.reporting;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportingCompaniesDistributionDto {

  private String name;

  private Integer nbOfInPortfolioCompanies;

  private Integer nbOfExitedCompanies;

  private List<ReportingCompaniesDistributionDto> nodes;

  public ReportingCompaniesDistributionDto() {
    this.nodes = new ArrayList<ReportingCompaniesDistributionDto>();
  }

  public ReportingCompaniesDistributionDto(String name, Company company) {
    this();
    this.name = name;
    this.nbOfExitedCompanies =
        company.getDynamicCompanyStatus().equals(CompanyDynamicStatusEnum.EXITED) ? 1 : 0;
    this.nbOfInPortfolioCompanies =
        company.getDynamicCompanyStatus().equals(CompanyDynamicStatusEnum.IN_PORTFOLIO)
            ? 1
            : 0;
  }

  public ReportingCompaniesDistributionDto(String name,
      ReportingCompaniesDistributionDto companyStat) {
    this();
    this.name = name;
    this.nbOfExitedCompanies = companyStat.getNbOfExitedCompanies();
    this.nbOfInPortfolioCompanies = companyStat.getNbOfInPortfolioCompanies();
  }

  public void addToNbOfCompanies(ReportingCompaniesDistributionDto companyDistribution) {
    this.nbOfExitedCompanies += companyDistribution.getNbOfExitedCompanies();
    this.nbOfInPortfolioCompanies += companyDistribution.getNbOfInPortfolioCompanies();
  }

  public void addToNodes(ReportingCompaniesDistributionDto companyDistribution) {
    this.nodes.add(companyDistribution);
  }

}
