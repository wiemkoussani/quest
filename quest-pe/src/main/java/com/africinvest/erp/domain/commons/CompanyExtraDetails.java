package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.company.Company;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyExtraDetails extends ExtraDetails implements Serializable {

  private Long companyLogo;
  private String country;
  private String companySector;
  private String businessDescription;
  private String companyDescription;

  public CompanyExtraDetails(Long companyLogo, String country, String companySector, String businessDescription,
      String companyDescription) {
    this.companyLogo = companyLogo;
    this.country = country;
    this.companySector = companySector;
    this.businessDescription = businessDescription;
    this.companyDescription = companyDescription;
  }

  public CompanyExtraDetails(Company company) {
    if (company != null) {
      this.companyLogo = (company.getCompanyLogo() != null) ? company.getCompanyLogo().getId() : null;
      this.country = (company.getFullAddress()!=null && company.getFullAddress().getCountry() != null ) ? company.getFullAddress().getCountry().getGenericName() : null;
      this.companySector =
          (company.getCompanySector() != null && !company.getCompanySector().isEmpty()) ? company.getCompanySector().get(0).getGenericName()
              : null;
      this.businessDescription = company.getBusinessDescription();
      this.companyDescription = company.getDescription();
    }
  }
}
