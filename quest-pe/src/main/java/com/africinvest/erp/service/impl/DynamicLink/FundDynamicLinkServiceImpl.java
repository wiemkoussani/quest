package com.africinvest.erp.service.impl.DynamicLink;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fund.FundDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundContactsRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.DynamicLink.IFundDynamicLinkService;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * element ---------------------- relationFor-relatedTo
 */
@Service
@AllArgsConstructor
public class FundDynamicLinkServiceImpl implements IFundDynamicLinkService {

  private final DynamicLinkRepository dynamicLinkRepo;
  private final ContactRepository contactRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final FundRepository fundRepository;
  private final CompanyRepository companyRepository;
  private final InvestorRepository investorRepository;
  private final FundContactsRepository fundContactsRepository;

  public List<DynamicLink> getDynamicLinkListBySummaryAndIdentifier(
      Long fundId, String typeIdentifier) {
    return dynamicLinkRepo.findAllByEntitySummary_IdAndTypeIdentifier(fundId, typeIdentifier);
  }

  public void deleteDynamicLinks(List<DynamicLink> dynamicLinkList) {
    dynamicLinkRepo.deleteAllByIdInBatch(dynamicLinkList.stream().map(DynamicLink::getId).toList());
  }

  public List<DynamicLink> getSavedDynamicLinksForSummaryList(
      List<Long> summaryIdListToSave, Long fundId, String typeIdentifier) {

    return dynamicLinkRepo.findByEntitySummary_IdInAndFund_IdAndTypeIdentifier(
        summaryIdListToSave, fundId, typeIdentifier);
  }

  /** */
  /**
   * key person and ...-------------------- fund-contacts
   */
  public void saveDeletableDynamicLinkForFundContacts(
      List<AfricinvestEntityDto> contactEntityListToSave,
      List<DynamicLink> savedDynamicLinkList,
      Long fundId,
      String typeIdentifier,
      String linkType,
      String linkSubType) {
    List<Long> contactIdListToSave =
        contactEntityListToSave.stream().map(AfricinvestEntityDto::getId).toList();

    List<Long> realContactIdListToSave =
        this.getContactIdListToSaveFromDynamicLinkListForFundContacts(
            contactIdListToSave, savedDynamicLinkList);

    List<DynamicLink> dynamicLinkListToBeDeleted =
        this.getDynamicLinkListToDeleteForFundContacts(contactIdListToSave, savedDynamicLinkList);

    this.deleteDynamicLinks(dynamicLinkListToBeDeleted);

    this.saveDynamicLinkFundContacts(
        fundId, typeIdentifier, realContactIdListToSave, linkType, linkSubType);
  }

  private void saveDynamicLinkFundContacts(
      Long fundId,
      String typeIdentifier,
      List<Long> contactIds,
      String linkType,
      String linkSubType) {
    Optional<AfricinvestEntitySummary> fundSummary =
        africinvestEntitySummaryRepository.findById(fundId);
    Optional<List<Contact>> contacts = contactRepository.findByIdIn(contactIds);
    List<DynamicLink> dynamicLinkListToSave = new ArrayList<>();
    if (fundSummary.isPresent() && contacts.isPresent()) {
      contacts
          .get()
          .forEach(
              contact -> {
                dynamicLinkListToSave.add(
                    new DynamicLink(
                        contact,
                        fundSummary.get(),
                        linkType,
                        linkSubType,
                        contact.getFullName(),
                        AfricinvestEntityEnumType.CONTACT,
                        typeIdentifier));
              });
    }
    dynamicLinkRepo.saveAll(dynamicLinkListToSave);
  }

  public List<Long> getContactIdListToSaveFromDynamicLinkListForFundContacts(
      List<Long> contactListIdsToSave, List<DynamicLink> savedDynamicLinks) {

    List<Long> savedContactsIds =
        savedDynamicLinks.stream()
            .filter(dynamicLink -> dynamicLink.getContact() != null)
            .map(dynamicLink -> dynamicLink.getContact().getId())
            .toList();

    return contactListIdsToSave.stream()
        .filter(idToSave -> !savedContactsIds.contains(idToSave))
        .toList();
  }

