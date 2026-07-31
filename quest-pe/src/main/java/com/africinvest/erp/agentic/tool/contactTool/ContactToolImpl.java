package com.africinvest.erp.agentic.tool.contactTool;

import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.agentic.model.alert.AlertModelDTO;
import com.africinvest.erp.agentic.model.alert.ComplianceAlertModelDTO;
import com.africinvest.erp.agentic.model.contact.*;
import com.africinvest.erp.agentic.model.followUp.FollowUpModelDTO;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.service.Company.IAlertService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.Crm.IActivitySearchService;
import com.africinvest.erp.service.Crm.IContactSearchService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.FollowUp.IFollowUpService;
import com.africinvest.erp.service.relations.IDynamicLinkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@Transactional(readOnly = true)
public class ContactToolImpl implements IContactTool {

    private final IContactSearchService contactSearchService;
    private final IDynamicLinkService dynamicLinkService;
    private final ContactMapper contactMapper;
    private final IActivitySearchService activitySearchService;
    private final IFollowUpService followUpService;
    private final IAlertService alertService;
    private final AfricinvestEntityMapper africinvestEntityMapper;
    private final IComplianceAlertService complianceAlertService;
    private final IContactDynamicLinkService iContactDynamicLinkService;
    private final IContactSearchTool contactSearchTool;

    public ContactToolImpl(IContactSearchService contactSearchService, IDynamicLinkService dynamicLinkService, ContactMapper contactMapper, IActivitySearchService activitySearchService, IFollowUpService followUpService, IAlertService alertService, AfricinvestEntityMapper africinvestEntityMapper, IComplianceAlertService complianceAlertService, IContactDynamicLinkService iContactDynamicLinkService, IContactSearchTool contactSearchTool) {
        this.contactSearchService = contactSearchService;
        this.dynamicLinkService = dynamicLinkService;
        this.contactMapper = contactMapper;

        this.activitySearchService = activitySearchService;
        this.followUpService = followUpService;
        this.alertService = alertService;
        this.africinvestEntityMapper = africinvestEntityMapper;
        this.complianceAlertService = complianceAlertService;
        this.iContactDynamicLinkService = iContactDynamicLinkService;
        this.contactSearchTool = contactSearchTool;
    }

    @Override
    public int countContacts() {
        log.info("[MODEL TOOL] Model called countContacts");
        int count = contactSearchService.getContactNames(null, null).size();
        log.debug("[MODEL TOOL] Contact size fetched: {}", count);
        return count;
    }

    @Override
    public List<ContactNameModelDTO> getAllContactNames() {
        log.info("[MODEL TOOL] Model called getAllContactNames");
        List<ContactNameModelDTO> contactNames = contactSearchService.getContactNames(null, null);
        log.debug("[MODEL TOOL] Contact names fetched: {}", contactNames);
        return contactNames;

    }
    
