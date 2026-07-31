package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.company.AffiliateDto;

import java.util.List;

public interface ICompanyAffiliateService {

  AffiliateDto saveAffiliateByEntity(Long entityId, AffiliateDto affiliateDto,
      boolean... throughDeal);

  void saveDealAffiliatesInvestorDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity, Company company);

  void saveDealAffiliatesFundDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity, Company company);

  void saveDealAffiliatesCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity);

  void saveDealAffiliatesContactDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity);

  List<AffiliateDto> getAffiliatesByEntity(Long entityId, Integer revisionId,
                                           boolean... throughDeal);

  void deleteAffiliate(Long id);
}