  private List<DynamicLink> getDynamicLinkListToDeleteForFundContacts(
      List<Long> contactIdList, List<DynamicLink> dynamicLinkList) {
    List<Long> savedContactsIds =
        dynamicLinkList.stream()
            .filter(dynamicLink -> dynamicLink.getContact() != null)
            .map(dynamicLink -> dynamicLink.getContact().getId())
            .toList();

    List<Long> contactIdListToBeDeleted =
        savedContactsIds.stream().filter(savedId -> !contactIdList.contains(savedId)).toList();
    return dynamicLinkList.stream()
        .filter(dynamicLink -> contactIdListToBeDeleted.contains(dynamicLink.getContact().getId()))
        .toList();
  }

  /**
   * key person and ...-------------------- contacts-fund
   */
  private List<Long> getRealContactIdListToSaveForContactsFund(
      List<Long> contactListIdsToSave, List<DynamicLink> savedDynamicLinks) {

    List<Long> savedContactsIds =
        savedDynamicLinks.stream()
            .map(dynamicLink -> dynamicLink.getEntitySummary().getId())
            .toList();

    return contactListIdsToSave.stream()
        .filter(idToSave -> !savedContactsIds.contains(idToSave))
        .toList();
  }

  private List<DynamicLink> getDynamicLinkListToDeleteForContactsFund(
      List<Long> contactIdList, List<DynamicLink> dynamicLinkList) {

    return getDynamicLinksToDelete(contactIdList, dynamicLinkList);
  }

  private List<DynamicLink> getDynamicLinksToDelete(
      List<Long> contactIdList, List<DynamicLink> dynamicLinkList) {
    List<Long> savedSummaryIdList =
        dynamicLinkList.stream()
            .map(dynamicLink -> dynamicLink.getEntitySummary().getId())
            .toList();

    List<Long> summaryIdListToBeDeleted =
        savedSummaryIdList.stream().filter(savedId -> !contactIdList.contains(savedId)).toList();
    return dynamicLinkList.stream()
        .filter(
            dynamicLink ->
                summaryIdListToBeDeleted.contains(dynamicLink.getEntitySummary().getId()))
        .toList();
  }

  public void saveDeletableDynamicLinkForContactsFund(
      List<AfricinvestEntityDto> summaryListToSave,
      List<DynamicLink> savedDynamicLinkList,
      Long fundId,
      String typeIdentifier,
      String linkType,
      String linkSubType) {
    List<Long> contactIdListToSave =
        summaryListToSave.stream().map(AfricinvestEntityDto::getId).toList();

    List<Long> realContactIdListToSave =
        this.getRealContactIdListToSaveForContactsFund(contactIdListToSave, savedDynamicLinkList);

    List<DynamicLink> dynamicLinkListToBeDeleted =
        this.getDynamicLinkListToDeleteForContactsFund(contactIdListToSave, savedDynamicLinkList);

    this.deleteDynamicLinks(dynamicLinkListToBeDeleted);
    saveDynamicLinkForContactsFund(
        fundId, typeIdentifier, realContactIdListToSave, linkType, linkSubType);
  }

  private void saveDynamicLinkForContactsFund(
      Long fundId,
      String typeIdentifier,
      List<Long> contactIds,
      String linkType,
      String linkSubType) {
    Optional<Fund> fund = fundRepository.findById(fundId);
    List<AfricinvestEntitySummary> contactsSummary =
        africinvestEntitySummaryRepository.findAllByIdIn(contactIds);
    Optional<AfricinvestEntitySummary> fundSummary =
        africinvestEntitySummaryRepository.findById(fundId);
    Optional<List<Contact>> contacts = contactRepository.findByIdIn(contactIds);
    List<DynamicLink> dynamicLinkListToSave = new ArrayList<>();
    if (fundSummary.isPresent() && contacts.isPresent()) {
      contacts
          .get()
          .forEach(
              contact -> {
                dynamicLinkListToSave.add(
                    new DynamicLink(
                        fund.get(),
                        contactsSummary.stream()
                            .filter(
                                contactSummary -> contactSummary.getId().equals(contact.getId()))
                            .findFirst()
                            .get(),
                        linkType,
                        linkSubType,
                        fundSummary.get().getName(),
                        AfricinvestEntityEnumType.FUND,
                        typeIdentifier));
              });
    }
    dynamicLinkRepo.saveAll(dynamicLinkListToSave);
  }

