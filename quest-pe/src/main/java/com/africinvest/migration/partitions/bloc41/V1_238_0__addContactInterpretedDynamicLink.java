package com.africinvest.migration.partitions.bloc41;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.migration.SpringUtility;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_238_0__addContactInterpretedDynamicLink extends BaseJavaMigration {
  private final DynamicLinkRepository dynamicLinkRepo =
      SpringUtility.getBean(DynamicLinkRepository.class);
  private final ContactRepository contactRepository =
      SpringUtility.getBean(ContactRepository.class);
  private final FundRepository fundRepository = SpringUtility.getBean(FundRepository.class);
  private final CompanyRepository companyRepository =
      SpringUtility.getBean(CompanyRepository.class);
  private final InvestorRepository investorRepository =
      SpringUtility.getBean(InvestorRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Contact> allContacts = contactRepository.findAll();
    Set<DynamicLink> dynamicLinks = new HashSet<>();
    dynamicLinks.addAll(getFundGovernanceLinks());

    dynamicLinkRepo.saveAll(dynamicLinks);
  }

  private Set<DynamicLink> getFundGovernanceLinks() {
    Set<DynamicLink> dynamicLinksToSave = new HashSet<>();
    fundRepository
        .findAll()
        .forEach(
            fund -> {
              fund.getPlacementAgent()
                  .forEach(
                      africinvestEntity -> {
                        saveDynamicLinkForPlacementAgent(
                            fund, africinvestEntity, dynamicLinksToSave);
                      });
              fund.getKeyPerson()
                  .forEach(
                      africinvestEntity -> {
                        saveDynamicLinkForKeyPerson(
                            fund,
                            africinvestEntity,
                            dynamicLinksToSave,
                                DynamicLinkTypeIdentifierEnum.CONTACT_KEY_PERSON.getLabelKey(),
                                DynamicLinkTypeIdentifierEnum.FUND_KEY_PERSON.getLabelKey(),
                            LinkTypeEnum.KEY_PERSON.getLabelKey());
                      });

              fund.getManagementCompany()
                  .forEach(
                      africinvestEntity -> {
                        saveDynamicLinkForKeyPerson(
                            fund,
                            africinvestEntity,
                            dynamicLinksToSave,
                            DynamicLinkTypeIdentifierEnum.COMPANY_MANAGEMENT_FUND_MANAGEMENT.getLabelKey(),
                            DynamicLinkTypeIdentifierEnum.FUND_COMPANY_MANAGEMENT.getLabelKey(),
                            LinkTypeEnum.MANAGEMENT_COMPANY.getLabelKey());

                        Optional<Investor> investorOptional =
                            investorRepository.findById(africinvestEntity.getId());
                        if (investorOptional.isPresent()) {

                          saveDynamicLinkForFundAndInvestor(
                              fund,
                              dynamicLinksToSave,
                              investorOptional,
                              DynamicLinkTypeIdentifierEnum.COMPANY_MANAGEMENT_INVESTOR_FUND.getLabelKey(),
                              DynamicLinkTypeIdentifierEnum.FUND_COMPANY_MANAGEMENT_INVESTOR.getLabelKey(),
                              LinkTypeEnum.MANAGEMENT_COMPANY.getLabelKey());
                        }
                      });
              fund.getAcComposition()
                  .forEach(
                      africinvestEntity -> {
                        saveDynamicLinkForKeyPerson(
                            fund,
                            africinvestEntity,
                            dynamicLinksToSave,
                            DynamicLinkTypeIdentifierEnum.CONTACT_AC_COMPOSITION.getLabelKey(),
                            DynamicLinkTypeIdentifierEnum.FUND_AC_COMPOSITION.getLabelKey(),
                            LinkTypeEnum.AC_COMPOSITION.getLabelKey());
                      });
              fund.getIcComposition()
                  .forEach(
                      africinvestEntity -> {
                        saveDynamicLinkForKeyPerson(
                            fund,
                            africinvestEntity,
                            dynamicLinksToSave,
                            DynamicLinkTypeIdentifierEnum.CONTACT_IC_COMPOSITION.getLabelKey(),
                            DynamicLinkTypeIdentifierEnum.FUND_IC_COMPOSITION.getLabelKey(),
                            LinkTypeEnum.IC_COMPOSITION.getLabelKey());
                      });

              fund.getLegalRepresentative()
                  .forEach(
                      africinvestEntity -> {
                        saveDynamicLinkForKeyPerson(
                            fund,
                            africinvestEntity,
                            dynamicLinksToSave,
                            DynamicLinkTypeIdentifierEnum.CONTACT_LEGAL_REPRESENTATIVE.getLabelKey(),
                            DynamicLinkTypeIdentifierEnum.FUND_LEGAL_REPRESENTATIVE.getLabelKey(),
                            LinkTypeEnum.FUND_LEGAL_REPRESENTATIVE.getLabelKey());
                      });
            });

    return dynamicLinksToSave;
  }

  private void saveDynamicLinkForKeyPerson(
      Fund fund,
      AfricinvestEntity africinvestEntity,
      Set<DynamicLink> dynamicLinksToSaveIn,
      String contactTypeIdentifier,
      String fundTypeIdentifier,
      String linkSubType) {
    if (fund.getSummary() != null) {
      Optional<Contact> contactToSaveOptional =
          contactRepository.findById(africinvestEntity.getId());
      saveDynamicLinkKeyPersonFundAndContact(
          fund,
          dynamicLinksToSaveIn,
          contactToSaveOptional,
          fundTypeIdentifier,
          contactTypeIdentifier,
          linkSubType);
    }
  }

  private void saveDynamicLinkForPlacementAgent(
      Fund fund, AfricinvestEntity africinvestEntity, Set<DynamicLink> dynamicLinksToSave) {
    if (fund.getSummary() != null) {
      Optional<Contact> contactToSaveOptional =
          contactRepository.findById(africinvestEntity.getId());
      Optional<Company> companyToBeSaved = companyRepository.findById(africinvestEntity.getId());
      /*
            saveDynamicLinkFundAndContact(fund, dynamicLinksToSave, contactToSaveOptional);
      */
      saveDynamicLinkForKeyPerson(
          fund,
          africinvestEntity,
          dynamicLinksToSave,
          DynamicLinkTypeIdentifierEnum.COMPANY_FUND_PLACEMENT_AGENT.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.FUND_COMPANY_PLACEMENT_AGENT.getLabelKey(),
          LinkTypeEnum.FUND_PLACEMENT_AGENT.getLabelKey());

      saveDynamicLinkForFundAndCompany(
          fund,
          dynamicLinksToSave,
          companyToBeSaved,
          DynamicLinkTypeIdentifierEnum.COMPANY_FUND_PLACEMENT_AGENT.getLabelKey(),
          DynamicLinkTypeIdentifierEnum.FUND_COMPANY_PLACEMENT_AGENT.getLabelKey(),
          LinkTypeEnum.FUND_PLACEMENT_AGENT.getLabelKey());
    }
  }

  private static void saveDynamicLinkForFundAndCompany(
      Fund fund,
      Set<DynamicLink> dynamicLinksToSave,
      Optional<Company> companyToBeSaved,
      String companyTypeIdentifier,
      String fundTypeIdentifier,
      String linkSubType) {
    if (companyToBeSaved.isPresent()) {
      if (companyToBeSaved.get().getSummary() != null && fund.getSummary() != null) {
        dynamicLinksToSave.add(
            new DynamicLink(
                fund,
                companyToBeSaved.get().getSummary(),
                LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
                linkSubType,
                fund.getName(),
                AfricinvestEntityEnumType.FUND,
                companyTypeIdentifier));
        dynamicLinksToSave.add(
            new DynamicLink(
                companyToBeSaved.get(),
                fund.getSummary(),
                LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
                linkSubType,
                companyToBeSaved.get().getName(),
                AfricinvestEntityEnumType.COMPANY,
                fundTypeIdentifier));
      }
    }
  }

  private static void saveDynamicLinkForFundAndInvestor(
      Fund fund,
      Set<DynamicLink> dynamicLinksToSave,
      Optional<Investor> investorToBeSaved,
      String companyTypeIdentifier,
      String fundTypeIdentifier,
      String linkSubType) {
    if (investorToBeSaved.isPresent() && investorToBeSaved.get().getSummary() != null) {
      dynamicLinksToSave.add(
          new DynamicLink(
              fund,
              investorToBeSaved.get().getSummary(),
              LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
              linkSubType,
              investorToBeSaved.get().getSummary().getName(),
              AfricinvestEntityEnumType.FUND,
              companyTypeIdentifier));
      dynamicLinksToSave.add(
          new DynamicLink(
              investorToBeSaved.get(),
              fund.getSummary(),
              LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
              linkSubType,
              fund.getName(),
              AfricinvestEntityEnumType.INVESTOR,
              fundTypeIdentifier));
    }
  }

  private static void saveDynamicLinkFundAndContact(
      Fund fund, Set<DynamicLink> dynamicLinksToSave, Optional<Contact> contactToSaveOptional) {
    if (contactToSaveOptional.isPresent()) {
      dynamicLinksToSave.add(
          new DynamicLink(
              contactToSaveOptional.get(),
              fund.getSummary(),
              LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
              LinkTypeEnum.FUND_PLACEMENT_AGENT.getLabelKey(),
              contactToSaveOptional.get().getFullName(),
              AfricinvestEntityEnumType.CONTACT,
              DynamicLinkTypeIdentifierEnum.FUND_CONTACT_PLACEMENT_AGENT.getLabelKey()));
      dynamicLinksToSave.add(
          new DynamicLink(
              fund,
              contactToSaveOptional.get().getSummary(),
              LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
              LinkTypeEnum.FUND_PLACEMENT_AGENT.getLabelKey(),
              fund.getName(),
              AfricinvestEntityEnumType.FUND,
              DynamicLinkTypeIdentifierEnum.CONTACT_FUND_PLACEMENT_AGENT.getLabelKey()));
    }
  }

  private void saveDynamicLinkKeyPersonFundAndContact(
      Fund fund,
      Set<DynamicLink> dynamicLinksToSave,
      Optional<Contact> contactToSaveOptional,
      String fundTypeIdentifier,
      String contactTypeIdentifier,
      String linkSubType) {
    if (fund.getSummary() != null && (contactToSaveOptional.isPresent())) {
      dynamicLinksToSave.add(
          new DynamicLink(
              contactToSaveOptional.get(),
              fund.getSummary(),
              LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
              linkSubType,
              contactToSaveOptional.get().getFullName(),
              AfricinvestEntityEnumType.CONTACT,
              fundTypeIdentifier));
      dynamicLinksToSave.add(
          new DynamicLink(
              fund,
              contactToSaveOptional.get().getSummary(),
              LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
              linkSubType,
              fund.getName(),
              AfricinvestEntityEnumType.FUND,
              contactTypeIdentifier));
    }
  }
}
