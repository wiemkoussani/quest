package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.workflow.SMRResponseDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.SMRResponseEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.deal.IcApprovalRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deal.IDealDataIntegrityService;
import com.africinvest.erp.service.Deal.IDealStaticFieldsDataIntegrityService;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DealDataIntegrityServiceImpl implements IDealDataIntegrityService {

  private final DealRepository dealRepository;
  private final IcApprovalRepository icApprovalRepository;
  private final ICApprovalInstrumentTypeRepository iCApprovalInstrumentTypeRepository;
  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;
  private final ParameterRepository parameterRepository;
  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;
  private final IDealStaticFieldsDataIntegrityService dealStaticFieldsDataIntegrityService;


  public List<Long> getNotFilledDynamicSubICApprovalMandatoryFields(Long dealId,
      List<Long> mandatoryIcApprovals) {
    List<Long> unfilledKeyList = new ArrayList<>();
    List<Parameter> parameters = new ArrayList<>();
    Deal deal = dealRepository.findById(dealId).orElse(null);

    iCApprovalInstrumentTypeRepository.findAllById(mandatoryIcApprovals).forEach(icApproval ->
        parameters.addAll(icApproval.getSubInstrumentType())
    );

    for (Parameter parameter : parameters) {
      if (!deal.getIcApprovals().isEmpty()) {
        for (IcApproval icApp : deal.getIcApprovals()) {
          for (SubIcApproval subIcApproval : icApp.getSubIcApprovals()) {
            if (subIcApproval.getSubInstrumentType().getId().equals(parameter.getId())
                && (subIcApproval.getLcyValue() == null || subIcApproval.getFcyValue() == null)) {
              unfilledKeyList.add(parameter.getId());
            }
          }
        }
      } else {
        unfilledKeyList.add(parameter.getId());
      }
    }
    return unfilledKeyList;
  }

  public List<Long> getNotFilledDynamicICApprovalMandatoryFields(Long dealId,
      Set<OverviewFields> mandatoryFields) {
    List<Long> unfilledKeyList = new ArrayList<>();
    List<ICApprovalInstrumentType> mandatoryFieldsEnumList = new ArrayList<>();

    Set<String> dynamicICApprovalFields = mandatoryFields.stream()
        .filter(field -> field.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL))
        .map(OverviewFields::getLabel).collect(Collectors.toSet());
    mandatoryFieldsEnumList.addAll(iCApprovalInstrumentTypeRepository.findByValueInAndActiveTrue(dynamicICApprovalFields));

    for (ICApprovalInstrumentType icApprovalInstrumentType : mandatoryFieldsEnumList) {
      IcApproval icApproval = icApprovalRepository.findByDealAndICApproval(dealId,
          icApprovalInstrumentType);
      if (icApproval != null) {
        if (icApproval.getLcyValue() == null || icApproval.getFcyValue() == null) {
          unfilledKeyList.add(icApprovalInstrumentType.getId());
        }
      } else {
        unfilledKeyList.add(icApprovalInstrumentType.getId());
      }
    }
    return unfilledKeyList;
  }

  public List<Long> getNotFilledCompanyKeyDates(Long dealId, Set<OverviewFields> mandatoryFields) {
    List<Long> unfilledKeyList = new ArrayList<>();
    List<CompanyKeyDateParameter> companyKeyDateParameters = new ArrayList<>();
    Deal deal = dealRepository.findById(dealId).orElse(null);

    Set<String> companyKeyDateFields = mandatoryFields.stream()
        .filter(field -> field.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES))
        .map(OverviewFields::getLabel).collect(Collectors.toSet());

    companyKeyDateParameters.addAll(companyKeyDateParameterRepository.findByValueInAndActiveTrue(companyKeyDateFields));

    if (deal.getCompany().getCompanyKeyDates().isEmpty()) {
      unfilledKeyList.addAll(
          companyKeyDateParameters.stream().mapToLong(CompanyKeyDateParameter::getId).boxed()
              .toList());
    } else {
      for (CompanyKeyDate companyKeyDate : deal.getCompany().getCompanyKeyDates()) {
        if (companyKeyDate.getDate() != null) {
          companyKeyDateParameters.removeIf(
              e -> e.getId().equals(companyKeyDate.getCompanyKeyParameter().getId()));
        }
      }
      unfilledKeyList.addAll(
          companyKeyDateParameters.stream().mapToLong(CompanyKeyDateParameter::getId).boxed()
              .toList());
    }
    return unfilledKeyList;
  }

  public List<Long> getNotFilledDealMainTerms(Long dealId, Set<OverviewFields> mandatoryFields) {
    List<Long> unfilledKeyList = new ArrayList<>();
    List<Parameter> mainTermParameters = new ArrayList<>();
    Deal deal = dealRepository.findById(dealId).orElse(null);

    Set<String> mainTermFields = mandatoryFields.stream()
        .filter(field -> field.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS))
        .map(OverviewFields::getLabel).collect(Collectors.toSet());

    mainTermParameters.addAll(parameterRepository.findByValueInAndActiveTrue(mainTermFields));

    if (deal.getMainTerms().isEmpty()) {
      unfilledKeyList.addAll(
          mainTermParameters.stream().mapToLong(Parameter::getId).boxed().toList());
    } else {
      for (MainTerm mainTerm : deal.getMainTerms()) {
        if (mainTerm.getValue() != null && mainTerm.getValue().length() != 0) {
          mainTermParameters.removeIf(
              e -> e.getId().equals(mainTerm.getMainTermParameter().getId()));
        }
      }
      unfilledKeyList.addAll(
          mainTermParameters.stream().mapToLong(Parameter::getId).boxed().toList());
    }
    return unfilledKeyList;
  }

  public List<Long> getNotFilledCustomKeyFigures(Long dealId, Set<OverviewFields> mandatoryFields) {
    List<OverviewFields> customKeyFiguresFields = new ArrayList<>();
    customKeyFiguresFields.addAll(mandatoryFields.stream()
        .filter(overviewFields -> overviewFields.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.Custom_Key_Figures))
        .collect(Collectors.toSet()));

    Deal deal =
        dealRepository
            .findById(dealId)
            .orElse(null);

    if (deal.getCustomKeyFigures() != null) {
      for (CustomFieldValue value : deal.getCustomKeyFigures().getCustomFieldValues()) {
        if (value.isValueValid()) {
          customKeyFiguresFields.removeIf(
              e -> e
                  .getId()
                  .equals(
                      value
                          .getCustomField()
                          .getRelatedOverviewField()
                          .getId()
                  )
          );
        }
      }
    }

    return new ArrayList<>(
        customKeyFiguresFields
            .stream()
            .mapToLong(OverviewFields::getId)
            .boxed()
            .toList()
    );
  }

  public List<Long> getNotFilledCustomValuationAtEntry(Long dealId, Set<OverviewFields> mandatoryFields) {
    List<OverviewFields> customValuationFields = new ArrayList<>();
    Deal deal =
        dealRepository
            .findById(dealId)
            .orElse(null);

    customValuationFields.addAll(mandatoryFields.stream()
        .filter(overviewFields -> overviewFields.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.Custom_Valuation_At_Entry))
        .collect(Collectors.toSet()));

    if (deal.getCustomValuationAtEntry() != null) {
      for (CustomFieldValue value : deal.getCustomValuationAtEntry().getCustomFieldValues()) {
        if (value.isValueValid()) {
          customValuationFields.removeIf(
              e -> e
                  .getId()
                  .equals(
                      value
                          .getCustomField()
                          .getRelatedOverviewField()
                          .getId()
                  )
          );
        }
      }
    }

    return new ArrayList<>(
        customValuationFields
            .stream()
            .mapToLong(OverviewFields::getId)
            .boxed()
            .toList()
    );
  }

  public List<Long> getNotFilledCustomOtherInfo(Long dealId, Set<OverviewFields> mandatoryFields) {
    List<OverviewFields> customOtherInfoFields = new ArrayList<>();
    Deal deal =
        dealRepository
            .findById(dealId)
            .orElse(null);

    customOtherInfoFields.addAll(mandatoryFields.stream()
        .filter(overviewFields -> overviewFields.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.Custom_Other_Deal_Info))
        .collect(Collectors.toSet()));

    if (deal.getCustomDealInfo() != null) {
      for (CustomFieldValue value : deal.getCustomDealInfo().getCustomFieldValues()) {
        if (value.isValueValid()) {
          customOtherInfoFields.removeIf(
              e -> e
                  .getId()
                  .equals(
                      value
                          .getCustomField()
                          .getRelatedOverviewField()
                          .getId()
                  )
          );
        }
      }
    }

    return new ArrayList<>(
        customOtherInfoFields
            .stream()
            .mapToLong(OverviewFields::getId)
            .boxed()
            .toList()
    );
  }

  public List<Long> getNotFilledCustomDealOverview(Long dealId, Set<OverviewFields> mandatoryFields) {
    List<OverviewFields> customOverviewDealFields = new ArrayList<>();
    Deal deal =
        dealRepository
            .findById(dealId)
            .orElse(null);

    customOverviewDealFields.addAll(mandatoryFields.stream()
        .filter(overviewFields -> overviewFields.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.Custom_DealOverviews))
        .collect(Collectors.toSet()));

    if (deal.getSubmittedForm() != null) {
      for (CustomFieldValue value : deal.getSubmittedForm().getCustomFieldValues()) {
        if (value.isValueValid()) {
          customOverviewDealFields.removeIf(
              e -> e
                  .getId()
                  .equals(
                      value
                          .getCustomField()
                          .getRelatedOverviewField()
                          .getId()
                  )
          );
        }
      }
    }

    return new ArrayList<>(
        customOverviewDealFields
            .stream()
            .mapToLong(OverviewFields::getId)
            .boxed()
            .toList()
    );
  }

  @Override
  public void setMissingFields(Long dealId, Long requestedStatusId, SMRResponseDto result) {
    Set<OverviewFields> mandatoryFields = overviewFieldsStatusConfigurationRepository.findByStatusId(requestedStatusId).stream()
        .filter(OverviewFieldsStatusConfiguration::isMandatory)
        .map(OverviewFieldsStatusConfiguration::getAssociatedField)
        .collect(Collectors.toSet());
    List<Long> icApprovals = getNotFilledDynamicICApprovalMandatoryFields(dealId,
        mandatoryFields);
    if (!icApprovals.isEmpty()) {
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
      result.setIcApprovalInstrumentTypeDtos(icApprovals);
      List<MandatoryFieldsEnum> supplierNames = new ArrayList<>();
      supplierNames.add(MandatoryFieldsEnum.AboutDeal_Dynmic);
      result.setMissingMandatoryFields(supplierNames);
    }
    List<Long> subICApprovals = getNotFilledDynamicSubICApprovalMandatoryFields(dealId,
        icApprovals);
    if (!subICApprovals.isEmpty()) {
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
      result.setSubICApprovalInstrumentTypeDtos(subICApprovals);
      List<MandatoryFieldsEnum> supplierNames = new ArrayList<>();
      supplierNames.add(MandatoryFieldsEnum.AboutDeal_Dynmic);
      result.setMissingMandatoryFields(supplierNames);
    }

    List<Long> companyKeyDates = getNotFilledCompanyKeyDates(dealId, mandatoryFields);
    if (!companyKeyDates.isEmpty()) {
      companyKeyDates.add(0L);
      result.setDynamicCompanyKeyDateDto(companyKeyDates);
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
    }

    List<Long> dealMainTerms = getNotFilledDealMainTerms(dealId, mandatoryFields);
    if (!dealMainTerms.isEmpty()) {
      dealMainTerms.add(0L);
      result.setDynamicDealMainTermDto(dealMainTerms);
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
    }
    List<MandatoryFieldsEnum> missingMandatoryFields = dealStaticFieldsDataIntegrityService.getNotFilledMandatoryFields(dealId,
        mandatoryFields, requestedStatusId);
    if (!missingMandatoryFields.isEmpty()) {
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
      result.setMissingMandatoryFields(missingMandatoryFields);
    }

    List<Long> customKeyFigures = getNotFilledCustomKeyFigures(dealId, mandatoryFields);
    if (!customKeyFigures.isEmpty()) {
      customKeyFigures.add(0L);
      result.setCustomKeyFigureFields(customKeyFigures);
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
    }
    List<Long> customValuation = getNotFilledCustomValuationAtEntry(dealId, mandatoryFields);
    if (!customValuation.isEmpty()) {
      customValuation.add(0L);
      result.setCustomValuationAtEntryFields(customValuation);
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
    }
    List<Long> customOtherInfo = getNotFilledCustomOtherInfo(dealId, mandatoryFields);
    if (!customOtherInfo.isEmpty()) {
      customOtherInfo.add(0L);
      result.setCustomOtherDealInfoFields(customOtherInfo);
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
    }
    List<Long> customDealOverview = getNotFilledCustomDealOverview(dealId, mandatoryFields);
    if (!customDealOverview.isEmpty()) {
      customDealOverview.add(0L);
      result.setCustomDealOverviewFields(customDealOverview);
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
    }
  }


}