  /**
   * company management---------------------- fund-company
   */
  private List<Long> getIdListToSaveFromDynamicLinkListForFundCompany(
      List<Long> contactListIdsToSave,
      List<DynamicLink> savedDynamicLinks,
      Supplier<Function<DynamicLink, Long>> companyIdAccessor) {
    List<Long> savedContactsIds = savedDynamicLinks.stream().map(companyIdAccessor.get()).toList();
    return contactListIdsToSave.stream()
        .filter(idToSave -> !savedContactsIds.contains(idToSave))
        .toList();
  }

  private List<DynamicLink> getDynamicLinkListToDeleteForFundCompany(
      List<Long> companyIdListToSave, List<DynamicLink> savedDynamicLinkList) {

    List<Long> savedCompanyManagementsIds =
        savedDynamicLinkList.stream().map(dynamicLink -> dynamicLink.getCompany().getId()).toList();

    List<Long> companyManagementIdListToBeDeleted =
        savedCompanyManagementsIds.stream()
            .filter(savedId -> !companyIdListToSave.contains(savedId))
            .toList();

    return savedDynamicLinkList.stream()
        .filter(
            dynamicLink ->
                companyManagementIdListToBeDeleted.contains(dynamicLink.getCompany().getId()))
        .toList();
  }

  public void saveDeletableDynamicLinkForFundCompany(
      List<AfricinvestEntityDto> summaryListToSave,
      List<DynamicLink> savedDynamicLinkList,
      Long fundId,
      String typeIdentifier,
      Supplier<Function<DynamicLink, Long>> idAccessorFunction,
      String linkType,
      String linkSubType) {
    List<Long> companyIdListToSave =
        summaryListToSave.stream().map(AfricinvestEntityDto::getId).toList();

    List<Long> realIdListToSave =
        this.getIdListToSaveFromDynamicLinkListForFundCompany(
            companyIdListToSave, savedDynamicLinkList, idAccessorFunction);

    List<DynamicLink> dynamicLinkListToBeDeleted =
        this.getDynamicLinkListToDeleteForFundCompany(companyIdListToSave, savedDynamicLinkList);

    this.deleteDynamicLinks(dynamicLinkListToBeDeleted);

    saveDynamicLinkFundCompany(fundId, typeIdentifier, realIdListToSave, linkType, linkSubType);
  }

  private void saveDynamicLinkFundCompany(
      Long fundId,
      String typeIdentifier,
      List<Long> contactIds,
      String linkType,
      String linkSubType) {
    Optional<AfricinvestEntitySummary> fundSummary =
        africinvestEntitySummaryRepository.findById(fundId);
    Optional<List<Company>> companies = companyRepository.findByIdIn(contactIds);
    List<DynamicLink> dynamicLinkListToSave = new ArrayList<>();
    if (fundSummary.isPresent() && companies.isPresent()) {
      companies
          .get()
          .forEach(
              company -> {
                dynamicLinkListToSave.add(
                    new DynamicLink(
                        company,
                        fundSummary.get(),
                        linkType,
                        linkSubType,
                        company.getName(),
                        AfricinvestEntityEnumType.COMPANY,
                        typeIdentifier));
              });
    }
    dynamicLinkRepo.saveAll(dynamicLinkListToSave);
  }

  /**
   * ---------------------- company-fund
   */
  private List<Long> getRealCompanyIdListToSaveForCompanyFund(
      List<Long> companyListIdsToSave, List<DynamicLink> savedDynamicLinks) {

    List<Long> savedCompanyIds =
        savedDynamicLinks.stream()
            .map(dynamicLink -> dynamicLink.getEntitySummary().getId())
            .toList();

    return companyListIdsToSave.stream()
        .filter(idToSave -> !savedCompanyIds.contains(idToSave))
        .toList();
  }