    /// still have ids in relations
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<DynamicRelationDto>>>> getContactRelationsByContactName(String fullName) {
        log.info("[MODEL TOOL] getContactRelationsByContactName called | fullnames='{}'", fullName);
        ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<DynamicRelationDto>>>> response = new ExplainableModelResponse<>();

        List<ContactNameModelDTO> names =contactSearchTool.resolveFullNames(response, List.of(fullName));

        ContactAgentFilterDTO filter = ContactAgentFilterDTO
                .builder()
                .fullNames(names)
                .build();
        List<Contact> contacts = contactSearchService.getContacts(filter, null);
        if (contacts.isEmpty()) {
            log.debug("[MODEL TOOL] getContactRelationsByContactName returns empty list");
            response.noResults("No Contacts found.",null);
            return response;
        }

        List<EntityResponseModelDTO<ContactMiniModelDTO, List<DynamicRelationDto>>>  results = contacts.stream()
                .map(contact -> {
                    ContactMiniModelDTO contactModelDTO = contactMapper.contactToContactMiniModelDTO(contact);
                    List<DynamicRelationDto> relations = dynamicLinkService.findAllLinksBySummaryId(contact.getId());
                    return new EntityResponseModelDTO<>(contactModelDTO, relations);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Contacts.");
        return response;
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, KycContactModelDTO>>> getContactKnowYourCustomerInfo(String fullName){
        log.info("[MODEL TOOL] getContactKnowYourCustomerInfo called | fullName='{}'", fullName);
        ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, KycContactModelDTO>>> response = new ExplainableModelResponse<>();
        List<ContactNameModelDTO> names =contactSearchTool.resolveFullNames(response, List.of(fullName));

        ContactAgentFilterDTO filter = ContactAgentFilterDTO
                .builder()
                .fullNames(names)
                .build();
        List<EntityResponseModelDTO<ContactMiniModelDTO, KycContactModelDTO>> contacts = contactSearchService.getKycForLLM(filter);
        if (contacts.isEmpty()) {
            log.debug("[MODEL TOOL] getContactKnowYourCustomerInfo returns empty list");
            response.noResults("No Contacts found.",null);
            return response;
        }
        response.success(contacts,  " Found : " + contacts.size() + " Contacts.");
        return response;
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<ActivityModelDTO>>>> getContactActivities(String fullName){
        log.info("[MODEL TOOL] getContactActivities called | fullName='{}'", fullName);
        ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<ActivityModelDTO>>>> response = new ExplainableModelResponse<>();
        List<ContactNameModelDTO> names =contactSearchTool.resolveFullNames(response, List.of(fullName));

        ContactAgentFilterDTO filter = ContactAgentFilterDTO
                .builder()
                .fullNames(names)
                .build();
        List<Contact> contacts = contactSearchService.getContacts(filter, null);
        if (contacts.isEmpty()) {
            log.debug("[MODEL TOOL] getContactActivities returns empty list");
            response.noResults("No Contacts found.",null);
            return response;
        }
        List<EntityResponseModelDTO<ContactMiniModelDTO, List<ActivityModelDTO>>> results = contacts.stream()
                .map(contact -> {
                    ContactMiniModelDTO contactModelDTO = contactMapper.contactToContactMiniModelDTO(contact);
                    List<ActivityModelDTO> activities = activitySearchService.getActivitiesByExtParticipantForModel(contact.getId());
                    return new EntityResponseModelDTO<>(contactModelDTO, activities);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Contacts.");
        return response;

    }

    @Override
    public ExplainableModelResponse<List<ContactDetailsModelDTO>> getContactDetails(String fullName){
        log.info("[MODEL TOOL] getContactDetails called | fullName='{}'", fullName);
        ExplainableModelResponse<List<ContactDetailsModelDTO>> response = new ExplainableModelResponse<>();


        List<ContactNameModelDTO> names =contactSearchTool.resolveFullNames(response, List.of(fullName));

        ContactAgentFilterDTO filter = ContactAgentFilterDTO
                .builder()
                .fullNames(names)
                .build();


        List<Contact> contacts = contactSearchService.getContacts(filter, null);
        if (contacts.isEmpty()) {
            log.debug("[MODEL TOOL] getContactDetails returns empty list");
            response.noResults("No Contacts found.",null);
            return response;
        }

        List<ContactDetailsModelDTO> result = contacts.stream()
                .map(c -> {
                    ContactDetailsModelDTO dto = contactMapper.contactToContactDetailModelDTO(c);
                    dto.setCategories(iContactDynamicLinkService.getCategoriesForModel(c));
                    return dto;
                })
                .toList();
        response.success(result,  " Found : " + contacts.size() + " Contacts.");
        return response;

    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<FollowUpModelDTO>>>> getContactFollowUps(String fullName){
        log.info("[MODEL TOOL] getContactFollowUps called | fullName='{}'", fullName);
        ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<FollowUpModelDTO>>>> response = new ExplainableModelResponse<>();
        List<ContactNameModelDTO> names =contactSearchTool.resolveFullNames(response, List.of(fullName));

        ContactAgentFilterDTO filter = ContactAgentFilterDTO
                .builder()
                .fullNames(names)
                .build();
        
        List<Contact> contacts = contactSearchService.getContacts(filter, null);
        if (contacts.isEmpty()) {
            log.debug("[MODEL TOOL] getContactFollowUps returns empty list");
            response.noResults("No Contacts found.",null);
            return response;
        }
        List<EntityResponseModelDTO<ContactMiniModelDTO, List<FollowUpModelDTO>>> result = contacts.stream()
                .map(contact -> {
                    ContactMiniModelDTO contactModelDTO = contactMapper.contactToContactMiniModelDTO(contact);
                    List<FollowUpModelDTO> followups = followUpService.getFollowUpsForModel(contact.getId());
                    return new EntityResponseModelDTO<>(contactModelDTO, followups);
                })
                .toList();
        response.success(result,  " Found : " + contacts.size() + " Contacts.");
        return response;
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<AlertModelDTO>>>> getContactReminders(String fullName){
        log.info("[MODEL TOOL] getContactReminders called | fullName='{}'", fullName);
        ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<AlertModelDTO>>>> response = new ExplainableModelResponse<>();
        List<ContactNameModelDTO> names =contactSearchTool.resolveFullNames(response, List.of(fullName));

        ContactAgentFilterDTO filter = ContactAgentFilterDTO
                .builder()
                .fullNames(names)
                .build();
        List<Contact> contacts = contactSearchService.getContacts(filter, null);

        if (contacts.isEmpty()) {
            log.debug("[MODEL TOOL] getContactReminders returns empty list");
            response.noResults("No Contacts found.",null);
            return response;
        }

        List<EntityResponseModelDTO<ContactMiniModelDTO, List<AlertModelDTO>>> result = contacts.stream()
                .map(contact -> {
                    ContactMiniModelDTO contactModelDTO = contactMapper.contactToContactMiniModelDTO(contact);
                    String alertType = "all";
                    AlertFilter alertFilter = new AlertFilter();
                    alertFilter.setRelatedTo(List.of(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(contact)));
                    List<AlertModelDTO> alerts = alertService.getAlertsForModel(alertFilter , alertType);
                    return new EntityResponseModelDTO<>(contactModelDTO, alerts);
                })
                .toList();
        response.success(result,  " Found : " + contacts.size() + " Contacts.");
        return response;
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<ComplianceAlertModelDTO>>>> getContactComplianceAlerts(String fullName){
        log.info("[MODEL TOOL] getContactComplianceAlerts called | fullName='{}'", fullName);
        ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<ComplianceAlertModelDTO>>>> response = new ExplainableModelResponse<>();
        List<ContactNameModelDTO> names =contactSearchTool.resolveFullNames(null, List.of(fullName));

        ContactAgentFilterDTO filter = ContactAgentFilterDTO
                .builder()
                .fullNames(names)
                .build();
        List<Contact> contacts = contactSearchService.getContacts(filter, null);

        if (contacts.isEmpty()) {
            log.debug("[MODEL TOOL] getContactComplianceAlerts returns empty list");
            response.noResults("No Contacts found.",null);
            return response;
        }

        List<EntityResponseModelDTO<ContactMiniModelDTO, List<ComplianceAlertModelDTO>>> result = contacts.stream()
                .map(contact -> {
                    ContactMiniModelDTO contactModelDTO = contactMapper.contactToContactMiniModelDTO(contact);
                    List<ComplianceAlertModelDTO> alerts = complianceAlertService.getComplianceAlertForModel(AfricinvestEntityEnumType.CONTACT ,List.of(contact.getId()));
                    return new EntityResponseModelDTO<>(contactModelDTO, alerts);
                })
                .toList();
        response.success(result,  " Found : " + contacts.size() + " Contacts.");
        return response;
    }

}