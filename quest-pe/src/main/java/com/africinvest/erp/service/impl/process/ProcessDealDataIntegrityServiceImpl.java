package com.africinvest.erp.service.impl.process;


import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.converters.mappers.ICApprovalMapper;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.deal.MainTermDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldValueDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.task.TaskFormFieldsDto;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.erp.service.process.IProcessDealDataIntegrityService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProcessDealDataIntegrityServiceImpl implements IProcessDealDataIntegrityService {

  private final ICApprovalMapper icApprovalMapper;
  private final SubmittedFormMapper submittedFormMapper;
  private final FormBuilderService formBuilderService;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  @Override
  public List<Long> getNotFilledDynamicSubICApprovalMandatoryFields(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal) {
    List<Parameter> icSubApprovalInstrumentTypes = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getDynamicSubICApprovalMandatoryFields();

    List<Parameter> unfilledKeyList = new ArrayList<>();
    if (taskFormFields != null) {
      if (taskFormFields.getDealDetails().getIcApprovals() != null) {
        List<IcApproval> icApprovals = new ArrayList<>();

        for (IcApprovalDto icApproval : taskFormFields.getDealDetails().getIcApprovals()) {
          IcApproval icApproval1 = icApprovalMapper.icApprovalDtoToIcApproval(icApproval);
          icApprovals.add(icApproval1);
        }
        for (Parameter parameter : icSubApprovalInstrumentTypes) {
          if (!taskFormFields.getDealDetails().getIcApprovals().isEmpty()) {
            for (IcApproval icApp : icApprovals) {
              unfilledSubICApprovals(unfilledKeyList, parameter, icApp);
            }
          } else {
            unfilledKeyList.add(parameter);
          }
        }
      } else {
        unfilledKeyList.addAll(icSubApprovalInstrumentTypes);
      }
    } else if (deal != null) {

      for (Parameter parameter : icSubApprovalInstrumentTypes) {
        if (!deal.getIcApprovals().isEmpty()) {
          for (IcApproval icApp : deal.getIcApprovals()) {
            unfilledSubICApprovals(unfilledKeyList, parameter, icApp);
          }
        } else {
          unfilledKeyList.add(parameter);
        }

      }
    }
    return unfilledKeyList.stream().map(Parameter::getId).collect(toList());
  }

  @Override
  public List<Long> getNotFilledDynamicICApprovalMandatoryFields(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal) {
    List<ICApprovalInstrumentType> icApprovalInstrumentTypes = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getDynamicICApprovalMandatoryFields();

    List<ICApprovalInstrumentType> unfilledKeyList = new ArrayList<>();
    if (taskFormFields != null) {
      if (taskFormFields.getDealDetails().getIcApprovals() != null) {
        List<IcApproval> icApprovals = new ArrayList<>();

        for (IcApprovalDto icApproval : taskFormFields.getDealDetails().getIcApprovals()) {
          IcApproval icApproval1 = icApprovalMapper.icApprovalDtoToIcApproval(icApproval);
          icApprovals.add(icApproval1);
        }

        for (ICApprovalInstrumentType icApprovalInstrumentType : icApprovalInstrumentTypes) {
          IcApproval icApproval = icApprovals.stream().filter(
              icApproval1 -> icApproval1.getIcApprovalInstrumentType().getId()
                  .equals(icApprovalInstrumentType.getId())).findFirst().orElse(null);

          if (icApproval == null || (icApproval != null && (icApproval.getLcyValue() == null
              || (icApproval.getFcyValue() == null && icApprovalInstrumentType.isHasFcy())))) {
            unfilledKeyList.add(icApprovalInstrumentType);
          }
        }
      } else {
        unfilledKeyList.addAll(icApprovalInstrumentTypes);
      }
    } else if (deal != null) {
      for (ICApprovalInstrumentType icApprovalInstrumentType : icApprovalInstrumentTypes) {
        IcApproval icApproval = deal.getIcApprovals().stream().filter(
            icApproval1 -> icApproval1.getIcApprovalInstrumentType().getId()
                .equals(icApprovalInstrumentType.getId())).findFirst().orElse(null);
        if (icApproval == null || (icApproval != null && (icApproval.getLcyValue() == null
            || (icApproval.getFcyValue() == null && icApprovalInstrumentType.isHasFcy())))) {
          unfilledKeyList.add(icApprovalInstrumentType);
        }
      }
    }

    return unfilledKeyList.stream().map(ICApprovalInstrumentType::getId).collect(toList());
  }

  @Override
  public List<Long> getNotFilledCompanyKeyDates(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal) {

    List<CompanyKeyDateParameter> KeyList = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getDynamicCompanyKeyDatesMandatoryFields();
    List<CompanyKeyDateParameter> unfilledKeyList = new ArrayList<>();
    if (taskFormFields != null) {
      if (taskFormFields.getCompanyDetails().getCompanyKeys() != null) {
        List<CompanyKeyDate> companyKeyDateList = taskFormFields.getCompanyDetails()
            .getCompanyKeys().stream()
            .map(dealCompanyParametersMapper::companyKeyDateDtoToCompanyKeyDate)
            .collect(toList());
        for (CompanyKeyDateParameter companyKeyDateParameter : KeyList) {
          if (!companyKeyDateList.isEmpty()) {
            for (CompanyKeyDate companyKeyDate : companyKeyDateList) {
              if (Objects.equals(companyKeyDate.getCompanyKeyParameter().getId(), companyKeyDateParameter.getId())
                  && companyKeyDate.getDate() == null) {
                unfilledKeyList.add(companyKeyDateParameter);
              }
            }
          } else {
            unfilledKeyList.add(companyKeyDateParameter);
          }
        }
      } else {
        unfilledKeyList.addAll(KeyList);
      }
    } else if (deal != null) {
      if (deal.getCompany().getCompanyKeyDates().isEmpty()) {
        unfilledKeyList.addAll(KeyList);
      } else {
        for (CompanyKeyDateParameter companyKeyDateParameter : KeyList) {
          CompanyKeyDate companyKeyDate = deal.getCompany().getCompanyKeyDates().stream().filter(
                  keydate -> Objects.equals(keydate.getCompanyKeyParameter().getId(), companyKeyDateParameter.getId())).findFirst()
              .orElse(null);
          if (companyKeyDate == null || companyKeyDate.getDate() == null) {
            unfilledKeyList.add(companyKeyDateParameter);
          }

        }
      }
    }

    return unfilledKeyList.stream().map(CompanyKeyDateParameter::getId).collect(toList());
  }

  @Override
  public List<Long> getNotFilledDealMainTerms(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal) {
    List<Parameter> keyList = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getDynamicDealMainTermMandatoryFields();
    List<Parameter> unfilledKeyList = new ArrayList<>();
    if (taskFormFields != null) {
      if (taskFormFields.getDealDetails().getOverviewMainTerms() != null
          && taskFormFields.getDealDetails().getOverviewMainTerms().getMainTerms() != null
          && !taskFormFields.getDealDetails().getOverviewMainTerms().getMainTerms().isEmpty()) {
        List<MainTerm> mainTerms = new ArrayList<>();
        for (MainTermDto mainTerm1 : taskFormFields.getDealDetails().getOverviewMainTerms()
            .getMainTerms()) {
          MainTerm mainTerm = dealCompanyParametersMapper.mainTermDtoToMainTerm(mainTerm1);
          mainTerms.add(mainTerm);
        }
        for (MainTerm mainTerm : mainTerms) {
          if ((mainTerm.getValue() == null || mainTerm.getValue().isEmpty())
              && keyList.stream().map(Parameter::getId).toList()
              .contains(mainTerm.getMainTermParameter().getId())) {
            unfilledKeyList.add(mainTerm.getMainTermParameter());
          }
        }

      } else {
        unfilledKeyList.addAll(keyList);
      }
    } else if (deal != null) {
      if (deal.getMainTerms().isEmpty()) {
        unfilledKeyList.addAll(keyList);
      } else {
        for (MainTerm mainTerm : deal.getMainTerms()) {
          if ((mainTerm.getValue() == null || mainTerm.getValue().isEmpty())
              && keyList.stream().map(Parameter::getId).toList()
              .contains(mainTerm.getMainTermParameter().getId())) {
            unfilledKeyList.add(mainTerm.getMainTermParameter());
          }
        }
      }

    }

    return unfilledKeyList.stream().map(Parameter::getId).collect(toList());
  }

  @Override
  public boolean areMandatoryCustomKeyFiguresFilled(FillFieldsFormTask formTask, Deal deal,
      TaskFormFieldsDto taskFormFields) {
    List<Long> overviewIds = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition()
        .getCustomKeyFigureFields()
        .stream()
        .map(OverviewFields::getId)
        .toList();

    if (overviewIds.isEmpty()) {
      return true;
    }

    List<CustomFieldDto> mandatoryCustomKeyFigures = new ArrayList<>(
        formBuilderService.getCustomFieldsByRelatedOverviewIds(overviewIds));

    if (taskFormFields == null) {
      SubmittedFormDto dealSubmittedKeyFiguresDto = submittedFormMapper.submittedFormToSubmittedFormDto(
          deal.getCustomKeyFigures());
      return areMandatoryCustomFieldsFilled(
          dealSubmittedKeyFiguresDto,
          mandatoryCustomKeyFigures);
    } else {
      return areMandatoryCustomFieldsFilled(
          taskFormFields.getDealDetails().getCustomKeyFigures(),
          mandatoryCustomKeyFigures);
    }

  }

  @Override
  public boolean areMandatoryCustomValuationFilled(FillFieldsFormTask formTask, Deal deal,
      TaskFormFieldsDto taskFormFields) {
    List<Long> overviewIds = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition()
        .getCustomValuationAtEntryFields()
        .stream()
        .map(OverviewFields::getId)
        .toList();

    if (overviewIds.isEmpty()) {
      return true;
    }

    List<CustomFieldDto> mandatoryCustomValuations = formBuilderService.getCustomFieldsByRelatedOverviewIds(
        overviewIds);

    if (taskFormFields == null) {
      SubmittedFormDto dealSubmittedValuationDto = submittedFormMapper.submittedFormToSubmittedFormDto(
          deal.getCustomValuationAtEntry());
      return areMandatoryCustomFieldsFilled(
          dealSubmittedValuationDto,
          mandatoryCustomValuations);
    } else {
      return areMandatoryCustomFieldsFilled(
          taskFormFields.getDealDetails().getCustomValuationAtEntry(),
          mandatoryCustomValuations);
    }

  }

  @Override
  public boolean areMandatoryCustomDealInfoFilled(FillFieldsFormTask formTask, Deal deal,
      TaskFormFieldsDto taskFormFields) {
    List<Long> overviewIds = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition()
        .getCustomOtherDealInfoFields()
        .stream()
        .map(OverviewFields::getId)
        .toList();

    if (overviewIds.isEmpty()) {
      return true;
    }

    List<CustomFieldDto> mandatoryCustomDealInfos = formBuilderService.getCustomFieldsByRelatedOverviewIds(
        overviewIds);

    if (taskFormFields == null) {
      SubmittedFormDto dealSubmittedOtherInfoDto = submittedFormMapper.submittedFormToSubmittedFormDto(
          deal.getCustomDealInfo());
      return areMandatoryCustomFieldsFilled(
          dealSubmittedOtherInfoDto,
          mandatoryCustomDealInfos);
    } else {
      return areMandatoryCustomFieldsFilled(
          taskFormFields.getDealDetails().getCustomDealInfo(),
          mandatoryCustomDealInfos);
    }

  }

  @Override
  public boolean areMandatoryCustomDealOverviewFilled(FillFieldsFormTask formTask, Deal deal,

      TaskFormFieldsDto taskFormFields) {
    List<Long> overviewIds = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition()
        .getCustomDealOverviewFields()
        .stream()
        .map(OverviewFields::getId)
        .toList();

    if (overviewIds.isEmpty()) {
      return true;
    }

    List<CustomFieldDto> mandatoryCustomDealOverviews = new ArrayList<>(
        formBuilderService.getCustomFieldsByRelatedOverviewIds(overviewIds));

    if (taskFormFields == null) {
      SubmittedFormDto dealSubmittedCustomOverviewsDto = submittedFormMapper.submittedFormToSubmittedFormDto(
          deal.getSubmittedForm());
      return areMandatoryCustomFieldsFilled(
          dealSubmittedCustomOverviewsDto,
          mandatoryCustomDealOverviews);
    } else {
      return areMandatoryCustomFieldsFilled(
          taskFormFields.getDealDetails().getCustomDealOverview(),
          mandatoryCustomDealOverviews);
    }

  }

  public boolean isCustomFieldFilled(CustomFieldDto field, List<CustomFieldValueDto> values) {
    if (field.getFieldType() == CustomFieldTypeEnum.checkbox) {
      return true;
    }
    for (CustomFieldValueDto value : values) {
      if (value.isValueValid() && value.getId().getCustomFieldId().equals(field.getId())) {
        return true;
      }
    }

    return false;
  }

  public boolean areMandatoryCustomFieldsFilled(
      SubmittedFormDto submittedValues,
      List<CustomFieldDto> customFieldList) {
    if (submittedValues == null) {
      return false;
    }

    List<CustomFieldDto> filledFields = customFieldList
        .stream()
        .filter(field -> isCustomFieldFilled(field, submittedValues.getCustomFieldValues()))
        .toList();

    //If submitted Fields List size equals the size of mandatory Fields, then return true
    return filledFields.size() == customFieldList.size();
  }

  public void unfilledSubICApprovals(List<Parameter> unfilledKeyList, Parameter parameter,
      IcApproval icApp) {
    for (SubIcApproval subIcApproval : icApp.getSubIcApprovals()) {
      if (subIcApproval.getSubInstrumentType().getId().equals(parameter.getId())
          && (subIcApproval.getLcyValue() == null || subIcApproval.getFcyValue() == null)) {
        unfilledKeyList.add(parameter);
      }
    }
  }


}
