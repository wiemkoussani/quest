package com.africinvest.migration.partitions.bloc36;

import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_216_0__displayAllCompanyCategoriesForAllCompanyKeyDates extends BaseJavaMigration {


  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository = SpringUtility.getBean(
      CompanyKeyDateParameterRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<CompanyKeyDateParameter> companyKeyDateParameters = companyKeyDateParameterRepository.findByActiveTrueOrderBySortRankAsc();
    List<AfricinvestEntityCategoryEnum> allCategories = Arrays.asList(AfricinvestEntityCategoryEnum.INVESTOR,
        AfricinvestEntityCategoryEnum.DEAL, AfricinvestEntityCategoryEnum.OTHER, AfricinvestEntityCategoryEnum.GRANT);
    for (CompanyKeyDateParameter companyKeyDateParameter : companyKeyDateParameters) {
      if (!companyKeyDateParameter.getEnabledCompanyCategories().isEmpty()) {
        companyKeyDateParameter.getEnabledCompanyCategories().addAll(allCategories);
        companyKeyDateParameterRepository.save(companyKeyDateParameter);
      }
    }
  }
}