  private List<DynamicLink> getDynamicLinkListToDeleteForCompanyFund(
      List<Long> companyIdList, List<DynamicLink> dynamicLinkList) {

    return getDynamicLinksToDelete(companyIdList, dynamicLinkList);
  }

  public void saveDeletableDynamicLinkForCompanyFund(
      List<AfricinvestEntityDto> summaryListToSave,
      List<DynamicLink> savedDynamicLinkList,
      Long fundId,
      String typeIdentifier,
      String linkType,
      String linkSubType) {
    List<Long> companyIdListToSave =
        summaryListToSave.stream().map(AfricinvestEntityDto::getId).toList();

    List<Long> realCompanyIdListToSave =
        this.getRealCompanyIdListToSaveForCompanyFund(companyIdListToSave, savedDynamicLinkList);

    List<DynamicLink> dynamicLinkListToBeDeleted =
        this.getDynamicLinkListToDeleteForCompanyFund(companyIdListToSave, savedDynamicLinkList);

    this.deleteDynamicLinks(dynamicLinkListToBeDeleted);
    saveDynamicLinkForCompanyFund(
        fundId, typeIdentifier, realCompanyIdListToSave, linkType, linkSubType);
  }

  private void saveDynamicLinkForCompanyFund(
      Long fundId,
      String typeIdentifier,
      List<Long> contactIds,
      String linkType,
      String linkSubType) {
    Optional<Fund> fund = fundRepository.findById(fundId);

    List<AfricinvestEntitySummary> contactsSummary =
        africinvestEntitySummaryRepository.findAllByIdIn(contactIds);

    Optional<AfricinvestEntitySummary> fundSummary =
        africinvestEntitySummaryRepository.findById(fundId);

    Optional<List<Company>> companies = companyRepository.findByIdIn(contactIds);

    List<DynamicLink> dynamicLinkListToSave = new ArrayList<>();
    if (fundSummary.isPresent() && companies.isPresent()) {
      companies
          .get()
          .forEach(
              company ->
                  dynamicLinkListToSave.add(
                      new DynamicLink(
                          fund.get(),
                          contactsSummary.stream()
                              .filter(
                                  contactSummary -> contactSummary.getId().equals(company.getId()))
                              .findFirst()
                              .get(),
                          linkType,
                          linkSubType,
                          fundSummary.get().getName(),
                          AfricinvestEntityEnumType.FUND,
                          typeIdentifier)));
    }
    dynamicLinkRepo.saveAll(dynamicLinkListToSave);
  }

  /**
   * ---------------------- fund-Investor
   */
  private List<Long> getIdListToSaveFromDynamicLinkListFundInvestor(
      List<Long> contactListIdsToSave,
      List<DynamicLink> savedDynamicLinks,
      Supplier<Function<DynamicLink, Long>> companyIdAccessor) {
    List<Long> savedContactsIds = savedDynamicLinks.stream().map(companyIdAccessor.get()).toList();
    return contactListIdsToSave.stream()
        .filter(idToSave -> !savedContactsIds.contains(idToSave))
        .toList();
  }

  private List<DynamicLink> getDynamicLinkListToDeleteForFundInvestor(
      List<Long> companyIdListToSave, List<DynamicLink> savedDynamicLinkList) {

    List<Long> savedCompanyManagementsIds =
        savedDynamicLinkList.stream()
            .map(dynamicLink -> dynamicLink.getInvestor().getId())
            .toList();

    List<Long> companyManagementIdListToBeDeleted =
        savedCompanyManagementsIds.stream()
            .filter(savedId -> !companyIdListToSave.contains(savedId))
            .toList();

    return savedDynamicLinkList.stream()
        .filter(
            dynamicLink ->
                companyManagementIdListToBeDeleted.contains(dynamicLink.getInvestor().getId()))
        .toList();
  }

