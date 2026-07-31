package com.africinvest.erp.service.impl.DynamicLink;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.InvestorNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.repository.fund.FundContactsRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IInvestorDynamicLinkService;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class InvestorDynamicLinkServiceImpl implements IInvestorDynamicLinkService {

  private final DynamicLinkRepository dynamicLinkRepo;
  private final ContactRepository contactRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final CompanyRepository companyRepository;
  private final InvestorRepository investorRepository;
  private final ICompanyDynamicLinkService iCompanyDynamicLinkService;
  private final FundContactsRepository fundContactsRepository;
  private final StakeholderRepository stakeholderRepository;

  public DynamicLink findSavedDynamicLink(Long summaryId, Long investorId, String linkType, String linkSubType, String typeIdentifier) {
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndInvestor_IdAndLinkTypeAndLinkSubTypeAndTypeIdentifier(
            summaryId,
            investorId,
            linkType,
            linkSubType,
            typeIdentifier);
    return savedDynamicLink;
  }

  public void saveInvestorToCompanyDynamicLink(Investor investor,
      AfricinvestEntitySummary entitySummary,
      String linkType,
      String linkSubType,
      String entityName,
      AfricinvestEntityEnumType entityType,
      String typeIdentifier) {
    DynamicLink dynamicLink =
        new DynamicLink(
            investor,
            entitySummary,
            linkType,
            linkSubType,
            entityName,
            entityType,
            typeIdentifier);

    dynamicLinkRepo.save(dynamicLink);
  }

  @Override
  public void saveDealInvestorDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, String linkType,
      String linkSubtype, String typeIdentifier) {

    Investor relatedInvestor = investorRepository.findById(summary.getId()).get();
    String investorName = "";
    if (relatedInvestor.getEntitySubType().equals("Vehicle")) {
      investorName = ((InvestorVehicle) relatedInvestor).getParentInvestor().getSummary().getName();
    } else {
      investorName = relatedInvestor.getInvestorEntity().getName();
    }

    DynamicLink savedDynamicLink = iCompanyDynamicLinkService.findSavedDynamicLink(
        summary.getId(),
        company.getId(),
        linkType,
        linkSubtype,
        typeIdentifier
    );

    DynamicLink savedCompanyDynamicLink = findSavedDynamicLink(
        company.getId(),
        summary.getId(),
        linkType,
        linkSubtype,
        typeIdentifier
    );

    if (savedCompanyDynamicLink == null) {
      saveInvestorToCompanyDynamicLink(
          relatedInvestor,
          companyEntity,
          linkType,
          linkSubtype,
          investorName,
          AfricinvestEntityEnumType.INVESTOR,
          typeIdentifier
      );
    }

    if (savedDynamicLink == null) {
      iCompanyDynamicLinkService.saveCompanyToCompanyDynamicLink(
          company,
          summary,
          linkType,
          linkSubtype,
          company.getName(),
          AfricinvestEntityEnumType.DEAL,
          typeIdentifier
      );
    }
  }

  @Override
  public void deleteDealInvestorDynamicLinks(Company company, AfricinvestEntitySummary summary, String linkSubtype) {
    dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(company.getId(), summary.getId(), linkSubtype);
    dynamicLinkRepo.deleteByInvestor_IdAndEntitySummary_IdAndLinkSubType(summary.getId(), company.getId(), linkSubtype);
  }

  @Override
  public void deleteDealInvestorDynamicLinksWithLinkType(Company company, AfricinvestEntitySummary summary, String linkType) {
    dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkType(company.getId(), summary.getId(), linkType);
    dynamicLinkRepo.deleteByInvestor_IdAndEntitySummary_IdAndLinkType(summary.getId(), company.getId(), linkType);
  }

  public void saveInvestorContactDynamicLinks(AfricinvestEntitySummary summary, Investor investor, AfricinvestEntitySummary investorEntity,
      String linkType, String linkSubType, String entity, String typeIdentifier) {
    Contact contact = contactRepository.findById(summary.getId()).get();
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndInvestor_IdAndLinkTypeAndTypeIdentifier(
            summary.getId(),
            investor.getId(),
            linkType,
            typeIdentifier);

    DynamicLink savedInvestorDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndContact_IdAndLinkTypeAndTypeIdentifier(
            investor.getId(),
            summary.getId(),
            linkType,
            typeIdentifier);

    if (savedInvestorDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              contact,
              investorEntity,
              linkType,
              linkSubType,
              contact.getFullName(),
              AfricinvestEntityEnumType.CONTACT,
              typeIdentifier);

      dynamicLinkRepo.save(dynamicLink);
    }

    if (savedDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              investor,
              summary,
              linkType,
              linkSubType,
              entity,
              AfricinvestEntityEnumType.INVESTOR,
              typeIdentifier);
      dynamicLinkRepo.save(dynamicLink);
    }
  }

  public void saveInvestorCompanyDynamicLinks(AfricinvestEntitySummary summary, Investor investor, AfricinvestEntitySummary investorEntity,
      String linkType, String linkSubType, String entity, String typeIdentifier) {
    Company relatedCompany = companyRepository.findById(summary.getId()).get();
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndInvestor_IdAndLinkTypeAndTypeIdentifier(
            summary.getId(),
            investor.getId(),
            linkType,
            typeIdentifier);

    DynamicLink savedCompanyDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
            investor.getId(),
            summary.getId(),
            linkType,
            typeIdentifier);

    if (savedCompanyDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              relatedCompany,
              investorEntity,
              linkType,
              linkSubType,
              relatedCompany.getName(),
              AfricinvestEntityEnumType.COMPANY,
              typeIdentifier);

      dynamicLinkRepo.save(dynamicLink);
    }

    if (savedDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              investor,
              summary,
              linkType,
              linkSubType,
              entity,
              AfricinvestEntityEnumType.INVESTOR,
              typeIdentifier);
      dynamicLinkRepo.save(dynamicLink);
    }
  }

  @Override
  public void saveInvestorPlacementAgentDynamicLinks(Investor investor, InvestorDto investorDto) {
    if (investor != null && investor.getPlacementAgent() != null && !investor.getPlacementAgent().isEmpty()) {
      AfricinvestEntitySummary investorEntity = africinvestEntitySummaryRepository.findById(investor.getId()).get();
      for (AfricinvestEntity africinvestEntity : investor.getPlacementAgent()) {
        AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(africinvestEntity.getId()).get();
        if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
          savePlacementAgentContactDynamicLinks(summary, investor, investorEntity, investorDto);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
          savePlacementAgentCompanyDynamicLinks(summary, investor, investorEntity, investorDto);
        }
      }
    }
  }

  @Override
  public void saveInvestorDynamicLinks(Investor investor, InvestorDto investorDto) {
    if (investor != null && investor.getInvestorEntity() != null) {
      AfricinvestEntitySummary investorEntity = africinvestEntitySummaryRepository.findById(investor.getId()).get();

      AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(investor.getInvestorEntity().getId()).get();
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        saveInvestorContactDynamicLinks(summary, investor, investorEntity, investorDto);
      } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        saveInvestorCompanyDynamicLinks(summary, investor, investorEntity, investorDto);
      }

    }
  }

  public void savePlacementAgentContactDynamicLinks(AfricinvestEntitySummary summary, Investor investor,
      AfricinvestEntitySummary investorEntity, InvestorDto investorDto) {
    saveInvestorContactDynamicLinks(summary, investor, investorEntity,
        LinkTypeScopeEnum.INVESTOR_KEY_CONTACT.getLabelKey(),
        LinkTypeEnum.INVESTOR_PLACEMENT_AGENT.getLabelKey(), investorDto.getInvestorEntity().getName(),
        DynamicLinkTypeIdentifierEnum.INVESTOR_KEY_CONTACT.getLabelKey());
  }

  public void savePlacementAgentCompanyDynamicLinks(AfricinvestEntitySummary summary, Investor investor,
      AfricinvestEntitySummary investorEntity, InvestorDto investorDto) {
    saveInvestorCompanyDynamicLinks(summary, investor, investorEntity,
        LinkTypeScopeEnum.INVESTOR_KEY_CONTACT.getLabelKey(), LinkTypeEnum.INVESTOR_PLACEMENT_AGENT.getLabelKey(),
        investorDto.getInvestorEntity().getName(), DynamicLinkTypeIdentifierEnum.INVESTOR_KEY_CONTACT.getLabelKey());
  }

  public void saveInvestorContactDynamicLinks(AfricinvestEntitySummary summary, Investor investor, AfricinvestEntitySummary investorEntity,
      InvestorDto investorDto) {
    saveInvestorContactDynamicLinks(summary, investor, investorEntity, LinkTypeScopeEnum.INVESTOR.getLabelKey(),
        null, investorDto.getInvestorEntity().getName(), DynamicLinkTypeIdentifierEnum.INVESTOR.getLabelKey());
  }

  public void saveInvestorCompanyDynamicLinks(AfricinvestEntitySummary summary, Investor investor, AfricinvestEntitySummary investorEntity,
      InvestorDto investorDto) {
    saveInvestorCompanyDynamicLinks(summary, investor, investorEntity,
        LinkTypeScopeEnum.INVESTOR.getLabelKey(), null,
        investorDto.getInvestorEntity().getName(), DynamicLinkTypeIdentifierEnum.INVESTOR.getLabelKey());
  }

  @Override
  public List<AfricinvestEntity> getOldPlacementAgents(Investor investor) {
    List<AfricinvestEntity> oldInvestorPlacementAgents = investor.getPlacementAgent();
    return oldInvestorPlacementAgents;
  }

  @Override

  public List<AfricinvestEntity> getOldPlacementAgentsDynamicLinksToBeRemoved(List<AfricinvestEntity> oldPlacementAgents,
      Investor investor) {
    List<AfricinvestEntity> placementAgentToBeSaved = investor.getPlacementAgent();
    List<Long> placementAgentToBeSavedDynamicLinksIds = placementAgentToBeSaved.stream().map(esg -> esg.getId()).toList();
    List<AfricinvestEntity> oldPlacementAgentsToRemove = oldPlacementAgents.stream()
        .filter(old -> !placementAgentToBeSavedDynamicLinksIds.contains(old.getId())).toList();
    return oldPlacementAgentsToRemove;
  }

  @Override
  public void deleteInvestorRemovedPlacementAgentsDynamicLink(Investor investor, List<AfricinvestEntity> oldPlacementAgentsToRemove) {
    List<Long> reponsablesIds = oldPlacementAgentsToRemove.stream().map(res -> res.getId()).toList();
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(reponsablesIds);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteDynamicLinks(investor, summary);
    }
  }

  public void deleteDynamicLinks(Investor investor, AfricinvestEntitySummary summary) {
    if (investor != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        dynamicLinkRepo.deleteByInvestor_IdAndEntitySummary_Id(investor.getId(), summary.getId());
        dynamicLinkRepo.deleteByContact_IdAndEntitySummary_Id(summary.getId(), investor.getId());

      } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        dynamicLinkRepo.deleteByInvestor_IdAndEntitySummary_Id(investor.getId(), summary.getId());
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_Id(summary.getId(), investor.getId());
      }
    }
  }

  @Override
  public Set<DynamicLinkDto> getInvestorLinks(Long investorId) throws InvestorNotFoundException {

    Investor investor = investorRepository.findById(investorId).orElse(null);
    if (investor == null) {
      throw new InvestorNotFoundException();
    }

    Set<DynamicLinkDto> result = new HashSet<>();

    this.addFundContactsLinksByInvestorId(investorId, result);
    this.addPlacementAgentLinks(investor, result);
    this.addOperationalContactLinks(investor, result);
    this.addStakeholderLinks(investor, result);

    return result;
  }

  private void addStakeholderLinks(Investor investor, Set<DynamicLinkDto> result) {
    // AUDITORS
    Set<AfricinvestEntity> companiesByAuditorId =
        companyRepository.findCompaniesByAuditorId(investor.getInvestorEntity().getId());
    companiesByAuditorId.forEach(
        company -> {
          DynamicLinkDto contactLinkDto = new DynamicLinkDto();
          contactLinkDto.setEntity(
              new AfricinvestEntityDto(
                  company.getId(),
                  company.getSummary().getName(),
                  AfricinvestEntityEnumType.COMPANY));
          contactLinkDto.setLinkType(LinkTypeEnum.AUDITOR.getParentLinkType().getLabelKey());
          contactLinkDto.setLinkSubType(LinkTypeEnum.AUDITOR.getLabelKey());
          result.add(contactLinkDto);
        });

    // DEAL SOURCES
    List<Stakeholder> stakeholders =
        stakeholderRepository.findAllByStakeholderInfo_Id(investor.getId());
    stakeholders.forEach(
        stakeholder -> {
          DynamicLinkDto contactLinkDto = new DynamicLinkDto();
          contactLinkDto.setEntity(
              new AfricinvestEntityDto(
                  stakeholder.getDeal().getId(),
                  stakeholder.getDeal().getDealName(),
                  AfricinvestEntityEnumType.DEAL));
          contactLinkDto.setLinkType(LinkTypeEnum.DEAL_SOURCE.getParentLinkType().getLabelKey());
          contactLinkDto.setLinkSubType(LinkTypeEnum.DEAL_SOURCE.getLabelKey());
          result.add(contactLinkDto);
        });
  }

  public void addFundContactsLinksByInvestorId(Long investorId, Set<DynamicLinkDto> result) {
    List<FundContacts> contactFunds = fundContactsRepository.findAllByInvestorId(investorId);
    contactFunds.forEach(
        contactFund -> {
          String fundName = contactFund.getFund().getName();
          saveFundGovernanceDynamicLink(contactFund
              .getFundRaising(), LinkTypeEnum.FUNDRAISING, fundName, result);
          saveFundGovernanceDynamicLink(contactFund
              .getAdministration(), LinkTypeEnum.ADMINISTRATION, fundName, result);
          saveFundGovernanceDynamicLink(contactFund
              .getLegal(), LinkTypeEnum.LEGAL, fundName, result);
          saveFundGovernanceDynamicLink(contactFund
              .getMonitoring(), LinkTypeEnum.MONITORING, fundName, result);
          saveFundGovernanceDynamicLink(contactFund
              .getAcMember(), LinkTypeEnum.AC_MEMBER, fundName, result);
          saveFundGovernanceDynamicLink(contactFund
              .getSignatory(), LinkTypeEnum.SIGNATORY, fundName, result);
          saveFundGovernanceDynamicLink(contactFund
              .getCapitalCalls(), LinkTypeEnum.CAPITAL_CALLS, fundName, result);
          saveFundGovernanceDynamicLink(contactFund
              .getProxyAcMember(), LinkTypeEnum.PROXY_AC_MEMBER, fundName, result);
        });
  }

  public void saveFundGovernanceDynamicLink(List<Contact> contacts, LinkTypeEnum linkSubType, String fundName,
      Set<DynamicLinkDto> result) {
    contacts
        .forEach(
            entity -> {
              DynamicLinkDto dynamicLinkDto = new DynamicLinkDto();
              dynamicLinkDto.setLinkType(LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey());
              dynamicLinkDto.setLinkSubType(linkSubType.getLabelKey());
              dynamicLinkDto.setEntity(
                  new AfricinvestEntityDto(
                      null,
                      fundName + " - " + entity.getFullName(),
                      AfricinvestEntityEnumType.FUND_CONTACT));

              result.add(dynamicLinkDto);
            });
  }

  public void addPlacementAgentLinks(Investor investor, Set<DynamicLinkDto> result) {
    investor
        .getPlacementAgent()
        .forEach(
            placementAgent -> {
              DynamicLinkDto dynamicLinkDto = new DynamicLinkDto();
              dynamicLinkDto.setLinkType(LinkTypeScopeEnum.INVESTOR_KEY_CONTACT.getLabelKey());
              dynamicLinkDto.setLinkSubType(LinkTypeEnum.INVESTOR_PLACEMENT_AGENT.getLabelKey());
              dynamicLinkDto.setEntity(
                  new AfricinvestEntityDto(
                      null,
                      placementAgent.getSummary().getName(),
                      AfricinvestEntityEnumType.CONTACT));

              result.add(dynamicLinkDto);
            });
  }

  public void addOperationalContactLinks(Investor investor, Set<DynamicLinkDto> result) {
    AfricinvestEntitySummary investorEntity = investor.getInvestorEntity();
    if (investorEntity == null
        || investor.getInvestorEntityType() == null
        || !investor.getInvestorEntityType().equals(AfricinvestEntityEnumType.COMPANY)) {
      return;
    }

    List<Contact> employees =
        contactRepository.findByEmployerShortcutIdIn(
            Collections.singletonList(investorEntity.getId()));

    employees.stream()
        .map(
            employee -> {
              DynamicLinkDto dynamicLinkDto = new DynamicLinkDto();
              dynamicLinkDto.setLinkType(LinkTypeScopeEnum.INVESTOR_KEY_CONTACT.getLabelKey());
              dynamicLinkDto.setLinkSubType(LinkTypeEnum.OPERATIONAL.getLabelKey());
              dynamicLinkDto.setEntity(
                  new AfricinvestEntityDto(
                      null, employee.getSummary().getName(), AfricinvestEntityEnumType.CONTACT));
              return dynamicLinkDto;
            })
        .forEach(result::add);
  }

}
