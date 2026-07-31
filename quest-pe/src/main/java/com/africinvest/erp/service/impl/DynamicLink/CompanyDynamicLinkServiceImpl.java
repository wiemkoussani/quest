package com.africinvest.erp.service.impl.DynamicLink;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CompanyDynamicLinkServiceImpl implements ICompanyDynamicLinkService {

  private final DynamicLinkRepository dynamicLinkRepo;
  private final ContactRepository contactRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final CompanyRepository companyRepository;
  @Lazy
  private final IContactDynamicLinkService iContactDynamicLinkService;

  @Override
  public DynamicLink findSavedDynamicLink(Long summaryId, Long companyId, String linkType, String linkSubType, String typeIdentifier) {
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndLinkSubTypeAndTypeIdentifier(
            summaryId,
            companyId,
            linkType,
            linkSubType,
            typeIdentifier);
    return savedDynamicLink;
  }

  @Override
  public void saveCompanyToCompanyDynamicLink(Company relatedCompany, AfricinvestEntitySummary companyEntity,
      String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType africinvestEntityEnumType,
      String typeIdentifier) {
    DynamicLink dynamicLink =
        new DynamicLink(
            relatedCompany,
            companyEntity,
            linkType,
            linkSubType,
            entityName,
            africinvestEntityEnumType,
            typeIdentifier);

    dynamicLinkRepo.save(dynamicLink);
  }

  @Override
  public void saveDealCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, String linkType,
      String linkSubtype, String typeIdentifier) {

    Company relatedCompany = companyRepository.findById(summary.getId()).get();
    DynamicLink savedDynamicLink = findSavedDynamicLink(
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
      saveCompanyToCompanyDynamicLink(
          relatedCompany,
          companyEntity,
          linkType,
          linkSubtype,
          relatedCompany.getName(),
          AfricinvestEntityEnumType.COMPANY,
          typeIdentifier
      );
    }

    if (savedDynamicLink == null) {
      saveCompanyToCompanyDynamicLink(
          company,
          summary,
          linkType,
          linkSubtype,
          company.getName(),
          AfricinvestEntityEnumType.COMPANY,
          typeIdentifier
      );
    }
  }

  @Override
  public void deleteCompanyDynamicLinks(Company company, AfricinvestEntitySummary summary, String linkSubtype) {
    dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(company.getId(), summary.getId(), linkSubtype);
    dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(summary.getId(), company.getId(), linkSubtype);
  }

  @Override
  public void deleteCompanyDynamicLinksWithLinkType(Company company, AfricinvestEntitySummary summary, String linkType) {
    dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkType(company.getId(), summary.getId(), linkType);
    dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkType(summary.getId(), company.getId(), linkType);
  }

  public DynamicLink findFundRaisingSavedDynamicLink(Long summaryId, Long fundRaisingId, String linkType, String typeIdentifier) {
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndFundRaising_IdAndLinkTypeAndTypeIdentifier(
            summaryId,
            fundRaisingId,
            linkType,
            typeIdentifier);
    return savedDynamicLink;
  }

  public void saveCompanyToFundRaisingDynamicLink(FundRaising fundRaising,
      AfricinvestEntitySummary entitySummary,
      String linkType,
      String linkSubType,
      String entityName,
      AfricinvestEntityEnumType entityType,
      String typeIdentifier) {
    DynamicLink dynamicLink =
        new DynamicLink(
            fundRaising,
            entitySummary,
            linkType,
            linkSubType,
            entityName,
            entityType,
            typeIdentifier);

    dynamicLinkRepo.save(dynamicLink);
  }

  @Override
  public void saveFundraisingToCompanyDynamicLinks(AfricinvestEntitySummary summary, FundRaising fundRaising,
      AfricinvestEntitySummary entitySummary, String linkType,
      String linkSubtype, String typeIdentifier) {

    DynamicLink savedContactDynamicLink = findFundRaisingSavedDynamicLink(
        summary.getId(),
        fundRaising.getId(),
        linkType,
        typeIdentifier
    );

    if (savedContactDynamicLink == null) {
      saveCompanyToFundRaisingDynamicLink(
          fundRaising,
          summary,
          linkType,
          linkSubtype,
          fundRaising.getFundName().getName() + "_" + fundRaising.getInvestor().getSummary().getName(),
          AfricinvestEntityEnumType.FUNDRAISING,
          typeIdentifier
      );
    }
  }

  public void addDynamicLink(String linkType, String linkSubType, String entityName, AfricinvestEntityEnumType entityType,
      Set<DynamicLinkDto> result) {
    DynamicLinkDto dynamicLinkDto = new DynamicLinkDto();
    dynamicLinkDto.setLinkType(linkType);
    dynamicLinkDto.setLinkSubType(linkSubType);
    dynamicLinkDto.setEntity(new AfricinvestEntityDto(null, entityName, entityType));
    result.add(dynamicLinkDto);
  }

  @Override
  public Set<DynamicLinkDto> getCompanyLinks(Long companyId) throws CompanyNotFoundException {
    Set<DynamicLinkDto> result = new HashSet<>();
    Company company = companyRepository.findById(companyId).orElse(null);
    if (company == null) {
      throw new CompanyNotFoundException();
    }

    // COMPANY_MAIN_CONTACT
    addDynamicLinkList(company.getContacts().stream().toList(), LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
        LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey(), result);

    // PARENT_GROUP
    if (company.getParentGroup() != null) {
      addDynamicLink(LinkTypeEnum.PARENT_GROUP.getLabelKey(), null, company.getParentGroup().getSummary().getName(),
          company.getParentGroup().getSummary().getType(), result);
    }

    // AFFILIATE
    Set<Company> companiesByParentGroupId = companyRepository.findCompaniesByParentGroup_Id(companyId);
    companiesByParentGroupId.forEach(affiliate -> {
      addDynamicLink(LinkTypeEnum.AFFILIATE.getLabelKey(), null, affiliate.getName(), AfricinvestEntityEnumType.COMPANY, result);
    });

    // COMPANY_SHAREHOLDER
    company.getShareholdings().forEach(shareholding -> {
      addDynamicLink(LinkTypeEnum.COMPANY_SHAREHOLDER.getParentLinkType().getLabelKey(), LinkTypeEnum.COMPANY_SHAREHOLDER.getLabelKey(),
          shareholding.getShareholder().getName(), shareholding.getShareholder().getType(), result);
    });

    // ESG Responsible
    company.getActionPlans().forEach(actionPlan -> {
      String linkSubType = actionPlan.getActionPlanCategory().getValue().equals("ESG") ? LinkTypeEnum.ESG_ACTION_RESPONSIBLE.getLabelKey()
          : LinkTypeEnum.VALUE_CREATION_ACTION_RESPONSIBLE.getLabelKey();

      addDynamicLinkList(actionPlan.getResponsiblesIdentities(), LinkTypeScopeEnum.ESG.getLabelKey(), linkSubType, result);
    });

    // HSE_DIRECTOR
    if (company.getFicheESG() != null) {
      company.getFicheESG().getContacts().forEach(contact -> {
        addDynamicLink(LinkTypeEnum.HSE_DIRECTOR.getParentLinkType().getLabelKey(), LinkTypeEnum.HSE_DIRECTOR.getLabelKey(),
            contact.getFullName(), AfricinvestEntityEnumType.CONTACT, result);
      });
    }

    // Operational contact
    List<Contact> employees = contactRepository.findByEmployerShortcutIdIn(Collections.singletonList(companyId));
    employees.forEach(contact -> {
      addDynamicLink(LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(), LinkTypeEnum.EMPLOYEE.getLabelKey(), contact.getFullName(),
          AfricinvestEntityEnumType.CONTACT, result);
    });

    // AUDITOR
    Set<AfricinvestEntity> auditorsByCompanyId = companyRepository.findAuditorsByCompanyId(companyId);
    auditorsByCompanyId.forEach(auditor -> {
      boolean isInvestor =
          auditor.getSummary().getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR) || auditor.getSummary().getType()
              .equals(AfricinvestEntityEnumType.INVESTOR);

      AfricinvestEntityEnumType type = isInvestor ? AfricinvestEntityEnumType.INVESTOR : auditor.getSummary().getType();

      addDynamicLink(LinkTypeEnum.AUDITOR.getParentLinkType().getLabelKey(), LinkTypeEnum.AUDITOR.getLabelKey(),
          auditor.getSummary().getName(), type, result);
    });

    // COMPANY_GOVERNANCE
    company.getCommitteeMembers().forEach(committeeMember -> {
      committeeMember.getCommitteMemberships().forEach(memberShip -> {
        addDynamicLink(LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey(), committeeMember.getCommitteeMemberShipParam().getValue(),
            memberShip.getName().getSummary().getName(), memberShip.getName().getSummary().getType(), result);
      });
    });

    return result;
  }

  public void addDynamicLinkList(List<AfricinvestEntity> entities, String linkType, String linkSubType, Set<DynamicLinkDto> result) {
    entities.forEach(africinvestEntity -> {
      addDynamicLink(linkType, linkSubType, africinvestEntity.getSummary().getName(), africinvestEntity.getEntityType(), result);
    });
  }

  @Override
  public void createDynamicLinkForParentGroup(Company savedCompany) {
    if (savedCompany.getParentGroup() != null) {
      AfricinvestEntitySummary africinvestEntitySummary = africinvestEntitySummaryRepository.findById(savedCompany.getParentGroup().getId())
          .get();
      DynamicLink savedDynamicLink =
          dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
              africinvestEntitySummary.getId(),
              savedCompany.getId(),
              LinkTypeEnum.AFFILIATE.getLabelKey(),
              DynamicLinkTypeIdentifierEnum.PARENT_COMPANY.getLabelKey());
      if (savedDynamicLink == null) {
        deleteRecentLinkIfExistForParentCompany(savedCompany);
        DynamicLink dynamicLinkForParentGroupCompany = new DynamicLink(savedCompany, africinvestEntitySummary,
            LinkTypeEnum.AFFILIATE.getLabelKey(), null, savedCompany.getName(), AfricinvestEntityEnumType.COMPANY,
            DynamicLinkTypeIdentifierEnum.PARENT_COMPANY.getLabelKey());
        dynamicLinkRepo.save(dynamicLinkForParentGroupCompany);
      }
    }
  }

  @Override
  public void createDynamicLinkForCurrentCompany(Optional<AfricinvestEntitySummary> companyEntityOptional,
      Optional<Company> parentGroupCompany) {
    DynamicLink savedDynamicLink = dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
        companyEntityOptional.get().getId(), parentGroupCompany.get().getId(), LinkTypeEnum.PARENT_GROUP.getLabelKey(),
        DynamicLinkTypeIdentifierEnum.CHILD_COMPANY.getLabelKey());
    if (savedDynamicLink == null) {
      deleteRecentLinkIfExistForCurrentCompany(companyEntityOptional);
      DynamicLink dynamicLinkForCurrentCompany = new DynamicLink(parentGroupCompany.get(), companyEntityOptional.get(),
          LinkTypeEnum.PARENT_GROUP.getLabelKey(), null, parentGroupCompany.get().getName(), AfricinvestEntityEnumType.COMPANY,
          DynamicLinkTypeIdentifierEnum.CHILD_COMPANY.getLabelKey());
      dynamicLinkRepo.save(dynamicLinkForCurrentCompany);
    }
  }

  @Override
  public void deleteRecentLinkIfExistForCurrentCompany(Optional<AfricinvestEntitySummary> companyEntityOptional) {
    if (companyEntityOptional.isPresent()) {
      DynamicLink savedDynamicLink = dynamicLinkRepo.findByEntitySummary_IdAndTypeIdentifier(companyEntityOptional.get().getId(),
          DynamicLinkTypeIdentifierEnum.CHILD_COMPANY.getLabelKey());
      if (savedDynamicLink != null) {
        dynamicLinkRepo.deleteById(savedDynamicLink.getId());
      }
    }
  }

  @Override
  public void deleteRecentLinkIfExistForParentCompany(Company savedCompany) {
    DynamicLink savedDynamicLink = dynamicLinkRepo.findByCompany_IdAndTypeIdentifier(savedCompany.getId(),
        DynamicLinkTypeIdentifierEnum.PARENT_COMPANY.getLabelKey());
    if (savedDynamicLink != null) {
      dynamicLinkRepo.deleteById(savedDynamicLink.getId());
    }
  }

  @Override
  public void deleteRemovedContactsDynamicLinks(CompanyDetailsDto dto, Company company) {
    Set<AfricinvestEntity> oldContacts = getOldCompanyContacts(company);
    List<AfricinvestEntity> oldCompanyContactsDynamicLinksToBeRemoved = getOldCompanyContactsDynamicLinksToBeRemoved(oldContacts, dto);
    deleteCompanyProfileDynamicLink(company, oldCompanyContactsDynamicLinksToBeRemoved);
  }

  public Set<AfricinvestEntity> getOldCompanyContacts(Company company) {
    Set<AfricinvestEntity> oldContacts = company.getContacts();
    return oldContacts;
  }

  public List<AfricinvestEntity> getOldCompanyContactsDynamicLinksToBeRemoved(Set<AfricinvestEntity> oldContacts, CompanyDetailsDto dto) {
    Set<AfricinvestEntityDto> contactsToSave = dto.getContacts();
    List<Long> contactsToSaveDynamicLinksIds = contactsToSave.stream().map(cont -> cont.getId()).toList();
    List<AfricinvestEntity> oldContactsToRemove = oldContacts.stream().filter(old -> !contactsToSaveDynamicLinksIds.contains(old.getId()))
        .toList();
    return oldContactsToRemove;
  }

  public void deleteCompanyProfileDynamicLink(Company company, List<AfricinvestEntity> oldContactsToRemove) {
    List<Long> contactsIds = oldContactsToRemove.stream().map(res -> res.getId()).toList();
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(contactsIds);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteDynamicLinks(company, summary);
    }
  }

  public void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary) {
    if (company != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        iContactDynamicLinkService.deleteDealContactDynamicLinks(company, summary, LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey());
      }
    }
  }

  @Override
  public void updateCompanyDynamicLinks(Company savedCompany) {
    if (savedCompany.getContacts() != null && !savedCompany.getContacts().isEmpty()) {
      List<Long> companyContactIds = savedCompany.getContacts().stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
      List<AfricinvestEntitySummary> contactsEntitySummaryList = africinvestEntitySummaryRepository.findAllByIdIn(companyContactIds);
      Optional<AfricinvestEntitySummary> companyEntityOptional = africinvestEntitySummaryRepository.findById(savedCompany.getId());

      if (!contactsEntitySummaryList.isEmpty() && companyEntityOptional.isPresent()) {
        AfricinvestEntitySummary companyEntity = companyEntityOptional.get();
        for (AfricinvestEntitySummary africinvestEntitySummary : contactsEntitySummaryList) {
          iContactDynamicLinkService.saveCompanyContactDynamicLinks(africinvestEntitySummary, savedCompany, companyEntity,
              LinkTypeScopeEnum.COMPANY_KEY_CONTACT.getLabelKey(), LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey(),
              DynamicLinkTypeIdentifierEnum.MAIN_CONTACT.getLabelKey());

        }
      }
    }
  }


}
