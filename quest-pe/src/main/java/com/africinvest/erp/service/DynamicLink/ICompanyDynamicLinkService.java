package com.africinvest.erp.service.DynamicLink;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import java.util.Optional;
import java.util.Set;

public interface ICompanyDynamicLinkService {

  DynamicLink findSavedDynamicLink(Long summaryId, Long companyId, String linkType, String linkSubType, String typeIdentifier);

  void saveCompanyToCompanyDynamicLink(Company relatedCompany, AfricinvestEntitySummary companyEntity,
      String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType africinvestEntityEnumType,
      String typeIdentifier);

  void saveDealCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, String linkType,
      String linkSubtype, String typeIdentifier);

  public void deleteCompanyDynamicLinks(Company company, AfricinvestEntitySummary summary, String linkSubtype);

  public void deleteCompanyDynamicLinksWithLinkType(Company company, AfricinvestEntitySummary summary, String linkType);

  void saveFundraisingToCompanyDynamicLinks(AfricinvestEntitySummary summary, FundRaising fundRaising,
      AfricinvestEntitySummary userEntity, String linkType,
      String linkSubtype, String typeIdentifier);

  Set<DynamicLinkDto> getCompanyLinks(Long companyId) throws CompanyNotFoundException;

  void createDynamicLinkForParentGroup(Company savedCompany);

  void createDynamicLinkForCurrentCompany(Optional<AfricinvestEntitySummary> companyEntityOptional,
      Optional<Company> parentGroupCompany);

  void deleteRecentLinkIfExistForCurrentCompany(Optional<AfricinvestEntitySummary> companyEntityOptional);

  void deleteRecentLinkIfExistForParentCompany(Company savedCompany);

  void deleteRemovedContactsDynamicLinks(CompanyDetailsDto companyDetails, Company originalCompany);

  void updateCompanyDynamicLinks(Company savedCompany);
}
