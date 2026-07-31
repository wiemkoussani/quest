package com.africinvest.erp.service.impl.DynamicLink;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.general.StaticCategoryDto;
import com.africinvest.erp.dto.general.StaticSubCategoryDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ContactDynamicLinkServiceImpl implements IContactDynamicLinkService {

  private final DynamicLinkRepository dynamicLinkRepo;
  private final BidirectionalRelationRepository bidirectionalRelationRepository;
  private final ContactRepository contactRepository;
  private final ICompanyDynamicLinkService iCompanyDynamicLinkService;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final CompanyRepository companyRepository;
  private final AIUserRepository userRepository;


  public DynamicLink findSavedDynamicLink(Long summaryId, Long contactId, String linkType, String linkSubType, String typeIdentifier) {
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndContact_IdAndLinkTypeAndLinkSubTypeAndTypeIdentifier(
            summaryId,
            contactId,
            linkType,
            linkSubType,
            typeIdentifier);
    return savedDynamicLink;
  }

  public void saveContactToCompanyDynamicLink(Contact contact,
      AfricinvestEntitySummary entitySummary,
      String linkType,
      String linkSubType,
      String entityName,
      AfricinvestEntityEnumType entityType,
      String typeIdentifier) {
    DynamicLink dynamicLink =
        new DynamicLink(
            contact,
            entitySummary,
            linkType,
            linkSubType,
            entityName,
            entityType,
            typeIdentifier);

    dynamicLinkRepo.save(dynamicLink);
  }

  public void saveContactToCompanyDynamicLink(Contact contact,
      AfricinvestEntitySummary entitySummary,
      String linkType,
      String linkSubType,
      String entityName,
      AfricinvestEntityEnumType entityType,
      String typeIdentifier,
      boolean relationRelated) {
    DynamicLink dynamicLink =
        new DynamicLink(
            contact,
            entitySummary,
            linkType,
            linkSubType,
            entityName,
            entityType,
            typeIdentifier,
            relationRelated);

    dynamicLinkRepo.save(dynamicLink);
  }

  @Override
  public void saveCompanyContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, String linkType,
      String linkSubtype, String typeIdentifier) {

    Contact contact = contactRepository.findById(summary.getId()).get();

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
      saveContactToCompanyDynamicLink(
          contact,
          companyEntity,
          linkType,
          linkSubtype,
          contact.getFullName(),
          AfricinvestEntityEnumType.CONTACT,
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
          AfricinvestEntityEnumType.COMPANY,
          typeIdentifier
      );
    }
  }

  @Override
  public void saveDealContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, String linkType,
      String linkSubtype, String typeIdentifier) {

    Contact contact = contactRepository.findById(summary.getId()).get();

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
      saveContactToCompanyDynamicLink(
          contact,
          companyEntity,
          linkType,
          linkSubtype,
          contact.getFullName(),
          AfricinvestEntityEnumType.CONTACT,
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
  public void deleteDealContactDynamicLinks(Company company, AfricinvestEntitySummary summary, String linkSubtype) {
    dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(company.getId(), summary.getId(), linkSubtype);
    dynamicLinkRepo.deleteByContact_IdAndEntitySummary_IdAndLinkSubType(summary.getId(), company.getId(), linkSubtype);
  }

  @Override
  public void deleteDealContactDynamicLinksWithLinkType(Company company, AfricinvestEntitySummary summary, String linkType) {
    dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkType(company.getId(), summary.getId(), linkType);
    dynamicLinkRepo.deleteByContact_IdAndEntitySummary_IdAndLinkType(summary.getId(), company.getId(), linkType);
  }

  public void saveContactToContactDynamicLinks(AfricinvestEntitySummary summary, Contact contact,
      AfricinvestEntitySummary contactEntity, String linkType,
      String linkSubtype, String typeIdentifier, boolean relationRelated) {

    DynamicLink savedDynamicLink = findSavedDynamicLink(
        summary.getId(),
        contact.getId(),
        linkType,
        linkSubtype,
        typeIdentifier
    );
    if (savedDynamicLink == null) {
      saveContactToCompanyDynamicLink(
          contact,
          summary,
          linkType,
          linkSubtype,
          contact.getFullName(),
          AfricinvestEntityEnumType.CONTACT,
          typeIdentifier,
          relationRelated
      );
    }
  }

  public void saveContactToContactReverseDynamicLinks(AfricinvestEntitySummary summary, Contact contact,
      AfricinvestEntitySummary contactEntity, String linkType,
      String linkSubtype, String typeIdentifier, boolean relationRelated) {
    Contact RelatedContact = contactRepository.getReferenceById(summary.getId());
    DynamicLink savedContactDynamicLink = findSavedDynamicLink(
        contact.getId(),
        summary.getId(),
        linkType,
        linkSubtype,
        typeIdentifier
    );
    if (savedContactDynamicLink == null) {
      saveContactToCompanyDynamicLink(
          RelatedContact,
          contactEntity,
          linkType,
          linkSubtype,
          summary.getName(),
          AfricinvestEntityEnumType.CONTACT,
          typeIdentifier,
          relationRelated
      );
    }
  }

  public void saveAIUserToContactDynamicLinks(AfricinvestEntitySummary summary, AIUser user,
      AfricinvestEntitySummary userEntity, String linkType,
      String linkSubtype, String typeIdentifier, boolean relationRelated) {

    DynamicLink savedContactDynamicLink = findUserSavedDynamicLink(
        userEntity.getId(),
        user.getId(),
        linkType,
        typeIdentifier
    );

    if (savedContactDynamicLink == null) {
      saveContactToUserDynamicLink(
          user,
          userEntity,
          linkType,
          linkSubtype,
          summary.getName(),
          AfricinvestEntityEnumType.USER,
          typeIdentifier,
          relationRelated
      );
    }
  }

  public void deleteContactToContactDynamicLinksWithLinkType(Contact contact, AfricinvestEntitySummary summary, String linkType) {
    dynamicLinkRepo.deleteByContact_IdAndEntitySummary_IdAndLinkType(summary.getId(), contact.getId(), linkType);
    dynamicLinkRepo.deleteByContact_IdAndEntitySummary_IdAndLinkType(contact.getId(), summary.getId(), linkType);
  }

  public void deleteContactToContactDynamicLinksWithLinkType(Contact contact, AfricinvestEntitySummary summary, String linkType,
      String reverseLinkType) {
    dynamicLinkRepo.deleteByContact_IdAndEntitySummary_IdAndLinkTypeOrReverseLinkType(summary.getId(), contact.getId(), linkType,
        reverseLinkType);
    dynamicLinkRepo.deleteByContact_IdAndEntitySummary_IdAndLinkTypeOrReverseLinkType(contact.getId(), summary.getId(), linkType,
        reverseLinkType);
  }

  public void deleteContactToUserDynamicLinksWithLinkType(Contact contact, AfricinvestEntitySummary summary, String linkType) {
    dynamicLinkRepo.deleteByUser_IdAndEntitySummary_IdAndLinkType(summary.getId(), contact.getId(), linkType);
  }

  public DynamicLink findUserSavedDynamicLink(Long summaryId, Long userId, String linkType, String typeIdentifier) {
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndUser_IdAndLinkTypeAndTypeIdentifier(
            summaryId,
            userId,
            linkType,
            typeIdentifier);
    return savedDynamicLink;
  }

  public void saveContactToUserDynamicLink(AIUser user,
      AfricinvestEntitySummary entitySummary,
      String linkType,
      String linkSubType,
      String entityName,
      AfricinvestEntityEnumType entityType,
      String typeIdentifier,
      boolean relationRelated) {
    DynamicLink dynamicLink =
        new DynamicLink(
            user,
            entitySummary,
            linkType,
            linkSubType,
            entityName,
            entityType,
            typeIdentifier,
            relationRelated);

    dynamicLinkRepo.save(dynamicLink);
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

  public void saveContactToFundRaisingDynamicLink(FundRaising fundRaising,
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
  public void saveFundraisingToContactDynamicLinks(AfricinvestEntitySummary summary, FundRaising fundRaising,
      AfricinvestEntitySummary fundRaisingSum, String linkType,
      String linkSubtype, String typeIdentifier) {

    DynamicLink savedContactDynamicLink = findFundRaisingSavedDynamicLink(
        summary.getId(),
        fundRaising.getId(),
        linkType,
        typeIdentifier
    );

    if (savedContactDynamicLink == null) {
      saveContactToFundRaisingDynamicLink(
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

  @Override
  public void deleteFundRaisingToContactDynamicLinksWithLinkType(FundRaising fundRaising, AfricinvestEntitySummary summary, String linkType,
      String linkSubType) {
    dynamicLinkRepo.deleteByFundRaising_IdAndEntitySummary_IdAndLinkTypeAndLinkSubType(summary.getId(), fundRaising.getId(), linkType,
        linkSubType);
    dynamicLinkRepo.deleteByFundRaising_IdAndEntitySummary_IdAndLinkTypeAndLinkSubType(fundRaising.getId(), summary.getId(), linkType,
        linkSubType);
  }

  @Override
  public void saveContactDynamicLinks(Contact savedContact) {
    if (savedContact.getEmployee() != null) {
      Optional<AfricinvestEntitySummary> entitySummaryOptional =
          africinvestEntitySummaryRepository.findById(savedContact.getEmployee().getId());
      Optional<AfricinvestEntitySummary> entityOptional =
          africinvestEntitySummaryRepository.findById(savedContact.getId());

      if (entitySummaryOptional.isPresent()) {

        AfricinvestEntitySummary africinvestEntitySummary = entitySummaryOptional.get();
        Company company = companyRepository.findById(africinvestEntitySummary.getId()).get();
        if (company.getSummary() == null) {
          company.setSummary(africinvestEntitySummaryRepository.findById(company.getId()).get());
        }

        deleteDynamicLinksRelatedToContactAndCompany(savedContact, company);

        saveCompanyDynamicLinksRelatedToContact(savedContact, company, entityOptional, africinvestEntitySummary);


      }
    } else {
      deleteAllCompanyDynamicLinksRelatedToContact(savedContact);
    }
  }

  public void deleteDynamicLinksRelatedToContactAndCompany(Contact savedContact, Company company) {
    List<DynamicLink> existingCompanyDynamicLinks =
        dynamicLinkRepo.findAllByContact_IdAndLinkTypeAndTypeIdentifier(
            savedContact.getId(),
            LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());
    List<DynamicLink> existingDynamicLinks =
        dynamicLinkRepo.findAllByEntitySummary_IdAndLinkTypeAndTypeIdentifier(
            savedContact.getId(),
            LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());

    for (DynamicLink existingLink : existingCompanyDynamicLinks) {
      AfricinvestEntitySummary linkedSummary = existingLink.getEntitySummary();
      if (!company.getId().equals(linkedSummary.getId())) {
        dynamicLinkRepo.delete(existingLink);
      }
    }
    for (DynamicLink existingLink : existingDynamicLinks) {
      Company linkedSummary = existingLink.getCompany();
      if (!company.getId().equals(linkedSummary.getId())) {
        dynamicLinkRepo.delete(existingLink);
      }
    }
  }

  public void saveCompanyDynamicLinksRelatedToContact(Contact savedContact, Company company,
      Optional<AfricinvestEntitySummary> entityOptional,
      AfricinvestEntitySummary africinvestEntitySummary) {
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
            savedContact.getId(),
            company.getId(),
            LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());

    DynamicLink savedCompanyDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndContact_IdAndLinkTypeAndTypeIdentifier(
            company.getId(),
            savedContact.getId(),
            LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());

    if (savedCompanyDynamicLink == null && entityOptional.isPresent()) {
      DynamicLink dynamicLink =
          new DynamicLink(
              savedContact,
              africinvestEntitySummary,
              LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(),
              LinkTypeEnum.EMPLOYEE.getLabelKey(),
              savedContact.getFullName(),
              AfricinvestEntityEnumType.CONTACT,
              DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());

      dynamicLinkRepo.save(dynamicLink);
    }

    if (savedDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              company,
              entityOptional.get(),
              LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(),
              LinkTypeEnum.EMPLOYEE.getLabelKey(),
              company.getSummary().getName(),
              company.getSummary().getType(),
              DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());
      dynamicLinkRepo.save(dynamicLink);
    }
  }

  public void deleteAllCompanyDynamicLinksRelatedToContact(Contact savedContact) {
    List<DynamicLink> existingCompanyDynamicLinks =
        dynamicLinkRepo.findAllByContact_IdAndLinkTypeAndTypeIdentifier(
            savedContact.getId(),
            LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());
    List<DynamicLink> existingDynamicLinks =
        dynamicLinkRepo.findAllByEntitySummary_IdAndLinkTypeAndTypeIdentifier(
            savedContact.getId(),
            LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());
    dynamicLinkRepo.deleteAll(existingCompanyDynamicLinks);
    dynamicLinkRepo.deleteAll(existingDynamicLinks);
  }


  @Override
  public void saveContactOwnerDynamicLink(Contact contact) {
    saveDynamicLinks(
        contact,
        contact.getContactOwner(),
        LinkTypeEnum.CONTACT_OWNER.getLabelKey(),
        null,
        DynamicLinkTypeIdentifierEnum.CONTACT_OWNER.getLabelKey());
  }

  @Override
  public void saveContactIntroducersDynamicLink(Contact contact) {
    saveDynamicLinks(
        contact,
        contact.getIntroducers(),
        LinkTypeEnum.INTRODUCED_BY.getLabelKey(),
        null,
        DynamicLinkTypeIdentifierEnum.INTRODUCED_BY.getLabelKey());
  }

  public void saveDynamicLinks(
      Contact contact,
      List<AfricinvestEntity> entities,
      String linkType,
      String linkSubType,
      String typeIdentifier) {
    List<Long> entityIds =
        entities.stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
    entityIds.add(contact.getId());
    List<AfricinvestEntitySummary> summaries =
        africinvestEntitySummaryRepository.findAllByIdIn(entityIds);
    Map<Long, AfricinvestEntitySummary> summariesMap =
        summaries.stream()
            .collect(Collectors.toMap(AfricinvestEntitySummary::getId, Function.identity()));

    for (AfricinvestEntity entity : entities) {
      AfricinvestEntitySummary summaryRelated = summariesMap.get(entity.getId());
      if (summaryRelated != null) {
        switch (summaryRelated.getType()) {
          case CONTACT:
            saveContactIntroducerOrOwnerDynamicLinks(
                summaryRelated,
                contact,
                summariesMap.get(contact.getId()),
                linkType,
                linkSubType,
                typeIdentifier);
            break;
          case USER:
            AIUser user =
                userRepository
                    .findById(summaryRelated.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            saveUserIntroducerOrOwnerDynamicLinks(
                summaryRelated,
                user,
                summariesMap.get(contact.getId()),
                linkType,
                linkSubType,
                typeIdentifier);
            break;
          default:
            break;
        }
      }
    }
  }

  public void saveContactIntroducerOrOwnerDynamicLinks(
      AfricinvestEntitySummary summary,
      Contact contact,
      AfricinvestEntitySummary entitySummary,
      String linkType,
      String linkSubType,
      String typeIdentifier) {
    saveContactToContactReverseDynamicLinks(
        summary, contact, entitySummary, linkType, linkSubType, typeIdentifier, true);
    if (linkType == LinkTypeEnum.INTRODUCED_BY.getLabelKey()) {
      linkType = LinkTypeEnum.INTRODUCER.getLabelKey();
      typeIdentifier = DynamicLinkTypeIdentifierEnum.INTRODUCER.getLabelKey();
    }
    saveContactToContactDynamicLinks(
        summary, contact, entitySummary, linkType, linkSubType, typeIdentifier, true);
  }

  public void saveUserIntroducerOrOwnerDynamicLinks(
      AfricinvestEntitySummary summary,
      AIUser user,
      AfricinvestEntitySummary entitySummary,
      String linkType,
      String linkSubType,
      String typeIdentifier) {
    saveAIUserToContactDynamicLinks(
        summary, user, entitySummary, linkType, linkSubType, typeIdentifier, true);
  }

  @Override
  public void updateOwnerLinks(Contact contact, Contact contactToBeSave) {
    List<AfricinvestEntity> oldOwners = getOldEntities(contact.getContactOwner());
    List<AfricinvestEntity> ownersToRemove =
        getEntitiesToRemove(oldOwners, contactToBeSave.getContactOwner());
    deleteEntityDynamicLinks(contact, ownersToRemove, LinkTypeEnum.CONTACT_OWNER);
  }

  @Override
  public void updateIntroducerLinks(Contact contact, Contact contactToBeSave) {
    List<AfricinvestEntity> oldIntroducers = getOldEntities(contact.getIntroducers());
    List<AfricinvestEntity> introducersToRemove =
        getEntitiesToRemove(oldIntroducers, contactToBeSave.getIntroducers());
    deleteIntroducersEntityDynamicLinks(
        contact, introducersToRemove, LinkTypeEnum.INTRODUCED_BY, LinkTypeEnum.INTRODUCER);
  }

  public void deleteEntityDynamicLinks(
      Contact contact, List<AfricinvestEntity> entitiesToRemove, LinkTypeEnum linkType) {
    List<Long> entityIdsToRemove = entitiesToRemove.stream().map(AfricinvestEntity::getId).toList();
    List<AfricinvestEntitySummary> summaries =
        africinvestEntitySummaryRepository.findAllByIdIn(entityIdsToRemove);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteDynamicLinks(contact, summary, linkType);
    }
  }

  public void deleteDynamicLinks(
      Contact contact, AfricinvestEntitySummary summary, LinkTypeEnum linkType) {
    if (contact != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        deleteContactToContactDynamicLinksWithLinkType(
            contact, summary, linkType.getLabelKey());
      }
      if (summary.getType().equals(AfricinvestEntityEnumType.USER)) {
        deleteContactToUserDynamicLinksWithLinkType(
            contact, summary, linkType.getLabelKey());
      }
    }
  }

  public void deleteIntroducersEntityDynamicLinks(
      Contact contact,
      List<AfricinvestEntity> entitiesToRemove,
      LinkTypeEnum linkType,
      LinkTypeEnum reverseLinkType) {
    List<Long> entityIdsToRemove = entitiesToRemove.stream().map(AfricinvestEntity::getId).toList();
    List<AfricinvestEntitySummary> summaries =
        africinvestEntitySummaryRepository.findAllByIdIn(entityIdsToRemove);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteIntroducersDynamicLinks(contact, summary, linkType, reverseLinkType);
    }
  }


  public void deleteIntroducersDynamicLinks(
      Contact contact,
      AfricinvestEntitySummary summary,
      LinkTypeEnum linkType,
      LinkTypeEnum reverseLinkType) {
    if (contact != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        deleteContactToContactDynamicLinksWithLinkType(
            contact, summary, linkType.getLabelKey(), reverseLinkType.getLabelKey());
      }
      if (summary.getType().equals(AfricinvestEntityEnumType.USER)) {
        deleteContactToUserDynamicLinksWithLinkType(
            contact, summary, linkType.getLabelKey());
      }
    }
  }

  public List<AfricinvestEntity> getOldEntities(List<AfricinvestEntity> currentEntities) {
    return currentEntities != null ? new ArrayList<>(currentEntities) : new ArrayList<>();
  }

  public List<AfricinvestEntity> getEntitiesToRemove(
      List<AfricinvestEntity> oldEntities, List<AfricinvestEntity> newEntities) {
    Set<Long> newEntityIds =
        newEntities.stream().map(AfricinvestEntity::getId).collect(Collectors.toSet());
    return oldEntities.stream()
        .filter(oldEntity -> !newEntityIds.contains(oldEntity.getId()))
        .collect(Collectors.toList());
  }

  @Override
  public void saveDynamicLinks(
      Long companyId,
      Long entitySummaryId,
      Company company,
      Contact contact,
      Optional<AfricinvestEntitySummary> entitySummaryOptional) {
    DynamicLink savedContactDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
            entitySummaryId,
            companyId,
            LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.MAIN_CONTACT.getLabelKey());

    DynamicLink savedCompanyDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndContact_IdAndLinkTypeAndTypeIdentifier(
            companyId,
            entitySummaryId,
            LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.MAIN_CONTACT.getLabelKey());

    Optional<AfricinvestEntitySummary> companySummaryOptional =
        africinvestEntitySummaryRepository.findById(companyId);
    if (savedCompanyDynamicLink == null && companySummaryOptional.isPresent()) {

      DynamicLink dynamicLink =
          new DynamicLink(
              contact,
              companySummaryOptional.get(),
              LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
              LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey(),
              contact.getFullName(),
              AfricinvestEntityEnumType.CONTACT,
              DynamicLinkTypeIdentifierEnum.MAIN_CONTACT.getLabelKey());

      dynamicLinkRepo.save(dynamicLink);
    }

    if (savedContactDynamicLink == null && entitySummaryOptional.isPresent()) {

      DynamicLink dynamicLink =
          new DynamicLink(
              company,
              entitySummaryOptional.get(),
              LinkTypeEnum.COMPANY_MAIN_CONTACT.getParentLinkType().getLabelKey(),
              LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey(),
              company.getSummary().getName(),
              company.getSummary().getType(),
              DynamicLinkTypeIdentifierEnum.MAIN_CONTACT.getLabelKey());
      dynamicLinkRepo.save(dynamicLink);
    }
  }

  @Override
  public Set<StaticCategoryDto> mergeContactDynamicLinksCategories(Contact contact) {
    Set<StaticCategoryDto> dynamicCategories = new HashSet<>();
    List<DynamicLink> contactLinks =
        dynamicLinkRepo.findAllByEntitySummary_IdAndRelationRelated(contact.getId());
    contactLinks.forEach(
        dynamicLink -> {
          Optional<StaticCategoryDto> existingCategory =
              dynamicCategories.stream()
                  .filter(categoryDto -> categoryDto.getValue().equals(dynamicLink.getLinkType()))
                  .findFirst();

          if (existingCategory.isPresent()) {
            // If exists, add subcategories
            StaticCategoryDto categoryDto = existingCategory.get();
            StaticSubCategoryDto staticSubCategoryDto = new StaticSubCategoryDto();
            staticSubCategoryDto.setValue(dynamicLink.getLinkSubType());
            staticSubCategoryDto.setDynamic(true);
            categoryDto.getSubCategories().add(staticSubCategoryDto);
          } else {
            // If doesn't exist
            StaticCategoryDto categoryDto = new StaticCategoryDto();
            categoryDto.setValue(dynamicLink.getLinkType());
            categoryDto.setDynamic(true);

            Set<StaticSubCategoryDto> subCategoryDtos = new HashSet<>();
            StaticSubCategoryDto staticSubCategoryDto = new StaticSubCategoryDto();
            staticSubCategoryDto.setValue(dynamicLink.getLinkSubType());
            staticSubCategoryDto.setDynamic(true);
            subCategoryDtos.add(staticSubCategoryDto);

            categoryDto.setSubCategories(subCategoryDtos);
            dynamicCategories.add(categoryDto);
          }
        });
    return dynamicCategories;
  }

  @Override
  public Set<String> getCategoriesForModel(Contact contact) {
    Set<String> categoryNames = new HashSet<>();

    // 1️⃣ Add categories directly from the contact entity
    if (contact.getCategories() != null) {
      contact.getCategories().stream()
              .filter(Objects::nonNull)
              .map(StaticCategory::getValue)
              .forEach(categoryNames::add);
    }

    // 2️⃣ Add dynamic categories from dynamic links
    List<DynamicLink> contactLinks =
            dynamicLinkRepo.findAllByEntitySummary_IdAndRelationRelated(contact.getId());

    if (contactLinks != null) {
      contactLinks.stream()
              .filter(Objects::nonNull)
              .map(DynamicLink::getLinkType)
              .forEach(categoryNames::add);
    }

    return categoryNames;
  }

  @Override
  public void deleteContactDynamicLinks(Long id) {
    dynamicLinkRepo.deleteByContact_IdOrEntitySummary_Id(id, id);
    bidirectionalRelationRepository.deleteAllByRelationOwner_IdOrOpposite_RelationOwner_Id(id, id);
  }

  @Override
  public void createEmployerDynamicLink(Long companyId, Long id, Company company, Contact contact,
      Optional<AfricinvestEntitySummary> entitySummaryOptional) {
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
            id,
            companyId,
            LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());

    DynamicLink savedCompanyDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
            companyId,
            id,
            LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(),
            DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());

    Optional<AfricinvestEntitySummary> companySummaryOptional =
        africinvestEntitySummaryRepository.findById(companyId);
    if (savedCompanyDynamicLink == null && companySummaryOptional.isPresent()) {

      DynamicLink dynamicLink =
          new DynamicLink(
              company,
              companySummaryOptional.get(),
              LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(),
              LinkTypeEnum.EMPLOYEE.getLabelKey(),
              contact.getFullName(),
              AfricinvestEntityEnumType.CONTACT,
              DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());

      dynamicLinkRepo.save(dynamicLink);
    }
    if (savedDynamicLink == null && entitySummaryOptional.isPresent()) {
      DynamicLink dynamicLink =
          new DynamicLink(
              company,
              entitySummaryOptional.get(),
              LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(),
              LinkTypeEnum.EMPLOYEE.getLabelKey(),
              company.getSummary().getName(),
              company.getSummary().getType(),
              DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());
      dynamicLinkRepo.save(dynamicLink);
    }
  }


}
