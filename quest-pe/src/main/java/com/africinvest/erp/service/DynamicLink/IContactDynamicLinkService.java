package com.africinvest.erp.service.DynamicLink;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.dto.general.StaticCategoryDto;
import java.util.Optional;
import java.util.Set;

public interface IContactDynamicLinkService {

  void saveCompanyContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, String linkType,
      String linkSubtype, String typeIdentifier);

  void saveDealContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, String linkType,
      String linkSubtype, String typeIdentifier);

  public void deleteDealContactDynamicLinks(Company company, AfricinvestEntitySummary summary, String linkSubtype);


  public void deleteDealContactDynamicLinksWithLinkType(Company company, AfricinvestEntitySummary summary, String linkType);

  void saveFundraisingToContactDynamicLinks(AfricinvestEntitySummary summary, FundRaising fundRaising,
      AfricinvestEntitySummary userEntity, String linkType,
      String linkSubtype, String typeIdentifier);

  void deleteFundRaisingToContactDynamicLinksWithLinkType(FundRaising fundRaising, AfricinvestEntitySummary summary, String linkType,
      String linkSubType);

  void saveContactDynamicLinks(Contact savedContact);

  void saveContactOwnerDynamicLink(Contact contact);

  void saveContactIntroducersDynamicLink(Contact contact);

  void updateOwnerLinks(Contact contact, Contact contactToBeSave);

  void updateIntroducerLinks(Contact contact, Contact contactToBeSave);

  void saveDynamicLinks(
      Long companyId,
      Long entitySummaryId,
      Company company,
      Contact contact,
      Optional<AfricinvestEntitySummary> entitySummaryOptional);

  Set<StaticCategoryDto> mergeContactDynamicLinksCategories(Contact contact);

  Set<String> getCategoriesForModel(Contact contact);

  void deleteContactDynamicLinks(Long id);

  void createEmployerDynamicLink(Long companyId, Long id, Company company, Contact contact,
      Optional<AfricinvestEntitySummary> entitySummaryOptional);
}
