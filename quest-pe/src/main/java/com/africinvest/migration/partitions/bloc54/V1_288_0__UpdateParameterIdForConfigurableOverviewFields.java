package com.africinvest.migration.partitions.bloc54;

import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.ConfigurableOverviewFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ConfigurableOverviewFieldsEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.parameter.ConfigurableOverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;

public class V1_288_0__UpdateParameterIdForConfigurableOverviewFields extends BaseJavaMigration {
  private final ConfigurableOverviewFieldsRepository configurableOverviewFieldsRepository = SpringUtility.getBean(
      ConfigurableOverviewFieldsRepository.class);
  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository = SpringUtility.getBean(
      CompanyKeyDateParameterRepository.class);

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  private final ICApprovalInstrumentTypeRepository icApprovalInstrumentTypeRepository = SpringUtility.getBean(
      ICApprovalInstrumentTypeRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<ConfigurableOverviewFields> configurableOverviewFields = configurableOverviewFieldsRepository.findAllByParameterIdIsNull();

    configurableOverviewFields.forEach(configurableOverviewField -> {
      if (configurableOverviewField.getType().equals(ConfigurableOverviewFieldsEnum.KEY_DATE)) {
        CompanyKeyDateParameter companyKeyDateParameter = companyKeyDateParameterRepository.findByActiveTrueAndValue(configurableOverviewField.getField().getLabel());
        if (companyKeyDateParameter != null)
          configurableOverviewField.setParameterId(companyKeyDateParameter.getId());
      } else if (configurableOverviewField.getType().equals(ConfigurableOverviewFieldsEnum.MAIN_TERMS)) {
        Parameter parameter = parameterRepository.findByTypeAndValueAndActiveTrue(ParameterTypeEnum.MAIN_TERMS, configurableOverviewField.getField().getLabel());
        if (parameter != null)
          configurableOverviewField.setParameterId(parameter.getId());
      } else {
        ICApprovalInstrumentType icApprovalInstrumentType = icApprovalInstrumentTypeRepository.findByValueAndActiveTrue(configurableOverviewField.getField().getLabel());
        if (icApprovalInstrumentType != null)
          configurableOverviewField.setParameterId(icApprovalInstrumentType.getId());
      }

    });
  }
}
