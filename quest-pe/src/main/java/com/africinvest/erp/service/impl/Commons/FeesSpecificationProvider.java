package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.repository.specification.FeesSpecification;
import com.africinvest.erp.service.Commons.IFeesSpecificationProvider;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeesSpecificationProvider implements IFeesSpecificationProvider {
  private List<String> feesSearchFields =
      new ArrayList<>(
          Arrays.asList(
              "advisor.summary.name",
              "deal.company.shortName",
              "deal.firstInvestment.investmentEntity.shortName",
              "classification.value",
              "scopeOfServices",
              "currency.name"));

  @Override
  public FeesSpecification getFeesSpecification(
      FeesFilterDto filter, SpecificationConfig specificationConfig) {
    List<Long> funds = new ArrayList<>();
    List<String> classifications = new ArrayList<>();
    List<Long> companies = new ArrayList<>();
    List<Long> advisors = new ArrayList<>();

    specificationConfig.setSearchFields(feesSearchFields);

    for (AfricinvestEntityDto dto : filter.getFunds()) {
      funds.add(dto.getId());
    }
    for (ParameterDto dto : filter.getClassifications()) {
      classifications.add(dto.getValue());
    }

    for (AfricinvestEntityDto dto : filter.getCompanies()) {
      companies.add(dto.getId());
    }

    for (AfricinvestEntityDto dto : filter.getAdvisors()) {
      advisors.add(dto.getId());
    }

    return new FeesSpecification(filter, funds, companies, advisors, classifications);
  }
}
