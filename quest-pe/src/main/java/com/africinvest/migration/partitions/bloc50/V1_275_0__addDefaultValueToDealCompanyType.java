package com.africinvest.migration.partitions.bloc50;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_275_0__addDefaultValueToDealCompanyType extends
    BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);
  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Parameter> parameterList = parameterRepository.findParameterByValueAndTypeAndActiveTrue("Direct Investment Company", ParameterTypeEnum.DEAL_COMPANY_TYPE);
    if (!parameterList.isEmpty()) {
      List<Company> companies = companyRepository.findByCategoryAndTypeIsNull(AfricinvestEntityCategoryEnum.DEAL);
      companies.forEach(company -> company.setType(parameterList.get(0)));
    }
  }
}
