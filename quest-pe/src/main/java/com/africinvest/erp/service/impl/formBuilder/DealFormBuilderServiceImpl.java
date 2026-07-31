package com.africinvest.erp.service.impl.formBuilder;

import com.africinvest.erp.converters.mappers.formBuilder.CustomFieldMapper;
import com.africinvest.erp.converters.mappers.formBuilder.CustomFormMapper;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.formBuilder.*;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.deal.overview.DealCustomOverviewsDtos;
import com.africinvest.erp.dto.deal.overview.DealOverviewsCustomFormDtos;
import com.africinvest.erp.dto.formBuilder.CustomFieldSetDto;
import com.africinvest.erp.dto.formBuilder.CustomFormDto;
import com.africinvest.erp.dto.formBuilder.FieldValueWrapperDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.formBuilder.CustomFieldRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.service.formBuilder.IDealFormBuilderService;
import com.africinvest.erp.service.formBuilder.IFormBuilderVisibilityService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealFormBuilderServiceImpl implements IDealFormBuilderService {


  private final CustomFormMapper customFormMapper;
  private final CustomFieldMapper customFieldMapper;
  private final CustomFormRepository formRepository;
  private final CustomFieldRepository fieldRepository;
  private final DealRepository dealRepository;
  private final OverviewFieldsRepository overviewFieldsRepository;
  private final StatusRepository statusRepository;
  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository;
  private final EnvironmentFieldsRepository environmentFieldsRepository;
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
  private final IFormBuilderVisibilityService formBuilderVisibilityService;

  @Override
  public List<CustomFormDto> getCustomFormByDealScopes(Long entityId) {
    List<CustomForm> customForms = formRepository.findByParentModuleAndSectionName("DEAL.DEAL_ITEMS.PROFILE", CustomFormModulesEnum.DEAL);

    List<CustomFormDto> customFormsDtos = new ArrayList<>();
    if (customForms != null) {
      for (CustomForm customForm : customForms) {
        CustomFormDto customFormDto = new CustomFormDto();
        formBuilderVisibilityService.applyRuleVisibilityFilter(customForm, entityId);
        customFormDto = customFormMapper.customFormToCustomFormDto(customForm);
        customFormsDtos.add(customFormDto);
      }
    }
    return customFormsDtos;
  }

  @Override
  public List<CustomFormDto> getDealOverviewCustomForms(Long entityId) {
    List<SubModuleScopeEnum> dealRelatedScopes = List.of(SubModuleScopeEnum.DEAL_OVERVIEW);
    List<CustomForm> dealRelatedForms = formRepository.findByEntityScopeIn(dealRelatedScopes);

    List<CustomForm> customForms = new ArrayList<>(
        formRepository.findByParentModuleAndSectionNameAndIsDynamicTrue("DEAL.DEAL_ITEMS.PROFILE", CustomFormModulesEnum.DEAL));
    customForms.addAll(dealRelatedForms);

    return customForms.stream()
        .map(customForm -> {
          CustomFormDto customFormDto = customFormMapper.customFormToCustomFormDto(customForm);
          customFormDto.setCustomFormVisibilityMap(
              formBuilderVisibilityService.getCustomFormVisibilityMapDto(customForm, entityId));
          return customFormDto;
        })
        .collect(Collectors.toList());

  }

  @Override
  public DealOverviewsCustomFormDtos getDealCustomFormsByRelatedOverviewIds(
      List<Long> overviewIdsList) {

    List<CustomForm> dealRelatedForms = formRepository.findByParentModuleAndSectionName("DEAL.DEAL_ITEMS.PROFILE",
        CustomFormModulesEnum.DEAL);

    DealOverviewsCustomFormDtos dealOverviewsCustomFormDtos = new DealOverviewsCustomFormDtos();

// Map to associate EntityScope with corresponding setters
    Map<SubModuleScopeEnum, Consumer<CustomFormDto>> scopeToSetterMap = Map.of(
        SubModuleScopeEnum.DEAL_OVERVIEW, dealOverviewsCustomFormDtos::setCustomDealOverviewsForm,
        SubModuleScopeEnum.KEY_FIGURES, dealOverviewsCustomFormDtos::setCustomKeyFiguresForm,
        SubModuleScopeEnum.VALUATION_AT_ENTRY, dealOverviewsCustomFormDtos::setCustomValuationAtEntryForm,
        SubModuleScopeEnum.OTHER_DEAL_INFO, dealOverviewsCustomFormDtos::setCustomDealInfoForm
    );

    for (CustomForm customForm : dealRelatedForms) {
      CustomFormDto customFormDto = getCustomFormByOverviewsIds(customForm, overviewIdsList);

      if (customForm.getEntityScope() == null) {
        dealOverviewsCustomFormDtos.getDynamicCustomForms().add(customFormDto);
      } else {
        scopeToSetterMap.getOrDefault(customForm.getEntityScope(), cf -> {
        }).accept(customFormDto);
      }
    }

    return dealOverviewsCustomFormDtos;
  }

  @Override
  public DealOverviewsCustomFormDtos getUnfilledCustomFieldsByCheckedMandatoryOverviewIdsAndDealId(
      List<Long> overviewsIds, Long dealId) {

    Deal dealById = dealRepository.findById(dealId).orElse(null);

    try {
      if (dealById == null) {
        throw new NotFoundException("deal with this this id <" + dealId + ">, not found");
      }
    } catch (NotFoundException e) {
      throw new RuntimeException(e);
    }

    return getUnfilledCustomFieldsByCheckedMandatoryOverviewIdsAndDeal(overviewsIds, dealById);
  }

  public DealOverviewsCustomFormDtos getUnfilledCustomFieldsByCheckedMandatoryOverviewIdsAndDeal(
      List<Long> overviewsIds, Deal deal) {

    List<CustomForm> dealRelatedForms = formRepository.findByParentModuleAndSectionName("DEAL.DEAL_ITEMS.PROFILE",
        CustomFormModulesEnum.DEAL);

    DealOverviewsCustomFormDtos dealOverviewsCustomFormDtos = new DealOverviewsCustomFormDtos();

    for (CustomForm customForm : dealRelatedForms) {
      if (customForm.getEntityScope() == null) {
        dealOverviewsCustomFormDtos.getDynamicCustomForms().add(
            getUnFilledCustomForm(deal.getSubmittedForm(), customForm, overviewsIds));
      } else {
        setUnfilledCustomFormByScope(overviewsIds, deal, customForm, dealOverviewsCustomFormDtos);
      }

    }

    return dealOverviewsCustomFormDtos;
  }


  private void setUnfilledCustomFormByScope(List<Long> overviewsIds, Deal deal, CustomForm customForm,
      DealOverviewsCustomFormDtos dealOverviewsCustomFormDtos) {
    switch (customForm.getEntityScope()) {
      case DEAL_OVERVIEW -> dealOverviewsCustomFormDtos.setCustomDealOverviewsForm(
          getUnFilledCustomForm(deal.getSubmittedForm(), customForm, overviewsIds)
      );
      case KEY_FIGURES -> dealOverviewsCustomFormDtos.setCustomKeyFiguresForm(
          getUnFilledCustomForm(deal.getCustomKeyFigures(), customForm, overviewsIds)
      );
      case VALUATION_AT_ENTRY -> dealOverviewsCustomFormDtos.setCustomValuationAtEntryForm(
          getUnFilledCustomForm(deal.getCustomValuationAtEntry(), customForm, overviewsIds)
      );
      case OTHER_DEAL_INFO -> dealOverviewsCustomFormDtos.setCustomDealInfoForm(
          getUnFilledCustomForm(deal.getCustomDealInfo(), customForm, overviewsIds)
      );
      default -> System.out.println("Unfound entity scope !");
    }
  }

  private CustomFormDto getUnFilledCustomForm(
      SubmittedForm submission,
      CustomForm form,
      List<Long> overviewsIds
  ) {
    CustomFormDto customFormDto = new CustomFormDto();
    customFormDto.setEntityScope(form.getEntityScope());
    customFormDto.setId(form.getId());

    for (CustomFieldset fieldSet : form.getFieldSets()) {
      CustomFieldSetDto fieldsetToFill = new CustomFieldSetDto();

      for (CustomField field : fieldSet.getFields()) {
        if (overviewsIds.contains(field.getRelatedOverviewField().getId())) {
          if (isEmptyCustomFieldValue(field, submission)) {
            fieldsetToFill.getFields().add(customFieldMapper.customFieldToCustomFieldDto(field));
          }
        }
      }
      if (fieldsetToFill.getFields().size() > 0) {
        fieldsetToFill.setFieldsetName(fieldSet.getFieldsetName());
        fieldsetToFill.setStaticFieldset(fieldSet.isStaticFieldset());
        fieldsetToFill.setOrder(fieldSet.getFieldsetOrder());
        fieldsetToFill.setHtmlId(fieldSet.getHtmlId());
        fieldsetToFill.setId(fieldSet.getId());
        customFormDto.getFieldSets().add(fieldsetToFill);
      }
    }
    return customFormDto;
  }


  @Override
  public DealCustomOverviewsDtos getUnfilledCheckedMandatoryOverviewIds(
      List<Long> overviewsIds, Deal deal) {

    List<CustomForm> dealRelatedForms = formRepository.findByParentModuleAndSectionName("DEAL.DEAL_ITEMS.PROFILE",
        CustomFormModulesEnum.DEAL);

    DealCustomOverviewsDtos dealOverviewsCustomFormDtos = new DealCustomOverviewsDtos();
    for (CustomForm customForm : dealRelatedForms) {
      if (customForm.getEntityScope() == null) {
        dealOverviewsCustomFormDtos
            .getCustomDealOverviewsIds()
            .addAll(getUnfilledOverviews(deal.getSubmittedForm(), customForm, overviewsIds));
      } else {
        addUnfilledCheckedMandatoryOverviewIdsByScope(overviewsIds, deal, customForm, dealOverviewsCustomFormDtos);
      }
    }

    return dealOverviewsCustomFormDtos;
  }

  private void addUnfilledCheckedMandatoryOverviewIdsByScope(List<Long> overviewsIds, Deal deal, CustomForm customForm,
      DealCustomOverviewsDtos dealOverviewsCustomFormDtos) {
    switch (customForm.getEntityScope()) {
      case DEAL_OVERVIEW -> dealOverviewsCustomFormDtos
          .getCustomDealOverviewsIds()
          .addAll(getUnfilledOverviews(deal.getSubmittedForm(), customForm, overviewsIds));
      case KEY_FIGURES -> dealOverviewsCustomFormDtos
          .getCustomKeyFiguresIds()
          .addAll(getUnfilledOverviews(deal.getCustomKeyFigures(), customForm, overviewsIds));
      case VALUATION_AT_ENTRY -> dealOverviewsCustomFormDtos
          .getCustomValuationAtEntryIds()
          .addAll(
              getUnfilledOverviews(deal.getCustomValuationAtEntry(), customForm, overviewsIds));
      case OTHER_DEAL_INFO -> dealOverviewsCustomFormDtos
          .getCustomDealInfoIds()
          .addAll(getUnfilledOverviews(deal.getCustomDealInfo(), customForm, overviewsIds));
      default -> System.out.println("Unfound entity scope !");
    }
  }

  private List<Long> getUnfilledOverviews(
      SubmittedForm submission,
      CustomForm form,
      List<Long> overviewsIds
  ) {
    List<Long> unfilledOverviewsIds = new ArrayList<>();

    for (CustomFieldset fieldSet : form.getFieldSets()) {
      for (CustomField field : fieldSet.getFields()) {
        if (field.getFieldType().equals(CustomFieldTypeEnum.retrieved_field)) {
          continue;
        }
        if (overviewsIds.contains(field.getRelatedOverviewField().getId()) && (isEmptyCustomFieldValue(field, submission))) {
          unfilledOverviewsIds.add(field.getRelatedOverviewField().getId());
        }
      }
    }
    return unfilledOverviewsIds;
  }

  private boolean isEmptyCustomFieldValue(CustomField field, SubmittedForm submittedForm) {
    if (submittedForm == null) {
      return true;
    }

    //Find the CustomFieldValue that references the corresponding Field!
    for (CustomFieldValue value : submittedForm.getCustomFieldValues()) {
      //If found, check if it is empty
      if (value.getId().getCustomFieldId().equals(field.getId())) {
        return !value.isValueValid();
      }
    }
    //If the corresponding field is not found in the list of submitted values,
    //then the field was not submitted => true
    return true;
  }

  @Override
  public DealOverviewsCustomFormDtos getDealCustomForms() {
    List<SubModuleScopeEnum> dealRelatedScopes = new ArrayList<>(List.of(
        SubModuleScopeEnum.DEAL_OVERVIEW,
        SubModuleScopeEnum.KEY_FIGURES,
        SubModuleScopeEnum.VALUATION_AT_ENTRY,
        SubModuleScopeEnum.OTHER_DEAL_INFO
    ));
    List<CustomForm> dealRelatedForms = formRepository.findByEntityScopeIn(dealRelatedScopes);

    List<CustomForm> dealRelatedDynamicForms = formRepository.findByParentModuleAndSectionNameAndIsDynamicTrue("DEAL.DEAL_ITEMS.PROFILE",
        CustomFormModulesEnum.DEAL);
    List<CustomFormDto> dealRelatedDynamicFormsDtos = dealRelatedDynamicForms.stream().map(this::getCustomForm).toList();
    DealOverviewsCustomFormDtos dealOverviewsCustomFormDtos = new DealOverviewsCustomFormDtos();
    dealOverviewsCustomFormDtos.setDynamicCustomForms(dealRelatedDynamicFormsDtos);
    for (CustomForm customForm : dealRelatedForms) {
      switch (customForm.getEntityScope()) {
        case DEAL_OVERVIEW -> dealOverviewsCustomFormDtos.setCustomDealOverviewsForm(
            getCustomForm(customForm)
        );
        case KEY_FIGURES -> dealOverviewsCustomFormDtos.setCustomKeyFiguresForm(
            getCustomForm(customForm)
        );
        case VALUATION_AT_ENTRY -> dealOverviewsCustomFormDtos.setCustomValuationAtEntryForm(
            getCustomForm(customForm)
        );
        case OTHER_DEAL_INFO -> dealOverviewsCustomFormDtos.setCustomDealInfoForm(
            getCustomForm(customForm)
        );
        default -> System.out.println("Unfound entity scope !");
      }
    }
    return dealOverviewsCustomFormDtos;
  }

  private CustomFormDto getCustomFormByOverviewsIds(CustomForm form, List<Long> overviewsIds) {
    CustomFormDto customFormDto = new CustomFormDto();
    customFormDto.setEntityScope(form.getEntityScope());
    customFormDto.setId(form.getId());

    for (CustomFieldset fieldSet : form.getFieldSets()) {
      CustomFieldSetDto fieldsetToValidate = new CustomFieldSetDto();

      for (CustomField field : fieldSet.getFields()) {
        if (!field.getFieldType().equals(CustomFieldTypeEnum.retrieved_field) && overviewsIds.contains(
            field.getRelatedOverviewField().getId())) {
          fieldsetToValidate.getFields().add(customFieldMapper.customFieldToCustomFieldDto(field));
        }
      }
      if (fieldsetToValidate.getFields().size() > 0) {
        fieldsetToValidate.setFieldsetName(fieldSet.getFieldsetName());
        fieldsetToValidate.setStaticFieldset(fieldSet.isStaticFieldset());
        fieldsetToValidate.setOrder(fieldSet.getFieldsetOrder());
        fieldsetToValidate.setHtmlId(fieldSet.getHtmlId());
        fieldsetToValidate.setId(fieldSet.getId());
        customFormDto.getFieldSets().add(fieldsetToValidate);
      }
    }
    return customFormDto;
  }

  private CustomFormDto getCustomForm(CustomForm form) {
    CustomFormDto customFormDto = new CustomFormDto();
    customFormDto.setEntityScope(form.getEntityScope());
    customFormDto.setId(form.getId());

    for (CustomFieldset fieldSet : form.getFieldSets()) {
      CustomFieldSetDto fieldsetToValidate = new CustomFieldSetDto();

      for (CustomField field : fieldSet.getFields()) {
        fieldsetToValidate.getFields().add(customFieldMapper.customFieldToCustomFieldDto(field));
      }
      if (fieldsetToValidate.getFields().size() > 0) {
        fieldsetToValidate.setFieldsetName(fieldSet.getFieldsetName());
        fieldsetToValidate.setStaticFieldset(fieldSet.isStaticFieldset());
        fieldsetToValidate.setOrder(fieldSet.getFieldsetOrder());
        fieldsetToValidate.setHtmlId(fieldSet.getHtmlId());
        fieldsetToValidate.setId(fieldSet.getId());
        customFormDto.getFieldSets().add(fieldsetToValidate);
      }
    }
    return customFormDto;
  }


  @Transactional
  @Override
  public Object getMandatoryFieldValueByMandatoryFieldsEnum(Long dealId, MandatoryFieldsEnum mandatoryFieldsEnum) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      return new FieldValueWrapperDto("String", null);
    }
    Object result = null;
    result = getMandatoryFieldValueByMandatoryFieldsEnumForDeal(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }

    result = getMandatoryFieldValueByMandatoryFieldsEnumForCompany(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }

    return new FieldValueWrapperDto("String", null);
  }


  public Object getMandatoryFieldValueByMandatoryFieldsEnumForDeal(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {
    Object result = null;
    result = getMandatoryFieldValueByMandatoryFieldsEnumForDealMainFields(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForDealOtherInformation(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForDealMainTerms(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForDealICApproval(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForDealFinancialsAtEntry(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    return getMandatoryFieldValueByMandatoryFieldsEnumForDealMultiplesAtEntry(deal, mandatoryFieldsEnum);


  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForDealMainFields(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {

    return switch (mandatoryFieldsEnum) {
      case AboutDeal_investmentType -> new FieldValueWrapperDto("String",
          deal.getInvestmentTypeParameter() != null ? deal.getInvestmentTypeParameter().getValue() : null);
      case AboutDeal_revenue -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getRevenue() : null);
      case AboutDeal_investmentEntity -> new FieldValueWrapperDto("String",
          deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null ? deal.getFirstInvestment()
              .getInvestmentEntity().getName() : null);
      case AboutDeal_investmentSize ->
          new FieldValueWrapperDto("Number", deal.getFirstInvestment() != null ? deal.getFirstInvestment().getInvestmentSize() : null);
      case AboutDeal_investmentSizeLcy ->
          new FieldValueWrapperDto("Number", deal.getFirstInvestment() != null ? deal.getFirstInvestment().getInvestmentSizeLcy() : null);
      case AboutDeal_kpis -> new FieldValueWrapperDto("String", deal.getKpis());
      case AboutDeal_initialTicket ->
          new FieldValueWrapperDto("Number", deal.getFirstInvestment() != null ? deal.getFirstInvestment().getInitialTicket() : null);
      case AboutDeal_initialTicketLcy ->
          new FieldValueWrapperDto("Number", deal.getFirstInvestment() != null ? deal.getFirstInvestment().getInitialTicketLcy() : null);
      case AboutDeal_potentialFollowOnInvestment -> new FieldValueWrapperDto("Number",
          deal.getFirstInvestment() != null ? deal.getFirstInvestment().getPotentialFollowOnInvestment() : null);
      case AboutDeal_currency -> new FieldValueWrapperDto("String", deal.getCurrency() != null ? deal.getCurrency().getName() : null);
      case AboutDeal_operationType ->
          new FieldValueWrapperDto("String", deal.getOperationType() != null ? deal.getOperationType().getValue() : null);
      case AboutDeal_cashInAmount -> new FieldValueWrapperDto("Number", deal.getCashInAmount());
      case AboutDeal_cashOutAmount -> new FieldValueWrapperDto("Number", deal.getCashOutAmount());
      case AboutDeal_hotDeal -> new FieldValueWrapperDto("String", deal.getHotDeal() != null ? deal.getHotDeal().getValue() : null);
      case AboutDeal_subStatus -> new FieldValueWrapperDto("String", deal.getSubStatus() != null ? deal.getSubStatus().getValue() : null);
      case AboutDeal_quality -> new FieldValueWrapperDto("String", deal.getQuality() != null ? deal.getQuality().getValue() : null);
      case AboutDeal_exchangeRate -> new FieldValueWrapperDto("Number", deal.getExchangeRate());
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForDealMainTerms(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_investmentThesis -> new FieldValueWrapperDto("String", deal.getInvestmentThesis());
      case AboutDeal_sourcingContext -> new FieldValueWrapperDto("String", deal.getSourcingContext());
      case AboutDeal_impactThesis -> new FieldValueWrapperDto("String", deal.getImpactThesis());
      case AboutDeal_useOfFunds -> new FieldValueWrapperDto("String", deal.getUseOfFunds());
      case AboutDeal_identifiedRisk -> new FieldValueWrapperDto("String", deal.getIdentifiedRisk());
      case AboutDeal_soughtTransaction -> new FieldValueWrapperDto("String", deal.getSoughtTransaction());
      case AboutDeal_descriptionApprovedTransaction -> new FieldValueWrapperDto("String", deal.getDescriptionApprovedTransaction());
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForDealICApproval(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_icApproval -> new FieldValueWrapperDto("Boolean", deal.getIcApproval());
      case AboutDeal_icApprovalDate -> new FieldValueWrapperDto("Date", deal.getIcApprovalDate());
      case AboutDeal_eqLcy -> new FieldValueWrapperDto("Number", deal.getEqLcy());
      case AboutDeal_quasiEqLcy -> new FieldValueWrapperDto("Number", deal.getQuasiEqLcy());
      case AboutDeal_eqFcy -> new FieldValueWrapperDto("Number", deal.getEqFcy());
      case AboutDeal_quasiEqFcy -> new FieldValueWrapperDto("Number", deal.getQuasiEqFcy());
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForDealFinancialsAtEntry(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_asOfDate -> new FieldValueWrapperDto("Date", deal.getAsOfDate());
      case AboutDeal_financialsCurrency -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getFinancialsCurrency() != null ? deal.getCompany().getFinancialsCurrency()
              .getName() : null);
      case AboutDeal_premoneyEval -> new FieldValueWrapperDto("Number", deal.getPremoneyEval());
      case AboutDeal_postmoneyEval -> new FieldValueWrapperDto("Number", deal.getPostmoneyEval());
      case AboutDeal_sales -> new FieldValueWrapperDto("Number", deal.getSales());
      case AboutDeal_ebitda -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getEbitda() : null);
      case AboutDeal_netIncome -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getNetIncome() : null);
      case AboutDeal_netEquity -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getNetEquity() : null);
      case AboutDeal_netDebt -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getNetDebt() : null);
      case AboutDeal_totalAssets ->
          new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getTotalAssets() : null);
      case AboutDeal_salaries -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getSalaries() : null);
      case AboutDeal_numberOfEmployees ->
          new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getNumberOfEmployees() : null);
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForDealMultiplesAtEntry(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_turnover -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getTurnover() : null);
      case AboutDeal_priceEarning -> new FieldValueWrapperDto("Number", deal.getPriceEarning());
      case AboutDeal_priceToBook -> new FieldValueWrapperDto("Number", deal.getPriceToBook());
      case AboutDeal_comments -> new FieldValueWrapperDto("String", deal.getComments());
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForDealOtherInformation(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_dealLead ->
          new FieldValueWrapperDto("String", deal.getDealLead() != null ? deal.getDealLead().constructFullName() : null);
      case AboutDeal_dropboxLink ->
          new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getDropboxLink() : null);
      default -> null;
    };
  }


  public Object getMandatoryFieldValueByMandatoryFieldsEnumForCompany(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {
    Object result = null;
    result = getMandatoryFieldValueByMandatoryFieldsEnumForCompanyShareholding(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForCompanyMainFinancials(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForCompanyRegion(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForCompanyOtherInformation(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForCompanyMainFields(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    result = getMandatoryFieldValueByMandatoryFieldsEnumForCompanyActivity(deal, mandatoryFieldsEnum);
    if (result != null) {
      return result;
    }
    return getMandatoryFieldValueByMandatoryFieldsEnumForCompanyDates(deal, mandatoryFieldsEnum);
  }


  public Object getMandatoryFieldValueByMandatoryFieldsEnumForCompanyMainFields(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {

    return switch (mandatoryFieldsEnum) {
      case AboutCompany_name -> new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getName() : null);
      case AboutCompany_shortName ->
          new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getShortName() : null);
      case AboutCompany_alias -> new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getAlias() : null);
      case AboutCompany_anticipatedOwnership ->
          new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getAnticipatedOwnership() : null);
      case AboutCompany_femaleLed ->
          new FieldValueWrapperDto("Boolean", deal.getCompany() != null ? deal.getCompany().getFemaleLed() : null);
      case AboutCompany_youthLed -> new FieldValueWrapperDto("Boolean", deal.getCompany() != null ? deal.getCompany().getYouthLed() : null);
      case AboutCompany_monitoringCategory -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getMonitoringCategory() != null ? deal.getCompany().getMonitoringCategory()
              .getValue() : null);
      case AboutCompany_phone -> new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getPhone() : null);
      case AboutCompany_rib -> new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getRib() : null);
      case AboutCompany_uniqueIdentifier ->
          new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getUniqueIdentifier() : null);
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForCompanyRegion(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {

    return switch (mandatoryFieldsEnum) {
      case AboutCompany_office -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getOffice() != null ? deal.getCompany().getOffice().getOfficeName() : null);
      case AboutCompany_country -> new FieldValueWrapperDto("String",
          deal.getCompany() != null
              && deal.getCompany().getFullAddress() != null
              && deal.getCompany().getFullAddress().getCountry() != null ? getLocationName(deal.getCompany().getFullAddress().getCountry())
              : null);
      case AboutCompany_address -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getFullAddress() != null ? deal.getCompany().getFullAddress().getAddress() : null);
      case AboutCompany_city -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getFullAddress() != null ? deal.getCompany().getFullAddress().getCity() : null);
      case AboutCompany_state -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getFullAddress() != null ? deal.getCompany().getFullAddress().getState() : null);
      case AboutCompany_zipcode -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getFullAddress() != null ? deal.getCompany().getFullAddress().getZip() : null);
      case AboutCompany_governorate -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getFullAddress() != null
              && deal.getCompany().getFullAddress().getGovernorate() != null ? deal.getCompany().getFullAddress().getGovernorate().getName()
              : null);
      case AboutCompany_delegation -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getFullAddress() != null
              && deal.getCompany().getFullAddress().getDelegation() != null ? deal.getCompany().getFullAddress().getDelegation().getName()
              : null);
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForCompanyOtherInformation(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {

    return switch (mandatoryFieldsEnum) {

      case AboutCompany_website -> new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getWebsite() : null);
      case AboutCompany_eAndgCategory -> new FieldValueWrapperDto("String",
          deal.getCompany() != null && deal.getCompany().getEAndgCategory() != null ? deal.getCompany().getEAndgCategory().getValue()
              : null);
      case AboutCompany_legalForm -> new FieldValueWrapperDto("String", deal.getCompany() != null
          && deal.getCompany().getLegalForm() != null ? deal.getCompany().getLegalForm().getValue() : null);
      case AboutDeal_investmentRange ->
          new FieldValueWrapperDto("String", deal.getInvestmentRange() != null ? deal.getInvestmentRange().getValue() : null);
      case AboutDeal_allocationCriteria -> new FieldValueWrapperDto("String", deal.getAllctCrit());
      case AboutDeal_singleInvestment -> new FieldValueWrapperDto("Boolean", deal.getSingleCountryInvest());

      case AboutCompany_businessModelType -> new FieldValueWrapperDto("String", deal.getCompany() != null
          && deal.getCompany().getBusinessModelType() != null ? deal.getCompany().getBusinessModelType().getValue() : null);
      case AboutCompany_description ->
          new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getDescription() : null);
      case AboutCompany_stakeholders ->
          new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getKeyStakeholders() : null);
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForCompanyActivity(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {

    return switch (mandatoryFieldsEnum) {
      case AboutCompany_financialESGSector -> new FieldValueWrapperDto("String", deal.getCompany() != null
          && deal.getCompany().getFinancialESGSector() != null ? deal.getCompany().getFinancialESGSector().getValue() : null);
      case AboutCompany_africinvestSector -> new FieldValueWrapperDto("String", deal.getCompany() != null
          && deal.getCompany().getAfricinvestSector() != null ? deal.getCompany().getAfricinvestSector().getValue() : null);
      case AboutCompany_businessDescription ->
          new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getBusinessDescription() : null);
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForCompanyMainFinancials(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {
    return switch (mandatoryFieldsEnum) {
      case AboutCompany_asOfYear -> new FieldValueWrapperDto("Date", deal.getCompany() != null ? deal.getCompany().getAsOfYear() : null);
      case AboutCompany_turnover -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getTurnover() : null);
      case AboutCompany_numberOfEmployees ->
          new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getNumberOfEmployees() : null);
      case AboutCompany_totalAssets ->
          new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getTotalAssets() : null);
      case AboutCompany_ebitda -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getEbitda() : null);
      case AboutCompany_netIncome ->
          new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getNetIncome() : null);
      case AboutCompany_netDebt -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getNetDebt() : null);
      case AboutCompany_equity -> new FieldValueWrapperDto("Number", deal.getCompany() != null ? deal.getCompany().getEquity() : null);
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForCompanyShareholding(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {

    return switch (mandatoryFieldsEnum) {
      case AboutCompany_shareholdingText ->
          new FieldValueWrapperDto("String", deal.getCompany() != null ? deal.getCompany().getShareholdingText() : null);
      default -> null;
    };
  }

  public Object getMandatoryFieldValueByMandatoryFieldsEnumForCompanyDates(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum) {

    return switch (mandatoryFieldsEnum) {
      case AboutCompany_identificationYear ->
          new FieldValueWrapperDto("Date", deal.getCompany() != null ? deal.getCompany().getIdentificationYear() : null);
      case AboutCompany_dateOfStartOfActivity ->
          new FieldValueWrapperDto("Date", deal.getCompany() != null ? deal.getCompany().getDateOfStartOfActivity() : null);
      case AboutCompany_incorporationDate ->
          new FieldValueWrapperDto("Date", deal.getCompany() != null ? deal.getCompany().getIncorporationDate() : null);
      case AboutCompany_closingDate ->
          new FieldValueWrapperDto("Date", deal.getCompany() != null ? deal.getCompany().getClosingDate() : null);
      default -> null;
    };
  }


  @Override
  public void saveRelatedOverviewFields(List<CustomField> fields, SubModuleScopeEnum moduleScope,
      OverviewFieldRelatedEntityEnum relatedEntityEnum) {
    List<OverviewFields> allOverviewFieldsList = new ArrayList<>();
    List<EnvironmentOverviewFields> allEnvironmentOverviewFieldsList = new ArrayList<>();

    List<OverviewFields> newOverviewFieldsList = new ArrayList<>();
    List<EnvironmentOverviewFields> newEnvironmentOverviewFieldsList = new ArrayList<>();
    for (CustomField field : fields) {
      if (field.getFieldType().equals(CustomFieldTypeEnum.retrieved_field)) {
        continue;
      }
      OverviewFields overviewFields = field.getRelatedOverviewField();
      if (overviewFields == null) {
        overviewFields = new OverviewFields(field.getFieldName());
        overviewFields.setRelatedEntityEnum(relatedEntityEnum);
        overviewFields.setRelatedFieldSetEnum(this.findRelatedFieldSetEnum(moduleScope, relatedEntityEnum));
        overviewFields.setMandatoryFieldsEnum(this.findRelatedMandatoryEnum(moduleScope, relatedEntityEnum));
        field.setRelatedOverviewField(overviewFields);
        fieldRepository.save(field);
        newOverviewFieldsList.add(overviewFields);
      } else {
        overviewFields.setLabel(field.getFieldName());
      }
      allOverviewFieldsList.add(overviewFields);
    }
    overviewFieldsRepository.saveAll(allOverviewFieldsList);
    if (newOverviewFieldsList.size() > 0) {
      List<Status> statusList = (List<Status>) statusRepository.findAll();
      List<OverviewFieldsStatusConfiguration> newConfigs = new ArrayList<OverviewFieldsStatusConfiguration>();

      for (OverviewFields overviewItem : newOverviewFieldsList) {
        for (Status status : statusList) {
          newConfigs.add(new OverviewFieldsStatusConfiguration(status, overviewItem));
        }
      }
      overviewFieldsStatusConfigurationRepository.saveAll(newConfigs);
    }

    for (CustomField field : fields) {
      if (field.getFieldType().equals(CustomFieldTypeEnum.retrieved_field)) {
        continue;
      }
      EnvironmentOverviewFields environmentOverviewFields = field.getRelatedEnvironmentOverviewField();
      if (environmentOverviewFields == null) {
        environmentOverviewFields = new EnvironmentOverviewFields(field.getFieldName());
        environmentOverviewFields.setRelatedFieldSetEnum(this.findRelatedFieldSetEnum(moduleScope, relatedEntityEnum));
        environmentOverviewFields.setMandatoryFieldsEnum(this.findRelatedMandatoryEnum(moduleScope, relatedEntityEnum));
        field.setRelatedEnvironmentOverviewField(environmentOverviewFields);
        fieldRepository.save(field);
        newEnvironmentOverviewFieldsList.add(environmentOverviewFields);
      } else {
        environmentOverviewFields.setLabel(field.getFieldName());
      }
      allEnvironmentOverviewFieldsList.add(environmentOverviewFields);
    }

    //Save new and old overviews.
    environmentOverviewFieldsRepository.saveAll(allEnvironmentOverviewFieldsList);

    if (allEnvironmentOverviewFieldsList.size() > 0) {
      List<EnvironmentFields> environmentFields = environmentFieldsRepository.findAll();
      List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> newConfigs = new ArrayList<>();

      for (EnvironmentOverviewFields overviewItem : newEnvironmentOverviewFieldsList) {
        for (EnvironmentFields env : environmentFields) {
          newConfigs.add(new EnvironmentOverviewFieldsConfigurationEnvironmentFields(overviewItem, env));
        }
      }
      environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(newConfigs);
    }


  }

  private OverviewFieldRelatedFieldSetEnum findRelatedFieldSetEnum(SubModuleScopeEnum scope,
      OverviewFieldRelatedEntityEnum relatedEntityEnum) {
    if (scope == null) {
      return relatedEntityEnum.equals(OverviewFieldRelatedEntityEnum.DEAL)
          ? OverviewFieldRelatedFieldSetEnum.CUSTOM_DEAL_OVERVIEWS_FIELDSETS
          : OverviewFieldRelatedFieldSetEnum.CUSTOM_COMPANY_OVERVIEWS_FIELDSETS;
    }
    switch (scope) {
      case KEY_FIGURES -> {
        return OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES;
      }
      case VALUATION_AT_ENTRY -> {
        return OverviewFieldRelatedFieldSetEnum.DEAL_MULTIPLES_AT_ENTRY;
      }
      case OTHER_DEAL_INFO -> {
        return OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION;
      }
      case DEAL_OVERVIEW -> {
        return OverviewFieldRelatedFieldSetEnum.CUSTOM_DEAL_OVERVIEWS_FIELDSETS;
      }
      case COMPANY_PROFILE -> {
        return OverviewFieldRelatedFieldSetEnum.CUSTOM_COMPANY_OVERVIEWS_FIELDSETS;
      }
      default -> {
        try {
          throw new Exception("This scope " + scope + " is not an Overview related scope");
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      }
    }
  }

  private MandatoryFieldsEnum findRelatedMandatoryEnum(SubModuleScopeEnum scope, OverviewFieldRelatedEntityEnum relatedEntityEnum) {
    if (scope == null) {
      return relatedEntityEnum.equals(OverviewFieldRelatedEntityEnum.DEAL) ? MandatoryFieldsEnum.Custom_DealOverviews
          : MandatoryFieldsEnum.Custom_CompanyOverviews;
    }

    switch (scope) {
      case KEY_FIGURES -> {
        return MandatoryFieldsEnum.Custom_Key_Figures;
      }
      case VALUATION_AT_ENTRY -> {
        return MandatoryFieldsEnum.Custom_Valuation_At_Entry;
      }
      case OTHER_DEAL_INFO -> {
        return MandatoryFieldsEnum.Custom_Other_Deal_Info;
      }
      case DEAL_OVERVIEW -> {
        return MandatoryFieldsEnum.Custom_DealOverviews;
      }
      case COMPANY_PROFILE -> {
        return MandatoryFieldsEnum.Custom_CompanyOverviews;
      }
      default -> {
        try {
          throw new Exception("This scope " + scope + " is not an Overview related scope");
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      }
    }
  }

  private String getLocationName(Location location) {
    if (location instanceof Region region) {
      return region.getName() != null ? region.getName() : region.getGenericName();
    }
    if (location instanceof SubRegion subRegion) {
      return subRegion.getName() != null ? subRegion.getName() : subRegion.getGenericName();
    }
    if (location instanceof Country country) {
      return country.getName() != null ? country.getName() : country.getGenericName();
    }
    if (location instanceof Governorate governorate) {
      return governorate.getName() != null ? governorate.getName() : governorate.getGenericName();
    }
    if (location instanceof Delegation delegation) {
      return delegation.getName() != null ? delegation.getName() : delegation.getGenericName();
    }
    return null;
  }


}
