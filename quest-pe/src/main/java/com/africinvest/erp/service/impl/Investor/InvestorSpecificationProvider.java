package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.repository.specification.InvestorSpecification;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InvestorSpecificationProvider implements IInvestorSpecificationProvider {

  private final ParameterMapper parameterMapper;
  private final SessionBean sessionBean;
  private final SpecificationUtilsService specificationUtilsService;

  private List<String> searchFields =
      new ArrayList<>(
          Arrays.asList(
              "investorEntity.name",
              "investorCategory.value",
              "status",
              "adress",
              "about",
              "countries.genericName"));

  @Override
  public InvestorSpecification getInvestorSpecification(
      InvestorFilterDto filter, SpecificationConfig specificationConfig) {
    AIUser currentUser = sessionBean.getUser();
    List<Long> locationFilter = new ArrayList<>();
    List<Parameter> categories = new ArrayList<>();

    specificationConfig.setSearchFields(searchFields);

    for (ParameterDto param : filter.getCategories()) {
      categories.add(parameterMapper.parameterDtoToParameter(param));
    }
    for (LocationDto location : filter.getLocations()) {
      locationFilter.add(location.getId());
    }
    locationFilter = specificationUtilsService.getLocationFilter(locationFilter);
    return new InvestorSpecification(currentUser, categories, locationFilter, filter.getStatus());
  }
}