  public void saveDeletableDynamicLinkForFundInvestor(
      List<AfricinvestEntityDto> summaryListToSave,
      List<DynamicLink> savedDynamicLinkList,
      Long fundId,
      String typeIdentifier,
      Supplier<Function<DynamicLink, Long>> idAccessorFunction,
      String linkType,
      String linkSubType) {
    List<Long> companyIdListToSave =
        summaryListToSave.stream().map(AfricinvestEntityDto::getId).toList();

    List<Long> realIdListToSave =
        this.getIdListToSaveFromDynamicLinkListFundInvestor(
            companyIdListToSave, savedDynamicLinkList, idAccessorFunction);

    List<DynamicLink> dynamicLinkListToBeDeleted =
        this.getDynamicLinkListToDeleteForFundInvestor(companyIdListToSave, savedDynamicLinkList);

    this.deleteDynamicLinks(dynamicLinkListToBeDeleted);
    saveDynamicLinkFundCompanyFundInvestor(
        fundId, typeIdentifier, realIdListToSave, linkType, linkSubType);
  }

  private void saveDynamicLinkFundCompanyFundInvestor(
      Long fundId,
      String typeIdentifier,
      List<Long> contactIds,
      String linkType,
      String linkSubType) {
    Optional<AfricinvestEntitySummary> fundSummary =
        africinvestEntitySummaryRepository.findById(fundId);
    Optional<List<Investor>> investors = investorRepository.findByIdIn(contactIds);
    List<DynamicLink> dynamicLinkListToSave = new ArrayList<>();
    if (fundSummary.isPresent() && investors.isPresent()) {
      investors
          .get()
          .forEach(
              investor -> {
                dynamicLinkListToSave.add(
                    new DynamicLink(
                        investor,
                        fundSummary.get(),
                        linkType,
                        linkSubType,
                        investor.getSummary().getName(),
                        AfricinvestEntityEnumType.INVESTOR,
                        typeIdentifier));
              });
    }
    dynamicLinkRepo.saveAll(dynamicLinkListToSave);
  }

  /**
   * ---------------------- Investor-fund
   */
  private List<Long> getRealCompanyIdListToSaveForInvestorFund(
      List<Long> summaryIdListToSave, List<DynamicLink> savedDynamicLinks) {

    List<Long> savedSummaryIdsInSavedDynamicLinks =
        savedDynamicLinks.stream()
            .map(dynamicLink -> dynamicLink.getEntitySummary().getId())
            .toList();

    return summaryIdListToSave.stream()
        .filter(idToSave -> !savedSummaryIdsInSavedDynamicLinks.contains(idToSave))
        .toList();
  }

  private List<DynamicLink> getDynamicLinkListToDeleteForInvestorFund(
      List<Long> companyIdList, List<DynamicLink> dynamicLinkList) {

    return getDynamicLinksToDelete(companyIdList, dynamicLinkList);
  }

  public void saveDeletableDynamicLinkForInvestorFund(
      List<AfricinvestEntityDto> summaryListToSave,
      List<DynamicLink> savedDynamicLinkList,
      Long fundId,
      String typeIdentifier,
      String linkType,
      String linkSubType) {
    List<Long> summaryIdListToSave =
        summaryListToSave.stream().map(AfricinvestEntityDto::getId).toList();

    List<Long> realCompanyIdListToSave =
        this.getRealCompanyIdListToSaveForInvestorFund(summaryIdListToSave, savedDynamicLinkList);

    List<DynamicLink> dynamicLinkListToBeDeleted =
        this.getDynamicLinkListToDeleteForInvestorFund(summaryIdListToSave, savedDynamicLinkList);

    this.deleteDynamicLinks(dynamicLinkListToBeDeleted);
    saveDynamicLinkForCompanyManagementInvestorFund(
        fundId, typeIdentifier, realCompanyIdListToSave, linkType, linkSubType);
  }

  private void saveDynamicLinkForCompanyManagementInvestorFund(
      Long fundId,
      String typeIdentifier,
      List<Long> contactIds,
      String linkType,
      String linkSubType) {
    Optional<Fund> fund = fundRepository.findById(fundId);

    List<AfricinvestEntitySummary> contactsSummary =
        africinvestEntitySummaryRepository.findAllByIdIn(contactIds);

    Optional<AfricinvestEntitySummary> fundSummary =
        africinvestEntitySummaryRepository.findById(fundId);

    Optional<List<Investor>> investors = investorRepository.findByIdIn(contactIds);

    List<DynamicLink> dynamicLinkListToSave = new ArrayList<>();
    if (fundSummary.isPresent() && investors.isPresent()) {
      investors
          .get()
          .forEach(
              investor ->
                  dynamicLinkListToSave.add(
                      new DynamicLink(
                          fund.get(),
                          contactsSummary.stream()
                              .filter(
                                  contactSummary -> contactSummary.getId().equals(investor.getId()))
                              .findFirst()
                              .get(),
                          linkType,
                          linkSubType,
                          fundSummary.get().getName(),
                          AfricinvestEntityEnumType.FUND,
                          typeIdentifier)));
    }
    dynamicLinkRepo.saveAll(dynamicLinkListToSave);
  }

