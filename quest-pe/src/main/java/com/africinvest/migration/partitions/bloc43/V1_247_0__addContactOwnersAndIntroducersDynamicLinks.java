package com.africinvest.migration.partitions.bloc43;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class V1_247_0__addContactOwnersAndIntroducersDynamicLinks extends BaseJavaMigration {

    private final ContactRepository contactRepository = SpringUtility.getBean(ContactRepository.class);
    private final AIUserRepository aiUserRepository = SpringUtility.getBean(AIUserRepository.class);
    private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);
    private final DynamicLinkRepository dynamicLinkRepository = SpringUtility.getBean(DynamicLinkRepository.class);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {
        List<Contact> allContacts = contactRepository.findAll();
        Map<Long, Contact> contactsMap = new HashMap<>();
        List<AfricinvestEntity> contactOwners = new ArrayList<>();
        List<AfricinvestEntity> contactIntroducers = new ArrayList<>();
        for (Contact contact : allContacts) {
            contactOwners.addAll(contact.getContactOwner());
            contactIntroducers.addAll(contact.getIntroducers());
            contactsMap.put(contact.getId(), contact);
        }

        List<Long> allSummariesIds = new ArrayList<>();
        allSummariesIds = contactOwners.stream().map(contact -> contact.getId()).collect(Collectors.toList());
        allSummariesIds.addAll(contactIntroducers.stream().map(contact -> contact.getId()).collect(Collectors.toList()));
        allSummariesIds.addAll(allContacts.stream().map(contact -> contact.getId()).collect(Collectors.toList()));

        List<AfricinvestEntitySummary> summaries = new ArrayList<>();
        summaries = africinvestEntitySummaryRepository.findAllByIdIn(allSummariesIds);
        /** All summaries map **/
        Map<Long, AfricinvestEntitySummary> summariesMap = summaries.stream().collect(Collectors.toMap(AfricinvestEntitySummary::getId, Function.identity()));
        /** AIUsers list and map **/
        List<AfricinvestEntitySummary> usersSummaries = summaries.stream().filter(summary -> summary.getType().equals(AfricinvestEntityEnumType.USER)).collect(Collectors.toList());
        List<AIUser> users = aiUserRepository.findAllByIdIn(usersSummaries.stream().map(userSum -> userSum.getId()).collect(Collectors.toList()));
        Map<Long,AIUser> usersMap = users.stream().collect(Collectors.toMap(AIUser::getId, Function.identity()));


        List<DynamicLink> dynamicLinksToSave = new ArrayList<>();
        for (Contact contact : allContacts) {
            dynamicLinksToSave.addAll(createContactIntroducersDynamicLink(contact, summariesMap, contactsMap,usersMap));
            dynamicLinksToSave.addAll(createContactOwnerDynamicLink(contact, summariesMap, contactsMap,usersMap));
        }
        dynamicLinkRepository.saveAll(dynamicLinksToSave);
    }

    private List<DynamicLink> createContactOwnerDynamicLink(Contact contact,
                                                          Map<Long, AfricinvestEntitySummary> summariesMap,
                                                          Map<Long, Contact> contactsMap,Map<Long, AIUser> usersMap) {
        return createDynamicLinks(contact, contact.getContactOwner(), LinkTypeEnum.CONTACT_OWNER.getLabelKey(),
                null, DynamicLinkTypeIdentifierEnum.CONTACT_OWNER.getLabelKey(), summariesMap, contactsMap,usersMap);
    }

    private List<DynamicLink> createContactIntroducersDynamicLink(Contact contact,
                                                                Map<Long, AfricinvestEntitySummary> summariesMap,
                                                                Map<Long, Contact> contactsMap,Map<Long, AIUser> usersMap) {
        return createDynamicLinks(contact, contact.getIntroducers(), LinkTypeEnum.INTRODUCED_BY.getLabelKey(),
                null, DynamicLinkTypeIdentifierEnum.INTRODUCED_BY.getLabelKey(), summariesMap, contactsMap,usersMap);
    }

    private List<DynamicLink> createDynamicLinks(Contact contact, List<AfricinvestEntity> entities,
                                               String linkType, String linkSubType, String typeIdentifier,
                                               Map<Long, AfricinvestEntitySummary> summariesMap,
                                               Map<Long, Contact> contactsMap,Map<Long, AIUser> usersMap) {

        List<DynamicLink> dynamicLinks = new ArrayList<>();
        for (AfricinvestEntity entity : entities) {
            AfricinvestEntitySummary summaryRelated = summariesMap.get(entity.getId());
            AfricinvestEntitySummary contactSummary = summariesMap.get(contact.getId());
            if (summaryRelated != null && contactSummary != null) {
                switch (summaryRelated.getType()) {
                    case CONTACT:
                        dynamicLinks.addAll(saveContactIntroducerOrOwnerDynamicLinks(summaryRelated, contact, contactSummary, linkType, linkSubType, typeIdentifier, contactsMap));
                        break;
                    case USER:
                        AIUser user = usersMap.get(summaryRelated.getId());
                        dynamicLinks.addAll(saveUserIntroducerOrOwnerDynamicLinks(summaryRelated, user, contactSummary, linkType, linkSubType, typeIdentifier));
                        break;
                    default:
                        break;
                }
            }
        }
        return dynamicLinks;
    }

    private List<DynamicLink> saveContactIntroducerOrOwnerDynamicLinks(AfricinvestEntitySummary summary, Contact contact, AfricinvestEntitySummary entitySummary,
                                                                       String linkType, String linkSubType, String typeIdentifier, Map<Long, Contact> contactsMap) {
        DynamicLink newReverseDynamicLink = createContactToContactReverseDynamicLinks(summary, contact, entitySummary,
                linkType, linkSubType, typeIdentifier, true, contactsMap);
        if (linkType == LinkTypeEnum.INTRODUCED_BY.getLabelKey()) {
            linkType = LinkTypeEnum.INTRODUCER.getLabelKey();
            typeIdentifier = DynamicLinkTypeIdentifierEnum.INTRODUCER.getLabelKey();
        }
        DynamicLink newDynamicLink = createContactToContactDynamicLinks(summary, contact, entitySummary,
                linkType, linkSubType, typeIdentifier, true);
        List<DynamicLink> dynamicLinksList = new ArrayList<>();
        dynamicLinksList.add(newDynamicLink);
        dynamicLinksList.add(newReverseDynamicLink);
        return dynamicLinksList;
    }

    private List<DynamicLink> saveUserIntroducerOrOwnerDynamicLinks(AfricinvestEntitySummary summary, AIUser user, AfricinvestEntitySummary entitySummary,
                                                                    String linkType, String linkSubType, String typeIdentifier) {
     return   createAIUserToContactDynamicLinks(summary, user, entitySummary,
                linkType, linkSubType, typeIdentifier, true);
    }

    public List<DynamicLink> createAIUserToContactDynamicLinks(AfricinvestEntitySummary summary, AIUser user,
                                                               AfricinvestEntitySummary userEntity, String linkType,
                                                               String linkSubtype, String typeIdentifier, boolean relationRelated) {

        DynamicLink dynamicLink = createContactToUserDynamicLink(
                user,
                userEntity,
                linkType,
                linkSubtype,
                summary.getName(),
                AfricinvestEntityEnumType.USER,
                typeIdentifier,
                relationRelated
        );
        List<DynamicLink> dynamicLinksList = new ArrayList<>();
        dynamicLinksList.add(dynamicLink);
        return dynamicLinksList;
    }

    /**
     * create Contact to User dynamic link
     **/
    private DynamicLink createContactToUserDynamicLink(AIUser user,
                                                       AfricinvestEntitySummary entitySummary,
                                                       String linkType,
                                                       String linkSubType,
                                                       String entityName,
                                                       AfricinvestEntityEnumType entityType,
                                                       String typeIdentifier,
                                                       boolean relationRelated) {
        return new DynamicLink(
                user,
                entitySummary,
                linkType,
                linkSubType,
                entityName,
                entityType,
                typeIdentifier,
                relationRelated);

    }

    /**
     * create Contact to Contact dynamic link
     **/
    private DynamicLink createContactToContactDynamicLinks(AfricinvestEntitySummary summary, Contact contact,
                                                           AfricinvestEntitySummary contactEntity, String linkType,
                                                           String linkSubtype, String typeIdentifier, boolean relationRelated) {


        return createContactToCompanyDynamicLink(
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

    /**
     * create Contact to Contact reverse dynamic link
     **/
    private DynamicLink createContactToContactReverseDynamicLinks(AfricinvestEntitySummary summary, Contact contact,
                                                                  AfricinvestEntitySummary contactEntity, String linkType,
                                                                  String linkSubtype, String typeIdentifier, boolean relationRelated,
                                                                  Map<Long, Contact> contactsMap) {
        Contact RelatedContact = contactsMap.get(summary.getId());

        return createContactToCompanyDynamicLink(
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

    /**
     * Create DynamicLink
     **/
    private DynamicLink createContactToCompanyDynamicLink(Contact contact,
                                                          AfricinvestEntitySummary entitySummary,
                                                          String linkType,
                                                          String linkSubType,
                                                          String entityName,
                                                          AfricinvestEntityEnumType entityType,
                                                          String typeIdentifier,
                                                          boolean relationRelated) {
        return
                new DynamicLink(
                        contact,
                        entitySummary,
                        linkType,
                        linkSubType,
                        entityName,
                        entityType,
                        typeIdentifier,
                        relationRelated);
    }
}
