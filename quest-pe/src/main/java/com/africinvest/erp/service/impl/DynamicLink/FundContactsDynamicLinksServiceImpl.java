package com.africinvest.erp.service.impl.DynamicLink;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.fund.FundContactsDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.DynamicLink.IFundContactDynamicLinkService;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FundContactsDynamicLinksServiceImpl implements IFundContactDynamicLinkService {

  private final DynamicLinkRepository dynamicLinkRepo;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  @Override
  public void createDynamicLinkForContactsAndFundAndInvestor(
      FundContactsDto fundContactsDto,
      FundContacts fundContacts,
      List<Contact> contactList,
      Investor investor,
      Fund fund,
      String linkType,
      String linkSubType,
      String entityName,
      String typeIdentifier,
      AfricinvestEntityEnumType entityType) {
    List<DynamicLink> savedDynamicLinks =
        dynamicLinkRepo.findByFundContacts_IdAndTypeIdentifier(
            fundContacts.getId(), typeIdentifier);

    if (contactList.isEmpty() && savedDynamicLinks != null && !savedDynamicLinks.isEmpty()) {
      dynamicLinkRepo.deleteAllById(savedDynamicLinks.stream().map(DynamicLink::getId).toList());
    }
    contactList.forEach(
        contact -> {
          createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, fundContacts, investor, fund, linkType, linkSubType, entityName,
              typeIdentifier, entityType, contact,
              savedDynamicLinks);
        });
  }

  public void createDynamicLinkForContactsAndFundAndInvestor(FundContactsDto fundContactsDto, FundContacts fundContacts, Investor investor,
      Fund fund, String linkType,
      String linkSubType, String entityName, String typeIdentifier, AfricinvestEntityEnumType entityType, Contact contact,
      List<DynamicLink> savedDynamicLinks) {
    Optional<AfricinvestEntitySummary> contactSummaryOptional = africinvestEntitySummaryRepository.findById(contact.getId());
    Optional<AfricinvestEntitySummary> fundSummaryOptional = africinvestEntitySummaryRepository.findById(fund.getId());
    Optional<AfricinvestEntitySummary> investorSummaryOptional = africinvestEntitySummaryRepository.findById(investor.getId());
    if (contactSummaryOptional.isPresent() && investorSummaryOptional.isPresent() && fundSummaryOptional.isPresent()
        && fundContacts != null) {
      if (savedDynamicLinks == null || savedDynamicLinks.isEmpty()) {
        this.saveAllLink(fundContactsDto, fundContacts, investor, fund, linkType, linkSubType, entityName, typeIdentifier, entityType,
            contact, contactSummaryOptional, fundSummaryOptional, investorSummaryOptional);

      } else {

        DynamicLink savedContactDynamicLink =
            savedDynamicLinks.stream()
                .filter(link -> link.getEntitySummary().getType().equals(AfricinvestEntityEnumType.CONTACT))
                .findFirst().orElse(null);

        if (savedContactDynamicLink != null
            && (!savedContactDynamicLink.getEntitySummary().getId().equals(contact.getId())
            || !savedContactDynamicLink.getInvestor().getId().equals(investor.getId())
            || !savedContactDynamicLink.getFund().getId().equals(fund.getId()))) {
          Long contactLinkId =
              savedDynamicLinks.stream()
                  .filter(link -> link.getEntitySummary().getType().equals(AfricinvestEntityEnumType.CONTACT))
                  .findFirst()
                  .map(DynamicLink::getId).orElse(null);
          Long fundLinkId = savedDynamicLinks.stream()
              .filter(link -> link.getEntitySummary().getType().equals(AfricinvestEntityEnumType.FUND))
              .findFirst().map(DynamicLink::getId).orElse(null);
          Long investorLinkId = savedDynamicLinks.stream()
              .filter(link -> link.getEntitySummary().getType().equals(AfricinvestEntityEnumType.INVESTOR))
              .findFirst()
              .map(DynamicLink::getId)
              .orElse(null);

          this.updateAllLinks(fundContactsDto, fundContacts, investor, fund, linkType, linkSubType, entityName, typeIdentifier, entityType,
              contactLinkId, investorLinkId, fundLinkId, contactSummaryOptional, fundSummaryOptional, investorSummaryOptional, contact);
        }
      }
    }
  }

  public void saveAllLink(
      FundContactsDto fundContactsDto,
      FundContacts fundContacts,
      Investor investor,
      Fund fund,
      String linkType,
      String linkSubType,
      String entityName,
      String typeIdentifier,
      AfricinvestEntityEnumType entityType,
      Contact contact,
      Optional<AfricinvestEntitySummary> contactSummaryOptional,
      Optional<AfricinvestEntitySummary> fundSummaryOptional,
      Optional<AfricinvestEntitySummary> investorSummaryOptional) {
    saveDynamicLinkForContact(
        fundContacts,
        investor,
        fund,
        linkType,
        linkSubType,
        entityName,
        typeIdentifier,
        entityType,
        -1L,
        contactSummaryOptional);
    saveDynamicLinkForFund(
        fundContacts,
        investor,
        contact,
        linkType,
        linkSubType,
        this.getEntityForFund(fundContactsDto, contact),
        typeIdentifier,
        this.getEntityTypeEnumForFund(),
        -1L,
        fundSummaryOptional);
    saveDynamicLinkForInvestor(
        fundContacts,
        fund,
        contact,
        linkType,
        linkSubType,
        this.getEntityForInvestor(fundContactsDto, contact),
        typeIdentifier,
        this.getEntityTypeEnumForInvestor(),
        -1L,
        investorSummaryOptional);
  }

  public void updateAllLinks(
      FundContactsDto fundContactsDto,
      FundContacts fundContacts,
      Investor investor,
      Fund fund,
      String linkType,
      String linkSubType,
      String entityName,
      String typeIdentifier,
      AfricinvestEntityEnumType entityType,
      Long contactLinkId,
      Long investorLinkId,
      Long fundLinkId,
      Optional<AfricinvestEntitySummary> contactSummaryOptional,
      Optional<AfricinvestEntitySummary> fundSummaryOptional,
      Optional<AfricinvestEntitySummary> investorSummaryOptional,
      Contact contact) {
    saveDynamicLinkForContact(
        fundContacts,
        investor,
        fund,
        linkType,
        linkSubType,
        entityName,
        typeIdentifier,
        entityType,
        contactLinkId,
        contactSummaryOptional);
    saveDynamicLinkForFund(
        fundContacts,
        investor,
        contact,
        linkType,
        linkSubType,
        this.getEntityForFund(fundContactsDto, contact),
        typeIdentifier,
        this.getEntityTypeEnumForFund(),
        fundLinkId,
        fundSummaryOptional);
    saveDynamicLinkForInvestor(
        fundContacts,
        fund,
        contact,
        linkType,
        linkSubType,
        this.getEntityForInvestor(fundContactsDto, contact),
        typeIdentifier,
        this.getEntityTypeEnumForInvestor(),
        investorLinkId,
        investorSummaryOptional);
  }

  public void saveDynamicLinkForFund(
      FundContacts fundContacts,
      Investor investor,
      Contact contact,
      String linkType,
      String linkSubType,
      String entityName,
      String typeIdentifier,
      AfricinvestEntityEnumType entityType,
      Long id,
      Optional<AfricinvestEntitySummary> fundSummaryOptional) {
    DynamicLink dynamicLink =
        new DynamicLink(
            fundContacts,
            contact,
            investor,
            fundSummaryOptional.get(),
            linkType,
            linkSubType,
            entityName,
            entityType,
            typeIdentifier);
    if (id != -1) {
      dynamicLink.setId(id);
    }
    dynamicLinkRepo.save(dynamicLink);
  }

  public void saveDynamicLinkForInvestor(
      FundContacts fundContacts,
      Fund fund,
      Contact contact,
      String linkType,
      String linkSubType,
      String entityName,
      String typeIdentifier,
      AfricinvestEntityEnumType entityType,
      Long id,
      Optional<AfricinvestEntitySummary> investorSummaryOptional) {
    DynamicLink dynamicLink =
        new DynamicLink(
            fundContacts,
            contact,
            fund,
            investorSummaryOptional.get(),
            linkType,
            linkSubType,
            entityName,
            entityType,
            typeIdentifier);
    if (id != -1) {
      dynamicLink.setId(id);
    }
    dynamicLinkRepo.save(dynamicLink);
  }

  public void saveDynamicLinkForContact(
      FundContacts fundContacts,
      Investor investor,
      Fund fund,
      String linkType,
      String linkSubType,
      String entityName,
      String typeIdentifier,
      AfricinvestEntityEnumType entityType,
      Long id,
      Optional<AfricinvestEntitySummary> contactSummaryOptional) {
    DynamicLink dynamicLink =
        new DynamicLink(
            fundContacts,
            investor,
            fund,
            contactSummaryOptional.get(),
            linkType,
            linkSubType,
            entityName,
            entityType,
            typeIdentifier);
    if (id != -1) {
      dynamicLink.setId(id);
    }
    dynamicLinkRepo.save(dynamicLink);
  }

  public String getEntityForInvestor(FundContactsDto fundContactsDto, Contact contact) {
    return fundContactsDto.getFund().getName() + "-" + contact.getFullName();
  }

  public String getEntityForFund(FundContactsDto fundContactsDto, Contact contact) {
    return fundContactsDto.getInvestor().getInvestorEntity().getName()
        + "-"
        + contact.getFullName();
  }

  @Override
  public String getEntityForContact(FundContactsDto fundContactsDto) {
    return fundContactsDto.getFund().getName()
        + "-"
        + fundContactsDto.getInvestor().getInvestorEntity().getName();
  }

  public AfricinvestEntityEnumType getEntityTypeEnumForFund() {
    return AfricinvestEntityEnumType.INVESTOR_CONTACT;
  }

  public AfricinvestEntityEnumType getEntityTypeEnumForInvestor() {
    return AfricinvestEntityEnumType.FUND_CONTACT;
  }

  @Override
  public AfricinvestEntityEnumType getEntityTypeEnumForContact() {
    return AfricinvestEntityEnumType.FUND_INVESTOR;
  }
}
