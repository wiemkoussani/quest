package com.africinvest.erp.converters.mappers.services;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.workflow.TeamDefinition;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkflowDefinitionMapperService {

  @Autowired
  private ICApprovalInstrumentTypeRepository icApprovalInstrumentTypeRepository;

  @Autowired
  private ParameterRepository parameterRepository;

  @Autowired
  private OverviewFieldsRepository overviewFieldsRepository;

  @Autowired
  private CompanyKeyDateParameterRepository companyKeyDateParameterRepository;

  @Named("companyKeyDateParameterListToLongList")
  public List<Long> companyKeyDateParameterListToLongList(List<CompanyKeyDateParameter> companyKeyDateParameterList) {
    List<Long> ids = new ArrayList<>();
    if (companyKeyDateParameterList != null && !companyKeyDateParameterList.isEmpty()) {
      ids = companyKeyDateParameterList.stream().mapToLong(CompanyKeyDateParameter::getId).boxed().collect(Collectors.toList());
      ids.add(0L);
    }
    return ids;
  }

  @Named("mainTermsMandatoryFieldListToLongList")
  public List<Long> mainTermsMandatoryFieldListToLongList(List<Parameter> parameterList) {
    List<Long> ids = new ArrayList<>();
    if (parameterList != null && !parameterList.isEmpty()) {
      ids = parameterList.stream().mapToLong(Parameter::getId).boxed().collect(Collectors.toList());
      ids.add(0L);
    }
    return ids;
  }

  public List<Long> icApprovalInstrumentTypeListToLongList(List<ICApprovalInstrumentType> icApprovalInstrumentTypeList) {
    List<Long> ids = new ArrayList<>();
    if (icApprovalInstrumentTypeList != null) {
      for (ICApprovalInstrumentType icApprovalInstrumentType : icApprovalInstrumentTypeList) {
        ids.add(icApprovalInstrumentType.getId());
      }
    }
    return ids;
  }

  public List<Long> parameterListToLongList(List<Parameter> parameterList) {
    List<Long> ids = new ArrayList<>();
    if (parameterList != null) {
      for (Parameter parameter : parameterList) {
        ids.add(parameter.getId());
      }
    }
    return ids;
  }

  public List<Long> overviewFieldsListToLongList(List<OverviewFields> overviewFieldsList) {
    List<Long> ids = new ArrayList<>();
    if (overviewFieldsList != null) {
      ids = overviewFieldsList.stream().map(OverviewFields::getId).toList();
    }
    return ids;
  }

  @Named("longListToCompanyKeyDateParameterList")
  public List<CompanyKeyDateParameter> longLisToCompanyKeyDateParameterList(List<Long> longList) {
    List<CompanyKeyDateParameter> companyKeyDateParameterList = new ArrayList<>();
    if (longList != null && !longList.isEmpty()) {
      companyKeyDateParameterList.addAll((Collection<? extends CompanyKeyDateParameter>) companyKeyDateParameterRepository.findAllById(longList));
    }
    return companyKeyDateParameterList;
  }

  @Named("longListToMainTermsMandatoryFieldList")
  public List<Parameter> longListToMainTermsMandatoryFieldList(List<Long> longList) {
    List<Parameter> mainTermsMandatoryFieldList = new ArrayList<>();
    if (longList != null && !longList.isEmpty()) {
      mainTermsMandatoryFieldList = (List<Parameter>) parameterRepository.findAllById(longList);
    }
    return mainTermsMandatoryFieldList;
  }

  public List<ICApprovalInstrumentType> longListToIcApprovalInstrumentTypeList(List<Long> longList) {
    List<ICApprovalInstrumentType> icApprovalInstrumentTypeList = new ArrayList<>();
    if (longList != null) {
      for (Long id : longList) {
        icApprovalInstrumentTypeList.add(icApprovalInstrumentTypeRepository.findById((id)).orElse(null));
      }
    }
    return icApprovalInstrumentTypeList;
  }

  public List<Parameter> longListToParameterList(List<Long> longList) {
    List<Parameter> parameterList = new ArrayList<>();
    if (longList != null) {
      for (Long id : longList) {
        parameterList.add(parameterRepository.findById((id)).orElse(null));
      }
    }
    return parameterList;
  }

  public List<OverviewFields> longListToOverviewFieldsList(List<Long> longList) {
    List<OverviewFields> overviewList = new ArrayList<>();
    if (longList != null) {
      overviewList = (List<OverviewFields>) overviewFieldsRepository.findAllById(longList);
    }
    return overviewList;
  }

  @Named("statusToValidated")
  public Boolean statusToValidated(TaskStatusEnum status) {
    return status.equals(TaskStatusEnum.NOT_ANSWERED) ? null : status.equals(TaskStatusEnum.VALIDATED);
  }

  @Named("dealToDealShortName")
  public String dealToDealShortName(Deal deal) {
    return deal != null ? deal.getDealShortName() : null;
  }

  @Named("dealToDealId")
  public Long dealToDealId(Deal deal) {
    return deal != null ? deal.getId() : null;
  }

  @Named("teamDefinitionToTeamDefinitionId")
  public Long teamDefinitionToTeamDefinitionId(TeamDefinition teamDefinition) {
    return teamDefinition != null ? teamDefinition.getId() : null;
  }

  @Named("fundToFundId")
  public Long fundToFundId(Fund fund) {
    return fund != null ? fund.getId() : null;
  }

  @Named("generateVersion")
  public String generateVersion(String version) {
    String result;
    int openParenthesesIndex = version.indexOf('(');
    if (openParenthesesIndex == -1) {
      result = version + " (1)";
    } else {
      int closeParenthesesIndex = version.indexOf(')');
      String versionName = version.substring(0, openParenthesesIndex);
      int versionCounter = Integer.parseInt(
          version.substring(openParenthesesIndex + 1, closeParenthesesIndex));
      versionCounter++;
      result = versionName + "(" + versionCounter + ")";
    }
    return result;
  }
}
