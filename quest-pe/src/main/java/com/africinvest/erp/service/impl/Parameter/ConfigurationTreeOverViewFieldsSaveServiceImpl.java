package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.parameter.ConfigurationTreeDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.service.Parameter.IConfigurationTreeOverViewFieldsSaveService;
import com.africinvest.erp.service.Parameter.IICApprovalInstrumentTypeService;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class ConfigurationTreeOverViewFieldsSaveServiceImpl implements IConfigurationTreeOverViewFieldsSaveService {


  private final ParameterMapper parameterMapper;
  private final ParameterRepository parameterRepository;
  private final IICApprovalInstrumentTypeService icApprovalInstrumentTypeService;
  private final ConfigurableOverviewFieldsRepository configurableOverviewFieldsRepository;
  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;
  private final OverviewFieldsRepository overviewFieldsRepository;
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository;
  private final EnvironmentFieldsRepository environmentFieldsRepository;
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
  private final StatusRepository statusRepository;
  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  @Override
  public void saveConfigurableOverviewfields(ConfigurationTreeDto tree) {
    List<OverviewFields> newFields = new ArrayList<>();
    List<EnvironmentOverviewFields> newEnvironmentFields = new ArrayList<>();
    List<ConfigurableOverviewFields> configurableOverviewFields = new ArrayList<>();
    saveIcApproval(tree, newFields, newEnvironmentFields, configurableOverviewFields);
    saveCompanyKeys(tree, newFields, newEnvironmentFields, configurableOverviewFields);
    saveMainTerms(tree, newFields, newEnvironmentFields, configurableOverviewFields);

    configurableOverviewFieldsRepository.saveAll(configurableOverviewFields);
    List<Status> statusList = (List<Status>) statusRepository.findAll();
    List<OverviewFieldsStatusConfiguration> newConfig = new ArrayList<>();
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> newEnvironmentOverviewConfig = new ArrayList<>();
    List<EnvironmentFields> environmentFields = environmentFieldsRepository.findAll();

    newFields.forEach(elt ->
        statusList.forEach(status ->
            newConfig.add(new OverviewFieldsStatusConfiguration(status, elt))));

    newEnvironmentFields.forEach(elt ->
        environmentFields.forEach(env ->
            newEnvironmentOverviewConfig.add(new EnvironmentOverviewFieldsConfigurationEnvironmentFields(elt, env))));

    overviewFieldsStatusConfigurationRepository.saveAll(newConfig);
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(newEnvironmentOverviewConfig);
  }

  public void saveMainTerms(ConfigurationTreeDto tree, List<OverviewFields> newFields, List<EnvironmentOverviewFields> newEnvironmentFields,
      List<ConfigurableOverviewFields> configurableOverviewFields) {
    if (tree.getDealStructureTreeDto().getMainTerms() != null) {
      List<Parameter> mainTerms = new ArrayList<>();
      for (ParameterDto element : tree.getDealStructureTreeDto().getMainTerms()) {
        element.setType(ParameterTypeEnum.MAIN_TERMS);
        Parameter convertedParam = parameterMapper.parameterDtoToParameter(element);
        if (element.getId() == null) {
          Parameter savedParam = parameterRepository.save(convertedParam);
          mainTerms.add(savedParam);

          OverviewFields overviewFields = new OverviewFields(element.getValue());
          overviewFields.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
          overviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
          overviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS);
          OverviewFields savedField = overviewFieldsRepository.save(overviewFields);
          newFields.add(savedField);

          EnvironmentOverviewFields environmentOverviewFields = new EnvironmentOverviewFields(element.getValue());
          environmentOverviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
          environmentOverviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS);
          EnvironmentOverviewFields savedEnvironmentOverviewFields = environmentOverviewFieldsRepository.save(environmentOverviewFields);
          newEnvironmentFields.add(savedEnvironmentOverviewFields);

          configurableOverviewFields.add(new ConfigurableOverviewFields(savedEnvironmentOverviewFields, savedField,
              ConfigurableOverviewFieldsEnum.MAIN_TERMS, savedParam.getId()));
        } else {
          mainTerms.add(convertedParam);
          ConfigurableOverviewFields configurableField = configurableOverviewFieldsRepository
              .findByTypeAndAndParameterId(ConfigurableOverviewFieldsEnum.MAIN_TERMS,
                  element.getId());
          if (configurableField != null) {
            overviewFieldsRepository.updateOverviewFields(element.getValue(),
                configurableField.getField().getId());
            if (configurableField.getEnvironmentOverviewFields() != null) {
              environmentOverviewFieldsRepository.updateEnvironmentOverviewFields(element.getValue(),
                  configurableField.getEnvironmentOverviewFields().getId());
            }
          }
        }
      }
      parameterRepository.saveAll(mainTerms);
    }
  }

  public void saveCompanyKeys(ConfigurationTreeDto tree, List<OverviewFields> newFields,
      List<EnvironmentOverviewFields> newEnvironmentFields,
      List<ConfigurableOverviewFields> configurableOverviewFields) {
    if (tree.getDealStructureTreeDto().getCompanyKey() != null) {
      List<CompanyKeyDateParameter> companyKeyDates = new ArrayList<>();
      for (CompanyKeyDateParameterDto element : tree.getDealStructureTreeDto().getCompanyKey()) {

        CompanyKeyDateParameter convertedParam = dealCompanyParametersMapper.companyKeyDateParameterDtoToCompanyKeyDateParameter(
            element);
        if (element.getId() == null) {
          CompanyKeyDateParameter savedParam = companyKeyDateParameterRepository.save(
              convertedParam);
          companyKeyDates.add(savedParam);

          OverviewFields overviewFields = new OverviewFields(element.getValue());
          overviewFields.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
          overviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES);
          overviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES);
          OverviewFields savedField = overviewFieldsRepository.save(overviewFields);
          newFields.add(savedField);

          EnvironmentOverviewFields environmentOverviewFields = new EnvironmentOverviewFields(element.getValue());
          environmentOverviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES);
          environmentOverviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES);
          EnvironmentOverviewFields savedEnvironmentOverviewFields = environmentOverviewFieldsRepository.save(environmentOverviewFields);
          newEnvironmentFields.add(savedEnvironmentOverviewFields);

          configurableOverviewFields.add(new ConfigurableOverviewFields(savedEnvironmentOverviewFields, savedField,
              ConfigurableOverviewFieldsEnum.KEY_DATE, savedParam.getId()));
        } else {
          companyKeyDates.add(convertedParam);
          ConfigurableOverviewFields configurableField = configurableOverviewFieldsRepository
              .findByTypeAndAndParameterId(ConfigurableOverviewFieldsEnum.KEY_DATE,
                  element.getId());
          if (configurableField != null) {
            overviewFieldsRepository.updateOverviewFields(element.getValue(),
                configurableField.getField().getId());
            if (configurableField.getEnvironmentOverviewFields() != null) {
              environmentOverviewFieldsRepository.updateEnvironmentOverviewFields(element.getValue(),
                  configurableField.getEnvironmentOverviewFields().getId());
            }
          }
        }
      }
      companyKeyDateParameterRepository.saveAll(companyKeyDates);
    }
  }

  public void saveIcApproval(ConfigurationTreeDto tree, List<OverviewFields> newFields,
      List<EnvironmentOverviewFields> newEnvironmentFields,
      List<ConfigurableOverviewFields> configurableOverviewFields) {
    for (ICApprovalInstrumentTypeDto element : tree.getDealTreeDto()
        .getIcApprovalInstrumentType()) {
      ICApprovalInstrumentType savedParam = icApprovalInstrumentTypeService.saveICApprovalInstrumentType(
          element);
      if (element.getId() == null) {
        OverviewFields overviewFields = new OverviewFields(element.getValue());
        overviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
        overviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
        OverviewFields savedField = overviewFieldsRepository.save(overviewFields);
        newFields.add(savedField);

        EnvironmentOverviewFields environmentOverviewFields = new EnvironmentOverviewFields(element.getValue());
        environmentOverviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
        environmentOverviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
        EnvironmentOverviewFields savedEnvironmentOverviewFields = environmentOverviewFieldsRepository.save(environmentOverviewFields);
        newEnvironmentFields.add(savedEnvironmentOverviewFields);

        configurableOverviewFields.add(new ConfigurableOverviewFields(savedEnvironmentOverviewFields, savedField,
            ConfigurableOverviewFieldsEnum.IC_APPROVAL, savedParam.getId()));
      } else {
        ConfigurableOverviewFields configurableField = configurableOverviewFieldsRepository
            .findByTypeAndAndParameterId(ConfigurableOverviewFieldsEnum.IC_APPROVAL,
                element.getId());
        if (configurableField != null) {
          overviewFieldsRepository.updateOverviewFields(element.getValue(),
              configurableField.getField().getId());
          if (configurableField.getEnvironmentOverviewFields() != null) {
            environmentOverviewFieldsRepository.updateEnvironmentOverviewFields(element.getValue(),
                configurableField.getEnvironmentOverviewFields().getId());
          }
        }
      }
    }
  }


}