  @Override
  public void saveDynamicLinksForContactsAndFund(FundDto fundDto, Fund fund) {
    if (fundDto.getLegalRepresentative() != null) {
      saveDynamicLinksForFundAndContact(fund, fundDto.getLegalRepresentative(),
          DynamicLinkTypeIdentifierEnum.FUND_LEGAL_REPRESENTATIVE.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.CONTACT_LEGAL_REPRESENTATIVE.getLabelKey(), LinkTypeEnum.FUND_LEGAL_REPRESENTATIVE.getLabelKey());
    }
    if (fundDto.getIcComposition() != null) {
      saveDynamicLinksForFundAndContact(fund, fundDto.getIcComposition(), DynamicLinkTypeIdentifierEnum.FUND_IC_COMPOSITION.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.CONTACT_IC_COMPOSITION.getLabelKey(), LinkTypeEnum.IC_COMPOSITION.getLabelKey());
    }
    if (fundDto.getAcComposition() != null) {
      saveDynamicLinksForFundAndContact(fund, fundDto.getAcComposition(), DynamicLinkTypeIdentifierEnum.FUND_AC_COMPOSITION.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.CONTACT_AC_COMPOSITION.getLabelKey(), LinkTypeEnum.AC_COMPOSITION.getLabelKey());
    }
    if (fundDto.getKeyPerson() != null) {
      saveDynamicLinksForFundAndContact(fund, fundDto.getKeyPerson(), DynamicLinkTypeIdentifierEnum.FUND_KEY_PERSON.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.CONTACT_KEY_PERSON.getLabelKey(), LinkTypeEnum.KEY_PERSON.getLabelKey());
    }
    if (fundDto.getManagementCompany() != null) {
      saveDynamicLinkForCompanyAndFund(fund, DynamicLinkTypeIdentifierEnum.FUND_COMPANY_MANAGEMENT.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.COMPANY_MANAGEMENT_FUND_MANAGEMENT.getLabelKey(), LinkTypeEnum.MANAGEMENT_COMPANY.getLabelKey(),
          fundDto.getManagementCompany());
      saveDynamicLinkForInvestorFund(fund, fundDto.getManagementCompany());
    }
    if (fundDto.getPlacementAgent() != null) {
      saveDynamicLinksForFundAndContact(fund, fundDto.getPlacementAgent(),
          DynamicLinkTypeIdentifierEnum.FUND_CONTACT_PLACEMENT_AGENT.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.CONTACT_FUND_PLACEMENT_AGENT.getLabelKey(), LinkTypeEnum.FUND_PLACEMENT_AGENT.getLabelKey());
      saveDynamicLinkForCompanyAndFund(fund, DynamicLinkTypeIdentifierEnum.FUND_COMPANY_PLACEMENT_AGENT.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.COMPANY_FUND_PLACEMENT_AGENT.getLabelKey(), LinkTypeEnum.FUND_PLACEMENT_AGENT.getLabelKey(),
          fundDto.getPlacementAgent());
    }
  }

