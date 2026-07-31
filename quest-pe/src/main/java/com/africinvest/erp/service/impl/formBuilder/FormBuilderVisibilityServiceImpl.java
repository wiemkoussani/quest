package com.africinvest.erp.service.impl.formBuilder;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.converters.mappers.DealStakeholderMapper;
import com.africinvest.erp.domain.committee.CommitteMembership;
import com.africinvest.erp.domain.committee.CommitteeMember;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.domain.formBuilder.*;
import com.africinvest.erp.dto.committee.CommitteeMemberDto;
import com.africinvest.erp.dto.committee.CommitteeMembershipDto;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.StakeholderDto;
import com.africinvest.erp.dto.formBuilder.CustomFormVisibilityMapDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.ModuleScopeEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.committee.CommitteMembershipRepository;
import com.africinvest.erp.repository.committee.CommitteeMemberRepository;
import com.africinvest.erp.repository.complianceRule.GenericRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.erp.repository.formBuilder.CustomTabViewRepository;
import com.africinvest.erp.service.formBuilder.IFormBuilderVisibilityService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FormBuilderVisibilityServiceImpl implements IFormBuilderVisibilityService {

  private final CustomFormRepository formRepository;
  private final GenericRepository genericRepository;
  private final ContactRepository contactRepository;
  private final ContactMapper contactMapper;
  private final StakeholderRepository stakeholderRepository;
  private final ISubmittedFormService submittedFormService;
  private final DealStakeholderMapper stakeholderMapper;
  private final CommitteeMemberRepository committeeMemberRepository;
  private final CompanyMapper companyMapper;
  private final CommitteMembershipRepository committeMembershipRepository;
  private final CustomTabViewRepository customTabViewRepository;

  @Override
  public CustomFormVisibilityMapDto getCustomFormVisibilityMapDto(CustomForm customForm, Long entityId) {

    CustomFormVisibilityMapDto customFormVisibilityMapDto = new CustomFormVisibilityMapDto();
    Map<Long, Boolean> customFieldVisibilityMap = new HashMap<>();
    ;
    Map<Long, Boolean> customFieldSetVisibilityMap = new HashMap<>();
    ;
    if (entityId > 0) {
      customFieldVisibilityMap = getCustomFieldVisibilityMap(
          customForm.getFieldSets().stream().map(CustomFieldset::getFields)
              .flatMap(Collection::stream).collect(Collectors.toList()), entityId);
      customFieldSetVisibilityMap = getCustomFieldSetVisibilityMap(
          customForm.getFieldSets(), entityId);
    } else {
      Map<Long, Boolean> finalCustomFieldSetVisibilityMap = customFieldSetVisibilityMap;
      customForm.getFieldSets().stream().filter(customFieldset -> customFieldset.getVisibilityConfiguration() != null).forEach(
          customFieldset -> finalCustomFieldSetVisibilityMap.put(customFieldset.getId(), false));

      Map<Long, Boolean> finalCustomFieldVisibilityMap = customFieldVisibilityMap;
      customForm.getFieldSets().stream().map(CustomFieldset::getFields).flatMap(Collection::stream)
          .filter(customField -> customField.getVisibilityConfiguration() != null).forEach(
              customField -> finalCustomFieldVisibilityMap.put(customField.getId(), false));

    }

    customFormVisibilityMapDto.setCustomFieldVisibilityMap(customFieldVisibilityMap);
    customFormVisibilityMapDto.setCustomFieldSetVisibilityMap(customFieldSetVisibilityMap);
    return customFormVisibilityMapDto;
  }

  @Override
  public void applyRuleVisibilityFilter(CustomForm customForm, Long entityId) {

    //Loop through custom fieldsets and filter out the ones that do not meet the rule.
    customForm.setFieldSets(customForm
        .getFieldSets()
        .stream()
        .filter(customFieldset -> this.getVisibilityFromConfiguration(
            customFieldset.getVisibilityConfiguration(),
            entityId)
        )
        .collect(Collectors.toList()));

    //Loop through filtered fieldsets and do the sale for their custom-fields.
    customForm
        .getFieldSets()
        .forEach(
            customFieldset -> customFieldset.setFields(customFieldset
                .getFields()
                .stream()
                .filter(customField -> this.getVisibilityFromConfiguration(
                    customField.getVisibilityConfiguration(),
                    entityId
                ))
                .collect(Collectors.toList())
            )
        );
  }

  public Map<Long, Boolean> getCustomFieldVisibilityMap(Collection<CustomField> customFields, Long entityId) {
    Map<Long, Boolean> customFieldVisibilityMap = new HashMap<>();
    customFields.stream()
        .forEach(customField ->
            customFieldVisibilityMap.put(customField.getId(),
                this.getVisibilityFromConfiguration(
                    customField.getVisibilityConfiguration(),
                    entityId))

        );
    return customFieldVisibilityMap;

  }

  public Map<Long, Boolean> getCustomFieldSetVisibilityMap(Collection<CustomFieldset> customFieldSets, Long entityId) {
    Map<Long, Boolean> customFieldSetVisibilityMap = new HashMap<>();
    customFieldSets.stream()
        .forEach(customFieldSet ->
            customFieldSetVisibilityMap.put(customFieldSet.getId(),
                this.getVisibilityFromConfiguration(
                    customFieldSet.getVisibilityConfiguration(),
                    entityId))

        );
    return customFieldSetVisibilityMap;

  }

  private boolean getVisibilityFromConfiguration(VisibilityConfiguration configuration,
      Long entityId) {
    if (configuration == null || configuration.getVisibilityRule() == null) {
      return true;
    }
    ComplianceRule rule = configuration.getVisibilityRule();
    boolean visibility = configuration.getVisibility();
    return genericRepository.verifyRule(rule, entityId) ? visibility : !visibility;
  }

  @Override
  public CustomFormVisibilityMapDto getCustomFormVisibilityMapDto(SubModuleScopeEnum scope, Object change) { //TODO: to be removed
    CustomFormVisibilityMapDto customFormVisibilityMapDto = new CustomFormVisibilityMapDto();
    Object testData = setData(scope, change);
    Long entityId = -1L;
    CustomForm customForm = formRepository.findFirstByEntityScope(scope).orElse(null);
    Collection<CustomField> customFields = customForm.getFieldSets().stream().map(CustomFieldset::getFields)
        .flatMap(Collection::stream)
        .filter(customField -> customField.getVisibilityConfiguration() != null
            && customField.getVisibilityConfiguration().getDynamicField())
        .collect(Collectors.toList());
    Collection<CustomFieldset> customFieldSets = customForm.getFieldSets().stream()
        .filter(customFieldSet -> customFieldSet.getVisibilityConfiguration() != null
            && customFieldSet.getVisibilityConfiguration().getDynamicField()).collect(Collectors.toList());
    ;

    Map<Long, Boolean> customFieldVisibilityMap = getCustomFieldVisibilityMap(customFields
        , entityId);
    Map<Long, Boolean> customFieldSetVisibilityMap = getCustomFieldSetVisibilityMap(
        customFieldSets, entityId
    );
    customFormVisibilityMapDto.setCustomFieldVisibilityMap(customFieldVisibilityMap);
    customFormVisibilityMapDto.setCustomFieldSetVisibilityMap(customFieldSetVisibilityMap);
    cleanUpData(scope, testData);
    return customFormVisibilityMapDto;
  }

  @Override
  public CustomFormVisibilityMapDto getCustomFormVisibilityMapDtoByCustomTabView(Long customTabViewId, Object change) {
    CustomFormVisibilityMapDto customFormVisibilityMapDto = new CustomFormVisibilityMapDto();
    CustomTabView customTabView = customTabViewRepository.findById(customTabViewId).orElse(null);
    if (customTabView == null) {
      return customFormVisibilityMapDto;
    }
    Object testData = setData(customTabView, change);
    Long entityId = -1L;
    CustomForm customForm = customTabView.getCustomForm();
    Collection<CustomField> customFields = customForm.getFieldSets().stream().map(CustomFieldset::getFields)
        .flatMap(Collection::stream)
        .filter(customField -> customField.getVisibilityConfiguration() != null
            && customField.getVisibilityConfiguration().getDynamicField())
        .collect(Collectors.toList());
    Collection<CustomFieldset> customFieldSets = customForm.getFieldSets().stream()
        .filter(customFieldSet -> customFieldSet.getVisibilityConfiguration() != null
            && customFieldSet.getVisibilityConfiguration().getDynamicField()).collect(Collectors.toList());
    ;

    Map<Long, Boolean> customFieldVisibilityMap = getCustomFieldVisibilityMap(customFields
        , entityId);
    Map<Long, Boolean> customFieldSetVisibilityMap = getCustomFieldSetVisibilityMap(
        customFieldSets, entityId
    );
    customFormVisibilityMapDto.setCustomFieldVisibilityMap(customFieldVisibilityMap);
    customFormVisibilityMapDto.setCustomFieldSetVisibilityMap(customFieldSetVisibilityMap);
    cleanUpData(customTabView, testData);
    return customFormVisibilityMapDto;
  }


  public void cleanUpData(SubModuleScopeEnum scope, Object testData) {
    if (scope.getParentModule() == ModuleScopeEnum.CONTACT) {
      Contact testContact = (Contact) testData;
      Contact contact = new Contact();
      contact.setId(-1L);
      contact.setSubmittedForm(testContact.getSubmittedForm());
      contact.setDisabled(true);
      contactRepository.save(contact);
    } else if (scope.getParentModule() == ModuleScopeEnum.STAKEHOLDER) {
      Stakeholder testStakeholder = (Stakeholder) testData;
      Stakeholder stakeholder = new Stakeholder();
      stakeholder.setId(-1L);
      stakeholder.setSubmittedForm(testStakeholder.getSubmittedForm());
      stakeholderRepository.save(stakeholder);
    } else if (scope.getParentModule() == ModuleScopeEnum.COMMITTEE_MEMBER) {
      CommitteeMember testCommiteeMember = (CommitteeMember) testData;
      CommitteeMember committeeMember = new CommitteeMember();
      committeeMember.setId(-1L);
      committeeMember.setCommitteMemberships(testCommiteeMember.getCommitteMemberships());
      committeeMemberRepository.save(committeeMember);
    }

  }

  public void cleanUpData(CustomTabView customTabView, Object testData) {
    if (customTabView.getCustomSection().getCustomFormModule().getModuleName().equals(CustomFormModulesEnum.CONTACT)) {
      Contact testContact = (Contact) testData;
      Contact contact = new Contact();
      contact.setId(-1L);
      contact.setSubmittedForm(testContact.getSubmittedForm());
      contact.setDisabled(true);
      contactRepository.save(contact);
    } else if (customTabView.getCustomSection().getCustomFormModule().getModuleName().equals(CustomFormModulesEnum.STAKEHOLDER)) {
      Stakeholder testStakeholder = (Stakeholder) testData;
      Stakeholder stakeholder = new Stakeholder();
      stakeholder.setId(-1L);
      stakeholder.setSubmittedForm(testStakeholder.getSubmittedForm());
      stakeholderRepository.save(stakeholder);
    } else if (customTabView.getCustomSection().getCustomFormModule().getModuleName().equals(CustomFormModulesEnum.COMMITTEE_MEMBER)) {
      CommitteeMember testCommiteeMember = (CommitteeMember) testData;
      CommitteeMember committeeMember = new CommitteeMember();
      committeeMember.setId(-1L);
      committeeMember.setCommitteMemberships(testCommiteeMember.getCommitteMemberships());
      committeeMemberRepository.save(committeeMember);
    }

  }

  public Object setData(SubModuleScopeEnum scope, Object change) { //TODO: to be removed
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    if (scope.getParentModule() == ModuleScopeEnum.CONTACT) {
      Contact testContact = contactRepository.findById(-1L).get();
      ContactDto contactDto = objectMapper.convertValue(change, ContactDto.class);
      contactMapper.contactDtoToContact(testContact, contactDto);
      testContact.setSubmittedForm(submittedFormService.updateSubmittedForm(
          testContact.getSubmittedForm(), contactDto.getSubmittedForm()));
      contactRepository.save(testContact);
      return testContact;
    } else if (scope.getParentModule() == ModuleScopeEnum.STAKEHOLDER) {
      Stakeholder testStakeholder = stakeholderRepository.findById(-1L).get();
      StakeholderDto stakeholderDto = objectMapper.convertValue(change, StakeholderDto.class);
      stakeholderMapper.stakeholderDtoToDealStakeholder(testStakeholder, stakeholderDto);
      testStakeholder.setSubmittedForm(submittedFormService.updateSubmittedForm(
          testStakeholder.getSubmittedForm(), stakeholderDto.getSubmittedForm()));
      stakeholderRepository.save(testStakeholder);
      return testStakeholder;
    } else if (scope.getParentModule() == ModuleScopeEnum.COMMITTEE_MEMBER) {
      CommitteeMember committeeMemberTest = committeeMemberRepository.findById(-1L).get();
      Object committeMemberShipParamChange = this.extractParameterDto(change, objectMapper);
      Object committeMemberShipsChange = this.extractCommitteMembershipDtos(change, objectMapper);
      CommitteeMemberDto committeeMemberDto = new CommitteeMemberDto();
      committeeMemberDto.setCommitteeMemberShipParam((ParameterDto) committeMemberShipParamChange);
      committeeMemberDto.setCommitteMemberships((List<CommitteeMembershipDto>) committeMemberShipsChange);
      companyMapper.committeeMemberDtoToCommitteeMember(committeeMemberTest, committeeMemberDto);
      List<CommitteMembership> updatedShipsList = new ArrayList<>();
      for (CommitteeMembershipDto committeeMembershipDto : committeeMemberDto.getCommitteMemberships()) {
        CommitteMembership updatedShip = this.updateCommitteeMembershipCustomForms(committeeMembershipDto.getId(),
            committeeMembershipDto.getSubmittedForm());
        updatedShipsList.add(updatedShip);
      }
      committeeMemberTest.setCommitteMemberships(updatedShipsList);
      committeeMemberRepository.save(committeeMemberTest);
      return committeeMemberTest;
    } else {
      throw new RuntimeException("missing implementation");

    }
  }

  public Object setData(CustomTabView customTabView, Object change) { //TODO: to be removed
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    if (customTabView.getCustomSection().getCustomFormModule().getModuleName().equals(CustomFormModulesEnum.CONTACT)) {
      Contact testContact = contactRepository.findById(-1L).get();
      ContactDto contactDto = objectMapper.convertValue(change, ContactDto.class);
      contactMapper.contactDtoToContact(testContact, contactDto);
      testContact.setSubmittedForm(submittedFormService.updateSubmittedForm(
          testContact.getSubmittedForm(), contactDto.getSubmittedForm()));
      contactRepository.save(testContact);
      return testContact;
    } else if (customTabView.getCustomSection().getCustomFormModule().getModuleName().equals(CustomFormModulesEnum.STAKEHOLDER)) {
      Stakeholder testStakeholder = stakeholderRepository.findById(-1L).get();
      StakeholderDto stakeholderDto = objectMapper.convertValue(change, StakeholderDto.class);
      stakeholderMapper.stakeholderDtoToDealStakeholder(testStakeholder, stakeholderDto);
      testStakeholder.setSubmittedForm(submittedFormService.updateSubmittedForm(
          testStakeholder.getSubmittedForm(), stakeholderDto.getSubmittedForm()));
      stakeholderRepository.save(testStakeholder);
      return testStakeholder;
    } else if (customTabView.getCustomSection().getCustomFormModule().getModuleName().equals(CustomFormModulesEnum.COMMITTEE_MEMBER)) {
      CommitteeMember committeeMemberTest = committeeMemberRepository.findById(-1L).get();
      Object committeMemberShipParamChange = this.extractParameterDto(change, objectMapper);
      Object committeMemberShipsChange = this.extractCommitteMembershipDtos(change, objectMapper);
      CommitteeMemberDto committeeMemberDto = new CommitteeMemberDto();
      committeeMemberDto.setCommitteeMemberShipParam((ParameterDto) committeMemberShipParamChange);
      committeeMemberDto.setCommitteMemberships((List<CommitteeMembershipDto>) committeMemberShipsChange);
      companyMapper.committeeMemberDtoToCommitteeMember(committeeMemberTest, committeeMemberDto);
      List<CommitteMembership> updatedShipsList = new ArrayList<>();
      for (CommitteeMembershipDto committeeMembershipDto : committeeMemberDto.getCommitteMemberships()) {
        CommitteMembership updatedShip = this.updateCommitteeMembershipCustomForms(committeeMembershipDto.getId(),
            committeeMembershipDto.getSubmittedForm());
        updatedShipsList.add(updatedShip);
      }
      committeeMemberTest.setCommitteMemberships(updatedShipsList);
      committeeMemberRepository.save(committeeMemberTest);
      return committeeMemberTest;
    } else {
      throw new RuntimeException("missing implementation");

    }
  }

  private CommitteMembership updateCommitteeMembershipCustomForms(Long committeeMembershipId, SubmittedFormDto submittedFormDto) {
    CommitteMembership committeeMembership = committeMembershipRepository.findById(committeeMembershipId)
        .orElseThrow(() -> new EntityNotFoundException("CommitteeMembership not found"));
    SubmittedForm submittedForm = committeeMembership.getSubmittedForm();
    SubmittedForm updatedForm = submittedFormService.updateSubmittedForm(submittedForm, submittedFormDto);
    committeeMembership.setSubmittedForm(updatedForm);
    CommitteMembership ship = committeMembershipRepository.save(committeeMembership);
    return ship;
  }

  private Object extractParameterDto(Object change, ObjectMapper objectMapper) {
    if (change instanceof Map map) {
      Map<String, Object> childMap = (Map<String, Object>) map.get("committeeMember");
      if (childMap != null) {
        return objectMapper.convertValue(childMap.get("committeeMemberShipParam"), ParameterDto.class);
      }
    } else if (change instanceof CommitteeMember member) {
      return member.getCommitteeMemberShipParam();
    }
    return null;
  }

  private List<CommitteeMembershipDto> extractCommitteMembershipDtos(Object change, ObjectMapper objectMapper) {
    if (change instanceof Map map) {
      Map<String, Object> childMap = (Map<String, Object>) map.get("committeeMember");
      if (childMap != null) {
        return objectMapper.convertValue(childMap.get("committeMemberships"), new TypeReference<List<CommitteeMembershipDto>>() {
        });
      }
    } else if (change instanceof CommitteeMember member) {
      return member.getCommitteMemberships().stream()
          .map(membership -> objectMapper.convertValue(membership, CommitteeMembershipDto.class))
          .collect(Collectors.toList());
    }
    return Collections.emptyList();
  }


}
