package com.africinvest.migration.partitions.bloc44;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

public class V1_252_0__addContactEmployedByRelatedDynamicLinks extends BaseJavaMigration {
    private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);
    private final ContactRepository contactRepository = SpringUtility.getBean(ContactRepository.class);
    private final DynamicLinkRepository dynamicLinkRepository = SpringUtility.getBean(DynamicLinkRepository.class);
    private final CompanyRepository companyRepository = SpringUtility.getBean(CompanyRepository.class);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {
        List<Contact> contacts = contactRepository.findAll();
        List<AfricinvestEntity> companiesEntities = contacts.stream().map(Contact::getEmployee).collect(Collectors.toList());
        List<Long> summariesIds = companiesEntities.stream().filter(Objects::nonNull).map(AfricinvestEntity::getId).collect(Collectors.toList());
        List<Company> companies = companyRepository.findAllByIdIn(summariesIds);
        Map<Long, Company> companiesMap = companies.stream().collect(Collectors.toMap(Company::getId, Function.identity()));
        summariesIds.addAll(contacts.stream().map(Contact::getId).collect(Collectors.toList()));

        List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(summariesIds);
        Map<Long, AfricinvestEntitySummary> summariesMap = summaries.stream().collect(Collectors.toMap(AfricinvestEntitySummary::getId, Function.identity()));

        List<DynamicLink> dynamicLinks = new ArrayList<>();
        for (Contact contact : contacts) {
            if (contact.getEmployee() != null) {
                AfricinvestEntitySummary companyEntity = summariesMap.get(contact.getEmployee().getId());
                AfricinvestEntitySummary summary = summariesMap.get(contact.getId());
                if (summary != null && companyEntity != null) {
                    if (companyEntity.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
                        dynamicLinks.addAll(createEmployedByContactDynamicLinks(summary, companiesMap.get(contact.getEmployee().getId()), contact, companyEntity));
                    }
                }
            }
        }
        dynamicLinkRepository.saveAll(dynamicLinks);
    }

    @Transactional
    public List<DynamicLink> createEmployedByContactDynamicLinks(AfricinvestEntitySummary summary, Company company, Contact contact, AfricinvestEntitySummary companyEntity) {
        return createContactCompanyDynamicLinks(summary, company, contact, companyEntity,
                LinkTypeEnum.EMPLOYEE.getParentLinkType().getLabelKey(), LinkTypeEnum.EMPLOYEE.getLabelKey(), DynamicLinkTypeIdentifierEnum.OP_CONTACT.getLabelKey());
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
