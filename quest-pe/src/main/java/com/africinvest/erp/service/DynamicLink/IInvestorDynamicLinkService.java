package com.africinvest.erp.service.DynamicLink;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.exception.InvestorNotFoundException;
import java.util.List;
import java.util.Set;

public interface IInvestorDynamicLinkService {

  public void saveDealInvestorDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, String linkType,
      String linkSubtype, String typeIdentifier);

  public void deleteDealInvestorDynamicLinks(Company company, AfricinvestEntitySummary summary, String linkSubtype);

  public void deleteDealInvestorDynamicLinksWithLinkType(Company company, AfricinvestEntitySummary summary, String linkType);

  void saveInvestorPlacementAgentDynamicLinks(Investor investor, InvestorDto investorDto);

  void saveInvestorDynamicLinks(Investor investor, InvestorDto investorDto);

  Set<DynamicLinkDto> getInvestorLinks(Long investorId) throws InvestorNotFoundException;

  List<AfricinvestEntity> getOldPlacementAgents(Investor investorDom);

  List<AfricinvestEntity> getOldPlacementAgentsDynamicLinksToBeRemoved(List<AfricinvestEntity> oldPlacementAgents, Investor investor);

  void deleteInvestorRemovedPlacementAgentsDynamicLink(Investor investorDom,
      List<AfricinvestEntity> oldPlacementAgentsDynamicLinksToBeRemoved);
}
