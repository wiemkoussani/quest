package com.africinvest.migration.partitions.bloc43;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class V1_248_0__addDealEsgHseDynamicLinks extends BaseJavaMigration {

    private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);
    private final FicheESGRepository ficheESGRepository = SpringUtility.getBean(FicheESGRepository.class);
    private final DynamicLinkRepository dynamicLinkRepository = SpringUtility.getBean(DynamicLinkRepository.class);


    @Override
    @Transactional
    public void migrate(Context context) throws Exception {
        List<FicheESG> ficheESGList = ficheESGRepository.findAll();
        List<Company> companies = ficheESGList.stream().map(FicheESG::getCompany).collect(Collectors.toList());
        Set<Contact> uniqueContacts = ficheESGList.stream()
                .flatMap(fiche -> fiche.getContacts().stream())
                .collect(Collectors.toSet());
        List<Long> summariesIds = companies.stream().filter(Objects::nonNull).map(Company::getId).collect(Collectors.toList());
        summariesIds.addAll(uniqueContacts.stream().map(Contact::getId).collect(Collectors.toList()));

        List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(summariesIds);
        Map<Long, AfricinvestEntitySummary> summariesMap = summaries.stream().collect(Collectors.toMap(AfricinvestEntitySummary::getId, Function.identity()));

        List<DynamicLink> dynamicLinks = new ArrayList<>();
        for (FicheESG ficheESG : ficheESGList) {
            if (ficheESG.getCompany() != null && ficheESG.getContacts() != null && !ficheESG.getContacts().isEmpty()) {
                AfricinvestEntitySummary companyEntity = summariesMap.get(ficheESG.getCompany().getId());
                for (Contact contact : ficheESG.getContacts()) {
                    AfricinvestEntitySummary summary = summariesMap.get(contact.getId());
                    if (summary != null && companyEntity != null) {
                        if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
                            dynamicLinks.addAll(createDealESGContactDynamicLinks(summary, ficheESG.getCompany(), contact, companyEntity));
                        }
                    }
                }
            }
        }
        dynamicLinkRepository.saveAll(dynamicLinks);
    }
    @Transactional
    public List<DynamicLink> createDealESGContactDynamicLinks(AfricinvestEntitySummary summary, Company company, Contact contact, AfricinvestEntitySummary companyEntity) {
        return createContactCompanyDynamicLinks(summary, company, contact, companyEntity,
                LinkTypeEnum.HSE_DIRECTOR.getParentLinkType().getLabelKey(), LinkTypeEnum.HSE_DIRECTOR.getLabelKey(), DynamicLinkTypeIdentifierEnum.ESG.getLabelKey());
    }
    @Transactional
    public List<DynamicLink> createContactCompanyDynamicLinks(AfricinvestEntitySummary summary,
                                                               Company company,
                                                               Contact contact,
                                                               AfricinvestEntitySummary companyEntity,
                                                               String linkType,
                                                               String linkSubtype, String typeIdentifier) {


        DynamicLink dynamicLink = createContactToCompanyDynamicLink(
                contact,
                companyEntity,
                linkType,
                linkSubtype,
                contact.getFullName(),
                AfricinvestEntityEnumType.CONTACT,
                typeIdentifier
        );
        DynamicLink dynamicLinkReverse = createCompanyToContactDynamicLink(
                company,
                summary,
                linkType,
                linkSubtype,
                company.getName(),
                AfricinvestEntityEnumType.COMPANY,
                typeIdentifier
        );
        List<DynamicLink> dynamicLinks = new ArrayList<>();
        dynamicLinks.add(dynamicLink);
        dynamicLinks.add(dynamicLinkReverse);
        return dynamicLinks;
    }


    /**
     * Create DynamicLink contact to company
     **/
    @Transactional
    public DynamicLink createContactToCompanyDynamicLink(Contact contact,
                                                          AfricinvestEntitySummary entitySummary,
                                                          String linkType,
                                                          String linkSubType,
                                                          String entityName,
                                                          AfricinvestEntityEnumType entityType,
                                                          String typeIdentifier) {
        return
                new DynamicLink(
                        contact,
                        entitySummary,
                        linkType,
                        linkSubType,
                        entityName,
                        entityType,
                        typeIdentifier);
    }

    /**
     * Create DynamicLink company to contact
     **/
    @Transactional
    public DynamicLink createCompanyToContactDynamicLink(Company relatedCompany,
                                                         AfricinvestEntitySummary companyEntity,
                                                         String linkType,
                                                         String linkSubType,
                                                         String entityName,
                                                         AfricinvestEntityEnumType africinvestEntityEnumType,
                                                         String typeIdentifier) {
        return
                new DynamicLink(
                        relatedCompany,
                        companyEntity,
                        linkType,
                        linkSubType,
                        entityName,
                        africinvestEntityEnumType,
                        typeIdentifier);

    }
}
