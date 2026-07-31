package com.africinvest.erp.service.dealAndCompany;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.dto.deal.StakeholderDto;
import com.africinvest.erp.dto.deal.StakeholdersByRoleDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import java.util.List;
import jakarta.transaction.Transactional;

public interface IDealCompanyStakeholdersService {

  List<StakeholdersByRoleDto> getDealStakeholders(Long dealId, Integer revisionId)
      throws DealNotFoundException;

  void removeStakeholder(Long stakeholderId, Long delaId);

  @Transactional
  StakeholderDto saveDealStakeholder(Long dealId, StakeholderDto dto) throws DealNotFoundException;

  void saveDealAffiliatesContactDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity, Stakeholder stakeholder);

  void saveDealAffiliatesCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity, Stakeholder stakeholder);

  void saveDealAffiliatesInvestorDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity, Stakeholder stakeholder);
}
