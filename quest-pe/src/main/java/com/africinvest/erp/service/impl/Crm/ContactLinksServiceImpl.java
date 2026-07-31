package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.committee.CommitteeMember;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.committee.CommitteeMemberRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.erp.repository.fund.FundContactsRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.shareholding.ShareholderRepository;
import com.africinvest.erp.service.Crm.IContactLinksService;
import com.africinvest.erp.service.Fund.IFundService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContactLinksServiceImpl implements IContactLinksService {

  private final ContactRepository contactRepository;
  private final ShareholderRepository shareholderRepository;
  private final InvestorRepository investorRepository;
  private final DealRepository dealRepository;
  private final CompanyRepository companyRepository;
  private final FundRepository fundRepository;
  private final SPVRepository spvRepository;
  private final StakeholderRepository stakeholderRepository;
  private final CommitteeMemberRepository committeeMemberRepository;
  private final FundContactsRepository fundContactsRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final IFundService fundService;
  private final ESGActionPlanRepository eSGActionPlanRepository;
  private final FicheESGRepository ficheESGRepository;

  @Override
  public Set<DynamicLinkDto> getAllContactLinks(Long id, Integer revisionId) {
    Contact contact = findContactFromRepository(id, revisionId);
    return getAllContactLinks(contact);
  }

  public Set<DynamicLinkDto> getAllContactLinks(Contact contact) {
    Set<DynamicLinkDto> result = new HashSet<>();

    this.getFundContactsLinksByContactId(contact.getId(), result);

    getEmployeeLinks(contact, result);

    getInvestorPlacementAgentLinks(contact, result);
    getShareholderLinks(contact, result);

    getMainContactLinks(contact, result);

    getStakeholderLinks(contact, result);

    getAuditorLink(contact, result);

    getFundGovernanceLinks(contact, result);

    getSpvLinks(contact, result);

    getCompanyGovernanceLink(contact, result);

    getAssociatedFundLink(contact, result);

    getEsgLinks(contact, result);
    return result;
  }

  public void getCompanyGovernanceLink(Contact contact, Set<DynamicLinkDto> result) {
    List<CommitteeMember> committeesByContactId = committeeMemberRepository
        .findByMemberId(contact.getId());
    committeesByContactId.forEach(committee -> {
      AfricinvestEntityDto committeeEntity = new AfricinvestEntityDto(
          committee.getId(),
          committee.getCompany().getName(),
          AfricinvestEntityEnumType.COMPANY
      );
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(committeeEntity);
      contactLinkDto.setLinkType(LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey());
      contactLinkDto.setLinkSubType(committee.getCommitteeMemberShipParam().getValue());
      result.add(contactLinkDto);
    });
  }

  public void getAssociatedFundLink(Contact contact, Set<DynamicLinkDto> result) {
    List<Long> ownersIds = contact
        .getContactOwner()
        .stream()
        .map(AfricinvestEntity::getId)
        .toList();
    Set<AfricinvestEntityDto> linkedFunds = fundService.getFundsByAssignedUsers(ownersIds);
    linkedFunds.forEach(link -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(link);
      contactLinkDto.setLinkType(LinkTypeEnum.ASSOCIATED_FUND.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.ASSOCIATED_FUND.getLabelKey());
      result.add(contactLinkDto);
    });
  }

  public void getEsgLinks(Contact contact, Set<DynamicLinkDto> result) {
    Set<ESGActionPlan> relatedCompaniesByResponsibleIdentity = eSGActionPlanRepository
        .findAllRelatedCompaniesByResponsibleIdentityId(contact.getId());
    relatedCompaniesByResponsibleIdentity.forEach(actionPlan -> {
      AfricinvestEntityDto committeeEntity = new AfricinvestEntityDto(
          actionPlan.getCompany().getId(),
          actionPlan.getCompany().getName(),
          AfricinvestEntityEnumType.COMPANY
      );
      String linkSubType = actionPlan.getActionPlanCategory().getValue().equals("ESG")
          ? LinkTypeEnum.ESG_ACTION_RESPONSIBLE.getLabelKey()
          : LinkTypeEnum.VALUE_CREATION_ACTION_RESPONSIBLE.getLabelKey();

      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(committeeEntity);
      contactLinkDto.setLinkType(LinkTypeScopeEnum.ESG.getLabelKey());
      contactLinkDto.setLinkSubType(linkSubType);
      result.add(contactLinkDto);
    });

    Set<FicheESG> ficheESGsByContactId = ficheESGRepository.findAllByContactId(contact.getId());
    ficheESGsByContactId.forEach(fiche -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(fiche.getCompany().toAfricinvestEntityDto());
      contactLinkDto.setLinkType(LinkTypeEnum.HSE_DIRECTOR.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.HSE_DIRECTOR.getLabelKey());
      result.add(contactLinkDto);
    });
  }

  public void getSpvLinks(Contact contact, Set<DynamicLinkDto> result) {
    List<SPV> directorsSPV = spvRepository.findByDirectorId(contact.getId());
    directorsSPV.forEach(spv -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          new AfricinvestEntityDto(spv.getId(), spv.getShortName(), AfricinvestEntityEnumType.SPV));
      contactLinkDto.setLinkType(LinkTypeEnum.SPV_DIRECTOR.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.SPV_DIRECTOR.getLabelKey());
      result.add(contactLinkDto);
    });
    List<SPV> authorizedSignatorySPV = spvRepository.findByAuthorizedSignatoryId(contact.getId());
    authorizedSignatorySPV.forEach(spv -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          new AfricinvestEntityDto(spv.getId(), spv.getShortName(), AfricinvestEntityEnumType.SPV));
      contactLinkDto.setLinkType(
          LinkTypeEnum.SPV_AUTHORIZED_SIGNATORY.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.SPV_AUTHORIZED_SIGNATORY.getLabelKey());
      result.add(contactLinkDto);
    });

    List<SPV> spvShareholding = spvRepository.findByShareholdingId(contact.getId());
    spvShareholding.forEach(spv -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          new AfricinvestEntityDto(spv.getId(), spv.getShortName(), AfricinvestEntityEnumType.SPV));
      contactLinkDto.setLinkType(LinkTypeEnum.SPV_SHAREHOLDER.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.SPV_SHAREHOLDER.getLabelKey());
      result.add(contactLinkDto);
    });
  }

  public void getAuditorLink(Contact contact, Set<DynamicLinkDto> result) {
    Set<AfricinvestEntity> companiesByAuditorId = companyRepository
        .findCompaniesByAuditorId(contact.getId());
    companiesByAuditorId.forEach(company -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          new AfricinvestEntityDto(
              company.getId(),
              company.getSummary().getName(),
              AfricinvestEntityEnumType.COMPANY
          )
      );
      contactLinkDto.setLinkType(LinkTypeEnum.AUDITOR.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.AUDITOR.getLabelKey());
      result.add(contactLinkDto);
    });
  }

  public void getEmployeeLinks(Contact contact, Set<DynamicLinkDto> result) {
    AfricinvestEntitySummary employee = contact.getEmployerShortcut();
    if (employee != null) {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(employee));
      contactLinkDto.setLinkType(LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.EMPLOYEE.getLabelKey());
      result.add(contactLinkDto);
    }
  }

  public void getInvestorPlacementAgentLinks(Contact contact, Set<DynamicLinkDto> result) {
    List<Investor> investorPlacementAgent = investorRepository.getInvestorsByPlacementAgent(
        contact.getId());
    investorPlacementAgent.forEach(investor -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(investor));
      contactLinkDto.setLinkType(
          LinkTypeEnum.INVESTOR_PLACEMENT_AGENT.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.INVESTOR_PLACEMENT_AGENT.getLabelKey());
      result.add(contactLinkDto);
    });
  }

  public void getShareholderLinks(Contact contact, Set<DynamicLinkDto> result) {
    List<Company> companies = shareholderRepository.findByAfricinvestEntitySummaryId(
        contact.getId());
    companies.forEach(company -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(company));
      contactLinkDto.setLinkType(
          LinkTypeEnum.COMPANY_SHAREHOLDER.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.COMPANY_SHAREHOLDER.getLabelKey());
      result.add(contactLinkDto);
    });

    List<Shareholding> shareholdings = shareholderRepository.findShareholdingByShareholderId(
        contact.getId());
    shareholdings.forEach(shareholding -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(
          shareholding.getCompany()));
      contactLinkDto.setLinkType(
          LinkTypeEnum.COMPANY_SHAREHOLDER.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.COMPANY_SHAREHOLDER.getLabelKey());
      result.add(contactLinkDto);
    });
  }

  public void getMainContactLinks(Contact contact, Set<DynamicLinkDto> result) {
    List<Company> companyList = companyRepository.findCompaniesByMainContact(contact.getId());
    companyList.forEach(company -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(company));
      contactLinkDto.setLinkType(
          LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey());
      result.add(contactLinkDto);
    });
  }

  public void getStakeholderLinks(Contact contact, Set<DynamicLinkDto> result) {
    List<Stakeholder> stakeholders = stakeholderRepository.findAllByStakeholderInfo_Id(
        contact.getId());
    stakeholders.forEach(stakeholder -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          new AfricinvestEntityDto(
              stakeholder.getDeal().getId(),
              stakeholder.getDeal().getDealName(),
              AfricinvestEntityEnumType.DEAL
          )
      );
      contactLinkDto.setLinkType(LinkTypeScopeEnum.STAKEHOLDER.getLabelKey());
      contactLinkDto.setLinkSubType(stakeholder.getRole().getValue());
      result.add(contactLinkDto);
    });

    Set<Deal> DealsBySourceId = dealRepository.findDealsByDealSourceId(contact.getId());
    DealsBySourceId.forEach(deal -> {
      DynamicLinkDto contactLinkDto = new DynamicLinkDto();
      contactLinkDto.setEntity(
          new AfricinvestEntityDto(
              deal.getId(),
              deal.getDealName(),
              AfricinvestEntityEnumType.DEAL
          )
      );
      contactLinkDto.setLinkType(LinkTypeScopeEnum.STAKEHOLDER.getLabelKey());
      contactLinkDto.setLinkSubType(LinkTypeEnum.DEAL_SOURCE.getLabelKey());
      result.add(contactLinkDto);
    });
  }

  public void getFundGovernanceLinks(Contact contact, Set<DynamicLinkDto> result) {
    List<AfricinvestEntitySummary> placementAgentFunds = fundRepository
        .getFundsByPlacementAgentId(contact.getId())
        .stream()
        .map(AfricinvestEntity::getSummary)
        .toList();
    this.addDynamicLinkList(
        placementAgentFunds,
        LinkTypeEnum.FUND_PLACEMENT_AGENT.getParentLinkType().getLabelKey(),
        LinkTypeEnum.FUND_PLACEMENT_AGENT.getLabelKey(),
        result);

    List<AfricinvestEntitySummary> legalRepresentativeFunds = fundRepository
        .getFundsByLegalRepresentativeId(contact.getId())
        .stream()
        .map(AfricinvestEntity::getSummary)
        .toList();
    this.addDynamicLinkList(
        legalRepresentativeFunds,
        LinkTypeEnum.FUND_LEGAL_REPRESENTATIVE.getParentLinkType().getLabelKey(),
        LinkTypeEnum.FUND_LEGAL_REPRESENTATIVE.getLabelKey(),
        result);

    List<AfricinvestEntitySummary> fundsByKeyPerson = fundRepository
        .findByKeyPersonContains(contact)
        .stream()
        .map(AfricinvestEntity::getSummary)
        .toList();
    this.addDynamicLinkList(
        fundsByKeyPerson,
        LinkTypeEnum.KEY_PERSON.getParentLinkType().getLabelKey(),
        LinkTypeEnum.KEY_PERSON.getLabelKey(),
        result);

    List<AfricinvestEntitySummary> fundsByAcComposition = fundRepository
        .findByAcCompositionContains(contact)
        .stream()
        .map(AfricinvestEntity::getSummary)
        .toList();
    this.addDynamicLinkList(
        fundsByAcComposition,
        LinkTypeEnum.AC_COMPOSITION.getParentLinkType().getLabelKey(),
        LinkTypeEnum.AC_COMPOSITION.getLabelKey(),
        result);

    List<AfricinvestEntitySummary> fundsByManagementCompany = fundRepository
        .findByManagementCompanyContains(contact)
        .stream()
        .map(AfricinvestEntity::getSummary)
        .toList();
    this.addDynamicLinkList(
        fundsByManagementCompany,
        LinkTypeEnum.MANAGEMENT_COMPANY.getParentLinkType().getLabelKey(),
        LinkTypeEnum.MANAGEMENT_COMPANY.getLabelKey(),
        result);

    List<AfricinvestEntitySummary> fundsByIcComposition = fundRepository
        .findByIcCompositionContains(contact)
        .stream()
        .map(AfricinvestEntity::getSummary)
        .toList();
    this.addDynamicLinkList(
        fundsByIcComposition,
        LinkTypeEnum.IC_COMPOSITION.getParentLinkType().getLabelKey(),
        LinkTypeEnum.IC_COMPOSITION.getLabelKey(),
        result);
  }

  public void getFundContactsLinksByContactId(Long contactId, Set<DynamicLinkDto> result) {
    List<FundContacts> fundContactsByContactId = fundContactsRepository
        .findFundContactsByContactId(contactId);

    fundContactsByContactId.forEach(contactFund -> {
      String investorName = contactFund.getVehicle() == null
          ? contactFund.getInvestor().getSummary().getName()
          : contactFund.getInvestor().getSummary().getName()
              + "-"
              + contactFund.getVehicle().getName();

      AfricinvestEntityEnumType entityType = contactFund.getVehicle() == null
          ? AfricinvestEntityEnumType.FUND_INVESTOR
          : AfricinvestEntityEnumType.FUND_VEHICLE;

      String entityName = contactFund.getFund().getName() + " - " + investorName;

      contactFund.getFundRaising().forEach(entity -> {
        result.add(createDynamicLink(LinkTypeScopeEnum.FUND_GOVERNANCE, LinkTypeEnum.FUNDRAISING, entityName, entityType));
      });
      contactFund.getAdministration().forEach(entity -> {
        result.add(createDynamicLink(LinkTypeScopeEnum.FUND_GOVERNANCE, LinkTypeEnum.ADMINISTRATION, entityName, entityType));
      });
      contactFund.getLegal().forEach(entity -> {
        result.add(createDynamicLink(LinkTypeScopeEnum.FUND_GOVERNANCE, LinkTypeEnum.LEGAL, entityName, entityType));
      });
      contactFund.getMonitoring().forEach(entity -> {
        result.add(createDynamicLink(LinkTypeScopeEnum.FUND_GOVERNANCE, LinkTypeEnum.MONITORING, entityName, entityType));
      });
      contactFund.getAcMember().forEach(entity -> {
        result.add(createDynamicLink(LinkTypeScopeEnum.FUND_GOVERNANCE, LinkTypeEnum.AC_MEMBER, entityName, entityType));
      });
      contactFund.getSignatory().forEach(entity -> {
        result.add(createDynamicLink(LinkTypeScopeEnum.FUND_GOVERNANCE, LinkTypeEnum.SIGNATORY, entityName, entityType));
      });
      contactFund.getCapitalCalls().forEach(entity -> {
        result.add(createDynamicLink(LinkTypeScopeEnum.FUND_GOVERNANCE, LinkTypeEnum.CAPITAL_CALLS, entityName, entityType));
      });
      contactFund.getProxyAcMember().forEach(entity -> {
        result.add(createDynamicLink(LinkTypeScopeEnum.FUND_GOVERNANCE, LinkTypeEnum.PROXY_AC_MEMBER, entityName, entityType));
      });

    });
  }

  public DynamicLinkDto createDynamicLink(LinkTypeScopeEnum linkType, LinkTypeEnum linkSubType, String entityName,
      AfricinvestEntityEnumType entityType) {
    DynamicLinkDto dynamicLinkDto = new DynamicLinkDto();
    dynamicLinkDto.setLinkType(linkType.getLabelKey());
    dynamicLinkDto.setLinkSubType(linkSubType.getLabelKey());
    dynamicLinkDto.setEntity(
        new AfricinvestEntityDto(
            null,
            entityName,
            entityType
        )
    );
    return dynamicLinkDto;

  }

  public void addDynamicLinkList(
      List<AfricinvestEntitySummary> entities,
      String linkType,
      String linkSubType,
      Set<DynamicLinkDto> result
  ) {
    entities.forEach(africinvestEntity -> {
      addDynamicLink(
          linkType,
          linkSubType,
          africinvestEntity.getName(),
          africinvestEntity.getType(),
          result
      );
    });
  }

  public void addDynamicLink(
      String linkType,
      String linkSubType,
      String entityName,
      AfricinvestEntityEnumType entityType,
      Set<DynamicLinkDto> result
  ) {
    DynamicLinkDto dynamicLinkDto = new DynamicLinkDto();
    dynamicLinkDto.setLinkType(linkType);
    dynamicLinkDto.setLinkSubType(linkSubType);
    dynamicLinkDto.setEntity(
        new AfricinvestEntityDto(
            null,
            entityName,
            entityType
        )
    );
    result.add(dynamicLinkDto);
  }


  public Contact findContactFromRepository(Long contactId, Integer revisionId) {
    if (revisionId == null) {
      return contactRepository.findById(contactId).orElse(null);
    } else {
      return contactRepository.findContactAtSpecificRevision(contactId, revisionId);
    }
  }

}
