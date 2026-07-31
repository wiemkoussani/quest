package com.africinvest.migration.partitions.bloc41;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.migration.SpringUtility;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_239_0__investorInterpretedDynamicLinks extends BaseJavaMigration {

  private final InvestorRepository investorRepository =
      SpringUtility.getBean(InvestorRepository.class);
  private final ContactRepository contactRepository =
      SpringUtility.getBean(ContactRepository.class);
  private final CompanyRepository companyRepository =
      SpringUtility.getBean(CompanyRepository.class);
  private final DynamicLinkRepository dynamicLinkRepo =
      SpringUtility.getBean(DynamicLinkRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    Set<DynamicLink> dynamicLinksToSave = new HashSet<>();
    List<Investor> investors = investorRepository.findAll();
    investors.forEach(
        investor -> {
          investor
              .getPlacementAgent()
              .forEach(
                  africinvestEntity -> {
                    Optional<Contact> contactOptional =
                        contactRepository.findById(africinvestEntity.getId());

                    Optional<Company> companyOptional =
                        companyRepository.findById(africinvestEntity.getId());

                    if (contactOptional.isPresent()) {
                      saveDynamicLinkForContactAndInvestor(
                          investor,
                          dynamicLinksToSave,
                          contactOptional,
                          DynamicLinkTypeIdentifierEnum.INVESTOR_KEY_CONTACT.getLabelKey(),
                          LinkTypeEnum.INVESTOR_PLACEMENT_AGENT.getLabelKey());
                    }
                    if (companyOptional.isPresent()) {
                      saveDynamicLinkForCompanyAndInvestor(
                          investor,
                          dynamicLinksToSave,
                          companyOptional,
                          DynamicLinkTypeIdentifierEnum.INVESTOR_KEY_CONTACT.getLabelKey(),
                          LinkTypeEnum.INVESTOR_PLACEMENT_AGENT.getLabelKey());
                    }
                  });
          if (investor.getInvestorEntity() != null) {
            Optional<Contact> contactOptional =
                contactRepository.findById(investor.getInvestorEntity().getId());
            Optional<Company> companyOptional =
                companyRepository.findById(investor.getInvestorEntity().getId());
            if (contactOptional.isPresent()) {
              saveDynamicLinkContactAndInvestor(
                  investor, dynamicLinksToSave, contactOptional, DynamicLinkTypeIdentifierEnum.INVESTOR.getLabelKey(), null);
            }
            if (companyOptional.isPresent()) {
              saveDynamicLinkForCompanyAndInvestor(
                  investor, dynamicLinksToSave, companyOptional, DynamicLinkTypeIdentifierEnum.INVESTOR.getLabelKey(), null);
            }
          }
        });
    dynamicLinkRepo.saveAll(dynamicLinksToSave);
  }

  private void saveDynamicLinkContactAndInvestor(
      Investor investor,
      Set<DynamicLink> dynamicLinksToSave,
      Optional<Contact> contactToBeSaved,
      String investorTypeIdentifier,
      String linkSubType) {
    if (contactToBeSaved.isPresent() && investor.getInvestorEntity() != null) {
      dynamicLinksToSave.add(
          new DynamicLink(
              investor,
              contactToBeSaved.get().getSummary(),
              LinkTypeScopeEnum.INVESTOR.getLabelKey(),
              linkSubType,
              contactToBeSaved.get().getFullName(),
              AfricinvestEntityEnumType.INVESTOR,
              investorTypeIdentifier));
      dynamicLinksToSave.add(
          new DynamicLink(
              contactToBeSaved.get(),
              investor.getSummary(),
              LinkTypeScopeEnum.INVESTOR.getLabelKey(),
              linkSubType,
              investor.getInvestorEntity().getName(),
              AfricinvestEntityEnumType.CONTACT,
              investorTypeIdentifier));
    }
  }

  private void saveDynamicLinkForContactAndInvestor(
      Investor investor,
      Set<DynamicLink> dynamicLinksToSave,
      Optional<Contact> contactToBeSaved,
      String investorTypeIdentifier,
      String linkSubType) {
    if (contactToBeSaved.isPresent() && investor.getInvestorEntity() != null) {
      dynamicLinksToSave.add(
          new DynamicLink(
              investor,
              contactToBeSaved.get().getSummary(),
              LinkTypeScopeEnum.INVESTOR_KEY_CONTACT.getLabelKey(),
              linkSubType,
              contactToBeSaved.get().getFullName(),
              AfricinvestEntityEnumType.INVESTOR,
              investorTypeIdentifier));
      dynamicLinksToSave.add(
          new DynamicLink(
              contactToBeSaved.get(),
              investor.getSummary(),
              LinkTypeScopeEnum.INVESTOR_KEY_CONTACT.getLabelKey(),
              linkSubType,
              investor.getInvestorEntity().getName(),
              AfricinvestEntityEnumType.CONTACT,
              investorTypeIdentifier));
    }
  }

  private void saveDynamicLinkForCompanyAndInvestor(
      Investor investor,
      Set<DynamicLink> dynamicLinksToSave,
      Optional<Company> companyToBeSaved,
      String investorTypeIdentifier,
      String linkSubType) {
    if (companyToBeSaved.isPresent() && companyToBeSaved.get().getSummary() != null) {
      dynamicLinksToSave.add(
          new DynamicLink(
              investor,
              companyToBeSaved.get().getSummary(),
              LinkTypeScopeEnum.INVESTOR.getLabelKey(),
              linkSubType,
              companyToBeSaved.get().getName(),
              AfricinvestEntityEnumType.INVESTOR,
              investorTypeIdentifier));
      dynamicLinksToSave.add(
          new DynamicLink(
              companyToBeSaved.get(),
              investor.getSummary(),
              LinkTypeScopeEnum.INVESTOR.getLabelKey(),
              linkSubType,
              investor.getInvestorEntity().getName(),
              AfricinvestEntityEnumType.COMPANY,
              investorTypeIdentifier));
    }
  }
}