  public void saveDynamicLinkForCompanyAndFund(Fund fund, String fundRelationTypeIdentifier, String companyRelationTypeIdentifier,
      String linkSubType, List<AfricinvestEntityDto> companies) {

    List<DynamicLink> savedDynamicLinkListForFund = getDynamicLinkListBySummaryAndIdentifier(fund.getId(),
        fundRelationTypeIdentifier);

    List<DynamicLink> savedDynamicLinksForSummaryList = getSavedDynamicLinksForSummaryList(
        savedDynamicLinkListForFund.stream().map(savedLink -> savedLink.getCompany().getId()).toList(), fund.getId(),
        companyRelationTypeIdentifier);

    saveDeletableDynamicLinkForCompanyFund(companies, savedDynamicLinksForSummaryList, fund.getId(),
        companyRelationTypeIdentifier, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(), linkSubType);

    saveDeletableDynamicLinkForFundCompany(companies, savedDynamicLinkListForFund, fund.getId(),
        fundRelationTypeIdentifier, () -> dynamicLink1 -> dynamicLink1.getCompany().getId(),
        LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(), linkSubType);
  }

  public void saveDynamicLinksForFundAndContact(Fund fund, List<AfricinvestEntityDto> suummaryList, String fundRelationTypeIdentifier,
      String contactRelationTypeIdentifier, String linkSubType) {

    List<DynamicLink> savedDynamicLinkListForFund = getDynamicLinkListBySummaryAndIdentifier(fund.getId(),
        fundRelationTypeIdentifier);

    List<DynamicLink> savedDynamicLinkForContactsFund = getSavedDynamicLinksForSummaryList(
        savedDynamicLinkListForFund.stream().map(savedLink -> savedLink.getContact().getId()).toList(), fund.getId(),
        contactRelationTypeIdentifier);

    saveDeletableDynamicLinkForContactsFund(suummaryList, savedDynamicLinkForContactsFund, fund.getId(),
        contactRelationTypeIdentifier, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(), linkSubType);

    saveDeletableDynamicLinkForFundContacts(suummaryList, savedDynamicLinkListForFund, fund.getId(),
        fundRelationTypeIdentifier, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(), linkSubType);
  }

  public void saveDynamicLinkForInvestorFund(Fund fund, List<AfricinvestEntityDto> investors) {
    List<DynamicLink> savedDynamicLinkListForInvestorFund = getDynamicLinkListBySummaryAndIdentifier(fund.getId(),
        DynamicLinkTypeIdentifierEnum.FUND_COMPANY_MANAGEMENT_INVESTOR.getLabelKey());

    List<DynamicLink> savedDynamicLinkListForFundInvestor = getSavedDynamicLinksForSummaryList(
        savedDynamicLinkListForInvestorFund.stream().map(savedLink -> savedLink.getInvestor().getId()).toList(), fund.getId(),
        DynamicLinkTypeIdentifierEnum.COMPANY_MANAGEMENT_INVESTOR_FUND.getLabelKey());

    saveDeletableDynamicLinkForInvestorFund(investors, savedDynamicLinkListForFundInvestor, fund.getId(),
        DynamicLinkTypeIdentifierEnum.COMPANY_MANAGEMENT_INVESTOR_FUND.getLabelKey(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.MANAGEMENT_COMPANY.getLabelKey());

    saveDeletableDynamicLinkForFundInvestor(investors, savedDynamicLinkListForInvestorFund, fund.getId(),
        DynamicLinkTypeIdentifierEnum.FUND_COMPANY_MANAGEMENT_INVESTOR.getLabelKey(),
        () -> dynamicLink1 -> dynamicLink1.getInvestor().getId(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.MANAGEMENT_COMPANY.getLabelKey());
  }

  private void addDynamicLink(String linkType, String linkSubType, String entityName, AfricinvestEntityEnumType entityType,
      Set<DynamicLinkDto> result) {
    DynamicLinkDto dynamicLinkDto = new DynamicLinkDto();
    dynamicLinkDto.setLinkType(linkType);
    dynamicLinkDto.setLinkSubType(linkSubType);
    dynamicLinkDto.setEntity(new AfricinvestEntityDto(null, entityName, entityType));
    result.add(dynamicLinkDto);
  }

  @Override
  public Set<DynamicLinkDto> getFundLinks(Long fundId) {
    Set<DynamicLinkDto> result = new HashSet<>();
    Fund fund = fundRepository.findById(fundId).orElse(null);
    if (fund == null) {
      throw new FundNotFoundException();
    }

    this.addFundContactsLinks(fundId, result);
    this.addDynamicLinkList(fund.getKeyPerson(), LinkTypeEnum.KEY_PERSON.getParentLinkType().getLabelKey(),
        LinkTypeEnum.KEY_PERSON.getLabelKey(), result);
    this.addDynamicLinkList(fund.getAcComposition().stream().toList(), LinkTypeEnum.AC_COMPOSITION.getParentLinkType().getLabelKey(),
        LinkTypeEnum.AC_COMPOSITION.getLabelKey(), result);
    this.addDynamicLinkList(fund.getManagementCompany().stream().toList(),
        LinkTypeEnum.MANAGEMENT_COMPANY.getParentLinkType().getLabelKey(), LinkTypeEnum.MANAGEMENT_COMPANY.getLabelKey(), result);
    this.addDynamicLinkList(fund.getPlacementAgent(), LinkTypeEnum.FUND_PLACEMENT_AGENT.getParentLinkType().getLabelKey(),
        LinkTypeEnum.FUND_PLACEMENT_AGENT.getLabelKey(), result);
    this.addDynamicLinkList(fund.getLegalRepresentative(), LinkTypeEnum.FUND_LEGAL_REPRESENTATIVE.getParentLinkType().getLabelKey(),
        LinkTypeEnum.FUND_LEGAL_REPRESENTATIVE.getLabelKey(), result);
    this.addDynamicLinkList(fund.getIcComposition().stream().toList(), LinkTypeEnum.IC_COMPOSITION.getParentLinkType().getLabelKey(),
        LinkTypeEnum.IC_COMPOSITION.getLabelKey(), result);

    return result;
  }

  private void addFundContactsLinks(Long fundId, Set<DynamicLinkDto> result) {
    List<FundContacts> contactFunds = fundContactsRepository.findAllByFundId(fundId);
    contactFunds.forEach(contactFund -> {
      String investorName = contactFund.getInvestor().getSummary().getName();
      String entityName = contactFund.getVehicle() == null ? investorName : investorName + "-" + contactFund.getVehicle().getName();

      AfricinvestEntityEnumType entityType =
          contactFund.getVehicle() == null ? AfricinvestEntityEnumType.INVESTOR_CONTACT : AfricinvestEntityEnumType.VEHICLE_CONTACT;

      addFundContactsMember(entityName, entityType, contactFund.getFundRaising(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
          LinkTypeEnum.FUNDRAISING.getLabelKey(), result);
      addFundContactsMember(entityName, entityType, contactFund.getAdministration(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
          LinkTypeEnum.ADMINISTRATION.getLabelKey(), result);
      addFundContactsMember(entityName, entityType, contactFund.getLegal(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
          LinkTypeEnum.LEGAL.getLabelKey(), result);
      addFundContactsMember(entityName, entityType, contactFund.getMonitoring(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
          LinkTypeEnum.MONITORING.getLabelKey(), result);
      addFundContactsMember(entityName, entityType, contactFund.getAcMember(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
          LinkTypeEnum.AC_MEMBER.getLabelKey(), result);
      addFundContactsMember(entityName, entityType, contactFund.getSignatory(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
          LinkTypeEnum.SIGNATORY.getLabelKey(), result);
      addFundContactsMember(entityName, entityType, contactFund.getCapitalCalls(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
          LinkTypeEnum.CAPITAL_CALLS.getLabelKey(), result);
      addFundContactsMember(entityName, entityType, contactFund.getProxyAcMember(), LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
          LinkTypeEnum.PROXY_AC_MEMBER.getLabelKey(), result);
    });
  }

  private void addFundContactsMember(String investorName, AfricinvestEntityEnumType entityType, List<Contact> entities, String linkType,
      String linkSubType, Set<DynamicLinkDto> result) {
    entities.forEach(entity -> {
      addDynamicLink(linkType, linkSubType, investorName + " - " + entity.getFullName(), entityType, result);
    });
  }

  private void addDynamicLinkList(
      List<AfricinvestEntity> entities,
      String linkType,
      String linkSubType,
      Set<DynamicLinkDto> result) {
    entities.forEach(
        africinvestEntity -> {
          addDynamicLink(
              linkType,
              linkSubType,
              africinvestEntity.getSummary().getName(),
              africinvestEntity.getEntityType(),
              result);
        });
  }

}
